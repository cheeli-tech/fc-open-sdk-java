# fc-open-sdk-java

蜂巢开放平台 Java SDK，Java 8。坐标 `com.fw199:fc-open-sdk-java`。
蜂巢开放平台文档：https://docs.fw199.com/

```
com.fw199.open.kernel          手写内核：Signer、FcClient、SignedForm、OpenApiClients
com.fw199.openapi.<平台>.<业务>  按平台生成的 Api，例如 pdd.goods.PddGoodsApi
com.fw199.openapi.model        生成的请求/响应模型
com.fw199.openapi.sms|rpa|printer  手写业务封装
```

网关默认 `https://kf.fw199.com/gateway`。`AppId` 和 `AppSecret` 在开放平台申请，只放在本机配置或环境变量里，不要写进代码仓库。

## 引用

在本仓库执行 `mvn -pl fc-open-sdk-java -am install` 后，其他工程可以这样引用：

```xml
<dependency>
    <groupId>com.fw199</groupId>
    <artifactId>fc-open-sdk-java</artifactId>
    <version>1.1.0-SNAPSHOT</version>
</dependency>
```

## 调用

手写客户端会自己填 `appid`、`timestamp`、`sign`：

```java
FcClient client = FcClient.builder()
        .endpoint("https://kf.fw199.com")
        .appId(appId)
        .appSecret(appSecret)
        .build();
FcResponse response = client.sms().sendV2(requestData);
```

生成的 `*Api` 不内置签名。业务参数交给 `SignedForm.build`，再传给 Api 方法：

```java
ApiClient apiClient = OpenApiClients.create("https://kf.fw199.com/gateway");
Map<String, String> form = SignedForm.build(appId, appSecret, bizParams);
```

`Signer.sign` 按发送的原始参数值计算签名，不会去掉首尾空白。从文件读入 JSON 时，调用方先去掉末尾空白再放入参数。

不引入 SDK、或其它语言自行拼 HTTP 时，见仓库根目录 [`http-sign-examples/`](../http-sign-examples/)（Java / TypeScript / PHP / Python / Go）。

## 示例

联调代码在 `fc-open-sdk-java-examples`。第一次运行：

```bash
cd fc-open-sdk-java-examples
cp local.properties.example local.properties
```

在 `local.properties` 里填写 `FC_APP_ID`、`FC_APP_SECRET`，以及对应平台的商家账号。这个文件已加入 `.gitignore`，只留在本机。也可以用环境变量或 `-D` 传入，优先级是 `-D`、环境变量、`local.properties`。

未配置账号的测试会跳过，不会用仓库里的默认密钥去请求线上。
