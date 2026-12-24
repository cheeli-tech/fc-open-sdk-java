package com.fw199.open.examples.doudian;

import com.fw199.open.examples.ExampleConfig;
import com.fw199.open.kernel.OpenApiClients;
import com.fw199.open.kernel.Signer;
import com.fw199.openapi.ApiClient;
import com.fw199.openapi.JSON;
import com.fw199.openapi.doudian.material.DdMaterialApi;
import com.fw199.openapi.model.DdMaterialBatchUploadImageSync200Response;
import com.fw199.openapi.model.DdMaterialBatchUploadImageSync200ResponseData;
import com.fw199.openapi.model.DdMaterialBatchUploadImageSync200ResponseDataSuccessMapValue;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 抖店 · 素材中心联调（IDE 可单独运行每个 {@code @Test}）。
 * <p>
 * 配置 {@code local.properties}：
 * <ul>
 *   <li>{@code FC_APP_ID} / {@code FC_APP_SECRET}</li>
 *   <li>{@code FC_DOUDIAN_SELLER_NICK}：抖店账号（可回退 {@code FC_SELLER_NICK}）</li>
 *   <li>{@code FC_DOUDIAN_SYSID}：默认 {@code 207}</li>
 *   <li>{@code FC_DOUDIAN_MATERIAL_IMAGE_URL}：待上传的公网图片地址；会写入店铺素材中心，未配置则跳过</li>
 *   <li>{@code FC_DOUDIAN_MATERIAL_FOLDER_ID}：目标文件夹 ID，默认 {@code 0}（根目录）</li>
 * </ul>
 */
public class MaterialExamples {

    /**
     * 批量上传图片到素材中心。官方：
     * <a href="https://op.jinritemai.com/docs/api-docs/69/1616">/material/batchUploadImageSync</a>
     * 蜂巢文档：
     * <a href="https://docs.fw199.com/open-platform/h7b-1fkbdpjlodk8v/">批量上传图片到素材中心</a>
     */
    @Test
    public void materialBatchUploadImageSync() throws Exception {
        String appId = ExampleConfig.value("FC_APP_ID", "");
        String appSecret = ExampleConfig.value("FC_APP_SECRET", "");
        Assumptions.assumeFalse(appId.isEmpty() || appSecret.isEmpty(),
                "跳过：未配置 FC_APP_ID / FC_APP_SECRET");

        String sellerNick = ExampleConfig.value("FC_DOUDIAN_SELLER_NICK",
                ExampleConfig.value("FC_SELLER_NICK", ""));
        Assumptions.assumeFalse(sellerNick.isEmpty(),
                "跳过：未配置 FC_DOUDIAN_SELLER_NICK / FC_SELLER_NICK");

        String imageUrl = ExampleConfig.value("FC_DOUDIAN_MATERIAL_IMAGE_URL", "");
        Assumptions.assumeFalse(imageUrl.isEmpty(),
                "跳过：未配置 FC_DOUDIAN_MATERIAL_IMAGE_URL（会写入店铺素材中心）");

        String sysid = ExampleConfig.value("FC_DOUDIAN_SYSID", "207");
        String folderId = ExampleConfig.value("FC_DOUDIAN_MATERIAL_FOLDER_ID", "0");
        String requestId = "fc-example-" + System.currentTimeMillis();
        String materials = "[{\"request_id\":\"" + requestId + "\",\"folder_id\":\"" + folderId + "\","
                + "\"name\":\"fc_example.jpg\",\"url\":\"" + imageUrl + "\",\"material_type\":\"photo\"}]";
        String needDistinct = "true";
        String timestamp = Long.toString(System.currentTimeMillis() / 1000L);

        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("appid", appId);
        form.put("timestamp", timestamp);
        form.put("seller_nick", sellerNick);
        form.put("sysid", sysid);
        form.put("materials", materials);
        form.put("need_distinct", needDistinct);
        form.put("sign", Signer.sign(form, appSecret));

        ApiClient client = OpenApiClients.create(ExampleConfig.gateway());
        DdMaterialApi api = new DdMaterialApi(client);

        // 参数顺序：appid, sign, timestamp, materials, sysid, needDistinct, sellerNick
        DdMaterialBatchUploadImageSync200Response resp = api.ddMaterialBatchUploadImageSync(
                form.get("appid"),
                form.get("sign"),
                form.get("timestamp"),
                materials,
                sysid,
                needDistinct,
                sellerNick);

        assertNotNull(resp);
        System.out.println(JSON.serialize(resp));
        assertEquals(Integer.valueOf(0), resp.getCode(),
                "message=" + resp.getMessage() + " trace_id=" + resp.getTraceId());
        assertNotNull(resp.getTraceId(), "trace_id 为空");
        DdMaterialBatchUploadImageSync200ResponseData data = resp.getData();
        assertNotNull(data, "data 为空，请检查权限 dd_material_batchupload_imagesync");
        assertTrue(data.getFailedMap() == null || data.getFailedMap().isEmpty(),
                "存在上传失败的素材：" + JSON.serialize(data.getFailedMap()));
        DdMaterialBatchUploadImageSync200ResponseDataSuccessMapValue item =
                data.getSuccessMap() == null ? null : data.getSuccessMap().get(requestId);
        assertNotNull(item, "success_map 中缺少 request_id=" + requestId);
        assertNotNull(item.getMaterialId(), "material_id 为空");
        System.out.printf("dd material/batchUploadImageSync ok: material_id=%s audit_status=%s is_new=%s%n",
                item.getMaterialId(), item.getAuditStatus(), item.getIsNew());
    }
}
