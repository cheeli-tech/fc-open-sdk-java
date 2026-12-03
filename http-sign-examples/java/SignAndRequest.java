import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 蜂巢开放平台 HTTP 签名 + 请求示例（纯 JDK，无第三方依赖）。
 *
 * 环境变量：FC_APP_ID、FC_APP_SECRET；可选 FC_SYSID / FC_SHOP_CODE / FC_SHOP_NAME / FC_STATE_ID
 */
public class SignAndRequest {

    private static final String GATEWAY = "https://kf.fw199.com/gateway";

    public static void main(String[] args) throws Exception {
        String appId = env("FC_APP_ID");
        String appSecret = env("FC_APP_SECRET");

        Map<String, String> biz = new LinkedHashMap<String, String>();
        biz.put("sysid", envOr("FC_SYSID", "301"));
        putIfPresent(biz, "shop_code", System.getenv("FC_SHOP_CODE"));
        putIfPresent(biz, "shop_name", System.getenv("FC_SHOP_NAME"));
        putIfPresent(biz, "state_id", System.getenv("FC_STATE_ID"));

        Map<String, String> form = buildSignedForm(appId, appSecret, biz);
        String body = postForm(GATEWAY + "/partner/getshopinfo", form);
        System.out.println(body);
    }

    /** 组装公共参数并签名，与 SDK SignedForm.build 一致。 */
    static Map<String, String> buildSignedForm(String appId, String appSecret, Map<String, String> bizParams) {
        Map<String, String> form = new LinkedHashMap<String, String>();
        if (bizParams != null) {
            for (Map.Entry<String, String> e : bizParams.entrySet()) {
                if (e.getValue() == null) {
                    continue;
                }
                String key = e.getKey();
                if ("sign".equals(key) || "sign_type".equals(key)
                        || "appid".equals(key) || "timestamp".equals(key)) {
                    continue;
                }
                form.put(key, e.getValue());
            }
        }
        form.put("appid", appId);
        form.put("timestamp", Long.toString(System.currentTimeMillis() / 1000L));
        form.put("sign", sign(form, appSecret));
        return form;
    }

    /**
     * 签名：参数名排序后拼接 secret + key + value + ... + secret，再 MD5 小写十六进制。
     * 跳过 sign / sign_type；参数值不做 trim。
     */
    static String sign(Map<String, String> params, String appSecret) {
        List<String> keys = new ArrayList<String>(params.keySet());
        Collections.sort(keys);
        StringBuilder query = new StringBuilder();
        query.append(appSecret);
        for (String key : keys) {
            if ("sign".equals(key) || "sign_type".equals(key)) {
                continue;
            }
            query.append(key).append(params.get(key));
        }
        query.append(appSecret);
        return md5Hex(query.toString());
    }

    static String postForm(String url, Map<String, String> form) throws Exception {
        StringBuilder encoded = new StringBuilder();
        for (Map.Entry<String, String> e : form.entrySet()) {
            if (encoded.length() > 0) {
                encoded.append('&');
            }
            encoded.append(URLEncoder.encode(e.getKey(), "UTF-8"));
            encoded.append('=');
            encoded.append(URLEncoder.encode(e.getValue(), "UTF-8"));
        }
        byte[] bytes = encoded.toString().getBytes(StandardCharsets.UTF_8);

        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod("POST");
        conn.setDoOutput(true);
        conn.setConnectTimeout(15000);
        conn.setReadTimeout(30000);
        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        conn.setRequestProperty("Content-Length", String.valueOf(bytes.length));
        OutputStream os = conn.getOutputStream();
        try {
            os.write(bytes);
        } finally {
            os.close();
        }

        int status = conn.getResponseCode();
        BufferedReader reader = new BufferedReader(new InputStreamReader(
                status >= 400 ? conn.getErrorStream() : conn.getInputStream(),
                StandardCharsets.UTF_8));
        StringBuilder resp = new StringBuilder();
        try {
            String line;
            while ((line = reader.readLine()) != null) {
                resp.append(line);
            }
        } finally {
            reader.close();
        }
        System.out.println("HTTP " + status);
        return resp.toString();
    }

    private static String md5Hex(String data) {
        try {
            byte[] digest = MessageDigest.getInstance("MD5").digest(data.getBytes(StandardCharsets.UTF_8));
            StringBuilder hex = new StringBuilder();
            for (int i = 0; i < digest.length; i++) {
                String h = Integer.toHexString(digest[i] & 0xFF);
                if (h.length() == 1) {
                    hex.append('0');
                }
                hex.append(h);
            }
            return hex.toString();
        } catch (Exception e) {
            throw new IllegalStateException(e);
        }
    }

    private static String env(String name) {
        String v = System.getenv(name);
        if (v == null || v.trim().isEmpty()) {
            throw new IllegalArgumentException("请设置环境变量 " + name);
        }
        return v;
    }

    private static String envOr(String name, String def) {
        String v = System.getenv(name);
        return (v == null || v.isEmpty()) ? def : v;
    }

    private static void putIfPresent(Map<String, String> map, String key, String value) {
        if (value != null && !value.isEmpty()) {
            map.put(key, value);
        }
    }
}
