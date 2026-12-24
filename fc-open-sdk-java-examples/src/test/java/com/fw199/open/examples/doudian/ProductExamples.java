package com.fw199.open.examples.doudian;

import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.Signer;
import com.fw199.open.examples.ExampleConfig;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.JSON;
import com.fw199.openapi.doudian.product.DdProductApi;
import com.fw199.openapi.model.DdProductGetCategories200Response;
import com.fw199.openapi.model.DdProductGetCategories200ResponseData;
import com.fw199.openapi.model.DdProductListV2200Response;
import com.fw199.openapi.model.DdProductListV2200ResponseData;
import com.fw199.openapi.model.DdSkuEditPrice200Response;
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
        System.out.println(JSON.serialize(resp));



    }

    /**
     * 修改 SKU 价格（{@code POST /gateway/dd/sku/editprice}，上游 {@code /sku/editPrice}）。
     * <ul>
     *   <li>{@code FC_DOUDIAN_SKU_PRICE}：售价，单位分（必填）</li>
     *   <li>{@code FC_DOUDIAN_PRODUCT_ID} / {@code FC_DOUDIAN_SKU_ID} / {@code FC_DOUDIAN_SKU_CODE}：
     *       定位目标 SKU（至少配置一个，也可配 {@code FC_DOUDIAN_OUT_PRODUCT_ID} / {@code FC_DOUDIAN_OUT_SKU_ID}）</li>
     *   <li>{@code FC_DOUDIAN_STORE_ID}：门店 ID（即时零售连锁版可选）</li>
     * </ul>
     */
    @Test
    public void skuEditPrice() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DOUDIAN_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DOUDIAN_SELLER_NICK / FC_SELLER_NICK");

        String price = ExampleConfig.value("FC_DOUDIAN_SKU_PRICE", "");
        String productId = ExampleConfig.value("FC_DOUDIAN_PRODUCT_ID", "");
        String skuId = ExampleConfig.value("FC_DOUDIAN_SKU_ID", "");
        String code = ExampleConfig.value("FC_DOUDIAN_SKU_CODE", "");
        String outProductId = ExampleConfig.value("FC_DOUDIAN_OUT_PRODUCT_ID", "");
        String outSkuId = ExampleConfig.value("FC_DOUDIAN_OUT_SKU_ID", "");
        String storeId = ExampleConfig.value("FC_DOUDIAN_STORE_ID", "");
        Assumptions.assumeFalse(price.isEmpty(),
                "跳过：未配置 FC_DOUDIAN_SKU_PRICE（售价，单位分）");
        Assumptions.assumeFalse(skuId.isEmpty() && code.isEmpty() && outSkuId.isEmpty(),
                "跳过：未配置 FC_DOUDIAN_SKU_ID / FC_DOUDIAN_SKU_CODE / FC_DOUDIAN_OUT_SKU_ID");

        String sysid = ExampleConfig.value("FC_DOUDIAN_SYSID", "207");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("price", price);
        if (!code.isEmpty()) {
            form.put("code", code);
        }
        if (!outProductId.isEmpty()) {
            form.put("out_product_id", outProductId);
        }
        if (!outSkuId.isEmpty()) {
            form.put("out_sku_id", outSkuId);
        }
        if (!productId.isEmpty()) {
            form.put("product_id", productId);
        }
        if (!skuId.isEmpty()) {
            form.put("sku_id", skuId);
        }
        if (!storeId.isEmpty()) {
            form.put("store_id", storeId);
        }
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        DdProductApi api = new DdProductApi(client);

        // 参数顺序：appid, sign, timestamp, price, sysid, code, outProductId, outSkuId, productId, sellerNick, skuId, storeId
        DdSkuEditPrice200Response resp = api.ddSkuEditPrice(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                price,
                sysid,
                code.isEmpty() ? null : code,
                outProductId.isEmpty() ? null : outProductId,
                outSkuId.isEmpty() ? null : outSkuId,
                productId.isEmpty() ? null : productId,
                sellerNick,
                skuId.isEmpty() ? null : skuId,
                storeId.isEmpty() ? null : storeId);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage());
    }

    /**
     * 获取商品列表 V2（{@code POST /gateway/dd/product/listv2}，上游 {@code /product/listV2}）。
     * <ul>
     *   <li>{@code FC_DOUDIAN_PRODUCT_PAGE}：页码，默认 {@code 1}</li>
     *   <li>{@code FC_DOUDIAN_PRODUCT_SIZE}：每页数量，默认 {@code 10}</li>
     *   <li>{@code FC_DOUDIAN_PRODUCT_STATUS}：可选，0 在线 / 1 下线 / 2 删除</li>
     *   <li>{@code FC_DOUDIAN_PRODUCT_CHECK_STATUS}：可选，审核状态</li>
     *   <li>{@code FC_DOUDIAN_PRODUCT_NAME}：可选，标题模糊匹配</li>
     * </ul>
     */
    @Test
    public void productListV2() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DOUDIAN_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DOUDIAN_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_DOUDIAN_SYSID", "207");
        String page = ExampleConfig.value("FC_DOUDIAN_PRODUCT_PAGE", "1");
        String size = ExampleConfig.value("FC_DOUDIAN_PRODUCT_SIZE", "10");
        String status = ExampleConfig.value("FC_DOUDIAN_PRODUCT_STATUS", "");
        String checkStatus = ExampleConfig.value("FC_DOUDIAN_PRODUCT_CHECK_STATUS", "");
        String name = ExampleConfig.value("FC_DOUDIAN_PRODUCT_NAME", "");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("page", page);
        form.put("size", size);
        if (!status.isEmpty()) {
            form.put("status", status);
        }
        if (!checkStatus.isEmpty()) {
            form.put("check_status", checkStatus);
        }
        if (!name.isEmpty()) {
            form.put("name", name);
        }
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        DdProductApi api = new DdProductApi(client);

        // 参数顺序：appid, sign, timestamp, page, size, sysid, canCombineProduct, checkStatus, cursorId,
        // endTime, lookupOption, name, needCheckOut, needRectificationInfo, productId, productType,
        // queryOptions, sellerNick, skuCodes, startTime, status, storeId, updateEndTime, updateStartTime, useCursor
        DdProductListV2200Response resp = api.ddProductListV2(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                page,
                size,
                sysid,
                null,
                checkStatus.isEmpty() ? null : checkStatus,
                null,
                null,
                null,
                name.isEmpty() ? null : name,
                null,
                null,
                null,
                null,
                null,
                sellerNick,
                null,
                null,
                status.isEmpty() ? null : status,
                null,
                null,
                null,
                null);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage());
        DdProductListV2200ResponseData data = resp.getData();
        assertNotNull(data, "data 为空，请检查权限 dd_product_list_v2");
        System.out.printf("dd product/listv2 ok: total=%s size=%s%n",
                data.getTotal(),
                data.getData() == null ? 0 : data.getData().size());
    }
}
