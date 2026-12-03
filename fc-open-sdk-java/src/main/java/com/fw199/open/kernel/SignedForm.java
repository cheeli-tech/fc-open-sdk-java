package com.fw199.open.kernel;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 组装开放平台表单签名参数，供生成的 {@code ApiClient} / {@code *Api} 与手写 {@link FcClient} 共用。
 * <p>
 * 会写入 {@code appid}、{@code timestamp}、{@code sign}；业务字段原样保留。
 * 签名算法见 {@link Signer#sign(Map, String)}（参数值不 trim）。
 */
public final class SignedForm {

    private SignedForm() {
    }

    /**
     * @param appId     开放平台 appid
     * @param appSecret 开放平台 appSecret
     * @param bizParams 业务参数（可含 null 值，将被跳过）；不要预先放 sign
     * @return 可直接用于 POST 的完整表单（含签名）
     */
    public static Map<String, String> build(String appId, String appSecret, Map<String, String> bizParams) {
        if (appId == null || appId.trim().isEmpty()) {
            throw new IllegalArgumentException("appId 不能为空");
        }
        if (appSecret == null || appSecret.isEmpty()) {
            throw new IllegalArgumentException("appSecret 不能为空");
        }
        Map<String, String> form = new LinkedHashMap<String, String>();
        if (bizParams != null) {
            for (Map.Entry<String, String> entry : bizParams.entrySet()) {
                if (entry.getValue() == null) {
                    continue;
                }
                String key = entry.getKey();
                if ("sign".equals(key) || "sign_type".equals(key)
                        || "appid".equals(key) || "timestamp".equals(key)) {
                    continue;
                }
                form.put(key, entry.getValue());
            }
        }
        form.put("appid", appId);
        form.put("timestamp", Long.toString(System.currentTimeMillis() / 1000L));
        form.put("sign", Signer.sign(form, appSecret));
        return form;
    }
}
