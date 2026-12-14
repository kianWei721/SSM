# v0.6.0 · 栖境 Estate（作品集演示版）

从传统 SSM / JSP 课程项目重构为 Java 17、Spring Boot 4.1、MyBatis 与 Vue 3 的模块化单体应用。

- 账号注册、BCrypt、会话登录与角色授权。
- 房源、预约状态机，事务行锁、条件更新、资源归属检查。
- Vue 房源门户、工作台、收藏、评论、百科、合同模板。
- H2 虚构数据、可执行 WAR、Docker Compose。
- 前后端构建、22 项后端测试、2 项现代门户浏览器流程及 Docker Compose 验证。

## 体验

JDK 17 环境下，下载 real-estate.war 并执行：

```bash
java -jar real-estate.war --spring.profiles.active=demo
```

打开 http://127.0.0.1:8080/。演示账户 buyer / agent / admin，统一密码 EstateDemo123，分别选择普通用户 / 经纪人 / 管理员。仅使用本机和虚构数据。

或在源码目录运行 `docker compose up -d --build --wait`，访问 http://127.0.0.1:18080/。

## 范围声明

这是可运行的作品集版本，不是生产发布认证。不包含真实 MySQL 数据库兼容性验证、旧 JSP 全量端到端测试、真实签约及生产级安全验收。完整用户管理、统计、房源图片上传、历史接口 CSRF、文件内容扫描和数据迁移仍需继续完善。旧历史凭据应轮换；本次未改写 Git 历史。
