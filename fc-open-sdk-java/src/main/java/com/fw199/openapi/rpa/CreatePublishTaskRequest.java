package com.fw199.openapi.rpa;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 创建淘宝发布任务的业务参数。{@code appid}、{@code timestamp}、{@code sign} 不用填。
 * <p>
 * {@code product} 会按原样参与签名。从文件读取时先去掉末尾空白再传入，避免文件末尾换行导致验签失败。
 */
public final class CreatePublishTaskRequest {

    private final String sellerNick;
    private final String productId;
    private final String product;
    private String platform = "taobao";
    private String idempotencyKey;
    private String runtime;
    private String rulePack;
    private Integer priority;

    public CreatePublishTaskRequest(String sellerNick, String productId, String product) {
        this.sellerNick = sellerNick;
        this.productId = productId;
        this.product = product;
    }

    public CreatePublishTaskRequest platform(String platform) {
        this.platform = platform;
        return this;
    }

    public CreatePublishTaskRequest idempotencyKey(String idempotencyKey) {
        this.idempotencyKey = idempotencyKey;
        return this;
    }

    public CreatePublishTaskRequest runtime(String runtime) {
        this.runtime = runtime;
        return this;
    }

    public CreatePublishTaskRequest rulePack(String rulePack) {
        this.rulePack = rulePack;
        return this;
    }

    public CreatePublishTaskRequest priority(int priority) {
        this.priority = Integer.valueOf(priority);
        return this;
    }

    public Map<String, String> toForm() {
        require(sellerNick, "sellerNick");
        require(productId, "productId");
        require(product, "product");
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("sellerNick", sellerNick);
        form.put("productId", productId);
        form.put("platform", platform == null || platform.isEmpty() ? "taobao" : platform);
        form.put("product", product);
        putIfPresent(form, "idempotencyKey", idempotencyKey);
        putIfPresent(form, "runtime", runtime);
        putIfPresent(form, "rulePack", rulePack);
        if (priority != null) {
            form.put("priority", priority.toString());
        }
        return form;
    }

    private static void require(String value, String name) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(name + " 不能为空");
        }
    }

    private static void putIfPresent(Map<String, String> form, String key, String value) {
        if (value != null) {
            form.put(key, value);
        }
    }
}
