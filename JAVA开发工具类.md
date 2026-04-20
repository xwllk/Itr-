# Chery DMP Core 工具类文档

本文档列出 **chery-dmp-core** 仓库内文件名含 `Util` / `Utils` 的类，以及聚合工具类 `Func`、异常辅助类 `Exceptions`。

结构：**总表**（类路径、模块、作用）→ **继承说明** → **各类方法清单**（非表格，一条一行完整签名）。

---

## 一、工具类总表

| 完整类路径 | Maven 模块（源码目录） | 类作用说明 |
| --- | --- | --- |
| `com.bstek.ureport.console.MobileUtils` | `chery-dmp-starter-report` | 判断请求是否来自移动端浏览器（UReport 控制台）。 |
| `com.bstek.ureport.utils.ImageUtils` | `chery-dmp-starter-report` | UReport 图片 Base64 与尺寸处理。 |
| `com.chery.cherycloud.core.api.crypto.util.ApiCryptoUtil` | `chery-dmp-starter-api-crypto` | 接口加解密：解析方法参数元数据并加解密请求体。 |
| `com.chery.cherycloud.core.boot.error.ErrorUtil` | `chery-dmp-core-boot` | 将异常信息填充到统一错误日志模型 LogError。 |
| `com.chery.cherycloud.core.boot.file.UShareFileUtil` | `chery-dmp-core-boot` | 上传扩展名校验、LocalFile 封装、文件列表排序比较器。 |
| `com.chery.cherycloud.core.cache.utils.CacheUtil` | `chery-dmp-starter-cache` | Spring Cache：租户维度缓存名、读写删、Callable 加载。 |
| `com.chery.cherycloud.core.db.dynamic.utils.DataSourceUtil` | `chery-dmp-starter-db-dynamic` | 动态数据源切换执行块、数据源连通性测试。 |
| `com.chery.cherycloud.core.excel.util.ExcelUtil` | `chery-dmp-starter-excel` | EasyExcel 导入导出门面。 |
| `com.chery.cherycloud.core.http.util.HttpUtil` | `chery-dmp-starter-http` | 简易 HTTP GET/POST/JSON 与 Exchange。 |
| `com.chery.cherycloud.core.jwt.JwtUtil` | `chery-dmp-starter-jwt` | JWT 解析与 Redis 中 access/refresh token 存取及键名。 |
| `com.chery.cherycloud.core.launch.utils.INetUtil` | `chery-dmp-core-launch` | 本机主机名/IP、端口探测、内外网判断。 |
| `com.chery.cherycloud.core.launch.utils.PropsUtil` | `chery-dmp-core-launch` | Properties 安全写入。 |
| `com.chery.cherycloud.core.log.utils.ElkPropsUtil` | `chery-dmp-starter-log` | 读取 ELK destination 配置。 |
| `com.chery.cherycloud.core.log.utils.LogAbstractUtil` | `chery-dmp-starter-log` | 向日志模型补充请求与运行环境信息。 |
| `com.chery.cherycloud.core.log.utils.LogTraceUtil` | `chery-dmp-starter-log` | 链路追踪 ID 的 MDC 写入与清理。 |
| `com.chery.cherycloud.core.mongo.utils.MongoJsonUtils` | `chery-dmp-starter-mongo` | JsonNode 叶子遍历、路径构建、更新 Map。 |
| `com.chery.cherycloud.core.mp.utils.PageUtil` | `chery-dmp-starter-mybatis` | MyBatis-Plus 分页与类型/列表/映射转换。 |
| `com.chery.cherycloud.core.oauth2.utils.OAuth2CodeUtil` | `chery-dmp-core-oauth2` | OAuth2 授权码 Redis 键名。 |
| `com.chery.cherycloud.core.oauth2.utils.OAuth2ExceptionUtil` | `chery-dmp-core-oauth2` | 错误码映射并抛出 OAuth2Exception。 |
| `com.chery.cherycloud.core.oauth2.utils.OAuth2LogUtil` | `chery-dmp-core-oauth2` | OAuth2 异常结构化日志。 |
| `com.chery.cherycloud.core.oauth2.utils.OAuth2Util` | `chery-dmp-core-oauth2` | 生成 access/refresh/client/implicit Token。 |
| `com.chery.cherycloud.core.redis.pubsub.ChannelUtil` | `chery-dmp-starter-redis` | Redis Pub/Sub：精确或模式 Topic。 |
| `com.chery.cherycloud.core.secure.utils.AuthUtil` | `chery-dmp-starter-auth` | 从请求/JWT 解析 UShareUser 及租户、角色等。 |
| `com.chery.cherycloud.core.secure.utils.SecureUtil` | `chery-dmp-core-secure` | JWT 签发、Basic 客户端解码、随机盐。 |
| `com.chery.cherycloud.core.sharding.ShardingUtil` | `chery-dmp-starter-sharding` | YAML 创建 ShardingSphere DataSource。 |
| `com.chery.cherycloud.core.social.utils.SocialUtil` | `chery-dmp-starter-social` | JustAuth 状态缓存与 AuthRequest。 |
| `com.chery.cherycloud.core.tenant.TenantUtil` | `chery-dmp-starter-tenant` | 当前租户、租户上下文、忽略租户执行块。 |
| `com.chery.cherycloud.core.tenant.utils.ShardingUtil` | `chery-dmp-starter-tenant-dynamic` | 租户动态场景 YAML 创建 DataSource。 |
| `com.chery.cherycloud.core.tool.geo.GeoUtil` | `chery-dmp-core-tool` | 地理距离与坐标系转换。 |
| `com.chery.cherycloud.core.tool.jackson.JsonUtil` | `chery-dmp-core-tool` | Jackson 读写与 ObjectMapper 单例。 |
| `com.chery.cherycloud.core.tool.sensitive.SensitiveUtil` | `chery-dmp-core-tool` | 可配置敏感词/类型/正则脱敏。 |
| `com.chery.cherycloud.core.tool.utils.AesUtil` | `chery-dmp-core-tool` | AES 加解密（含 MySQL 兼容）。 |
| `com.chery.cherycloud.core.tool.utils.Base64Util` | `chery-dmp-core-tool` | Base64/URL 安全编解码。 |
| `com.chery.cherycloud.core.tool.utils.BeanUtil` | `chery-dmp-core-tool` | Bean 实例化、属性、拷贝、Map 互转（扩展 Spring BeanUtils）。 |
| `com.chery.cherycloud.core.tool.utils.ClassUtil` | `chery-dmp-core-tool` | 方法参数、注解、字段名（扩展 Spring ClassUtils）。 |
| `com.chery.cherycloud.core.tool.utils.CollectionUtil` | `chery-dmp-core-tool` | 集合/Map/数组工具（扩展 Spring CollectionUtils）。 |
| `com.chery.cherycloud.core.tool.utils.ConvertUtil` | `chery-dmp-core-tool` | Spring ConversionService 类型转换。 |
| `com.chery.cherycloud.core.tool.utils.DatatypeConverterUtil` | `chery-dmp-core-tool` | 十六进制字符串转字节。 |
| `com.chery.cherycloud.core.tool.utils.DateTimeUtil` | `chery-dmp-core-tool` | java.time 格式化与解析。 |
| `com.chery.cherycloud.core.tool.utils.DateUtil` | `chery-dmp-core-tool` | java.util.Date 与 Temporal 运算、格式化、互转。 |
| `com.chery.cherycloud.core.tool.utils.DesUtil` | `chery-dmp-core-tool` | DES 加解密。 |
| `com.chery.cherycloud.core.tool.utils.DesensitizationUtil` | `chery-dmp-core-tool` | 姓名、证件、手机等展示脱敏。 |
| `com.chery.cherycloud.core.tool.utils.DigestUtil` | `chery-dmp-core-tool` | 摘要与 HMAC（扩展 Spring DigestUtils）。 |
| `com.chery.cherycloud.core.tool.utils.Exceptions` | `chery-dmp-core-tool` | 异常包装为运行时异常、解包、栈字符串。 |
| `com.chery.cherycloud.core.tool.utils.FileUtil` | `chery-dmp-core-tool` | 文件列举、读写、Multipart 保存（扩展 FileCopyUtils）。 |
| `com.chery.cherycloud.core.tool.utils.Func` | `chery-dmp-core-tool` | 静态工具聚合入口（字符串/数字/摘要/JSON/Bean/Web 等）。 |
| `com.chery.cherycloud.core.tool.utils.HexUtil` | `chery-dmp-core-tool` | 十六进制与字节/字符串互转。 |
| `com.chery.cherycloud.core.tool.utils.ImageUtil` | `chery-dmp-core-tool` | BufferedImage 读写、缩放、裁剪、水印等。 |
| `com.chery.cherycloud.core.tool.utils.IoUtil` | `chery-dmp-core-tool` | 流读写与安静关闭（扩展 StreamUtils）。 |
| `com.chery.cherycloud.core.tool.utils.MultipartUtil` | `chery-dmp-core-tool` | 从 HttpServletRequest 提取 MultipartFile 列表。 |
| `com.chery.cherycloud.core.tool.utils.NumberUtil` | `chery-dmp-core-tool` | 字符串与数字转换（扩展 NumberUtils）。 |
| `com.chery.cherycloud.core.tool.utils.ObjectUtil` | `chery-dmp-core-tool` | 对象空判断（扩展 ObjectUtils）。 |
| `com.chery.cherycloud.core.tool.utils.PathUtil` | `chery-dmp-core-tool` | Jar/URL 转文件路径。 |
| `com.chery.cherycloud.core.tool.utils.PlaceholderUtil` | `chery-dmp-core-tool` | 占位符 ${} 解析（实例方法为主）。 |
| `com.chery.cherycloud.core.tool.utils.ProtostuffUtil` | `chery-dmp-core-tool` | Protostuff 序列化/反序列化。 |
| `com.chery.cherycloud.core.tool.utils.ReflectUtil` | `chery-dmp-core-tool` | Bean 内省与字段注解（扩展 ReflectionUtils）。 |
| `com.chery.cherycloud.core.tool.utils.RegexUtil` | `chery-dmp-core-tool` | 常用正则常量与匹配/查找。 |
| `com.chery.cherycloud.core.tool.utils.ResourceUtil` | `chery-dmp-core-tool` | 加载 Spring Resource（扩展 ResourceUtils）。 |
| `com.chery.cherycloud.core.tool.utils.RsaUtil` | `chery-dmp-core-tool` | RSA 密钥与加解密。 |
| `com.chery.cherycloud.core.tool.utils.RuntimeUtil` | `chery-dmp-core-tool` | 进程 PID、启动时长、JVM 参数、CPU 数。 |
| `com.chery.cherycloud.core.tool.utils.SM2Util` | `chery-dmp-core-tool` | 国密 SM2 加解密与签名验签。 |
| `com.chery.cherycloud.core.tool.utils.SpringUtil` | `chery-dmp-core-tool` | ApplicationContext 取 Bean、发事件。 |
| `com.chery.cherycloud.core.tool.utils.StreamUtil` | `chery-dmp-core-tool` | Stream/Optional 增强（zip、索引 map、findLast 等）。 |
| `com.chery.cherycloud.core.tool.utils.StringUtil` | `chery-dmp-core-tool` | 字符串处理大全（扩展 StringUtils）。 |
| `com.chery.cherycloud.core.tool.utils.TemplateUtil` | `chery-dmp-core-tool` | Kv 模板渲染。 |
| `com.chery.cherycloud.core.tool.utils.ThreadLocalUtil` | `chery-dmp-core-tool` | 线程本地 Map 存取。 |
| `com.chery.cherycloud.core.tool.utils.ThreadUtil` | `chery-dmp-core-tool` | 线程休眠封装。 |
| `com.chery.cherycloud.core.tool.utils.UrlUtil` | `chery-dmp-core-tool` | URL 编解码与路径（扩展 UriUtils）。 |
| `com.chery.cherycloud.core.tool.utils.ValidationUtil` | `chery-dmp-core-tool` | 正则校验与空白时补值。 |
| `com.chery.cherycloud.core.tool.utils.WebUtil` | `chery-dmp-core-tool` | 请求响应 Cookie、IP、JSON 输出（扩展 WebUtils）。 |
| `com.chery.cherycloud.core.tool.utils.XmlUtil` | `chery-dmp-core-tool` | XPath 解析 XML（实例方法）。 |
| `com.chery.cherycloud.core.xss.XssUtil` | `chery-dmp-starter-xss` | Jsoup 白名单清洗 HTML。 |

