# xhy-es 接口契约与行为目录

- 路由总数：**3** 条（其中含 LLM 行为说明：**3** 条）

## ServerController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/admin/es/server/searchMember` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/4effd07a36c5dd4d.md) |
| `GET` | `/admin/es/server/searchArticleByEs` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/214756b5025d03b1.md) |
| `POST` | `/admin/es/server/searchInfoSetByEs` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/965c13b907fe928b.md) |
