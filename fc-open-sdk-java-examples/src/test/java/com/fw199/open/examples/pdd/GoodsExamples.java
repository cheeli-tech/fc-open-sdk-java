package com.fw199.open.examples.pdd;

import com.fw199.open.kernel.Signer;
import com.fw199.open.examples.ExampleConfig;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.PddGoodsDetailGet200Response;
import com.fw199.openapi.model.PddGoodsDetailGet200ResponseData;
import com.fw199.openapi.model.PddGoodsListGet200Response;
import com.fw199.openapi.model.PddGoodsListGet200ResponseData;
import com.fw199.openapi.pdd.goods.PddGoodsApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 拼多多 · 商品相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_PDD_SELLER_NICK}：拼多多账号（非店铺名）</li>
 *   <li>{@code FC_SYSID}：默认 {@code 301}（云兔打单）</li>
 *   <li>{@code FC_PDD_GOODS_ID}：商品明细用（可选，默认示例 ID）</li>
 * </ul>
 */
public class GoodsExamples {

    @Test
    public void goodsListGet() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_PDD_SELLER_NICK", "");
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_PDD_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "301");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);
        String isOnsale = "1";
        String page = "1";
        String pageSize = "10";

        // 只放会真正 POST 的字段，与 PddGoodsApi 一致
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("is_onsale", isOnsale);
        form.put("page", page);
        form.put("page_size", pageSize);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        PddGoodsApi api = new PddGoodsApi(client);

        // 参数顺序：appid, sign, timestamp, costTemplateId, goodsName, isOnsale,
        // outerGoodsId, page, pageSize, sellerNick, sysid
        PddGoodsListGet200Response resp = api.pddGoodsListGet(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                null,
                isOnsale,
                null,
                page,
                pageSize,
                sellerNick,
                sysid);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        PddGoodsListGet200ResponseData data = resp.getData();
        assertNotNull(data);
        assertNotNull(data.getGoodsList());
        System.out.println("goodsListGet ok: sysid=" + sysid
                + " total_count=" + data.getTotalCount()
                + " goods_len=" + data.getGoodsList().size());
        System.out.println("goodsListGet raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 商品明细。文档：
     * <a href="https://docs.fw199.com/open-platform/pdd-goods-detail-get/">商品明细</a>
     */
    @Test
    public void goodsDetailGet() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_PDD_SELLER_NICK", "");
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_PDD_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "301");
        String goodsId = ExampleConfig.value("FC_PDD_GOODS_ID", "987387954044");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("goods_id", goodsId);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        PddGoodsApi api = new PddGoodsApi(client);

        // 参数顺序：appid, sign, timestamp, goodsId, sellerNick, sysid
        PddGoodsDetailGet200Response resp = api.pddGoodsDetailGet(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                goodsId,
                sellerNick,
                sysid);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        PddGoodsDetailGet200ResponseData data = resp.getData();
        assertNotNull(data);
        assertNotNull(data.getGoodsId());
        System.out.println("goodsDetailGet ok: sysid=" + sysid
                + " goods_id=" + data.getGoodsId()
                + " goods_name=" + data.getGoodsName()
                + " sku_len=" + (data.getSkuList() == null ? 0 : data.getSkuList().size()));
        System.out.println("goodsDetailGet raw: " + client.getJSON().serialize(resp));
    }
}
