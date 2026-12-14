# Resource Center API

Prefix: /api/v1. Session authentication for non-public endpoints; mutations require X-Estate-Request: 1. All list endpoints return at most 100 rows.

| Method | Endpoint | Role |
| --- | --- | --- |
| GET | /favorites | Signed-in user, own favorites |
| GET | /favorites/{fid} | Signed-in user, own state |
| PUT / DELETE | /favorites/{fid} | Signed-in user, idempotent add/remove |
| GET | /listings/{fid}/comments | Visible listing |
| POST | /listings/{fid}/comments | Signed-in, available listing |
| DELETE | /comments/{id} | Comment author or admin |
| GET | /articles | Public |
| POST | /articles | Admin |
| PUT / DELETE | /articles/{id} | Admin |
| GET | /templates | Signed-in |
| GET | /templates/{id}/download | Signed-in |
| POST | /templates | Admin, multipart title/file |
| DELETE | /templates/{id} | Admin |

Favorites are keyed by user/listing. The demo schema provides a unique constraint. Legacy databases require equivalent uniqueness and InnoDB transaction support. Comments and articles are plain text in Vue. Template files are attachments, not real signed contracts; existing historical documents require review before exposing them to any users. File content scanning and orphan cleanup remain future work.
