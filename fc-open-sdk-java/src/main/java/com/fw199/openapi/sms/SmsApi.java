package com.fw199.openapi.sms;

import com.fw199.open.kernel.FcClient;
import com.fw199.open.kernel.FcResponse;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 短信。表单里只有一个业务字段 {@code request_data}，内容是短信 JSON 字符串。
 */
public final class SmsApi {

    private static final String SEND = "/gateway/sms/send";
    private static final String SEND_V2 = "/gateway/sms/v2/send";

    private final FcClient client;

    public SmsApi(FcClient client) {
        this.client = client;
    }

    /**
     * 按模板 ID 发送短信。{@code requestData} 示例：
     * {@code {"custom_sms_id":"...","mobiles":["13800000000"],"templete_id":32,"sign_id":15,"template_param":{"code":"100205"}}}
     */
    public FcResponse send(String requestData) {
        return post(SEND, requestData);
    }

    /**
     * 按模板编码发送短信。{@code requestData} 使用 {@code templete_code} 与 {@code sign_name}。
     */
    public FcResponse sendV2(String requestData) {
        return post(SEND_V2, requestData);
    }

    private FcResponse post(String path, String requestData) {
        if (requestData == null || requestData.trim().isEmpty()) {
            throw new IllegalArgumentException("requestData 不能为空");
        }
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("request_data", requestData);
        return client.execute(path, form).ensureSuccess();
    }
}
