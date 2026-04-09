package com.dleschev.service;

import com.dleschev.model.Message;
import com.dleschev.model.Request;
import com.dleschev.repository.MessageInMemoryRepository;
import com.dleschev.repository.MessageRepository;
import com.dleschev.repository.entity.MessageEntity;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.ZonedDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class MessageServiceImplTest {

    private MessageRepository testRepo;
    private MessageService messageService;

    @BeforeEach
    void setUp() {
        testRepo = new MessageInMemoryRepository();
        messageService = new MessageServiceImpl(testRepo, List.of("редиска", "выхухоль", "балда"));
    }

    @AfterEach
    void tearDown() {
        testRepo = null;
        messageService = null;
    }

    @Test
    void processGoodMessageTest() {
        Message message = Message.builder().timestamp(ZonedDateTime.now()).request(new Request("admin", "Привет, чат!")).build();
        Message result = messageService.processMessage(message);

        assertNotNull(result);
        assertNotNull(result.getResponse());
        assertEquals(0, result.getResponse().getStatus().getCode());
        assertEquals("success", result.getResponse().getStatus().getReason());

        MessageEntity entity = testRepo.find(1L);
        assertEquals(message.getRequest().getUser(), entity.getUser());
        assertEquals(message.getRequest().getText(), entity.getText());
        assertEquals(message.getTimestamp(), entity.getTimestamp());
        assertEquals(result.getResponse().getStatus().getCode(), entity.getResult());
    }

    @Test
    void processBadMessageTest() {
        Message message = Message.builder().timestamp(ZonedDateTime.now()).request(new Request("admin", "!Выхухоль! (или русская выхухоль, хохуля) — это уникальное реликтовое млекопитающее из семейства кротовых, ведущее полуводный образ жизни")).build();
        Message result = messageService.processMessage(message);

        assertNotNull(result);
        assertNotNull(result.getResponse());
        assertEquals(1, result.getResponse().getStatus().getCode());
        assertEquals("used inappropriate language", result.getResponse().getStatus().getReason());

        MessageEntity entity = testRepo.find(1L);
        assertEquals(message.getRequest().getUser(), entity.getUser());
        assertEquals(message.getRequest().getText(), entity.getText());
        assertEquals(message.getTimestamp(), entity.getTimestamp());
        assertEquals(result.getResponse().getStatus().getCode(), entity.getResult());
    }

    @Test
    void processEmptyMessageTest() {
        Message emptyMessage = Message.builder().timestamp(ZonedDateTime.now()).build();
        var exception = assertThrows(MessageProcessException.class, () -> messageService.processMessage(emptyMessage));
        assertEquals("Empty message", exception.getMessage());
    }

    @Test
    void processIncompleteMessageTest() {
        Message noUserMessage = Message.builder().timestamp(ZonedDateTime.now()).request(new Request("", "Привет, чат!")).build();
        var exception = assertThrows(MessageProcessException.class, () -> messageService.processMessage(noUserMessage));
        assertEquals("Incomplete request: text or username missing", exception.getMessage());

        Message noTextMessage = Message.builder().timestamp(ZonedDateTime.now()).request(new Request("admin", "")).build();
        exception = assertThrows(MessageProcessException.class, () -> messageService.processMessage(noTextMessage));
        assertEquals("Incomplete request: text or username missing", exception.getMessage());
    }

    @Test
    void processMessageWithoutTimestampTest() {
        Message message = Message.builder().request(new Request("admin", "Привет, чат!")).build();
        var exception = assertThrows(MessageProcessException.class, () -> messageService.processMessage(message));
        assertEquals("Invalid message: no timestamp", exception.getMessage());
    }

}