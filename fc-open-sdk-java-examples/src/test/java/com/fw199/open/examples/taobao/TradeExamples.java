package com.fw199.open.examples.taobao;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.TaobaoTradesSoldGet200Response;
import com.fw199.openapi.model.TaobaoTradesSoldGet200ResponseData;
import com.fw199.openapi.model.TaobaoTradesSoldGet200ResponseDataTradesTradeInner;
import com.fw199.openapi.taobao.trade.TaobaoTradeApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 淘宝 · 订单相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：{@code FC_APP_ID} / {@code FC_APP_SECRET}。
 * 签名字段必须与实际上送字段一致（不要签了却传 null）；{@code timestamp} 由 {@link SignedForm} 自动生成，
 * 不要写死（网关会校验时间窗口）。
 * 对照 HTTP：{@code POST /gateway/taobao/order/list}
 */
public class TradeExamples {

    /** 联调店铺：快乐帮手(109) 授权的店铺。 */
    private static final String TB_SELLER_NICK = "春日来信旗舰店";
    private static final String SYSID = "109";
    private static final String START_CREATED = "2026-12-06 10:54:20";
    private static final String END_CREATED = "2026-12-06 11:54:35";
    private static final String PAGE_NO = "1";
    private static final String PAGE_SIZE = "30";
    private static final String USE_HAS_NEXT = "false";
    private static final String TRADE_TYPE = "fixed,auction,guarantee_trade,step,independent_simple_trade,"
            + "independent_shop_trade,auto_delivery,ec,cod,game_equipment,shopex_trade,netcn_trade,"
            + "external_trade,instant_trade,b2c_cod,hotel_trade,super_market_trade,super_market_cod_trade,"
            + "taohua,waimai,o2o_offlinetrade,nopaid,eticket,tmall_i18n,insurance,finance,pre_auth_type,lazada";

    /**
     * 查询卖家已卖出的订单列表（{@code taobao.trades.sold.get}，sysid=109 快乐帮手）。
     */
    @Test
    public void taobaoTradesSoldGet() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        // 只放会真正 POST 的字段（buyer_nick / status 不传，不要放进签名）
        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", TB_SELLER_NICK);
        biz.put("sysid", SYSID);
        biz.put("start_created", START_CREATED);
        biz.put("end_created", END_CREATED);
        biz.put("page_no", PAGE_NO);
        biz.put("page_size", PAGE_SIZE);
        biz.put("use_has_next", USE_HAS_NEXT);
        biz.put("type", TRADE_TYPE);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoTradeApi api = new TaobaoTradeApi(client);

        // 参数顺序：appid, sign, timestamp, sysid, buyerNick, endCreated, pageNo, pageSize,
        //          startCreated, status, tbSellerNick, type, useHasNext
        TaobaoTradesSoldGet200Response resp = api.taobaoTradesSoldGet(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                SYSID,
                null,
                END_CREATED,
                PAGE_NO,
                PAGE_SIZE,
                START_CREATED,
                null,
                TB_SELLER_NICK,
                TRADE_TYPE,
                USE_HAS_NEXT);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId()
                        + "（请确认店铺 " + TB_SELLER_NICK + " 已在 sysid=" + SYSID + " 授权给当前 appid）");
        TaobaoTradesSoldGet200ResponseData data = resp.getData();
        assertNotNull(data);

        List<TaobaoTradesSoldGet200ResponseDataTradesTradeInner> trades =
                data.getTrades() == null ? null : data.getTrades().getTrade();
        int size = trades == null ? 0 : trades.size();
        System.out.println("taobaoTradesSoldGet ok: sysid=" + SYSID
                + " total_results=" + data.getTotalResults()
                + " has_next=" + data.getHasNext()
                + " trades=" + size);
        if (size > 0) {
            TaobaoTradesSoldGet200ResponseDataTradesTradeInner first = trades.get(0);
            System.out.println("first trade tid=" + first.getTid()
                    + " status=" + first.getStatus()
                    + " payment=" + first.getPayment()
                    + " created=" + first.getCreated()
                    + " oaid=" + first.getOaid());
        }
        System.out.println("taobaoTradesSoldGet raw: " + client.getJSON().serialize(resp));
    }
}
