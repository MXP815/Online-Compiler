# 在线协同编译器后端系统

基于Spring Boot 3.x的在线协同编译器后端系统，支持实时协同编辑、代码编译执行、项目管理等功能。

## 技术栈

- **框架**: Spring Boot 3.2.0
- **数据库**: PostgreSQL 14
- **缓存**: Redis 7
- **安全**: Spring Security + JWT
- **实时通信**: WebSocket + STOMP
- **构建工具**: Maven
- **JDK版本**: Java 17

## 核心功能

### 1. 用户认证与授权
- JWT Token认证
- 用户注册/登录
- RBAC权限控制
- 密码加密存储

### 2. 项目管理
- 项目创建/编辑/删除
- 协作者管理
- 权限控制
- 项目成员管理

### 3. 文件管理
- 文件创建/编辑/删除
- 文件树结构
- 多语言支持
- 版本控制

### 4. 实时协同编辑
- WebSocket实时通信
- 文本变更同步
- 光标位置同步
- 在线用户状态

### 5. 代码编译执行
- 异步编译任务
- 多语言支持
- 执行结果返回
- 资源限制管理

## 项目结构

```
OnlineCompiler-Backend/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── onlinecompiler/
│   │   │           ├── OnlineCompilerApplication.java
│   │   │           ├── config/              # 配置类
│   │   │           ├── controller/          # 控制器
│   │   │           ├── service/             # 服务层
│   │   │           ├── repository/          # 数据访问层
│   │   │           ├── entity/              # 实体类
│   │   │           ├── dto/                 # 数据传输对象
│   │   │           ├── websocket/           # WebSocket处理
│   │   │           ├── security/            # 安全相关
│   │   │           ├── exception/           # 异常处理
│   │   │           ├── constant/            # 常量定义
│   │   │           └── util/                # 工具类
│   │   └── resources/
│   │       └── application.yml
│   └── test/
└── pom.xml
```

## 快速开始

### 环境要求

- JDK 17+
- Maven 3.6+
- PostgreSQL 14+
- Redis 7+

### 安装步骤

1. **克隆项目**
```bash
git clone <repository-url>
cd OnlineCompiler-Backend
```

2. **配置数据库**
```sql
CREATE DATABASE online_compiler;
```

3. **配置环境变量**
```bash
# 复制配置文件
cp src/main/resources/application.yml.example src/main/resources/application.yml

# 修改数据库连接信息
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/online_compiler
    username: your_username
    password: your_password
```

4. **启动Redis**
```bash
redis-server
```

5. **构建项目**
```bash
mvn clean install
```

6. **运行应用**
```bash
mvn spring-boot:run
```

应用将在 `http://localhost:8080` 启动。

## API文档

### 认证接口

#### 用户注册
```http
POST /api/auth/register
Content-Type: application/json

{
  "username": "testuser",
  "email": "test@example.com",
  "password": "password123",
  "confirmPassword": "password123"
}
```

#### 用户登录
```http
POST /api/auth/login
Content-Type: application/json

{
  "usernameOrEmail": "testuser",
  "password": "password123"
}
```

### 项目接口

#### 创建项目
```http
POST /api/projects
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "My Project",
  "description": "Project description"
}
```

#### 获取项目列表
```http
GET /api/projects
Authorization: Bearer <token>
```

#### 获取项目详情
```http
GET /api/projects/{projectId}
Authorization: Bearer <token>
```

### 文件接口

#### 创建文件
```http
POST /api/projects/{projectId}/files
Authorization: Bearer <token>
Content-Type: application/json

{
  "name": "Main.java",
  "path": "/src/Main.java",
  "content": "public class Main { public static void main(String[] args) { } }",
  "language": "JAVA"
}
```

#### 获取项目文件
```http
GET /api/projects/{projectId}/files
Authorization: Bearer <token>
```

### 编译接口

#### 提交编译任务
```http
POST /api/compile
Authorization: Bearer <token>
Content-Type: application/json

{
  "projectId": 1,
  "mainFileId": 1,
  "language": "JAVA",
  "run": true
}
```

## WebSocket连接

### 连接端点
```
ws://localhost:8080/ws
```

### 订阅主题

#### 项目协同编辑
```
/topic/collaboration/{projectId}/text-change
/topic/collaboration/{projectId}/cursor-move
```

#### 用户状态
```
/topic/project/{projectId}/user-joined
/topic/project/{projectId}/user-left
```

#### 编译结果
```
/topic/compile/{taskId}/result
/topic/compile/{taskId}/output
```

## 开发计划

- [ ] Docker容器化部署
- [ ] 集成真实编译器（Docker沙箱）
- [ ] 实现操作转换（OT）算法
- [ ] 添加单元测试和集成测试
- [ ] 性能优化和监控
- [ ] API文档（Swagger）
- [ ] 日志收集和分析
- [ ] CI/CD流程

## 贡献指南

1. Fork项目
2. 创建特性分支
3. 提交更改
4. 推送到分支
5. 创建Pull Request

## 许可证

MIT License

## 联系方式

- 项目地址: [GitHub Repository]
- 问题反馈: [Issues]

---

**注意**: 这是一个基础框架，编译功能目前使用模拟实现。在生产环境中需要集成真实的编译器服务。