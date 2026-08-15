<div align="center">

# 🛒 OrderFlow Microservices

**Sistema distribuido de gestión de pedidos** desarrollado con **Java 21** y **Spring Boot 3.5**, implementado mediante **microservicios**, **Apache Kafka** y **Saga por coreografía**.

Gestiona el ciclo completo de un pedido mediante comunicación asíncrona entre **pedidos, inventario y pagos**, aplicando **Transactional Outbox**, idempotencia, consistencia eventual y control de concurrencia.

[![Java](https://img.shields.io/badge/Java-21-ED8B00?style=for-the-badge\&logo=openjdk\&logoColor=white)](https://openjdk.org/projects/jdk/21/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5-6DB33F?style=for-the-badge\&logo=springboot\&logoColor=white)](https://spring.io/projects/spring-boot)
[![Apache Kafka](https://img.shields.io/badge/Apache%20Kafka-4.3.1-231F20?style=for-the-badge\&logo=apachekafka\&logoColor=white)](https://kafka.apache.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-4169E1?style=for-the-badge\&logo=postgresql\&logoColor=white)](https://www.postgresql.org/)
[![Flyway](https://img.shields.io/badge/Flyway-CC0200?style=for-the-badge\&logo=flyway\&logoColor=white)](https://documentation.red-gate.com/flyway)
[![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge\&logo=apachemaven\&logoColor=white)](https://maven.apache.org/)
[![Lombok](https://img.shields.io/badge/Lombok-BC4521?style=for-the-badge\&logo=lombok\&logoColor=white)](https://projectlombok.org/)

</div>

---

## 📑 Tabla de contenidos

* [✨ Características](#-características)
* [🏗️ Arquitectura](#️-arquitectura)
* [🔄 Flujo de negocio](#-flujo-de-negocio)
* [📨 Eventos Kafka](#-eventos-kafka)
* [🛠️ Tecnologías](#️-tecnologías)
* [📂 Estructura del proyecto](#-estructura-del-proyecto)
* [✅ Requisitos previos](#-requisitos-previos)
* [⚙️ Configuración](#️-configuración)
* [🚀 Instalación y ejecución](#-instalación-y-ejecución)
* [🔌 Endpoints principales](#-endpoints-principales)
* [🧪 Pruebas](#-pruebas)
* [📄 Licencia](#-licencia)

---

## ✨ Características

* Gestión de pedidos y estados mediante una máquina de estados.
* Gestión de inventario y reservas de stock.
* Reserva de inventario **todo o nada**.
* Control de concurrencia mediante **Optimistic Locking**.
* Procesamiento de pagos simulado.
* Idempotencia en el procesamiento de pagos.
* Comunicación asíncrona mediante **Apache Kafka**.
* **Saga Pattern mediante coreografía**.
* **Transactional Outbox Pattern**.
* Consistencia eventual entre microservicios.
* APIs REST independientes para consultas.
* Migraciones de base de datos mediante **Flyway**.
* Eventos con `correlationId` para trazabilidad del flujo distribuido.

---

## 🏗️ Arquitectura

El sistema está compuesto por tres microservicios independientes:

```text
┌─────────────────────┐
│    order-service    │
│       :8081         │
└──────────┬──────────┘
           │
      OrderCreated
           │
           ▼
      ┌─────────┐
      │  Kafka  │
      └────┬────┘
           │
           ▼
┌─────────────────────┐
│  inventory-service  │
│       :8082         │
└──────────┬──────────┘
           │
      ┌────┴─────┐
      │          │
      ▼          ▼
StockReserved  StockRejected
      │          │
      ▼          ▼
┌─────────────┐  order-service
│   payment   │       │
│  service    │       ▼
│    :8083    │   CANCELLED
└──────┬──────┘
       │
 ┌─────┴─────┐
 ▼           ▼
Payment    Payment
Approved   Rejected
 │           │
 ▼           ▼
order       inventory
service     service
 │
 ▼
CONFIRMED
```

Cada microservicio mantiene su propia persistencia y expone su propia API REST.

La comunicación del flujo de negocio se realiza mediante eventos Kafka, evitando llamadas síncronas encadenadas entre servicios.

---

## 🔄 Flujo de negocio

### ✅ Flujo exitoso

```text
OrderCreated
     ↓
StockReserved
     ↓
PaymentApproved
     ↓
Order CONFIRMED
```

### ❌ Stock insuficiente

```text
OrderCreated
     ↓
StockRejected
     ↓
Order CANCELLED
```

### ❌ Pago rechazado

```text
OrderCreated
     ↓
StockReserved
     ↓
PaymentRejected
     ├──→ Liberar reserva de stock
     └──→ Order CANCELLED
```

---

## 📨 Eventos Kafka

| Evento            | Productor         | Consumidores                     |
| ----------------- | ----------------- | -------------------------------- |
| `OrderCreated`    | order-service     | inventory-service                |
| `StockReserved`   | inventory-service | order-service, payment-service   |
| `StockRejected`   | inventory-service | order-service                    |
| `PaymentApproved` | payment-service   | order-service, inventory-service |
| `PaymentRejected` | payment-service   | order-service, inventory-service |

Cada evento contiene un `correlationId` correspondiente al `orderId`, permitiendo rastrear el flujo completo de una operación distribuida.

---

## 🔐 Patrones y conceptos aplicados

* **Microservices Architecture**
* **Event-Driven Architecture**
* **Saga Pattern — Coreografía**
* **Transactional Outbox Pattern**
* **Eventual Consistency**
* **Idempotent Consumer**
* **Optimistic Locking**
* **State Machine**
* **Clean Code**
* **SOLID**
* **REST API**
* **Database per Service**

---

## 🛠️ Tecnologías

* **Java 21**
* **Spring Boot 3.5**
* **Spring Data JPA**
* **Spring Kafka**
* **Apache Kafka 4.3.1**
* **PostgreSQL**
* **Flyway**
* **Lombok**
* **Maven**

---

## 📂 Estructura del proyecto

```text
orderflow-microservices/
│
├── order-service/
│   └── src/
│       └── main/
│
├── inventory-service/
│   └── src/
│       └── main/
│
├── payment-service/
│   └── src/
│       └── main/
│
└── README.md
```

Cada microservicio utiliza una arquitectura en capas:

```text
controller/
service/
repository/
entity/
dto/
event/
├── consumer/
├── producer/
└── model/
config/
exception/
```

---

## ✅ Requisitos previos

* JDK 21
* Maven
* PostgreSQL
* Apache Kafka 4.3.1

---

## ⚙️ Configuración

Las conexiones a PostgreSQL se configuran mediante variables de entorno.

Ejemplo:

```bash
DATABASE_NAME=orderflow
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=tu_password
```

Kafka utiliza por defecto:

```text
localhost:9092
```

Puertos de los servicios:

| Servicio          | Puerto |
| ----------------- | -----: |
| order-service     | `8081` |
| inventory-service | `8082` |
| payment-service   | `8083` |

---

## 🚀 Instalación y ejecución

Clonar el repositorio:

```bash
git clone <repository-url>
cd orderflow-microservices
```

Iniciar Kafka:

```bash
.\bin\windows\kafka-server-start.bat .\config\server.properties
```

Iniciar PostgreSQL y crear las bases de datos correspondientes.

Posteriormente ejecutar cada microservicio:

```bash
cd order-service
./mvnw spring-boot:run
```

```bash
cd inventory-service
./mvnw spring-boot:run
```

```bash
cd payment-service
./mvnw spring-boot:run
```

Flyway ejecutará automáticamente las migraciones al iniciar cada servicio.

---

## 🔌 Endpoints principales

### Order Service

| Método  | Endpoint                  | Descripción      |
| ------- | ------------------------- | ---------------- |
| `POST`  | `/api/orders`             | Crear pedido     |
| `GET`   | `/api/orders/{id}`        | Consultar pedido |
| `GET`   | `/api/orders`             | Listar pedidos   |
| `PATCH` | `/api/orders/{id}/cancel` | Cancelar pedido  |

### Inventory Service

| Método | Endpoint                     | Descripción                   |
| ------ | ---------------------------- | ----------------------------- |
| `GET`  | `/api/inventory/{productId}` | Consultar stock               |
| `GET`  | `/api/inventory`             | Consultar múltiples productos |

### Payment Service

| Método | Endpoint                         | Descripción                  |
| ------ | -------------------------------- | ---------------------------- |
| `GET`  | `/api/payments/orders/{orderId}` | Consultar historial de pagos |

---

## 🧪 Pruebas

El flujo puede validarse creando un pedido mediante `order-service`.

Con stock suficiente:

```text
OrderCreated
     ↓
StockReserved
     ↓
PaymentApproved
     ↓
CONFIRMED
```

Con stock insuficiente:

```text
OrderCreated
     ↓
StockRejected
     ↓
CANCELLED
```

También se validan escenarios de:

* Transiciones de estado inválidas.
* Stock insuficiente.
* Reservas concurrentes.
* Mensajes duplicados.
* Pagos duplicados.
* Rechazo de pagos.
* Liberación de reservas.

---

## 📦 Transactional Outbox

Los eventos de negocio se persisten junto con los cambios de estado dentro de una misma transacción.

```text
┌─────────────────────┐
│ Business Transaction│
├─────────────────────┤
│ Persist Entity      │
│ Persist Outbox      │
└──────────┬──────────┘
           │
         COMMIT
           │
           ▼
┌─────────────────────┐
│  Outbox Publisher   │
└──────────┬──────────┘
           │
           ▼
        Apache Kafka
```

Esto evita el problema de guardar exitosamente información en la base de datos pero perder el evento antes de publicarlo.

---

## 📄 Licencia

Este proyecto está bajo la licencia **MIT**.

<div align="center">

Hecho con ☕, Java y Spring Boot por **Alejandro Polo**

</div>
