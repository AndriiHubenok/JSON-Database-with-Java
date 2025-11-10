package org.example.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import static org.junit.jupiter.api.Assertions.*;

class DatabaseServiceConcurrencyTest {

    private DatabaseService db;

    @BeforeEach
    void setUp() {
        db = new DatabaseService();
    }

    @Test
    void testConcurrentWritesAndReads() throws InterruptedException {
        int threadCount = 10;
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);

        for (int i = 1; i < threadCount + 1; i++) {
            int index = i;
            executor.submit(() -> {
                try {
                    // simulate concurrent writes
                    db.set("key" + index, "value" + index);

                    // simulate concurrent reads
                    String json = db.get("key" + index);
                    assertTrue(json.contains("OK"));

                } finally {
                    latch.countDown();
                }
            });
        }

        latch.await();
        executor.shutdown();

        // check that all keys were written
        for (int i = 1; i < threadCount + 1; i++) {
            String response = db.get("key" + i);
            assertTrue(response.contains("value" + i), "Missing or corrupted value for key" + i);
        }
    }
}
