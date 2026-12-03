package com.fw199.openapi.rpa;

import com.fw199.open.kernel.FcApiException;
import com.fw199.open.kernel.FcClient;
import com.fw199.open.kernel.FcResponse;

/**
 * RPA 任务（淘宝发品、Shopee 买家消息等）。
 */
public final class RpaApi {

    private static final String CREATE_PUBLISH_TASK = "/gateway/rpa/publish-tasks";
    private static final String CREATE_SHOPEE_CHAT_TASK = "/gateway/rpa/shopee-chat-tasks";
    private static final String CANCEL_SHOPEE_CHAT_TASK = "/gateway/rpa/shopee-chat-tasks/cancel";
    private static final String CREATE_BINDING_CODE = "/gateway/rpa/binding-codes";

    private final FcClient client;

    public RpaApi(FcClient client) {
        this.client = client;
    }

    /**
     * 创建 Shopee 店铺绑定码（客户端输入后关联站斧店铺窗）。请求须带 {@code region}。
     */
    public BindingCode createShopeeBindingCode(CreateShopeeBindingCodeRequest request) {
        FcResponse response = client.execute(CREATE_BINDING_CODE, request.toForm()).ensureSuccess();
        BindingCode code = response.dataAs(BindingCode.class);
        if (code == null || code.getBindingCode() == null || code.getBindingCode().trim().isEmpty()) {
            throw new FcApiException(response.getHttpStatus(), response.getCode(), "创建绑定码成功但缺少 bindingCode", response.getRawBody());
        }
        return code;
    }

    /**
     * 创建一条淘宝发布任务。
     */
    public PublishTask createPublishTask(CreatePublishTaskRequest request) {
        FcResponse response = client.execute(CREATE_PUBLISH_TASK, request.toForm()).ensureSuccess();
        PublishTask task = response.dataAs(PublishTask.class);
        if (task == null || task.getTaskId() == null) {
            throw new FcApiException(response.getHttpStatus(), response.getCode(), "创建任务成功但缺少 taskId", response.getRawBody());
        }
        return task;
    }

    /**
     * 创建一条 Shopee 买家消息任务（需开通 {@code rpa_shopee_chat}，店铺已绑定且绑定含 region）。
     * 不传 region；站点码取自绑定表。
     */
    public ChatTask createShopeeChatTask(CreateShopeeChatTaskRequest request) {
        FcResponse response = client.execute(CREATE_SHOPEE_CHAT_TASK, request.toForm()).ensureSuccess();
        ChatTask task = response.dataAs(ChatTask.class);
        if (task == null || task.getTaskId() == null) {
            throw new FcApiException(response.getHttpStatus(), response.getCode(), "创建聊天任务成功但缺少 taskId", response.getRawBody());
        }
        return task;
    }

    /**
     * 按 shopId + orderSn 批量取消该订单下未发送的 Shopee 买家消息任务。
     * {@code SENT}/{@code SENDING} 不可取消；其余状态改为 {@code CANCELLED}。
     * 成功时看 {@link CancelShopeeChatTasks#getResult()}；无匹配任务时服务端返回 40401。
     */
    public CancelShopeeChatTasks cancelShopeeChatTask(CancelShopeeChatTaskRequest request) {
        FcResponse response = client.execute(CANCEL_SHOPEE_CHAT_TASK, request.toForm()).ensureSuccess();
        CancelShopeeChatTasks result = response.dataAs(CancelShopeeChatTasks.class);
        if (result == null) {
            throw new FcApiException(response.getHttpStatus(), response.getCode(), "取消聊天任务成功但缺少 data", response.getRawBody());
        }
        return result;
    }
}
