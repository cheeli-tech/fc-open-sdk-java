package com.fw199.open.examples.dewu;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.Signer;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.dewu.order.DewuOrderApi;
import com.fw199.openapi.model.DewuBrandDeliverOrderList200Response;
import com.fw199.openapi.model.DewuBrandDeliverOrderList200ResponseData;
import com.fw199.openapi.model.DewuOrderGenericList200Response;
import com.fw199.openapi.model.DewuOrderGenericList200ResponseData;
import com.fw199.openapi.model.DewuRefundBrandDeliverList200Response;
import com.fw199.openapi.model.DewuRefundBrandDeliverList200ResponseData;
import com.fw199.openapi.model.DewuRefundOrderList200Response;
import com.fw199.openapi.model.DewuRefundOrderList200ResponseData;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 得物 · 订单 / 退货相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_DEWU_SELLER_NICK}：得物商家标识（可回退 {@code FC_SELLER_NICK}）</li>
 *   <li>{@code FC_SYSID}：默认 {@code 580}</li>
 *   <li>{@code FC_DEWU_START_CREATED} / {@code FC_DEWU_END_CREATED}：可选时间窗</li>
 *   <li>{@code FC_DEWU_BIZ_TYPE}：退货列表业务类型，默认 {@code 0}（普通现货；按时间查询时必填）</li>
 *   <li>{@code FC_DEWU_ORDER_TYPE}：直发列表订单类型，可选</li>
 *   <li>{@code FC_DEWU_START_TIME} / {@code FC_DEWU_END_TIME}：直退售后列表时间窗（可回退 START/END_CREATED）</li>
 * </ul>
 */
public class OrderExamples {

