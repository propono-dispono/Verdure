# Verdure · 鲜达同城

生鲜电商 + 同城即时配送平台。由微信小程序端、服务端、商家后台管理端三部分组成，
围绕「门店选品 → 优惠券营销 → 下单支付 → 订单履约 → 配送跟踪 → 商家运营」六条业务线组织。

## 技术栈

| 层次 | 选型 |
|---|---|
| 框架 | Spring Boot 2.7.3、Spring MVC、MyBatis |
| 存储 | MySQL、Redis（缓存 + 登录态）、Druid 连接池 |
| 鉴权 | JWT（jjwt）、自定义拦截器、ThreadLocal 上下文 |
| 实时通信 | WebSocket（商家来单提醒） |
| 文件 | 阿里云 OSS |
| 报表 | Apache POI |
| 文档 | Knife4j（`/doc.html`） |

## 工程结构

```
verdure
├── verdure-common   常量、枚举、异常、统一返回、JSON 工具、上下文
├── verdure-pojo     entity / dto / vo
└── verdure-server    启动类、配置、拦截器、切面、controller、service、mapper、task、websocket
```

接口按调用方划分为三组：`controller/admin`（管理端）、`controller/user`（小程序端）、
`controller/nofity`（支付回调）。

## 本地运行

1. 准备 JDK 8、Maven、MySQL、Redis。
2. 建库 `verdure`，执行建表脚本。
3. 修改 `verdure-server/src/main/resources/application.yml`（数据库、Redis、OSS、微信支付参数）。
4. 启动 `com.verdure.VerdureApplication`，接口文档访问 `http://localhost:8080/doc.html`。

```bash
mvn clean package -DskipTests
mvn -pl verdure-server spring-boot:run
```

## 关键设计

**双端鉴权隔离**：JWT 只携带用户 ID，用户端与管理端各挂一个拦截器分别校验，
小程序签发的令牌无法调用后台接口；登录态同时写入 Redis，支持强制下线与滑动续期。

**热点数据缓存**：按「门店 + 分类」维度缓存商品与套餐，读请求先查缓存再回源，
写操作提交后按分类粒度删除键，用「先更库、再删缓存」压缩脏读窗口。

**订单状态流转**：订单按「待付款 → 待接单 → 派送中 → 已完成 / 已取消」推进，
所有状态变更走带原状态条件的 UPDATE，避免支付回调重复与并发操作造成状态错乱。

**公共字段填充**：自定义注解配合 AOP，统一维护创建/更新时间与操作人，
Service 层不再重复赋值。

**报表导出**：营业数据统计在 SQL 层按日期分组完成，POI 只负责写出，
避免把全量明细回拉到内存再聚合。

## 演进方向

以下能力已完成设计、尚未并入主干：以 RabbitMQ 延迟消息驱动超时订单关单、
Redisson 分布式锁 + Lua 脚本控制限量抢购、逻辑过期策略应对缓存击穿。
