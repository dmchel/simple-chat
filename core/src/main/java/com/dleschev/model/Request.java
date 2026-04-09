package com.dleschev.model;

public class Request {
    private final String user;
    private final String text;

    public Request(String user, String text) {
        this.user = user;
        this.text = text;
    }

    public String getUser() {
        return user;
    }

    public String getText() {
        return text;
    }

    @Override
    public String toString() {
        return "Request{" +
                "user='" + user + '\'' +
                ", text='" + text + '\'' +
                '}';
    }
}
