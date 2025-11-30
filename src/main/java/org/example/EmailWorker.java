package org.example;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.rabbitmq.client.*;
import java.nio.charset.StandardCharsets;

public class EmailWorker {
    public static void main(String[] argv) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost");
        Connection connection = factory.newConnection();
        Channel channel = connection.createChannel();

        channel.queueDeclare("email_queue", false, false, false, null);
        System.out.println(" [*] EmailWorker listo.");

        DeliverCallback deliverCallback = (consumerTag, delivery) -> {
            String message = new String(delivery.getBody(), StandardCharsets.UTF_8);
            JsonObject json = new Gson().fromJson(message, JsonObject.class);

            if ("PAID".equals(json.get("paymentStatus").getAsString())) {
                System.out.println(" [Email] Enviando correo a " + json.get("customerEmail").getAsString());
            }
            channel.basicAck(delivery.getEnvelope().getDeliveryTag(), false);
        };

        channel.basicConsume("email_queue", false, deliverCallback, consumerTag -> { });
    }
}