package com.dleschev.model;

import java.time.ZonedDateTime;

public class Message {
    private final ZonedDateTime timestamp;
    private final Request request;
    private final Response response;

    public Message(ZonedDateTime timestamp, Request request) {
        this.timestamp = timestamp;
        this.request = request;
        this.response = null;
    }

    public Message(ZonedDateTime timestamp, Response response) {
        this.timestamp = timestamp;
        this.request = null;
        this.response = response;
    }

    protected Message(Builder builder) {
        this.timestamp = builder.timestamp;
        this.request = builder.request;
        this.response = builder.response;
    }

    public ZonedDateTime getTimestamp() {
        return timestamp;
    }

    public Request getRequest() {
        return request;
    }

    public Response getResponse() {
        return response;
    }

    public static Builder builder() {
        return new Builder();
    }

    @Override
    public String toString() {
        return "Message{" +
                "timestamp=" + timestamp +
                ", request=" + request +
                ", response=" + response +
                '}';
    }

    public static class Builder {
        private ZonedDateTime timestamp;
        private Request request;
        private Response response;

        public Builder() {}

        public Builder timestamp(ZonedDateTime timestamp) {
            this.timestamp = timestamp;
            return this;
        }

        public Builder request(Request request) {
            this.request = request;
            return this;
        }

        public Builder response(Response response) {
            this.response = response;
            return this;
        }

        public Message build() {
            return new Message(this);
        }

    }
}
