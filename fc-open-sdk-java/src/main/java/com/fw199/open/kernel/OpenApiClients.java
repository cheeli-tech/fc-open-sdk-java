package com.fw199.open.kernel;

import com.fw199.openapi.ApiClient;

/**
 * 生成客户端工厂：统一 gateway + 与 {@link Signer}/{@link SignedForm} 配套使用。
 * <p>
 * 当前 OpenAPI Generator 的 {@link ApiClient} 不内置蜂巢签名，调用前请用
 * {@link SignedForm#build(String, String, java.util.Map)} 生成 {@code appid/timestamp/sign}，
 * 再传入各 {@code *Api} 方法参数。
 */
public final class OpenApiClients {

    public static final String DEFAULT_GATEWAY = "https://kf.fw199.com/gateway";

    private OpenApiClients() {
    }

    public static ApiClient create() {
        return create(DEFAULT_GATEWAY);
    }

    public static ApiClient create(String gatewayBasePath) {
        if (gatewayBasePath == null || gatewayBasePath.trim().isEmpty()) {
            throw new IllegalArgumentException("gatewayBasePath 不能为空");
        }
        String base = gatewayBasePath.endsWith("/")
                ? gatewayBasePath.substring(0, gatewayBasePath.length() - 1)
                : gatewayBasePath;
        ApiClient client = new ApiClient();
        client.setBasePath(base);
        return client;
    }
}
