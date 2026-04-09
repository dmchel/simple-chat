package com.dleschev.util;

import com.dleschev.model.Message;
import com.dleschev.model.Request;
import com.dleschev.model.Response;
import com.dleschev.model.Status;
import com.dleschev.model.generated.MessageDocument;
import org.apache.xmlbeans.XmlException;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

public class MessageUtils {

    public static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.
            ofPattern("yyyy-MM-dd HH:mm:ss").withZone(ZoneId.of("UTC"));

    private MessageUtils() {}

    public static Message fromXmlString(String xmlString) throws XmlException {
        if (xmlString == null || xmlString.isBlank()) {
            throw new IllegalArgumentException("Null or empty input");
        }

        MessageDocument doc = MessageDocument.Factory.parse(xmlString);
        MessageDocument.Message message = doc.getMessage();
        if (message.isSetRequest() && message.isSetResponse()) {
            throw new IllegalStateException("Message must contain either request or response");
        }

        ZonedDateTime ts = ZonedDateTime.parse(message.getHeader().getTime(), DATE_TIME_FORMATTER);
        Request request = null;
        Response response = null;
        if (message.isSetRequest()) {
            request = new Request(message.getRequest().getUser(), message.getRequest().getText());
        } else if (message.isSetResponse()) {
            Status status = new Status(message.getResponse().getStatus().getCode(),
                                       message.getResponse().getStatus().getReason());
            response = new Response(status);
        }
        return Message.builder().timestamp(ts).request(request).response(response).build();
    }

    public static String toXmlString(Message message) {
        if (message == null) {
            throw new IllegalArgumentException("Message is null");
        }
        if (message.getRequest() != null && message.getResponse() != null) {
            throw new IllegalStateException("Message must contain either request or response");
        }

        MessageDocument doc = MessageDocument.Factory.newInstance();
        MessageDocument.Message msg = doc.addNewMessage();
        msg.addNewHeader().setTime(message.getTimestamp().format(DATE_TIME_FORMATTER));
        if (message.getRequest() != null) {
            MessageDocument.Message.Request request = msg.addNewRequest();
            request.setUser(message.getRequest().getUser());
            request.setText(message.getRequest().getText());
        } else if (message.getResponse() != null) {
            MessageDocument.Message.Response response = msg.addNewResponse();
            response.addNewStatus();
            response.getStatus().setCode(message.getResponse().getStatus().getCode());
            response.getStatus().setReason(message.getResponse().getStatus().getReason());
        }

        return doc.xmlText();
    }

}
