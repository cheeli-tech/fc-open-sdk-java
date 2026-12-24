package com.fw199.open.examples.partner;

import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.open.examples.ExampleConfig;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.PartnerEventUpdate200Response;
import com.fw199.openapi.model.PartnerGetShopInfo200Response;
import com.fw199.openapi.model.PartnerGetShopInfo200ResponseData;
import com.fw199.openapi.model.PartnerUpdateSellerMsgConfig200Response;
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
 *   <li>{@code FC_SYSID}：默认 {@code 301}（需 shop_name+shop_code）；{@code 304} 需先走授权再传 {@code FC_STATE_ID}</li>
 *   <li>{@code FC_SHOP_NAME} / {@code FC_SHOP_CODE}：sysid=204/301</li>
 *   <li>{@code FC_STATE_ID}：其它多数平台；sysid=304 必填</li>
 *   <li>{@code FC_EVENT_OP}：消息更新平台，默认 {@code pdd}</li>
 *   <li>{@code FC_EVENT_SYSID}：消息更新 sysid，默认 {@code 300}（拼多多九米）</li>
 *   <li>{@code FC_EVENT_SELLER_NICK} / {@code FC_PDD_SELLER_NICK}：消息更新店铺</li>
 *   <li>{@code FC_EVENT_TOPIC_LIST}：topic_list JSON 数组，默认含常用拼多多主题</li>
 *   <li>{@code FC_MSG_SYSID}：msgconfig 的 sysid，默认同 {@code FC_EVENT_SYSID}</li>
 *   <li>{@code FC_MSG_SELLER_NICK}：msgconfig 店铺，默认同 event 店铺</li>
 *   <li>{@code FC_MSG_EVENTS}：msgconfig 的 events（逗号分隔），默认常用拼多多主题</li>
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

        String sysid = ExampleConfig.value("FC_SYSID", "552");

        String stateId = "gh_7d0d740f5d2d";
//        String shopName = "书香门第学海无涯";
        String shopName = "";
//        String shopCode = "k3mghLc7qs";
//        String shopCode = "7HAgWfBzmFAv";
        String shopCode = "";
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

    @Test
    public void eventUpdate() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String op = ExampleConfig.value("FC_EVENT_OP", "pdd");
        String sysid = ExampleConfig.value("FC_EVENT_SYSID", "300");
        String sellerNick = ExampleConfig.value("FC_EVENT_SELLER_NICK",
                ExampleConfig.value("FC_PDD_SELLER_NICK", "pdd98105151188"));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_EVENT_SELLER_NICK / FC_PDD_SELLER_NICK");

        String topicList = ExampleConfig.value("FC_EVENT_TOPIC_LIST",
                "[\"pdd_trade_TradeSuccess\",\"pdd_trade_TradeConfirmed\","
                        + "\"pdd_trade_TradeMemoModified\",\"pdd_refund_RefundCreated\"]");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("op", op);
        biz.put("seller_nick", sellerNick);
        biz.put("sysid", sysid);
        biz.put("topic_list", topicList);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        PartnerAuthApi api = new PartnerAuthApi(client);

        // 参数顺序：appid, sign, timestamp, op, sysid, sellerNick, topicList
        PartnerEventUpdate200Response resp = api.partnerEventUpdate(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                op,
                sysid,
                sellerNick,
                topicList);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        System.out.println("eventUpdate ok: data=" + resp.getData());
        System.out.println("eventUpdate raw: " + client.getJSON().serialize(resp));
    }

    @Test
    public void updateSellerMsgConfig() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sysid = "300";
        String sellerNick = ExampleConfig.value("FC_MSG_SELLER_NICK",
                ExampleConfig.value("FC_EVENT_SELLER_NICK",
                        ExampleConfig.value("FC_PDD_SELLER_NICK", "pdd98105151188")));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_MSG_SELLER_NICK / FC_EVENT_SELLER_NICK");

        String events = ExampleConfig.value("FC_MSG_EVENTS",
                "pdd_trade_TradeSuccess,pdd_trade_TradeConfirmed,pdd_trade_TradeMemoModified,pdd_refund_RefundCreated");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("seller_nick", sellerNick);
        biz.put("sysid", sysid);
        biz.put("events", events);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        PartnerAuthApi api = new PartnerAuthApi(client);

        // 参数顺序：appid, sign, timestamp, events, sysid, sellerNick
        PartnerUpdateSellerMsgConfig200Response resp = api.partnerUpdateSellerMsgConfig(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                events,
                sysid,
                sellerNick);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        System.out.println("updateSellerMsgConfig ok: data=" + resp.getData());
        System.out.println("updateSellerMsgConfig raw: " + client.getJSON().serialize(resp));
    }
}
