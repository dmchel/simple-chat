package com.dleschev.repository;

import com.dleschev.repository.entity.MessageEntity;

public interface MessageRepository {

     MessageEntity save(MessageEntity message) throws StorageException;
     MessageEntity find(Long id) throws StorageException;

}