---

## 二、继承与范围说明

以下类另继承第三方父类，父类还有大量 public API，本文档**仅列出本工程源文件内声明的方法**：

- `BeanUtil` → `org.springframework.beans.BeanUtils`
- `ClassUtil` → `org.springframework.util.ClassUtils`
- `CollectionUtil` → `org.springframework.util.CollectionUtils`
- `DigestUtil` → `org.springframework.util.DigestUtils`
- `FileUtil` → `org.springframework.util.FileCopyUtils`
- `IoUtil` → `org.springframework.util.StreamUtils`
- `NumberUtil` → `org.springframework.util.NumberUtils`
- `ObjectUtil` → `org.springframework.util.ObjectUtils`
- `ReflectUtil` → `org.springframework.util.ReflectionUtils`
- `ResourceUtil` → `org.springframework.util.ResourceUtils`
- `StringUtil` → `org.springframework.util.StringUtils`
- `UrlUtil` → `org.springframework.web.util.UriUtils`
- `WebUtil` → `org.springframework.web.util.WebUtils`
- `OAuth2Util` → `SecureUtil` → `AuthUtil`（OAuth2Util 一节仅列本类声明方法）

**方法范围**：各 `.java` 源文件中出现的 `public` 方法签名（含 `static` / 实例、`enum` 静态方法、内部类 `public` 方法）；`JsonUtil` 内部类 `JacksonObjectMapper` 的 `copy()` 已在对应小节单独标注。

**ChannelUtil**：包内可见类（`class ChannelUtil`），供同包 Redis 组件使用。

---

## 三、各类方法清单

### `com.bstek.ureport.console.MobileUtils`

**源码**：`chery-dmp-starter-report/src/main/java/com/bstek/ureport/console/MobileUtils.java`  ·  **模块**：`chery-dmp-starter-report`

- `public static boolean isMobile(HttpServletRequest req)`

### `com.bstek.ureport.utils.ImageUtils`

**源码**：`chery-dmp-starter-report/src/main/java/com/bstek/ureport/utils/ImageUtils.java`  ·  **模块**：`chery-dmp-starter-report`

- `public static InputStream base64DataToInputStream(String base64Data)`
- `@SuppressWarnings("unchecked") public static String getImageBase64Data(ImageType type, Object data, int width, int height)`

### `com.chery.cherycloud.core.api.crypto.util.ApiCryptoUtil`

**源码**：`chery-dmp-starter-api-crypto/src/main/java/com/chery/cherycloud/core/api/crypto/util/ApiCryptoUtil.java`  ·  **模块**：`chery-dmp-starter-api-crypto`

- `@Nullable public static CryptoInfoBean getEncryptInfo(MethodParameter methodParameter)`
- `@Nullable public static CryptoInfoBean getDecryptInfo(MethodParameter methodParameter)`
- `public static String encryptData(ApiCryptoProperties properties, byte[] jsonData, CryptoInfoBean infoBean)`
- `public static byte[] decryptData(ApiCryptoProperties properties, byte[] bodyData, CryptoInfoBean infoBean)`

### `com.chery.cherycloud.core.boot.error.ErrorUtil`

**源码**：`chery-dmp-core-boot/src/main/java/com/chery/cherycloud/core/boot/error/ErrorUtil.java`  ·  **模块**：`chery-dmp-core-boot`

- `public static void initErrorInfo(Throwable error, LogError event)`

### `com.chery.cherycloud.core.boot.file.UShareFileUtil`

**源码**：`chery-dmp-core-boot/src/main/java/com/chery/cherycloud/core/boot/file/UShareFileUtil.java`  ·  **模块**：`chery-dmp-core-boot`

- `public static String getFileExt(String fileName)`
- `public static boolean testExt(String dir, String fileName)`
- `public static FileSort of(String sort)`
- `@Override public int compare(Object a, Object b)`
- `@Override public int compare(Object a, Object b)`
- `@Override public int compare(Object a, Object b)`
- `public static String formatUrl(String url)`
- `public static LocalFile getFile(MultipartFile file)`
- `public static LocalFile getFile(MultipartFile file, String dir)`
- `public static LocalFile getFile(MultipartFile file, String dir, String path, String virtualPath)`
- `public static List<LocalFile> getFiles(List<MultipartFile> files)`
- `public static List<LocalFile> getFiles(List<MultipartFile> files, String dir)`
- `public static List<LocalFile> getFiles(List<MultipartFile> files, String dir, String path, String virtualPath)`

### `com.chery.cherycloud.core.cache.utils.CacheUtil`

**源码**：`chery-dmp-starter-cache/src/main/java/com/chery/cherycloud/core/cache/utils/CacheUtil.java`  ·  **模块**：`chery-dmp-starter-cache`

- `public static Cache getCache(String cacheName)`
- `public static Cache getCache(String cacheName, Boolean tenantMode)`
- `public static Cache getCache(String cacheName, String tenantId)`
- `public static String formatCacheName(String cacheName, Boolean tenantMode)`
- `public static String formatCacheName(String cacheName, String tenantId)`
- `@Nullable public static Object get(String cacheName, String keyPrefix, Object key)`
- `@Nullable public static Object get(String cacheName, String keyPrefix, Object key, Boolean tenantMode)`
- `@Nullable public static <T> T get(String cacheName, String keyPrefix, Object key, @Nullable Class<T> type)`
- `@Nullable public static <T> T get(String cacheName, String keyPrefix, Object key, @Nullable Class<T> type, Boolean tenantMode)`
- `@Nullable public static <T> T get(String cacheName, String keyPrefix, Object key, Callable<T> valueLoader)`
- `@Nullable public static <T> T get(String cacheName, String keyPrefix, Object key, Callable<T> valueLoader, Boolean tenantMode)`
- `public static void put(String cacheName, String keyPrefix, Object key, @Nullable Object value)`
- `public static void put(String cacheName, String keyPrefix, Object key, @Nullable Object value, Boolean tenantMode)`
- `public static void evict(String cacheName, String keyPrefix, Object key)`
- `public static void evict(String cacheName, String keyPrefix, Object key, Boolean tenantMode)`
- `public static void clear(String cacheName)`
- `public static void clear(String cacheName, Boolean tenantMode)`
- `public static void clear(String cacheName, String tenantId)`
- `public static void clear(String cacheName, List<String> tenantIds)`

### `com.chery.cherycloud.core.db.dynamic.utils.DataSourceUtil`

**源码**：`chery-dmp-starter-db-dynamic/src/main/java/com/chery/cherycloud/core/db/dynamic/utils/DataSourceUtil.java`  ·  **模块**：`chery-dmp-starter-db-dynamic`

- `public static <R> R use(String dbName, Supplier<R> supplier)`
- `public static <R> R use(String dbName, DynamicDataSourceHolder holder, Supplier<R> supplier)`
- `public static Boolean dbTest(String driverClass, String url, String username, String password)`

### `com.chery.cherycloud.core.excel.util.ExcelUtil`

**源码**：`chery-dmp-starter-excel/src/main/java/com/chery/cherycloud/core/excel/util/ExcelUtil.java`  ·  **模块**：`chery-dmp-starter-excel`

- `public static <T> List<T> read(MultipartFile excel, Class<T> clazz)`
- `public static <T> List<T> read(MultipartFile excel, int sheetNo, Class<T> clazz)`
- `public static <T> List<T> read(MultipartFile excel, int sheetNo, int headRowNumber, Class<T> clazz)`
- `public static <T> void save(MultipartFile excel, ExcelImporter<T> importer, Class<T> clazz)`
- `public static <T> void saveWithCheck(MultipartFile excel, ExcelImporter<T> importer, Class<T> clazz)`
- `public static <T> void saveWithoutCheck(MultipartFile excel, ExcelImporter<T> importer, Class<T> clazz)`
- `public static <T> void save(MultipartFile excel, ExcelImporter<T> importer, Class<T> clazz, Boolean check)`
- `@SneakyThrows public static <T> void export(HttpServletResponse response, List<T> dataList, Class<T> clazz)`
- `@SneakyThrows public static <T> void export(HttpServletResponse response, String fileName, String sheetName, List<T> dataList, Class<T> clazz)`
- `@SneakyThrows public static <T> void export(HttpServletResponse response, String fileName, String sheetName, List<T> dataList, WriteHandler writeHandler, Class<T> clazz)`
- `public static <T> ExcelReaderBuilder getReaderBuilder(MultipartFile excel, ReadListener<T> readListener, Class<T> clazz)`

### `com.chery.cherycloud.core.http.util.HttpUtil`

**源码**：`chery-dmp-starter-http/src/main/java/com/chery/cherycloud/core/http/util/HttpUtil.java`  ·  **模块**：`chery-dmp-starter-http`

- `public static String get(String url, Map<String, Object> queries)`
- `public static String get(String url, Map<String, String> header, Map<String, Object> queries)`
- `public static String post(String url, Map<String, Object> params)`
- `public static String post(String url, Map<String, String> header, Map<String, Object> params)`
- `public static String postJson(String url, String json)`
- `public static String postJson(String url, Map<String, String> header, String json)`
- `public static Exchange exchange(String url, Map<String, String> header, Map<String, Object> params)`
- `public static Exchange exchange(String url, Map<String, String> header, String content)`
- `public static String ensureHttpUrl(String url)`

### `com.chery.cherycloud.core.jwt.JwtUtil`

**源码**：`chery-dmp-core-auth/chery-dmp-starter-jwt/src/main/java/com/chery/cherycloud/core/jwt/JwtUtil.java`  ·  **模块**：`chery-dmp-starter-jwt`

