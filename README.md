# 宠物医院诊疗系统

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.4.1-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0+-blue.svg)](https://www.mysql.com/)
[![Redis](https://img.shields.io/badge/Redis-6.0+-red.svg)](https://redis.io/)
[![License](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)

## 项目介绍

基于Spring Boot的宠物医院诊疗管理系统，实现了完整的宠物医疗服务流程管理，包括用户管理、预约挂号、诊疗记录、药品管理、财务管理等核心功能，并集成了AI智能辅助诊疗模块，为宠物医院提供全方位的信息化解决方案。

### 核心特性

- 🏥 **完整的医院管理流程**：预约挂号、诊疗、处方、收费全流程覆盖
- 🤖 **AI智能辅助**：基于RAG技术的智能问诊助手，提供专业医疗建议
- 🔐 **安全可靠**：Spring Security + JWT认证，RBAC权限控制
- ⚡ **高性能并发**：本地锁/分布式锁双重方案，保证预约并发安全
- 📊 **实时监控**：WebSocket库存预警，实时数据推送
- 🐳 **容器化部署**：支持Docker一键部署，快速搭建环境
- 📱 **响应式设计**：支持流式AI对话，实时响应体验

## 系统架构

### 技术栈

| 类别 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 核心框架 | Spring Boot | 3.4.1 | 应用开发框架 |
| 持久层 | MyBatis-Plus | 3.5.14 | ORM框架 |
| 安全框架 | Spring Security + JWT | - | 认证授权 |
| 数据库 | MySQL | 8.0+ | 关系型数据库 |
| 缓存 | Redis | 6.0+ | 分布式缓存 |
| AI框架 | Spring AI | 1.0.0 | AI集成框架 |
| 大语言模型 | 智谱AI GLM-5 | - | 对话模型 |
| 向量数据库 | Redis Vector Store | - | 知识库存储 |
| 分布式锁 | Redisson | - | 分布式锁实现 |
| 容器化 | Docker | - | 容器部署 |
| 构建工具 | Maven | 3.8+ | 项目构建管理 |

### 模块结构

```
Pet-Hospital/
├── AiChat/          # AI智能聊天助手模块
├── appointment/     # 预约管理模块
├── common/          # 通用工具模块
├── finance/         # 财务管理模块
├── inventory/       # 库存管理模块
├── pet/             # 宠物管理模块
├── system/          # 系统管理模块（用户权限）
├── treatment/       # 诊疗管理模块
├── src/             # 主应用模块
└── start/           # 启动模块
```

## 核心功能模块

### 1. 系统管理模块 (system)
- **用户认证**：员工登录、宠物主人登录/注册
- **权限管理**：基于RBAC模型的细粒度权限控制
- **角色管理**：管理员、医生、护士、宠物主人
- **操作日志**：系统操作记录与审计

#### 登录校验机制
系统采用JWT（JSON Web Token）实现无状态认证，主要特点：

**双用户类型认证**：
- **员工认证**（STAFF）：包含用户ID、用户名、角色列表、权限列表
- **宠物主人认证**（OWNER）：包含用户ID、用户名，自动赋予ROLE_OWNER角色

**认证流程**：
1. 用户登录 → 验证用户名密码（BCrypt加密）
2. 生成JWT Token → 包含用户类型、ID、权限信息
3. 请求拦截 → JwtTokenFilter解析Token
4. 权限校验 → Spring Security进行方法级权限控制

**安全特性**：
- Token过期自动校验
- 无状态设计，支持水平扩展
- 细粒度权限控制（方法级别@PreAuthorize）
- CORS跨域配置支持

### 2. 宠物管理模块 (pet)
- **宠物信息管理**：添加、编辑、查询宠物基本信息
- **宠物主人管理**：主人信息维护与关联
- **疫苗记录**：宠物疫苗接种记录管理

### 3. 预约管理模块 (appointment)
- **医生排班**：医生出诊时间管理
- **在线预约**：宠物主人在线预约挂号
- **预约管理**：医生确认、取消预约
- **状态管理**：基于状态机的预约流程管理

#### 预约功能详解

**状态机管理**：
预约系统采用状态机模式管理预约生命周期，确保状态流转的合法性：

```
状态流转图：
PENDING（待确认）
    ├─ DOCTOR_CONFIRM → CONFIRMED（已确认）
    ├─ USER_CANCEL → CANCELLED（已取消）
    └─ EXPIRE → EXPIRED（已过期）

CONFIRMED（已确认）
    ├─ COMPLETE → COMPLETED（已完成）
    └─ USER_CANCEL → CANCELLED（已取消）
```

**并发安全机制**：
系统提供两种锁方案，默认使用本地锁方案：

**本地锁方案**（主要使用）：
- **实现方式**：ReentrantLock + ConcurrentHashMap
- **锁粒度**：医生ID + 预约日期 + 时段
- **公平锁模式**：按请求顺序获取锁，避免饥饿
- **超时机制**：等待10秒，持锁30秒自动过期
- **自动清理**：守护线程定期清理过期锁和空闲锁
- **适用场景**：单机部署，性能高，无需依赖Redis

**分布式锁方案**（可选）：
- **实现方式**：Redisson
- **锁粒度**：医生ID + 预约日期 + 时段
- **看门狗机制**：自动续期，防止业务执行期间锁过期
- **适用场景**：多实例部署，需要Redis支持

**预约流程**：
1. 查询医生排班 → 获取可用时段
2. 申请锁 → 防止并发冲突
3. 校验号源状态 → 确认可预约
4. 创建预约单 → 生成预约编号（APT前缀）
5. 扣减号源数量 → 更新排班表
6. 释放锁 → 允许其他用户预约

**定时任务**：
- 自动过期处理：每天0点、12点、18点扫描过期预约
- 号源自动释放：过期/取消的预约自动释放号源

### 4. 诊疗管理模块 (treatment)
- **咨询管理**：宠物就诊咨询记录
- **病历管理**：电子病历创建与维护
- **检查项目**：检查项目与价格管理
- **处方管理**：电子处方开具与管理

### 5. 库存管理模块 (inventory)
- **药品管理**：药品信息维护
- **库存监控**：库存预警与管理
- **库存记录**：入库、出库、调拨记录
- **供应商管理**：供应商信息维护

### 6. 财务管理模块 (finance)
- **账单管理**：诊疗费用结算
- **收入统计**：收入趋势分析
- **支付方式**：多种支付方式支持

### 7. AI智能助手模块 (AiChat)
- **智能问诊**：基于知识图谱的智能问答
- **流式对话**：实时响应的对话体验
- **会话管理**：历史对话记录管理
- **知识检索**：基于RAG技术的知识增强

## 系统特点

1. **模块化设计**：采用Maven多模块架构，各模块职责清晰，便于维护和扩展
2. **安全性**：基于Spring Security的认证授权体系
3. **智能化**：集成AI辅助诊疗，提升服务质量
4. **实时性**：WebSocket库存预警、流式AI对话
5. **可靠性**：本地锁机制保证并发操作安全
6. **可扩展性**：模块化设计便于功能扩展，未来可拆分为微服务

## 快速开始

### 环境要求

| 软件 | 版本要求 | 说明 |
|------|---------|------|
| JDK | 17+ | Java开发环境 |
| Maven | 3.8+ | 项目构建工具 |
| MySQL | 8.0+ | 数据库 |
| Redis | 6.0+ | 缓存服务 |
| Docker（可选） | 20.10+ | 容器化部署 |

### 本地开发部署

1. **克隆项目**
   ```bash
   git clone <项目地址>
   cd Pet-Hospital
   ```

2. **配置数据库**
   ```sql
   -- 创建数据库
   CREATE DATABASE pet_hospital CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   
   -- 导入初始化脚本
   USE pet_hospital;
   SOURCE init-sql/pet_hospital.sql;
   ```

3. **修改配置文件**
   
   编辑 [start/src/main/resources/application.yml](start/src/main/resources/application.yml)：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/pet_hospital
       username: root
       password: your_password
     data:
       redis:
         host: localhost
         port: 6379
   ```

4. **构建项目**
   ```bash
   mvn clean package -DskipTests
   ```

5. **启动服务**
   ```bash
   java -jar start/target/start-1.0.0.jar
   ```
   
   或者使用Maven直接运行：
   ```bash
   cd start
   mvn spring-boot:run
   ```

### Docker部署（推荐）

#### 一键部署

```bash
# 构建并启动所有服务
docker-compose up -d

# 查看服务状态
docker-compose ps

# 查看日志
docker-compose logs -f backend
```

#### 服务访问

- **后端服务**：http://localhost:8080
- **MySQL**：localhost:3306（用户名：root，密码：root123）
- **Redis**：localhost:6379

详细的Docker部署说明请参考 [DEPLOYMENT.md](DEPLOYMENT.md)。

### 系统访问
- **后台管理**：`http://localhost:8080`
- **API文档**：`http://localhost:8080/swagger-ui.html`（如已配置）
- **健康检查**：`http://localhost:8080/actuator/health`（如已配置）

## 接口说明

### 认证接口
- `POST /auth/user/login` - 员工登录
- `POST /auth/owner/login` - 宠物主人登录
- `POST /auth/owner/register` - 宠物主人注册

### AI聊天接口
- `POST /api/ai/chat` - 同步对话
- `GET /api/ai/chat/stream` - 流式对话
- `GET /api/ai/conversation/list` - 获取会话列表

### 预约接口
- `GET /appointment/owner/page` - 查看医生排班
- `POST /appointment/owner/add` - 预约医生
- `GET /appointment/owner/get` - 查看我的预约

### 宠物管理接口
- `POST /pet/add` - 添加宠物
- `GET /pet/list` - 查看宠物列表

### 诊疗接口
- `POST /treatment/consultation` - 创建咨询
- `POST /treatment/record` - 创建病历
- `POST /treatment/prescription` - 开具处方

### 库存接口
- `GET /inventory/list` - 查询库存
- `POST /inventory/inbound` - 入库操作
- `GET /inventory/alert` - 库存预警

### 财务接口
- `POST /finance/settle` - 结算账单
- `GET /finance/income/stats` - 收入统计

## 数据库设计

### 核心数据表

| 表名 | 说明 | 主要字段 |
|------|------|---------|
| user | 用户表 | id, username, password, role_id |
| pet_owner | 宠物主人表 | id, name, phone, address |
| pet | 宠物表 | id, name, species, breed, owner_id |
| appointment | 预约表 | id, appointment_no, owner_id, doctor_id, status |
| medical_record | 病历表 | id, pet_id, doctor_id, diagnosis |
| prescription | 处方表 | id, record_id, medicine_id, quantity |
| inventory | 库存表 | id, medicine_id, quantity, alert_threshold |
| bill | 账单表 | id, bill_no, total_amount, payment_status |

详细的数据库设计请参考 [init-sql/pet_hospital.sql](init-sql/pet_hospital.sql)。

## 开发指南

### 项目结构

```
Pet-Hospital/
├── common/              # 公共模块
│   ├── config/         # 通用配置（Redis、MyBatis、异步）
│   ├── enums/          # 枚举类
│   ├── exception/      # 异常处理
│   └── result/         # 统一响应封装
├── system/             # 系统管理模块
│   ├── config/         # 安全配置
│   ├── controller/     # 控制器
│   ├── service/        # 业务逻辑
│   └── entity/         # 实体类
├── pet/                # 宠物管理模块
├── appointment/        # 预约管理模块
│   ├── statemachine/   # 状态机
│   └── task/          # 定时任务
├── treatment/          # 诊疗管理模块
├── inventory/          # 库存管理模块
│   └── websocket/      # WebSocket预警
├── finance/            # 财务管理模块
├── AiChat/            # AI聊天模块
│   ├── rag/           # RAG检索
│   ├── memory/        # 会话记忆
│   └── service/       # AI服务
└── start/             # 启动模块
```

### 开发规范

1. **代码规范**
   - 遵循阿里巴巴Java开发手册
   - 使用Lombok简化代码
   - 统一使用UTF-8编码

2. **命名规范**
   - 类名：大驼峰命名（如 `UserService`）
   - 方法名：小驼峰命名（如 `getUserById`）
   - 常量：全大写下划线分隔（如 `MAX_SIZE`）

3. **注释规范**
   - 类和接口必须添加注释说明
   - 公共方法必须添加注释
   - 复杂逻辑必须添加行内注释

4. **异常处理**
   - 使用统一的异常处理类 `GlobalExceptionHandler`
   - 业务异常继承 `BusinessException`
   - 返回统一的错误码和错误信息

### 配置说明

#### AI配置

系统使用智谱AI GLM-5模型，需要在配置文件中设置API密钥：

```yaml
spring:
  ai:
    zhipuai:
      api-key: your_api_key_here
      chat:
        options:
          model: GLM-5
          temperature: 0.7
          max-tokens: 2000
```

#### RAG配置

知识库检索相关配置：

```yaml
ai:
  rag:
    top-k: 3                    # 检索返回的文档数量
    similarity-threshold: 0.7   # 相似度阈值
    max-tokens: 1000           # 最大Token数
```

## 测试说明

### 运行测试

```bash
# 运行所有测试
mvn test

# 运行指定模块测试
mvn test -pl appointment

# 跳过测试
mvn clean package -DskipTests
```

### 测试覆盖

主要测试覆盖：
- 单元测试：Service层业务逻辑
- 集成测试：Controller层接口测试
- 并发测试：预约并发场景测试

## 技术亮点

1. **RAG技术应用**：将知识库与大语言模型结合，提供专业的宠物医疗问答
2. **流式响应**：使用WebFlux实现AI对话的实时流式输出
3. **状态机管理**：预约流程的状态转换管理
4. **本地锁机制**：基于ReentrantLock的高性能并发控制，支持自动清理和超时处理
5. **WebSocket**：实时库存预警通知
6. **RBAC权限模型**：细粒度的权限控制

## 项目文档

- **技术文档**：`docs/`目录下包含详细的技术设计文档
- **API文档**：通过Swagger UI访问
- **数据库设计**：`docs/db/`目录下包含数据库设计文档
- **部署文档**：[DEPLOYMENT.md](DEPLOYMENT.md) 详细的部署指南

## 常见问题

### 1. 启动失败：数据库连接错误

**问题**：启动时报错 `Communications link failure`

**解决方案**：
- 检查MySQL服务是否启动
- 确认数据库连接配置正确
- 检查防火墙是否开放3306端口

### 2. Redis连接失败

**问题**：启动时报错 `Unable to connect to Redis`

**解决方案**：
- 检查Redis服务是否启动
- 确认Redis配置正确
- 检查Redis是否设置了密码

### 3. AI对话无响应

**问题**：AI聊天接口返回错误或无响应

**解决方案**：
- 检查智谱AI API密钥是否配置
- 确认API密钥是否有效
- 检查网络是否能访问智谱AI服务

### 4. 预约并发冲突

**问题**：多人同时预约同一时段导致数据不一致

**解决方案**：
- 系统已实现本地锁机制，单机部署无需额外配置
- 多实例部署需要配置Redisson分布式锁

### 5. WebSocket连接失败

**问题**：库存预警WebSocket无法连接

**解决方案**：
- 检查WebSocket路径是否正确
- 确认后端WebSocket服务已启动
- 检查Nginx配置是否支持WebSocket代理

## 性能优化建议

### 1. 数据库优化

- 为常用查询字段添加索引
- 使用MyBatis-Plus的分页插件避免全表查询
- 定期清理历史数据

### 2. 缓存优化

- 使用Redis缓存热点数据（如医生排班、药品信息）
- 合理设置缓存过期时间
- 使用缓存预热机制

### 3. 并发优化

- 使用异步处理耗时操作（如AI对话）
- 合理配置线程池大小
- 使用连接池管理数据库连接

### 4. JVM优化

生产环境建议JVM参数：
```bash
-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200
```

## 更新日志

### v1.0.0 (2026-04-08)
- ✨ 初始版本发布
- ✨ 实现完整的医院管理流程
- ✨ 集成AI智能助手模块
- ✨ 实现预约并发控制机制
- ✨ 支持Docker容器化部署

## 贡献指南

我们非常欢迎您的贡献！

### 贡献流程

1. Fork本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 打开Pull Request

### 代码规范

- 确保代码符合项目的编码规范
- 添加必要的单元测试
- 更新相关文档
- 确保所有测试通过

### 提交信息规范

提交信息应遵循以下格式：
```
<type>(<scope>): <subject>

<body>

<footer>
```

类型（type）：
- `feat`: 新功能
- `fix`: 修复bug
- `docs`: 文档更新
- `style`: 代码格式调整
- `refactor`: 重构
- `test`: 测试相关
- `chore`: 构建/工具相关

## 许可证

本项目采用MIT许可证，详见LICENSE文件。

## 联系方式

- **项目维护者**：czy
- **邮箱**：206475965@qq.com
- **项目地址**：https://github.com/Work/Pet-hospital
- **问题反馈**：https://github.com/Work/Pet-hospital/issues

## 致谢

感谢以下开源项目和技术支持：

- [Spring Boot](https://spring.io/projects/spring-boot) - 应用框架
- [MyBatis-Plus](https://baomidou.com/) - ORM框架
- [Spring AI](https://spring.io/projects/spring-ai) - AI集成框架
- [智谱AI](https://www.zhipuai.cn/) - 大语言模型服务
- [Redis](https://redis.io/) - 缓存服务
- [Docker](https://www.docker.com/) - 容器化平台

---

**备注**：本项目为毕业设计作品，旨在为宠物医院提供数字化管理解决方案，提升服务效率和质量。如有任何问题或建议，欢迎提出Issue或Pull Request！