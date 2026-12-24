package com.fw199.open.examples.alibaba;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.Signer;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.JSON;
import com.fw199.openapi.alibaba.fenxiao.AlibabaFenxiaoApi;
import com.fw199.openapi.model.AlibabaFenxiaoItemDetail200Response;
import com.fw199.openapi.model.AlibabaFenxiaoItemDetail200ResponseData;
import com.fw199.openapi.model.AlibabaFenxiaoItemDetail200ResponseDataProductInfo;
import com.fw199.openapi.model.AlibabaFenxiaoPddTradeSync200Response;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 1688 · 分销联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_1688_FX_SELLER_NICK}：1688 分销买家账号（可选，不配则用平台默认账号）</li>
 *   <li>{@code FC_1688_FX_OFFER_ID}：1688 商品 ID，默认 {@code 1095702184866}</li>
 *   <li>{@code FC_PDD_SELLER_NICK} / {@code FC_PDD_TRADE_NO}：拼多多回流用例；未配置则跳过（会真实投递回流）</li>
 *   <li>{@code FC_SYSID}：拼多多回流应用 ID，默认 {@code 300}；{@code 301} 走另一套取单</li>
 * </ul>
 */
public class FenxiaoExamples {

    /** 获取分销商品详情（alibaba.fenxiao.productInfo.get，sysid 固定 106）。 */
    @Test
    public void fenxiaoItemDetail() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_1688_FX_SELLER_NICK", "");
        String offerId = ExampleConfig.value("FC_1688_FX_OFFER_ID", "1095702184866");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("offerId", offerId);
        if (!sellerNick.isEmpty()) {
            form.put("seller_nick", sellerNick);
        }
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        AlibabaFenxiaoApi api = new AlibabaFenxiaoApi(client);

        // 参数顺序：appid, sign, timestamp, offerId, openOfferId, sellerNick
        AlibabaFenxiaoItemDetail200Response resp = api.alibabaFenxiaoItemDetail(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                offerId,
                null,
                sellerNick.isEmpty() ? null : sellerNick);

        assertNotNull(resp);
        System.out.println("fenxiaoItemDetail raw: " + client.getJSON().serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(), "message=" + resp.getMessage());
        AlibabaFenxiaoItemDetail200ResponseData data = resp.getData();
        assertNotNull(data, "data 为空");
        AlibabaFenxiaoItemDetail200ResponseDataProductInfo info = data.getProductInfo();
        assertNotNull(info, "productInfo 为空");
        System.out.printf("1688 fenxiao/item/detail ok: productID=%s subject=%s skus=%s%n",
                info.getProductID(),
                info.getSubject(),
                info.getProductSkuInfos() == null ? 0 : info.getProductSkuInfos().size());
    }

    /** 回流拼多多订单到 1688 分销。会真实投递，未配置测试订单则跳过。 */
    @Test
    public void fenxiaoPddTradeSync() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_PDD_SELLER_NICK", "");
        String tid = ExampleConfig.value("FC_PDD_TRADE_NO", "");
        Assumptions.assumeFalse(sellerNick.isEmpty() || tid.isEmpty(),
                "跳过：未配置 FC_PDD_SELLER_NICK / FC_PDD_TRADE_NO");

        String sysid = ExampleConfig.value("FC_SYSID", "300");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("tid", tid);
        form.put("sysid", sysid);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        AlibabaFenxiaoApi api = new AlibabaFenxiaoApi(client);

        AlibabaFenxiaoPddTradeSync200Response resp = api.alibabaFenxiaoPddTradeSync(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                sysid,
                tid,
                sellerNick);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(), "message=" + resp.getMessage());
        assertNotNull(resp.getData(), "data 为空");
        assertEquals(sellerNick, resp.getData().getSellerNick());
        assertEquals(tid, resp.getData().getTid());
    }
}
