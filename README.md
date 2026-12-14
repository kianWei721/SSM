# 栖境 Estate · Real Estate Workspace

**房产交易与经纪业务工作台** · Java 17 / Spring Boot / MyBatis / Vue 3

[![CI](https://github.com/kianWei721/SSM/actions/workflows/ci.yml/badge.svg?branch=master)](https://github.com/kianWei721/SSM/actions/workflows/ci.yml)
[![Version](https://img.shields.io/badge/version-0.6.0-176d67)](docs/release-notes.md)
[![Java](https://img.shields.io/badge/Java-17-334155)](pom.xml)
[![Vue](https://img.shields.io/badge/Vue-3-42b883)](frontend/package.json)

一个由历史 SSM/JSP 项目演进而来的全栈工程化作品集。围绕房源发布、委托审核、看房预约及经纪人处理，建立明确的业务状态和权限边界，并提供无需 MySQL 的独立演示。

![房源发现 · 实际 Chromium 截图](docs/screenshots/portal-preview.png)

## 快速体验

**推荐方式：Docker Compose**（无需本地 Java、Maven、Node.js、MySQL）

```bash
git clone https://github.com/kianWei721/SSM.git
cd SSM
docker compose up -d --build --wait
```

打开 **http://127.0.0.1:18080/**。首次镜像构建需要联网拉取依赖。仅监听本机端口，演示数据为 H2 内存数据，重启后恢复初始状态。

| 角色 | 账号 | 密码 |
| --- | --- | --- |
| 普通用户 | buyer | EstateDemo123 |
| 经纪人 | agent | EstateDemo123 |
| 管理员 | admin | EstateDemo123 |

体验路径：普通用户浏览房源 → 提交预约 → 经纪人登录 → 同意预约 → 普通用户查看结果。管理员可维护百科和模板。

`docker compose down` 停止并删除演示容器；内存数据会丢失。禁止使用演示账号处理真实数据或公开部署。

### 可执行 WAR

[GitHub Releases](https://github.com/kianWei721/SSM/releases) 提供经过 CI 验证的作品集构建产物。下载 WAR，使用 JDK 17：

```bash
java -jar real-estate.war --spring.profiles.active=demo
```

访问 http://127.0.0.1:8080/。也可从源码构建：

```bash
cd frontend
npm ci
npm run build
cd ..
mvn clean verify
java -jar target/real-estate.war --spring.profiles.active=demo
```

源码构建需要 JDK 17、Maven 3.9 和 Node.js 22.12+。前端生成至 WebContent/app，随 WAR 同源部署。

## 产品能力

| 模块 | 当前 Vue 实现 |
| --- | --- |
| 房源门户 | 搜索、分类、分页、详情、收藏、评论 |
| 账号 | 注册、登录、退出、会话恢复 |
| 房源管理 | 发布、编辑、委托审核、成交、下架 |
| 看房预约 | 申请、处理、拒绝、取消、进度 |
| 资源中心 | 百科维护、合同模板上传与下载 |

### 业务工作台

![预约处理 · 实际 Chromium 截图](docs/screenshots/workspace-preview.png)

### 资源中心

![房产百科 · 实际 Chromium 截图](docs/screenshots/resource-preview.png)

截图由 CI 运行真实 WAR 与 Chromium 生成，使用虚构演示数据，来自通过全栈验证的提交 e0759d3；截图页脚仍显示早期前端版本 0.5，发布代码已统一为 0.6.0。

## 工程设计

```mermaid
flowchart LR
  U[Vue 3 / TypeScript] -->|REST / Session| C[Spring MVC / DTO]
  C --> A[AccountService]
  C --> E[EstateService]
  C --> R[ResourceHubService]
  A --> M[MyBatis]
  E --> M
  R --> M
  R --> F[外置文件存储]
  M --> H[(H2 Demo)]
  M --> D[(历史 MySQL 配置)]
```

采用模块化单体，而不是为展示堆砌微服务。核心设计：

- **状态机与事务**：房源/预约状态枚举、服务层转换规则、行锁与 SQL 条件更新，避免重复待处理预约和非法状态变更。
- **身份与资源权限**：BCrypt cost 12、Session ID 轮换、服务端身份来源、资源归属检查及专用响应 DTO。
- **可重现交付**：npm lockfile、Maven WAR、多阶段 Docker 构建、非 root 容器、健康检查、GitHub Actions。
- **隔离演示**：独立 H2 schema 和虚构数据，不依赖缺失的历史数据库备份。

## 目录

```text
frontend/                 Vue 3、TypeScript、Vite、Playwright
src/com/controller/        MVC / REST API 与 DTO
src/com/domain/            房源、预约状态枚举
src/com/service/           Account、Estate、ResourceHub、FileStorage
src/com/dao/               MyBatis Mapper 接口
src/com/mapper/            SQL 映射
src/com/security/          密码、角色、遗留入口检查
src/com/config/            MVC 与演示数据
src/demo/                  H2 演示 schema
tests/                     JUnit / H2 集成测试
WebContent/                旧 JSP 兼容层与前端构建目录
docs/                      架构、API、迁移、截图和发布说明
Dockerfile / compose.yaml  容器化本地演示
```

## 验收记录

[全栈 CI 成功记录](https://github.com/kianWei721/SSM/actions/runs/49325889970)：22 项后端自动化测试，2 项 Chromium 业务流程，Docker Compose 构建与运行，全部通过。当前提交的实际状态以 CI badge 和 Actions 为准。

## 文档

[架构与交付](docs/architecture.md) · [房源与预约 API](docs/estate-api.md) · [资源中心 API](docs/resource-api.md) · [账号迁移](docs/account-migration.md) · [前端开发](docs/frontend.md) · [现代化路线](docs/modernization.md)

## 历史数据库与范围限制

非 demo 模式需通过 DB_URL、DB_USER、DB_PASSWORD 指定历史 MySQL，另可配置 DB_MAX_POOL_SIZE、APP_STORAGE_ROOT、SERVER_ADDRESS 和 SERVER_PORT。历史原始 schema 缺失；使用前必须独立验证状态字段、密码列宽度、唯一索引与价格单位。旧明文密码兼容默认关闭，仅受控迁移时可启用 ALLOW_LEGACY_PLAINTEXT，成功登录后原子升级为 BCrypt。历史 Git 凭据需轮换。

**本项目为作品集演示版本，不是生产就绪系统。** 真实 MySQL 和旧 JSP 全量端到端验证不作为验收门槛；完整用户管理、统计、房源图片上传、跨会话撤销、历史 CSRF、上传内容扫描及审计仍需完善。合同仅为可共享模板资料库，不具备实际签约/电子签章能力。售价万元、租金元/月仅为演示约定。
