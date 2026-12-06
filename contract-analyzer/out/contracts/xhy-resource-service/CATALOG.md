# xhy-resource-service 接口契约与行为目录

- 路由总数：**9** 条（其中含 LLM 行为说明：**9** 条）

## CosController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `ANY` | `/resource/cos/auth` |  | `public_ignore_path` | `TRIVIAL` | - | [✨ LLM](docs/eb94f3454d2e7985.md) |
| `ANY` | `/resource/cos/authNew` |  | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/7bd37b70d8f4d614.md) |
| `POST` | `/resource/cos/authV2` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/f89cce8556ef6f38.md) |
| `ANY` | `/resource/cos/auth4Inner` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/e951e6c219486d09.md) |
| `POST` | `/resource/cos/snapshot` |  | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/8dcebd724e71bea1.md) |
| `GET` | `/resource/cos/downloadToCos` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/7fe5c20aae8c5c6b.md) |
| `GET` | `/resource/cos/getCosPrivateDownloadUrl` |  | `public_ignore_path` | `SIMPLE_CRUD` | - | [✨ LLM](docs/cb23d1750aa90c11.md) |

## ResourceController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `GET` | `/resource/pdf2Images` |  | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/547380e60792d682.md) |

## UEditorController

| 方法 | 路径 | 摘要 | 权限 | 复杂度 | 读写表 | 文档 |
| --- | --- | --- | --- | --- | --- | --- |
| `ANY` | `/resource/config` |  | `public_ignore_path` | `COMPLEX` | - | [✨ LLM](docs/58efdd9305e6e886.md) |
