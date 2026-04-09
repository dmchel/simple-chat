package com.dleschev.service;

import com.dleschev.model.Message;

public interface MessageService {
    Message processMessage(Message message) throws MessageProcessException;
}
