package com.fw199.open.examples.wxproduct;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.Signer;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.JSON;
import com.fw199.openapi.model.*;
import com.fw199.openapi.wxproduct.product.WxproductProductApi;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.ToNumberPolicy;
import com.google.gson.reflect.TypeToken;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 微信商品（sysid=552）· 商品管理联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_WXPRODUCT_SELLER_NICK}：店铺 ownerId（须已完成 sysid=552 授权）</li>
 *   <li>{@code FC_WXPRODUCT_SYSID}：默认 {@code 552}</li>
 *   <li>{@code FC_WXPRODUCT_PRODUCT_ID}：已下架商品，用于获取商品，并作为添加/更新/上架/撤回审核/删除用例的复制模板</li>
 *   <li>{@code FC_WXPRODUCT_ONSALE_PRODUCT_ID}：在售商品，用于 H5 短链/口令/二维码/免审更新（原值回写）</li>
 *   <li>{@code FC_WXPRODUCT_CAT_ID}：叶子类目 id</li>
 *   <li>可选（未配置则 skip）：{@code FC_WXPRODUCT_FROM_APPID}（Scheme 码）、
 *       {@code FC_WXPRODUCT_DELISTING_PRODUCT_ID}（下架）、
 *       {@code FC_WXPRODUCT_TIMING_PRODUCT_ID} / {@code FC_WXPRODUCT_TIMING_TASK_ID}（开售/取消开售）、
 *       {@code FC_WXPRODUCT_THIRD_PARTY_SOURCE}（新增第三方货源，微信请求体 JSON）</li>
 * </ul>
 * 添加/更新/上架/撤回审核/删除只操作从模板复制出的临时草稿商品，用例结束即删除，不影响原商品。
 */
public class ProductExamples {

    /** 原样保留整数（默认 Gson 会把 Map 里的数字转成 Double，回传微信会变成 100.0）。 */
    private static final Gson RAW_GSON = new GsonBuilder()
            .setObjectToNumberStrategy(ToNumberPolicy.LONG_OR_DOUBLE)
            .disableHtmlEscaping()
            .create();
    private static final Type MAP_TYPE = new TypeToken<Map<String, Object>>() {
    }.getType();

    /** 获取商品返回、但添加/更新商品不接受的只读字段。 */
    private static final List<String> READONLY_FIELDS = Arrays.asList(
            "product_id", "status", "edit_status", "sub_status", "min_price", "product_type", "edit_time",
            "domain_type", "timing_onsale_info", "blind_box_info", "custom_config", "sub_title", "qualifications");

    private String appId;
    private String appSecret;
    private String sellerNick;
    private String sysid;
    private WxproductProductApi api;

    @BeforeEach
    public void setUp() {
        appId = ExampleConfig.value("FC_APP_ID", "");
        appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(), "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        sellerNick = ExampleConfig.value("FC_WXPRODUCT_SELLER_NICK", "");
        Assumptions.assumeFalse(sellerNick.isEmpty(), "跳过：未配置 FC_WXPRODUCT_SELLER_NICK");
        sysid = ExampleConfig.value("FC_WXPRODUCT_SYSID", "552");
        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        api = new WxproductProductApi(client);
    }

    /** 公共参数 + 业务参数（空值不上送），所有上送字段参与签名。kv 为 key, value 交替。 */
    private Map<String, String> form(String... kv) {
        Map<String, String> f = new LinkedHashMap<String, String>();
        f.put("appid", appId);
        f.put("timestamp", Long.toString(System.currentTimeMillis() / 1000L));
        f.put("seller_nick", sellerNick);
        f.put("sysid", sysid);
        for (int i = 0; i + 1 < kv.length; i += 2) {
            if (kv[i + 1] != null && !kv[i + 1].isEmpty()) {
                f.put(kv[i], kv[i + 1]);
            }
        }
        f.put("sign", Signer.sign(f, appSecret));
        return f;
    }

    private static String config(String key) {
        String v = ExampleConfig.value(key, "");
        Assumptions.assumeFalse(v.isEmpty(), "跳过：未配置 " + key);
        return v;
    }