- `public static void setJwtProperties(JwtProperties properties)`
- `public static void setRedisTemplate(RedisTemplate<String, Object> redisTemplate)`
- `public static String getBase64Security()`
- `public static String getToken(String auth)`
- `public static Boolean isBearer(String auth)`
- `public static Boolean isCrypto(String auth)`
- `public static Claims parseJWT(String jsonWebToken)`
- `public static String getAccessToken(String tenantId, String userId, String accessToken)`
- `public static String getAccessToken(String tenantId, String clientId, String userId, String accessToken)`
- `public static void addAccessToken(String tenantId, String userId, String accessToken, int expire)`
- `public static void addAccessToken(String tenantId, String clientId, String userId, String accessToken, int expire)`
- `public static void removeAccessToken(String tenantId, String userId)`
- `public static void removeAccessToken(String tenantId, String userId, String accessToken)`
- `public static void removeAccessToken(String tenantId, String clientId, String userId, String accessToken)`
- `public static String getRefreshToken(String tenantId, String userId)`
- `public static String getRefreshToken(String tenantId, String userId, String refreshToken)`
- `public static String getRefreshToken(String tenantId, String clientId, String userId, String refreshToken)`
- `public static void addRefreshToken(String tenantId, String userId, String refreshToken, int expire)`
- `public static void addRefreshToken(String tenantId, String clientId, String userId, String refreshToken, int expire)`
- `public static void removeRefreshToken(String tenantId, String userId)`
- `public static void removeRefreshToken(String tenantId, String clientId, String userId)`
- `public static void removeRefreshToken(String tenantId, String clientId, String userId, String refreshToken)`
- `public static String getAccessTokenKey(String tenantId, String userId, String accessToken)`
- `public static String getAccessTokenKey(String tenantId, String clientId, String userId, String accessToken)`
- `public static String getRefreshTokenKey(String tenantId, String userId)`
- `public static String getRefreshTokenKey(String tenantId, String clientId, String userId)`
- `public static String getRefreshTokenKey(String tenantId, String clientId, String userId, String refreshToken)`
- `public static String getTokenKey(String tokenCache, String tenantId, String clientId, String userId, String tokenValue)`

### `com.chery.cherycloud.core.launch.utils.INetUtil`

**源码**：`chery-dmp-core-launch/src/main/java/com/chery/cherycloud/core/launch/utils/INetUtil.java`  ·  **模块**：`chery-dmp-core-launch`

- `public static String getHostName()`
- `public static String getHostIp()`
- `public static boolean tryPort(int port)`
- `public static InetAddress getInetAddress(String ip)`
- `public static boolean isInternalIp(String ip)`
- `public static boolean isInternalIp(InetAddress address)`
- `public static boolean isLocalIp(InetAddress address)`
- `public static boolean isInternalIp(byte[] addr)`

### `com.chery.cherycloud.core.launch.utils.PropsUtil`

**源码**：`chery-dmp-core-launch/src/main/java/com/chery/cherycloud/core/launch/utils/PropsUtil.java`  ·  **模块**：`chery-dmp-core-launch`

- `public static void setProperty(Properties props, String key, String value)`

### `com.chery.cherycloud.core.log.utils.ElkPropsUtil`

**源码**：`chery-dmp-starter-log/src/main/java/com/chery/cherycloud/core/log/utils/ElkPropsUtil.java`  ·  **模块**：`chery-dmp-starter-log`

- `public static String getDestination()`

### `com.chery.cherycloud.core.log.utils.LogAbstractUtil`

**源码**：`chery-dmp-starter-log/src/main/java/com/chery/cherycloud/core/log/utils/LogAbstractUtil.java`  ·  **模块**：`chery-dmp-starter-log`

- `public static void addRequestInfoToLog(HttpServletRequest request, LogAbstract logAbstract)`
- `public static void addOtherInfoToLog(LogAbstract logAbstract, UShareProperties ushareProperties, ServerInfo serverInfo)`

### `com.chery.cherycloud.core.log.utils.LogTraceUtil`

**源码**：`chery-dmp-starter-log/src/main/java/com/chery/cherycloud/core/log/utils/LogTraceUtil.java`  ·  **模块**：`chery-dmp-starter-log`

- `public static String getTraceId()`
- `public static boolean insert()`
- `public static boolean remove()`

### `com.chery.cherycloud.core.mongo.utils.MongoJsonUtils`

**源码**：`chery-dmp-starter-mongo/src/main/java/com/chery/cherycloud/core/mongo/utils/MongoJsonUtils.java`  ·  **模块**：`chery-dmp-starter-mongo`

- `public static List<JsonNodeInfo> getLeafNodes(JsonNode jsonNode)`
- `public static ObjectNode buildNode(ObjectNode jsonNode, List<String> elements)`
- `public static Map<String, Object> getAllUpdate(String prefix, String nodeKeys, ObjectNode objectNode)`

### `com.chery.cherycloud.core.mp.utils.PageUtil`

**源码**：`chery-dmp-starter-mybatis/src/main/java/com/chery/cherycloud/core/mp/utils/PageUtil.java`  ·  **模块**：`chery-dmp-starter-mybatis`

- `public static <T> Page<T> toPage(IPage<?> page, Class<T> target)`
- `public static <T> Page<T> toPage(IPage<?> page, List<T> records)`
- `public static <T, R> Page<R> toPage(IPage<T> page, Function<T, R> function)`

### `com.chery.cherycloud.core.oauth2.utils.OAuth2CodeUtil`

**源码**：`chery-dmp-core-auth/chery-dmp-core-oauth2/src/main/java/com/chery/cherycloud/core/oauth2/utils/OAuth2CodeUtil.java`  ·  **模块**：`chery-dmp-core-oauth2`

- `public static String codeKey(String code)`

### `com.chery.cherycloud.core.oauth2.utils.OAuth2ExceptionUtil`

**源码**：`chery-dmp-core-auth/chery-dmp-core-oauth2/src/main/java/com/chery/cherycloud/core/oauth2/utils/OAuth2ExceptionUtil.java`  ·  **模块**：`chery-dmp-core-oauth2`

- `public static void throwFromCode(int code)`

### `com.chery.cherycloud.core.oauth2.utils.OAuth2LogUtil`

**源码**：`chery-dmp-core-auth/chery-dmp-core-oauth2/src/main/java/com/chery/cherycloud/core/oauth2/utils/OAuth2LogUtil.java`  ·  **模块**：`chery-dmp-core-oauth2`

- `public static void logOAuth2Exception(OAuth2Exception ex, OAuth2Request request, boolean isProd)`

### `com.chery.cherycloud.core.oauth2.utils.OAuth2Util`

**源码**：`chery-dmp-core-auth/chery-dmp-core-oauth2/src/main/java/com/chery/cherycloud/core/oauth2/utils/OAuth2Util.java`  ·  **模块**：`chery-dmp-core-oauth2`

- `public static TokenInfo createAccessToken(OAuth2User user)`
- `public static TokenInfo createRefreshToken(OAuth2User user)`
- `public static TokenInfo createClientAccessToken(OAuth2User user)`
- `public static TokenInfo createImplicitAccessToken(OAuth2User user)`

### `com.chery.cherycloud.core.redis.pubsub.ChannelUtil`

**源码**：`chery-dmp-starter-redis/src/main/java/com/chery/cherycloud/core/redis/pubsub/ChannelUtil.java`  ·  **模块**：`chery-dmp-starter-redis`

- `public static Topic getTopic(String channel)`
- `public static boolean isPattern(String channel)`

### `com.chery.cherycloud.core.secure.utils.AuthUtil`

**源码**：`chery-dmp-core-auth/chery-dmp-starter-auth/src/main/java/com/chery/cherycloud/core/secure/utils/AuthUtil.java`  ·  **模块**：`chery-dmp-starter-auth`

- `public static UShareUser getUser()`
- `public static UShareUser getUser(String auth)`
- `public static UShareUser getUser(HttpServletRequest request)`
- `@SuppressWarnings("unchecked") public static UShareUser getUser(Claims claims)`
- `public static boolean isAdministrator()`
- `public static boolean isAdmin()`
- `public static boolean hasAuth()`
- `public static Long getUserId()`
- `public static Long getUserId(HttpServletRequest request)`
- `public static String getUserAccount()`
- `public static String getUserAccount(HttpServletRequest request)`
- `public static String getUserName()`
- `public static String getUserName(HttpServletRequest request)`
- `public static String getNickName()`
- `public static String getNickName(HttpServletRequest request)`
- `public static String getDeptId()`
- `public static String getDeptId(HttpServletRequest request)`
- `public static String getPostId()`
- `public static String getPostId(HttpServletRequest request)`
- `public static String getUserRole()`
- `public static String getUserRole(HttpServletRequest request)`
- `public static String getTenantId()`
- `public static String getTenantId(HttpServletRequest request)`
- `public static String getOauthId()`
- `public static String getOauthId(HttpServletRequest request)`
- `public static String getClientId()`
- `public static String getClientId(HttpServletRequest request)`
- `public static Kv getDetail()`
- `public static Kv getDetail(HttpServletRequest request)`
- `public static boolean userIncomplete()`
- `public static boolean userIncomplete(UShareUser user)`
- `public static boolean secureHeaderIncomplete()`
- `public static Claims getClaims(HttpServletRequest request)`
- `public static Claims getClaims(String auth)`
- `public static String getHeader()`
- `public static String getHeader(HttpServletRequest request)`
- `public static Claims parseJWT(String jsonWebToken)`
- `public static String getToken(String auth)`

### `com.chery.cherycloud.core.secure.utils.SecureUtil`

**源码**：`chery-dmp-core-auth/chery-dmp-core-secure/src/main/java/com/chery/cherycloud/core/secure/utils/SecureUtil.java`  ·  **模块**：`chery-dmp-core-secure`

- `public static TokenInfo createToken(Kv kv)`
- `public static TokenInfo createToken(Kv kv, Integer expire)`
- `public static TokenInfo createToken(Kv kv, Integer expire, String audience, String issuer)`
- `public static int getExpire()`
- `public static String getClientId()`
- `public static String getClientSecret()`
- `@SneakyThrows public static String[] extractAndDecodeAuthorization()`
- `public static String createSalt()`

### `com.chery.cherycloud.core.sharding.ShardingUtil`

**源码**：`chery-dmp-starter-sharding/src/main/java/com/chery/cherycloud/core/sharding/ShardingUtil.java`  ·  **模块**：`chery-dmp-starter-sharding`

- `@SneakyThrows public static DataSource createDataSource(String yamlConfig)`

### `com.chery.cherycloud.core.social.utils.SocialUtil`

**源码**：`chery-dmp-starter-social/src/main/java/com/chery/cherycloud/core/social/utils/SocialUtil.java`  ·  **模块**：`chery-dmp-starter-social`

- `public static AuthStateCache getAuthStateCache()`
- `public static AuthRequest getAuthRequest(String source, SocialProperties socialProperties)`

### `com.chery.cherycloud.core.tenant.TenantUtil`

**源码**：`chery-dmp-starter-tenant/src/main/java/com/chery/cherycloud/core/tenant/TenantUtil.java`  ·  **模块**：`chery-dmp-starter-tenant`

- `public static String getTenantId()`
- `public static <R> R use(String tenantId, Supplier<R> supplier)`
- `public static void use(String tenantId, Runnable runnable)`
- `public static Boolean isIgnore()`
- `public static <R> R ignore(Supplier<R> supplier)`
- `public static void ignore(Runnable runnable)`

### `com.chery.cherycloud.core.tenant.utils.ShardingUtil`

**源码**：`chery-dmp-starter-tenant-dynamic/src/main/java/com/chery/cherycloud/core/tenant/utils/ShardingUtil.java`  ·  **模块**：`chery-dmp-starter-tenant-dynamic`

- `@SneakyThrows public static DataSource createDataSource(String yamlConfig)`

