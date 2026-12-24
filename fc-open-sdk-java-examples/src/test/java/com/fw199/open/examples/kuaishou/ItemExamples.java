package com.fw199.open.examples.kuaishou;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.Signer;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.JSON;
import com.fw199.openapi.kuaishou.item.KsItemApi;
import com.fw199.openapi.model.KsItemList200Response;
import com.fw199.openapi.model.KsItemNewPrecheck200Response;
import com.fw199.openapi.model.KsItemNewPrecheck200ResponseData;
import com.fw199.openapi.model.KsItemSkuPriceUpdate200Response;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 快手 · 商品相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_KS_SELLER_NICK}：快手店铺标识（可回退 {@code FC_SELLER_NICK}）</li>
 *   <li>{@code FC_KS_LEAF_CATEGORY_ID}：叶子类目 ID（可选，不配则不校验类目规则）</li>
 * </ul>
 * 上游文档：
 * <a href="https://open.kwaixiaodian.com/zone/new/docs/api?name=open.item.new.precheck&version=1">open.item.new.precheck</a>
 */
public class ItemExamples {

    /** 新增商品预校验：POST /ks/item/new/precheck，权限 ks_open_item_new_precheck。 */
    @Test
    public void itemNewPrecheck() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_KS_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_KS_SELLER_NICK / FC_SELLER_NICK");

        // 可选：不配则不传，上游不校验类目相关规则
        String leafCategoryId = ExampleConfig.value("FC_KS_LEAF_CATEGORY_ID", "30428");
        if (leafCategoryId.isEmpty()) {
            leafCategoryId = null;
        }
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        // 只放会真正 POST 的字段，与 KsItemApi 一致
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        if (leafCategoryId != null) {
            form.put("leafCategoryId", leafCategoryId);
        }
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        KsItemApi api = new KsItemApi(client);

        // 参数顺序：appid, sign, timestamp, leafCategoryId, sellerNick
        KsItemNewPrecheck200Response resp = api.ksItemNewPrecheck(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                leafCategoryId,
                sellerNick);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        System.out.println("itemNewPrecheck raw: " + client.getJSON().serialize(resp));
    }

    /** 更新在线商品价格：POST /ks/item/sku/price/update，权限 ks_item_sku_price_update。 */
    @Test
    public void itemSkuPriceUpdate() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_KS_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_KS_SELLER_NICK / FC_SELLER_NICK");

        String itemId = ExampleConfig.value("FC_KS_ITEM_ID", "");
        String skuId = ExampleConfig.value("FC_KS_SKU_ID", "");
        String price = ExampleConfig.value("FC_KS_SKU_PRICE", "");
        Assumptions.assumeFalse(itemId.isEmpty() || skuId.isEmpty() || price.isEmpty(),
                "跳过：未配置 FC_KS_ITEM_ID / FC_KS_SKU_ID / FC_KS_SKU_PRICE（price 单位：分）");

        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("itemId", itemId);
        form.put("skuId", skuId);
        form.put("price", price);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        KsItemApi api = new KsItemApi(client);

        // 参数顺序：appid, sign, timestamp, itemId, price, skuId, sellerNick
        KsItemSkuPriceUpdate200Response resp = api.ksItemSkuPriceUpdate(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                itemId,
                price,
                skuId,
                sellerNick);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
    }

    /** 获取商品列表：POST /ks/item/list，权限 ks_open_item_list_get。 */
    @Test
    public void itemList() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_KS_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_KS_SELLER_NICK / FC_SELLER_NICK");

        String pageNumber = emptyToNull(ExampleConfig.value("FC_KS_PAGE_NUMBER", "1"));
        String pageSize = emptyToNull(ExampleConfig.value("FC_KS_PAGE_SIZE", "20"));
        String itemStatus = emptyToNull(ExampleConfig.value("FC_KS_ITEM_STATUS", "1"));
        String itemType = emptyToNull(ExampleConfig.value("FC_KS_ITEM_TYPE", ""));
        String onOfflineStatus = emptyToNull(ExampleConfig.value("FC_KS_ON_OFFLINE_STATUS", ""));
        String kwaiItemId = emptyToNull(ExampleConfig.value("FC_KS_ITEM_ID", ""));
        String relItemId = emptyToNull(ExampleConfig.value("FC_KS_REL_ITEM_ID", ""));

        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        putIfPresent(form, "itemStatus", itemStatus);
        putIfPresent(form, "itemType", itemType);
        putIfPresent(form, "kwaiItemId", kwaiItemId);
        putIfPresent(form, "onOfflineStatus", onOfflineStatus);
        putIfPresent(form, "pageNumber", pageNumber);
        putIfPresent(form, "pageSize", pageSize);
        putIfPresent(form, "relItemId", relItemId);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        KsItemApi api = new KsItemApi(client);

        // 参数顺序：appid, sign, timestamp, itemStatus, itemType, kwaiItemId, onOfflineStatus, pageNumber, pageSize, relItemId, sellerNick
        KsItemList200Response resp = api.ksItemList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                itemStatus,
                itemType,
                kwaiItemId,
                onOfflineStatus,
                pageNumber,
                pageSize,
                relItemId,
                sellerNick);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
    }

    private static String emptyToNull(String value) {
        return (value == null || value.isEmpty()) ? null : value;
    }

    private static void putIfPresent(Map<String, String> form, String key, String value) {
        if (value != null) {
            form.put(key, value);
        }
    }
}
