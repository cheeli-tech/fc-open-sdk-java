# fc-open-sdk-java

蜂巢开放平台 **唯一** Java SDK（手写内核 + OpenAPI 生成客户端）。

```
com.fw199.open.kernel/               # 手写内核：Signer、FcClient、SignedForm、OpenApiClients
com.fw199.openapi/                   # 生成 Invoker：ApiClient、JSON（sync 覆盖）
com.fw199.openapi.{平台}.{业务}/      # 生成 Api，如 pdd.goods.PddGoodsApi
com.fw199.openapi.sms|rpa|printer/   # 手写业务（sync 保留）
com.fw199.openapi.model/             # 生成模型
```

## 同步生成源码

生成目录会被覆盖；**手写** `openapi/sms|rpa|printer` 由脚本备份恢复。勿手改其余 openapi 生成文件。

1. oceanus：`cd docs-api/fern && npm run sdk:java`
2. 本仓库：`bash scripts/sync_generated_java_sdk.sh`

或一步：`npm run sdk:java:sync`（在 oceanus `docs-api/fern`）。

## 调用

```java
import com.fw199.open.kernel.Signer;
import com.fw199.open.kernel.SignedForm;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.openapi.pdd.goods.PddGoodsApi;
```

签名用 `Signer.sign` / `SignedForm.build`（参数值不 trim）。联调示例见 `fc-open-sdk-java-examples`。

## 打包

```bash
mvn -pl fc-open-sdk-java -am package -DskipTests
```
