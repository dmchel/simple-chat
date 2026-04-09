package com.dleschev.service;

import com.dleschev.model.Message;
import com.dleschev.model.Response;
import com.dleschev.model.Status;
import com.dleschev.repository.MessageRepository;
import com.dleschev.repository.StorageException;
import com.dleschev.repository.entity.MessageEntity;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.time.ZonedDateTime;
import java.util.List;
import java.util.Set;

public class MessageServiceImpl implements MessageService {
    private static final Logger LOG = LogManager.getLogger(MessageServiceImpl.class);

    private final MessageRepository messageRepository;
    private final Set<String> badWords;

    public MessageServiceImpl(MessageRepository messageRepository, List<String> badWords) {
        if (LOG.isDebugEnabled()) {
            LOG.debug("Bad words: {}", badWords);
        }
        if (messageRepository == null) {
            throw new IllegalArgumentException("Repository must not be null.");
        }
        this.messageRepository = messageRepository;
        this.badWords = Set.copyOf(badWords);
    }

    @Override
    public Message processMessage(Message message) throws MessageProcessException {
        validateMessage(message);

        Response result;
        if (hasBadWords(message)) {
            result = new Response(new Status((byte) 0x1, "used inappropriate language"));
        } else {
            result = new Response(new Status((byte) 0x0, "success"));
        }
        saveMessage(message, result);

        return Message.builder().timestamp(ZonedDateTime.now()).response(result).build();
    }

    private void validateMessage(Message message) throws MessageProcessException {
        if (message.getTimestamp() == null) {
            throw new MessageProcessException("Invalid message: no timestamp");
        }
        if (message.getRequest() == null) {
            throw new MessageProcessException("Empty message");
        }
        if (message.getResponse() != null && message.getRequest() != null) {
            throw new MessageProcessException("Invalid message: contains both request and response");
        }
        if (message.getRequest() != null && (message.getRequest().getText() == null
                || message.getRequest().getText().isBlank()
                || message.getRequest().getUser() == null
                || message.getRequest().getUser().isBlank())) {
            throw new MessageProcessException("Incomplete request: text or username missing");
        }
    }

    private boolean hasBadWords(Message message) {
        if (badWords.isEmpty()) {
            return false;
        }
        String text = message.getRequest().getText();
        String[] words = text.trim().toLowerCase().split("\\s+");
        for (String word : words) {
            String cleanWord = word.replaceAll("[^\\p{IsAlphabetic}]", "");
            if (badWords.contains(cleanWord)) {
                return true;
            }
        }
        return false;
    }

    private void saveMessage(Message message, Response result) {
        MessageEntity entity = MessageEntity.builder()
                .timestamp(message.getTimestamp())
                .user(message.getRequest().getUser())
                .text(message.getRequest().getText())
                .result((int) result.getStatus().getCode()).build();

        MessageEntity savedEntity;
        try {
            savedEntity = messageRepository.save(entity);
            LOG.info(savedEntity);
        } catch (StorageException se) {
            throw new MessageProcessException("Couldn't save message", se);
        }
    }

}
