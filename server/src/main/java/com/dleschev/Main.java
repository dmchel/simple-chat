package com.dleschev;

import com.dleschev.network.TCPServer;
import com.dleschev.network.handlers.TextMessageHandler;
import com.dleschev.repository.MessageSQLiteRepository;
import com.dleschev.service.MessageService;
import com.dleschev.service.MessageServiceImpl;
import com.dleschev.util.EnvironmentUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Main {
    private static final Logger LOG = LogManager.getLogger(Main.class);

    static void main() {
        String badWordsFile = EnvironmentUtils.getEnvOrDefault("BAD_WORDS_FILE", "bad_words.txt");
        String dbUrl = EnvironmentUtils.getEnvOrDefault("DB_URL", "jdbc:sqlite:chat.db");

        MessageSQLiteRepository messageRepository = new MessageSQLiteRepository(dbUrl);
        MessageService messageService = new MessageServiceImpl(messageRepository, readBadWords(badWordsFile));

        TCPServer tcpServer = new TCPServer(EnvironmentUtils.getServerPort());

        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            LOG.info("Executing shutdown hook...");
            tcpServer.shutdown();
            messageRepository.releaseConnection();
        }));
        tcpServer.setHandler(new TextMessageHandler(messageService));
        tcpServer.listenAndServe();
    }

    private static List<String> readBadWords(String fileName) {
        try {
            return Files.readAllLines(Path.of(fileName), StandardCharsets.UTF_8);
        } catch (IOException e) {
            LOG.warn("Failed to read bad words from file: {}.", fileName, e);
        }
        return getBadWordsFromResources(fileName);
    }

    private static List<String> getBadWordsFromResources(String name) {
        try (InputStream is = Main.class.getClassLoader().getResourceAsStream(name)) {
            if (is == null) {
                return Collections.emptyList();
            }
            try (BufferedReader br = new BufferedReader(new InputStreamReader(is))) {
                List<String> badWords = new ArrayList<>();
                String line;
                while ((line = br.readLine()) != null) {
                    badWords.add(line);
                }
                return badWords;
            }
        } catch (IOException e) {
            LOG.warn("Failed to read bad words from classpath: {}.", name, e);
            return Collections.emptyList();
        }
    }

}