### `com.chery.cherycloud.core.tool.geo.GeoUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/geo/GeoUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static double getDistance(double lon1, double lat1, double lon2, double lat2)`
- `public static double getGpsValue(int coordinate)`
- `public static String formatGeo(double value)`
- `public static boolean isOutOfChina(double lng, double lat)`
- `public static GeoPoint wgs84ToGcj02(double lon, double lat)`
- `public static GeoPoint wgs84ToBd09(double lon, double lat)`
- `public static GeoPoint gcj02ToWgs84(double lon, double lat)`
- `public static GeoPoint gcj02ToBd09(double lon, double lat)`
- `public static GeoPoint bd09ToGcj02(double lon, double lat)`
- `public static GeoPoint bd09toWgs84(double lon, double lat)`
- `public static GeoPoint wgs84ToMercator(double lon, double lat)`
- `public static GeoPoint mercatorToWgs84(double mercatorX, double mercatorY)`

### `com.chery.cherycloud.core.tool.jackson.JsonUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/jackson/JsonUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static <T> String toJson(T value)`
- `public static byte[] toJsonAsBytes(Object object)`
- `public static <T> T parse(String content, Class<T> valueType)`
- `public static <T> T parse(String content, TypeReference<T> typeReference)`
- `public static <T> T parse(byte[] bytes, Class<T> valueType)`
- `public static <T> T parse(byte[] bytes, TypeReference<T> typeReference)`
- `public static <T> T parse(InputStream in, Class<T> valueType)`
- `public static <T> T parse(InputStream in, TypeReference<T> typeReference)`
- `public static <T> List<T> parseArray(String content, Class<T> valueTypeRef)`
- `public static JsonNode readTree(String jsonString)`
- `public static JsonNode readTree(InputStream in)`
- `public static JsonNode readTree(byte[] content)`
- `public static JsonNode readTree(JsonParser jsonParser)`
- `@Nullable public static <T> T readValue(@Nullable byte[] content, Class<T> valueType)`
- `@Nullable public static <T> T readValue(@Nullable String jsonString, Class<T> valueType)`
- `@Nullable public static <T> T readValue(@Nullable InputStream in, Class<T> valueType)`
- `@Nullable public static <T> T readValue(@Nullable byte[] content, TypeReference<T> typeReference)`
- `@Nullable public static <T> T readValue(@Nullable String jsonString, TypeReference<T> typeReference)`
- `@Nullable public static <T> T readValue(@Nullable InputStream in, TypeReference<T> typeReference)`
- `@Nullable public static <T> T readValue(@Nullable byte[] content, JavaType javaType)`
- `@Nullable public static <T> T readValue(@Nullable String jsonString, JavaType javaType)`
- `@Nullable public static <T> T readValue(@Nullable InputStream in, JavaType javaType)`
- `@Nullable public static <T> T readValue(@Nullable Reader reader, JavaType javaType)`
- `public static JavaType getType(Class<?> clazz)`
- `public static MapType getMapType(Class<?> valueClass)`
- `public static MapType getMapType(Class<?> keyClass, Class<?> valueClass)`
- `public static CollectionLikeType getListType(Class<?> elementClass)`
- `public static <T> List<T> readList(@Nullable byte[] content, Class<T> elementClass)`
- `public static <T> List<T> readList(@Nullable InputStream content, Class<T> elementClass)`
- `public static <T> List<T> readList(@Nullable String content, Class<T> elementClass)`
- `public static <V> Map<String, V> readMap(@Nullable InputStream content, Class<?> valueClass)`
- `public static <V> Map<String, V> readMap(@Nullable Reader reader, Class<?> valueClass)`
- `public static <V> Map<String, V> readMap(@Nullable String content, Class<?> valueClass)`
- `public static <K, V> Map<K, V> readMap(@Nullable byte[] content, Class<?> keyClass, Class<?> valueClass)`
- `public static <K, V> Map<K, V> readMap(@Nullable InputStream content, Class<?> keyClass, Class<?> valueClass)`
- `public static <K, V> Map<K, V> readMap(@Nullable Reader reader, Class<?> keyClass, Class<?> valueClass)`
- `public static <K, V> Map<K, V> readMap(@Nullable String content, Class<?> keyClass, Class<?> valueClass)`
- `public static Map<String, Object> readMap(@Nullable byte[] content)`
- `public static Map<String, Object> readMap(@Nullable String content)`
- `public static Map<String, Object> readMap(@Nullable InputStream content)`
- `public static Map<String, Object> readMap(@Nullable Reader reader)`
- `public static <V> Map<String, V> readMap(@Nullable byte[] content, Class<?> valueClass)`
- `public static List<Map<String, Object>> readListMap(@Nullable String content)`
- `public static JavaType getParametricType(Class<?> parametrized, Class<?>... parameterClasses)`
- `public static JavaType getParametricType(Class<?> parametrized, JavaType... parameterTypes)`
- `public static <T> T convertValue(Object fromValue, Class<T> toValueType)`
- `public static <T> T convertValue(Object fromValue, JavaType toValueType)`
- `public static <T> T convertValue(Object fromValue, TypeReference<T> toValueTypeRef)`
- `public static <T> T treeToValue(TreeNode treeNode, Class<T> valueType)`
- `public static JsonNode valueToTree(@Nullable Object value)`
- `public static boolean canSerialize(@Nullable Object value)`
- `@SuppressWarnings("unchecked") public static Map<String, Object> toMap(String content)`
- `public static Map<String, Object> toMap(Object bean)`
- `public static <T> Map<String, T> toMap(String content, Class<T> valueTypeRef)`
- `public static <T> T toPojo(Map fromValue, Class<T> toValueType)`
- `public static ObjectMapper getInstance()`
- `public static ObjectMapper getInstance(UShareJacksonProperties properties)`

（内部类 `JsonUtil.JacksonObjectMapper`：`public ObjectMapper copy()`）

### `com.chery.cherycloud.core.tool.sensitive.SensitiveUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/sensitive/SensitiveUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static String process(String content)`
- `public static <T> T process(String content, Function<String, T> supplier)`
- `public static String process(String content, SensitiveConfig config)`
- `public static <T> T process(String content, SensitiveConfig config, Function<String, T> supplier)`
- `public static String process(String content, SensitiveType type)`
- `public static <T> T process(String content, SensitiveType type, Function<String, T> supplier)`
- `public static String process(String content, Set<SensitiveType> types)`
- `public static <T> T process(String content, Set<SensitiveType> types, Function<String, T> supplier)`
- `public static String processWithRegex(String content, String regex)`
- `public static <T> T processWithRegex(String content, String regex, Function<String, T> supplier)`
- `public static String processWithRegex(String content, String regex, String replacement)`
- `public static <T> T processWithRegex(String content, String regex, String replacement, Function<String, T> supplier)`
- `public static String processWithWords(String content, List<String> words)`
- `public static <T> T processWithWords(String content, List<String> words, Function<String, T> supplier)`
- `public static String processWithWords(String content, List<String> words, String replacement, boolean processLineByLine)`
- `public static <T> T processWithWords(String content, List<String> words, String replacement, boolean processLineByLine, Function<String, T> supplier)`

### `com.chery.cherycloud.core.tool.utils.AesUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/AesUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static String genAesKey()`
- `public static SecretKeySpec genMySqlAesKey(final byte[] key)`
- `public static SecretKeySpec genMySqlAesKey(final String key)`
- `public static String encryptToHex(String content, String aesTextKey)`
- `public static String encryptToHex(byte[] content, String aesTextKey)`
- `public static String encryptToBase64(String content, String aesTextKey)`
- `public static String encryptToBase64(byte[] content, String aesTextKey)`
- `public static byte[] encrypt(String content, String aesTextKey)`
- `public static byte[] encrypt(String content, Charset charset, String aesTextKey)`
- `public static byte[] encrypt(byte[] content, String aesTextKey)`
- `@Nullable public static String decryptFormHexToString(@Nullable String content, String aesTextKey)`
- `@Nullable public static byte[] decryptFormHex(@Nullable String content, String aesTextKey)`
- `public static byte[] decryptFormHex(byte[] content, String aesTextKey)`
- `@Nullable public static String decryptFormBase64ToString(@Nullable String content, String aesTextKey)`
- `@Nullable public static byte[] decryptFormBase64(@Nullable String content, String aesTextKey)`
- `public static byte[] decryptFormBase64(byte[] content, String aesTextKey)`
- `public static String decryptToString(byte[] content, String aesTextKey)`
- `public static byte[] decrypt(byte[] content, String aesTextKey)`
- `public static byte[] encrypt(byte[] content, byte[] aesKey)`
- `public static byte[] decrypt(byte[] encrypted, byte[] aesKey)`
- `public static byte[] encryptMysql(String input, String aesKey)`
- `public static <T> T encryptMysql(String input, String aesKey, Function<byte[], T> mapper)`
- `public static byte[] decryptMysql(String input, String aesKey)`
- `public static byte[] decryptMysql(String input, Function<String, byte[]> inputMapper, String aesKey)`
- `public static String decryptMysqlToString(String input, Function<String, byte[]> inputMapper, String aesKey)`
- `public static String decryptMysqlToString(String input, String aesKey)`

### `com.chery.cherycloud.core.tool.utils.Base64Util`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/Base64Util.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static String encode(String value)`
- `public static String encode(String value, Charset charset)`
- `public static String encodeUrlSafe(String value)`
- `public static String encodeUrlSafe(String value, Charset charset)`
- `public static String decode(String value)`
- `public static String decode(String value, Charset charset)`
- `public static String decodeUrlSafe(String value)`
- `public static String decodeUrlSafe(String value, Charset charset)`
- `public static byte[] encode(byte[] src)`
- `public static byte[] decode(byte[] src)`
- `public static byte[] encodeUrlSafe(byte[] src)`
- `public static byte[] decodeUrlSafe(byte[] src)`
- `public static String encodeToString(byte[] src)`
- `public static byte[] decodeFromString(String src)`
- `public static String encodeToUrlSafeString(byte[] src)`
- `public static byte[] decodeFromUrlSafeString(String src)`

### `com.chery.cherycloud.core.tool.utils.BeanUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/BeanUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `@SuppressWarnings("unchecked") public static <T> T newInstance(Class<?> clazz)`
- `public static <T> T newInstance(String clazzStr)`
- `@Nullable public static Object getProperty(@Nullable Object bean, String propertyName)`
- `public static void setProperty(Object bean, String propertyName, Object value)`
- `@SuppressWarnings("unchecked") @Nullable public static <T> T clone(@Nullable T source)`
- `@Nullable public static <T> T copy(@Nullable Object source, Class<T> clazz)`
- `@Nullable public static <T> T copy(@Nullable Object source, Class sourceClazz, Class<T> targetClazz)`
- `public static <T> List<T> copy(@Nullable Collection<?> sourceList, Class<T> targetClazz)`
- `public static void copy(@Nullable Object source, @Nullable Object targetBean)`
- `public static void copyNonNull(@Nullable Object source, @Nullable Object targetBean)`
- `@Nullable public static <T> T copyWithConvert(@Nullable Object source, Class<T> targetClazz)`
- `@Nullable public static <T> T copyWithConvert(@Nullable Object source, Class<?> sourceClazz, Class<T> targetClazz)`
- `public static <T> List<T> copyWithConvert(@Nullable Collection<?> sourceList, Class<T> targetClazz)`
- `@Nullable public static <T> T copyProperties(@Nullable Object source, Class<T> targetClazz) throws BeansException`
- `public static <T> List<T> copyProperties(@Nullable Collection<?> sourceList, Class<T> targetClazz) throws BeansException`
- `@SuppressWarnings("unchecked") public static Map<String, Object> toMap(@Nullable Object bean)`
- `public static <T> T toBean(Map<String, Object> beanMap, Class<T> valueType)`
- `@Nullable public static Object generator(@Nullable Object superBean, BeanProperty... props)`
- `public static Object generator(Class<?> superclass, BeanProperty... props)`

