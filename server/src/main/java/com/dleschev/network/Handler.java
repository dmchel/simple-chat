package com.dleschev.network;

public interface Handler {
    void handle(TCPWriter response, TCPReader request);
}
