package qrworker;

import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;

import java.nio.charset.StandardCharsets;

/**
 * Petit producteur de test : publie un message QR dans RabbitMQ
 * SANS passer par le formulaire web.
 * Usage : java qrworker.TestProducerMain <patientId> <qrUrl>
 * Ex.   : java qrworker.TestProducerMain 999 http://localhost:8080/sprint1/patient/qr-details?id=999
 */
public class TestProducerMain {

    public static void main(String[] args) throws Exception {
        if (args.length < 2) {
            System.err.println("Usage: TestProducerMain <patientId> <qrUrl>");
            System.exit(1);
        }
        int patientId = Integer.parseInt(args[0]);
        String qrUrl = args[1];
        String json = "{"
                + "\"patientId\":" + patientId + ","
                + "\"nom\":\"Test\","
                + "\"prenom\":\"RabbitMQ\","
                + "\"cin\":\"TEST" + patientId + "\","
                + "\"qrUrl\":\"" + qrUrl.replace("\\", "\\\\").replace("\"", "\\\"") + "\","
                + "\"fileName\":\"patient-" + patientId + ".png\""
                + "}";

        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost(env("RABBIT_HOST", "localhost"));
        factory.setPort(Integer.parseInt(env("RABBIT_PORT", "5672")));
        factory.setUsername(env("RABBIT_USER", "guest"));
        factory.setPassword(env("RABBIT_PASSWORD", "guest"));

        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {
            channel.exchangeDeclare(QrWorkerMain.EXCHANGE, "direct", true);
            channel.queueDeclare(QrWorkerMain.QUEUE, true, false, false, null);
            channel.queueBind(QrWorkerMain.QUEUE, QrWorkerMain.EXCHANGE, QrWorkerMain.ROUTING_KEY);
            AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
                    .contentType("application/json").deliveryMode(2).build();
            channel.basicPublish(QrWorkerMain.EXCHANGE, QrWorkerMain.ROUTING_KEY, props,
                    json.getBytes(StandardCharsets.UTF_8));
            System.out.println("[TEST-PRODUCER] Message envoye: " + json);
        }
    }

    static String env(String name, String defaultValue) {
        String v = System.getenv(name);
        return (v == null || v.isBlank()) ? defaultValue : v;
    }
}
