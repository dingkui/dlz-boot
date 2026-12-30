# util — 通用工具

## 能力概述

`base.util` 及其子包提供非业务、无状态的通用工具能力，覆盖加密、编码、字符串、反射、网络、集合、构造器等常见场景。所有工具类不耦合 Spring 上下文和具体业务，可在任意位置调用。

工具类按领域下沉到子包，避免所有工具堆在根包。

## 分类速览

| 子包 | 能力 | 典型场景 |
|---|---|---|
| `bean` | Bean 复制、BeanMap、属性映射 | DTO/Entity 转换、对象拷贝 |
| `reflect` | 类扫描、反射访问 | 通用框架、动态代理 |
| `crypto` | AES、DES、RSA、摘要、签名 | 数据加密、接口签名、密码存储 |
| `codec` | Base64、Hex、字节转换 | 编码解码、数据传输 |
| `compress` | 字符串压缩 | 大数据传输压缩 |
| `sensitive` | 敏感词过滤 | 文本审核、评论过滤 |
| `qrcode` | 二维码生成 | 扫码登录、支付二维码 |
| `net` | URL、路径、网络 | URL 拼接、路径处理 |
| `text` | 字符串、正则、切分 | 文本处理、参数校验 |
| `collection` | 集合、对象、数字判断 | 判空、类型转换 |
| `builder` | Map 构造器 | 参数组装 |
| `function` | 函数式辅助 | 默认值、条件判断 |

---

## bean — Bean 对象处理

### 能力

提供 Bean 属性复制、BeanMap（对象转 Map）、属性元数据获取等能力。

### 核心类

| 类 | 功能 |
|---|---|
| `BeanUtil` | Bean 属性复制、深拷贝、属性获取 |
| `DlzBeanCopier` | 高性能 Bean 复制（基于 cglib） |
| `DlzBeanMap` | 对象与 Map 互转 |
| `BeanProperty` / `CopyProperty` | 属性映射元数据 |

### 使用场景

- **DTO/Entity 转换**：Service 层 Entity 转 DTO 返回给前端
- **对象拷贝**：防止修改原始对象，先拷贝再处理
- **Map 与对象互转**：动态配置项转为对象，或对象序列化为 Map

```java
UserDTO dto = BeanUtil.copy(user, UserDTO.class);
Map<String, Object> map = DlzBeanMap.create(user);
```

---

## reflect — 反射与 Class 工具

### 能力

提供类扫描、字段反射访问、方法反射调用等底层反射能力。

### 核心类

| 类 | 功能 |
|---|---|
| `ClassUtil` | 类加载、类判断、包扫描 |
| `ReflectUtil` | 字段/方法反射访问、值获取与设置 |

### 使用场景

- **通用框架开发**：自动注册 Bean、扫描注解
- **动态代理**：运行时动态获取和设置对象属性
- **字段映射**：根据字段名自动匹配并赋值

```java
List<Class<?>> classes = ClassUtil.scanPackage("com.dlz.boot.app");
Object value = ReflectUtil.getFieldValue(obj, "name");
```

---

## crypto — 加密与签名

### 能力

提供对称加密、非对称加密、摘要、签名等密码学能力。

### 核心类

| 类 | 功能 |
|---|---|
| `AesUtil` | AES 对称加密解密 |
| `DesUtil` | DES 对称加密解密 |
| `RsaUtil` | RSA 非对称加密解密、密钥生成 |
| `BlowfishUtils` | Blowfish 加密 |
| `DigestUtil` | MD5、SHA 等摘要算法 |
| `RSASignEnum` | RSA 签名枚举 |
| `AliyunSignatureUtils` | 阿里云 API 签名（厂商相关） |

### 使用场景

- **敏感数据加密**：数据库中存储加密后的手机号、身份证号
- **接口签名**：对接第三方系统时生成请求签名
- **密码存储**：用户密码使用摘要算法处理后存储
- **Token 加密**：JWT Payload 加密存储
- **数据传输加密**：接口传输敏感参数时加密

```java
String encrypt = AesUtil.encrypt(plainText, secretKey);
String sign = DigestUtil.md5Hex(data + salt);
```

---

## codec — 编码与解码

### 能力

提供 Base64、Hex、字节数组等通用编码解码能力。

### 核心类

| 类 | 功能 |
|---|---|
| `Base64Util` | Base64 编码解码 |
| `HexUtil` | 十六进制编码解码 |
| `DatatypeConverterUtil` | 数据类型转换辅助 |

### 使用场景

- **图片 Base64**：前端上传 Base64 图片，后端解码保存
- **密钥存储**：加密密钥使用 Hex 编码后存储或传输
- **字节数组转字符串**：二进制数据转为可读字符串传输

```java
String base64 = Base64Util.encode(bytes);
byte[] decoded = Base64Util.decode(base64String);
```

---

## compress — 压缩

### 能力

提供字符串压缩与解压缩能力，减少网络传输数据量。

### 核心类

| 类 | 功能 |
|---|---|
| `LZString` | LZ 算法字符串压缩 |

### 使用场景

- **大数据传输**：前后端传输大量 JSON 数据时先压缩
- **本地存储**：压缩后存入 LocalStorage 或 Redis
- **日志压缩**：批量日志压缩后上传

