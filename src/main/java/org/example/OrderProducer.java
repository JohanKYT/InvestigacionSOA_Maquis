package org.example;

import com.google.gson.Gson;
import com.rabbitmq.client.Channel;
import com.rabbitmq.client.Connection;
import com.rabbitmq.client.ConnectionFactory;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class OrderProducer {
    public static void main(String[] argv) throws Exception {
        ConnectionFactory factory = new ConnectionFactory();
        factory.setHost("localhost"); // Asegúrate de tener RabbitMQ corriendo

        try (Connection connection = factory.newConnection();
             Channel channel = connection.createChannel()) {

            // Configurar DLQ (Dead Letter Queue)
            channel.exchangeDeclare(AppConfig.DLQ_EXCHANGE, "direct");
            channel.queueDeclare(AppConfig.DLQ_QUEUE, true, false, false, null);
            channel.queueBind(AppConfig.DLQ_QUEUE, AppConfig.DLQ_EXCHANGE, "dead");

            // Configurar Cola Principal
            Map<String, Object> args = new HashMap<>();
            args.put("x-dead-letter-exchange", AppConfig.DLQ_EXCHANGE);
            args.put("x-dead-letter-routing-key", "dead");

            channel.queueDeclare(AppConfig.MAIN_QUEUE, true, false, false, args);

            // Simular Pedido
            Map<String, Object> order = new HashMap<>();
            order.put("pedidoId", 101);
            order.put("paymentStatus", "PENDING");
            order.put("customerEmail", "profe@universidad.edu");

            String message = new Gson().toJson(order);

            channel.basicPublish("", AppConfig.MAIN_QUEUE, null, message.getBytes(StandardCharsets.UTF_8));
            System.out.println(" [x] Pedido ENVIADO: '" + message + "'");
        }
    }
}