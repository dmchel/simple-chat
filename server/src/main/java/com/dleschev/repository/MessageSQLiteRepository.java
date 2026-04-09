package com.dleschev.repository;

import com.dleschev.repository.entity.MessageEntity;
import com.dleschev.util.MessageUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.sql.*;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageSQLiteRepository implements MessageRepository {

    private static final Logger LOG = LogManager.getLogger(MessageSQLiteRepository.class);
    private static final String INSERT_MESSAGE_QUERY = "INSERT INTO messages(time, user, text, result) VALUES (?, ?, ?, ?) RETURNING *;";
    private static final String SELECT_MESSAGE_QUERY = "SELECT id, time, user, text, result FROM messages WHERE id = ?;";
    private final String dbUrl;
    private volatile Connection sharedConnection;

    public MessageSQLiteRepository(String dbUrl) {
        this.dbUrl = dbUrl;
        prepareStorage();
    }

    @Override
    public MessageEntity save(MessageEntity message) throws StorageException {
        try (PreparedStatement pstmt = getConnection().prepareStatement(INSERT_MESSAGE_QUERY)) {
            pstmt.setString(1, message.getTimestamp().format(MessageUtils.DATE_TIME_FORMATTER));
            pstmt.setString(2, message.getUser());
            pstmt.setString(3, message.getText());
            pstmt.setInt(4, message.getResult());
            try (ResultSet resultSet = pstmt.executeQuery()) {
                return scanMessages(resultSet).getFirst();
            }
        } catch (SQLException e) {
            throw new StorageException("Couldn't save message", e);
        }
    }

    @Override
    public MessageEntity find(Long id) throws StorageException {
        try (PreparedStatement pstmt = getConnection().prepareStatement(SELECT_MESSAGE_QUERY)) {
            pstmt.setLong(1, id);
            try (ResultSet resultSet = pstmt.executeQuery()) {
                List<MessageEntity> result = scanMessages(resultSet);
                if (result.isEmpty()) {
                    throw new StorageException("Entity doesn't exist");
                }
                return result.getFirst();
            }
        } catch (SQLException e) {
            throw new StorageException("Failed to get message", e);
        }
    }

    public void releaseConnection() {
        if (sharedConnection != null) {
            try {
                sharedConnection.close();
            } catch (SQLException e) {
                LOG.warn("Failed to close DB connection.", e);
            }
        }
    }

    private Connection getConnection() throws SQLException {
        if (sharedConnection == null) {
            synchronized (this) {
                if (sharedConnection == null) {
                    sharedConnection = DriverManager.getConnection(dbUrl);
                }
            }
        }
        return sharedConnection;
    }

    private void prepareStorage() {
        try {
            Connection connection = DriverManager.getConnection(dbUrl);
            final String createMessagesQuery = "CREATE TABLE IF NOT EXISTS messages (id INTEGER PRIMARY KEY, time TIME, user TEXT, text TEXT, result INTEGER);";
            try (Statement stmt = connection.createStatement()) {
                stmt.execute(createMessagesQuery);
            }
        } catch (SQLException e) {
            LOG.error("Failed to init message storage", e);
        }
    }

    private List<MessageEntity> scanMessages(ResultSet resultSet) throws SQLException {
        List<MessageEntity> resultList = new ArrayList<>();
        while (resultSet.next()) {
            resultList.add(MessageEntity.builder()
                    .timestamp(ZonedDateTime.parse(resultSet.getString("time"), MessageUtils.DATE_TIME_FORMATTER))
                    .user(resultSet.getString("user"))
                    .text(resultSet.getString("text"))
                    .result(resultSet.getInt("result")).build()
            );
        }
        return resultList;
    }

}