### `com.chery.cherycloud.core.tool.utils.ClassUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/ClassUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static MethodParameter getMethodParameter(Constructor<?> constructor, int parameterIndex)`
- `public static MethodParameter getMethodParameter(Method method, int parameterIndex)`
- `public static <A extends Annotation> A getAnnotation(Method method, Class<A> annotationType)`
- `public static <A extends Annotation> A getAnnotation(HandlerMethod handlerMethod, Class<A> annotationType)`
- `public static <A extends Annotation> boolean isAnnotated(Method method, Class<A> annotationType)`
- `public static <T> Set<String> getClassFieldNames(Class<T> clazz)`

### `com.chery.cherycloud.core.tool.utils.CollectionUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/CollectionUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static boolean isNotEmpty(@Nullable Collection<?> collection)`
- `public static boolean isNotEmpty(@Nullable Map<?, ?> map)`
- `public static <T> boolean contains(@Nullable T[] array, final T element)`
- `public static String[] concat(String[] one, String[] other)`
- `public static <T> T[] concat(T[] one, T[] other, Class<T> clazz)`
- `public static boolean isArray(Object obj)`
- `@SafeVarargs public static <E> Set<E> ofImmutableSet(E... es)`
- `@SafeVarargs public static <E> List<E> ofImmutableList(E... es)`
- `public static <E> List<E> toList(Iterable<E> elements)`
- `public static <K, V> Map<K, V> toMap(Object... keysValues)`

### `com.chery.cherycloud.core.tool.utils.ConvertUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/ConvertUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `@Nullable public static <T> T convert(@Nullable Object source, Class<T> targetType)`
- `@Nullable public static <T> T convert(@Nullable Object source, TypeDescriptor sourceType, TypeDescriptor targetType)`
- `@Nullable public static <T> T convert(@Nullable Object source, TypeDescriptor targetType)`

### `com.chery.cherycloud.core.tool.utils.DatatypeConverterUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/DatatypeConverterUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static byte[] parseHexBinary(String hexStr)`

### `com.chery.cherycloud.core.tool.utils.DateTimeUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/DateTimeUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static String formatDateTime(TemporalAccessor temporal)`
- `public static String formatDate(TemporalAccessor temporal)`
- `public static String formatTime(TemporalAccessor temporal)`
- `public static String format(TemporalAccessor temporal, String pattern)`
- `public static LocalDateTime parseDateTime(String dateStr, String pattern)`
- `public static LocalDateTime parseDateTime(String dateStr, DateTimeFormatter formatter)`
- `public static LocalDateTime parseDateTime(String dateStr)`
- `public static LocalDate parseDate(String dateStr, String pattern)`
- `public static LocalDate parseDate(String dateStr, DateTimeFormatter formatter)`
- `public static LocalDate parseDate(String dateStr)`
- `public static LocalTime parseTime(String dateStr, String pattern)`
- `public static LocalTime parseTime(String dateStr, DateTimeFormatter formatter)`
- `public static LocalTime parseTime(String dateStr)`
- `public static Instant toInstant(LocalDateTime dateTime)`
- `public static LocalDateTime toDateTime(Instant instant)`
- `public static Date toDate(LocalDateTime dateTime)`
- `public static Duration between(Temporal startInclusive, Temporal endExclusive)`
- `public static Period between(LocalDate startDate, LocalDate endDate)`

### `com.chery.cherycloud.core.tool.utils.DateUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/DateUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static Date now()`
- `public static Date plusYears(Date date, int yearsToAdd)`
- `public static Date plusMonths(Date date, int monthsToAdd)`
- `public static Date plusWeeks(Date date, int weeksToAdd)`
- `public static Date plusDays(Date date, long daysToAdd)`
- `public static Date plusHours(Date date, long hoursToAdd)`
- `public static Date plusMinutes(Date date, long minutesToAdd)`
- `public static Date plusSeconds(Date date, long secondsToAdd)`
- `public static Date plusMillis(Date date, long millisToAdd)`
- `public static Date plusNanos(Date date, long nanosToAdd)`
- `public static Date plus(Date date, TemporalAmount amount)`
- `public static Date minusYears(Date date, int years)`
- `public static Date minusMonths(Date date, int months)`
- `public static Date minusWeeks(Date date, int weeks)`
- `public static Date minusDays(Date date, long days)`
- `public static Date minusHours(Date date, long hours)`
- `public static Date minusMinutes(Date date, long minutes)`
- `public static Date minusSeconds(Date date, long seconds)`
- `public static Date minusMillis(Date date, long millis)`
- `public static Date minusNanos(Date date, long nanos)`
- `public static Date minus(Date date, TemporalAmount amount)`
- `public static String formatDateTime(Date date)`
- `public static String formatDateTimeMini(Date date)`
- `public static String formatDate(Date date)`
- `public static String formatTime(Date date)`
- `public static String format(Date date, String pattern)`
- `public static String formatDateTime(TemporalAccessor temporal)`
- `public static String formatDateTimeMini(TemporalAccessor temporal)`
- `public static String formatDate(TemporalAccessor temporal)`
- `public static String formatTime(TemporalAccessor temporal)`
- `public static String format(TemporalAccessor temporal, String pattern)`
- `public static Date parse(String dateStr, String pattern)`
- `public static Date parse(String dateStr, ConcurrentDateFormat format)`
- `public static <T> T parse(String dateStr, String pattern, TemporalQuery<T> query)`
- `public static Instant toInstant(LocalDateTime dateTime)`
- `public static LocalDateTime toDateTime(Instant instant)`
- `public static Date toDate(LocalDateTime dateTime)`
- `public static Date toDate(final LocalDate localDate)`
- `public static Calendar toCalendar(final LocalDateTime localDateTime)`
- `public static long toMilliseconds(final LocalDateTime localDateTime)`
- `public static long toMilliseconds(LocalDate localDate)`
- `public static LocalDateTime fromCalendar(final Calendar calendar)`
- `public static LocalDateTime fromInstant(final Instant instant)`
- `public static LocalDateTime fromDate(final Date date)`
- `public static LocalDateTime fromMilliseconds(final long milliseconds)`
- `public static Duration between(Temporal startInclusive, Temporal endExclusive)`
- `public static Period between(LocalDate startDate, LocalDate endDate)`
- `public static Duration between(Date startDate, Date endDate)`
- `public static String secondToTime(Long second)`
- `public static String today()`
- `public static String time()`
- `public static Integer hour()`

### `com.chery.cherycloud.core.tool.utils.DesUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/DesUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static String genDesKey()`
- `public static String encryptToHex(byte[] data, String password)`
- `@Nullable public static String encryptToHex(@Nullable String data, String password)`
- `@Nullable public static String decryptFormHex(@Nullable String data, String password)`
- `public static String encryptToBase64(byte[] data, String password)`
- `@Nullable public static String encryptToBase64(@Nullable String data, String password)`
- `public static byte[] decryptFormBase64(byte[] data, String password)`
- `@Nullable public static String decryptFormBase64(@Nullable String data, String password)`
- `public static byte[] encrypt(byte[] data, byte[] desKey)`
- `public static byte[] encrypt(byte[] data, String desKey)`
- `public static byte[] decrypt(byte[] data, byte[] desKey)`
- `public static byte[] decrypt(byte[] data, String desKey)`

### `com.chery.cherycloud.core.tool.utils.DesensitizationUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/DesensitizationUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `@Nullable public static String chineseName(@Nullable final String fullName)`
- `@Nullable public static String idCardNum(@Nullable final String id)`
- `@Nullable public static String phoneNo(@Nullable final String num)`
- `@Nullable public static String mobileNo(@Nullable final String num)`
- `@Nullable public static String address(@Nullable final String address, final int sensitiveSize)`
- `@Nullable public static String email(@Nullable final String email)`
- `@Nullable public static String bankCard(@Nullable final String cardNum)`
- `@Nullable public static String cnApsCode(@Nullable final String code)`
- `@Nullable public static String right(@Nullable final String sensitiveStr)`
- `@Nullable public static String left(@Nullable final String sensitiveStr)`
- `@Nullable public static String middle(@Nullable final String sensitiveStr)`
- `@Nullable public static String all(@Nullable final String sensitiveStr)`
- `@Nullable public static String sensitive(@Nullable String str, int fromIndex, int lastSize)`
- `@Nullable public static String sensitive(@Nullable String str, int fromIndex, int lastSize, int padSize)`
- `@Nullable public static String sensitive(@Nullable String str, int fromIndex, int lastSize, char padChar)`
- `@Nullable public static String sensitive(@Nullable String str, int fromIndex, int lastSize, char padChar, int padSize)`

### `com.chery.cherycloud.core.tool.utils.DigestUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/DigestUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static String md5Hex(final String data)`
- `public static String md5Hex(final byte[] bytes)`
- `public static String sha1Hex(String data)`
- `public static String sha1Hex(final byte[] bytes)`
- `public static String sha224Hex(String data)`
- `public static String sha224Hex(final byte[] bytes)`
- `public static String sha256Hex(String data)`
- `public static String sha256Hex(final byte[] bytes)`
- `public static String sha384Hex(String data)`
- `public static String sha384Hex(final byte[] bytes)`
- `public static String sha512Hex(String data)`
- `public static String sha512Hex(final byte[] bytes)`
- `public static String digestHex(String algorithm, byte[] bytes)`
- `public static String hmacMd5Hex(String data, String key)`
- `public static String hmacMd5Hex(final byte[] bytes, String key)`
- `public static String hmacSha1Hex(String data, String key)`
- `public static String hmacSha1Hex(final byte[] bytes, String key)`
- `public static String hmacSha224Hex(String data, String key)`
- `public static String hmacSha224Hex(final byte[] bytes, String key)`
- `public static byte[] hmacSha256(String data, String key)`
- `public static byte[] hmacSha256(final byte[] bytes, String key)`
- `public static String hmacSha256Hex(String data, String key)`
- `public static String hmacSha256Hex(final byte[] bytes, String key)`
- `public static String hmacSha384Hex(String data, String key)`
- `public static String hmacSha384Hex(final byte[] bytes, String key)`
- `public static String hmacSha512Hex(String data, String key)`
- `public static String hmacSha512Hex(final byte[] bytes, String key)`
- `public static String digestHMacHex(String algorithm, final byte[] bytes, String key)`
- `public static byte[] digestHMac(String algorithm, final byte[] bytes, String key)`
- `public static String encodeHex(byte[] bytes)`
- `public static byte[] decodeHex(final String hexStr)`
- `public static boolean slowEquals(@Nullable String a, @Nullable String b)`
- `public static boolean slowEquals(@Nullable byte[] a, @Nullable byte[] b)`
- `public static String hex(String data)`
- `public static String encrypt(String data)`

### `com.chery.cherycloud.core.tool.utils.Exceptions`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/Exceptions.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static RuntimeException unchecked(Throwable e)`
- `public static Throwable unwrap(Throwable wrapped)`
- `public static String getStackTraceAsString(Throwable ex)`

