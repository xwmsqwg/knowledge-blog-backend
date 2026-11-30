# 知识库 / 博客协作平台后端

简介：支持用户认证、文章管理、分类标签、评论互动和系统健康检查的后端平台。

## 1. 技术栈

### 1. 语言与框架

- Java 21：项目编译与运行使用的 JDK 版本。
- Spring Boot 3.5.16：应用配置、启动与依赖管理。
- Spring MVC：提供 REST API、拦截器和全局异常处理。
- Maven 3.10.0

### 2. 数据库

- MySQL 8.0+：保存用户、文章、分类、标签和评论数据。
- MyBatis-Plus 3.5.17：基础 CRUD 与自定义 XML Mapper。
- MySQL Connector/J、HikariCP：数据库驱动和连接池，版本由 Spring Boot 管理。

### 3. 认证、校验与测试

- JJWT 0.12.6：使用 HS256 签发、校验 JWT，有效期为 7 天。
- Spring Security Crypto：使用 BCrypt 保存密码哈希。
- Jakarta Validation：校验请求体和请求参数。
- Lombok：简化实体、DTO、VO 的代码。
- JUnit、Spring Boot Test、Mockito：自动化测试支持。

其他依赖版本由 Spring Boot 3.5.16 统一管理，具体声明见 [pom.xml](pom.xml)。

## 2. 项目架构

![项目架构图](docs/项目架构图.png)

### 项目结构与职责

```text
IOTBackend/
├── src/main/
│   ├── java/com/xrf/iotbackend/
│   │   ├── IotBackendApplication.java  # Spring Boot 启动入口
│   │   ├── common/api/                # 统一响应结构与错误码
│   │   ├── config/                    # JWT 配置、密码编码器、Swagger 和拦截器注册
│   │   ├── controller/                # 接收 HTTP 请求、校验参数、返回统一响应
│   │   ├── service/                   # 业务接口
│   │   │   └── impl/                  # 业务实现、权限判断及事务管理
│   │   ├── repository/                # MyBatis-Plus 数据访问接口（DAO）
│   │   ├── model/
│   │   │   ├── dto/                   # 接收请求参数的数据对象
│   │   │   ├── entity/                # 对应数据库表的实体
│   │   │   └── vo/                    # 返回给前端的数据对象
│   │   ├── middleware/                # JWT 身份校验、基于 IP 的请求限流
│   │   ├── exception/                 # 业务异常与全局异常处理
│   │   └── utils/                     # JWT 签发与解析工具
│   └── resources/
│       ├── mapper/                    # 自定义 SQL 与查询结果映射
│       └── application.example.yaml   # 数据源、JWT、日志等配置模板
├── src/test/java/                     # 自动化测试
├── database/                          # 建表 SQL 与 ER 图
├── deploy/                            # Dockerfile 与 Compose 部署配置
├── docs/                              # 项目架构图与 Postman 测试集合
├── pom.xml                            # Maven 依赖、构建与覆盖率检查配置
└── AI_USAGE.md                        # AI 使用说明
```

## 3. 环境要求

- Linux 主机安装 JDK 21、Git、Docker Engine、Docker Compose 插件、OpenSSL、curl 和 Nano，并具备 `sudo` 权限。
- 首次打包和构建镜像时，需要访问 Maven 仓库和容器镜像仓库。MySQL 8.0+ 由 Compose 容器提供。

## 4. Linux 部署

以下首次部署步骤均在同一台 Linux 主机上执行。

### 1. 创建目录并克隆源码

源码放在 `/usr/local/app/knowledge-blog-backend`。应用部署目录为 `/usr/local/app/knowledge-blog`，MySQL 文件放在 `/usr/local/app/mysql`。

```bash
sudo mkdir -p /usr/local/app
sudo install -d -o "$(id -u)" -g "$(id -g)" /usr/local/app/knowledge-blog-backend
git clone --branch main https://github.com/xwmsqwg/knowledge-blog-backend.git /usr/local/app/knowledge-blog-backend
cd /usr/local/app/knowledge-blog-backend
```

