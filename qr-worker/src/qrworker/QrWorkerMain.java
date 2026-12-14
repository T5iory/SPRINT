package qrworker;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.client.j2se.MatrixToImageWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import com.rabbitmq.client.DefaultConsumer;
import com.rabbitmq.client.Envelope;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Programme autonome : ecoute RabbitMQ en continu, genere le QR code
 * PNG du patient et l'ecrit dans le dossier qrcodes/ partage avec Tomcat.
 *
 * Config (variables d'environnement) :
 *   RABBIT_HOST (defaut localhost), RABBIT_PORT (5672),
 *   RABBIT_USER / RABBIT_PASSWORD (guest/guest)
 *   QR_OUTPUT_DIR  : dossier principal (defaut: dossier qrcodes/ du webapp deployee)
 *   QR_MIRROR_DIR  : copie optionnelle (defaut: test/WEB-INF/qrcodes du projet)
 */
public class QrWorkerMain {

    public static final String EXCHANGE = "patient.qr.exchange";
    public static final String ROUTING_KEY = "qr.patient.create";
    public static final String QUEUE = "qr.patient.queue";

    private static final Pattern ID_PATTERN = Pattern.compile("\"patientId\"\\s*:\\s*(\\d+)");
    private static final Pattern URL_PATTERN = Pattern.compile("\"qrUrl\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");
    private static final Pattern FILE_PATTERN = Pattern.compile("\"fileName\"\\s*:\\s*\"((?:\\\\.|[^\"\\\\])*)\"");

    public static void main(String[] args) throws Exception {
        Path outputDir = resolveOutputDir();
        Path mirrorDir = resolveMirrorDir(outputDir);
        Files.createDirectories(outputDir);

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(env("RABBIT_HOST", "localhost"));
        factory.setPort(Integer.parseInt(env("RABBIT_PORT", "5672")));
        factory.setUsername(env("RABBIT_USER", "guest"));
        factory.setPassword(env("RABBIT_PASSWORD", "guest"));
        factory.setAutomaticRecoveryEnabled(true);

        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        channel.exchangeDeclare(EXCHANGE, "direct", true);
        channel.queueDeclare(QUEUE, true, false, false, null);
        channel.queueBind(QUEUE, EXCHANGE, ROUTING_KEY);
        channel.basicQos(1);

        System.out.println("[QR-WORKER] Connecte a RabbitMQ "
                + factory.getHost() + ":" + factory.getPort() + ", ecoute la queue '" + QUEUE + "'");
        System.out.println("[QR-WORKER] Dossier de sortie qrcodes : " + outputDir.toAbsolutePath());

        channel.basicConsume(QUEUE, false, new DefaultConsumer(channel) {
            @Override
            public void handleDelivery(String consumerTag, Envelope envelope,
                                       AMQP.BasicProperties properties, byte[] body) throws IOException {
                long tag = envelope.getDeliveryTag();
                String json = new String(body, StandardCharsets.UTF_8);
                try {
                    String fileName = extractFileName(json);
                    String qrUrl = extract(URL_PATTERN, json);
                    if (qrUrl == null || qrUrl.isBlank()) {
                        throw new IllegalArgumentException("qrUrl absent du message: " + json);
                    }
                    generatePng(qrUrl, outputDir.resolve(fileName));
                    if (mirrorDir != null) {
                        Files.createDirectories(mirrorDir);
                        Files.copy(outputDir.resolve(fileName), mirrorDir.resolve(fileName),
                                StandardCopyOption.REPLACE_EXISTING);
                    }
                    channel.basicAck(tag, false);
                    System.out.println("[QR-WORKER] OK patient=" + extract(ID_PATTERN, json)
                            + " qrcode=" + outputDir.resolve(fileName).toAbsolutePath()
                            + " contenu=" + qrUrl);
                } catch (IllegalArgumentException e) {
                    channel.basicNack(tag, false, false);
                    System.err.println("[QR-WORKER] Message invalide rejete: " + e.getMessage());
                } catch (Exception e) {
                    channel.basicNack(tag, false, false);
                    System.err.println("[QR-WORKER] Echec generation: " + e.getMessage());
                }
            }
        });

        System.out.println("[QR-WORKER] En attente de messages... (Ctrl+C pour arreter)");
        Object lock = new Object();
        synchronized (lock) {
            lock.wait();
        }
    }

    static void generatePng(String qrUrl, Path file) throws Exception {
        Files.createDirectories(file.getParent());
        QRCodeWriter writer = new QRCodeWriter();
        BitMatrix matrix = writer.encode(qrUrl, BarcodeFormat.QR_CODE, 280, 280);
        MatrixToImageWriter.writeToPath(matrix, "PNG", file);
    }

    static String extractFileName(String json) {
        String raw = extract(FILE_PATTERN, json);
        String id = extract(ID_PATTERN, json);
        String fallback = "patient-" + (id == null ? "?" : id) + ".png";
        if (raw == null) return fallback;
        String clean = Path.of(unescape(raw)).getFileName().toString();
        return clean.matches("patient-\\d+\\.png") ? clean : fallback;
    }

    static String extract(Pattern pattern, String json) {
        Matcher m = pattern.matcher(json);
        return m.find() ? m.group(1) : null;
    }

    static String unescape(String s) {
        return s.replace("\\\"", "\"").replace("\\\\", "\\")
                .replace("\\n", "\n").replace("\\r", "\r").replace("\\/", "/");
    }

    static Path resolveOutputDir() {
        String v = env("QR_OUTPUT_DIR", "");
        if (!v.isBlank()) return Path.of(v);
        Path tomcat = Path.of("/home/tsiory/Bureau/programmation/JSP/tomcat/tomcat/webapps/sprint1/qrcodes");
        if (Files.isDirectory(tomcat.getParent())) return tomcat;
        return Path.of("test/WEB-INF/qrcodes");
    }

    static Path resolveMirrorDir(Path outputDir) {
        String v = env("QR_MIRROR_DIR", "");
        if (!v.isBlank()) return Path.of(v).equals(outputDir) ? null : Path.of(v);
        Path project = Path.of("test/WEB-INF/qrcodes");
        return project.toAbsolutePath().equals(outputDir.toAbsolutePath()) ? null : project;
    }

    static String env(String name, String defaultValue) {
        String v = System.getenv(name);
        return (v == null || v.isBlank()) ? defaultValue : v;
    }
}
