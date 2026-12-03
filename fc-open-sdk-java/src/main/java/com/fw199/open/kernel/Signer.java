package com.fw199.open.kernel;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;

/**
 * 开放平台参数签名。算法与历史示例 {@code Utils.Sign} 一致：参数名排序后拼接
 * {@code secret + key + value + secret}，MD5 小写十六进制。参数值不做 trim。
 * {@code sign} 与 {@code sign_type} 不参与签名。
 */
public final class Signer {

    private Signer() {
    }

    public static String sign(Map<String, String> params, String appSecret) {
        String[] keys = params.keySet().toArray(new String[0]);
        Arrays.sort(keys);
        StringBuilder query = new StringBuilder();
        query.append(appSecret);
        for (String key : keys) {
            if ("sign".equals(key) || "sign_type".equals(key)) {
                continue;
            }
            query.append(key).append(params.get(key));
        }
        query.append(appSecret);
        return byte2hex(md5(query.toString()));
    }

    /**
     * 校验蜂巢调用业务系统时带来的签名。{@code params} 里要包含 {@code sign}。
     * 参与验签的值会去掉首尾空白，与平台 {@code SignData} 一致。
     */
    public static boolean verify(Map<String, String> params, String appSecret) {
        if (params == null || appSecret == null) {
            return false;
        }
        String provided = params.get("sign");
        if (provided == null || provided.trim().isEmpty()) {
            return false;
        }
        Map<String, String> signing = new HashMap<String, String>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            if (entry.getValue() == null) {
                continue;
            }
            if ("sign".equals(entry.getKey()) || "sign_type".equals(entry.getKey())) {
                continue;
            }
            signing.put(entry.getKey(), entry.getValue().trim());
        }
        String expected = sign(signing, appSecret);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                provided.trim().toLowerCase().getBytes(StandardCharsets.UTF_8));
    }

    static String byte2hex(byte[] bytes) {
        StringBuilder sign = new StringBuilder();
        for (int i = 0; i < bytes.length; i++) {
            String hex = Integer.toHexString(bytes[i] & 0xFF);
            if (hex.length() == 1) {
                sign.append('0');
            }
            sign.append(hex.toLowerCase());
        }
        return sign.toString();
    }

    private static byte[] md5(String data) {
        try {
            MessageDigest md5 = MessageDigest.getInstance("MD5");
            return md5.digest(data.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
