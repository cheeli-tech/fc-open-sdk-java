package com.fw199.open.examples.pdd;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.Signer;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.PddLogisticsCompaniesGet200Response;
import com.fw199.openapi.model.PddLogisticsCompaniesGet200ResponseDataInner;
import com.fw199.openapi.model.PddLogisticsOnlineSend200Response;
import com.fw199.openapi.pdd.logistics.PddLogisticsApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 拼多多 · 物流发货联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_PDD_SELLER_NICK}：拼多多账号（非店铺名）</li>
 *   <li>{@code FC_SYSID}：默认 {@code 301}（云兔打单）</li>
 *   <li>{@code FC_PDD_ORDER_SN}：待发货订单号</li>
 *   <li>{@code FC_PDD_LOGISTICS_ID}：快递公司 ID（如 {@code 121}=韵达），或云兔 wpCode（如 {@code YUNDA}）</li>
 *   <li>{@code FC_PDD_TRACKING_NUMBER}：快递单号</li>
 * </ul>
 */
public class LogisticsExamples {

    /**
     * 快递公司列表。文档：
     * <a href="https://docs.fw199.com/open-platform/pdd-logistics-company/">获取快递公司列表</a>
     */
    @Test
    public void logisticsCompaniesGet() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_PDD_SELLER_NICK", "");
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_PDD_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "301");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        PddLogisticsApi api = new PddLogisticsApi(client);

        // 参数顺序：appid, sign, timestamp, sellerNick, sysid
        PddLogisticsCompaniesGet200Response resp = api.pddLogisticsCompaniesGet(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                sellerNick,
                sysid);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        List<PddLogisticsCompaniesGet200ResponseDataInner> data = resp.getData();
        assertNotNull(data);
        assertFalse(data.isEmpty(), "快递公司列表不应为空");
        System.out.println("logisticsCompaniesGet ok: sysid=" + sysid
                + " size=" + data.size()
                + " first=" + (data.isEmpty() ? null : data.get(0)));
        System.out.println("logisticsCompaniesGet raw: " + client.getJSON().serialize(resp));
    }


    /**
     * 订单发货。文档：
     * <a href="https://docs.fw199.com/open-platform/pdd-logistics-send/">订单发货</a>
     */
    @Test
    public void logisticsOnlineSend() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_PDD_SELLER_NICK", "");
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_PDD_SELLER_NICK");

        String orderSn = "200807-059090043922507";

        String logisticsId = ExampleConfig.value("FC_PDD_LOGISTICS_ID", "121");
        String trackingNumber = "4307495240153";

        String sysid = ExampleConfig.value("FC_SYSID", "301");
        String redeliveryType = ExampleConfig.value("FC_PDD_REDELIVERY_TYPE", "1");
        String feature = ExampleConfig.value("FC_PDD_FEATURE", "");
        String refundAddressId = ExampleConfig.value("FC_PDD_REFUND_ADDRESS_ID", "");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("order_sn", orderSn);
        form.put("logistics_id", logisticsId);
        form.put("tracking_number", trackingNumber);
        form.put("redelivery_type", redeliveryType);
        if (!feature.isEmpty()) {
            form.put("feature", feature);
        }
        if (!refundAddressId.isEmpty()) {
            form.put("refund_address_id", refundAddressId);
        }
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        PddLogisticsApi api = new PddLogisticsApi(client);

        // 参数顺序：appid, sign, timestamp, feature, logisticsId, orderSn,
        // redeliveryType, refundAddressId, sellerNick, sysid, trackingNumber
        PddLogisticsOnlineSend200Response resp = api.pddLogisticsOnlineSend(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                feature.isEmpty() ? null : feature,
                logisticsId,
                orderSn,
                redeliveryType,
                refundAddressId.isEmpty() ? null : refundAddressId,
                sellerNick,
                sysid,
                trackingNumber);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        System.out.println("logisticsOnlineSend ok: sysid=" + sysid
                + " order_sn=" + orderSn
                + " data=" + resp.getData());
        System.out.println("logisticsOnlineSend raw: " + client.getJSON().serialize(resp));
    }
}
