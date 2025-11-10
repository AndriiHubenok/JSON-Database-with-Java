package org.example.server;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.net.Socket;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ServerDBIntegrationTest {

    private static final int PORT = 1337;
    private static ServerDB server;

    @BeforeAll
    static void startServer() {
        new Thread(() -> {
            server = new ServerDB();
            server.launch();
        }).start();

        // Give server a moment to start
        try {
            Thread.sleep(500);
        } catch (InterruptedException ignored) {}
    }

    @Test
    void testMultipleClientsSimultaneously() throws Exception {
        int clientCount = 8;
        ExecutorService executor = Executors.newFixedThreadPool(clientCount);
        CountDownLatch latch = new CountDownLatch(clientCount);

        for (int i = 0; i < clientCount; i++) {
            int id = i;
            executor.submit(() -> {
                try (Socket socket = new Socket("127.0.0.1", PORT);
                     DataOutputStream output = new DataOutputStream(socket.getOutputStream());
                     DataInputStream input = new DataInputStream(socket.getInputStream())) {

                    String msg = String.format("{\"type\":\"set\",\"key\":\"k%d\",\"value\":\"v%d\"}", id, id);
                    output.writeUTF(msg);

                    String response = input.readUTF();
                    assertTrue(response.contains("OK"), "Bad response: " + response);

                } catch (Exception e) {
                    throw new RuntimeException(e);
                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();
    }
}
