# Real Estate Management Platform

房产交易与经纪业务管理平台 · Java 17 / Spring Boot 4.1 / MyBatis / Vue 3

> 历史项目现代化重构（0.6.0-SNAPSHOT）。保留已有业务，逐步替换遗留实现。当前新增/修改密码均使用 BCrypt；历史明文兼容默认关闭。仍缺少完整资源级授权与 CSRF，不可公开部署。

## 业务模块

| 模块 | 原有业务 |
| --- | --- |
| 房源 | 新房、二手房、租房、审核、举报 |
| 用户与经纪人 | 注册、登录、个人资料、经纪人查询 |
| 预约与关注 | 看房预约、房源收藏 |
| 合同 | 合同管理与模板下载 |
| 评论与百科 | 评论、回复、房产知识 |
| 后台 | 用户、房源、合同、预约与统计 |

## 技术架构

Java 17 · Spring Boot 4.1.2 · MyBatis Starter 4.0.0 · HikariCP · MySQL Connector/J · Jakarta Servlet · JSP/JSTL · Maven · GitHub Actions

```text
src/com/RealEstateApplication.java  应用启动入口
src/com/controller/                 遗留 MVC 与 JSON 接口
src/com/dao/                        MyBatis DAO
src/com/mapper/                     SQL 映射
src/com/pojo/                       实体及查询条件
src/com/security/                   账号角色、归属及后台入口检查
src/com/service/                    账号业务服务、外置文件存储
src/com/config/                     MVC 配置
src/application.yml                 应用配置
WebContent/                         JSP 与静态资源
tests/                              JUnit 5、H2 Mapper 集成测试
```

## 本地运行

需要 JDK 17、Maven 3.9、恢复后的 MySQL 历史数据库。仓库没有真实初始化 SQL，H2 测试仅使用最小账号表 fixture，不代表完整业务数据库。

```bash
mvn clean verify
export DB_USER=estate_app
export DB_PASSWORD='replace-with-local-password'
export DB_URL='jdbc:mysql://localhost:3306/secondhouse?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC'
java -jar target/real-estate.war
```

Windows PowerShell 使用 `$env:DB_USER = "estate_app"` 等方式设置环境变量。默认只监听 127.0.0.1:8080；访问 `http://127.0.0.1:8080/index.do`，健康检查 `/actuator/health`。不得以真实数据或公开网络验证尚未完成安全治理的版本。

| 环境变量 | 用途 |
| --- | --- |
| DB_URL | JDBC URL |
| DB_USER / DB_PASSWORD | 必填，数据库专用账号 |
| DB_MAX_POOL_SIZE | Hikari 连接池上限，默认 20 |
| APP_STORAGE_ROOT | 外置上传目录，默认 ./data/uploads |
| SERVER_ADDRESS / SERVER_PORT | 默认 127.0.0.1 / 8080 |
| ALLOW_LEGACY_PLAINTEXT | 默认 false；仅受控迁移时显式启用 |

原图片和合同样例不打入 WAR。历史数据如需迁移，将可信图片文件复制到 APP_STORAGE_ROOT/images，将合同模板复制到 APP_STORAGE_ROOT/contracts，保留数据库路径引用。新文件采用随机名称；图像检查仅为格式签名识别，不是完整内容扫描，合同仅限制扩展名并作为附件下载。

## 改造内容

- 替换旧 Spring XML 和手工 JAR，迁移 Jakarta Servlet 与标准 MultipartFile。
- Maven 可执行 WAR、JDK 17 CI、HikariCP、现代 MySQL 驱动。
- 使用 Spring MVC JSON 序列化替代 json-lib，保留 success/msg 等前端字段。
- 外置上传目录、随机文件名、限制文件类型及大小、下载路径校验。
- 保留原有 JSP 作为历史兼容层；新增 Vue 3 房源门户与工作台，采用 REST API。
- 增加账号角色、分页、后台入口、文件存储和 Mapper 运行验证用例。

## 账号安全与验收

- AccountService 负责登录、注册、密码变更、管理员更新、归属校验和事务边界。
- 新密码使用 BCrypt cost 12；会话与账号展示对象不保留密码字段。
- 登录成功轮换 session ID，主动修改自己的密码后注销当前会话。
- 历史明文密码默认拒绝；受控迁移时可显式启用兼容并在成功认证后原子升级。
- 迁移前应检查 myuser.pwd 至少能容纳 60 字符（建议 VARCHAR(255)），以及 (login, role) 唯一约束。详见 [账号迁移说明](docs/account-migration.md)。

本次作品集验收以 Maven CI、单元测试、H2 Mapper 与账号服务集成测试为准；真实 MySQL 和旧 JSP 全量端到端验证不作为交付门槛，仍未声明生产可用。后续见 [工程化路线图](docs/modernization.md)。

## 核心领域 API

房源发布、审核、下架、成交以及看房预约申请、同意、拒绝、取消由 EstateService 统一处理；详情及预约使用专用响应 DTO。详见 [API 与状态机](docs/estate-api.md)。

## 无需 MySQL 的本地演示

使用 JDK 17、Maven 3.9、Node.js 22（建议 22.12+）。

```bash
cd frontend
npm install
npm run build
cd ..
mvn clean verify
java -jar target/real-estate.war --spring.profiles.active=demo
```

打开 http://127.0.0.1:8080/app/index.html。演示模式使用 H2 内存库及虚构数据，重启后恢复初始数据。账号 buyer（普通用户）、agent（经纪人）、admin（管理员），统一演示密码 EstateDemo123。仅限本地演示；不要将 demo profile 或演示账号用于公开部署。

房源售价单位在演示中约定为万元，租金为元/月；真实历史数据库未核验单位。演示仅覆盖新门户的账号、房源和预约模块，不初始化旧 JSP 的所有表。

## Docker Compose 一键演示

需要 Docker Engine / Docker Desktop 与 Compose v2。默认仅映射到本机 127.0.0.1:18080，使用 H2 demo profile 与虚构数据，无需 MySQL、Node.js 或 Maven 的本地安装。

```bash
docker compose up -d --build --wait
```

访问 http://127.0.0.1:18080/，使用上方演示账号。停止并删除演示容器：`docker compose down`（内存数据会丢失）。镜像构建需要联网拉取依赖，应用运行时不依赖外部服务。不要将端口映射改为公网地址或使用演示账号处理真实业务。

## 核心业务与资源中心

- 新门户增加我的收藏、房源评论、房产百科、合同模板资料库；管理员可维护百科及模板元数据。
- 收藏使用归属约束、幂等操作及行锁；评论限长度、按作者/管理员授权，Vue 以文本方式渲染。
- 合同模板模块不提供实际电子签章、真实签约、合同审批或法律服务；只允许登录用户下载，管理员仅应上传可共享的模板。上传文件扩展名限制不等同于内容扫描，删除模板元数据不自动清理磁盘文件。
- [架构与交付说明](docs/architecture.md) · [资源中心 API](docs/resource-api.md) · [前端说明](docs/frontend.md)。

验收覆盖 Maven、Vue、H2、现代门户浏览器冒烟及本地容器演示；真实 MySQL、旧 JSP 全量验证和生产安全验收不在本作品集交付范围内。
