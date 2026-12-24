package com.fw199.open.examples.dewu;

import com.fw199.open.kernel.Signer;
import com.fw199.open.examples.ExampleConfig;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.JSON;
import com.fw199.openapi.dewu.bidding.DewuBiddingApi;
import com.fw199.openapi.model.DewuBiddingBrandDeliverCancel200Response;
import com.fw199.openapi.model.DewuBiddingBrandDeliverCreate200Response;
import com.fw199.openapi.model.DewuBiddingBrandDeliverDetail200Response;
import com.fw199.openapi.model.DewuBiddingBrandDeliverList200Response;
import com.fw199.openapi.model.DewuBiddingBrandDeliverList200ResponseData;
import com.fw199.openapi.model.DewuBiddingBrandDeliverRealtimeQty200Response;
import com.fw199.openapi.model.DewuBiddingBrandDeliverSpuSaleableQuery200Response;
import com.fw199.openapi.model.DewuBiddingBrandDeliverUpdate200Response;
import com.fw199.openapi.model.DewuBiddingBrandDeliverUpdateSaleType200Response;
import com.fw199.openapi.model.DewuBiddingSubsidyList200Response;
import com.fw199.openapi.model.DewuBiddingSubsidyList200ResponseData;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 得物 · 出价相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}（或 {@code -D} 系统属性）：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_DEWU_SELLER_NICK}：得物商家标识（可回退 {@code FC_SELLER_NICK}）</li>
 *   <li>{@code FC_SYSID}：默认 {@code 580}（千里马得物）</li>
 *   <li>{@code FC_DEWU_SKU_ID} / {@code FC_DEWU_SPU_ID} / {@code FC_DEWU_BIDDING_NO}：品牌直发查询/写接口参数</li>
 *   <li>{@code FC_DEWU_PRICE} / {@code FC_DEWU_QTY} / {@code FC_DEWU_OLD_QTY} / {@code FC_DEWU_SALE_TYPE}：写接口参数</li>
 * </ul>
 * 对照 HTTP：{@code oceanus/api-tests/rest-client/dewu-bidding-subsidy-list.autosign.http}
 */
public class BiddingExamples {

    private static final class Ctx {
        final String appId;
        final String appSecret;
        final String sellerNick;
        final String sysid;
        final DewuBiddingApi api;

        Ctx(String appId, String appSecret, String sellerNick, String sysid, DewuBiddingApi api) {
            this.appId = appId;
            this.appSecret = appSecret;
            this.sellerNick = sellerNick;
            this.sysid = sysid;
            this.api = api;
        }

        Map<String, String> baseForm() {
            Map<String, String> form = new LinkedHashMap<String, String>();
            form.put("appid", appId);
            form.put("timestamp", Long.toString(System.currentTimeMillis() / 1000L));
            form.put("seller_nick", sellerNick);
            form.put("sysid", sysid);
            return form;
        }
    }

