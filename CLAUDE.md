# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

`music-server` 是 `OnlineMusic` 在线音乐平台的 Spring Boot + MyBatis-Plus 后端,服务于用户端 SPA(`../music-client`)和管理端 SPA(`../music-manage`)。数据库使用 MySQL,二级存储使用 Redis,静态资源走阿里云 OSS,短信走阿里云 dysmsapi。

## 常用命令

所有命令除非另有说明,均在本目录(`music-server/`)下执行。

```bash
# 开发启动(使用 mvnw 包装器,无需全局安装 Maven)
./mvnw spring-boot:run

# 或者,如果本机已装 Maven:
mvn spring-boot:run

# 打包可执行 jar(默认跳过测试,见下方说明)
./mvnw clean package -DskipTests

# 运行测试(注意:pom.xml 中 surefire 默认 skipTests=true,这里需要覆盖)
./mvnw test -DskipTests=false

# 运行单个测试类
./mvnw test -DskipTests=false -Dtest=ClassName

# Spring Boot 启动前必须先启动 Redis(启动时会连接)
redis-server
```

Profile 在 `src/main/resources/application.properties` 中硬编码为 `dev`(`spring.profiles.active=dev`),所以每次启动加载的都是 `application-dev.properties`。

### 运行环境

- JDK 1.8(`pom.xml` 中 `<java.version>1.8</java.version>` 已固定)
- MySQL 5.7+,地址 `localhost:3306`,数据库名 `OnlineMusic`(建表 SQL 在 `OnlineMusic.sql`)
- Redis 在 `127.0.0.1:6379`,密码 `yaojianfeng`(见 `application.properties`)
- 本地资源目录 `img/` 和 `song/` 需放在 `music-server/` 下(按顶层 README 单独下载;`WebPicConfig` 中的 resource handler 会解析这些路径)

## 高层架构

### 请求流转

`客户端请求 → CorsInterceptor(放行跨域)→ Controller → Service → Mapper(MyBatis-Plus)→ MySQL`,
Redis(`RedisConfig`)作为二级缓存,阿里云 OSS(`OssConfig`)托管静态资源。

注意:`TokenAuthenticationFilter` 存在但当前 **被注释掉了**(`@Component` 已禁用),鉴权目前是宽松的——详见下文"鉴权与 Token"。

### 包结构图谱(`com.example.online.music`)

- **`OnlineMusicApplication`** —— Spring Boot 入口。已启用 `@MapperScan("com.example.online.music.mapper")`,mapper 接口上不要再单独加注解。
- **`controller/`** —— 一个领域实体对应一个 REST 控制器(`AdminController`、`ConsumerController`、`SingerController`、`SongController`、`SongListController`、`ListSongController`、`CommentController`、`CollectController`、`RankListController`、`BannerController`、`OssController`、`UserSupportController`、`AuthorityController`、`SmsLoginController`)。每个都是瘦 `@RestController`,只注入一个 `@Autowired` 的 Service 并返回 `R`。
- **`service/` + `service/impl/`** —— 接口/实现分离,每个 controller 对应一对。`SmsCodeService` 和 `SmsServiceImpl` 是短信模块;`ObjectStoreServiceImpl` 包装阿里云 OSS。
- **`mapper/`** —— MyBatis-Plus mapper 接口。SQL 写在 `resources/mapper/*Mapper.xml`。
- **`model/domain/`** —— Lombok `@Data` 实体类,一个表对应一个实体。
- **`model/request/`** —— 控制器使用的请求 DTO(如 `AdminRequest`、`ConsumerRequest`、`SongRequest`)。和 `domain` 是两个独立概念,不要混用。
- **`config/`** —— `WebMvcConfig`(把 `CorsInterceptor` 注册到 `/**`)、`WebPicConfig`(把 `/img/**`、`/song/**` 映射到本地 `Constants.*` 路径)、`RedisConfig`(template + cacheManager,JSON 序列化器使用了 `enableDefaultTyping`,配置缓存值时保留这一特征)、`OssConfig`(`@Value` 注入的 OSS 客户端 Bean)、`AliyunSmsConfig`、`AlipayCommonConfig`。
- **`common/`** —— `R`(统一接口信封:`code` / `message` / `success` / `type` / `data` / `token`)、`JwtUtils`(HS512 算法,7 天过期,`SECRET_KEY` 是代码里的硬编码字符串,不要随意改)、`OSSUtils`、`Token`。
- **`filter/`** —— `TokenAuthenticationFilter` 存在但 **已禁用**;鉴权路径当前是绕过的。重新启用前先看"鉴权与 Token"。
- **`handler/`** —— `MyMetaObjectHandler` 用于 MyBatis-Plus 自动填充(创建/更新时间戳)。
- **`constant/`** —— `Constants` 持有本地资源路径常量;`ASSETS_PATH` 是 `System.getProperty("user.dir")`,所以静态路径相对启动时的工作目录解析。

