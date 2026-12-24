package com.fw199.open.examples.taobao;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.TaobaoRefundMessageAdd200Response;
import com.fw199.openapi.model.TaobaoRefundMessagesGet200Response;
import com.fw199.openapi.model.TaobaoRefundMessagesGet200ResponseData;
import com.fw199.openapi.model.TaobaoRpReturngoodsAgree200Response;
import com.fw199.openapi.model.TaobaoRpReturngoodsRefill200Response;
import com.fw199.openapi.model.TaobaoRpReturngoodsRefuse200Response;
import com.fw199.openapi.taobao.refund.TaobaoRefundApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 淘宝 · 售后相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：{@code FC_APP_ID} / {@code FC_APP_SECRET}、
 * {@code FC_TB_SELLER_NICK}、{@code FC_TB_REFUND_ID}；可选 {@code FC_TB_SYSID}、{@code FC_TB_REFUND_PHASE}。
 * 写操作还需对应业务参数；成功会真实改退款单，请只对测试单执行。
 * 签名字段必须与实际上送字段一致（不要签了却传 null）。
 * 对照 HTTP：
 * <ul>
 *   <li>{@code POST /gateway/taobao/refund/message/get}</li>
 *   <li>{@code POST /gateway/taobao/refund/message/add}</li>
 *   <li>{@code POST /gateway/taobao/refund/returngoods/refill}</li>
 *   <li>{@code POST /gateway/taobao/refund/returngoods/refuse}</li>
 *   <li>{@code POST /gateway/taobao/refund/returngoods/agree}</li>
 * </ul>
 */
public class RefundExamples {

