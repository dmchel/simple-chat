package com.dleschev;

import com.dleschev.model.Message;
import com.dleschev.model.Request;
import com.dleschev.network.TCPReader;
import com.dleschev.network.TCPWriter;
import com.dleschev.util.EnvironmentUtils;
import com.dleschev.util.MessageUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.xmlbeans.XmlException;

import java.io.*;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.ZonedDateTime;


public class Main {

    private static final Logger LOG = LogManager.getLogger(Main.class);
    private static final int SOCKET_TIMEOUT_MS = 10_000;

    static void main() {
        String userName = System.getProperty("user.name");
        if (userName == null || userName.isBlank()) {
            userName = "defaultUser";
        }
        String host = EnvironmentUtils.getEnvOrDefault("CHAT_HOST", "127.0.0.1");

        try (Socket socket = new Socket(host, EnvironmentUtils.getServerPort())) {
            socket.setSoTimeout(SOCKET_TIMEOUT_MS);
            socket.setKeepAlive(true);
            socket.setTcpNoDelay(true);
            processSocket(userName, socket);
        } catch (IOException e) {
            LOG.error("Failed to establish server connection", e);
            System.exit(1);
        } catch (InterruptedException e) {
            LOG.info("Socket thread interrupted");
            Thread.currentThread().interrupt();
        }
    }

    private static void processSocket(String userName, Socket socket) throws InterruptedException {
        while (true) {
            IO.println();
            IO.println("Enter command: ");
            String input = IO.readln();
            if (input.equals("-h")) {
                IO.println("Exit");
                System.exit(0);
            } else if (input.startsWith("-m")) {
                if (!handleMessageCommand(userName, input.substring(3), socket)) {
                    System.exit(2);
                }
            } else {
                IO.println("Unknown command: " + input);
                IO.println();
                printHelp();
            }
        }
    }

    private static boolean handleMessageCommand(String userName, String text, Socket socket) throws InterruptedException {
        Message message = Message.builder().timestamp(ZonedDateTime.now()).request(new Request(userName, text)).build();
        try {
            sendMessage(message, socket);
        } catch (IOException e) {
            LOG.error("Failed to send message to server", e);
            return false;
        }
        return true;
    }

    private static void sendMessage(Message message, Socket socket) throws IOException, InterruptedException {
        String xmlString = MessageUtils.toXmlString(message);
        byte[] bytes = xmlString.getBytes(StandardCharsets.UTF_8);

        TCPWriter tcpWriter = new TCPWriter(socket.getOutputStream());
        Thread readingThread = getReadingThread(socket);
        readingThread.start();
        tcpWriter.write((byte) 'T', bytes.length, bytes);
        IO.println(">> " + message.getRequest().getText());
        LOG.info("Message sent: {}", xmlString);

        if (!readingThread.join(Duration.ofSeconds(15))) {
            readingThread.interrupt();
            LOG.info("Reading thread interrupted");
        }
    }

    private static Thread getReadingThread(Socket socket) {
        return new Thread(() -> {
            try {
                TCPReader request = new TCPReader(socket.getInputStream());
                if (request.getDataType() == 'T') {
                    String xmlString = new String(request.getData(), StandardCharsets.UTF_8);
                    LOG.info("Server response: {}", xmlString);
                    printServerResponse(MessageUtils.fromXmlString(xmlString));
                } else {
                    LOG.error("Unexpected server response: {} {} {}", request.getDataType(), request.getLength(), request.getData());
                }
            } catch (IOException e) {
                LOG.error("Reading thread failed", e);
                if (e instanceof EOFException eof) {
                    try {
                        socket.close();
                    } catch (IOException ex) {
                        LOG.warn("Failed to close socket.", ex);
                    }
                    System.exit(2);
                }
            } catch (XmlException e) {
                LOG.error("Couldn't parse server response", e);
            }
        });
    }

    private static void printHelp() {
        IO.println("Available commands: ");
        IO.println("-m <message_text> -- send new message to server");
        IO.println("-h -- exit");
    }

    private static void printServerResponse(Message message) {
        IO.println(String.format("<< %s %d - %s", message.getTimestamp().format(MessageUtils.DATE_TIME_FORMATTER),
                message.getResponse().getStatus().getCode(), message.getResponse().getStatus().getReason()));
    }

}
