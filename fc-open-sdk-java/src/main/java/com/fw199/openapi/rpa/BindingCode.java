package com.fw199.openapi.rpa;

/**
 * 创建绑定码成功后的 data。
 */
public final class BindingCode {

    private String bindingCode;
    private Integer expiresIn;
    private String expiresAt;

    public String getBindingCode() {
        return bindingCode;
    }

    public Integer getExpiresIn() {
        return expiresIn;
    }

    public String getExpiresAt() {
        return expiresAt;
    }
}
