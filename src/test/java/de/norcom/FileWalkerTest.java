package de.norcom;

import com.rabbitmq.client.Channel;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

class FileWalkerTest {

    @Test
    void testFileWalkingAndPublishing() throws IOException {
        // 1. SETUP: Wir erstellen eine temporäre Ordnerstruktur
        Path tempDir = Files.createTempDirectory("test-scan");
        Path tempFile = Files.createTempFile(tempDir, "testfile", ".txt");

        // 2. MOCKING: Wir simulieren den RabbitMQ Channel
        // (Wir wollen keine echte Verbindung für einen Unit Test)
        Channel mockChannel = Mockito.mock(Channel.class);
        String queueName = "test-queue";

        // 3. EXECUTION: Wir starten den Walker
        FileWalker walker = new FileWalker(mockChannel, queueName);
        Files.walkFileTree(tempDir, walker);

        // 4. VERIFICATION:
        // Wurde eine Datei gefunden?
        // Hinweis: createTempFile erstellt eine leere Datei.
        assertEquals(1, walker.getCount(), "Es sollte genau 1 Datei gefunden werden");

        // Wurde channel.basicPublish() genau 1x aufgerufen?
        verify(mockChannel, times(1)).basicPublish(
                eq(""),             // Exchange
                eq(queueName),      // Routing Key
                any(),              // Properties (uns egal für den Test)
                any()               // Body (uns egal für den Test)
        );

        // Aufräumen
        Files.delete(tempFile);
        Files.delete(tempDir);
    }
}