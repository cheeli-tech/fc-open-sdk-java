package com.fw199.open.examples.partner;

import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.open.examples.ExampleConfig;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.PartnerGetShopInfo200Response;
import com.fw199.openapi.model.PartnerGetShopInfo200ResponseData;
import com.fw199.openapi.partner.auth.PartnerAuthApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 合作伙伴 · 授权相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_SYSID}：默认 {@code 301}（云兔，需 shop_name+shop_code）</li>
 *   <li>{@code FC_SHOP_NAME} / {@code FC_SHOP_CODE}：sysid=204/301</li>
 *   <li>{@code FC_STATE_ID}：其它多数平台</li>
 * </ul>
 * 签名字段必须与实际上送字段一致（不要签了却传 null）。
 */
public class AuthExamples {

    @Test
    public void getShopInfo() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sysid = ExampleConfig.value("FC_SYSID", "301");

        String stateId = ExampleConfig.value("FC_STATE_ID", "");
        String shopName = "书香门第学海无涯";
        String shopCode = "k3mghLc7qs";
        // 只放会真正 POST 的字段，与 PartnerAuthApi 一致
        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("sysid", sysid);
        biz.put("shop_code", shopCode);
        biz.put("shop_name", shopName);
        biz.put("state_id", stateId);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        PartnerAuthApi api = new PartnerAuthApi(client);

        // 参数顺序：appid, sign, timestamp, sysid, shopCode, shopName, stateId
        PartnerGetShopInfo200Response resp = api.partnerGetShopInfo(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                form.get("sysid"),
                shopCode,
                shopName,
                stateId);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        PartnerGetShopInfo200ResponseData data = resp.getData();
        assertNotNull(data);
        assertNotNull(data.getSellerNick());
        System.out.println("getShopInfo ok: sys_id=" + data.getSysId()
                + " seller_nick=" + data.getSellerNick()
                + " shop_name=" + data.getShopName());
        System.out.println("getShopInfo raw: " + client.getJSON().serialize(resp));
    }
}
