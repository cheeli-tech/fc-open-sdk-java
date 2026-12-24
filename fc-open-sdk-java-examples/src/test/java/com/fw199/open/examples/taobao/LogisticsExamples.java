package com.fw199.open.examples.taobao;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.TaobaoLogisticsConsignResend200Response;
import com.fw199.openapi.model.TaobaoLogisticsConsignResend200ResponseData;
import com.fw199.openapi.model.TaobaoLogisticsTraceSearch200Response;
import com.fw199.openapi.model.TaobaoLogisticsTraceSearch200ResponseData;
import com.fw199.openapi.taobao.logistics.TaobaoLogisticsApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 淘宝 · 物流相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：{@code FC_APP_ID} / {@code FC_APP_SECRET}、
 * {@code FC_TB_SELLER_NICK}、{@code FC_TB_TID}；可选 {@code FC_TB_SYSID}（101 云海 / 109 快乐帮手）、
 * {@code FC_TB_IS_SPLIT}、{@code FC_TB_SUB_TID}。
 * 修改运单号还需 {@code FC_TB_COMPANY_CODE}、{@code FC_TB_OUT_SID}，可选 {@code FC_TB_SUB_TIDS}。
 * 签名字段必须与实际上送字段一致（不要签了却传 null）。
 * 对照 HTTP：{@code POST /gateway/taobao/logistices/tracesearch}、
 * {@code POST /gateway/taobao/logistices/consign/resend}
 */
public class LogisticsExamples {

    /**
     * 物流流转信息查询（{@code taobao.logistics.trace.search}）。
     */
    @Test
    public void taobaoLogisticsTraceSearch() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        String tbSellerNick = ExampleConfig.value("FC_TB_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(tbSellerNick.isEmpty(),
                "跳过：未配置 FC_TB_SELLER_NICK / FC_SELLER_NICK");
        String tid = "3317230668374018296";
        Assumptions.assumeFalse(tid.isEmpty(), "跳过：未配置 FC_TB_TID");
        String sysid = ExampleConfig.value("FC_TB_SYSID", "101");
        String isSplit = ExampleConfig.value("FC_TB_IS_SPLIT", "");
        String subTid = ExampleConfig.value("FC_TB_SUB_TID", "");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", tbSellerNick);
        biz.put("sysid", sysid);
        biz.put("tid", tid);
        if (!isSplit.isEmpty()) {
            biz.put("is_split", isSplit);
        }
        if (!subTid.isEmpty()) {
            biz.put("sub_tid", subTid);
        }
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoLogisticsApi api = new TaobaoLogisticsApi(client);

        // 参数顺序：appid, sign, timestamp, tid, isSplit, subTid, sysid, tbSellerNick
        TaobaoLogisticsTraceSearch200Response resp = api.taobaoLogisticsTraceSearch(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                tid,
                isSplit.isEmpty() ? null : isSplit,
                subTid.isEmpty() ? null : subTid,
                sysid,
                tbSellerNick);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId()
                        + "（请确认已开通 taobao_logistics_trace_search，且店铺 " + tbSellerNick
                        + " 已在 sysid=" + sysid + " 授权给当前 appid）");
        TaobaoLogisticsTraceSearch200ResponseData data = resp.getData();
        assertNotNull(data);
        int stepCount = 0;
        if (data.getTraceList() != null && data.getTraceList().getTransitStepInfo() != null) {
            stepCount = data.getTraceList().getTransitStepInfo().size();
        }
        System.out.println("taobaoLogisticsTraceSearch ok: sysid=" + sysid
                + " tid=" + data.getTid()
                + " out_sid=" + data.getOutSid()
                + " company_name=" + data.getCompanyName()
                + " status=" + data.getStatus()
                + " steps=" + stepCount);
        System.out.println("taobaoLogisticsTraceSearch raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 修改物流公司和运单号（{@code alibaba.ascp.logistics.consign.resend}）。
     * <p>
     * 成功会真实改写订单运单号，请只对测试单执行。
     */
    @Test
    public void taobaoLogisticsConsignResend() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        String tbSellerNick = ExampleConfig.value("FC_TB_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(tbSellerNick.isEmpty(),
                "跳过：未配置 FC_TB_SELLER_NICK / FC_SELLER_NICK");
        String tid = "312341243";
        String companyCode = "STO";
        String outSid = "38148314";
        Assumptions.assumeFalse(tid.isEmpty() || companyCode.isEmpty() || outSid.isEmpty(),
                "跳过：未配置 FC_TB_TID / FC_TB_COMPANY_CODE / FC_TB_OUT_SID");
        String sysid = ExampleConfig.value("FC_TB_SYSID", "101");
        String subTids = ExampleConfig.value("FC_TB_SUB_TIDS", "");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", tbSellerNick);
        biz.put("sysid", sysid);
        biz.put("tid", tid);
        biz.put("company_code", companyCode);
        biz.put("out_sid", outSid);
        if (!subTids.isEmpty()) {
            biz.put("sub_tids", subTids);
        }
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoLogisticsApi api = new TaobaoLogisticsApi(client);

        // 参数顺序：appid, sign, timestamp, tid, companyCode, consignPkgs, feature, outSid, subTids, sysid, tbSellerNick
        TaobaoLogisticsConsignResend200Response resp = api.taobaoLogisticsConsignResend(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                tid,
                companyCode,
                null,
                null,
                outSid,
                subTids.isEmpty() ? null : subTids,
                sysid,
                tbSellerNick);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId()
                        + "（请确认已开通 taobao_logistics_consign_resend，且店铺 " + tbSellerNick
                        + " 已在 sysid=" + sysid + " 授权给当前 appid）");
        TaobaoLogisticsConsignResend200ResponseData data = resp.getData();
        assertNotNull(data);
        Boolean success = data.getShipping() == null ? null : data.getShipping().getIsSuccess();
        System.out.println("taobaoLogisticsConsignResend ok: sysid=" + sysid
                + " tid=" + tid
                + " is_success=" + success);
        System.out.println("taobaoLogisticsConsignResend raw: " + client.getJSON().serialize(resp));
    }
}
