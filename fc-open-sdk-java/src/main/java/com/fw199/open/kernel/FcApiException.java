package com.fw199.open.kernel;

/**
 * 调用开放平台失败。HTTP 非 2xx、业务 {@code code != 0}，或网络错误都会抛出。
 */
public class FcApiException extends RuntimeException {

    private final int httpStatus;
    private final int code;
    private final String rawBody;

    public FcApiException(int httpStatus, int code, String message, String rawBody) {
        super(message);
        this.httpStatus = httpStatus;
        this.code = code;
        this.rawBody = rawBody;
    }

    public FcApiException(String message, Throwable cause) {
        super(message, cause);
        this.httpStatus = 0;
        this.code = -1;
        this.rawBody = null;
    }

    public int getHttpStatus() {
        return httpStatus;
    }

    public int getCode() {
        return code;
    }

    public String getRawBody() {
        return rawBody;
    }
}
