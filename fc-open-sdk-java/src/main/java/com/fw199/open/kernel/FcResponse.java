package com.fw199.open.kernel;

import com.fasterxml.jackson.annotation.JsonAutoDetect;
import com.fasterxml.jackson.annotation.PropertyAccessor;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * 开放平台响应（kernel）。成功条件是 HTTP 2xx 且 body 里 {@code code == 0}。
 */
public final class FcResponse {

    static final ObjectMapper MAPPER = new ObjectMapper();

    static {
        MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        MAPPER.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.NONE);
        MAPPER.setVisibility(PropertyAccessor.FIELD, JsonAutoDetect.Visibility.ANY);
    }

    private final int httpStatus;
    private final String rawBody;
    private final int code;
    private final String message;
    private final JsonNode data;

    FcResponse(int httpStatus, String rawBody, int code, String message, JsonNode data) {
        this.httpStatus = httpStatus;
        this.rawBody = rawBody;
        this.code = code;
        this.message = message;
        this.data = data;
    }

    static FcResponse parse(int httpStatus, String rawBody) {
        String body = rawBody == null ? "" : rawBody;
        if (body.isEmpty()) {
            return new FcResponse(httpStatus, body, -1, "", null);
        }
        try {
            JsonNode root = MAPPER.readTree(body);
            int code = root.path("code").isMissingNode() ? -1 : root.path("code").asInt(-1);
            String message = root.path("message").asText("");
            return new FcResponse(httpStatus, body, code, message, root.get("data"));
        } catch (Exception e) {
            return new FcResponse(httpStatus, body, -1, body, null);
        }
    }

    public boolean isSuccess() {
        return httpStatus >= 200 && httpStatus < 300 && code == 0;
    }

    public FcResponse ensureSuccess() {
        if (!isSuccess()) {
            String text = message == null || message.isEmpty() ? rawBody : message;
            throw new FcApiException(httpStatus, code, text, rawBody);
        }
        return this;
    }

    public <T> T dataAs(Class<T> type) {
        if (data == null || data.isNull()) {
            return null;
        }
        return MAPPER.convertValue(data, type);
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public String getRawBody() {
        return rawBody;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public JsonNode getData() {
        return data;
    }
}
