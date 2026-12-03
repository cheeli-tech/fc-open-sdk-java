package com.fw199.open.examples;

import com.fw199.open.kernel.FcClient;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Properties;

/**
 * 示例统一配置。读取顺序：{@code -D} 系统属性 → 环境变量 → {@code local.properties} → 默认值。
 * <p>
 * {@code FC_ENDPOINT} 统一为网关根地址（与 OAS {@code servers} 一致），默认
 * {@code https://kf.fw199.com/gateway}。手写 {@link FcClient} 会去掉末尾 {@code /gateway}；
 * 生成 SDK 的 {@code ApiClient#setBasePath} 直接使用本值。
 */
/** 示例与联调 {@code @Test} 共用配置（跨子包可见，故为 public）。 */
public final class ExampleConfig {

    private static final String DEFAULT_GATEWAY = "https://kf.fw199.com/gateway";
    private static final Properties FILE = loadLocalProperties();

    private ExampleConfig() {
    }

    public static FcClient client() {
        return FcClient.builder()
                .endpoint(hostForFcClient())
                .appId(required("FC_APP_ID"))
                .appSecret(required("FC_APP_SECRET"))
                .build();
    }

    /** 生成 SDK / OAS 用的网关 base（含 {@code /gateway}）。 */
    public static String gateway() {
        return normalizeGateway(value("FC_ENDPOINT", DEFAULT_GATEWAY));
    }

    public static String appId() {
        return required("FC_APP_ID");
    }

    public static String appSecret() {
        return required("FC_APP_SECRET");
    }

    /** 商家账号；未配置时返回空串。 */
    public static String sellerNick() {
        return value("FC_SELLER_NICK", "");
    }

    public static String required(String key) {
        String value = value(key, "");
        if (value.isEmpty()) {
            throw new IllegalStateException(
                    "请设置 " + key + "：编辑 fc-open-sdk-java-examples/local.properties，或环境变量 / -D" + key);
        }
        return value;
    }

    public static String value(String key, String defaultValue) {
        String value = System.getProperty(key);
        if (value == null || value.isEmpty()) {
            value = System.getenv(key);
        }
        if (value == null || value.isEmpty()) {
            value = FILE.getProperty(key);
        }
        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }
        return value.trim();
    }

    /** FcClient 路径已含 {@code /gateway/...}，这里只要站点根。 */
    private static String hostForFcClient() {
        String gateway = gateway();
        if (gateway.endsWith("/gateway")) {
            return gateway.substring(0, gateway.length() - "/gateway".length());
        }
        return gateway;
    }

    private static String normalizeGateway(String endpoint) {
        String base = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
        if (base.endsWith("/gateway")) {
            return base;
        }
        return base + "/gateway";
    }

    private static Properties loadLocalProperties() {
        Properties props = new Properties();
        File[] candidates = new File[] {
                new File("fc-open-sdk-java-examples/local.properties"),
                new File("local.properties"),
                new File("../fc-open-sdk-java-examples/local.properties"),
        };
        for (File file : candidates) {
            if (!file.isFile()) {
                continue;
            }
            InputStream in = null;
            try {
                in = new FileInputStream(file);
                props.load(new InputStreamReader(in, StandardCharsets.UTF_8));
                System.out.println("[ExampleConfig] loaded " + file.getAbsolutePath());
                return props;
            } catch (IOException e) {
                System.err.println("[ExampleConfig] 读取失败: " + file + " — " + e.getMessage());
            } finally {
                if (in != null) {
                    try {
                        in.close();
                    } catch (IOException ignored) {
                    }
                }
            }
        }
        return props;
    }
}
