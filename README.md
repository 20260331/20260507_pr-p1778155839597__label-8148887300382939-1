# 人员信息管理系统

一个基于 Vue3 + SpringBoot3 的前后端分离项目，支持 Docker Compose 一键部署。

## 技术栈

### 前端
- **框架**: Vue 3 + TypeScript
- **构建工具**: Vite
- **包管理器**: npm
- **UI组件库**: Element Plus
- **HTTP客户端**: Axios
- **生产服务器**: Nginx

### 后端
- **框架**: Spring Boot 3.2.0
- **构建工具**: Maven
- **数据库**: H2 (嵌入式)
- **ORM**: Spring Data JPA
- **Excel导出**: Apache POI

### 部署
- **容器化**: Docker + Docker Compose

## 功能特性

- ✅ 人员信息的增删改查 (CRUD)
- ✅ 分页查询
- ✅ 条件搜索（按姓名、种类筛选）
- ✅ 导出 Excel
- ✅ 数据为空时自动弹出新增表单
- ✅ 表单字段联动（种类与测额倍率联动）
- ✅ 表单验证（身份证号格式验证）
- ✅ RESTful API 设计

## 数据字段说明

| 字段 | 类型 | 说明 |
|------|------|------|
| 姓名 | 文本 | 2-20个字符 |
| 性别 | 选择 | 男/女 |
| 身份证号 | 文本 | 18位身份证号 |
| 查询次数 | 选择 | 0-10 / 11-15 / 15+ |
| 种类 | 选择 | 社保 / 个税 / 公积金 / 房月供 / 流水 |
| 基础资质 | 数值 | 数值类型，保留2位小数 |
| 测额倍率 | 选择 | 与种类联动：流水→20%,30%,40%,50%；其他→24,36,48,60 |
| 期望利率 | 数值 | 数值类型，保留2位小数 |

## 快速开始

### 前置条件

- Docker 20.10+
- Docker Compose 2.0+

### 一键启动

```bash
# 克隆项目或进入项目目录
cd taskId598

# 构建并启动所有服务
docker compose up --build

# 后台运行
docker compose up --build -d
```

### 访问地址

| 服务 | 地址 | 说明 |
|------|------|------|
| 前端 | http://localhost:3000 | Vue应用界面 |
| 后端API | http://localhost:8000/api | RESTful API |
| H2控制台 | http://localhost:8000/h2-console | 数据库管理 |

### H2 数据库连接信息

- **JDBC URL**: `jdbc:h2:file:/data/persondb`
- **用户名**: `sa`
- **密码**: `password`

## API 接口文档

### 基础路径
```
http://localhost:8000/api
```

### 接口列表

#### 1. 获取人员列表（分页）
```http
GET /api/persons?page=0&size=10&name=张三&category=社保
```

**请求参数**:
| 参数 | 类型 | 必填 | 说明 |
|------|------|------|------|
| page | int | 是 | 页码（从0开始） |
| size | int | 是 | 每页数量 |
| name | string | 否 | 姓名（模糊查询） |
| category | string | 否 | 种类 |

**响应示例**:
```json
{
  "code": 200,
  "message": "success",
  "data": {
    "content": [...],
    "totalElements": 100,
    "totalPages": 10,
    "size": 10,
    "number": 0
  }
}
```

#### 2. 获取单个人员信息
```http
GET /api/persons/{id}
```

#### 3. 新增人员
```http
POST /api/persons
Content-Type: application/json

{
  "name": "张三",
  "gender": "男",
  "idCard": "110101199001011234",
  "queryCount": "0-10",
  "category": "社保",
  "baseQualification": 10000.00,
  "creditMultiplier": "24",
  "expectedRate": 5.5
}
```

#### 4. 更新人员信息
```http
PUT /api/persons/{id}
Content-Type: application/json

{
  "name": "张三",
  "gender": "男",
  ...
}
```

#### 5. 删除人员
```http
DELETE /api/persons/{id}
```

#### 6. 导出Excel
```http
GET /api/persons/export?name=张三&category=社保
```

## 项目结构

```
taskId598/
├── docker-compose.yml          # Docker Compose 配置
├── README.md                   # 项目说明文档
├── backend/                    # 后端项目
│   ├── Dockerfile             # 后端 Docker 构建文件
│   ├── pom.xml                # Maven 配置
│   └── src/
│       └── main/
│           ├── java/com/example/app/
│           │   ├── Application.java        # 启动类
│           │   ├── config/                 # 配置类
│           │   │   └── CorsConfig.java
│           │   ├── controller/             # 控制器
│           │   │   └── PersonController.java
│           │   ├── dto/                    # 数据传输对象
│           │   │   ├── ApiResponse.java
│           │   │   ├── PageResponse.java
│           │   │   └── PersonDTO.java
│           │   ├── entity/                 # 实体类
│           │   │   └── Person.java
│           │   ├── exception/              # 异常处理
│           │   │   └── GlobalExceptionHandler.java
│           │   ├── repository/             # 数据访问层
│           │   │   └── PersonRepository.java
│           │   └── service/                # 服务层
│           │       └── PersonService.java
│           └── resources/
│               └── application.yml         # 应用配置
└── frontend/                   # 前端项目
    ├── Dockerfile             # 前端 Docker 构建文件
    ├── nginx.conf             # Nginx 配置
    ├── package.json           # npm 配置
    ├── vite.config.ts         # Vite 配置
    ├── tsconfig.json          # TypeScript 配置
    ├── index.html             # HTML 入口
    └── src/
        ├── main.ts            # 应用入口
        ├── App.vue            # 根组件
        ├── api/               # API 请求
        │   └── index.ts
        ├── types/             # 类型定义
        │   └── index.ts
        ├── components/        # 组件
        │   └── PersonForm.vue
        └── views/             # 视图
            └── PersonList.vue
```

## 常用命令

```bash
# 启动所有服务
docker compose up

# 后台启动
docker compose up -d

# 构建并启动
docker compose up --build

# 停止所有服务
docker compose down

# 停止并删除数据卷
docker compose down -v

# 查看日志
docker compose logs -f

# 查看后端日志
docker compose logs -f backend

# 查看前端日志
docker compose logs -f frontend

# 重新构建某个服务
docker compose build backend
docker compose build frontend

# 进入容器
docker compose exec backend sh
docker compose exec frontend sh
```

## 开发模式

### 本地开发后端

```bash
cd backend
mvn spring-boot:run
```

### 本地开发前端

```bash
cd frontend
npm install
npm run dev
```

## 故障排除

### 1. 端口被占用

```bash
# 查看端口占用
netstat -ano | findstr :3000
netstat -ano | findstr :8000

# 或者修改 docker-compose.yml 中的端口映射
```

### 2. 后端启动失败

```bash
# 查看后端日志
docker compose logs backend

# 检查 H2 数据库文件权限
```

### 3. 前端无法连接后端

- 确保后端服务已完全启动
- 检查 nginx 代理配置
- 查看浏览器控制台网络请求

### 4. 数据持久化

H2 数据库数据存储在 Docker Volume `h2-data` 中，停止容器不会丢失数据。如需清除数据：

```bash
docker compose down -v
```

## License

MIT License
