# 栖境 Estate · Vue 3 工作台

新门户为独立 Vue 3 + TypeScript 应用，Vite 构建输出至 WebContent/app，再由 Maven 打包入 WAR。采用同源 Session 与 REST API，无需单独部署前端服务器。

## 本地开发

终端一：在根目录执行 Maven 构建，然后启动 `java -jar target/real-estate.war --spring.profiles.active=demo`。

终端二：进入 frontend，执行 `npm install` 与 `npm run dev`。Vite 仅监听本机并将 API、图片请求代理到 8080。Node.js 22.12+。

完整交付：先在 frontend 执行 npm run build，再在根目录 mvn clean verify；运行 WAR，打开 http://127.0.0.1:8080/。

## 演示范围

- 房源门户：分类、名称搜索、分页、详情、看房预约。
- 账号：注册、登录、退出、Session 恢复。
- 工作台：房源发布、资料编辑、委托审核、成交、下架；个人预约与管理范围内的预约处理。
- 演示数据来自独立 demo profile 的 H2 内存库，不依赖原 MySQL 数据，也不包含真实用户信息。
- 演示价格单位约定为售价万元、租金元/月；没有图片时使用明确标注的原创建筑概念插画。
- 新门户覆盖收藏、评论、百科、合同模板上传与下载；尚未覆盖房源图片上传、完整用户管理、统计和真实合同履约。管理员工作台不是完整的系统管理后台。

## 验收

CI 运行 Vue TypeScript 检查、Vite build、Maven verify，并启动实际 WAR 的 demo profile；Chromium 冒烟测试浏览、登录、预约与经纪人审批。真实 MySQL 和旧 JSP 全量 E2E 不属于本阶段验收。该版本不能作为生产系统直接发布。
