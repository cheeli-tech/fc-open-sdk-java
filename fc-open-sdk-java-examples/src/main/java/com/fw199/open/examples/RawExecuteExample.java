package com.fw199.open.examples;

import com.fw199.open.kernel.FcClient;
import com.fw199.open.kernel.FcResponse;

import java.util.HashMap;
import java.util.Map;

/**
 * 尚未封装成类型的接口，直接用路径和业务参数调用。
 * 这里以生成淘宝店铺绑定码为例。
 */
public class RawExecuteExample {

    public static void main(String[] args) throws Exception {
        Map<String, String> params = new HashMap<String, String>();
        params.put("sellerNick", ExampleConfig.required("FC_SELLER_NICK"));
        FcClient client = ExampleConfig.client();
        try {
            FcResponse response = client.execute("/gateway/rpa/binding-codes", params).ensureSuccess();
            System.out.println(response.getRawBody());
        } finally {
            client.close();
        }
    }
}
