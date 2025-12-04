# Data Ingestion Agent (RabbitMQ)

Eine robuste Java-Applikation, die ein lokales Dateisystem rekursiv durchsucht und Metadaten jeder Datei als JSON-Nachricht an eine RabbitMQ-Queue sendet.

Die Lösung basiert auf **Java (NIO.2)** für effizientes I/O und **Docker** für eine reproduzierbare Infrastruktur.

---

## 🚀 1. Wie wird das Programm gestartet?

Das Programm ist als eigenständiges "Fat JAR" konzipiert. Es benötigt eine laufende RabbitMQ-Instanz.

### Schritt A: Infrastruktur starten (RabbitMQ)
Im Projektverzeichnis befindet sich eine `docker-compose.yml`, die RabbitMQ vorkonfiguriert bereitstellt.

```bash
docker compose up -d
````

*Warten Sie kurz, bis der Container `norcom_rabbitmq` gestartet ist.*

### Schritt B: Programm bauen

Das Projekt wird mit Maven gebaut. Führen Sie im Hauptverzeichnis aus:

```bash
mvn clean package
```

*Dies erstellt die ausführbare Datei unter `target/file-scanner-1.0-SNAPSHOT.jar`.*

### Schritt C: Programm ausführen

Starten Sie den Agenten über die Kommandozeile. Erfordert Java 17+.

```bash
# Beispiel: Scannt das aktuelle Verzeichnis (.)
java -jar target/file-scanner-1.0-SNAPSHOT.jar .
```

-----

## ⚙️ 2. Welche Konfiguration oder Parameter sind erforderlich?

Das Programm akzeptiert Argumente direkt über die Kommandozeile beim Start.

**Syntax:**
`java -jar app.jar <VERZEICHNIS> [HOST] [QUEUE]`

| Parameter | Position | Beschreibung | Pflicht? | Standardwert |
| :--- | :--- | :--- | :--- | :--- |
| **Verzeichnis** | 1 | Der Pfad zum Ordner, der gescannt werden soll (z.B. `.` oder `C:\Windows\Logs`). | **JA** | - |
| **Host** | 2 | Hostname/IP der RabbitMQ Instanz. | Nein | `localhost` |
| **Queue** | 3 | Name der Ziel-Queue. | Nein | `file_queue` |

**Beispiele:**

* **Minimal (Standard):**
  `java -jar target/file-scanner-1.0-SNAPSHOT.jar ./src`
  *(Nutzt localhost und file\_queue)*

* **Custom (Vollständig):**
  `java -jar target/file-scanner-1.0-SNAPSHOT.jar C:\Daten 192.168.1.5 my_custom_queue`

-----

## ✅ 3. Wie können die gesendeten Nachrichten überprüft werden?

Die RabbitMQ-Instanz verfügt über ein Management-Interface.

1.  Öffnen Sie im Browser: **http://localhost:15672**
2.  Loggen Sie sich ein:
    * **User:** `chaaben`
    * **Password:** `123456`
3.  Navigieren Sie zum Reiter **"Queues"**.
4.  Klicken Sie auf die Queue **`file_queue`**.
5.  Klappen Sie den Bereich **"Get messages"** auf.
6.  Klicken Sie auf den Button **"Get Message(s)"**.

Sie sehen nun den JSON-Payload der verarbeiteten Dateien, z.B.:

```json
{
    "filename": "App.java",
    "path": "C:\\Projekt\\src\\main\\java\\com\\norcom\\App.java",
    "size_bytes": 1450,
    "created": "2025-12-04T10:00:00Z"
}
```
