package com.fw199.open.examples.dewu;

import com.fw199.open.kernel.Signer;
import com.fw199.open.examples.ExampleConfig;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.dewu.bidding.DewuBiddingApi;
import com.fw199.openapi.model.DewuBiddingSubsidyList200Response;
import com.fw199.openapi.model.DewuBiddingSubsidyList200ResponseData;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 得物 · 出价相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_DEWU_SELLER_NICK}：得物商家标识（可回退 {@code FC_SELLER_NICK}）</li>
 *   <li>{@code FC_SYSID}：默认 {@code 580}（千里马得物）</li>
 * </ul>
 * 对照 HTTP：{@code oceanus/api-tests/rest-client/dewu-bidding-subsidy-list.autosign.http}
 */
public class BiddingExamples {

    @Test
    public void biddingSubsidyList() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DEWU_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DEWU_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_SYSID", "580");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);
        String pageNo = "1";
        String pageSize = "20";

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("page_no", pageNo);
        form.put("page_size", pageSize);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        DewuBiddingApi api = new DewuBiddingApi(client);

        DewuBiddingSubsidyList200Response resp = api.dewuBiddingSubsidyList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                null,
                null,
                null,
                pageNo,
                pageSize,
                sellerNick,
                null,
                null,
                null,
                sysid);

        assertNotNull(resp);
        assertEquals(0, resp.getCode());
        DewuBiddingSubsidyList200ResponseData data = resp.getData();
        assertNotNull(data);
        System.out.printf("dewu bidding/subsidy/list ok: total=%s page=%s size=%s biddings=%s%n",
                data.getTotalResults(),
                data.getPageNo(),
                data.getPageSize(),
                data.getBiddings() == null ? 0 : data.getBiddings().size());
    }
}
