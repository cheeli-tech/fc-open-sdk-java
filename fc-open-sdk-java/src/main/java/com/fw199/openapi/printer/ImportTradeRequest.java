package com.fw199.openapi.printer;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 把平台订单导入蜂巢打单。
 */
public final class ImportTradeRequest {

    private final String op;
    private final String sellerNick;
    private final String tids;
    private String tradeList = "";

    /**
     * @param op         平台，1=淘宝，2=拼多多
     * @param sellerNick 卖家昵称，对应表单字段 tb_seller_nick
     * @param tids       订单号，多个用英文逗号分隔
     */
    public ImportTradeRequest(String op, String sellerNick, String tids) {
        this.op = op;
        this.sellerNick = sellerNick;
        this.tids = tids;
    }

    public ImportTradeRequest tradeList(String tradeList) {
        this.tradeList = tradeList;
        return this;
    }

    public Map<String, String> toForm() {
        if (op == null || op.trim().isEmpty()) {
            throw new IllegalArgumentException("op 不能为空");
        }
        if (sellerNick == null || sellerNick.trim().isEmpty()) {
            throw new IllegalArgumentException("sellerNick 不能为空");
        }
        if (tids == null || tids.trim().isEmpty()) {
            throw new IllegalArgumentException("tids 不能为空");
        }
        Map<String, String> form = new LinkedHashMap<String, String>();
        form.put("op", op);
        form.put("tb_seller_nick", sellerNick);
        form.put("tids", tids);
        form.put("trade_list", tradeList == null ? "" : tradeList);
        return form;
    }
}
