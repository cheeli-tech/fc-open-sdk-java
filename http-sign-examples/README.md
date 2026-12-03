# HTTP 请求与签名示例

不依赖 SDK，直接按 HTTP 协议接入蜂巢开放平台。本文说明公共参数、签名算法，并给出 Java / TypeScript / PHP / Python / Go 可运行示例。

网关默认：`https://kf.fw199.com/gateway`  
文档：https://docs.fw199.com/  
`AppId`、`AppSecret` 在开放平台申请，用环境变量传入，不要写进仓库。

## 请求约定

| 项 | 说明 |
|----|------|
| Method | `POST` |
| URL | `https://kf.fw199.com/gateway` + 接口路径，例如 `/partner/getshopinfo` |
| Content-Type | `application/x-www-form-urlencoded; charset=UTF-8` |
| 响应 | JSON；业务是否成功看响应体里的 `code`（`0` 表示成功） |

### 公共参数

每个接口表单都要带：

| 参数 | 说明 |
|------|------|
| `appid` | 开放平台 AppId |
| `timestamp` | Unix 时间戳（**秒**） |
| `sign` | 签名（见下文） |

其余字段为业务参数，以各接口文档为准。`sign`、`sign_type` **不参与**签名计算；`appid`、`timestamp` 与业务字段一样参与签名。

## 签名算法

与 Java SDK `Signer.sign` 一致：

1. 取出待签名参数（含 `appid`、`timestamp` 及业务字段；排除 `sign`、`sign_type`；值为 `null` 的跳过）。
2. 按**参数名**字典序排序。
3. 拼接字符串：`appSecret + key1 + value1 + key2 + value2 + ... + appSecret`。
4. 对拼接结果做 **UTF-8 MD5**，输出**小写**十六进制。

注意：

- **请求签名时参数值不做 trim**，发送什么就签什么。
- 从文件读入的 JSON 等，若末尾有换行，请先去掉末尾空白再放入表单，否则签名会不一致。
- 空字符串 `""` 会参与签名（只要不是 null）。

### 手算示例

假设：

```
appSecret = secret123
appid     = demo_app
timestamp = 1700000000
sysid     = 301
shop_code = abc
shop_name = 测试店
```

按 key 排序后拼接：

```
secret123appiddemo_appshop_codeabcshop_name测试店sysid301timestamp1700000000secret123
```

再对该字符串做 MD5，得到 `sign`：`5590f0b9c13a009c052e6185dbd1290b`（可用各语言示例里的 `sign` 函数对照）。

## 示例接口

下列语言示例统一演示：

```
POST https://kf.fw199.com/gateway/partner/getshopinfo
```

业务参数（按你的店铺实际情况填写）：

- `sysid`：平台应用 ID（如 `301` 拼多多云兔）
- `shop_code` / `shop_name`：sysid 为 `204`/`301` 时常用
- `state_id`：其它多数平台用授权链接里的 state

换其它接口时，只改 URL 与业务字段即可，签名步骤相同。

## 运行

先设置环境变量：

```bash
export FC_APP_ID=你的AppId
export FC_APP_SECRET=你的AppSecret
# 可选业务参数
export FC_SYSID=301
export FC_SHOP_CODE=店铺授权码
export FC_SHOP_NAME=店铺名称
# export FC_STATE_ID=授权state
```

| 语言 | 目录 | 运行 |
|------|------|------|
| Java | `java/` | `javac SignAndRequest.java && java SignAndRequest`（需 JDK 8+） |
| TypeScript | `typescript/` | `npx --yes tsx sign-and-request.ts` |
| PHP | `php/` | `php sign_and_request.php`（需开启 openssl/curl） |
| Python | `python/` | `python3 sign_and_request.py`（3.8+，标准库即可） |
| Go | `go/` | `go run .` |

## 与 Java SDK 的关系

若使用本仓库的 `fc-open-sdk-java`，可直接用 `SignedForm.build` / `FcClient`，算法与这里一致，无需手写签名。本目录面向不引入 SDK、或其它语言自行拼 HTTP 的场景。
