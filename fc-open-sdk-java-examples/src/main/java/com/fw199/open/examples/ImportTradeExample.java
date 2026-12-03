package com.fw199.open.examples;

import com.fw199.open.kernel.FcClient;
import com.fw199.open.kernel.FcResponse;
import com.fw199.openapi.printer.ImportTradeRequest;

/**
 * 按订单号导入蜂巢打单。
 */
public class ImportTradeExample {

    public static void main(String[] args) throws Exception {
        FcClient client = ExampleConfig.client();
        try {
            FcResponse response = client.printer().importTrade(new ImportTradeRequest(
                    "1",
                    ExampleConfig.required("FC_SELLER_NICK"),
                    "1903399273040565830,1701118800802565830"));
            System.out.println(response.getRawBody());
        } finally {
            client.close();
        }
    }
}
