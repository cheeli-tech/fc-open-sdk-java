package com.fw199.open.examples.jd;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.jd.aftersale.JdAftersaleApi;
import com.fw199.openapi.model.JdAftersaleList200Response;
import com.fw199.openapi.model.JdAftersaleList200ResponseData;
import com.fw199.openapi.model.JdAftersaleList200ResponseDataDataInner;
import com.fw199.openapi.model.JdAftersaleList200ResponseDataPaginationData;
import com.fw199.openapi.model.JdAftersaleView200Response;
import com.fw199.openapi.model.JdAftersaleView200ResponseData;
import com.fw199.openapi.model.JdAftersaleView200ResponseDataData;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 京东 · 售后相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_JD_SELLER_NICK}：京东店铺 seller_nick（可回退 {@code FC_SELLER_NICK}）</li>
 *   <li>{@code FC_SYSID}：默认 {@code 405}（好快打单）；易通打单用 {@code 404}</li>
 *   <li>{@code FC_JD_BU_ID}：可选，默认与 seller_nick 相同</li>
 *   <li>{@code FC_JD_AFS_ORDER_ID} / {@code FC_JD_SERVICE_ID}：售后详情联调用服务单号</li>
 * </ul>
 * 对照 HTTP：{@code POST /gateway/jd/aftersale/list}、{@code POST /gateway/jd/aftersale/view}
 * <p>
 * sysid=405 时：
 * <ul>
 *   <li>list → SP {@code ListAfsOrdersResponse}</li>
 *   <li>view → SP {@code GetAfsOrdersResponse}</li>
 * </ul>
 */
public class AftersaleExamples {

    /**
     * 售后服务单列表。文档：
     * <a href="https://doc.fw199.com/docs/h7b/jd-aftersale-list">京东售后服务单列表</a>
     */
    @Test
    public void aftersaleList() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_JD_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_JD_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "405");
        String buId = ExampleConfig.value("FC_JD_BU_ID", sellerNick);
        String operatePin = ExampleConfig.value("FC_JD_OPERATE_PIN", "001");
        String operateNick = ExampleConfig.value("FC_JD_OPERATE_NICK", "联调");
        String pageNumber = "1";
        String pageSize = "2";

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("seller_nick", sellerNick);
        biz.put("sysid", sysid);
        biz.put("buId", buId);
        biz.put("operatePin", operatePin);
        biz.put("operateNick", operateNick);
        biz.put("pageNumber", pageNumber);
        biz.put("pageSize", pageSize);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        JdAftersaleApi api = new JdAftersaleApi(client);

        JdAftersaleList200Response resp = api.jdAftersaleList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                buId,
                operateNick,
                operatePin,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                null,
                pageNumber,
                pageSize,
                null,
                null,
                sellerNick,
                null,
                null,
                null,
                null,
                sysid,
                null,
                null,
                null,
                null);

        assertNotNull(resp);
        System.out.println("aftersaleList raw: " + client.getJSON().serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId()
                        + "（请确认店铺 " + sellerNick + " 已在 sysid=" + sysid + " 授权给当前 appid）");

        // sysid=405：ListAfsOrdersResponse（paginationData + data[]）
        JdAftersaleList200ResponseData data = resp.getData();
        assertNotNull(data);
        JdAftersaleList200ResponseDataPaginationData page = data.getPaginationData();
        List<JdAftersaleList200ResponseDataDataInner> list = data.getData();
        int size = list == null ? 0 : list.size();
        Long total = page == null ? null : page.getTotalItems();
        Integer pageSizeResp = page == null ? null : page.getPageSize();
        System.out.println("aftersaleList ok: sysid=" + sysid
                + " success=" + data.getSuccess()
                + " totalItems=" + total
                + " pageSize=" + pageSizeResp
                + " listSize=" + size);
        if (size > 0) {
            JdAftersaleList200ResponseDataDataInner first = list.get(0);
            Long finish = first.getAfsOrderBaseInfo() == null
                    ? null : first.getAfsOrderBaseInfo().getAfsOrderFinishTime();
            System.out.println("first afsOrderId=" + first.getAfsOrderId()
                    + " orderId=" + first.getOrderId()
                    + " afsOrderFinishTime=" + finish);
        }
    }

    /**
     * 售后服务单详情。对照：{@code POST /gateway/jd/aftersale/view}
     * <p>
     * sysid=405 → SP {@code getAfsOrder}（{@code GET sp-aftercare/v0/afs-orders/{afsOrderId}}），
     * 网关 {@code data} 对齐 {@code GetAfsOrdersResponse}。
     */
    @Test
    public void aftersaleView() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_JD_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_JD_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "405");
        String serviceId ="48527902381";

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("seller_nick", sellerNick);
        biz.put("sysid", sysid);
        biz.put("serviceId", serviceId);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        JdAftersaleApi api = new JdAftersaleApi(client);

        // 参数顺序：appid, sign, timestamp, afsOrderId, buId, operateNick, operatePin,
        // orderId, scopeSet, sellerNick, serviceId, sysid
        JdAftersaleView200Response resp = api.jdAftersaleView(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                null,
                null,
                null,
                null,
                null,
                sellerNick,
                serviceId,
                sysid);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId()
                        + "（请确认服务单 " + serviceId + " 属于店铺 " + sellerNick + "）");

        JdAftersaleView200ResponseData data = resp.getData();
        assertNotNull(data);
        JdAftersaleView200ResponseDataData detail = data.getData();
        System.out.println("aftersaleView ok: sysid=" + sysid
                + " success=" + data.getSuccess()
                + " afsOrderId=" + (detail == null ? null : detail.getAfsOrderId())
                + " orderId=" + (detail == null ? null : detail.getOrderId()));
        if (detail != null && detail.getAfsOrderBaseInfo() != null) {
            System.out.println("afsOrderFinishTime="
                    + detail.getAfsOrderBaseInfo().getAfsOrderFinishTime());
        }
        System.out.println("aftersaleView raw: " + client.getJSON().serialize(resp));
    }
}
