package com.dleschev.service;

import com.dleschev.model.Message;
import com.dleschev.model.Request;
import com.dleschev.repository.MessageRepository;
import com.dleschev.repository.MessageSQLiteRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class MessageServiceConcurrentTest {

    private MessageRepository testRepo;
    private MessageService messageService;

    @BeforeEach
    void setUp() {
        testRepo = new MessageSQLiteRepository("jdbc:sqlite:test.db");
        messageService = new MessageServiceImpl(testRepo, List.of("редиска", "выхухоль", "балда"));
    }

    @AfterEach
    void tearDown() {
        testRepo = null;
        messageService = null;
        try {
            Files.delete(Path.of("test.db"));
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Test
    void messageServiceConcurrentTest() {
        List<Thread> testThreads = getThreads(messageService);
        try {
            for (Thread thread : testThreads) {
                thread.join();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        Set<String> userNames = new HashSet<>();
        for (int i = 0; i < testThreads.size(); i++) {
            var entity = testRepo.find((long) (i + 1));
            assertNotNull(entity);
            assertNotNull(entity.getUser());
            if (userNames.contains(entity.getUser())) {
                fail("Unexpected username duplicate");
            } else {
                userNames.add(entity.getUser());
            }
        }
    }

    private static List<Thread> getThreads(MessageService messageService) {
        List<Thread> testThreads = new ArrayList<>();
        for (int i = 0; i < 10000; i++) {
            int finalI = i;
            Thread thread = new Thread(() -> {
                try {
                    String userName = "testUser#" + finalI;
                    Message message = Message.builder().timestamp(ZonedDateTime.now()).request(new Request(userName, "Hello From " + userName + ", редиска!")).build();
                    Message response = messageService.processMessage(message);
                    assertNotNull(response);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            thread.start();
            testThreads.add(thread);
        }
        return testThreads;
    }

}