    private static void assertOk(String name, Object resp, Integer code, String message) {
        assertNotNull(resp, name + " 无响应");
        System.out.println(name + ": " + JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), code, name + " message=" + message);
    }

    // ---------------------------------------------------------------- 查询类

    /**
     * 获取商品列表。微信：
     * <a href="https://developers.weixin.qq.com/doc/store/shop/API/channels-shop-product/shop/api_getproductlist.html">获取商品列表</a>
     */
    @Test
    public void productList() throws Exception {
        String pageSize = ExampleConfig.value("FC_WXPRODUCT_PAGE_SIZE", "10");
        String status = ExampleConfig.value("FC_WXPRODUCT_STATUS", "");
        String nextKey = ExampleConfig.value("FC_WXPRODUCT_NEXT_KEY", "");
        Map<String, String> f = form("page_size", pageSize, "status", status, "next_key", nextKey);
        WxproductProductList200Response resp = api.wxproductProductList(f.get("appid"), f.get("sign"), f.get("timestamp"),
                null, f.get("next_key"), f.get("page_size"), f.get("seller_nick"), f.get("status"), f.get("sysid"));
        assertOk("productList", resp, resp.getCode(), resp.getMessage());
        assertNotNull(resp.getData().getProductIds(), "product_ids 为空");
    }

    /** 获取商品（线上 + 草稿）。 */
    @Test
    public void productGet() throws Exception {
        Map<String, String> f = form("product_id", config("FC_WXPRODUCT_PRODUCT_ID"), "data_type", "3");
        WxproductProductGet200Response resp = api.wxproductProductGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("data_type"), f.get("product_id"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productGet", resp, resp.getCode(), resp.getMessage());
        assertNotNull(resp.getData().getEditProduct(), "edit_product 为空");
    }

    /** 获取商品 H5 短链（在售商品）。 */
    @Test
    public void productH5urlGet() throws Exception {
        Map<String, String> f = form("product_id", config("FC_WXPRODUCT_ONSALE_PRODUCT_ID"));
        WxproductProductH5urlGet200Response resp = api.wxproductProductH5urlGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("product_id"), f.get("seller_nick"), f.get("sysid"), null, null);
        assertOk("productH5urlGet", resp, resp.getCode(), resp.getMessage());
        assertNotNull(resp.getData().getProductH5url(), "product_h5url 为空");
    }

    /** 获取商品口令（在售商品）。 */
    @Test
    public void productTaglinkGet() throws Exception {
        Map<String, String> f = form("product_id", config("FC_WXPRODUCT_ONSALE_PRODUCT_ID"));
        WxproductProductTaglinkGet200Response resp = api.wxproductProductTaglinkGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("product_id"), f.get("seller_nick"), f.get("sysid"), null, null);
        assertOk("productTaglinkGet", resp, resp.getCode(), resp.getMessage());
        assertNotNull(resp.getData().getProductTaglink(), "product_taglink 为空");
    }

    /** 获取商品二维码（在售商品）。 */
    @Test
    public void productQrcodeGet() throws Exception {
        Map<String, String> f = form("product_id", config("FC_WXPRODUCT_ONSALE_PRODUCT_ID"), "qrcode_type", "1");
        WxproductProductQrcodeGet200Response resp = api.wxproductProductQrcodeGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("product_id"), f.get("qrcode_type"), f.get("seller_nick"), f.get("sysid"), null, null);
        assertOk("productQrcodeGet", resp, resp.getCode(), resp.getMessage());
        assertNotNull(resp.getData().getProductQrcode(), "product_qrcode 为空");
    }

    /** 获取商品 Scheme 码；from_appid 须为在微信开放平台绑定的移动应用，未配置则 skip。 */
    @Test
    public void productSchemeGet() throws Exception {
        String fromAppid = config("FC_WXPRODUCT_FROM_APPID");
        Map<String, String> f = form("product_id", config("FC_WXPRODUCT_ONSALE_PRODUCT_ID"),
                "from_appid", fromAppid, "expire", "3600");
        WxproductProductSchemeGet200Response resp = api.wxproductProductSchemeGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("expire"), null, f.get("from_appid"), f.get("product_id"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productSchemeGet", resp, resp.getCode(), resp.getMessage());
    }

    /** 类目推荐：用模板商品的标题和主图推断类目。 */
    @Test
    public void productCategoryClassify() throws Exception {
        Map<String, Object> tpl = rawProduct(config("FC_WXPRODUCT_PRODUCT_ID"), "edit_product");
        Map<String, String> f = form("req_type", "1", "title", (String) tpl.get("title"),
                "head_imgs", RAW_GSON.toJson(tpl.get("head_imgs")));
        WxproductProductCategoryClassify200Response resp = api.wxproductProductCategoryClassify(f.get("appid"), f.get("sign"),
                f.get("timestamp"), null, f.get("head_imgs"), f.get("req_type"), f.get("seller_nick"), f.get("sysid"), f.get("title"));
        assertOk("productCategoryClassify", resp, resp.getCode(), resp.getMessage());
    }

    /** 站内外商品属性映射。 */
    @Test
    public void productExternalproductmapping() throws Exception {
        Map<String, String> f = form("cat_id", config("FC_WXPRODUCT_CAT_ID"),
                "external_attribute_name", "材质", "external_attribute_value", "陶瓷");
        WxproductProductExternalproductmapping200Response resp = api.wxproductProductExternalproductmapping(f.get("appid"),
                f.get("sign"), f.get("timestamp"), f.get("cat_id"), f.get("external_attribute_name"),
                f.get("external_attribute_value"), null, f.get("seller_nick"), f.get("sysid"));
        assertOk("productExternalproductmapping", resp, resp.getCode(), resp.getMessage());
    }

    /** 发品前校验。 */
    @Test
    public void productCategoryprecheck() throws Exception {
        Map<String, String> f = form("cat_id", config("FC_WXPRODUCT_CAT_ID"));
        WxproductProductCategoryprecheck200Response resp = api.wxproductProductCategoryprecheck(f.get("appid"), f.get("sign"),
                f.get("timestamp"), f.get("cat_id"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productCategoryprecheck", resp, resp.getCode(), resp.getMessage());
        assertNotNull(resp.getData().getAllPass(), "all_pass 为空");
    }

    /** 获取商品上架策略。 */
    @Test
    public void productAuditstrategyGet() throws Exception {
        WxproductProductAuditstrategyGet200Response resp = getAuditStrategy();
        assertOk("productAuditstrategyGet", resp, resp.getCode(), resp.getMessage());
        assertNotNull(resp.getData().getAuditStrategy(), "audit_strategy 为空");
    }

    /** 获取商品提审限额（店铺维度）。 */
    @Test
    public void productGetauditquota() throws Exception {
        Map<String, String> f = form();
        WxproductProductGetauditquota200Response resp = api.wxproductProductGetauditquota(f.get("appid"), f.get("sign"),
                f.get("timestamp"), null, f.get("seller_nick"), f.get("sysid"));
        assertOk("productGetauditquota", resp, resp.getCode(), resp.getMessage());
        assertNotNull(resp.getData().getAuditQuota(), "audit_quota 为空");
    }

    /** 商品属性映射及推荐：用模板商品的标题、图片、属性。 */
    @Test
    public void productExternalproductmappingnew() throws Exception {
        Map<String, Object> tpl = rawProduct(config("FC_WXPRODUCT_PRODUCT_ID"), "edit_product");
        Map<String, String> f = form("cat_id", config("FC_WXPRODUCT_CAT_ID"), "title", (String) tpl.get("title"),
                "head_imgs", RAW_GSON.toJson(tpl.get("head_imgs")),
                "external_attributes", "[{\"key\":\"材质\",\"value\":\"陶瓷\"},{\"key\":\"容量\",\"value\":\"400ml\"}]");
        WxproductProductExternalproductmappingnew200Response resp = api.wxproductProductExternalproductmappingnew(f.get("appid"),
                f.get("sign"), f.get("timestamp"), f.get("title"), f.get("cat_id"), null, f.get("external_attributes"),
                null, f.get("head_imgs"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productExternalproductmappingnew", resp, resp.getCode(), resp.getMessage());
    }

    /** 商品品牌推荐：用模板商品的标题和主图；店铺没有授权品牌时微信返回 10020343，按 skip 处理。 */
    @Test
    public void productProductbrandrecommend() throws Exception {
        Map<String, Object> tpl = rawProduct(config("FC_WXPRODUCT_PRODUCT_ID"), "edit_product");
        Map<String, String> f = form("cat_id", config("FC_WXPRODUCT_CAT_ID"), "title", (String) tpl.get("title"),
                "head_imgs", RAW_GSON.toJson(tpl.get("head_imgs")));
        WxproductProductProductbrandrecommend200Response resp = api.wxproductProductProductbrandrecommend(f.get("appid"),
                f.get("sign"), f.get("timestamp"), f.get("title"), f.get("cat_id"), null, f.get("head_imgs"),
                f.get("seller_nick"), f.get("sysid"));
        System.out.println("productProductbrandrecommend: " + JSON.serialize(resp));
        Assumptions.assumeFalse(Integer.valueOf(10020343).equals(resp.getCode()), "跳过：" + resp.getMessage());
        assertOk("productProductbrandrecommend", resp, resp.getCode(), resp.getMessage());
    }

    /** 获取商品受限场景信息。 */
    @Test
    public void productGetproductrestrictedinfo() throws Exception {
        String ids = config("FC_WXPRODUCT_ONSALE_PRODUCT_ID") + "," + config("FC_WXPRODUCT_PRODUCT_ID");
        Map<String, String> f = form("product_ids", ids);
        WxproductProductGetproductrestrictedinfo200Response resp = api.wxproductProductGetproductrestrictedinfo(f.get("appid"),
                f.get("sign"), f.get("timestamp"), f.get("product_ids"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productGetproductrestrictedinfo", resp, resp.getCode(), resp.getMessage());
    }

    // ---------------------------------------------------------------- 写操作（临时草稿副本）

    /** 添加商品：复制模板商品为草稿（listing=0），用例结束删除。 */
    @Test
    public void productAdd() throws Exception {
        String productId = createDraftCopy("add");
        try {
            assertTrue(!productId.isEmpty(), "product_id 为空");
        } finally {
            deleteQuietly(productId);
        }
    }

    /** 删除商品：先复制一个草稿再删除。 */
    @Test
    public void productDelete() throws Exception {
        String productId = createDraftCopy("delete");
        WxproductProductDelete200Response resp = delete(productId);
        assertOk("productDelete", resp, resp.getCode(), resp.getMessage());
    }

    /** 更新商品：草稿副本改短标题后覆盖写，用例结束删除。 */
    @Test
    public void productUpdate() throws Exception {
        String productId = createDraftCopy("update");
        try {
            Map<String, Object> body = rawProduct(productId, "edit_product");
            stripReadonly(body, false);
            body.put("short_title", "蜂巢联调更新");
            body.put("listing", 0);
            Map<String, String> f = form("product_id", productId, "product", RAW_GSON.toJson(body));
            WxproductProductUpdate200Response resp = api.wxproductProductUpdate(f.get("appid"), f.get("sign"), f.get("timestamp"),
                    f.get("product"), f.get("product_id"), f.get("seller_nick"), f.get("sysid"));
            assertOk("productUpdate", resp, resp.getCode(), resp.getMessage());
        } finally {
            deleteQuietly(productId);
        }
    }

    /** 上架商品：草稿副本提审；随后撤回审核并删除。 */
    @Test
    public void productListing() throws Exception {
        String productId = createDraftCopy("listing");
        try {
            WxproductProductListing200Response resp = listing(productId);
            assertOk("productListing", resp, resp.getCode(), resp.getMessage());
        } finally {
            cancelAuditQuietly(productId);
            deleteQuietly(productId);
        }
    }

    /** 撤回商品审核：草稿副本提审后立即撤回，用例结束删除。 */
    @Test
    public void productAuditCancel() throws Exception {
        String productId = createDraftCopy("auditcancel");
        try {
            WxproductProductListing200Response listed = listing(productId);
            assertOk("productAuditCancel.listing", listed, listed.getCode(), listed.getMessage());
            WxproductProductAuditCancel200Response resp = cancelAudit(productId);
            assertOk("productAuditCancel", resp, resp.getCode(), resp.getMessage());
        } finally {
            deleteQuietly(productId);
        }
    }

    /** 下架商品：会真实下架在售商品，须显式配置 FC_WXPRODUCT_DELISTING_PRODUCT_ID。 */
    @Test
    public void productDelisting() throws Exception {
        Map<String, String> f = form("product_id", config("FC_WXPRODUCT_DELISTING_PRODUCT_ID"));
        WxproductProductDelisting200Response resp = api.wxproductProductDelisting(f.get("appid"), f.get("sign"),
                f.get("timestamp"), f.get("product_id"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productDelisting", resp, resp.getCode(), resp.getMessage());
    }

    /** 免审更新商品：在售商品按当前 spu_code / sku_code 原值回写，不改变商品内容。 */
    @Test
    public void productAuditfree() throws Exception {
        String productId = config("FC_WXPRODUCT_ONSALE_PRODUCT_ID");
        Map<String, Object> online = rawProduct(productId, "product");
        Map<String, Object> body = new LinkedHashMap<String, Object>();
        body.put("spu_code", online.get("spu_code"));
        List<?> skus = (List<?>) online.get("skus");
        Map<String, Object> firstSku = new LinkedHashMap<String, Object>();
        Map<?, ?> sku = (Map<?, ?>) skus.get(0);
        firstSku.put("sku_id", sku.get("sku_id"));
        firstSku.put("sku_code", sku.get("sku_code"));
        body.put("skus", Collections.singletonList(firstSku));
        Map<String, String> f = form("product_id", productId, "product", RAW_GSON.toJson(body));
        WxproductProductAuditfree200Response resp = api.wxproductProductAuditfree(f.get("appid"), f.get("sign"),
                f.get("timestamp"), f.get("product"), f.get("product_id"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productAuditfree", resp, resp.getCode(), resp.getMessage());
    }

    /** 设置商品上架策略：读出当前策略后原值写回。 */
    @Test
    public void productAuditstrategySet() throws Exception {
        WxproductProductAuditstrategyGet200Response current = getAuditStrategy();
        assertOk("productAuditstrategySet.get", current, current.getCode(), current.getMessage());
        WxproductProductAuditstrategyGet200ResponseDataAuditStrategy s = current.getData().getAuditStrategy();
        Map<String, String> f = form("hide_err_field_flag", String.valueOf(s.getHideErrFieldFlag()),
                "hit_duplicated_flag", String.valueOf(s.getHitDuplicatedFlag()),
                "hit_low_risk_rule_flag", String.valueOf(s.getHitLowRiskRuleFlag()));
        WxproductProductAuditstrategySet200Response resp = api.wxproductProductAuditstrategySet(f.get("appid"), f.get("sign"),
                f.get("timestamp"), f.get("hide_err_field_flag"), f.get("hit_duplicated_flag"),
                f.get("hit_low_risk_rule_flag"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productAuditstrategySet", resp, resp.getCode(), resp.getMessage());
    }

    /** 商品立即开售：须配置处于待开售状态的商品及其定时开售任务 ID。 */
    @Test
    public void productBegintimingsale() throws Exception {
        Map<String, String> f = form("product_id", config("FC_WXPRODUCT_TIMING_PRODUCT_ID"),
                "task_id", config("FC_WXPRODUCT_TIMING_TASK_ID"));
        WxproductProductBegintimingsale200Response resp = api.wxproductProductBegintimingsale(f.get("appid"), f.get("sign"),
                f.get("timestamp"), f.get("product_id"), f.get("seller_nick"), f.get("sysid"), f.get("task_id"));
        assertOk("productBegintimingsale", resp, resp.getCode(), resp.getMessage());
    }

    /** 取消商品开售：须配置处于待开售状态的商品。 */
    @Test
    public void productCanceltimingsale() throws Exception {
        Map<String, String> f = form("product_id", config("FC_WXPRODUCT_TIMING_PRODUCT_ID"));
        WxproductProductCanceltimingsale200Response resp = api.wxproductProductCanceltimingsale(f.get("appid"), f.get("sign"),
                f.get("timestamp"), f.get("product_id"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productCanceltimingsale", resp, resp.getCode(), resp.getMessage());
    }

    /** 新增第三方货源信息：会向微信登记货源主体，须显式配置请求体 JSON（FC_WXPRODUCT_THIRD_PARTY_SOURCE）。 */
    @Test
    public void productAddproductthirdpartysource() throws Exception {
        Map<String, String> f = form("source", config("FC_WXPRODUCT_THIRD_PARTY_SOURCE"));
        WxproductProductAddproductthirdpartysource200Response resp = api.wxproductProductAddproductthirdpartysource(f.get("appid"),
                f.get("sign"), f.get("timestamp"), f.get("source"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productAddproductthirdpartysource", resp, resp.getCode(), resp.getMessage());
    }

    // ---------------------------------------------------------------- helpers

    private WxproductProductAuditstrategyGet200Response getAuditStrategy() throws Exception {
        Map<String, String> f = form();
        return api.wxproductProductAuditstrategyGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("seller_nick"), f.get("sysid"));
    }

    /** 读取商品原始 JSON（整数不转 Double），section 为 product 或 edit_product。 */
    @SuppressWarnings("unchecked")
    private Map<String, Object> rawProduct(String productId, String section) throws Exception {
        Map<String, String> f = form("product_id", productId, "data_type", "3");
        okhttp3.Call call = api.wxproductProductGetCall(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("data_type"), f.get("product_id"), f.get("seller_nick"), f.get("sysid"), null);
        try (okhttp3.Response r = call.execute()) {
            String body = r.body().string();
            Map<String, Object> resp = RAW_GSON.fromJson(body, MAP_TYPE);
            assertEquals(0L, ((Number) resp.get("code")).longValue(), "获取商品失败: " + body);
            Map<String, Object> data = (Map<String, Object>) resp.get("data");
            Map<String, Object> product = (Map<String, Object>) data.get(section);
            assertNotNull(product, "商品 " + productId + " 没有 " + section);
            return product;
        }
    }

    /** 去掉只读字段；新增时连 SKU 的 sku_id/status 一起去掉。 */
    @SuppressWarnings("unchecked")
    private static void stripReadonly(Map<String, Object> body, boolean forAdd) {
        for (String k : READONLY_FIELDS) {
            if (!forAdd && "product_id".equals(k)) {
                continue;
            }
            body.remove(k);
        }
        Object videos = body.get("head_videos");
        if (videos instanceof List && ((List<?>) videos).isEmpty()) {
            body.remove("head_videos");
        }
        Object skus = body.get("skus");
        if (skus instanceof List) {
            for (Object sku : (List<?>) skus) {
                Map<String, Object> m = (Map<String, Object>) sku;
                m.remove("status");
                if (forAdd) {
                    m.remove("sku_id");
                }
            }
        }
    }

    /** 复制模板商品的草稿为新草稿（不提审），返回新商品 ID。 */
    private String createDraftCopy(String tag) throws Exception {
        Map<String, Object> body = rawProduct(config("FC_WXPRODUCT_PRODUCT_ID"), "edit_product");
        stripReadonly(body, true);
        body.put("out_product_id", "fc-test-" + tag + "-" + System.currentTimeMillis());
        body.put("listing", 0);
        Map<String, String> f = form("product", RAW_GSON.toJson(body));
        WxproductProductAdd200Response resp = api.wxproductProductAdd(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("product"), f.get("seller_nick"), f.get("sysid"));
        assertOk("productAdd(" + tag + ")", resp, resp.getCode(), resp.getMessage());
        assertNotNull(resp.getData().getProductId(), "product_id 为空");
        return String.valueOf(resp.getData().getProductId());
    }

    private WxproductProductListing200Response listing(String productId) throws Exception {
        Map<String, String> f = form("product_id", productId);
        return api.wxproductProductListing(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("product_id"), f.get("seller_nick"), f.get("sysid"));
    }

    private WxproductProductAuditCancel200Response cancelAudit(String productId) throws Exception {
        Map<String, String> f = form("product_id", productId);
        return api.wxproductProductAuditCancel(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("product_id"), f.get("seller_nick"), f.get("sysid"));
    }

    private WxproductProductDelete200Response delete(String productId) throws Exception {
        Map<String, String> f = form("product_id", productId);
        return api.wxproductProductDelete(f.get("appid"), f.get("sign"), f.get("timestamp"),
                f.get("product_id"), f.get("seller_nick"), f.get("sysid"));
    }

    private void cancelAuditQuietly(String productId) {
        try {
            System.out.println("cleanup auditCancel " + productId + ": " + JSON.serialize(cancelAudit(productId)));
        } catch (Exception e) {
            System.out.println("cleanup auditCancel " + productId + " failed: " + e.getMessage());
        }
    }

    private void deleteQuietly(String productId) {
        try {
            System.out.println("cleanup delete " + productId + ": " + JSON.serialize(delete(productId)));
        } catch (Exception e) {
            System.out.println("cleanup delete " + productId + " failed: " + e.getMessage());
        }
    }
}
