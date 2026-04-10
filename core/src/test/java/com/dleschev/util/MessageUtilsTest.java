package com.dleschev.util;

import com.dleschev.model.Message;
import com.dleschev.model.Request;
import com.dleschev.model.Response;
import com.dleschev.model.Status;
import org.apache.xmlbeans.XmlException;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.*;

class MessageUtilsTest {

    private static final String MESSAGE_REQUEST = "<message><header time=\"2019-12-11 15:33:00\"/><request><user>username</user><text>Some message text</text></request></message>";
    private static final String MESSAGE_RESPONSE = "<message><header time=\"2019-12-11 15:34:00\"/><response><status><code>0</code><reason>success</reason></status></response></message>";

    private static final String CORRUPTED_MESSAGE = """
         <message>
            <header time="2019-12-11 15:33:00"/>
            <request>
                <user>username
         </message>
    """;

    private static final String COMBINED_MESSAGE = """
            <message>
            <header time="2019-12-11 15:33:00"/>
            <request>
                <user>username</user>
                <text>Some message text</text>
            </request>
             <response>
                <status>
                    <code>0</code>
                    <reason>success</reason>
                </status>
            </response>
        </message>
    """;

    private static final String XXE_MESSAGE = """
         <?xml version="1.0" encoding="UTF-8"?>
         <!DOCTYPE foo [ <!ENTITY xxe SYSTEM "file:///etc/passwd"> ]>
         <message>
            <header time="2019-12-11 15:33:00"/>
            <request>
                <user>admin</user>
                <text>&xxe</text>
         </message>
    """;

    @Test
    void fromXmlString_ParseRequestTest() throws XmlException {
        Message result = MessageUtils.fromXmlString(MESSAGE_REQUEST);
        assertNotNull(result);
        assertNotNull(result.getTimestamp());
        assertNotNull(result.getRequest());
        assertEquals("2019-12-11 15:33:00", result.getTimestamp().format(MessageUtils.DATE_TIME_FORMATTER));
        assertEquals("username", result.getRequest().getUser());
        assertEquals("Some message text", result.getRequest().getText());
    }

    @Test
    void fromXmlString_ParseResponseTest() throws XmlException {
        Message result = MessageUtils.fromXmlString(MESSAGE_RESPONSE);
        assertNotNull(result);
        assertNotNull(result.getTimestamp());
        assertNotNull(result.getResponse());
        assertNotNull(result.getResponse().getStatus());
        assertEquals("2019-12-11 15:34:00", result.getTimestamp().format(MessageUtils.DATE_TIME_FORMATTER));
        assertEquals(0, result.getResponse().getStatus().getCode());
        assertEquals("success", result.getResponse().getStatus().getReason());
    }

    @Test
    void fromXmlString_ParseCorruptedMessage() {
        assertThrows(XmlException.class, () -> MessageUtils.fromXmlString(CORRUPTED_MESSAGE));
    }

    @Test
    void fromXmlString_ParseCombinedMessage() {
        assertThrows(IllegalStateException.class, () -> MessageUtils.fromXmlString(COMBINED_MESSAGE));
    }

    @Test
    void toXmlString_SerializeRequestTest() {
        ZonedDateTime ts = ZonedDateTime.parse("2019-12-11 15:33:00", MessageUtils.DATE_TIME_FORMATTER);
        Message request = Message.builder().timestamp(ts).request(new Request("username", "Some message text")).build();

        assertEquals(MESSAGE_REQUEST, MessageUtils.toXmlString(request));
    }

    @Test
    void toXmlString_SerializeResponseTest() {
        ZonedDateTime ts = ZonedDateTime.parse("2019-12-11 15:34:00", MessageUtils.DATE_TIME_FORMATTER);
        Message response = Message.builder().timestamp(ts).response(new Response(new Status((byte) 0, "success"))).build();

        assertEquals(MESSAGE_RESPONSE, MessageUtils.toXmlString(response));
    }

    @Test
    void fromXmlString_XXEInjectionTest() {
        assertThrows(XmlException.class, () -> MessageUtils.fromXmlString(XXE_MESSAGE));
    }

}