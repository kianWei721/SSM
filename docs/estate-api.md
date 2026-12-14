# 房源与预约 API / 领域状态机

所有 API 使用 /api/v1 前缀，沿用登录 Session（旧登录页 /login.jsp）。JSON 写请求需 Content-Type: application/json 和 X-Estate-Request: 1；同源浏览器调用。不是全站 CSRF 防护方案。

| Method | Path | Description |
| --- | --- | --- |
| GET | /listings?page=1&size=20 | 公开在售/在租列表 |
| GET | /listings/{id} | 公开或有权限详情 |
| POST | /listings | 发布房源 |
| PATCH | /listings/{id}/status | 状态流转 |
| POST | /appointments | 提交看房预约 |
| GET | /appointments/mine | 本人最近 100 条预约 |
| GET | /appointments/{id} | 预约人或房源管理者详情 |
| PATCH | /appointments/{id}/status | 处理/取消 |

POST /listings body: {"title":"示例房源","type":"二手房","salePrice":100,"areaSize":85,"area":"示例区域","agentId":null}

PATCH /listings/{id}/status: {"status":"CLOSED"}

POST /appointments: {"listingId":1,"phone":"13800000000","message":"希望周末看房"}

PATCH /appointments/{id}/status: {"status":"ACCEPTED","reply":"周末可安排"}

## Listing state

PENDING（委托审核）→ AVAILABLE（未成交）或 WITHDRAWN（已下架）；
AVAILABLE → CLOSED（已成交）或 WITHDRAWN。终态不允许回退。自有发布直接可见；委托发布由指定经纪人或管理员审核。编辑不接受客户端传入的状态、发布人、委托人、举报数、创建时间。旧删除动作改为下架以保留历史。

## Appointment state

PENDING（申请，兼容历史 NULL）→ ACCEPTED（同意）/ REJECTED（不同意）/ CANCELLED（已取消）。终态不回退。只有本人或管理员可取消，管理者可处理。申请人从 Session 获取，不能指定其他用户 ID。

通过锁定关联房源行序列化发布后状态变化与预约申请，条件更新保护同一状态只能被消费一次。重复待处理预约检查在房源锁内进行；需要 InnoDB 等支持行锁的事务数据库，生产数据库未验收。下架/成交不会自动修改已有预约，可拒绝或取消待处理预约，但不可再接受。

## Limits

旧 JSP 并未全量验收。未完整覆盖其他遗留模块的权限、CSRF、富文本 XSS、审计或真实数据库字段兼容。新增中文终态需确认原 status 列长度/枚举约束。预约不包含结构化时间段，暂不做时间冲突排程。API 不返回嵌套用户实体或密码。

## Vue 门户扩展

- POST /auth/login：login、password、role；GET /auth/me；POST /auth/logout；POST /auth/register。
- GET /agents：经纪人 ID 和名称。
- GET /listings 支持 keyword/type；GET /listings/mine 返回当前管理范围最多 100 条，管理员可查看最近 100 条全部房源。
- PUT /listings/{id}：资料更新，不改变归属及状态。
- GET /appointments/managed：本人管理房源的最近 100 条预约，管理员可查看全量范围的最近 100 条。
- JSON 写请求继续要求 X-Estate-Request: 1；登出无需 JSON 请求体。
