package com.fw199.open.examples;

import com.fw199.open.kernel.Signer;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.TaobaoPictureCategoryAdd200Response;
import com.fw199.openapi.taobao.picture.PictureApi;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 用生成 SDK {@link PictureApi} + 手写 {@link Signer} 做只读冒烟。
 * <p>
 * 配置见模块根目录 {@code local.properties}（可从 {@code local.properties.example} 复制）。
 */
public final class PictureCategoryGetGeneratedExample {

    private PictureCategoryGetGeneratedExample() {
    }

//    public static void main(String[] args) throws Exception {
//        String appId = ExampleConfig.appId();
//        String appSecret = ExampleConfig.appSecret();
//        String endpoint = ExampleConfig.gateway();
//        String sellerNick = ExampleConfig.sellerNick();
//        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);
//
//        Map<String, String> form = new LinkedHashMap<String, String>();
//        form.put("appid", appId);
//        form.put("timestamp", timestamp);
//        if (!sellerNick.isEmpty()) {
//            form.put("tb_seller_nick", sellerNick);
//        }
//        form.put("sign", Signer.sign(form, appSecret));
//
//        ApiClient client = new ApiClient();
//        client.setBasePath(endpoint);
//        PictureApi api = new PictureApi(client);
//
//        TaobaoPictureCategoryAdd200Response resp = api.taobaoPictureCategoryGet(
//                form.get("appid"),
//                form.get("sign"),
//                form.get("timestamp"),
//                null,
//                null,
//                sellerNick.isEmpty() ? null : sellerNick,
//                null);
//
//        System.out.println("code=" + resp.getCode()
//                + " message=" + resp.getMessage()
//                + " trace_id=" + resp.getTraceId());
//        if (resp.getCode() == null || resp.getCode().intValue() != 0) {
//            System.exit(1);
//        }
//    }
}
