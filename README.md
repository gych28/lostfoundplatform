# 校园失物招领平台 (Lost & Found Platform)

![CI](https://github.com/gych28/lostfoundplatform/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-8-blue)
![SpringBoot](https://img.shields.io/badge/SpringBoot-2.7.18-brightgreen)
![License](https://img.shields.io/badge/license-MIT-green)

一个基于 **Spring Boot + MyBatis + MySQL** 的校园失物招领 Web 平台，提供失物发布、招领发布、搜索、站内消息与图片上传等功能。

## 功能特性

- 👤 用户注册 / 登录（JWT 鉴权，密码 BCrypt 加密存储）
- 🔍 失物信息发布、编辑、删除、搜索、按状态筛选
- 🎒 招领信息发布、编辑、删除、搜索、按状态筛选
- 💬 站内消息：未读列表、未读数量、标记已读
- 🖼️ 图片上传（格式与大小校验）
- 🤝 认领归还闭环：发起认领 → 对方审核（通过/拒绝）→ 确认归还，全流程状态可追踪
- 🎯 智能匹配：基于「地点相似 + 关键词重叠 + 时间接近」的加权打分，为失物推荐相似招领（反向亦可）
- 🛡️ 资源级鉴权：失物/招领的修改、删除，认领的审核与归还，仅限本人操作（越权返回 403）
- 📘 在线接口文档：Swagger / OpenAPI 3（`/swagger-ui.html`）
- ✅ 单元测试：Service 层（Mockito）+ Controller 层（MockMvc）
- 🌐 响应式前端页面（原生 HTML/CSS/JS）

## 技术栈

| 分类 | 技术 |
| --- | --- |
| 语言 | Java 8 |
| 框架 | Spring Boot 2.7.18、Spring Security、Spring MVC |
| 持久层 | MyBatis 2.2.2、PageHelper 1.4.7 |
| 数据库 | MySQL 8 |
| 鉴权 | JJWT 0.11.5 (HS512) |
| 构建 | Maven |
| 接口文档 | springdoc-openapi 1.7（Swagger UI / OpenAPI 3） |
| 测试 | JUnit 5、Mockito、Spring MockMvc |

## 项目结构

```
lost-found-platform
├── src/main/java/com/whut/lostfound
│   ├── config/          # 安全、跨域、MyBatis、Web 配置
│   ├── controller/      # REST 接口层
│   ├── dto/             # 请求传输对象
│   ├── entity/          # 实体
│   ├── exception/       # 全局异常处理
│   ├── mapper/          # MyBatis 映射
│   ├── service/         # 业务接口与实现
│   ├── util/            # JWT、密码工具
│   └── vo/              # 统一响应体
├── src/main/resources
│   ├── application.yml       # 主配置（敏感项走环境变量）
│   ├── application-dev.yml   # 开发环境配置
│   └── static/               # 前端页面
├── database.sql         # 数据库初始化脚本
└── pom.xml
```

## 快速开始

### 1. 环境要求

- JDK 8+
- Maven 3.6+
- MySQL 8+

### 2. 初始化数据库

```bash
mysql -u root -p < database.sql
```

### 3. 配置环境变量

应用不会在仓库中保存任何真实密钥，请通过环境变量注入：

| 变量 | 说明 | 默认值 |
| --- | --- | --- |
| `DB_HOST` | 数据库主机 | `localhost` |
| `DB_PORT` | 数据库端口 | `3306` |
| `DB_NAME` | 数据库名 | `lost_found_db` |
| `DB_USERNAME` | 数据库用户名 | `root` |
| `DB_PASSWORD` | 数据库密码 | *(空)* |
| `JWT_SECRET` | JWT 签名密钥（≥64 位） | 演示占位串（**请务必替换**） |
| `JWT_EXPIRATION` | Token 有效期(ms) | `86400000` |
| `SERVER_PORT` | 服务端口 | `8080` |

PowerShell 示例：

```powershell
$env:DB_PASSWORD="your-db-password"
$env:JWT_SECRET="a-very-long-random-secret-at-least-64-characters-long-xxxxxxxxxxxxxxxx"
```

### 4. 启动

```bash
# Windows
mvnw.cmd spring-boot:run

# Linux / macOS
./mvnw spring-boot:run
```

访问 <http://localhost:8080>。

### 5. 打包

```bash
mvnw.cmd clean package
java -jar target/lost-found-platform-0.0.1-SNAPSHOT.jar
```

## 接口概览

| 模块 | 方法 | 路径 | 说明 |
| --- | --- | --- | --- |
| 认证 | POST | `/api/auth/register` | 注册 |
| 认证 | POST | `/api/auth/login` | 登录，返回 token |
| 用户 | GET | `/api/users/{id}` | 按 ID 查询用户 |
| 失物 | GET | `/api/lost-items` | 列表 |
| 失物 | GET | `/api/lost-items/search?keyword=` | 搜索 |
| 失物 | POST/PUT/DELETE | `/api/lost-items` | 增改删（需登录，仅本人） |
| 招领 | GET | `/api/found-items` | 列表 |
| 招领 | POST/PUT/DELETE | `/api/found-items` | 增改删（需登录，仅本人） |
| 认领 | POST | `/api/claims` | 发起认领申请 |
| 认领 | GET | `/api/claims/mine` | 我发起的认领 |
| 认领 | GET | `/api/claims/todo` | 待我审核的认领 |
| 认领 | PUT | `/api/claims/{id}/approve` | 审核通过 |
| 认领 | PUT | `/api/claims/{id}/reject` | 审核拒绝 |
| 认领 | PUT | `/api/claims/{id}/return` | 确认归还 |
| 匹配 | GET | `/api/match/lost/{id}` | 为失物推荐相似招领 |
| 匹配 | GET | `/api/match/found/{id}` | 为招领推荐相似失物 |
| 消息 | GET | `/api/messages` | 当前用户消息 |
| 上传 | POST | `/api/upload/image` | 上传图片 |

### 在线接口文档（Swagger）

启动后访问 <http://localhost:8080/swagger-ui.html>，OpenAPI JSON 位于 `/v3/api-docs`。点击右上角 **Authorize** 填入登录返回的 JWT 即可调试受保护接口。

### 运行测试

```bash
mvnw.cmd test
```

覆盖智能匹配算法（地点/关键词/时间各维度打分）、认领归还状态流转与越权拦截、控制器接口鉴权分支、登录响应不泄露密码哈希，共 30 个用例。

> 已完成真实 MySQL 环境端到端验证：注册 → 登录 → 发布失物/招领 → 智能匹配 → 认领 → 审核 → 确认归还 → 物品状态级联更新，全流程通过。

## 安全说明

- 密码使用 BCrypt 加密存储，接口返回用户信息时清除密码字段。
- 登录签发 JWT（HS512），由 `JwtAuthFilter` 统一解析 `Authorization: Bearer <token>`，将身份注入请求属性，站内消息等接口据此识别用户。
- JWT 密钥、数据库口令等敏感配置全部通过环境变量注入，不入库、不提交。
- 跨域策略按白名单配置（`cors.allowed-origins`），不使用通配符来源。
- 图片上传校验扩展名与文件大小（≤5MB），上传文件不纳入版本控制。

## 常见问题

- **带下划线字段映射为 null（如 `userId`、`foundTime`）**：项目通过 `application.yml` 的 `mybatis.configuration.map-underscore-to-camel-case: true` 开启自动驼峰映射，依赖 mybatis-spring-boot-starter 自动装配。切勿再自定义 `SqlSessionFactoryBean`，否则该配置不生效。少数查询另用 `@Results` 显式映射，二者等效。
- **接口传入时间报 `Cannot deserialize value of type java.util.Date`**：已通过 `spring.jackson.date-format: yyyy-MM-dd HH:mm:ss` + `time-zone` 统一时间格式，接口可直接传该格式字符串。

## 许可证

本项目基于 [MIT License](LICENSE) 发布，仅用于学习与毕业设计演示用途。