### `com.chery.cherycloud.core.tool.utils.FileUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/FileUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `@Override public boolean accept(File pathname)`
- `public static List<File> list(String path)`
- `public static List<File> list(String path, final String fileNamePattern)`
- `public static List<File> list(String path, FileFilter filter)`
- `public static List<File> list(File file)`
- `public static List<File> list(File file, final String fileNamePattern)`
- `public static List<File> list(File file, FileFilter filter)`
- `public static String getFileExtension(String fullName)`
- `public static String getNameWithoutExtension(String fullName)`
- `public static String getTempDirPath()`
- `public static File getTempDir()`
- `public static String readToString(final File file)`
- `public static String readToString(final File file, final Charset encoding)`
- `public static byte[] readToByteArray(final File file)`
- `public static void writeToFile(final File file, final String data)`
- `public static void writeToFile(final File file, final String data, final boolean append)`
- `public static void writeToFile(final File file, final String data, final Charset encoding)`
- `public static void writeToFile(final File file, final String data, final Charset encoding, final boolean append)`
- `public static void toFile(MultipartFile multipartFile, final File file)`
- `public static void toFile(InputStream in, final File file)`
- `public static void moveFile(final File srcFile, final File destFile) throws IOException`
- `public static boolean deleteQuietly(@Nullable final File file)`

### `com.chery.cherycloud.core.tool.utils.Func`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/Func.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static <T> T requireNotNull(T obj)`
- `public static <T> T requireNotNull(T obj, String message)`
- `public static <T> T requireNotNull(T obj, Supplier<String> messageSupplier)`
- `public static boolean isNull(@Nullable Object obj)`
- `public static boolean notNull(@Nullable Object obj)`
- `public static String firstCharToLower(String str)`
- `public static String firstCharToUpper(String str)`
- `public static boolean isBlank(@Nullable final CharSequence cs)`
- `public static boolean isNotBlank(@Nullable final CharSequence cs)`
- `public static boolean isAnyBlank(final CharSequence... css)`
- `public static boolean isNoneBlank(final CharSequence... css)`
- `public static boolean isArray(@Nullable Object obj)`
- `public static boolean isEmpty(@Nullable Object obj)`
- `public static boolean isNotEmpty(@Nullable Object obj)`
- `public static boolean isEmpty(@Nullable Object[] array)`
- `public static boolean isNotEmpty(@Nullable Object[] array)`
- `public static boolean hasEmpty(Object... os)`
- `public static boolean isAllEmpty(Object... os)`
- `public static String format(@Nullable String message, @Nullable Map<String, ?> params)`
- `public static String format(@Nullable String message, @Nullable Object... arguments)`
- `public static String format(long nanos)`
- `public static boolean equals(Object obj1, Object obj2)`
- `public static boolean equalsSafe(@Nullable Object o1, @Nullable Object o2)`
- `public static <T> boolean contains(@Nullable T[] array, final T element)`
- `public static boolean contains(@Nullable Iterator<?> iterator, Object element)`
- `public static boolean contains(@Nullable Enumeration<?> enumeration, Object element)`
- `@SafeVarargs public static <E> Set<E> ofImmutableSet(E... es)`
- `@SafeVarargs public static <E> List<E> ofImmutableList(E... es)`
- `public static String toStr(Object str)`
- `public static String toStr(Object str, String defaultValue)`
- `public static String toStrWithEmpty(Object str, String defaultValue)`
- `public static boolean isNumeric(final CharSequence cs)`
- `public static int toInt(final Object str)`
- `public static int toInt(@Nullable final Object str, final int defaultValue)`
- `public static long toLong(final Object str)`
- `public static long toLong(@Nullable final Object str, final long defaultValue)`
- `public static Double toDouble(Object value)`
- `public static Double toDouble(Object value, Double defaultValue)`
- `public static Float toFloat(Object value)`
- `public static Float toFloat(Object value, Float defaultValue)`
- `public static Boolean toBoolean(Object value)`
- `public static Boolean toBoolean(Object value, Boolean defaultValue)`
- `public static Integer[] toIntArray(String str)`
- `public static Integer[] toIntArray(String split, String str)`
- `public static List<Integer> toIntList(String str)`
- `public static List<Integer> toIntList(String split, String str)`
- `public static Integer firstInt(String str)`
- `public static Integer firstInt(String split, String str)`
- `public static Long[] toLongArray(String str)`
- `public static Long[] toLongArray(String split, String str)`
- `public static List<Long> toLongList(String str)`
- `public static List<Long> toLongList(String split, String str)`
- `public static Long firstLong(String str)`
- `public static Long firstLong(String split, String str)`
- `public static String[] toStrArray(String str)`
- `public static String[] toStrArray(String split, String str)`
- `public static List<String> toStrList(String str)`
- `public static List<String> toStrList(String split, String str)`
- `public static String firstStr(String str)`
- `public static String firstStr(String split, String str)`
- `public static String to62String(long num)`
- `public static String join(Collection<?> coll)`
- `public static String join(Collection<?> coll, String delim)`
- `public static String join(Object[] arr)`
- `public static String join(Object[] arr, String delim)`
- `public static List<String> split(CharSequence str, char separator)`
- `public static List<String> splitTrim(CharSequence str, char separator)`
- `public static List<String> splitTrim(CharSequence str, CharSequence separator)`
- `public static String[] split(@Nullable String str, @Nullable String delimiter)`
- `public static String[] splitTrim(@Nullable String str, @Nullable String delimiter)`
- `public static boolean simpleMatch(@Nullable String pattern, @Nullable String str)`
- `public static boolean simpleMatch(@Nullable String[] patterns, String str)`
- `public static String randomUUID()`
- `public static String escapeHtml(String html)`
- `public static String random(int count)`
- `public static String random(int count, RandomType randomType)`
- `public static String md5Hex(final String data)`
- `public static String md5Hex(final byte[] bytes)`
- `public static String sha1Hex(String data)`
- `public static String sha1Hex(final byte[] bytes)`
- `public static String sha224Hex(String data)`
- `public static String sha224Hex(final byte[] bytes)`
- `public static String sha256Hex(String data)`
- `public static String sha256Hex(final byte[] bytes)`
- `public static String sha384Hex(String data)`
- `public static String sha384Hex(final byte[] bytes)`
- `public static String sha512Hex(String data)`
- `public static String sha512Hex(final byte[] bytes)`
- `public static String hmacMd5Hex(String data, String key)`
- `public static String hmacMd5Hex(final byte[] bytes, String key)`
- `public static String hmacSha1Hex(String data, String key)`
- `public static String hmacSha1Hex(final byte[] bytes, String key)`
- `public static String hmacSha224Hex(String data, String key)`
- `public static String hmacSha224Hex(final byte[] bytes, String key)`
- `public static String hmacSha256Hex(String data, String key)`
- `public static String hmacSha256Hex(final byte[] bytes, String key)`
- `public static String hmacSha384Hex(String data, String key)`
- `public static String hmacSha384Hex(final byte[] bytes, String key)`
- `public static String hmacSha512Hex(String data, String key)`
- `public static String hmacSha512Hex(final byte[] bytes, String key)`
- `public static String encodeHex(byte[] bytes)`
- `public static byte[] decodeHex(final String hexString)`
- `public static String encodeBase64(String value)`
- `public static String encodeBase64(String value, Charset charset)`
- `public static String encodeBase64UrlSafe(String value)`
- `public static String encodeBase64UrlSafe(String value, Charset charset)`
- `public static String decodeBase64(String value)`
- `public static String decodeBase64(String value, Charset charset)`
- `public static String decodeBase64UrlSafe(String value)`
- `public static String decodeBase64UrlSafe(String value, Charset charset)`
- `public static void closeQuietly(@Nullable Closeable closeable)`
- `public static String readToString(InputStream input)`
- `public static String readToString(@Nullable InputStream input, Charset charset)`
- `public static byte[] readToByteArray(@Nullable InputStream input)`
- `public static String readToString(final File file)`
- `public static String readToString(File file, Charset encoding)`
- `public static byte[] readToByteArray(File file)`
- `public static String toJson(Object object)`
- `public static byte[] toJsonAsBytes(Object object)`
- `public static JsonNode readTree(String jsonString)`
- `public static JsonNode readTree(InputStream in)`
- `public static JsonNode readTree(byte[] content)`
- `public static JsonNode readTree(JsonParser jsonParser)`
- `public static <T> T readJson(byte[] bytes, Class<T> valueType)`
- `public static <T> T readJson(String jsonString, Class<T> valueType)`
- `public static <T> T readJson(InputStream in, Class<T> valueType)`
- `public static <T> T readJson(byte[] bytes, TypeReference<T> typeReference)`
- `public static <T> T readJson(String jsonString, TypeReference<T> typeReference)`
- `public static <T> T readJson(InputStream in, TypeReference<T> typeReference)`
- `public static String urlEncode(String source)`
- `public static String urlEncode(String source, Charset charset)`
- `public static String urlDecode(String source)`
- `public static String urlDecode(String source, Charset charset)`
- `public static String formatDateTime(Date date)`
- `public static String formatDate(Date date)`
- `public static String formatTime(Date date)`
- `public static String format(Object object, String pattern)`
- `public static Date parseDate(String dateStr, String pattern)`
- `public static Date parse(String dateStr, ConcurrentDateFormat format)`
- `public static String formatDateTime(TemporalAccessor temporal)`
- `public static String formatDate(TemporalAccessor temporal)`
- `public static String formatTime(TemporalAccessor temporal)`
- `public static LocalDateTime parseDateTime(String dateStr, DateTimeFormatter formatter)`
- `public static LocalDateTime parseDateTime(String dateStr)`
- `public static LocalDate parseDate(String dateStr, DateTimeFormatter formatter)`
- `public static LocalDate parseDate(String dateStr)`
- `public static LocalTime parseTime(String dateStr, DateTimeFormatter formatter)`
- `public static LocalTime parseTime(String dateStr)`
- `public static Duration between(Temporal startInclusive, Temporal endExclusive)`
- `public static Duration between(Date startDate, Date endDate)`
- `@Nullable public static <T> T convert(@Nullable Object source, Class<T> targetType)`
- `@Nullable public static <T> T convert(@Nullable Object source, TypeDescriptor sourceType, TypeDescriptor targetType)`
- `@Nullable public static <T> T convert(@Nullable Object source, TypeDescriptor targetType)`
- `public static MethodParameter getMethodParameter(Constructor<?> constructor, int parameterIndex)`
- `public static MethodParameter getMethodParameter(Method method, int parameterIndex)`
- `@Nullable public static <A extends Annotation> A getAnnotation(AnnotatedElement annotatedElement, Class<A> annotationType)`
- `@Nullable public static <A extends Annotation> A getAnnotation(Method method, Class<A> annotationType)`
- `@Nullable public static <A extends Annotation> A getAnnotation(HandlerMethod handlerMethod, Class<A> annotationType)`
- `@SuppressWarnings("unchecked") public static <T> T newInstance(Class<?> clazz)`
- `public static <T> T newInstance(String clazzStr)`
- `@Nullable public static Object getProperty(@Nullable Object bean, String propertyName)`
- `public static void setProperty(Object bean, String propertyName, Object value)`
- `@Nullable public static <T> T clone(@Nullable T source)`
- `@Nullable public static <T> T copy(@Nullable Object source, Class<T> clazz)`
- `public static void copy(@Nullable Object source, @Nullable Object targetBean)`
- `public static void copyNonNull(@Nullable Object source, @Nullable Object targetBean)`
- `@Nullable public static <T> T copyWithConvert(@Nullable Object source, Class<T> clazz)`
- `public static <T> List<T> copy(@Nullable Collection<?> sourceList, Class<T> targetClazz)`
- `public static <T> List<T> copyWithConvert(@Nullable Collection<?> sourceList, Class<T> targetClazz)`
- `@Nullable public static <T> T copyProperties(@Nullable Object source, Class<T> clazz) throws BeansException`
- `public static <T> List<T> copyProperties(@Nullable Collection<?> sourceList, Class<T> targetClazz) throws BeansException`
- `public static Map<String, Object> toMap(@Nullable Object bean)`
- `public static <T> T toBean(Map<String, Object> beanMap, Class<T> valueType)`

