# ExamShield 考试安全系统

<p align="center">
  <img src="https://img.shields.io/badge/Java-17+-blue.svg" alt="Java 17+"/>
  <img src="https://img.shields.io/badge/Spring%20Boot-3.2-green.svg" alt="Spring Boot 3.2"/>
  <img src="https://img.shields.io/badge/JavaFX-17-orange.svg" alt="JavaFX 17"/>
  <img src="https://img.shields.io/badge/License-MIT-yellow.svg" alt="MIT License"/>
</p>

ExamShield 是一个基于混合加密的考试试卷安全流转系统，采用端到端加密确保试卷从命题到印刷全程安全。

## ✨ 核心特性

| 特性 | 说明 |
|------|------|
| 🔐 **混合加密** | AES-256-GCM 加密文件 + RSA-2048-OAEP 加密密钥 |
| ✍️ **数字签名** | SHA256withRSA 签名，确保文件完整性和身份认证 |
| 🛡️ **防截屏** | Windows API 级别防止屏幕截图和录屏 |
| 🧹 **内存安全** | 敏感数据使用后立即从内存中安全擦除 |
| 📋 **审计日志** | 完整的操作追踪和责任认定 |
| 🔄 **多级审批** | 支持 教师 → 系主任 → 院长 的审批流程 |

## 🏗️ 系统架构

```
┌─────────────────────────────────────────────────────────────────┐
│                        ExamShield 系统                           │
├─────────────────────────────┬───────────────────────────────────┤
│       JavaFX 客户端          │         Spring Boot 后端          │
├─────────────────────────────┼───────────────────────────────────┤
│ • 登录/注册                  │ • RESTful API                     │
│ • 试卷加密提交               │ • 用户管理                         │
│ • 安全文档查看器             │ • 试卷流转服务                     │
│ • 密钥管理                   │ • 审计日志                         │
│ • 防截屏保护                 │ • H2/MySQL 数据库                  │
└─────────────────────────────┴───────────────────────────────────┘
```

## 🚀 快速开始

### 环境要求

- **JDK 17+**
- **Maven 3.8+**

### 1. 启动后端服务

```bash
# 克隆项目
git clone https://github.com/genkaki/ExamShield.git
cd ExamShield

# 启动 Spring Boot 后端
./mvnw spring-boot:run
```

后端服务启动后：
- API 地址: `http://localhost:8080`
- H2 控制台: `http://localhost:8080/h2-console`
- Swagger 文档: `http://localhost:8080/swagger-ui.html`

### 2. 启动客户端

```bash
# 进入客户端目录
cd examshield-client

# 启动 JavaFX 客户端
../mvnw javafx:run
```

### 3. 创建测试用户

```powershell
# 创建系主任
Invoke-RestMethod -Uri "http://localhost:8080/api/users" -Method Post `
  -ContentType "application/json" `
  -Body '{"username":"head1","password":"123456","role":"HEAD","realName":"张主任"}'

# 创建教师
Invoke-RestMethod -Uri "http://localhost:8080/api/users" -Method Post `
  -ContentType "application/json" `
  -Body '{"username":"teacher1","password":"123456","role":"TEACHER","realName":"李老师"}'
```

### 4. 测试流程

1. **系主任登录** → 生成密钥对并上传公钥
2. **教师登录** → 选择PDF文件 → 选择接收人 → 提交
3. **系主任审核** → 查看/审批试卷

## 📁 项目结构

```
ExamShield/
├── src/main/java/                    # 后端源码
│   └── com/genkaki/examshield/
│       ├── controller/               # REST API 控制器
│       ├── service/                  # 业务逻辑
│       ├── entity/                   # JPA 实体
│       ├── dto/                      # 数据传输对象
│       ├── repository/               # 数据访问层
│       └── crypto/                   # 加密引擎
│
├── examshield-client/                # JavaFX 客户端
│   └── src/main/java/
│       └── com/genkaki/examshield/client/
│           ├── view/                 # UI 视图
│           ├── api/                  # API 客户端
│           ├── crypto/               # 客户端加密
│           ├── security/             # 防截屏、内存管理
│           └── model/                # 数据模型
│
├── 需求与设计文档.md                  # 详细设计文档
└── 测试指南.md                        # 测试操作手册
```

## 🔒 安全机制

### 加密流程

```
发送方 (教师):
  原始PDF → [AES-256加密] → 密文
  AES密钥 → [RSA公钥加密] → 加密密钥
  原始PDF → [RSA私钥签名] → 数字签名
  
接收方 (系主任):
  加密密钥 → [RSA私钥解密] → AES密钥
  密文 → [AES解密] → 原始PDF
  原始PDF → [RSA公钥验签] → 验证身份
```

### 密钥存储

- 私钥存储在用户本地 PKCS12 密钥库 (`~/.examshield/username.p12`)
- 公钥存储在服务器数据库
- 密钥库使用用户密码加密保护

## 📊 API 文档

| 端点 | 方法 | 说明 |
|------|------|------|
| `/api/users` | POST | 创建用户 |
| `/api/users/{id}/public-key` | PUT | 更新公钥 |
| `/api/users/{id}/public-key` | GET | 获取公钥 |
| `/api/papers` | POST | 提交试卷 |
| `/api/papers/pending` | GET | 获取待审核试卷 |
| `/api/papers/{id}/approve` | POST | 审批通过 |
| `/api/papers/{id}/reject` | POST | 驳回试卷 |

## 🛠️ 技术栈

**后端:**
- Spring Boot 3.2
- Spring Data JPA
- H2 Database / MySQL
- Bouncy Castle (加密库)
- OpenAPI (Swagger)

**客户端:**
- JavaFX 17
- JNA (Windows API)
- Apache PDFBox (PDF渲染)
- Jackson JSON

## 📄 许可证

MIT License - 详见 [LICENSE](LICENSE) 文件

## 🤝 贡献

欢迎提交 Issue 和 Pull Request！

---

<p align="center">
  Made with ❤️ by <a href="https://github.com/genkaki">Genkaki</a>
</p>
