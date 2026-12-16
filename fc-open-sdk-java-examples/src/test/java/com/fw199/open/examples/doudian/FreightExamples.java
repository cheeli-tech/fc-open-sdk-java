package com.fw199.open.examples.doudian;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.Signer;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.doudian.freight.DdFreightApi;
import com.fw199.openapi.model.DdFreightTemplateDetail200Response;
import com.fw199.openapi.model.DdFreightTemplateDetail200ResponseData;
import com.fw199.openapi.model.DdFreightTemplateDetail200ResponseDataTemplate;
import com.fw199.openapi.model.DdFreightTemplateList200Response;
import com.fw199.openapi.model.DdFreightTemplateList200ResponseData;
import com.fw199.openapi.model.DdFreightTemplateList200ResponseDataListInner;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 抖店 · 运费模板联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_DOUDIAN_SELLER_NICK}：抖店账号（可回退 {@code FC_SELLER_NICK}）</li>
 *   <li>{@code FC_DOUDIAN_SYSID}：默认 {@code 207}（上货云）</li>
 *   <li>{@code FC_DOUDIAN_FREIGHT_ID}：运费模板 ID（list 返回的 template.id，详情用）</li>
 * </ul>
 */
public class FreightExamples {

    /**
     * 获取运费模板列表。官方：
     * <a href="https://op.jinritemai.com/docs/api-docs/16/565">/freightTemplate/list</a>
     * 蜂巢文档：
     * <a href="https://docs.fw199.com/open-platform/h7b-1fkdcb2a5dme3/">运费模板列表</a>
     */
    @Test
    public void freightTemplateList() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DOUDIAN_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DOUDIAN_SELLER_NICK / FC_SELLER_NICK");

        String sysid = ExampleConfig.value("FC_DOUDIAN_SYSID", "207");
        String page = ExampleConfig.value("FC_DOUDIAN_FREIGHT_PAGE", "0");
        String size = ExampleConfig.value("FC_DOUDIAN_FREIGHT_SIZE", "10");
        String name = ExampleConfig.value("FC_DOUDIAN_FREIGHT_NAME", "");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("page", page);
        form.put("size", size);
        if (!name.isEmpty()) {
            form.put("name", name);
        }
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        DdFreightApi api = new DdFreightApi(client);

        // 参数顺序：appid, sign, timestamp, sysid, name, page, sellerNick, size
        DdFreightTemplateList200Response resp = api.ddFreightTemplateList(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                sysid,
                name.isEmpty() ? null : name,
                page,
                sellerNick,
                size);

        assertNotNull(resp);
        System.out.println("freightTemplateList raw: " + client.getJSON().serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage());
        DdFreightTemplateList200ResponseData data = resp.getData();
        assertNotNull(data, "data 为空，请检查权限 dd_freighttemplate_list");
        assertNotNull(data.getCount(), "Count 为空");
        List<DdFreightTemplateList200ResponseDataListInner> list = data.getList();
        assertNotNull(list, "List 为空");
        assertFalse(list.isEmpty(), "运费模板列表不应为空");
        System.out.printf("dd freighttemplate/list ok: Count=%s size=%s firstId=%s%n",
                data.getCount(),
                list.size(),
                list.get(0).getTemplate() == null ? null : list.get(0).getTemplate().getId());
    }

    /**
     * 获取运费模板详情。官方：
     * <a href="https://op.jinritemai.com/docs/api-docs/16/2157">/freightTemplate/detail</a>
     */
    @Test
    public void freightTemplateDetail() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DOUDIAN_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DOUDIAN_SELLER_NICK / FC_SELLER_NICK");

        String freightId = "228644450";

        String sysid = ExampleConfig.value("FC_DOUDIAN_SYSID", "207");
        String queryOption = ExampleConfig.value("FC_DOUDIAN_FREIGHT_QUERY_OPTION", "");
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("freight_id", freightId);
        if (!queryOption.isEmpty()) {
            form.put("query_option", queryOption);
        }
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        DdFreightApi api = new DdFreightApi(client);

        // 参数顺序：appid, sign, timestamp, sysid, freightId, queryOption, sellerNick
        DdFreightTemplateDetail200Response resp = api.ddFreightTemplateDetail(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                sysid,
                freightId,
                queryOption.isEmpty() ? null : queryOption,
                sellerNick);

        assertNotNull(resp);
        System.out.println("freightTemplateDetail raw: " + client.getJSON().serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage());
        DdFreightTemplateDetail200ResponseData data = resp.getData();
        assertNotNull(data, "data 为空，请检查权限与 freight_id");
        DdFreightTemplateDetail200ResponseDataTemplate template = data.getTemplate();
        assertNotNull(template,
                "template 为空：请确认 FC_DOUDIAN_FREIGHT_ID 来自 list 返回的 template.id（当前 freight_id="
                        + freightId + "）");
        System.out.printf("dd freighttemplate/detail ok: id=%s name=%s columns=%s%n",
                template.getId(),
                template.getTemplateName(),
                data.getColumns() == null ? 0 : data.getColumns().size());
    }
}
