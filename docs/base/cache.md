# cache — 缓存能力（内存默认、切换 Redis 与缓存注解）

对应源码包 `com.dlz.boot.cache`（位于 `core/web/src`）。默认后端为 `MemoryCache`，无需 Redis 或 sys。业务类依赖 `com.dlz.kit.cache.ICache`，切换后端只改依赖和配置。已有 `new MemoryCache()` 的代码请改为注入 ICache。应用提供自己的 ICache Bean 时，自动配置会让位。

## 1. 添加依赖

以下为 [Boot 3 的接入方式](../../README.md#业务应用接入)。已引入 starter 的应用只需追加 Redis 插件。请检查最终解析的 Jedis 版本，必要时在宿主的 `dependencyManagement` 中指定 `redis.clients:jedis:5.0.2`。

```xml
<dependencies>
    <dependency>
        <groupId>top.dlzio</groupId>
        <artifactId>dlz-boot3-starter</artifactId>
        <version>7.0.0</version>
    </dependency>
    <dependency>
        <groupId>top.dlzio</groupId>
        <artifactId>dlz-redis</artifactId>
        <version>6.8.0</version>
    </dependency>
</dependencies>
```

原 `dlz-cache-redis` 已并入 `dlz-redis`，请替换旧依赖。仅做缓存无需 `@EnableRedisQueue`。可复用同一插件启用 [队列和定时器](redis.md)。

## 2. 配置 application.yml

```yaml
dlz:
  cache:
    type: redis
    anno: false
  redis:
    host: 127.0.0.1
    port: 6379
    database: 0
    timeout: 2000
    prefix: shop.prod
```

重启应用。`type` 默认 memory，添加插件本身不会切换后端。使用 Redis 密码时通过环境变量 `DLZ_REDIS_PASSWORD` 注入。timeout 单位为毫秒。显式选择 redis 后，缺插件、未配置 host 或连接失败会中止启动。

## 3. 写入、读取与失效

```java
import com.dlz.kit.cache.ICache;
import org.springframework.stereotype.Service;

@Service
public class OrderStatusService {
    private final ICache cache;

    public OrderStatusService(ICache cache) {
        this.cache = cache;
    }

    public void save(String id, String status) {
        cache.put("orders", id, status, 60);
    }

    public String find(String id) {
        return cache.get("orders", id, String.class);
    }

    public void invalidate(String id) {
        cache.remove("orders", id);
    }
}
```

- 调用 `save("42", "paid")` 后，`find("42")` 返回 paid。手动 put 的有效期以秒计，省略或非正数表示不过期。用同一应用的另一个实例读取可验证跨进程共享。
- 在同一个 Redis 库运行 `TTL shop.prod.cache:orders:42`，写入后应看到剩余秒数。调用 `invalidate("42")` 后，find 返回 null，TTL 返回 -2。
- Redis 保存 JSON。读取业务 Bean 请传入目标类型，例如 `cache.get("orders", id, Order.class)`。带加载函数的场景使用 `cache.getAndSetOrThrow("orders", id, Order.class, () -> VAL.of(query.call(), 60))`。Order 需实现 Serializable。集合用 `JsonTypes.listOf(Order.class)`。
- 旧业务使用的 `CacheUtil` 会随 Spring 容器自动绑定和释放。无需手动调用 init 或 close。

## 4. 可选的缓存注解

设置 `dlz.cache.anno=true` 后，可在 Spring 管理的服务方法上使用 `com.dlz.boot.cache` 包下的注解。以下两个方法使用同一个缓存名和键，分别标在查询方法和更新方法上。

```java
import com.dlz.boot.cache.CacheAnno;
import com.dlz.boot.cache.CacheEvictAnno;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class ProductService {
    private final Map<String, String> products = new ConcurrentHashMap<>();

    @CacheAnno(value = "products", key = "p0", cacheTime = 60000)
    public String name(String id) {
        return products.get(id);
    }

    @CacheEvictAnno(value = "products", key = "p0")
    public void rename(String id, String name) {
        products.put(id, name);
    }
}
```

这里的 Map 仅用于模拟数据源。p0 表示第一个参数，避免依赖编译器是否保留参数名。cacheTime 按毫秒配置，60000 表示 60 秒。更新方法正常返回后清理对应缓存。调用应经过 Spring 代理，同一个对象内部的直接调用不会触发切面。

## 5. 连接与迁移

| 配置 | 连接池与键前缀 |
| --- | --- |
| 只配置 `dlz.redis.*` | 仅缓存时创建一个池。若同时启用队列则复用其普通命令池，阻塞读使用独立池。缓存前缀为 `<prefix>.cache`，未指定 prefix 或填 auto 时基础前缀从应用名和环境生成 |
| 单独指定 `dlz.cache.redis.prefix` | 使用公共连接，缓存前缀精确采用指定值，不再追加 .cache。请确保与队列隔离 |
| 已有 `dlz.cache.redis.host` 等旧连接参数 | 使用独立连接池，保留原库号、前缀规则和键格式。port、timeout、database、password 需与本组 host 配套，不从公共配置拼接凭据 |

由旧版独立连接改成公共连接时，将连接信息移到 `dlz.redis`，如要继续命中旧缓存，保留原 `dlz.cache.redis.prefix`。内存数据不会自动复制到 Redis，旧 Hash 和 Java 序列化格式需要隔离前缀并重新预热。有状态会话切换后可能需要重新登录。

回退时只需将 `dlz.cache.type` 改为 `memory` 并重启。已写入 Redis 的数据按原 TTL 保留。若队列仍启用，其 Redis 配置仍然有效。

从本仓库（dlz-boot）根目录验证可执行 `mvn -Ptest -pl :dlz-boot3-starter -am test "-Ddlz.test.redis.port=6379"`。请指定本机隔离的 Redis 测试端口。
