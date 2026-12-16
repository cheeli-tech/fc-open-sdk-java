package com.fw199.open.examples.taobao;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.TaobaoUserSellerGet200Response;
import com.fw199.openapi.model.TaobaoUserSellerGet200ResponseData;
import com.fw199.openapi.model.TaobaoUserSellerGet200ResponseDataUser;
import com.fw199.openapi.taobao.user.TaobaoUserApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 淘宝 · 用户相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：{@code FC_APP_ID} / {@code FC_APP_SECRET}、
 * {@code FC_TB_SELLER_NICK}，可选 {@code FC_TB_SYSID}（默认 101）。
 * 签名字段必须与实际上送字段一致（不要签了却传 null）。
 * 对照 HTTP：{@code POST /gateway/taobao/user/seller/get}
 */
public class UserExamples {

    private static final String FIELDS =
            "user_id,nick,sex,type,status,avatar,has_shop,is_tjb_seller,displaynick,open_uid,seller_credit";

    /**
     * 查询卖家用户信息（{@code taobao.user.seller.get}）。
     */
    @Test
    public void taobaoUserSellerGet() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        String tbSellerNick = ExampleConfig.value("FC_TB_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(tbSellerNick.isEmpty(),
                "跳过：未配置 FC_TB_SELLER_NICK / FC_SELLER_NICK");
        String sysid = ExampleConfig.value("FC_TB_SYSID", "101");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", tbSellerNick);
        biz.put("sysid", sysid);
        biz.put("fields", FIELDS);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoUserApi api = new TaobaoUserApi(client);

        // 参数顺序：appid, sign, timestamp, fields, sysid, tbSellerNick
        TaobaoUserSellerGet200Response resp = api.taobaoUserSellerGet(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                FIELDS,
                sysid,
                tbSellerNick);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId()
                        + "（请确认已开通 tb_user_seller_get，且店铺 " + tbSellerNick
                        + " 已在 sysid=" + sysid + " 授权给当前 appid）");
        TaobaoUserSellerGet200ResponseData data = resp.getData();
        assertNotNull(data);
        TaobaoUserSellerGet200ResponseDataUser user = data.getUser();
        assertNotNull(user);
        System.out.println("taobaoUserSellerGet ok: sysid=" + sysid
                + " user_id=" + user.getUserId()
                + " nick=" + user.getNick()
                + " open_uid=" + user.getOpenUid());
        System.out.println("taobaoUserSellerGet raw: " + client.getJSON().serialize(resp));
    }
}
