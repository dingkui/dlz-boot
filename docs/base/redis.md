# redis — Redis 生产者、消费者与轻量定时器

对应源码包 `com.dlz.boot.redis`（位于 `core/web/src`），`@EnableRedisQueue`、队列 Provider 注册与定时器装配均由 base 自动配置提供；底层队列实现来自 Kit 的 `top.dlzio:dlz-redis` 插件。应用引入对应的 starter 和 `top.dlzio:dlz-redis:6.8.0`，依赖版本见[接入示例](cache.md#1-添加依赖)。在配置类上使用 `@EnableRedisQueue` 启用。只加依赖不会建立连接。无需 sys 和旧 dlz-spring。默认缓存后端仍由 `dlz.cache.type` 控制。

若还需要 [Redis 缓存](cache.md)，设置 `dlz.cache.type=redis` 即可复用以下 `dlz.redis` 配置和普通命令连接池。缓存前缀默认为 `shop.dev.cache`，队列仍用 `shop.dev`。仅用缓存时无需队列注解。

延迟投递和定时器已在 Redis 7.4.10 实测。旧版 Windows Redis 3.0.504 不支持这里使用的 Lua 写入流程。

```yaml
dlz:
  redis:
    host: 127.0.0.1
    port: 6379
    prefix: shop.dev
    queue:
      retries: 2
      max-workers: 16
    timer:
      enabled: true
      interval: 1s
      batch-size: 100
      queues: []
```

```java
import com.dlz.boot.redis.EnableRedisQueue;
import com.dlz.kit.redis.queue.*;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Component;

@Configuration
@EnableRedisQueue(providers = OrderProducer.class)
class QueueConfig {}

interface OrderProducer {
    @AnnoRedisQueueProvider("orders")
    void send(String orderId);

    @AnnoRedisQueueProvider(value = "orders", delay = 1800)
    String remind(String taskId, String orderId);
}

@Component
@AnnoRedisQueueConsumer(value = "orders", num = 2)
class OrderConsumer extends ARedisQueueConsumer<String> {
    @Override
    public void doConsume(String orderId) {
        System.out.println(orderId);
    }
}
```

在业务 Bean 中构造注入 `OrderProducer`，调用 `producer.send("001")`。原 `@AnnoApi(handler = "redisQueueProvider")` 由配置类上的 providers 列表替代。消费者仍由 Spring 扫描，支持 `ARedisQueueConsumer<List<Order>>`。一个实例有多个线程调用时需保证线程安全。仅消费时可省略 providers，仅生产时无需注册消费者。

## 运行与迁移

- 旧工程请更新注解和基类的 import。迁移时显式设置与旧系统一致的库号、前缀和队列名。不要把前缀重复写进队列名。默认 prefix 为 auto，解析为应用名加环境名，缺省为 `dlz.default`。可提供 `com.dlz.kit.redis.key.IKeyMaker` Bean 替换。
- 支持 `dlz.redis.password`、`database`（默认 0）、`timeout`（默认 2000 毫秒）。启用队列时校验连接，阻塞消费与发送分池。max-workers 限制应用内所有消费者 num 之和。关闭时先停止轮询，等待在途处理，长任务需要响应中断。
- 使用 Redis List 的 RPUSH 和 BLPOP，每条消息由一个消费者取走。消费者异常时立即本地重试，默认 retries 为 0。耗尽后原消息写入 `shop.dev:orders:dead`，请监控并人工处理。没有 ACK，进程崩溃或死信写入失败可能丢消息。重试可能重复业务操作，请确保处理逻辑幂等。
- 本机集成测试在本仓库（dlz-boot）根目录执行 `mvn -Ptest -pl :dlz-boot3-starter -am "-Ddlz.test.redis.port=6379" verify`，端口使用隔离的 Redis 实例。

## 延迟投递

`delay` 是秒数，0 表示直接入队。正数时方法返回 void 或 String 任务 ID。只传消息时每次生成新 ID，传两个参数时首个 String 为业务指定的任务 ID。用相同的队列名和 ID 再次预约，会覆盖尚未投递的时间和消息。

```java
// 构造注入 OrderProducer 与 com.dlz.kit.redis.timer.ITimer
String id = producer.remind("remind:42", "42");
timer.delay("orders", id, "42", Duration.ofMinutes(5));
timer.schedule("orders", id, "42", Instant.parse("2030-01-01T12:00:00Z"));
Duration left = timer.remaining("orders", id);
boolean cancelled = timer.cancel("orders", id);
```

- 启用 @EnableRedisQueue 后，默认扫描本地消费者对应的队列。仅负责调度的节点可用 `dlz.redis.timer.queues` 显式追加队列名。每个延迟队列至少需要一个调度节点。仅发送或不需要轮询的应用可设置 `dlz.redis.timer.enabled=false`，这不会禁止预约。
- 每个应用一个调度线程，每轮每个队列最多投递 batch-size 条（1 至 1000）。间隔按轮次结束时间计算，默认 1 秒。调度与消费使用不同线程，积压会增加实际延迟。同一时刻到期的任务不保证提交顺序。
- Redis 需允许执行 Lua 脚本。使用 Redis 时间，无需开启过期通知或修改服务器配置。启动时直接处理已到期记录，多个节点可以扫描同一队列。应用停机期间的任务依赖 Redis 保留数据。
- 取消只作用于尚未转入 List 的任务。已经入队后无法撤回，业务应在消费前检查订单等对象的当前状态。任务 ID 不会拼进业务消息。若需要识别执行轮次，请把版本号放入消息体。调度转移的原子性不覆盖消费者执行、Redis 数据丢失或业务数据库事务。