    private Ctx requireCtx() {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DEWU_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DEWU_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "580");
        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        return new Ctx(appId, appSecret, sellerNick, sysid, new DewuBiddingApi(client));
    }

    private static void putIfNotEmpty(Map<String, String> form, String key, String value) {
        if (value != null && !value.isEmpty()) {
            form.put(key, value);
        }
    }

    private static String emptyToNull(String value) {
        return (value == null || value.isEmpty()) ? null : value;
    }

    @Test
    public void biddingSubsidyList() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DEWU_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DEWU_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "580");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);
        String pageNo = "1";
        String pageSize = "20";

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("page_no", pageNo);
        form.put("page_size", pageSize);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        DewuBiddingApi api = new DewuBiddingApi(client);

        DewuBiddingSubsidyList200Response resp = api.dewuBiddingSubsidyList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                null,
                null,
                pageNo,
                pageSize,
                sellerNick,
                null,
                null,
                null,
                sysid);

        assertNotNull(resp);
        assertEquals(0, resp.getCode());
        DewuBiddingSubsidyList200ResponseData data = resp.getData();
        assertNotNull(data);
        System.out.printf("dewu bidding/subsidy/list ok: total=%s page=%s size=%s biddings=%s%n",
                data.getTotalResults(),
                data.getPageNo(),
                data.getPageSize(),
                data.getBiddings() == null ? 0 : data.getBiddings().size());
        System.out.println(JSON.serialize(resp));
    }

    /** 获取商家出价列表信息【品牌直发】（apiId=1013）：POST /dewu/bidding/branddeliver/list。 */
    @Test
    public void brandDeliverList() throws Exception {
        Ctx ctx = requireCtx();
        String pageNo = ExampleConfig.value("FC_DEWU_PAGE_NO", "1");
        String pageSize = ExampleConfig.value("FC_DEWU_PAGE_SIZE", "30");
        String skuId = ExampleConfig.value("FC_DEWU_SKU_ID", "");
        String spuId = ExampleConfig.value("FC_DEWU_SPU_ID", "");
        String startModified = ExampleConfig.value("FC_DEWU_START_MODIFIED", "");
        String endModified = ExampleConfig.value("FC_DEWU_END_MODIFIED", "");

        Map<String, String> form = ctx.baseForm();
        form.put("page_no", pageNo);
        form.put("page_size", pageSize);
        putIfNotEmpty(form, "sku_id", skuId);
        putIfNotEmpty(form, "spu_id", spuId);
        putIfNotEmpty(form, "start_modified", startModified);
        putIfNotEmpty(form, "end_modified", endModified);
        form.put("sign", Signer.sign(form, ctx.appSecret));

        DewuBiddingBrandDeliverList200Response resp = ctx.api.dewuBiddingBrandDeliverList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                emptyToNull(endModified),
                null,
                null,
                pageNo,
                pageSize,
                ctx.sellerNick,
                emptyToNull(skuId),
                emptyToNull(spuId),
                emptyToNull(startModified),
                ctx.sysid);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        DewuBiddingBrandDeliverList200ResponseData data = resp.getData();
        assertNotNull(data);
        System.out.printf("brandDeliverList ok: total=%s page=%s size=%s biddings=%s%n",
                data.getTotalResults(), data.getPageNo(), data.getPageSize(),
                data.getBiddings() == null ? 0 : data.getBiddings().size());
    }

    /** 获取卖家在售SKU实时库存【品牌直发】（apiId=1014）：POST /dewu/bidding/branddeliver/realtimeqty。 */
    @Test
    public void brandDeliverRealtimeQty() throws Exception {
        Ctx ctx = requireCtx();
        String skuId = ExampleConfig.value("FC_DEWU_SKU_ID", "");
        Assumptions.assumeFalse(skuId.isEmpty(), "跳过：未配置 FC_DEWU_SKU_ID");

        Map<String, String> form = ctx.baseForm();
        form.put("sku_id", skuId);
        form.put("sign", Signer.sign(form, ctx.appSecret));

        DewuBiddingBrandDeliverRealtimeQty200Response resp = ctx.api.dewuBiddingBrandDeliverRealtimeQty(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                ctx.sellerNick,
                skuId,
                ctx.sysid);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
    }

    /** 新增出价【品牌直发】（apiId=1015）：POST /dewu/bidding/branddeliver/create。 */
    @Test
    public void brandDeliverCreate() throws Exception {
        Ctx ctx = requireCtx();
        String skuId = ExampleConfig.value("FC_DEWU_SKU_ID", "");
        String price = ExampleConfig.value("FC_DEWU_PRICE", "");
        String qty = ExampleConfig.value("FC_DEWU_QTY", "");
        Assumptions.assumeFalse(skuId.isEmpty() || price.isEmpty() || qty.isEmpty(),
                "跳过：未配置 FC_DEWU_SKU_ID / FC_DEWU_PRICE / FC_DEWU_QTY");

        String saleType = ExampleConfig.value("FC_DEWU_SALE_TYPE", "");
        String sellableAreaType = ExampleConfig.value("FC_DEWU_SELLABLE_AREA_TYPE", "");
        String sellableAreaNo = ExampleConfig.value("FC_DEWU_SELLABLE_AREA_NO", "");

        Map<String, String> form = ctx.baseForm();
        form.put("sku_id", skuId);
        form.put("price", price);
        form.put("qty", qty);
        putIfNotEmpty(form, "sale_type", saleType);
        putIfNotEmpty(form, "sellable_area_type", sellableAreaType);
        putIfNotEmpty(form, "sellable_area_no", sellableAreaNo);
        form.put("sign", Signer.sign(form, ctx.appSecret));

        DewuBiddingBrandDeliverCreate200Response resp = ctx.api.dewuBiddingBrandDeliverCreate(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                price,
                qty,
                emptyToNull(saleType),
                emptyToNull(sellableAreaNo),
                emptyToNull(sellableAreaType),
                ctx.sellerNick,
                skuId,
                ctx.sysid);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
    }

    /** 修改出价【品牌直发】（apiId=1016）：POST /dewu/bidding/branddeliver/update。 */
    @Test
    public void brandDeliverUpdate() throws Exception {
        Ctx ctx = requireCtx();
        String biddingNo = ExampleConfig.value("FC_DEWU_BIDDING_NO", "");
        String price = ExampleConfig.value("FC_DEWU_PRICE", "");
        String qty = ExampleConfig.value("FC_DEWU_QTY", "");
        String oldQty = ExampleConfig.value("FC_DEWU_OLD_QTY", "");
        Assumptions.assumeFalse(
                biddingNo.isEmpty() || price.isEmpty() || qty.isEmpty() || oldQty.isEmpty(),
                "跳过：未配置 FC_DEWU_BIDDING_NO / FC_DEWU_PRICE / FC_DEWU_QTY / FC_DEWU_OLD_QTY");

        String sellableAreaType = ExampleConfig.value("FC_DEWU_SELLABLE_AREA_TYPE", "");
        String sellableAreaNo = ExampleConfig.value("FC_DEWU_SELLABLE_AREA_NO", "");

        Map<String, String> form = ctx.baseForm();
        form.put("bidding_no", biddingNo);
        form.put("price", price);
        form.put("qty", qty);
        form.put("old_qty", oldQty);
        putIfNotEmpty(form, "sellable_area_type", sellableAreaType);
        putIfNotEmpty(form, "sellable_area_no", sellableAreaNo);
        form.put("sign", Signer.sign(form, ctx.appSecret));

        DewuBiddingBrandDeliverUpdate200Response resp = ctx.api.dewuBiddingBrandDeliverUpdate(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                price,
                qty,
                biddingNo,
                oldQty,
                emptyToNull(sellableAreaNo),
                emptyToNull(sellableAreaType),
                ctx.sellerNick,
                ctx.sysid);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
    }

    /** 取消出价【品牌直发】（apiId=1017）：POST /dewu/bidding/branddeliver/cancel。 */
    @Test
    public void brandDeliverCancel() throws Exception {
        Ctx ctx = requireCtx();
        String biddingNo = ExampleConfig.value("FC_DEWU_BIDDING_NO", "");
        Assumptions.assumeFalse(biddingNo.isEmpty(), "跳过：未配置 FC_DEWU_BIDDING_NO");

        Map<String, String> form = ctx.baseForm();
        form.put("bidding_no", biddingNo);
        form.put("sign", Signer.sign(form, ctx.appSecret));

        DewuBiddingBrandDeliverCancel200Response resp = ctx.api.dewuBiddingBrandDeliverCancel(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                biddingNo,
                ctx.sellerNick,
                ctx.sysid);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
    }

    /** 根据出价编号获取出价详情【品牌直发】（apiId=1172）：POST /dewu/bidding/branddeliver/detail。 */
    @Test
    public void brandDeliverDetail() throws Exception {
        Ctx ctx = requireCtx();
        String biddingNo = ExampleConfig.value("FC_DEWU_BIDDING_NO", "");
        Assumptions.assumeFalse(biddingNo.isEmpty(), "跳过：未配置 FC_DEWU_BIDDING_NO");

        Map<String, String> form = ctx.baseForm();
        form.put("bidding_no", biddingNo);
        form.put("sign", Signer.sign(form, ctx.appSecret));

        DewuBiddingBrandDeliverDetail200Response resp = ctx.api.dewuBiddingBrandDeliverDetail(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                biddingNo,
                ctx.sellerNick,
                ctx.sysid);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
    }

    /** 根据SPUID查询可售区域能力【品牌直发】（apiId=1531）：POST /dewu/bidding/branddeliver/spusaleablequery。 */
    @Test
    public void brandDeliverSpuSaleableQuery() throws Exception {
        Ctx ctx = requireCtx();
        String spuId = ExampleConfig.value("FC_DEWU_SPU_ID", "");

        Map<String, String> form = ctx.baseForm();
        putIfNotEmpty(form, "spu_id", spuId);
        form.put("sign", Signer.sign(form, ctx.appSecret));

        DewuBiddingBrandDeliverSpuSaleableQuery200Response resp = ctx.api.dewuBiddingBrandDeliverSpuSaleableQuery(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                ctx.sellerNick,
                emptyToNull(spuId),
                ctx.sysid);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
    }

    /** 更新销售类型【品牌直发】（apiId=1224）：POST /dewu/bidding/branddeliver/updatesaletype。 */
    @Test
    public void brandDeliverUpdateSaleType() throws Exception {
        Ctx ctx = requireCtx();
        String skuId = ExampleConfig.value("FC_DEWU_SKU_ID", "");
        String saleType = ExampleConfig.value("FC_DEWU_SALE_TYPE", "");
        Assumptions.assumeFalse(skuId.isEmpty() || saleType.isEmpty(),
                "跳过：未配置 FC_DEWU_SKU_ID / FC_DEWU_SALE_TYPE");

        Map<String, String> form = ctx.baseForm();
        form.put("sku_id", skuId);
        form.put("sale_type", saleType);
        form.put("sign", Signer.sign(form, ctx.appSecret));

        DewuBiddingBrandDeliverUpdateSaleType200Response resp = ctx.api.dewuBiddingBrandDeliverUpdateSaleType(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                saleType,
                ctx.sellerNick,
                skuId,
                ctx.sysid);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
    }
}
