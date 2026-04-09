package com.dleschev.repository.entity;

import java.time.ZonedDateTime;

public class MessageEntity extends Entity<Long> {
    private ZonedDateTime timestamp;
    private String user;
    private String text;
    private Integer result;

    protected MessageEntity(Builder builder) {
        this.timestamp = builder.timestamp;
        this.user = builder.user;
        this.text = builder.text;
        this.result = builder.result;
    }

    public Integer getResult() {
        return result;
    }

    public void setResult(Integer result) {
        this.result = result;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public String getUser() {
        return user;
    }

    public void setUser(String user) {
        this.user = user;
    }

    public ZonedDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(ZonedDateTime timestamp) {
        this.timestamp = timestamp;
    }

    @Override
    public String toString() {
        return "MessageEntity{" +
                "timestamp=" + timestamp +
                ", user='" + user + '\'' +
                ", text='" + text + '\'' +
                ", result=" + result +
                '}';
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private ZonedDateTime timestamp;
        private String user;
        private String text;
        private Integer result;

        public Builder() {}

        public Builder timestamp(ZonedDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder user(String user) {
            this.user = user;
            return this;
        }

        public Builder text(String text) {
            this.text = text;
            return this;
        }

        public Builder result(Integer result) {
            this.result = result;
            return this;
        }

        public MessageEntity build() {
            return new MessageEntity(this);
        }

    }

}