    private static final DateTimeFormatter DEWU_TIME =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Test
    public void orderGenericList() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DEWU_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DEWU_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "580");
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(1);
        String startCreated = ExampleConfig.value("FC_DEWU_START_CREATED", start.format(DEWU_TIME));
        String endCreated = ExampleConfig.value("FC_DEWU_END_CREATED", end.format(DEWU_TIME));
        String pageNo = "1";
        String pageSize = "20";
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("start_created", startCreated);
        form.put("end_created", endCreated);
        form.put("page_no", pageNo);
        form.put("page_size", pageSize);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        DewuOrderApi api = new DewuOrderApi(client);

        // 参数顺序：appid, sign, timestamp, delayDeliveryFlag, deliveryTimeoutFlag,
        // endCreated, expressNo, noReceiverAddressShareGiftFilter, orderByCreateTimeDesc,
        // orderNo, orderStatus, orderType, pageNo, pageSize, refundExpressNo,
        // sellerNick, skuId, spuId, startCreated, sysid
        DewuOrderGenericList200Response resp = api.dewuOrderGenericList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                null,
                endCreated,
                null,
                null,
                null,
                null,
                null,
                null,
                pageNo,
                pageSize,
                null,
                sellerNick,
                null,
                null,
                startCreated,
                sysid);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        DewuOrderGenericList200ResponseData data = resp.getData();
        assertNotNull(data);
        assertNotNull(data.getOrders());
        System.out.println("orderGenericList ok: total=" + data.getTotalResults()
                + " orders=" + data.getOrders().size());



        System.out.println("orderGenericList query: " + client.getJSON().serialize(form));
        System.out.println("orderGenericList raw: " + client.getJSON().serialize(resp));
    }

    @Test
    public void brandDeliverOrderList() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DEWU_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DEWU_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "580");
        String orderType = ExampleConfig.value("FC_DEWU_ORDER_TYPE", "");
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(1);
        String startCreated = ExampleConfig.value("FC_DEWU_START_CREATED", start.format(DEWU_TIME));
        String endCreated = ExampleConfig.value("FC_DEWU_END_CREATED", end.format(DEWU_TIME));
        String pageNo = "1";
        String pageSize = "20";
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("start_created", startCreated);
        form.put("end_created", endCreated);
        form.put("page_no", pageNo);
        form.put("page_size", pageSize);
        if (!orderType.isEmpty()) {
            form.put("order_type", orderType);
        }
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        DewuOrderApi api = new DewuOrderApi(client);

        // 参数顺序：appid, sign, timestamp, acceptOrderFlag, delayDeliveryFlag,
        // deliveryTimeoutFlag, endCreated, expressNo, noReceiverAddressShareGiftFilter,
        // orderNo, orderStatus, orderType, pageNo, pageSize, refundExpressNo,
        // sellerNick, skuId, spuId, startCreated, sysid
        DewuBrandDeliverOrderList200Response resp = api.dewuBrandDeliverOrderList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                null,
                null,
                endCreated,
                null,
                null,
                null,
                null,
                orderType.isEmpty() ? null : orderType,
                pageNo,
                pageSize,
                null,
                sellerNick,
                null,
                null,
                startCreated,
                sysid);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        DewuBrandDeliverOrderList200ResponseData data = resp.getData();
        assertNotNull(data);
        assertNotNull(data.getOrders());
        System.out.println("brandDeliverOrderList ok: total=" + data.getTotalResults()
                + " orders=" + data.getOrders().size());
        System.out.println("brandDeliverOrderList raw: " + client.getJSON().serialize(resp));
    }

    @Test
    public void refundOrderList() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DEWU_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DEWU_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "580");
        // 按时间窗查询时上游要求 biz_type 必填：0 普通现货，1 普通预售，6 入仓，7 极速现货…
        String bizType = ExampleConfig.value("FC_DEWU_BIZ_TYPE", "0");
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(1);
        String startCreated = ExampleConfig.value("FC_DEWU_START_CREATED", start.format(DEWU_TIME));
        String endCreated = ExampleConfig.value("FC_DEWU_END_CREATED", end.format(DEWU_TIME));
        String pageNo = "1";
        String pageSize = "20";
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("biz_type", bizType);
        form.put("start_created", startCreated);
        form.put("end_created", endCreated);
        form.put("page_no", pageNo);
        form.put("page_size", pageSize);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        DewuOrderApi api = new DewuOrderApi(client);

        // 参数顺序：appid, sign, timestamp, bizType, endCreated, orderNo,
        // pageNo, pageSize, refundExpressNo, sellerNick, skuId, startCreated, sysid
        DewuRefundOrderList200Response resp = api.dewuRefundOrderList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                bizType,
                endCreated,
                null,
                pageNo,
                pageSize,
                null,
                sellerNick,
                null,
                startCreated,
                sysid);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        DewuRefundOrderList200ResponseData data = resp.getData();
        assertNotNull(data);
        assertNotNull(data.getOrders());
        System.out.println("refundOrderList ok: total=" + data.getTotalResults()
                + " orders=" + data.getOrders().size());
        System.out.println("refundOrderList raw: " + client.getJSON().serialize(resp));
    }

    @Test
    public void refundBrandDeliverList() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DEWU_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DEWU_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "580");
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusDays(1);
        String startTime = ExampleConfig.value("FC_DEWU_START_TIME",
                ExampleConfig.value("FC_DEWU_START_CREATED", start.format(DEWU_TIME)));
        String endTime = ExampleConfig.value("FC_DEWU_END_TIME",
                ExampleConfig.value("FC_DEWU_END_CREATED", end.format(DEWU_TIME)));
        String pageNo = "1";
        String pageSize = "20";
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("start_time", startTime);
        form.put("end_time", endTime);
        form.put("page_no", pageNo);
        form.put("page_size", pageSize);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        DewuOrderApi api = new DewuOrderApi(client);

        // 参数顺序：appid, sign, timestamp, bizType, endTime, expressNo, orderNo,
        // orderType, pageNo, pageSize, refundOrderNo, refundStatus, sellerNick, startTime, sysid
        DewuRefundBrandDeliverList200Response resp = api.dewuRefundBrandDeliverList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                endTime,
                null,
                null,
                null,
                pageNo,
                pageSize,
                null,
                null,
                sellerNick,
                startTime,
                sysid);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        DewuRefundBrandDeliverList200ResponseData data = resp.getData();
        assertNotNull(data);
        assertNotNull(data.getList());
        System.out.println("refundBrandDeliverList ok: total=" + data.getTotalResults()
                + " list=" + data.getList().size());
        System.out.println("refundBrandDeliverList raw: " + client.getJSON().serialize(resp));
    }
}
