# fc-open-sdk-java

蜂巢开放平台 Java SDK 与调用示例。

| 目录 | 说明 |
| --- | --- |
| `fc-open-sdk-java` | SDK 源码，坐标 `com.fw199:fc-open-sdk-java` |
| `fc-open-sdk-java-examples` | 调用示例与联调测试，不随 SDK 发布 |
| `http-sign-examples` | 不引入 SDK 时的多语言签名与请求示例 |

使用说明见 [`fc-open-sdk-java/README.md`](fc-open-sdk-java/README.md)。

```bash
# 安装 SDK 到本地仓库
mvn -pl fc-open-sdk-java -am install

# 运行示例前，先配置本机密钥
cd fc-open-sdk-java-examples
cp local.properties.example local.properties
# 编辑 local.properties，填写 FC_APP_ID / FC_APP_SECRET
```

`AppId`、`AppSecret` 只放在本机 `local.properties` 或环境变量里，不要提交到仓库。
