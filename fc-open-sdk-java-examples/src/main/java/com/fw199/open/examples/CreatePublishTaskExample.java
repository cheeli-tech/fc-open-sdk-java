package com.fw199.open.examples;

import com.fw199.open.kernel.FcClient;
import com.fw199.openapi.rpa.CreatePublishTaskRequest;
import com.fw199.openapi.rpa.PublishTask;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * 创建 RPA 发布任务。
 * <p>
 * 运行前设置环境变量或 JVM 参数：FC_APP_ID、FC_APP_SECRET、FC_SELLER_NICK。
 * 可选 FC_ENDPOINT，默认 https://kf.fw199.com。
 */
public class CreatePublishTaskExample {

    public static void main(String[] args) throws Exception {
        String product = "{\n"
                + "  \"productId\": \"taobao-test-cat001\",\n"
                + "  \"platform\": \"taobao\",\n"
                + "  \"sellerNick\": \"" + ExampleConfig.required("FC_SELLER_NICK") + "\",\n"
                + "  \"title\": \"SDK示例商品-请勿购买\",\n"
                + "  \"price\": 1,\n"
                + "  \"quantity\": 1\n"
                + "}";
        if (args.length > 0) {
            // 文件末尾换行不参与签名，读取后去掉末尾空白。
            product = new String(Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8)
                    .replaceAll("\\s+$", "");
        }
        FcClient client = ExampleConfig.client();
        try {
            String productId = "sdk-example-" + (System.currentTimeMillis() / 1000L);
            PublishTask task = client.rpa().createPublishTask(new CreatePublishTaskRequest(
                    ExampleConfig.required("FC_SELLER_NICK"), productId, product)
                    .platform("taobao")
                    .idempotencyKey("rpa-sdk-" + (System.currentTimeMillis() / 1000L)));
            System.out.println(task.getTaskId() + " " + task.getStatus());
        } finally {
            client.close();
        }
    }
}