### `com.chery.cherycloud.core.tool.utils.HexUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/HexUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static byte[] encode(byte[] data)`
- `public static byte[] encode(byte[] data, boolean toLowerCase)`
- `public static String encodeToString(byte[] data, boolean toLowerCase)`
- `public static String encodeToString(byte[] data)`
- `public static String encodeToString(byte[] data, Charset charset)`
- `@Nullable public static String encodeToString(@Nullable String data)`
- `public static byte[] decode(String data)`
- `public static byte[] decode(String data, Charset charset)`
- `public static String decodeToString(byte[] data)`
- `@Nullable public static String decodeToString(@Nullable String data)`
- `public static byte[] decode(byte[] data)`

### `com.chery.cherycloud.core.tool.utils.ImageUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/ImageUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static byte[] toByteArray(BufferedImage src, String type) throws IOException`
- `public static BufferedImage readImage(String srcImageFile)`
- `public static BufferedImage readImage(File srcImageFile)`
- `public static BufferedImage readImage(InputStream srcInputStream)`
- `public static BufferedImage readImage(URL url)`
- `public static void zoomScale(BufferedImage src, OutputStream output, String type, double scale, boolean flag)`
- `public static void zoomFixed(BufferedImage src, OutputStream output, String type, int height, int width, boolean bb, Color fillColor)`
- `public static void crop(BufferedImage src, OutputStream output, String type, int x, int y, int width, int height)`
- `public static void sliceWithNumber(BufferedImage src, IMultiOutputStream mos, String type, int prows, int pcols)`
- `public static void sliceWithSize(BufferedImage src, IMultiOutputStream mos, String type, int pdestWidth, int pdestHeight)`
- `public static void convert(BufferedImage src, OutputStream output, String formatName)`
- `public static void gray(BufferedImage src, OutputStream output, String type)`
- `public static void textStamp(BufferedImage src, OutputStream output, String type, String text, Font font, Color color , int position, int x, int y, float alpha)`
- `public static void imageStamp(BufferedImage src, OutputStream output, String type, BufferedImage stamp , int position, int x, int y, float alpha)`
- `public static int calcTextWidth(String text)`
- `public static String defaultString(String str, String defaultStr)`

### `com.chery.cherycloud.core.tool.utils.IoUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/IoUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static void closeQuietly(@Nullable Closeable closeable)`
- `public static String readToString(InputStream input)`
- `public static String readToString(@Nullable InputStream input, Charset charset)`
- `public static byte[] readToByteArray(@Nullable InputStream input)`
- `public static void write(@Nullable final String data, final OutputStream output, final Charset encoding) throws IOException`

### `com.chery.cherycloud.core.tool.utils.MultipartUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/MultipartUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static List<MultipartFile> extractMultipartFiles(HttpServletRequest request)`

### `com.chery.cherycloud.core.tool.utils.NumberUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/NumberUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static int toInt(final String str)`
- `public static int toInt(@Nullable final String str, final int defaultValue)`
- `public static long toLong(final String str)`
- `public static long toLong(@Nullable final String str, final long defaultValue)`
- `public static Double toDouble(String value)`
- `public static Double toDouble(@Nullable String value, Double defaultValue)`
- `public static Float toFloat(String value)`
- `public static Float toFloat(@Nullable String value, Float defaultValue)`
- `public static String to62String(long i)`
- `public static int parseFirstInt(String str)`

### `com.chery.cherycloud.core.tool.utils.ObjectUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/ObjectUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static boolean isNotEmpty(@Nullable Object obj)`

### `com.chery.cherycloud.core.tool.utils.PathUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/PathUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `@Nullable public static String getJarPath()`
- `@Nullable public static String toFilePath(@Nullable URL url)`

### `com.chery.cherycloud.core.tool.utils.PlaceholderUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/PlaceholderUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static PlaceholderUtil getDefaultResolver()`
- `public static PlaceholderUtil getResolver(String placeholderPrefix, String placeholderSuffix)`
- `public String resolve(String content, String... values)`
- `public String resolve(String content, Object[] values)`
- `public String resolveByRule(String content, Function<String, String> rule)`
- `public String resolveByMap(String content, final Map<String, Object> valueMap)`
- `public String resolveByProperties(String content, final Properties properties)`

### `com.chery.cherycloud.core.tool.utils.ProtostuffUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/ProtostuffUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `@SuppressWarnings("unchecked") public static <T> byte[] serialize(T obj)`
- `public static <T> T deserialize(byte[] data, Class<T> clazz)`

### `com.chery.cherycloud.core.tool.utils.ReflectUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/ReflectUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static PropertyDescriptor[] getBeanGetters(Class type)`
- `public static PropertyDescriptor[] getBeanSetters(Class type)`
- `public static PropertyDescriptor[] getPropertiesHelper(Class type, boolean read, boolean write)`
- `@Nullable public static Property getProperty(Class<?> propertyType, String propertyName)`
- `public static Property getProperty(Class<?> propertyType, PropertyDescriptor propertyDescriptor, String propertyName)`
- `@Nullable public static TypeDescriptor getTypeDescriptor(Class<?> propertyType, String propertyName)`
- `public static TypeDescriptor getTypeDescriptor(Class<?> propertyType, PropertyDescriptor propertyDescriptor, String propertyName)`
- `@Nullable public static Field getField(Class<?> clazz, String fieldName)`
- `@Nullable public static <T extends Annotation> T getAnnotation(Class<?> clazz, String fieldName, Class<T> annotationClass)`

### `com.chery.cherycloud.core.tool.utils.RegexUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/RegexUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static boolean match(String regex, String beTestString)`
- `public static boolean find(String regex, String beTestString)`
- `@Nullable public static String findResult(String regex, String beFoundString)`

### `com.chery.cherycloud.core.tool.utils.ResourceUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/ResourceUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static Resource getResource(String resourceLocation) throws IOException`

### `com.chery.cherycloud.core.tool.utils.RsaUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/RsaUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static KeyPair genKeyPair()`
- `public static KeyPair genKeyPair(int keySize)`
- `public static PrivateKey generatePrivateKey(String modulus, String exponent)`
- `public static PrivateKey generatePrivateKey(BigInteger modulus, BigInteger exponent)`
- `public static PublicKey generatePublicKey(String modulus, String exponent)`
- `public static PublicKey generatePublicKey(BigInteger modulus, BigInteger exponent)`
- `public static PublicKey getPublicKey(String base64PubKey)`
- `public static String getPublicKeyToBase64(String base64PubKey)`
- `public static PrivateKey getPrivateKey(String base64PriKey)`
- `public static String getKeyString(Key key)`
- `public static String getPrivateKeyToBase64(String base64PriKey)`
- `public static byte[] encrypt(String base64PublicKey, byte[] data)`
- `public static byte[] encrypt(PublicKey publicKey, byte[] data)`
- `public static byte[] encryptByPrivateKey(String base64PrivateKey, byte[] data)`
- `public static String encryptByPrivateKeyToBase64(String base64PrivateKey, byte[] data)`
- `public static byte[] encryptByPrivateKey(PrivateKey privateKey, byte[] data)`
- `@Nullable public static String encryptToBase64(String base64PublicKey, @Nullable String data)`
- `public static byte[] decrypt(String base64PrivateKey, byte[] data)`
- `public static byte[] decryptByPublicKey(String base64publicKey, byte[] data)`
- `public static byte[] decrypt(PrivateKey privateKey, byte[] data)`
- `public static byte[] decryptByPublicKey(PublicKey publicKey, byte[] data)`
- `public static byte[] decryptByPublicKeyFromBase64(String base64PublicKey, byte[] base64Data)`
- `@Nullable public static String decryptFromBase64(String base64PrivateKey, @Nullable String base64Data)`
- `public static byte[] decryptFromBase64(String base64PrivateKey, byte[] base64Data)`
- `@Nullable public static String decryptByPublicKeyFromBase64(String base64PublicKey, @Nullable String base64Data)`

### `com.chery.cherycloud.core.tool.utils.RuntimeUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/RuntimeUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static int getPid()`
- `public static Duration getUpTime()`
- `public static String getJvmArguments()`
- `public static int getCpuNum()`

### `com.chery.cherycloud.core.tool.utils.SM2Util`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/SM2Util.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static AsymmetricCipherKeyPair generateKeyPair()`
- `public static byte[] encrypt(String input, String publicKey)`
- `public static byte[] encrypt(String input, ECPublicKeyParameters publicKey)`
- `public static String decrypt(String encrypted, String privateKey)`
- `public static String decrypt(byte[] encrypted, String privateKey)`
- `public static String decrypt(byte[] encrypted, ECPrivateKeyParameters privateKey)`
- `public static String decrypt(String encrypted, String publicKey, String privateKey)`
- `public static byte[] sign(String input, String privateKey)`
- `public static byte[] sign(String input, ECPrivateKeyParameters privateKey)`
- `public static boolean verify(String input, byte[] signature, String publicKey)`
- `public static boolean verify(String input, byte[] signature, ECPublicKeyParameters publicKey)`
- `public static String getPublicKeyString(AsymmetricCipherKeyPair keyPair)`
- `public static String getPrivateKeyString(AsymmetricCipherKeyPair keyPair)`
- `public static ECPublicKeyParameters stringToPublicKey(String data)`
- `public static ECPrivateKeyParameters stringToPrivateKey(String data)`

### `com.chery.cherycloud.core.tool.utils.SpringUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/SpringUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `@Override public void setApplicationContext(@Nullable ApplicationContext context) throws BeansException`
- `public static <T> T getBean(Class<T> clazz)`
- `public static <T> T getBean(String beanId)`
- `public static <T> T getBean(String beanName, Class<T> clazz)`
- `public static ApplicationContext getContext()`
- `@SneakyThrows public static void publishEvent(ApplicationEvent event)`

