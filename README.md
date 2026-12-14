# Real Estate Management Platform

房产交易与经纪业务管理平台 · Spring MVC / MyBatis / JSP

> 历史项目工程化改造基线。保留原有业务，不是生产就绪系统。旧依赖、明文密码、后台与资源级授权、上传安全仍需迁移。

## 业务模块

| 模块 | 原有业务 |
| --- | --- |
| 房源 | 新房、二手房、租房、审核、举报 |
| 用户与经纪人 | 注册、登录、个人资料、经纪人查询 |
| 预约与关注 | 看房预约、房源收藏 |
| 合同 | 合同管理和下载 |
| 评论与百科 | 评论、回复、房产知识 |
| 后台 | 用户、房源、合同、预约与统计 |

## 工程结构

```text
src/com/controller/  MVC 请求处理
src/com/dao/         MyBatis DAO
src/com/mapper/      SQL 映射
src/com/pojo/        实体与查询条件
src/com/security/    初步账号角色与归属规则
src/com/util/        通用工具
WebContent/          JSP 与 Servlet 配置
tests/               JUnit 回归测试
pom.xml              Maven WAR 构建
```

## 本地构建

使用 JDK 8、Maven 3.9；编译目标仍为 Java 7，以降低历史框架迁移风险。

```bash
mvn clean verify
```

预期产物：`target/real-estate.war`。Maven 管理依赖，WAR 不重复打包手工 JAR 或样例上传数据。原 Eclipse 工程与 JAR 暂留作迁移参考。

部署至兼容 javax.servlet 的测试容器（例如 Tomcat 9）。仓库未提供原始数据库初始化脚本，需恢复合法的原数据库备份，并验证旧 JDBC 驱动与 MySQL 版本及认证方式兼容性。为容器进程设置环境变量：

| 配置 | 用途 |
| --- | --- |
| DB_URL | JDBC URL，默认 localhost:3306/secondhouse |
| DB_USER | 数据库专用账号，必填 |
| DB_PASSWORD | 数据库密码，必填 |
| DB_MAX_POOL_SIZE | 最大连接数，默认 20 |

访问 `/real-estate/index.do`。上传功能目前仍依赖解包 WAR 下的可写目录。

## 改造内容

- Maven 构建定义、配置外置、分页参数边界及回归测试。
- Spring 根容器与 MVC 扫描职责分离。
- 前台注册角色白名单、个人资料归属校验，避免通过资料接口修改角色或密码。
- 前后台个人密码修改改为服务端验证旧密码，后台账号列表与编辑页面不再回显密码；管理员可在账号编辑中显式重置密码。
- 后台增加登录及角色入口过滤，部分管理员接口仅管理员可访问；资源级权限仍需补齐。
- 上传请求上限 10 MiB；并非完整的上传安全治理。

构建、数据库启动及端到端行为尚待验证。后续工作见 [工程化路线图](docs/modernization.md)。