### 响应信封 `R`

所有控制器都返回 `R`。工厂方法:

- `R.success(message)` → `code=200, success=true, type="success"`,`data=null`
- `R.success(message, data)` → 在上面基础上加 `data`
- `R.warning(message)` / `R.error(message)` → `success=false`,`type` 不同
- `R.needLogin(message)` → `code=401, success=false, type="error", data=[]` ← 前端根据这个状态码强制登出
- `R.fatal(message)` → `code=500`

两个 SPA 都监听 `code === 401` 并强制跳转到登录页(见 `../music-manage/CLAUDE.md`)。

### 鉴权与 Token

- 登录流程:`AdminController.loginStatus`(`/admin/login/status`)和 `ConsumerController.loginStatus`(`/user/login/status`)在 Service 鉴权成功后,调用 `JwtUtils.generateToken(username)`,把生成的 `Token { authorization }` 放进 `R.token`(管理端)或 `R.data`(用户端)。
- 约定客户端在后续请求中携带 `token` 请求头(已禁用的过滤器还会读 `Token` 请求头)。
- `TokenAuthenticationFilter` 应当强制校验,但 **当前 `@Component` 被注释**。过滤器的白名单路径是 `/admin/login/status`、`/user/login/status`、`/user/add` —— 重新启用时请保留这份白名单。token 缺失或过期会转发到 `/token/expire`,该路径目前未注册任何处理器,所以如果只重启过滤器不加处理器,会得到 404。
- `JwtUtils.isTokenExpired` 在 token 过期时直接抛 `ExpiredJwtException` 而不是返回 `true`;过滤器将其并入"无 token / 已过期"分支处理。

### 跨项目上下文

- **接口契约** 由 `../music-client/src/api/...` 和 `../music-manage/src/api/index.ts` 1:1 镜像。新增端点时,后端 controller 路由 **和** 两个 SPA 的 axios 封装要在同一次改动中一起加。管理端 SPA 已经文档化了鉴权请求头的约定(见 `../music-manage/CLAUDE.md`)。
- **`Constants.SALT`** 用于 Service 层密码加密(改动前先核对 `ConsumerService` / `AdminService`)。
- **阿里云 OSS** 是用户上传头像的正式存储;本地 `img/avatorImages/` 是给打包资源做兜底用的。`application-dev.properties` 中的 `consumer.avatar` 是默认头像 URL。
- **支付宝沙箱** 配置已在 `application-dev.properties` 中占位(`alipay.app_id`、`alipay.app_private_key` 等);尚无 controller 接线 —— `PayMapper` / `PayItemMapper` 存在但没有对应 controller,最新提交(`b1c446b`)也明确标记为 WIP。
- **短信登录**(`SmsLoginController` 暴露 `/sms-login/send-code` 和 `/sms-login/validate-code`)使用 `SmsCodeService` → `SmsServiceImpl`(阿里云 dysmsapi)。注意:这个 controller **不返回 `R`**,返回 `ResponseEntity<String>`。如果要统一响应信封,要特别留意这个差异。

### 需要遵守的约定

- Lombok 在 classpath 中(`pom.xml` 里已加);所有实体都用 `@Data`。新增 DTO 也用 `@Data`,不要手写 getter/setter。
- 保持 `controller → service → mapper` 的分层;不要在 controller 里直接注入 mapper。
- MyBatis-Plus 负责常规 CRUD;只有需要自定义 SQL(多表 join、复杂 update 等)时才加 XML mapper。值得看一下的复杂 XML 文件是 `RankListMapper.xml`、`ListSongMapper.xml`、`SongMapper.xml`。
- 测试:`src/test/java` 几乎为空,只留了 `com/example/online/music/constant/` 下的桩。`surefire` 默认 `skipTests=true`,空测试集不会让构建失败。引入值得测的逻辑时,按相同包结构补测试。
- 已禁用的 `TokenAuthenticationFilter` 和占位的支付宝配置都是代码里有意留的 TODO —— 不要当成 bug 修,先看最近的提交记录(比如 `b1c446b`)。