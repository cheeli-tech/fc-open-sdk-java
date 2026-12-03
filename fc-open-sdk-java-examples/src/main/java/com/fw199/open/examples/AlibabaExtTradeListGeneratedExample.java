package com.fw199.open.examples;

import com.fw199.open.kernel.Signer;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.alibaba.trade.AlibabaOrderApi;
import com.fw199.openapi.model.AlibabaExtTradeList200Response;
import com.fw199.openapi.model.AlibabaExtTradeList200ResponseData;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 用生成 SDK {@link AlibabaOrderApi#alibabaExtTradeList} + 手写 {@link Signer} 冒烟。
 * <p>
 * 1688 店铺字段是 {@code seller_nick}（不是淘宝的 {@code tb_seller_nick}）。
 * 签名参数必须与实际上送字段完全一致。
 * <p>
 * 配置见 {@code local.properties}：{@code FC_APP_ID}、{@code FC_APP_SECRET}、{@code FC_SELLER_NICK}。
 * <pre>
 * mvn -pl fc-open-sdk-java-examples -am exec:java \
 *   -Dexec.mainClass=com.fw199.open.examples.AlibabaExtTradeListGeneratedExample
 * </pre>
 */
public final class AlibabaExtTradeListGeneratedExample {

    private static final DateTimeFormatter TS = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private AlibabaExtTradeListGeneratedExample() {
    }

    public static void main(String[] args) throws Exception {
        String appId = ExampleConfig.appId();
        String appSecret = ExampleConfig.appSecret();
        String sellerNick = ExampleConfig.required("FC_SELLER_NICK");
        String endpoint = ExampleConfig.gateway();
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(2);
        String startCreated = start.atStartOfDay().format(TS);
        String endCreated = end.atTime(23, 59, 59).format(TS);
        String pageNo = "1";
        String pageSize = "10";
        String status = "2";
        String sysid = "105";

        // 只放真正会 POST 的业务参数；字段名必须与网关一致（seller_nick）
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("start_created", startCreated);
        form.put("end_created", endCreated);
        form.put("status", status);
        form.put("page_no", pageNo);
        form.put("page_size", pageSize);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(endpoint);
        AlibabaOrderApi api = new AlibabaOrderApi(client);

        AlibabaExtTradeList200Response resp = api.alibabaExtTradeList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                null,
                null,
                null,
                form.get("end_created"),
                null,
                null,
                form.get("page_no"),
                form.get("page_size"),
                null,
                null,
                null,
                null,
                form.get("seller_nick"),
                form.get("start_created"),
                form.get("status"),
                form.get("sysid"),
                null);

        System.out.println("code=" + resp.getCode()
                + " message=" + resp.getMessage()
                + " trace_id=" + resp.getTraceId());
        AlibabaExtTradeList200ResponseData data = resp.getData();
        if (data != null) {
            System.out.println("total=" + data.getTotal()
                    + " items=" + (data.getItems() == null ? 0 : data.getItems().size()));
        }
        if (resp.getCode() == null || resp.getCode().intValue() != 0) {
            System.exit(1);
        }
    }
}
