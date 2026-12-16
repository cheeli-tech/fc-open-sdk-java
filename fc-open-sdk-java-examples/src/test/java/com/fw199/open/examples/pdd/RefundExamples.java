package com.fw199.open.examples.pdd;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.Signer;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.PddRefundInformationGet200Response;
import com.fw199.openapi.model.PddRefundInformationGet200ResponseData;
import com.fw199.openapi.model.PddRefundListIncrementGet200Response;
import com.fw199.openapi.model.PddRefundListIncrementGet200ResponseData;
import com.fw199.openapi.pdd.aftersale.PddAftersaleApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 拼多多 · 售后相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_PDD_SELLER_NICK}：拼多多账号（非店铺名）</li>
 *   <li>{@code FC_SYSID}：默认 {@code 301}（云兔打单）</li>
 *   <li>{@code FC_PDD_ORDER_SN}：售后详情订单号（sysid=301 必填）</li>
 *   <li>{@code FC_PDD_AFTER_SALES_ID}：售后单 ID（可选）</li>
 *   <li>{@code FC_PDD_START_UPDATED_AT} / {@code FC_PDD_END_UPDATED_AT}：售后列表时间窗（秒，间隔≤30 分钟）</li>
 * </ul>
 */
public class RefundExamples {

    /**
     * 售后增量列表。文档：
     * <a href="https://docs.fw199.com/open-platform/pdd-refund-list-increment-get/">售后增量列表</a>
     */
    @Test
    public void refundListIncrementGet() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_PDD_SELLER_NICK", "");
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_PDD_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "301");
        long now = System.currentTimeMillis() / 1000L;
        String startUpdatedAt = "1796723321";
        String endUpdatedAt = "1796725121";
        String afterSalesStatus = ExampleConfig.value("FC_PDD_AFTER_SALES_STATUS", "0");
        String afterSalesType = ExampleConfig.value("FC_PDD_AFTER_SALES_TYPE", "1");
        String page = "1";
        String pageSize = "100";
        String timestamp = Long.toString(now);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("after_sales_status", afterSalesStatus);
        form.put("after_sales_type", afterSalesType);
        form.put("start_updated_at", startUpdatedAt);
        form.put("end_updated_at", endUpdatedAt);
        form.put("page", page);
        form.put("page_size", pageSize);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        PddAftersaleApi api = new PddAftersaleApi(client);

        // 参数顺序以生成 Api 为准：appid, sign, timestamp, afterSalesStatus, afterSalesType,
        // endUpdatedAt, orderSn, page, pageSize, sellerNick, startUpdatedAt, sysid
        PddRefundListIncrementGet200Response resp = api.pddRefundListIncrementGet(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                afterSalesStatus,
                afterSalesType,
                endUpdatedAt,
                null,
                page,
                pageSize,
                sellerNick,
                startUpdatedAt,
                sysid);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        PddRefundListIncrementGet200ResponseData data = resp.getData();
        assertNotNull(data);
        assertNotNull(data.getRefundList());
        System.out.println("refundListIncrementGet ok: sysid=" + sysid
                + " total_count=" + data.getTotalCount()
                + " refund_len=" + data.getRefundList().size());
        System.out.println("refundListIncrementGet raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 售后详情。文档：
     * <a href="https://docs.fw199.com/open-platform/pdd-refund-detail/">售后详情</a>
     */
    @Test
    public void refundInformationGet() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_PDD_SELLER_NICK", "");
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_PDD_SELLER_NICK");

        String orderSn = "261208-021684611482355";
        Assumptions.assumeFalse(orderSn.isEmpty(),
                "跳过：未配置 FC_PDD_ORDER_SN");

        String sysid = ExampleConfig.value("FC_SYSID", "301");
        String afterSalesId = ExampleConfig.value("FC_PDD_AFTER_SALES_ID", "");
        if (afterSalesId.isEmpty()) {
            afterSalesId = null;
        }
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("order_sn", orderSn);
        if (afterSalesId != null) {
            form.put("after_sales_id", afterSalesId);
        }
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        PddAftersaleApi api = new PddAftersaleApi(client);

        // 参数顺序：appid, sign, timestamp, afterSalesId, orderSn, sellerNick, sysid
        PddRefundInformationGet200Response resp = api.pddRefundInformationGet(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                afterSalesId,
                orderSn,
                sellerNick,
                sysid);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        PddRefundInformationGet200ResponseData data = resp.getData();
        assertNotNull(data);
        assertNotNull(data.getOrderSn());
        System.out.println("refundInformationGet ok: sysid=" + sysid
                + " order_sn=" + data.getOrderSn()
                + " id=" + data.getId()
                + " after_sales_status=" + data.getAfterSalesStatus()
                + " after_sales_type=" + data.getAfterSalesType());
        System.out.println("refundInformationGet raw: " + client.getJSON().serialize(resp));
    }
}
