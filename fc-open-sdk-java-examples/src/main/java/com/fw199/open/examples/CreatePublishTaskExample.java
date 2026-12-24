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

        //　淘宝账号
        String sellerNick = ExampleConfig.required("FC_TB_SELLER_NICK");
        String productId = "my-erp-item-" + (System.currentTimeMillis() / 1000L);

        String product = "{\n" +
                "  \"productId\": \"" + productId + "\",\n" +
                "  \"itemNo\": \"yiyi2025A2853\",\n" +
                "  \"platform\": \"taobao\",\n" +
                "  \"sellerNick\": \""+ sellerNick+"\",\n" +
                "  \"title\": \"美式咖色华夫格长袖t恤女早秋慵懒风宽松休闲薄卫衣-请勿购买2\",\n" +
                "  \"shopping_title\": \"美式慵懒风华夫格长袖卫衣女\",\n" +
                "  \"category\": {\n" +
                "    \"path\": [\"女装/女士精品\", \"卫衣/绒衫\"],\n" +
                "    \"leafName\": \"卫衣/绒衫\"\n" +
                "  },\n" +
                "  \"main_images_1_1\": [\n" +
                "    \"https://img.alicdn.com/imgextra/i4/661153176/O1CN01pk1Up5SpQEK37MJM_!!661153176.jpg\",\n" +
                "    \"https://img.alicdn.com/imgextra/i1/661153176/O1CN01f2G4am7rfqC37MJM_!!661153176.jpg\"\n" +
                "  ],\n" +
                "  \"main_images_3_4\": [],\n" +
                "  \"description_images\": [\n" +
                "    {\n" +
                "      \"src\": \"https://img.alicdn.com/imgextra/i4/661153176/O1CN01sU38kVUbtIJ37MRc_!!661153176.jpg\",\n" +
                "      \"width\": 755,\n" +
                "      \"height\": 674\n" +
                "    },\n" +
                "    {\n" +
                "      \"src\": \"https://img.alicdn.com/imgextra/i3/661153176/O1CN01v0mbLrP6PgH2R45u_!!661153176.png\",\n" +
                "      \"width\": 588,\n" +
                "      \"height\": 674\n" +
                "    }\n" +
                "  ],\n" +
                "  \"shopcat\": [\"测试类目>测试类目-子2\", \"测试3\"],\n" +
                "  \"price\": 600,\n" +
                "  \"quantity\": 30,\n" +
                "  \"properties\": {\n" +
                "    \"品牌\": \"无品牌/无注册商标\",\n" +
                "    \"适用人群\": \"成人\",\n" +
                "    \"吊牌价\": \"998\",\n" +
                "    \"上市年份季节\": \"2026年冬季\",\n" +
                "    \"面料\": \"亚麻\",\n" +
                "    \"版型分类\": \"标准\",\n" +
                "    \"货号\": \"yiyi2025A2853\",\n" +
                "    \"性别\": \"女\",\n" +
                "    \"是否商场同款\": \"否\",\n" +
                "    \"厚薄\": \"常规\",\n" +
                "    \"是否连帽\": \"否\",\n" +
                "    \"发货时间\": \"48小时内发货\",\n" +
                "    \"库存扣减方式\": \"拍下减库存\",\n" +
                "    \"上架时间\": \"放入仓库\",\n" +
                "    \"材质成分\": {\n" +
                "      \"items\": [\n" +
                "        { \"材质\": \"绵羊毛\", \"含量(%)\": \"70.0\" },\n" +
                "        { \"材质\": \"山羊绒(羊绒)\", \"含量(%)\": \"30.0\" }\n" +
                "      ],\n" +
                "      \"image\": \"https://img.alicdn.com/imgextra/i3/661153176/O1CN01OkC0A3vQMPJ5fyTQ_!!661153176.jpg\"\n" +
                "    }\n" +
                "  },\n" +
                "  \"colorImages\": {\n" +
                "    \"咖啡色\": \"https://img.alicdn.com/imgextra/i4/225325839/O1CN01QDYe6g1t0JmLh5pF0~crop,256,0,1536,2048~_!!225325839.png\",\n" +
                "    \"白色\": \"https://img.alicdn.com/imgextra/i4/225325839/O1CN01QDYe6g1t0JmLh5pF0~crop,256,0,1536,2048~_!!225325839.png\"\n" +
                "  },\n" +
                "  \"skus\": [\n" +
                "    {\n" +
                "      \"attributes\": { \"颜色分类\": \"白色\", \"尺码\": \"S\" },\n" +
                "      \"price\": 600,\n" +
                "      \"stock\": 1,\n" +
                "      \"outerId\": \"outid001\",\n" +
                "      \"是否加绒\": \"否\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"attributes\": { \"颜色分类\": \"白色\", \"尺码\": \"M\" },\n" +
                "      \"price\": 600,\n" +
                "      \"stock\": 1,\n" +
                "      \"outerId\": \"outid002\",\n" +
                "      \"是否加绒\": \"否\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"attributes\": { \"颜色分类\": \"咖啡色\", \"尺码\": \"S\" },\n" +
                "      \"price\": 600,\n" +
                "      \"stock\": 4,\n" +
                "      \"outerId\": \"outid003\",\n" +
                "      \"是否加绒\": \"否\"\n" +
                "    },\n" +
                "    {\n" +
                "      \"attributes\": { \"颜色分类\": \"咖啡色\", \"尺码\": \"M\" },\n" +
                "      \"price\": 600,\n" +
                "      \"stock\": 4,\n" +
                "      \"outerId\": \"outid004\",\n" +
                "      \"是否加绒\": \"否\"\n" +
                "    }\n" +
                "  ],\n" +
                "  \"logistics\": {\n" +
                "    \"deliveryTimeMode\": \"按商品统一设置\",\n" +
                "    \"deliveryTime\": \"48小时内发货\",\n" +
                "    \"shippingArea\": \"大陆及港澳台\",\n" +
                "    \"shippingType\": \"单一发货地\",\n" +
                "    \"shippingPlace\": [\"浙江\", \"温州\"],\n" +
                "    \"extractWay\": \"使用物流配送\",\n" +
                "    \"freightTemplateName\": \"TEST的副本\",\n" +
                "    \"weightKg\": \"1\"\n" +
                "  },\n" +
                "  \"afterSale\": {\n" +
                "    \"supportSevenDayReturn\": true\n" +
                "  }\n" +
                "}";
        if (args.length > 0) {
            // 文件末尾换行不参与签名，读取后去掉末尾空白。
            product = new String(Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8)
                    .replaceAll("\\s+$", "");
        }
        FcClient client = ExampleConfig.client();
        try {

            PublishTask task = client.rpa().createPublishTask(new CreatePublishTaskRequest(
                    sellerNick, productId, product)
                    .platform("taobao")
                    .idempotencyKey("rpa-sdk-" + (System.currentTimeMillis() / 1000L)));
            System.out.println(task.getTaskId() + " " + task.getStatus());
        } finally {
            client.close();
        }
    }
}
