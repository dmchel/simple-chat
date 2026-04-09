package com.dleschev.model;

public class Status {
    private final byte code;
    private final String reason;

    public Status(byte code, String reason) {
        this.code = code;
        this.reason = reason;
    }

    public byte getCode() {
        return code;
    }

    public String getReason() {
        return reason;
    }

    @Override
    public String toString() {
        return "Status{" +
                "code=" + code +
                ", reason='" + reason + '\'' +
                '}';
    }
}
