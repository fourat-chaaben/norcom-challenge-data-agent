package de.norcom;

import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.TimeoutException;

public class App {
    private static final Logger logger = LoggerFactory.getLogger(App.class);

    public static void main(String[] args) {
        // 1. Einfaches Argument Parsing
        if (args.length < 1) {
            logger.error("Bitte geben Sie ein Verzeichnis an: java -jar app.jar <Directory> [Host] [Queue]");
            System.exit(1);
        }

        String dirPath = args[0];
        String host = (args.length > 1) ? args[1] : "localhost";
        String queueName = (args.length > 2) ? args[2] : "file_queue";

        Path startPath = Paths.get(dirPath);

        if (!Files.exists(startPath) || !Files.isDirectory(startPath)) {
            logger.error("Das Verzeichnis existiert nicht: {}", dirPath);
            System.exit(1);
        }

        // 2. RabbitMQ Verbindung aufbauen
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(host);
        factory.setUsername("chaaben");     // Sollte idealerweise aus Env-Vars kommen
        factory.setPassword("123456");

        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {

            logger.info("Verbindung zu RabbitMQ ({}) hergestellt.", host);

            // Queue deklarieren (durable = true, damit sie Neustarts überlebt)
            channel.queueDeclare(queueName, true, false, false, null);

            // 3. Scan starten
            logger.info("Starte Scan für: {}", startPath);
            FileWalker walker = new FileWalker(channel, queueName);
            Files.walkFileTree(startPath, walker);

            logger.info("Scan abgeschlossen. {} Dateien verarbeitet.", walker.getCount());

        } catch (Exception e) {
            logger.error("Kritischer Fehler: ", e);
        }
    }
}