首次克隆时，源码目录应为空。已有同名源码目录时，可以选用另一个空目录，并在该目录内执行打包和文件复制。

### 2. 打包应用

```bash
sh ./mvnw -q -DskipTests package
```

打包生成 `target/backend-0.0.1-SNAPSHOT.jar`，应用容器使用 Java 21 JRE 运行该 JAR。

### 3. 准备部署文件

在仓库根目录执行以下命令，将构建产物和部署文件复制到本机部署目录。

```bash
sudo mkdir -p /usr/local/app/knowledge-blog
sudo mkdir -p /usr/local/app/mysql/conf /usr/local/app/mysql/data /usr/local/app/mysql/init
sudo install -m 0644 deploy/Dockerfile deploy/docker-compose.yml /usr/local/app/knowledge-blog/
sudo install -m 0644 target/backend-0.0.1-SNAPSHOT.jar /usr/local/app/knowledge-blog/knowledge_blog.jar
sudo install -m 0644 database/schema.sql /usr/local/app/mysql/init/schema.sql
```

MySQL 在数据目录为空、首次初始化时执行 `schema.sql`。

### 4. 配置 `.env`

复用已有部署时，沿用原 `.env` 和数据库目录。

```bash
openssl rand -hex 24
openssl rand -hex 32

cd /usr/local/app/knowledge-blog
sudo touch .env
sudo chmod 600 .env
sudo nano .env
```

将第一条 `openssl` 命令的输出填作 `DB_PASSWORD`，第二条填作 `JWT_SECRET`。

```dotenv
DB_PASSWORD=<第一条命令的输出>
JWT_SECRET=<第二条命令的输出>
```

在 Nano 里按 `Ctrl+O` 保存，按 `Enter` 确认文件名，再按 `Ctrl+X` 退出。

- `DB_PASSWORD` 同时用于 MySQL 初始化和应用连接。
- Compose 通过 `SPRING_CONFIG_LOCATION` 加载 JAR 内的配置模板，再通过 `SPRING_DATASOURCE_URL` 指向容器网络中的 `mysql:3306`。 [application.example.yaml](src/main/resources/application.example.yaml)

### 5. 启动

首次启动前，确认宿主机的 3306 和 8080 端口可用。

```bash
cd /usr/local/app/knowledge-blog
sudo docker compose up --build -d
sudo docker compose ps
```

应用和 MySQL 容器应处于 `Up` 状态。

### 6. 验证

首次初始化 MySQL 可能需要等待。先确认日志中出现 `ready for connections` 和 `Started IotBackendApplication`，再执行健康检查。

```bash
sudo docker logs --tail=50 knowledge-blog-mysql
sudo docker logs --tail=50 knowledge-blog-server
curl -i http://localhost:8080/health
```

健康检查应返回 `200` 且状态为 `UP`。

### 7. 停止

```bash
cd /usr/local/app/knowledge-blog
sudo docker compose stop
```



## 5. API 文档

- Swagger UI：`http://<Linux服务器IP>:8080/swagger-ui.html`
接口路径、请求参数和响应说明见 Swagger 自动生成的文档。

### Postman 测试集合

1. 下载 [IOT.postman_collection.json](docs/postman/IOT.postman_collection.json)，在 Postman 中选择 **Import** 导入。
2. 将请求地址换成自己的后端部署地址。在部署主机上测试时可用 `http://localhost:8080`。
3. 空库先通过注册请求创建测试账号，再用登录请求获取 JWT，填入需要认证的请求所引用的 Token 变量。

## 6. 测试与覆盖率

在 Linux 上的项目根目录执行以下命令。

```bash
sh ./mvnw verify
```

该命令运行自动化测试、生成 JaCoCo 覆盖率报告，并检查项目整体行覆盖率是否达到 40%；测试失败或覆盖率低于门槛时，构建失败。

构建完成后，用浏览器打开 `target/site/jacoco/index.html` 查看覆盖率报告。
