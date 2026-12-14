package itu.webdynamique.app.service;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import itu.webdynamique.app.model.Patient;

import java.nio.charset.StandardCharsets;

public class QrMessageProducer {

    public static final String EXCHANGE = "patient.qr.exchange";
    public static final String ROUTING_KEY = "qr.patient.create";
    public static final String QUEUE = "qr.patient.queue";

    public void publish(Patient patient, String qrUrl) {
        String message = toJson(patient, qrUrl);
        try (Connection connection = newConnection();
             Channel channel = connection.createChannel()) {
            declareTopology(channel);
            AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
                    .contentType("application/json")
                    .deliveryMode(2)
                    .build();
            channel.basicPublish(EXCHANGE, ROUTING_KEY, props,
                    message.getBytes(StandardCharsets.UTF_8));
            System.out.println("[QR-PRODUCER] Message envoye a RabbitMQ: " + message);
        } catch (Exception e) {
            throw new RuntimeException("RabbitMQ indisponible, message QR non envoye: " + e.getMessage(), e);
        }
    }

    static void declareTopology(Channel channel) throws Exception {
        channel.exchangeDeclare(EXCHANGE, "direct", true);
        channel.queueDeclare(QUEUE, true, false, false, null);
        channel.queueBind(QUEUE, EXCHANGE, ROUTING_KEY);
    }

    static Connection newConnection() throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(env("RABBIT_HOST", "localhost"));
        factory.setPort(Integer.parseInt(env("RABBIT_PORT", "5672")));
        factory.setUsername(env("RABBIT_USER", "guest"));
        factory.setPassword(env("RABBIT_PASSWORD", "guest"));
        factory.setAutomaticRecoveryEnabled(true);
        return factory.newConnection();
    }

    static String toJson(Patient p, String qrUrl) {
        return "{"
                + "\"patientId\":" + p.getId() + ","
                + "\"nom\":\"" + escape(p.getNom()) + "\","
                + "\"prenom\":\"" + escape(p.getPrenom()) + "\","
                + "\"cin\":\"" + escape(p.getCin()) + "\","
                + "\"qrUrl\":\"" + escape(qrUrl) + "\","
                + "\"fileName\":\"" + QrCodeService.fileName(p.getId()) + "\""
                + "}";
    }

    static String escape(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"")
                .replace("\n", "\\n").replace("\r", "\\r");
    }

    static String env(String name, String defaultValue) {
        String v = System.getenv(name);
        return (v == null || v.trim().isEmpty()) ? defaultValue : v;
    }
}