```java
String compressed = LZString.compress(jsonString);
String original = LZString.decompress(compressed);
```

---

## sensitive — 敏感词过滤

### 能力

基于 DFA 算法实现高效敏感词匹配，支持全角半角转换。

### 核心类

| 类 | 功能 |
|---|---|
| `WordFilter` | 敏感词检测与替换 |
| `WordNode` | DFA 节点 |
| `FilterSet` | 词库集合管理 |
| `BCConvert` | 全角半角转换 |

### 使用场景

- **评论审核**：用户提交评论时自动检测敏感词
- **昵称校验**：注册时检测昵称是否包含敏感词
- **内容发布**：文章、帖子发布前过滤敏感内容

```java
boolean hasSensitive = WordFilter.isContains("文本内容");
String filtered = WordFilter.replace("文本内容", '*');
```

---

## qrcode — 二维码

### 能力

生成二维码图片，支持自定义尺寸和纠错级别。

### 核心类

| 类 | 功能 |
|---|---|
| `QRCodeUtil` | 二维码生成 |

### 使用场景

- **扫码登录**：生成登录二维码，App 扫码后回调
- **支付二维码**：生成支付链接二维码
- **信息分享**：将 URL 或文本转为二维码图片

```java
BufferedImage qrImage = QRCodeUtil.generate("https://example.com", 200, 200);
```

---

## net — 网络与路径

### 能力

提供 URL、网络地址、路径处理等通用网络相关能力。

### 核心类

| 类 | 功能 |
|---|---|
| `NetUtil` | IP 地址获取、端口检测 |
| `UrlUtil` | URL 编码解码、参数解析 |
| `PathUtil` | 文件路径拼接、规范化 |

### 使用场景

- **获取本机 IP**：服务注册时上报本地 IP
- **URL 参数解析**：从完整 URL 中提取 query 参数
- **路径拼接**：跨平台路径拼接（Windows / Linux）

```java
String ip = NetUtil.getLocalIp();
String path = PathUtil.join("/upload", "images", "avatar.jpg");
```

---

## text — 文本与字符串

### 能力

提供字符串处理、正则校验、消息格式化、字符串切分等文本处理能力。

### 核心类

| 类 | 功能 |
|---|---|
| `StringUtil` | 字符串判空、截取、替换、格式化 |
| `RegexUtil` | 正则匹配、提取、替换 |
| `StrSpliter` | 字符串切分 |
| `FzUtils` | 字符串辅助 |
| `MessageUtils` | 消息模板格式化 |

### 使用场景

- **参数校验**：判断字符串是否为空、是否为数字
- **数据清洗**：去除空格、特殊字符、HTML 标签
- **正则校验**：邮箱、手机号、身份证格式校验
- **消息模板**：`您好，{name}，您的订单{orderNo}已发货`
- **字符串切分**：按固定分隔符切分并去空值

```java
boolean empty = StringUtil.isBlank(str);
boolean match = RegexUtil.isMatch("^1[3-9]\\d{9}$", mobile);
String msg = MessageUtils.format("Hello, {0}", name);
```

---

## collection — 集合与对象

### 能力

提供集合、对象、数字的通用判断和转换能力。

### 核心类

| 类 | 功能 |
|---|---|
| `CollectionUtil` | 集合判空、交集、差集、转数组 |
| `ObjectUtil` | 对象判空、比较、克隆 |
| `NumberUtil` | 数字格式化、范围判断、精度处理 |
| `ConvertUtil` | 简单类型转换 |

### 使用场景

- **集合操作**：判断 List/Map 是否为空，取交集/差集
- **对象判空**：统一判断 null、空字符串、空集合
- **数字处理**：金额格式化、百分比计算、四舍五入
- **类型转换**：String 转 Integer、Long 等基础类型

```java
boolean empty = CollectionUtil.isEmpty(list);
String percent = NumberUtil.formatPercent(0.8567, 2); // "85.67%"
```

---

## builder — 构造器

### 能力

提供轻量构造器，简化对象和 Map 的组装过程。

### 核心类

| 类 | 功能 |
|---|---|
| `MapBuilder` | 链式 Map 构造 |

### 使用场景

- **参数组装**：构建 SQL 参数、请求参数 Map
- **配置项组装**：动态组装配置键值对

```java
Map<String, Object> params = MapBuilder.create()
    .put("name", "dlz")
    .put("status", 1)
    .build();
```

---

## function — 函数式辅助

### 能力

提供函数式处理、通用判空、默认值处理等辅助能力。

### 核心类

| 类 | 功能 |
|---|---|
| `Func` | 通用函数式辅助、默认值、条件判断 |

### 使用场景

- **默认值处理**：`Func.getOrDefault(value, defaultValue)`
- **条件执行**：`Func.runIf(condition, runnable)`
- **空值链**：`Func.get(() -> obj.getA().getB())` 避免 NPE

```java
String name = Func.getOrDefault(user.getName(), "匿名");
```

---

## 总体原则

- 工具类不耦合 Spring，纯静态方法为主
- 按功能下沉到子包，不要全部堆在 `base.util` 根包
- 云厂商相关工具（如 `AliyunSignatureUtils`）建议后续独立到厂商 support 包
- Web、文件相关工具已分别下沉到 `base.web.util`、`base.file.util`
