package com.fw199.open.examples.pdd;

import com.fw199.open.kernel.Signer;
import com.fw199.open.examples.ExampleConfig;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.JSON;
import com.fw199.openapi.model.*;
import com.fw199.openapi.pdd.goods.PddGoodsApi;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 拼多多 · 商品相关联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_SYSID}：应用 ID（接口入参 sysid），默认 {@code 301}</li>
 *   <li>{@code FC_PDD_SELLER_NICK}：拼多多账号（非店铺名）</li>
 *   <li>{@code FC_PDD_GOODS_ID} / {@code FC_PDD_SKU_ID}：测试商品及其 sku。上下架、改库存、素材创建会作用于它，
 *       未配置时这些写接口跳过；只读接口未配置时从商品列表自动取</li>
 *   <li>{@code FC_PDD_CAT_ID}：叶子类目（规格、发布规则、属性值搜索用），默认 {@code 8464}</li>
 *   <li>{@code FC_PDD_FILE_ID} / {@code FC_PDD_FILE_URL}：图片空间图片（素材创建用），未配置时先上传一张白底图</li>
 * </ul>
 * 新增/编辑/删除用无效数据，只校验链路打到拼多多（业务失败），不会真实改动商品。
 */
public class GoodsExamples {

    private static final class Shop {
        String appId;
        String appSecret;
        String sellerNick;
        String sysid;
        PddGoodsApi api;
    }

    private static Shop shop() {
        Shop s = new Shop();
        s.appId = ExampleConfig.value("FC_APP_ID", "");
        s.appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(s.appId.isEmpty() || s.appSecret.isEmpty(), "跳过：未配置 FC_APP_ID / FC_APP_SECRET");
        s.sellerNick = ExampleConfig.value("FC_PDD_SELLER_NICK", "");
        Assumptions.assumeFalse(s.sellerNick.isEmpty(), "跳过：未配置 FC_PDD_SELLER_NICK");
        s.sysid = ExampleConfig.value("FC_SYSID", "301");
        ApiClient client = new ApiClient();
        client.setBasePath(ExampleConfig.gateway());
        s.api = new PddGoodsApi(client);
        return s;
    }

    /** 公共参数 + 业务参数（kv 成对）签名；null 值不传。 */
    private static Map<String, String> signed(Shop s, String... kv) {
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", s.appId);
        form.put("timestamp", Long.toString(System.currentTimeMillis() / 1000L));
        form.put("seller_nick", s.sellerNick);
        form.put("sysid", s.sysid);
        for (int i = 0; i + 1 < kv.length; i += 2) {
            if (kv[i + 1] != null) {
                form.put(kv[i], kv[i + 1]);
            }
        }
        form.put("sign", Signer.sign(form, s.appSecret));
        return form;
    }

