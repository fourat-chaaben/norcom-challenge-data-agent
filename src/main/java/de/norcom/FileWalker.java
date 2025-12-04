package de.norcom;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileVisitResult;
import java.nio.file.Path;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashMap;
import java.util.Map;

public class FileWalker extends SimpleFileVisitor<Path> {
    private final Logger logger = LoggerFactory.getLogger(FileWalker.class);
    private final Channel channel;
    private final String queueName;
    private final ObjectMapper objectMapper; // Für JSON Konvertierung
    private int count = 0;

    public FileWalker(Channel channel, String queueName) {
        this.channel = channel;
        this.queueName = queueName;
        this.objectMapper = new ObjectMapper();
    }

    public int getCount() {
        return count;
    }

    @Override
    public FileVisitResult visitFile(Path file, BasicFileAttributes attrs) {
        try {
            // Payload bauen
            Map<String, Object> message = new HashMap<>();
            message.put("filename", file.getFileName().toString());
            message.put("path", file.toAbsolutePath().toString());
            message.put("size_bytes", attrs.size());
            message.put("created", attrs.creationTime().toString());
            message.put("last_modified", attrs.lastModifiedTime().toString());

            // Nach JSON konvertieren
            String jsonBody = objectMapper.writeValueAsString(message);

            // Senden (Persistent)
            channel.basicPublish("", queueName,
                    new AMQP.BasicProperties.Builder()
                            .contentType("application/json")
                            .deliveryMode(2) // 2 = Persistent
                            .build(),
                    jsonBody.getBytes(StandardCharsets.UTF_8));

            count++;
            if (count % 100 == 0) {
                logger.info("{} Dateien gesendet...", count);
            }

        } catch (IOException e) {
            logger.error("Fehler beim Senden der Datei {}: {}", file, e.getMessage());
        }
        return FileVisitResult.CONTINUE;
    }

    @Override
    public FileVisitResult visitFileFailed(Path file, IOException exc) {
        // Hier fangen wir PermissionErrors ab, damit das Programm nicht abstürzt!
        logger.warn("Zugriff verweigert auf: {} ({})", file, exc.getClass().getSimpleName());
        return FileVisitResult.CONTINUE; // Trotz Fehler weitermachen
    }
}
