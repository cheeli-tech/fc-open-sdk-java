package com.fw199.open.examples.doudian;

import com.fw199.open.kernel.Signer;
import com.fw199.open.examples.ExampleConfig;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.doudian.product.DdProductApi;
import com.fw199.openapi.model.DdProductGetCategories200Response;
import com.fw199.openapi.model.DdProductGetCategories200ResponseData;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 抖店 · 商品相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_DOUDIAN_SELLER_NICK}：抖店 shop_id（可回退 {@code FC_SELLER_NICK}）</li>
 *   <li>{@code FC_DOUDIAN_SYSID}：默认 {@code 207}（上货云）</li>
 * </ul>
 * 对照 HTTP：{@code oceanus/api-tests/rest-client/dd-product-getcategories.autosign.http}
 */
public class ProductExamples {

    @Test
    public void productGetCategories() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DOUDIAN_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DOUDIAN_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_DOUDIAN_SYSID", "207");
        String id = ExampleConfig.value("FC_DOUDIAN_CATEGORY_ID", "0");
        String channel = ExampleConfig.value("FC_DOUDIAN_CATEGORY_CHANNEL", "1");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("id", id);
        form.put("channel", channel);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        DdProductApi api = new DdProductApi(client);

        DdProductGetCategories200Response resp = api.ddProductGetCategories(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                id,
                sysid,
                channel,
                sellerNick);

        assertNotNull(resp);
        assertEquals(0, resp.getCode());
        DdProductGetCategories200ResponseData data = resp.getData();
        assertNotNull(data);
        System.out.printf("dd product/getcategories ok: category_list=%s%n",
                data.getCategoryList() == null ? 0 : data.getCategoryList().size());
    }
}
