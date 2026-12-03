package com.fw199.open.kernel;

import org.apache.http.client.config.RequestConfig;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpPost;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.message.BasicNameValuePair;
import org.apache.http.util.EntityUtils;

import java.io.Closeable;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.JsonNode;
import com.fw199.openapi.printer.PrinterApi;
import com.fw199.openapi.rpa.RpaApi;
import com.fw199.openapi.sms.SmsApi;

/**
 * 蜂巢开放平台 HTTP 内核客户端（{@code com.fw199.open.kernel}）。
 * <p>
 * {@code appid}、{@code timestamp}、{@code sign} 由客户端填写。业务参数交给
 * {@link #execute(String, Map)}，或使用 {@link #rpa()}、{@link #printer()}、{@link #sms()}。
 */
public final class FcClient implements Closeable {

    private final String endpoint;
    private final String appId;
    private final String appSecret;
    private final CloseableHttpClient httpClient;

    private FcClient(String endpoint, String appId, String appSecret, CloseableHttpClient httpClient) {
        this.endpoint = endpoint;
        this.appId = appId;
        this.appSecret = appSecret;
        this.httpClient = httpClient;
    }

    public static Builder builder() {
        return new Builder();
    }

    public RpaApi rpa() {
        return new RpaApi(this);
    }

    public PrinterApi printer() {
        return new PrinterApi(this);
    }

    public SmsApi sms() {
        return new SmsApi(this);
    }

    /**
     * 调用尚未封装成类型的接口。{@code path} 形如 {@code /gateway/taobao/order/list}。
     * 返回的响应保留 HTTP 状态和业务 code，由调用方决定是否 {@link FcResponse#ensureSuccess()}。
     */
    public FcResponse execute(String path, Map<String, String> params) {
        Map<String, String> form = new LinkedHashMap<String, String>();
        if (params != null) {
            for (Map.Entry<String, String> entry : params.entrySet()) {
                if (entry.getValue() == null) {
                    continue;
                }
                if ("sign".equals(entry.getKey()) || "sign_type".equals(entry.getKey())
                        || "appid".equals(entry.getKey()) || "timestamp".equals(entry.getKey())) {
                    continue;
                }
                form.put(entry.getKey(), entry.getValue());
            }
        }
        form.put("appid", appId);
        form.put("timestamp", Long.toString(System.currentTimeMillis() / 1000L));
        form.put("sign", Signer.sign(form, appSecret));
        return post(url(path), form);
    }

    private FcResponse post(String url, Map<String, String> form) {
        HttpPost httpPost = new HttpPost(url);
        List<BasicNameValuePair> pairs = new ArrayList<BasicNameValuePair>();
        for (Map.Entry<String, String> entry : form.entrySet()) {
            pairs.add(new BasicNameValuePair(entry.getKey(), entry.getValue()));
        }
        try {
            httpPost.setEntity(new UrlEncodedFormEntity(pairs, StandardCharsets.UTF_8.name()));
            CloseableHttpResponse response = httpClient.execute(httpPost);
            try {
                String body = response.getEntity() == null
                        ? ""
                        : EntityUtils.toString(response.getEntity(), StandardCharsets.UTF_8);
                return FcResponse.parse(response.getStatusLine().getStatusCode(), body);
            } finally {
                response.close();
            }
        } catch (IOException e) {
            throw new FcApiException("请求开放平台失败: " + url, e);
        }
    }

    /**
     * 校验蜂巢推送到业务系统的通知。{@code body} 是回调原文，JSON 对象里包含 {@code sign}。
     * 验签通过后返回除 {@code sign} 以外的字段。
     */
    public Map<String, String> verifyNotify(String body) {
        if (body == null || body.trim().isEmpty()) {
            throw new FcApiException(0, 105, "通知内容为空", body);
        }
        JsonNode root;
        try {
            root = FcResponse.MAPPER.readTree(body);
        } catch (IOException e) {
            throw new FcApiException(0, 105, "通知内容不是 JSON", body);
        }
        if (root == null || !root.isObject()) {
            throw new FcApiException(0, 105, "通知内容不是 JSON 对象", body);
        }
        Map<String, String> params = new LinkedHashMap<String, String>();
        Iterator<Map.Entry<String, JsonNode>> fields = root.fields();
        while (fields.hasNext()) {
            Map.Entry<String, JsonNode> field = fields.next();
            JsonNode value = field.getValue();
            if (value == null || value.isNull()) {
                continue;
            }
            if (value.isValueNode()) {
                params.put(field.getKey(), value.asText());
            } else {
                params.put(field.getKey(), value.toString());
            }
        }
        if (!Signer.verify(params, appSecret)) {
            throw new FcApiException(0, 105, "签名不相等", body);
        }
        params.remove("sign");
        params.remove("sign_type");
        return params;
    }

    private String url(String path) {
        if (path == null || path.trim().isEmpty()) {
            throw new IllegalArgumentException("path 不能为空");
        }
        if (path.startsWith("http://") || path.startsWith("https://")) {
            return path;
        }
        if (!path.startsWith("/")) {
            path = "/" + path;
        }
        return endpoint + path;
    }

    @Override
    public void close() throws IOException {
        httpClient.close();
    }

    public static final class Builder {
        private String endpoint = "https://kf.fw199.com";
        private String appId;
        private String appSecret;
        private int connectTimeoutMillis = 3000;
        private int socketTimeoutMillis = 15000;

        public Builder endpoint(String endpoint) {
            this.endpoint = endpoint;
            return this;
        }

        public Builder appId(String appId) {
            this.appId = appId;
            return this;
        }

        public Builder appSecret(String appSecret) {
            this.appSecret = appSecret;
            return this;
        }

        public Builder connectTimeoutMillis(int connectTimeoutMillis) {
            this.connectTimeoutMillis = connectTimeoutMillis;
            return this;
        }

        public Builder socketTimeoutMillis(int socketTimeoutMillis) {
            this.socketTimeoutMillis = socketTimeoutMillis;
            return this;
        }

        public FcClient build() {
            if (endpoint == null || endpoint.trim().isEmpty()) {
                throw new IllegalArgumentException("endpoint 不能为空");
            }
            if (appId == null || appId.trim().isEmpty()) {
                throw new IllegalArgumentException("appId 不能为空");
            }
            if (appSecret == null || appSecret.isEmpty()) {
                throw new IllegalArgumentException("appSecret 不能为空");
            }
            String base = endpoint.endsWith("/") ? endpoint.substring(0, endpoint.length() - 1) : endpoint;
            RequestConfig config = RequestConfig.custom()
                    .setConnectTimeout(connectTimeoutMillis)
                    .setConnectionRequestTimeout(connectTimeoutMillis)
                    .setSocketTimeout(socketTimeoutMillis)
                    .build();
            CloseableHttpClient httpClient = HttpClients.custom()
                    .setDefaultRequestConfig(config)
                    .build();
            return new FcClient(base, appId, appSecret, httpClient);
        }
    }
}