    private static void assertOk(String name, Integer code, String message, String traceId, Object resp) {
        System.out.println(name + ": " + JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), code, name + " message=" + message + " trace_id=" + traceId);
    }

    /** 预期业务失败（无效数据），但已打到拼多多并返回业务错误信息。 */
    private static void assertBizRejected(String name, Integer code, String message, String traceId, Object resp) {
        System.out.println(name + ": " + JSON.serialize(resp));
        assertNotEquals(Integer.valueOf(0), code, name + " 预期业务失败");
        assertTrue(message != null && !message.trim().isEmpty(), name + " 无业务错误信息");
        assertTrue(traceId != null && !traceId.isEmpty(), name + " 缺少蜂巢 trace_id");
    }

    private static String catId() {
        return ExampleConfig.value("FC_PDD_CAT_ID", "8464");
    }

    /** 写接口用的测试商品，未配置则跳过，避免误改真实商品。 */
    private static String testGoodsId() {
        String goodsId = ExampleConfig.value("FC_PDD_GOODS_ID", "");
        Assumptions.assumeFalse(goodsId.isEmpty(), "跳过：未配置测试商品 FC_PDD_GOODS_ID");
        return goodsId;
    }

    /** 在售商品列表第一条（只读接口用）。 */
    private static PddGoodsListGet200ResponseDataGoodsListInner firstOnsaleGoods(Shop s) throws Exception {
        Map<String, String> f = signed(s, "is_onsale", "1", "page", "1", "page_size", "1");
        // 参数顺序：appid, sign, timestamp, costTemplateId, goodsName, isOnsale, outerGoodsId, page, pageSize, sellerNick, sysid
        PddGoodsListGet200Response list = s.api.pddGoodsListGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                null, null, "1", null, "1", "1", s.sellerNick, s.sysid);
        assertEquals(Integer.valueOf(0), list.getCode(), list.getMessage());
        Assumptions.assumeFalse(list.getData().getGoodsList().isEmpty(), "跳过：店铺无在售商品");
        return list.getData().getGoodsList().get(0);
    }

    private static BufferedImage solidImage(int size, Color color) {
        BufferedImage img = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g = img.createGraphics();
        g.setColor(color);
        g.fillRect(0, 0, size, size);
        g.dispose();
        return img;
    }

    private static File createTestPng(Color color) throws Exception {
        File file = File.createTempFile("fc_pdd_upload_", ".png");
        file.deleteOnExit();
        ImageIO.write(solidImage(800, color), "png", file);
        return file;
    }

    // ======================== 商品查询 ========================

    /** 商品列表。文档：<a href="https://docs.fw199.com/open-platform/pdd-goods-list-get/">商品列表</a> */
    @Test
    public void goodsListGet() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s, "page", "1", "page_size", "10");
        PddGoodsListGet200Response resp = s.api.pddGoodsListGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                null, null, null, null, "1", "10", s.sellerNick, s.sysid);
        assertOk("goodsListGet", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertNotNull(resp.getData().getGoodsList());
    }

    /**
     * 商品明细。文档：<a href="https://docs.fw199.com/open-platform/pdd-goods-detail-get/">商品明细</a>
     * <p>
     * 未配置 {@code FC_PDD_GOODS_ID} 时取在售商品列表第一条。
     */
    @Test
    public void goodsDetailGet() throws Exception {
        Shop s = shop();
        String goodsId = ExampleConfig.value("FC_PDD_GOODS_ID", "");
        if (goodsId.isEmpty()) {
            goodsId = String.valueOf(firstOnsaleGoods(s).getGoodsId());
        }
        Map<String, String> f = signed(s, "goods_id", goodsId);
        // 参数顺序：appid, sign, timestamp, goodsId, sellerNick, sysid
        PddGoodsDetailGet200Response resp = s.api.pddGoodsDetailGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                goodsId, s.sellerNick, s.sysid);
        assertOk("goodsDetailGet", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertEquals(Long.valueOf(goodsId), resp.getData().getGoodsId());
    }

    /** 获取商品 sku 信息：拼多多只支持在售商品，取在售商品列表第一个 sku。 */
    @Test
    public void goodsSkusGet() throws Exception {
        Shop s = shop();
        PddGoodsListGet200ResponseDataGoodsListInner goods = firstOnsaleGoods(s);
        String goodsId = String.valueOf(goods.getGoodsId());
        String skuId = String.valueOf(goods.getSkuList().get(0).getSkuId());

        Map<String, String> f = signed(s, "goods_id", goodsId, "sku_id", skuId);
        // 参数顺序：appid, sign, timestamp, goodsId, sellerNick, skuId, sysid
        PddGoodsSkusGet200Response resp = s.api.pddGoodsSkusGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                goodsId, s.sellerNick, skuId, s.sysid);
        assertOk("goodsSkusGet", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertEquals(Long.valueOf(skuId), resp.getData().getSkuId());
    }

    /** 草稿列表（审核通过）。 */
    @Test
    public void goodsCommitListGet() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s, "check_status", "2", "page", "1", "page_size", "5");
        // 参数顺序：appid, sign, timestamp, page, checkStatus, goodsId, pageSize, sellerNick, sysid
        PddGoodsCommitListGet200Response resp = s.api.pddGoodsCommitListGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                "1", "2", null, "5", s.sellerNick, s.sysid);
        assertOk("goodsCommitListGet", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertNotNull(resp.getData().getList());
    }

    /** 获取商品提交的商品详情：取草稿列表第一条。 */
    @Test
    public void goodsCommitDetailGet() throws Exception {
        Shop s = shop();
        Map<String, String> lf = signed(s, "check_status", "2", "page", "1", "page_size", "1");
        PddGoodsCommitListGet200Response list = s.api.pddGoodsCommitListGet(lf.get("appid"), lf.get("sign"), lf.get("timestamp"),
                "1", "2", null, "1", s.sellerNick, s.sysid);
        assertEquals(Integer.valueOf(0), list.getCode(), list.getMessage());
        Assumptions.assumeFalse(list.getData().getList() == null || list.getData().getList().isEmpty(), "跳过：无审核通过的草稿");
        String commitId = String.valueOf(list.getData().getList().get(0).getCommitId());
        String goodsId = String.valueOf(list.getData().getList().get(0).getGoodsId());

        Map<String, String> f = signed(s, "goods_commit_id", commitId, "goods_id", goodsId);
        PddGoodsCommitDetailGet200Response resp = s.api.pddGoodsCommitDetailGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                commitId, goodsId, s.sellerNick, s.sysid);
        assertOk("goodsCommitDetailGet", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertEquals(Long.valueOf(commitId), resp.getData().getGoodsCommitId());
    }

    // ======================== 商品发布 / 编辑 / 删除（无效数据，只验链路） ========================

    /** 商品新增：故意缺字段，只校验链路打到拼多多（不会真实发布）。 */
    @Test
    public void goodsAdd() throws Exception {
        Shop s = shop();
        String requestData = "{\"goods_name\":\"蜂巢链路测试不要拍\",\"cat_id\":" + catId() + "}";
        Map<String, String> f = signed(s, "request_data", requestData);
        PddGoodsAdd200Response resp = s.api.pddGoodsAdd(f.get("appid"), f.get("sign"), f.get("timestamp"),
                requestData, s.sellerNick, s.sysid);
        assertBizRejected("goodsAdd", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
    }

    /** 商品编辑：商品 ID 不存在，只校验链路打到拼多多。 */
    @Test
    public void goodsUpdate() throws Exception {
        Shop s = shop();
        String requestData = "{\"goods_id\":1,\"goods_name\":\"蜂巢链路测试\"}";
        Map<String, String> f = signed(s, "request_data", requestData);
        PddGoodsUpdate200Response resp = s.api.pddGoodsUpdate(f.get("appid"), f.get("sign"), f.get("timestamp"),
                requestData, s.sellerNick, s.sysid);
        assertBizRejected("goodsUpdate", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
    }

    /** 商品删除：商品 ID 不存在，只校验链路打到拼多多。 */
    @Test
    public void goodsDelete() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s, "goods_ids", "1");
        PddGoodsDelete200Response resp = s.api.pddGoodsDelete(f.get("appid"), f.get("sign"), f.get("timestamp"),
                "1", s.sellerNick, s.sysid);
        assertBizRejected("goodsDelete", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
    }

    // ======================== 类目 / 规格 / 属性 ========================

    /** 商品标准类目。 */
    @Test
    public void goodsCatsGet() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s, "parent_cat_id", "0");
        PddGoodsCatsGet200Response resp = s.api.pddGoodsCatsGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                "0", s.sellerNick, s.sysid);
        System.out.println("goodsCatsGet size=" + (resp.getData() == null ? 0 : resp.getData().getGoodsCatsList().size()));
        assertEquals(Integer.valueOf(0), resp.getCode(), resp.getMessage());
        assertTrue(resp.getData().getGoodsCatsList().size() > 0);
    }

    /** 当前授权商家可发布类目。 */
    @Test
    public void goodsAuthCatsGet() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s, "parent_cat_id", "0");
        PddGoodsAuthCatsGet200Response resp = s.api.pddGoodsAuthCatsGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                "0", s.sellerNick, s.sysid);
        System.out.println("goodsAuthCatsGet size=" + (resp.getData() == null ? 0 : resp.getData().getGoodsCatsList().size()));
        assertEquals(Integer.valueOf(0), resp.getCode(), resp.getMessage());
        assertTrue(resp.getData().getGoodsCatsList().size() > 0);
    }

    /** 类目预测批量。 */
    @Test
    public void goodsOuterCatMappingBatchGet() throws Exception {
        Shop s = shop();
        String requestData = "[{\"object_id\":100,\"outer_cat_id\":0,\"outer_cat_name\":\"\",\"outer_goods_name\":\"纯棉短袖T恤女夏季宽松\"},"
                + "{\"object_id\":101,\"outer_cat_id\":0,\"outer_cat_name\":\"\",\"outer_goods_name\":\"巴西松子500g罐装\"}]";
        Map<String, String> f = signed(s, "request_data", requestData);
        PddGoodsOuterCatMappingBatchGet200Response resp = s.api.pddGoodsOuterCatMappingBatchGet(f.get("appid"), f.get("sign"),
                f.get("timestamp"), requestData, s.sellerNick, s.sysid);
        assertOk("goodsOuterCatMappingBatchGet", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertEquals(2, resp.getData().size());
        assertEquals(Long.valueOf(0), resp.getData().get(0).getCode(), resp.getData().get(0).getMessage());
    }

    /** 类目商品发布规则。 */
    @Test
    public void goodsCatRuleGet() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s, "cat_id", catId(), "goods_id", "0");
        PddGoodsCatRuleGet200Response resp = s.api.pddGoodsCatRuleGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                catId(), "0", s.sellerNick, s.sysid);
        System.out.println("goodsCatRuleGet request_id=" + (resp.getData() == null ? "" : resp.getData().getRequestId()));
        assertEquals(Integer.valueOf(0), resp.getCode(), resp.getMessage());
        assertNotNull(resp.getData().getGoodsPropertiesRule());
    }

    /** 商品属性类目（规格）。 */
    @Test
    public void goodsSpecGet() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s, "cat_id", catId());
        PddGoodsSpecGet200Response resp = s.api.pddGoodsSpecGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                catId(), s.sellerNick, s.sysid);
        assertOk("goodsSpecGet", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertTrue(resp.getData().getGoodsSpecList().size() > 0);
    }

    /** 生成商家自定义规格（同名规格重复调用返回同一 spec_id）。 */
    @Test
    public void goodsSpecIdGet() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s, "parent_spec_id", "1216", "spec_name", "蜂巢测试规格A");
        // 参数顺序：appid, sign, timestamp, parentSpecId, sellerNick, specName, sysid
        PddGoodsSpecIdGet200Response resp = s.api.pddGoodsSpecIdGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                "1216", s.sellerNick, "蜂巢测试规格A", s.sysid);
        assertOk("goodsSpecIdGet", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertNotNull(resp.getData().getSpecId());
    }

    /** 模板属性值搜索。 */
    @Test
    public void goodsTemplatePropertyValueSearch() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s, "cat_id", catId(), "value", "无品牌", "ref_pid", "310");
        // 参数顺序：appid, sign, timestamp, value, catId, pageNum, pageSize, parentVid, refPid, sellerNick, sysid, templatePid
        PddGoodsTemplatePropertyValueSearch200Response resp = s.api.pddGoodsTemplatePropertyValueSearch(f.get("appid"),
                f.get("sign"), f.get("timestamp"), "无品牌", catId(), null, null, null, "310", s.sellerNick, s.sysid, null);
        assertOk("goodsTemplatePropertyValueSearch", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertNotNull(resp.getData().getList());
    }

    /** 商品地区/国家。 */
    @Test
    public void goodsCountryGet() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s);
        PddGoodsCountryGet200Response resp = s.api.pddGoodsCountryGet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                s.sellerNick, s.sysid);
        System.out.println("goodsCountryGet size=" + (resp.getData() == null ? 0 : resp.getData().getCountryList().size()));
        assertEquals(Integer.valueOf(0), resp.getCode(), resp.getMessage());
        assertTrue(resp.getData().getCountryList().size() > 0);
    }

    // ======================== 运费模版 ========================

    /** 商品运费模版列表。 */
    @Test
    public void goodsLogisticsTemplateGet() throws Exception {
        Shop s = shop();
        Map<String, String> f = signed(s, "page", "1", "page_size", "20");
        PddGoodsLogisticsTemplateGet200Response resp = s.api.pddGoodsLogisticsTemplateGet(f.get("appid"), f.get("sign"),
                f.get("timestamp"), "1", "20", s.sellerNick, s.sysid);
        assertOk("goodsLogisticsTemplateGet", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertNotNull(resp.getData().getLogisticsTemplateList());
    }

    /** 按 ID 获取运费模版：取运费模版列表第一条。 */
    @Test
    public void oneExpressCostTemplate() throws Exception {
        Shop s = shop();
        Map<String, String> lf = signed(s, "page", "1", "page_size", "1");
        PddGoodsLogisticsTemplateGet200Response list = s.api.pddGoodsLogisticsTemplateGet(lf.get("appid"), lf.get("sign"),
                lf.get("timestamp"), "1", "1", s.sellerNick, s.sysid);
        assertEquals(Integer.valueOf(0), list.getCode(), list.getMessage());
        Assumptions.assumeFalse(list.getData().getLogisticsTemplateList().isEmpty(), "跳过：店铺无运费模版");
        String templateId = String.valueOf(list.getData().getLogisticsTemplateList().get(0).getTemplateId());

        Map<String, String> f = signed(s, "cost_template_id", templateId);
        PddOneExpressCostTemplate200Response resp = s.api.pddOneExpressCostTemplate(f.get("appid"), f.get("sign"),
                f.get("timestamp"), templateId, s.sellerNick, s.sysid);
        assertOk("oneExpressCostTemplate", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertEquals(Long.valueOf(templateId), resp.getData().getTemplateId());
    }

    // ======================== 上下架 / 库存（作用于测试商品） ========================

    /** 商品上架状态设置：把测试商品 {@code FC_PDD_GOODS_ID} 设为下架。 */
    @Test
    public void goodsSaleStatusSet() throws Exception {
        Shop s = shop();
        String goodsId = testGoodsId();
        Map<String, String> f = signed(s, "goods_id", goodsId, "is_onsale", "0");
        PddGoodsSaleStatusSet200Response resp = s.api.pddGoodsSaleStatusSet(f.get("appid"), f.get("sign"), f.get("timestamp"),
                goodsId, "0", s.sellerNick, s.sysid);
        assertOk("goodsSaleStatusSet", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertTrue(resp.getData().getIsSuccess());
    }

    /**
     * 修改库存：从商品明细读测试商品 sku 当前库存，再全量写回同一值。
     * 未配置 {@code FC_PDD_SKU_ID} 时取该商品第一个 sku。
     */
    @Test
    public void goodsQuantityUpdate() throws Exception {
        Shop s = shop();
        String goodsId = testGoodsId();
        String skuId = ExampleConfig.value("FC_PDD_SKU_ID", "");
        Map<String, String> df = signed(s, "goods_id", goodsId);
        PddGoodsDetailGet200Response detail = s.api.pddGoodsDetailGet(df.get("appid"), df.get("sign"), df.get("timestamp"),
                goodsId, s.sellerNick, s.sysid);
        assertEquals(Integer.valueOf(0), detail.getCode(), detail.getMessage());
        String quantity = null;
        for (PddGoodsDetailGet200ResponseDataSkuListInner sku : detail.getData().getSkuList()) {
            if (skuId.isEmpty() || String.valueOf(sku.getSkuId()).equals(skuId)) {
                skuId = String.valueOf(sku.getSkuId());
                quantity = String.valueOf(sku.getQuantity());
                break;
            }
        }
        Assumptions.assumeFalse(quantity == null, "跳过：测试商品下无 sku " + skuId);

        Map<String, String> f = signed(s, "goods_id", goodsId, "sku_id", skuId, "quantity", quantity, "update_type", "1");
        // 参数顺序：appid, sign, timestamp, quantity, goodsId, outerId, sellerNick, skuId, sysid, updateType
        PddGoodsQuantityUpdate200Response resp = s.api.pddGoodsQuantityUpdate(f.get("appid"), f.get("sign"), f.get("timestamp"),
                quantity, goodsId, null, s.sellerNick, skuId, s.sysid, "1");
        assertOk("goodsQuantityUpdate", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertTrue(resp.getData().getIsSuccess());
    }

    // ======================== 图片 / 素材 ========================

    /** 商品图片上传：传纯 base64 即可。 */
    @Test
    public void goodsImageUpload() throws Exception {
        Shop s = shop();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(solidImage(500, Color.WHITE), "png", out);
        String image = Base64.getEncoder().encodeToString(out.toByteArray());

        Map<String, String> f = signed(s, "image", image);
        // 参数顺序：appid, sign, timestamp, image, carousel, sellerNick, sysid
        PddGoodsImageUpload200Response resp = s.api.pddGoodsImageUpload(f.get("appid"), f.get("sign"), f.get("timestamp"),
                image, null, s.sellerNick, s.sysid);
        assertOk("goodsImageUpload", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertNotNull(resp.getData().getImageUrl());
    }

    /**
     * 图片上传到图片空间（上传本地文件）。文档：
     * <a href="https://docs.fw199.com/open-platform/pdd-goods-filespace-image-upload/">图片上传到图片空间</a>
     * <p>
     * multipart/form-data；签名只算文本字段，文件 {@code file} 不参与签名。会真实写入店铺图片空间。
     * 可选 {@code FC_PDD_UPLOAD_FILE} 指定本地图片，未配置时生成一张 800x800 PNG。
     */
    @Test
    public void fileSpaceImageUploadByFile() throws Exception {
        Shop s = shop();
        String filePath = ExampleConfig.value("FC_PDD_UPLOAD_FILE", "");
        File file = filePath.isEmpty() ? createTestPng(new Color(30, 144, 255)) : new File(filePath);
        PddGoodsFileSpaceImageUpload200ResponseData data = uploadToFileSpace(s, file, null);
        System.out.println("fileSpaceImageUploadByFile ok: file_id=" + data.getFileId() + " url=" + data.getUrl());
    }

    /**
     * 图片上传到图片空间（通过 img_url 上传）。img_url 参与签名。会真实写入店铺图片空间。
     * 可选 {@code FC_PDD_UPLOAD_IMG_URL} 指定图片地址。
     */
    @Test
    public void fileSpaceImageUploadByUrl() throws Exception {
        Shop s = shop();
        String imgUrl = ExampleConfig.value("FC_PDD_UPLOAD_IMG_URL",
                "https://cbu01.alicdn.com/img/ibank/O1CN0177fW3T1J4b843MbF0_!!3482710975-0-cib.jpg");
        PddGoodsFileSpaceImageUpload200ResponseData data = uploadToFileSpace(s, null, imgUrl);
        System.out.println("fileSpaceImageUploadByUrl ok: file_id=" + data.getFileId() + " url=" + data.getUrl());
    }

    private static PddGoodsFileSpaceImageUpload200ResponseData uploadToFileSpace(Shop s, File file, String imgUrl)
            throws Exception {
        Map<String, String> f = signed(s, "img_url", imgUrl);
        // 参数顺序：appid, sign, timestamp, file, imgUrl, sellerNick, sysid
        PddGoodsFileSpaceImageUpload200Response resp = s.api.pddGoodsFileSpaceImageUpload(f.get("appid"), f.get("sign"),
                f.get("timestamp"), file, imgUrl, s.sellerNick, s.sysid);
        assertOk("fileSpaceImageUpload", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        PddGoodsFileSpaceImageUpload200ResponseData data = resp.getData();
        assertNotNull(data.getFileId());
        assertNotNull(data.getUrl());
        return data;
    }

    /**
     * 商品素材创建：给测试商品 {@code FC_PDD_GOODS_ID} 创建白底图素材。
     * 图片取 {@code FC_PDD_FILE_ID} / {@code FC_PDD_FILE_URL}，未配置时先上传一张白底图到图片空间。
     */
    @Test
    public void goodsMaterialCreate() throws Exception {
        Shop s = shop();
        String goodsId = testGoodsId();
        String fileId = ExampleConfig.value("FC_PDD_FILE_ID", "");
        String content = ExampleConfig.value("FC_PDD_FILE_URL", "");
        if (fileId.isEmpty() || content.isEmpty()) {
            PddGoodsFileSpaceImageUpload200ResponseData img = uploadToFileSpace(s, createTestPng(Color.WHITE), null);
            fileId = String.valueOf(img.getFileId());
            content = img.getUrl();
        }
        Map<String, String> f = signed(s, "goods_id", goodsId, "file_id", fileId, "content", content, "material_type", "1");
        // 参数顺序：appid, sign, timestamp, content, fileId, goodsId, materialType, sellerNick, sysid
        PddGoodsMaterialCreate200Response resp = s.api.pddGoodsMaterialCreate(f.get("appid"), f.get("sign"), f.get("timestamp"),
                content, fileId, goodsId, "1", s.sellerNick, s.sysid);
        assertOk("goodsMaterialCreate", resp.getCode(), resp.getMessage(), resp.getTraceId(), resp);
        assertTrue(resp.getData().getSuccess());
    }
}
