package com.dleschev.network;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.EOFException;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class TCPServer {

    private static final Logger LOG = LogManager.getLogger(TCPServer.class);
    private final int port;
    private final ExecutorService executor;
    private volatile boolean isShutdown;
    private Handler handler;

    public TCPServer(int port) {
        this.port = port;
        this.executor = Executors.newVirtualThreadPerTaskExecutor();
    }

    public void setHandler(Handler handler) {
        this.handler = handler;
    }

    public void listenAndServe() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            LOG.info("Server listening on port {}", port);
            while (!isShutdown) {
                final Socket socket = serverSocket.accept();
                socket.setTcpNoDelay(true);
                executor.submit(() -> handleSocket(socket));
            }
        } catch (Exception e) {
            LOG.error("TCP server failed on port {}.", port, e);
        }
        LOG.info("Server stopped listening on port {}", port);
    }

    public void shutdown() {
        boolean isTerminated = false;
        isShutdown = true;
        try {
            this.executor.shutdown();
            isTerminated = this.executor.awaitTermination(5, TimeUnit.SECONDS);
        } catch (InterruptedException e) {
            // no-op
        }
        if (!isTerminated) {
            this.executor.shutdownNow();
        }
    }

    private void handleSocket(Socket socket) {
        LOG.info("Socket opened with remote address {}", socket.getInetAddress());
        try {
            while (!isShutdown) {
                LOG.info("Waiting for request...");
                TCPReader request = new TCPReader(socket.getInputStream());
                TCPWriter response = new TCPWriter(socket.getOutputStream());
                if (handler != null) {
                    handler.handle(response, request);
                }
            }
        } catch (Exception e) {
            if (e instanceof EOFException ) {
                LOG.info("Socket closed {}", socket.getInetAddress());
            } else {
                LOG.error("Socket terminated", e);
            }
        } finally {
            try {
                socket.close();
            } catch (IOException e) {
                LOG.error("Failed to close socket {}", socket.getInetAddress(), e);
            }
        }
    }

}
