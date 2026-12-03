package com.fw199.openapi.rpa;

/**
 * 创建发布任务成功后的 data。
 */
public final class PublishTask {

    private String taskId;
    private String status;
    private String platform;
    private String sellerNick;
    private String productId;

    public String getTaskId() {
        return taskId;
    }

    public String getStatus() {
        return status;
    }

    public String getPlatform() {
        return platform;
    }

    public String getSellerNick() {
        return sellerNick;
    }

    public String getProductId() {
        return productId;
    }
}
