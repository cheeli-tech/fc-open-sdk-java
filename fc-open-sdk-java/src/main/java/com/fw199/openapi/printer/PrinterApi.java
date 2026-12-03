package com.fw199.openapi.printer;

import com.fw199.open.kernel.FcClient;
import com.fw199.open.kernel.FcResponse;

/**
 * 蜂巢打单。
 */
public final class PrinterApi {

    private static final String IMPORT_TRADE = "/gateway/wbprinter/trade/import";

    private final FcClient client;

    public PrinterApi(FcClient client) {
        this.client = client;
    }

    /**
     * 按订单号导入待打单订单。
     */
    public FcResponse importTrade(ImportTradeRequest request) {
        return client.execute(IMPORT_TRADE, request.toForm()).ensureSuccess();
    }
}