    /**
     * 查询退款留言/凭证列表（{@code taobao.refund.messages.get}）。
     */
    @Test
    public void taobaoRefundMessagesGet() throws Exception {
        ShopAuth auth = requireShop();
        String refundId = ExampleConfig.value("FC_TB_REFUND_ID", "");
        Assumptions.assumeFalse(refundId.isEmpty(), "跳过：未配置 FC_TB_REFUND_ID");
        String refundPhase = ExampleConfig.value("FC_TB_REFUND_PHASE", "");
        String pageNo = "1";
        String pageSize = "40";

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", auth.tbSellerNick);
        biz.put("sysid", auth.sysid);
        biz.put("refund_id", refundId);
        biz.put("page_no", pageNo);
        biz.put("page_size", pageSize);
        if (!refundPhase.isEmpty()) {
            biz.put("refund_phase", refundPhase);
        }
        Map<String, String> form = SignedForm.build(auth.appId, auth.appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoRefundApi api = new TaobaoRefundApi(client);

        // 参数顺序：appid, sign, timestamp, fields, pageNo, pageSize, refundId, refundPhase, sysid, tbSellerNick
        TaobaoRefundMessagesGet200Response resp = api.taobaoRefundMessagesGet(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                pageNo,
                pageSize,
                refundId,
                refundPhase.isEmpty() ? null : refundPhase,
                auth.sysid,
                auth.tbSellerNick);

        assertOk(resp.getCode(), resp.getMessage(), auth, "taobao_refund_message_get");
        TaobaoRefundMessagesGet200ResponseData data = resp.getData();
        assertNotNull(data);
        int size = 0;
        if (data.getRefundMessages() != null) {
            List<?> list = data.getRefundMessages().getRefundMessage();
            size = list == null ? 0 : list.size();
        }
        System.out.println("taobaoRefundMessagesGet ok: sysid=" + auth.sysid
                + " refund_id=" + refundId
                + " total_results=" + data.getTotalResults()
                + " messages=" + size);
        System.out.println("taobaoRefundMessagesGet raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 创建退款留言/凭证（{@code taobao.refund.message.add}）。
     * <p>
     * 成功会真实写入退款留言，请只对测试单执行。
     */
    @Test
    public void taobaoRefundMessageAdd() throws Exception {
        ShopAuth auth = requireShop();
        String refundId = ExampleConfig.value("FC_TB_REFUND_ID", "");
        String content = ExampleConfig.value("FC_TB_REFUND_MESSAGE", "");
        Assumptions.assumeFalse(refundId.isEmpty() || content.isEmpty(),
                "跳过：未配置 FC_TB_REFUND_ID / FC_TB_REFUND_MESSAGE");
        String image = ExampleConfig.value("FC_TB_REFUND_IMAGE", "");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", auth.tbSellerNick);
        biz.put("sysid", auth.sysid);
        biz.put("refund_id", refundId);
        biz.put("content", content);
        if (!image.isEmpty()) {
            biz.put("image", image);
        }
        Map<String, String> form = SignedForm.build(auth.appId, auth.appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoRefundApi api = new TaobaoRefundApi(client);

        // 参数顺序：appid, sign, timestamp, content, image, refundId, sysid, tbSellerNick
        TaobaoRefundMessageAdd200Response resp = api.taobaoRefundMessageAdd(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                content,
                image.isEmpty() ? null : image,
                refundId,
                auth.sysid,
                auth.tbSellerNick);

        assertOk(resp.getCode(), resp.getMessage(), auth, "taobao_refund_message_add");
        assertNotNull(resp.getData());
        System.out.println("taobaoRefundMessageAdd ok: sysid=" + auth.sysid + " refund_id=" + refundId);
        System.out.println("taobaoRefundMessageAdd raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 卖家回填物流信息（{@code taobao.rp.returngoods.refill}）。
     * <p>
     * 成功会真实回填退货物流，请只对测试单执行。
     */
    @Test
    public void taobaoRpReturngoodsRefill() throws Exception {
        ShopAuth auth = requireShop();
        String refundId = ExampleConfig.value("FC_TB_REFUND_ID", "");
        String refundPhase = ExampleConfig.value("FC_TB_REFUND_PHASE", "onsale");
        String waybillNo = ExampleConfig.value("FC_TB_RETURN_WAYBILL_NO", "");
        String companyCode = ExampleConfig.value("FC_TB_RETURN_COMPANY_CODE", "");
        Assumptions.assumeFalse(refundId.isEmpty() || waybillNo.isEmpty() || companyCode.isEmpty(),
                "跳过：未配置 FC_TB_REFUND_ID / FC_TB_RETURN_WAYBILL_NO / FC_TB_RETURN_COMPANY_CODE");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", auth.tbSellerNick);
        biz.put("sysid", auth.sysid);
        biz.put("refund_id", refundId);
        biz.put("refund_phase", refundPhase);
        biz.put("logistics_waybill_no", waybillNo);
        biz.put("logistics_company_code", companyCode);
        Map<String, String> form = SignedForm.build(auth.appId, auth.appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoRefundApi api = new TaobaoRefundApi(client);

        // 参数顺序：appid, sign, timestamp, logisticsCompanyCode, logisticsWaybillNo, refundId, refundPhase, sysid, tbSellerNick
        TaobaoRpReturngoodsRefill200Response resp = api.taobaoRpReturngoodsRefill(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                companyCode,
                waybillNo,
                refundId,
                refundPhase,
                auth.sysid,
                auth.tbSellerNick);

        assertOk(resp.getCode(), resp.getMessage(), auth, "taobao_rp_returngoods_refill");
        Boolean success = resp.getData() == null ? null : resp.getData().getIsSuccess();
        System.out.println("taobaoRpReturngoodsRefill ok: sysid=" + auth.sysid
                + " refund_id=" + refundId
                + " is_success=" + success);
        System.out.println("taobaoRpReturngoodsRefill raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 卖家拒绝退货（{@code taobao.rp.returngoods.refuse}）。
     * <p>
     * 成功会真实拒绝退货，请只对测试单执行。
     */
    @Test
    public void taobaoRpReturngoodsRefuse() throws Exception {
        ShopAuth auth = requireShop();
        String refundId = ExampleConfig.value("FC_TB_REFUND_ID", "");
        String refuseMessage = ExampleConfig.value("FC_TB_REFUSE_MESSAGE", "");
        String refuseProof = ExampleConfig.value("FC_TB_REFUSE_PROOF", "");
        Assumptions.assumeFalse(refundId.isEmpty() || refuseMessage.isEmpty() || refuseProof.isEmpty(),
                "跳过：未配置 FC_TB_REFUND_ID / FC_TB_REFUSE_MESSAGE / FC_TB_REFUSE_PROOF");
        String refundPhase = ExampleConfig.value("FC_TB_REFUND_PHASE", "");
        String refundVersion = ExampleConfig.value("FC_TB_REFUND_VERSION", "");
        String refuseReasonId = ExampleConfig.value("FC_TB_REFUSE_REASON_ID", "");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", auth.tbSellerNick);
        biz.put("sysid", auth.sysid);
        biz.put("refund_id", refundId);
        biz.put("refuse_message", refuseMessage);
        biz.put("refuse_proof", refuseProof);
        if (!refundPhase.isEmpty()) {
            biz.put("refund_phase", refundPhase);
        }
        if (!refundVersion.isEmpty()) {
            biz.put("refund_version", refundVersion);
        }
        if (!refuseReasonId.isEmpty()) {
            biz.put("refuse_reason_id", refuseReasonId);
        }
        Map<String, String> form = SignedForm.build(auth.appId, auth.appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoRefundApi api = new TaobaoRefundApi(client);

        // 参数顺序：appid, sign, timestamp, refundId, refundPhase, refundVersion, refuseMessage, refuseProof, refuseReasonId, sysid, tbSellerNick
        TaobaoRpReturngoodsRefuse200Response resp = api.taobaoRpReturngoodsRefuse(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                refundId,
                refundPhase.isEmpty() ? null : refundPhase,
                refundVersion.isEmpty() ? null : refundVersion,
                refuseMessage,
                refuseProof,
                refuseReasonId.isEmpty() ? null : refuseReasonId,
                auth.sysid,
                auth.tbSellerNick);

        assertOk(resp.getCode(), resp.getMessage(), auth, "taobao_rp_returngoods_refuse");
        Boolean result = resp.getData() == null ? null : resp.getData().getResult();
        System.out.println("taobaoRpReturngoodsRefuse ok: sysid=" + auth.sysid
                + " refund_id=" + refundId
                + " result=" + result);
        System.out.println("taobaoRpReturngoodsRefuse raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 卖家同意退货（{@code taobao.rp.returngoods.agree}）。
     * <p>
     * 成功会真实同意退货，请只对测试单执行。
     */
    @Test
    public void taobaoRpReturngoodsAgree() throws Exception {
        ShopAuth auth = requireShop();
        String refundId = ExampleConfig.value("FC_TB_REFUND_ID", "");
        Assumptions.assumeFalse(refundId.isEmpty(), "跳过：未配置 FC_TB_REFUND_ID");
        Assumptions.assumeFalse(!"true".equalsIgnoreCase(ExampleConfig.value("FC_TB_RETURNGOODS_AGREE", "")),
                "跳过：同意退货会改真实售后单，确认后设置 FC_TB_RETURNGOODS_AGREE=true");
        String refundPhase = ExampleConfig.value("FC_TB_REFUND_PHASE", "");
        String refundVersion = ExampleConfig.value("FC_TB_REFUND_VERSION", "");
        String remark = ExampleConfig.value("FC_TB_RETURN_REMARK", "");
        String sellerAddressId = ExampleConfig.value("FC_TB_SELLER_ADDRESS_ID", "");
        String name = ExampleConfig.value("FC_TB_RETURN_NAME", "");
        String address = ExampleConfig.value("FC_TB_RETURN_ADDRESS", "");
        String mobile = ExampleConfig.value("FC_TB_RETURN_MOBILE", "");
        String tel = ExampleConfig.value("FC_TB_RETURN_TEL", "");
        String post = ExampleConfig.value("FC_TB_RETURN_POST", "");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", auth.tbSellerNick);
        biz.put("sysid", auth.sysid);
        biz.put("refund_id", refundId);
        putIfPresent(biz, "refund_phase", refundPhase);
        putIfPresent(biz, "refund_version", refundVersion);
        putIfPresent(biz, "remark", remark);
        putIfPresent(biz, "seller_address_id", sellerAddressId);
        putIfPresent(biz, "name", name);
        putIfPresent(biz, "address", address);
        putIfPresent(biz, "mobile", mobile);
        putIfPresent(biz, "tel", tel);
        putIfPresent(biz, "post", post);
        Map<String, String> form = SignedForm.build(auth.appId, auth.appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoRefundApi api = new TaobaoRefundApi(client);

        // 参数顺序：appid, sign, timestamp, address, mobile, name, post, postFeeBearRole, refundId, refundPhase, refundVersion, remark, sellerAddressId, sysid, tbSellerNick, tel, virtualReturnGoods
        TaobaoRpReturngoodsAgree200Response resp = api.taobaoRpReturngoodsAgree(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                emptyToNull(address),
                emptyToNull(mobile),
                emptyToNull(name),
                emptyToNull(post),
                null,
                refundId,
                emptyToNull(refundPhase),
                emptyToNull(refundVersion),
                emptyToNull(remark),
                emptyToNull(sellerAddressId),
                auth.sysid,
                auth.tbSellerNick,
                emptyToNull(tel),
                null);

        assertOk(resp.getCode(), resp.getMessage(), auth, "taobao_rp_returngoods_agree");
        Boolean success = resp.getData() == null ? null : resp.getData().getIsSuccess();
        System.out.println("taobaoRpReturngoodsAgree ok: sysid=" + auth.sysid
                + " refund_id=" + refundId
                + " is_success=" + success);
        System.out.println("taobaoRpReturngoodsAgree raw: " + client.getJSON().serialize(resp));
    }

    private static ShopAuth requireShop() {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        String tbSellerNick = ExampleConfig.value("FC_TB_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(tbSellerNick.isEmpty(),
                "跳过：未配置 FC_TB_SELLER_NICK / FC_SELLER_NICK");
        String sysid = ExampleConfig.value("FC_TB_SYSID", "101");
        return new ShopAuth(appId, appSecret, tbSellerNick, sysid);
    }

    private static void assertOk(Integer code, String message, ShopAuth auth, String permission) {
        assertEquals(Integer.valueOf(0), code,
                "message=" + message
                        + "（请确认已开通 " + permission + "，且店铺 " + auth.tbSellerNick
                        + " 已在 sysid=" + auth.sysid + " 授权给当前 appid）");
    }

    private static void putIfPresent(Map<String, String> biz, String key, String value) {
        if (value != null && !value.isEmpty()) {
            biz.put(key, value);
        }
    }

    private static String emptyToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    private static final class ShopAuth {
        private final String appId;
        private final String appSecret;
        private final String tbSellerNick;
        private final String sysid;

        private ShopAuth(String appId, String appSecret, String tbSellerNick, String sysid) {
            this.appId = appId;
            this.appSecret = appSecret;
            this.tbSellerNick = tbSellerNick;
            this.sysid = sysid;
        }
    }
}
