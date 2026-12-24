package com.fw199.open.examples.taobao;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.TaobaoCainiaoCloudprintStdtemplatesGet200Response;
import com.fw199.openapi.model.TaobaoCainiaoCloudprintStdtemplatesGet200ResponseData;
import com.fw199.openapi.model.TaobaoCainiaoCloudprintStdtemplatesGet200ResponseDataResult;
import com.fw199.openapi.model.TaobaoCainiaoCloudprintStdtemplatesGet200ResponseDataResultDatasStandardTemplateResultInner;
import com.fw199.openapi.model.TaobaoCainiaoCloudprintStdtemplatesGet200ResponseDataResultDatasStandardTemplateResultInnerStandardTemplatesStandardTemplateDoInner;
import com.fw199.openapi.model.TaobaoCainiaoWaybillIiGetBatchV2200Response;
import com.fw199.openapi.model.TaobaoCainiaoWaybillIiGetBatchV2200ResponseDataInner;
import com.fw199.openapi.model.TaobaoCainiaoWaybillIiSearch200Response;
import com.fw199.openapi.model.TaobaoCainiaoWaybillIiSearch200ResponseData;
import com.fw199.openapi.model.TaobaoCainiaoWaybillIiSearch200ResponseDataWaybillApplySubscriptionCols;
import com.fw199.openapi.model.TaobaoCainiaoWaybillIiSearch200ResponseDataWaybillApplySubscriptionColsWaybillApplySubscriptionInfoInner;
import com.fw199.openapi.model.TaobaoCainiaoWaybillIiSearch200ResponseDataWaybillApplySubscriptionColsWaybillApplySubscriptionInfoInnerBranchAccountColsWaybillBranchAccountInner;
import com.fw199.openapi.taobao.waybill.TaobaoWaybillApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 淘宝 · 菜鸟电子面单相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_TB_SELLER_NICK}：淘宝店铺 nick（可回退 {@code FC_SELLER_NICK}）</li>
 *   <li>{@code FC_TB_SYSID}：系统 ID，必填无默认值，可选 {@code 101} 云海 / {@code 104} 通天快递 /
 *       {@code 109} 快乐帮手；未配置时回退 {@code FC_SYSID}，再回退 {@code 101}</li>
 * </ul>
 * 签名字段必须与实际上送字段一致（不要签了却传 null）；空的 cp_code 不传。
 * 对照 HTTP：
 * <ul>
 *   <li>{@code POST /gateway/taobao/cainiao/cloudprint/getstdtemplates}</li>
 *   <li>{@code POST /gateway/taobao/cainiao/waybill/search}</li>
 *   <li>{@code POST /gateway/taobao/cainiao/waybill/v2/batchget}</li>
 * </ul>
 * 批量取号还需 {@code FC_TB_WAYBILL_REQUEST_DATA}（JSON 字符串），确认后设置 {@code FC_TB_WAYBILL_GET=true}。
 */
public class WaybillExamples {

    private static final String SYSID_101 = "101";

    /**
     * 获取所有的菜鸟标准电子面单模板（{@code cainiao.cloudprint.stdtemplates.get}）。
     */
    @Test
    public void cainiaoCloudprintStdtemplatesGet() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String tbSellerNick = ExampleConfig.value("FC_TB_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(tbSellerNick.isEmpty(),
                "跳过：未配置 FC_TB_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_TB_SYSID",
                ExampleConfig.value("FC_SYSID", "109"));

        // 只放会真正 POST 的字段，与 TaobaoWaybillApi 一致
        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", tbSellerNick);
        biz.put("sysid", sysid);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoWaybillApi api = new TaobaoWaybillApi(client);

        // 参数顺序：appid, sign, timestamp, sysid, tbSellerNick
        TaobaoCainiaoCloudprintStdtemplatesGet200Response resp = api.taobaoCainiaoCloudprintStdtemplatesGet(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                sysid,
                tbSellerNick);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        TaobaoCainiaoCloudprintStdtemplatesGet200ResponseData data = resp.getData();
        assertNotNull(data);
        TaobaoCainiaoCloudprintStdtemplatesGet200ResponseDataResult result = data.getResult();
        assertNotNull(result);
        assertNotNull(result.getDatas());
        List<TaobaoCainiaoCloudprintStdtemplatesGet200ResponseDataResultDatasStandardTemplateResultInner> companies =
                result.getDatas().getStandardTemplateResult();
        // sysid=101（云海）下店铺未授权时，上游返回 202「没有找到相应的商户」，网关会吞掉错误并返回空列表
        assertNotNull(companies,
                "standard_template_result 为空：请确认 tb_seller_nick=" + tbSellerNick
                        + " 在 sysid=" + sysid + " 下已授权（或换 sysid / 店铺）。request_id="
                        + data.getRequestId() + " trace_id=" + resp.getTraceId());

