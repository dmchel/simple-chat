package com.dleschev.repository;

import com.dleschev.repository.entity.MessageEntity;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

public class MessageInMemoryRepository implements MessageRepository {

    private final AtomicLong lastUsedMessageId = new AtomicLong();
    private final Map<Long, MessageEntity> messages = new ConcurrentHashMap<>();

    @Override
    public MessageEntity save(MessageEntity message) {
        if (message == null) {
            return null;
        }
        message.setId(lastUsedMessageId.incrementAndGet());
        messages.putIfAbsent(message.getId(), message);
        return message;
    }

    @Override
    public MessageEntity find(Long id) throws StorageException {
        MessageEntity entity = messages.get(id);
        if (entity == null) {
            throw new StorageException("Entity doesn't exist");
        }
        return entity;
    }

}
