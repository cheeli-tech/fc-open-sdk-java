package com.fw199.open.examples.pay;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.CreateWxSftNativePay200Response;
import com.fw199.openapi.model.CreateWxSftNativePay200ResponseData;
import com.fw199.openapi.pay.payment.PaymentApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 支付 · 微信收付通联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_WX_SFT_MCH_ID}：二级商户号</li>
 *   <li>{@code FC_WX_SFT_NOTIFY_URL}：支付成功回调 URL（可选，默认占位）</li>
 *   <li>{@code FC_WX_SFT_AMOUNT}：金额分（可选，默认 {@code 1}）</li>
 * </ul>
 * 文档：
 * <a href="https://doc.fw199.com/docs/h7b/wx-native-pay">微信扫码支付 Native</a>
 * （{@code POST /partner/pay/wx/personal/native}）
 */
public class WxSftExamples {

    /**
     * 微信扫码支付（Native）：返回 {@code data.qr_url}。
     */
    @Test
    public void createWxSftNativePay() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String mchId = ExampleConfig.value("FC_WX_SFT_MCH_ID", "");
        Assumptions.assumeFalse(mchId.isEmpty(),
                "跳过：未配置 FC_WX_SFT_MCH_ID");

        String notifyUrl = ExampleConfig.value(
                "FC_WX_SFT_NOTIFY_URL", "https://example.com/pay/notify");
        String amountStr = ExampleConfig.value("FC_WX_SFT_AMOUNT", "1");
        Integer amount = Integer.valueOf(amountStr);
        String body = ExampleConfig.value("FC_WX_SFT_BODY", "SDK联调-扫码支付");
        String extTradeNo = "NAT" + System.currentTimeMillis();

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("mch_id", mchId);
        biz.put("ext_trade_no", extTradeNo);
        biz.put("amount", amountStr);
        biz.put("body", body);
        biz.put("notify_url", notifyUrl);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        PaymentApi api = new PaymentApi(client);

        // 参数顺序：appid, sign, timestamp, amount, body, attach, extBuyer,
        // extTradeNo, mchId, notifyUrl, profitSharing
        CreateWxSftNativePay200Response resp = api.createWxSftNativePay(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                amount,
                body,
                null,
                null,
                extTradeNo,
                mchId,
                notifyUrl,
                null);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        CreateWxSftNativePay200ResponseData data = resp.getData();
        assertNotNull(data);
        assertNotNull(data.getQrUrl());
        assertFalse(data.getQrUrl().isEmpty(), "qr_url 为空");

        System.out.println("createWxSftNativePay ok: ext_trade_no=" + extTradeNo
                + " mch_id=" + mchId
                + " qr_url=" + data.getQrUrl());
        System.out.println("createWxSftNativePay raw: " + client.getJSON().serialize(resp));
    }
}
