# BikeStore Async v1.0 - Arquitectura Orientada a Servicios (SOA)

**Asignatura:** ISWZ2202 - Diseño y Arquitectura de Software  
**Facultad:** Facultad de Ingeniería y Ciencias Aplicadas

## 📋 Descripción del Proyecto

Este proyecto implementa una arquitectura asíncrona basada en mensajería para simular el procesamiento de pedidos de una tienda de bicicletas ("BikeStore"). El objetivo es demostrar el desacoplamiento de servicios, el manejo de fallos mediante reintentos y el uso de **Dead-Letter Queues (DLQ)** para garantizar la integridad de los datos.

El sistema utiliza **RabbitMQ** como Message Broker y está desarrollado en **Java** gestionado con **Maven**.

### 🚀 Flujo de la Arquitectura

1.  **OrderProducer (Frontend):** Recibe un pedido y lo publica en la cola `orders_queue`.
2.  **PaymentWorker (Consumidor 1):**
    * Procesa el cobro con una probabilidad de fallo simulada del 50%.
    * **Éxito:** Reenvía el mensaje a la cola `email_queue`.
    * **Fallo:** Reintenta procesar el mensaje hasta 3 veces.
    * **Fallo Total:** Si falla tras 3 intentos, envía el mensaje a la `orders_dlq` (Dead-Letter Queue) para análisis manual.
3.  **EmailWorker (Consumidor 2):** Escucha `email_queue` y simula el envío de confirmación al cliente solo si el pago fue exitoso (`PAID`).

---

## 🛠️ Tecnologías Utilizadas

* **Lenguaje:** Java (JDK 25 / Compatible con 17+)
* **Gestor de Dependencias:** Apache Maven
* **Message Broker:** RabbitMQ (AMQP)
* **Serialización:** Google Gson (JSON)
* **Contenedores:** Docker (para ejecutar RabbitMQ)

---

## ⚙️ Pre-requisitos y Configuración

### 1. Iniciar RabbitMQ (Docker)
Para ejecutar el broker de mensajería, asegúrese de tener Docker instalado y ejecute el siguiente comando en su terminal:

```bash
docker run -d --hostname my-rabbit --name rabbitmq-server -p 15672:15672 -p 5672:5672 rabbitmq:3-management
Panel de Administración: http://localhost:15672

Usuario/Password: guest / guest

2. Clonar y Compilar
Asegúrese de estar en la raíz del proyecto y ejecute:

Bash

mvn clean install
▶️ Ejecución del Proyecto
Para probar el sistema completo, se recomienda ejecutar los componentes en el siguiente orden desde su IDE (IntelliJ IDEA) o terminal:

Paso 1: Iniciar los Consumidores (Workers)
Ejecute las clases EmailWorker y PaymentWorker. Estos procesos se quedarán escuchando activamente.

org.example.EmailWorker

org.example.PaymentWorker

Paso 2: Generar un Pedido
Ejecute la clase OrderProducer. Esto enviará un mensaje JSON a la cola y el proceso terminará.

org.example.OrderProducer

🧪 Escenarios de Prueba
Al ejecutar el OrderProducer repetidamente, observará dos comportamientos en la consola del PaymentWorker debido a la aleatoriedad (50/50):

Escenario A: Flujo Feliz (Éxito)
PaymentWorker: Muestra PAGO EXITOSO.

EmailWorker: Recibe el mensaje y muestra [Email] Enviando correo a....

Escenario B: Fallo y Recuperación (DLQ)
PaymentWorker: Simula un fallo y muestra FALLO EN PAGO.

Reintentos: El sistema reintenta automáticamente 3 veces (Intento: 1, Intento: 2, Intento: 3).

Dead-Letter Queue: Al superar los intentos, muestra Murió. Enviando a DLQ.

Verificación: Puede verificar en el panel de RabbitMQ que el mensaje ha sido movido a la cola orders_dlq.

📂 Estructura del Proyecto

src/main/java/org/example
├── AppConfig.java       # Constantes de configuración (Nombres de colas y exchanges)
├── OrderProducer.java   # Simula la creación del pedido (Producer)
├── PaymentWorker.java   # Procesa pagos, maneja reintentos y lógica DLQ
└── EmailWorker.java     # Envía correos de confirmación
Autor: Kevin Maquis

Fecha: 5 de Noviembre 2025