        int templateCount = 0;
        for (TaobaoCainiaoCloudprintStdtemplatesGet200ResponseDataResultDatasStandardTemplateResultInner company : companies) {
            if (company.getStandardTemplates() == null
                    || company.getStandardTemplates().getStandardTemplateDo() == null) {
                continue;
            }
            List<TaobaoCainiaoCloudprintStdtemplatesGet200ResponseDataResultDatasStandardTemplateResultInnerStandardTemplatesStandardTemplateDoInner> templates =
                    company.getStandardTemplates().getStandardTemplateDo();
            templateCount += templates.size();
            if (!templates.isEmpty()) {
                System.out.println("cainiao stdtemplates cp_code=" + company.getCpCode()
                        + " first=" + templates.get(0).getStandardTemplateName()
                        + " url=" + templates.get(0).getStandardTemplateUrl());
            }
        }
        System.out.println("cainiaoCloudprintStdtemplatesGet ok: sysid=" + sysid
                + " request_id=" + data.getRequestId()
                + " companies=" + companies.size()
                + " templates=" + templateCount);
        System.out.println("cainiaoCloudprintStdtemplatesGet raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 查询面单服务订购及面单使用情况（{@code cainiao.waybill.ii.search}，sysid=101 云海）。
     */
    @Test
    public void cainiaoWaybillIiSearch() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String tbSellerNick = ExampleConfig.value("FC_TB_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(tbSellerNick.isEmpty(),
                "跳过：未配置 FC_TB_SELLER_NICK / FC_SELLER_NICK");

        // 不传 cp_code：查询全部已订购物流商；空值不要放进签名
        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", tbSellerNick);
        biz.put("sysid", SYSID_101);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoWaybillApi api = new TaobaoWaybillApi(client);

        // 参数顺序：appid, sign, timestamp, sysid, cpCode, tbSellerNick
        TaobaoCainiaoWaybillIiSearch200Response resp = api.taobaoCainiaoWaybillIiSearch(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                SYSID_101,
                null,
                tbSellerNick);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId()
                        + "（请确认店铺 " + tbSellerNick + " 已在 sysid=" + SYSID_101 + " 授权给当前 appid）");
        TaobaoCainiaoWaybillIiSearch200ResponseData data = resp.getData();
        assertNotNull(data);

        TaobaoCainiaoWaybillIiSearch200ResponseDataWaybillApplySubscriptionCols cols =
                data.getWaybillApplySubscriptionCols();
        List<TaobaoCainiaoWaybillIiSearch200ResponseDataWaybillApplySubscriptionColsWaybillApplySubscriptionInfoInner> infos =
                cols == null ? null : cols.getWaybillApplySubscriptionInfo();
        int size = infos == null ? 0 : infos.size();
        System.out.println("cainiaoWaybillIiSearch ok: sysid=" + SYSID_101
                + " request_id=" + data.getRequestId()
                + " subscriptions=" + size);
        if (size > 0) {
            for (TaobaoCainiaoWaybillIiSearch200ResponseDataWaybillApplySubscriptionColsWaybillApplySubscriptionInfoInner info : infos) {
                int branchCount = 0;
                Long firstQty = null;
                String firstBranch = null;
                if (info.getBranchAccountCols() != null
                        && info.getBranchAccountCols().getWaybillBranchAccount() != null) {
                    List<TaobaoCainiaoWaybillIiSearch200ResponseDataWaybillApplySubscriptionColsWaybillApplySubscriptionInfoInnerBranchAccountColsWaybillBranchAccountInner> branches =
                            info.getBranchAccountCols().getWaybillBranchAccount();
                    branchCount = branches.size();
                    if (!branches.isEmpty()) {
                        firstQty = branches.get(0).getQuantity();
                        firstBranch = branches.get(0).getBranchName();
                    }
                }
                System.out.println("  cp_code=" + info.getCpCode()
                        + " cp_type=" + info.getCpType()
                        + " branches=" + branchCount
                        + " first_branch=" + firstBranch
                        + " quantity=" + firstQty);
            }
        }
        System.out.println("cainiaoWaybillIiSearch raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 电子面单云打印批量取号（{@code cainiao.waybill.ii.get}）。
     * <p>
     * 成功会真实取号并计费，请只对测试单执行。{@code request_data} 里的 {@code oaid}
     * 传订单列表/详情返回的蜂巢加密值。
     */
    @Test
    public void cainiaoWaybillIiGetBatchV2() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        String tbSellerNick = ExampleConfig.value("FC_TB_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(tbSellerNick.isEmpty(),
                "跳过：未配置 FC_TB_SELLER_NICK / FC_SELLER_NICK");
        String requestData = ExampleConfig.value("FC_TB_WAYBILL_REQUEST_DATA", "");
        Assumptions.assumeFalse(requestData.isEmpty(),
                "跳过：未配置 FC_TB_WAYBILL_REQUEST_DATA");
        Assumptions.assumeFalse(!"true".equalsIgnoreCase(ExampleConfig.value("FC_TB_WAYBILL_GET", "")),
                "跳过：批量取号会真实出号并计费，确认后设置 FC_TB_WAYBILL_GET=true");

        String sysid = ExampleConfig.value("FC_TB_SYSID", "101");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", tbSellerNick);
        biz.put("sysid", sysid);
        biz.put("request_data", requestData);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoWaybillApi api = new TaobaoWaybillApi(client);

        // 参数顺序：appid, sign, timestamp, requestData, sysid, tbSellerNick
        TaobaoCainiaoWaybillIiGetBatchV2200Response resp = api.taobaoCainiaoWaybillIiGetBatchV2(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                requestData,
                sysid,
                tbSellerNick);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId()
                        + "（请确认已开通 tb_cainiao_waybill_ii_get，且店铺 " + tbSellerNick
                        + " 已在 sysid=" + sysid + " 授权给当前 appid）");
        List<TaobaoCainiaoWaybillIiGetBatchV2200ResponseDataInner> items = resp.getData();
        assertNotNull(items);
        System.out.println("cainiaoWaybillIiGetBatchV2 ok: sysid=" + sysid
                + " items=" + items.size());
        if (!items.isEmpty()) {
            TaobaoCainiaoWaybillIiGetBatchV2200ResponseDataInner first = items.get(0);
            System.out.println("first object_id=" + first.getObjectId()
                    + " waybill_code=" + first.getWaybillCode()
                    + " code=" + first.getCode()
                    + " message=" + first.getMessage());
        }
        System.out.println("cainiaoWaybillIiGetBatchV2 raw: " + client.getJSON().serialize(resp));
    }
}
