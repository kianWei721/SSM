# 工程化路线图

## Phase 1 — 兼容性基线

Maven、配置外置、分页及账号权限修复。首次 CI 因遗留 MySQL 5.1.7 坐标不可解析而失败。

## Phase 2 — 运行时迁移

Java 17 / Spring Boot 4.1 / MyBatis Starter / Jakarta Servlet / HikariCP；替换 XML 启动配置、旧 JSON 库、手工 JAR。文件外置存储及测试夹具。保留 JSP 和 .do 路由以缩小迁移范围。

验收要求：Maven verify 成功、WAR 启动、真实测试库兼容性与 JSP/业务流程通过。CI 以实际 Actions 结果为准。

## Phase 3 — 业务与安全

- 恢复真实数据库结构，建立脱敏 schema、约束及迁移脚本。
- BCrypt 或 Argon2id 密码迁移与重置机制、会话固定防护、CSRF 与完整 RBAC。
- 按资源授权房源、预约、关注、评论、合同；确认合同是否公开模板。
- 上传完整内容验证、容量配额、恶意文档扫描和下载策略。
- 检查动态 SQL 来源；提取 Service、DTO、事务边界、统一错误响应。
- 为房源发布、审核、预约、合同与审计建模并增加集成测试。

## Phase 4 — 产品体验

Vue 3 + TypeScript 前后端分离、运营后台与房源门户、可观测性、Docker Compose、演示数据和端到端测试。

当前不是生产就绪版本。轮换曾出现在旧提交中的数据库凭据；历史记录未被改写。
