package com.dleschev.network.handlers;

import com.dleschev.model.Message;
import com.dleschev.network.Handler;
import com.dleschev.network.TCPReader;
import com.dleschev.network.TCPWriter;
import com.dleschev.service.MessageService;
import com.dleschev.util.MessageUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.nio.charset.StandardCharsets;

public class TextMessageHandler implements Handler {

    private static final Logger LOG = LogManager.getLogger(TextMessageHandler.class);
    private static final char TEXT_MESSAGE_TYPE = 'T';
    private final MessageService messageService;

    public TextMessageHandler(MessageService messageService) {
        this.messageService = messageService;
    }

    @Override
    public void handle(TCPWriter response, TCPReader request) {
        if (request.getDataType() != (byte) TEXT_MESSAGE_TYPE) {
            LOG.info("Ignore request with data type {}", request.getDataType());
            return;
        }
        try {
            if (request.getLength() == 0) {
                LOG.info("Ignore empty request");
                return;
            }
            String reqBody = new String(request.getData(), StandardCharsets.UTF_8);
            LOG.info("Incoming message: {}", reqBody);
            Message result = messageService.processMessage(MessageUtils.fromXmlString(reqBody));
            byte[] bytes = MessageUtils.toXmlString(result).getBytes(StandardCharsets.UTF_8);
            LOG.info("Send response: {}, {}, {}", TEXT_MESSAGE_TYPE, bytes.length, bytes);
            response.write((byte) TEXT_MESSAGE_TYPE, bytes.length, bytes);
        } catch (Exception e) {
            LOG.error("Couldn't handle text message.", e);
        }
    }

}
