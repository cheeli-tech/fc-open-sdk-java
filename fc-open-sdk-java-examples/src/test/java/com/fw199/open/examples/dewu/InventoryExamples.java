package com.fw199.open.examples.dewu;

import com.fw199.open.kernel.Signer;
import com.fw199.open.examples.ExampleConfig;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.dewu.inventory.DewuInventoryApi;
import com.fw199.openapi.model.DewuInventorySubsidyUpdate200Response;
import com.fw199.openapi.model.DewuInventorySubsidyUpdate200ResponseData;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 得物 · 库存相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_DEWU_SELLER_NICK}：得物商家标识（可回退 {@code FC_SELLER_NICK}）</li>
 *   <li>{@code FC_DEWU_BIDDING_NO}：国补出价单号（必填，避免误改）</li>
 *   <li>{@code FC_DEWU_INVENTORY_QTY}：目标库存，默认 {@code 1}（与 qty_offset 二选一）</li>
 *   <li>{@code FC_SYSID}：默认 {@code 580}（千里马得物）</li>
 * </ul>
 * 对照 HTTP：{@code oceanus/api-tests/rest-client/dewu-inventory-subsidy-update.autosign.http}
 */
public class InventoryExamples {

    @Test
    public void inventorySubsidyUpdate() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DEWU_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DEWU_SELLER_NICK / FC_SELLER_NICK");

        String biddingNo = ExampleConfig.value("FC_DEWU_BIDDING_NO", "");
        Assumptions.assumeFalse(biddingNo.isEmpty(),
                "跳过：未配置 FC_DEWU_BIDDING_NO（国补库存修改会改线上库存）");

        String qty = ExampleConfig.value("FC_DEWU_INVENTORY_QTY", "1");
        String sysid = ExampleConfig.value("FC_SYSID", "580");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("bidding_no", biddingNo);
        form.put("qty", qty);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        DewuInventoryApi api = new DewuInventoryApi(client);

        DewuInventorySubsidyUpdate200Response resp = api.dewuInventorySubsidyUpdate(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                biddingNo,
                qty,
                null,
                sellerNick,
                sysid);

        assertNotNull(resp);
        assertEquals(0, resp.getCode());
        DewuInventorySubsidyUpdate200ResponseData data = resp.getData();
        assertNotNull(data);
        System.out.printf("dewu inventory/subsidy/update ok: bidding_no=%s qty=%s%n",
                data.getBiddingNo(),
                data.getQty());
    }
}
