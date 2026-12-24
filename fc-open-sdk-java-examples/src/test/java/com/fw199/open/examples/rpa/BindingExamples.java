package com.fw199.open.examples.rpa;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.JSON;
import com.fw199.openapi.model.RpaBindingCodes200Response;
import com.fw199.openapi.model.RpaBindingCodes200ResponseData;
import com.fw199.openapi.rpa.binding.RpaBindingApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * RPA · 店铺绑定码联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_TB_SELLER_NICK}：淘宝绑定码；未配置则跳过（会真实生成一次性绑定码）</li>
 *   <li>{@code FC_SHOPEE_SHOP_ID} / {@code FC_SHOPEE_REGION}：Shopee 绑定码；未配置则跳过</li>
 *   <li>{@code FC_SHOPEE_SHOP_NAME}：可选店铺名</li>
 * </ul>
 * 对照 HTTP：{@code POST /gateway/rpa/binding-codes}
 */
public class BindingExamples {

    /** 为已授权淘宝店铺生成绑定码。 */
    @Test
    public void rpaBindingCodes() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_TB_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_TB_SELLER_NICK / FC_SELLER_NICK");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("sellerNick", sellerNick);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        RpaBindingApi api = new RpaBindingApi(client);

        // 参数顺序：appid, sign, timestamp, platform, region, sellerNick, shopId, shopName
        RpaBindingCodes200Response resp = api.rpaBindingCodes(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                null,
                sellerNick,
                null,
                null);

        assertBindingSuccess(resp);
    }

    /** 为 Shopee 店铺生成绑定码。 */
    @Test
    public void rpaShopeeBindingCodes() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String shopId = ExampleConfig.value("FC_SHOPEE_SHOP_ID", "");
        String region = ExampleConfig.value("FC_SHOPEE_REGION", "");
        Assumptions.assumeFalse(shopId.isEmpty() || region.isEmpty(),
                "跳过：未配置 FC_SHOPEE_SHOP_ID / FC_SHOPEE_REGION");
        String shopName = ExampleConfig.value("FC_SHOPEE_SHOP_NAME", "");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("platform", "shopee");
        biz.put("shopId", shopId);
        biz.put("region", region);
        if (!shopName.isEmpty()) {
            biz.put("shopName", shopName);
        }
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        RpaBindingApi api = new RpaBindingApi(client);

        RpaBindingCodes200Response resp = api.rpaBindingCodes(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                "shopee",
                region,
                null,
                shopId,
                shopName.isEmpty() ? null : shopName);

        assertBindingSuccess(resp);
    }

    private static void assertBindingSuccess(RpaBindingCodes200Response resp) {
        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        RpaBindingCodes200ResponseData data = resp.getData();
        assertNotNull(data, "data 为空");
        assertNotNull(data.getBindingCode(), "bindingCode 为空");
        assertFalse(data.getBindingCode().trim().isEmpty(), "bindingCode 为空");
        assertNotNull(data.getExpiresIn(), "expiresIn 为空");
        assertNotNull(data.getExpiresAt(), "expiresAt 为空");
    }
}
