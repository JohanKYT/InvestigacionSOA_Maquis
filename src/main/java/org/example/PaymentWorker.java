package org.example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.rabbitmq.client.*;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;

public class PaymentWorker {

    public static void main(String[] argv) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        Map<String, Object> args = new HashMap<>();
        args.put("x-dead-letter-exchange", AppConfig.DLQ_EXCHANGE);
        args.put("x-dead-letter-routing-key", "dead");
        channel.queueDeclare(AppConfig.MAIN_QUEUE, true, false, false, args);

        System.out.println(" [*] PaymentWorker esperando pagos...");

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
            long deliveryTag = delivery.getEnvelope().getDeliveryTag();

            // Lógica de reintentos
            Map<String, Object> headers = delivery.getProperties().getHeaders();
            int retryCount = 0;
            if (headers != null && headers.containsKey("x-retries")) {
                retryCount = (int) headers.get("x-retries");
            }

            System.out.println("Procesando Pedido... Intento: " + (retryCount + 1));

            // Simulación de fallo (50%)
            boolean paymentSuccess = new Random().nextBoolean();

            if (paymentSuccess) {
                System.out.println("PAGO EXITOSO.");
                channel.basicAck(deliveryTag, false);
                forwardToEmailQueue(channel, message);
            } else {
                System.err.println("FALLO EN PAGO.");
                if (retryCount < 3) {
                    System.out.println("Reintentando...");
                    AMQP.BasicProperties props = new AMQP.BasicProperties.Builder()
                            .headers(Map.of("x-retries", retryCount + 1))
                            .build();
                    channel.basicPublish("", AppConfig.MAIN_QUEUE, props, delivery.getBody());
                    channel.basicAck(deliveryTag, false);
                } else {
                    System.err.println("Murió. Enviando a DLQ.");
                    channel.basicReject(deliveryTag, false);
                }
            }
        };

        channel.basicConsume(AppConfig.MAIN_QUEUE, false, deliverCallback, consumerTag -> { });
    }

    private static void forwardToEmailQueue(Channel channel, String jsonMessage) throws IOException {
        JsonObject jsonObject = new Gson().fromJson(jsonMessage, JsonObject.class);
        jsonObject.addProperty("paymentStatus", "PAID");
        channel.queueDeclare("email_queue", false, false, false, null);
        channel.basicPublish("", "email_queue", null, new Gson().toJson(jsonObject).getBytes());
    }
}