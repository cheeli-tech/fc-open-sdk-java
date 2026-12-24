package com.fw199.open.examples.taobao;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.SignedForm;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.model.TaobaoItemQuantityUpdate200Response;
import com.fw199.openapi.model.TaobaoItemQuantityUpdate200ResponseData;
import com.fw199.openapi.model.TaobaoItemsOnsaleGet200Response;
import com.fw199.openapi.model.TaobaoItemsOnsaleGet200ResponseData;
import com.fw199.openapi.model.TaobaoItemsOnsaleGet200ResponseDataItemsInner;
import com.fw199.openapi.taobao.item.TaobaoItemApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 淘宝 · 商品相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：{@code FC_APP_ID} / {@code FC_APP_SECRET}。
 * 签名字段必须与实际上送字段一致（不要签了却传 null）；空的 q / cid / seller_cids 不传。
 * 库存修改还需 {@code FC_TB_NUM_IID}、{@code FC_TB_QUANTITY}，可选 {@code FC_TB_SKU_ID}、{@code FC_TB_TYPE}、{@code FC_TB_SYSID}。
 * 对照 HTTP：{@code POST /gateway/taobao/item/getonsale}、{@code POST /gateway/taobao/item/updatestock}
 */
public class ItemExamples {

    private static final String SYSID = "101";
    private static final String FIELDS = "approve_status,num_iid,title,nick,type,cid,pic_url,num,props,valid_thru,list_time,price,has_discount,has_invoice,has_warranty,has_showcase,modified,delist_time,postage_id,seller_cids,outer_id,sold_quantity";
    private static final String PAGE_NO = "1";
    private static final String PAGE_SIZE = "10";

    /**
     * 获取出售中的商品列表（{@code taobao.items.onsale.get}，sysid=101 云海）。
     */
    @Test
    public void taobaoItemsOnsaleGet() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        String tbSellerNick = ExampleConfig.value("FC_TB_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        // 只放会真正 POST 的字段（q / cid / seller_cids 为空，不要放进签名）
        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", tbSellerNick);
        biz.put("sysid", SYSID);
        biz.put("fields", FIELDS);
        biz.put("page_no", PAGE_NO);
        biz.put("page_size", PAGE_SIZE);
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoItemApi api = new TaobaoItemApi(client);

        // 参数顺序：appid, sign, timestamp, fields, auctionType, cid, endModified,
        //          hasDiscount, hasShowcase, isCombine, isCspu, isEx, isTaobao, orderBy,
        //          pageNo, pageSize, q, sellerCids, startModified, sysid, tbSellerNick
        TaobaoItemsOnsaleGet200Response resp = api.taobaoItemsOnsaleGet(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                FIELDS,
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
                PAGE_NO,
                PAGE_SIZE,
                null,
                null,
                null,
                SYSID,
                tbSellerNick);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId()
                        + "（请确认店铺 " + tbSellerNick + " 已在 sysid=" + SYSID + " 授权给当前 appid）");
        TaobaoItemsOnsaleGet200ResponseData data = resp.getData();
        assertNotNull(data);

        List<TaobaoItemsOnsaleGet200ResponseDataItemsInner> items = data.getItems();
        int size = items == null ? 0 : items.size();
        System.out.println("taobaoItemsOnsaleGet ok: sysid=" + SYSID
                + " total_results=" + data.getTotalResults()
                + " items=" + size);
        if (size > 0) {
            TaobaoItemsOnsaleGet200ResponseDataItemsInner first = items.get(0);
            System.out.println("first item num_iid=" + first.getNumIid()
                    + " title=" + first.getTitle()
                    + " price=" + first.getPrice()
                    + " approve_status=" + first.getApproveStatus()
                    + " num=" + first.getNum());
        }
        System.out.println("taobaoItemsOnsaleGet raw: " + client.getJSON().serialize(resp));
    }

    /**
     * 宝贝/SKU 库存修改（{@code taobao.item.quantity.update}）。
     * <p>
     * 成功会真实改库存，请只对测试商品执行。
     */
    @Test
    public void taobaoItemQuantityUpdate() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        String tbSellerNick = ExampleConfig.value("FC_TB_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(tbSellerNick.isEmpty(),
                "跳过：未配置 FC_TB_SELLER_NICK / FC_SELLER_NICK");
        String numIid = ExampleConfig.value("FC_TB_NUM_IID", "");
        String quantity = ExampleConfig.value("FC_TB_QUANTITY", "");
        Assumptions.assumeFalse(numIid.isEmpty() || quantity.isEmpty(),
                "跳过：未配置 FC_TB_NUM_IID / FC_TB_QUANTITY");
        String sysid = ExampleConfig.value("FC_TB_SYSID", "101");
        String skuId = ExampleConfig.value("FC_TB_SKU_ID", "");
        String type = ExampleConfig.value("FC_TB_TYPE", "1");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("tb_seller_nick", tbSellerNick);
        biz.put("sysid", sysid);
        biz.put("num_iid", numIid);
        biz.put("quantity", quantity);
        biz.put("type", type);
        if (!skuId.isEmpty()) {
            biz.put("sku_id", skuId);
        }
        Map<String, String> form = SignedForm.build(appId, appSecret, biz);

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        TaobaoItemApi api = new TaobaoItemApi(client);

        // 参数顺序：appid, sign, timestamp, quantity, numIid, outerId, skuId, sysid, tbSellerNick, type
        TaobaoItemQuantityUpdate200Response resp = api.taobaoItemQuantityUpdate(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                quantity,
                numIid,
                null,
                skuId.isEmpty() ? null : skuId,
                sysid,
                tbSellerNick,
                type);

        assertNotNull(resp);
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage()
                        + "（请确认已开通 tb_item_update_stock，且店铺 " + tbSellerNick
                        + " 已在 sysid=" + sysid + " 授权给当前 appid）");
        TaobaoItemQuantityUpdate200ResponseData data = resp.getData();
        assertNotNull(data);
        Long num = data.getItem() == null ? null : data.getItem().getNum();
        System.out.println("taobaoItemQuantityUpdate ok: sysid=" + sysid
                + " num_iid=" + numIid
                + " num=" + num);
        System.out.println("taobaoItemQuantityUpdate raw: " + client.getJSON().serialize(resp));
    }
}