### `com.chery.cherycloud.core.tool.utils.StreamUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/StreamUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static <T> Stream<T> stream(Iterable<T> iterable)`
- `public static <T> Stream<T> stream(Iterator<T> iterator)`
- `public static <T> Stream<T> stream(Optional<T> optional)`
- `public static IntStream stream(OptionalInt optional)`
- `public static LongStream stream(OptionalLong optional)`
- `public static DoubleStream stream(OptionalDouble optional)`
- `public static <A, B, R> Stream<R> zip(Stream<A> streamA, Stream<B> streamB, BiFunction<? super A, ? super B, R> function)`
- `public static <A, B> void forEachPair(Stream<A> streamA, Stream<B> streamB, BiConsumer<? super A, ? super B> consumer)`
- `public static <T, R> Stream<R> mapWithIndex(Stream<T> stream, FunctionWithIndex<? super T, ? extends R> function)`
- `public static <R> Stream<R> mapWithIndex(IntStream stream, IntFunctionWithIndex<R> function)`
- `public static <R> Stream<R> mapWithIndex(LongStream stream, LongFunctionWithIndex<R> function)`
- `public static <R> Stream<R> mapWithIndex(DoubleStream stream, DoubleFunctionWithIndex<R> function)`
- `public static <T> Optional<T> findLast(Stream<T> stream)`
- `public static OptionalInt findLast(IntStream stream)`
- `public static OptionalLong findLast(LongStream stream)`
- `public static OptionalDouble findLast(DoubleStream stream)`
- `public static <T> T uncheckedCastNullableTToT(T t)`

（说明：`zip` / `mapWithIndex` 等实现中还包含匿名 `Spliterator` 的 `@Override` 方法，属内部实现，未单独列出。）

### `com.chery.cherycloud.core.tool.utils.StringUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/StringUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static boolean isBlank(final CharSequence cs)`
- `public static boolean isNotBlank(final CharSequence cs)`
- `public static boolean isAnyBlank(final CharSequence... css)`
- `public static boolean isNoneBlank(final CharSequence... css)`
- `public static boolean isAllBlank(final CharSequence... css)`
- `public static boolean isNumeric(final CharSequence cs)`
- `public static String format(@Nullable String message, @Nullable Map<String, ?> params)`
- `public static String format(@Nullable String message, @Nullable Object... arguments)`
- `public static String format(long nanos)`
- `public static String join(Collection<?> coll)`
- `public static String join(Collection<?> coll, String delim)`
- `public static String join(Object[] arr)`
- `public static String join(Object[] arr, String delim)`
- `public static boolean simpleMatch(@Nullable String pattern, @Nullable String str)`
- `public static boolean simpleMatch(@Nullable String[] patterns, String str)`
- `public static String randomUUID()`
- `public static String escapeHtml(String html)`
- `public static String cleanChars(String txt)`
- `@Nullable public static String cleanText(@Nullable String txt)`
- `@Nullable public static String cleanIdentifier(@Nullable String param)`
- `public static String random(int count)`
- `public static String random(int count, RandomType randomType)`
- `public static String indexedFormat(CharSequence pattern, Object... arguments)`
- `public static String format(CharSequence template, Map<?, ?> map)`
- `public static List<String> split(CharSequence str, char separator, int limit)`
- `public static String[] splitTrim(@Nullable String str, @Nullable String delimiter)`
- `public static List<String> splitTrim(CharSequence str, char separator)`
- `public static List<String> splitTrim(CharSequence str, CharSequence separator)`
- `public static List<String> splitTrim(CharSequence str, char separator, int limit)`
- `public static List<String> splitTrim(CharSequence str, CharSequence separator, int limit)`
- `public static List<String> split(CharSequence str, char separator, boolean isTrim, boolean ignoreEmpty)`
- `public static List<String> split(CharSequence str, char separator, int limit, boolean isTrim, boolean ignoreEmpty)`
- `public static List<String> split(CharSequence str, CharSequence separator, int limit, boolean isTrim, boolean ignoreEmpty)`
- `public static String[] split(CharSequence str, CharSequence separator)`
- `public static String[] split(CharSequence str, int len)`
- `public static boolean contains(CharSequence str, char searchChar)`
- `public static boolean containsAny(CharSequence str, CharSequence... testStrs)`
- `public static String getContainsStr(CharSequence str, CharSequence... testStrs)`
- `public static boolean containsIgnoreCase(CharSequence str, CharSequence testStr)`
- `public static boolean containsAnyIgnoreCase(CharSequence str, CharSequence... testStrs)`
- `public static String getContainsStrIgnoreCase(CharSequence str, CharSequence... testStrs)`
- `public static String sub(CharSequence str, int fromIndex, int toIndex)`
- `public static String subBefore(CharSequence string, CharSequence separator, boolean isLastSeparator)`
- `public static String subAfter(CharSequence string, CharSequence separator, boolean isLastSeparator)`
- `public static String subBetween(CharSequence str, CharSequence before, CharSequence after)`
- `public static String subBetween(CharSequence str, CharSequence beforeAndAfter)`
- `public static String removePrefix(CharSequence str, CharSequence prefix)`
- `public static String removePrefixIgnoreCase(CharSequence str, CharSequence prefix)`
- `public static String removeSuffix(CharSequence str, CharSequence suffix)`
- `public static String removeSufAndLowerFirst(CharSequence str, CharSequence suffix)`
- `public static String removeSuffixIgnoreCase(CharSequence str, CharSequence suffix)`
- `public static String firstCharToLower(String str)`
- `public static String firstCharToUpper(String str)`
- `public static String subPre(CharSequence string, int toIndex)`
- `public static String subSuf(CharSequence string, int fromIndex)`
- `public static int indexOf(final CharSequence str, char searchChar)`
- `public static int indexOf(final CharSequence str, char searchChar, int start)`
- `public static int indexOf(final CharSequence str, char searchChar, int start, int end)`
- `public static int indexOfIgnoreCase(final CharSequence str, final CharSequence searchStr)`
- `public static int indexOfIgnoreCase(final CharSequence str, final CharSequence searchStr, int fromIndex)`
- `public static int indexOf(final CharSequence str, CharSequence searchStr, int fromIndex, boolean ignoreCase)`
- `public static int lastIndexOfIgnoreCase(final CharSequence str, final CharSequence searchStr)`
- `public static int lastIndexOfIgnoreCase(final CharSequence str, final CharSequence searchStr, int fromIndex)`
- `public static int lastIndexOf(final CharSequence str, final CharSequence searchStr, int fromIndex, boolean ignoreCase)`
- `public static int ordinalIndexOf(String str, String searchStr, int ordinal)`
- `public static boolean isSubEquals(CharSequence str1, int start1, CharSequence str2, int start2, int length, boolean ignoreCase)`
- `public static boolean equals(CharSequence str1, CharSequence str2)`
- `public static boolean equalsIgnoreCase(CharSequence str1, CharSequence str2)`
- `public static boolean equals(CharSequence str1, CharSequence str2, boolean ignoreCase)`
- `public static StringBuilder builder()`
- `public static StringBuilder builder(int capacity)`
- `public static StringBuilder builder(CharSequence... strs)`
- `public static StringBuilder appendBuilder(StringBuilder sb, CharSequence... strs)`
- `public static StringReader getReader(CharSequence str)`
- `public static StringWriter getWriter()`
- `public static int count(CharSequence content, CharSequence strForSearch)`
- `public static int count(CharSequence content, char charForSearch)`
- `public static String underlineToHump(String para)`
- `public static String humpToUnderline(String para)`
- `public static String lineToHump(String para)`
- `public static String humpToLine(String para)`
- `public static String repeat(final char ch, final int repeat)`
- `@Nullable public static String left(@Nullable final String str, final int len)`
- `@Nullable public static String right(@Nullable final String str, final int len)`
- `@Nullable public static String rightPad(@Nullable final String str, final int size)`
- `@Nullable public static String rightPad(@Nullable final String str, final int size, final char padChar)`
- `@Nullable public static String rightPad(@Nullable final String str, final int size, String padStr)`
- `@Nullable public static String leftPad(@Nullable final String str, final int size)`
- `@Nullable public static String leftPad(@Nullable final String str, final int size, final char padChar)`
- `@Nullable public static String leftPad(@Nullable final String str, final int size, String padStr)`

### `com.chery.cherycloud.core.tool.utils.TemplateUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/TemplateUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static String process(String template, Kv params)`
- `public static String safeProcess(String template, Kv params)`

### `com.chery.cherycloud.core.tool.utils.ThreadLocalUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/ThreadLocalUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static Map<String, Object> getAll()`
- `public static <T> T put(String key, T value)`
- `public static void put(Map<String, Object> map)`
- `public static void remove(String key)`
- `public static void clear()`
- `@Nullable public static <T> T get(String key)`
- `@Nullable public static <T> T getIfAbsent(String key, Supplier<T> supplierOnNull)`
- `public static <T> T getAndRemove(String key)`

### `com.chery.cherycloud.core.tool.utils.ThreadUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/ThreadUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static void sleep(long millis)`
- `public static void sleep(TimeUnit timeUnit, long timeout)`

### `com.chery.cherycloud.core.tool.utils.UrlUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/UrlUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static String encode(String source)`
- `public static String decode(String source)`
- `@Deprecated public static String encodeURL(String source, Charset charset)`
- `@Deprecated public static String decodeURL(String source, Charset charset)`
- `public static String getPath(String uriStr)`

### `com.chery.cherycloud.core.tool.utils.ValidationUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/ValidationUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static String validateField(String value, String regex, String message)`
- `public static <T> void setValueIfBlank(Supplier<T> getter, Consumer<T> setter, Supplier<T> valueSupplier)`

### `com.chery.cherycloud.core.tool.utils.WebUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/WebUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static boolean isBody(HandlerMethod handlerMethod)`
- `@Nullable public static String getCookieVal(String name)`
- `@Nullable public static String getCookieVal(HttpServletRequest request, String name)`
- `public static void removeCookie(HttpServletResponse response, String key)`
- `public static void setCookie(HttpServletResponse response, String name, @Nullable String value, int maxAgeInSeconds)`
- `public static HttpServletRequest getRequest()`
- `public static String getRequestURI()`
- `public static String getRequestURI(HttpServletRequest request)`
- `public static void renderJson(HttpServletResponse response, Object result)`
- `public static void renderJson(HttpServletResponse response, Object result, String contentType)`
- `public static String getIP()`
- `@Nullable public static String getIP(@Nullable HttpServletRequest request)`
- `public static String getHeader(String name)`
- `public static Enumeration<String> getHeaders(String name)`
- `public static Enumeration<String> getHeaderNames()`
- `public static String getParameter(String name)`
- `public static String getRequestBody(ServletInputStream servletInputStream)`
- `public static String getRequestContent(HttpServletRequest request)`

### `com.chery.cherycloud.core.tool.utils.XmlUtil`

**源码**：`chery-dmp-core-tool/src/main/java/com/chery/cherycloud/core/tool/utils/XmlUtil.java`  ·  **模块**：`chery-dmp-core-tool`

- `public static XmlUtil of(InputStream inputStream)`
- `public static XmlUtil of(String xmlStr)`
- `public String getString(String expression)`
- `public Boolean getBoolean(String expression)`
- `public Number getNumber(String expression)`
- `public Node getNode(String expression)`
- `public NodeList getNodeList(String expression)`
- `public String getString(Object node, String expression)`
- `public Boolean getBoolean(Object node, String expression)`
- `public Number getNumber(Object node, String expression)`
- `public Node getNode(Object node, String expression)`
- `public NodeList getNodeList(Object node, String expression)`
- `public Map<String, String> toMap()`

### `com.chery.cherycloud.core.xss.XssUtil`

**源码**：`chery-dmp-starter-xss/src/main/java/com/chery/cherycloud/core/xss/XssUtil.java`  ·  **模块**：`chery-dmp-starter-xss`

- `public static String trim(String text, boolean trim)`
- `public static String clean(String value)`
- `public static String clean(String value, Document.OutputSettings settings)`
- `public static boolean isPass(String value)`
