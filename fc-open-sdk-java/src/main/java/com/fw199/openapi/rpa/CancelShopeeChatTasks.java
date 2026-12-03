package com.fw199.openapi.rpa;

import java.util.Collections;
import java.util.List;

/**
 * 取消 Shopee 聊天任务成功后的 data。
 * <p>
 * 看 {@link #getResult()} 判断结果：{@code CANCELLED} / {@code ALREADY_CANCELLED} /
 * {@code SENDING} / {@code ALREADY_SENT}。
 */
public final class CancelShopeeChatTasks {

    /** 取消结果：CANCELLED / ALREADY_CANCELLED / SENDING / ALREADY_SENT */
    private String result;
    private String shopId;
    private String orderSn;
    private int cancelled;
    private int alreadySent;
    private int sending;
    private int alreadyCancelled;
    private List<String> taskIds;
    private String message;

    public String getResult() {
        return result;
    }

    public String getShopId() {
        return shopId;
    }

    public String getOrderSn() {
        return orderSn;
    }

    public int getCancelled() {
        return cancelled;
    }

    public int getAlreadySent() {
        return alreadySent;
    }

    public int getSending() {
        return sending;
    }

    public int getAlreadyCancelled() {
        return alreadyCancelled;
    }

    public List<String> getTaskIds() {
        return taskIds == null ? Collections.<String>emptyList() : taskIds;
    }

    public String getMessage() {
        return message;
    }

    /** 本次取消成功，或此前已取消（消息不会再发）。 */
    public boolean isCancelSucceeded() {
        return "CANCELLED".equalsIgnoreCase(trim(result))
                || "ALREADY_CANCELLED".equalsIgnoreCase(trim(result));
    }

    /** 正在发送或已发送，取消未生效，需按发送结果处理。 */
    public boolean isCancelBlocked() {
        return "SENDING".equalsIgnoreCase(trim(result))
                || "ALREADY_SENT".equalsIgnoreCase(trim(result));
    }

    private static String trim(String value) {
        return value == null ? "" : value.trim();
    }
}
