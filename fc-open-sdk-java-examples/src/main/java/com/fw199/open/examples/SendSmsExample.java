package com.fw199.open.examples;

import com.fw199.open.kernel.FcClient;
import com.fw199.open.kernel.FcResponse;

/**
 * 发送短信。默认走 v2；传入参数 v1 时走模板 ID 接口。
 */
public class SendSmsExample {

    public static void main(String[] args) throws Exception {
        FcClient client = ExampleConfig.client();
        try {
            FcResponse response;
            if (args.length > 0 && "v1".equals(args[0])) {
                String requestData = "{"
                        + "\"custom_sms_id\":\"XS28381382\","
                        + "\"extended_code\":\"\","
                        + "\"mobiles\":[\"13800000000\"],"
                        + "\"templete_id\":32,"
                        + "\"sign_id\":15,"
                        + "\"template_param\":{\"code\":\"100205\"}"
                        + "}";
                response = client.sms().send(requestData);
            } else {
                String requestData = "{"
                        + "\"custom_sms_id\":\"\","
                        + "\"extended_code\":\"\","
                        + "\"mobiles\":[\"13800000000\"],"
                        + "\"templete_code\":\"SMS_4037740358\","
                        + "\"sign_name\":\"知神\","
                        + "\"template_param\":{\"code\":\"3223\"}"
                        + "}";
                response = client.sms().sendV2(requestData);
            }
            System.out.println(response.getRawBody());
        } finally {
            client.close();
        }
    }
}
