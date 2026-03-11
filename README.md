# Lab06 - Event-Driven Microservices (Spring Boot + Kafka KRaft)

## System Overview

This project implements an event-driven microservices architecture with:

- API Gateway (Spring Cloud Gateway)
- Order Service (producer)
- Inventory Service (consumer)=
- Billing Service (consumer)
- Apache Kafka in KRaft mode (no ZooKeeper)

Event flow:

1. Client sends `POST /orders` to API Gateway.
2. Gateway routes request to Order Service.
3. Order Service publishes JSON `OrderCreated` event to Kafka topic `order-topic`.
4. Inventory Service consumes event and updates stock.
5. Billing Service consumes event and generates invoice.

## Architecture

```text
Client (Postman)
  -> API Gateway (8080)
  -> Order Service (8081)
  -> Kafka topic: order-topic
  -> Inventory Service (8082)
  -> Billing Service (8083)
```

## Project Structure

```text
Lab06/
|- docker-compose.yml
|- .dockerignore
|- pom.xml
|- README.md
|- postman/
|  |- Lab06-EndToEnd.postman_collection.json
|  |- Lab06-Service-Smoke.postman_collection.json
|- api-gateway/
|  |- Dockerfile
|  |- pom.xml
|  |- src/main/java/com/lab06/apigateway/...
|  |- src/main/resources/application.yml
|- order-service/
|  |- Dockerfile
|  |- pom.xml
|  |- src/main/java/com/lab06/orderservice/...
|  |- src/main/resources/application.yml
|- inventory-service/
|  |- Dockerfile
|  |- pom.xml
|  |- src/main/java/com/lab06/inventoryservice/...
|  |- src/main/resources/application.yml
|- billing-service/
   |- Dockerfile
   |- pom.xml
   |- src/main/java/com/lab06/billingservice/...
   |- src/main/resources/application.yml
```

## Runtime Configuration

Default behavior supports both local and Docker runs:

- Local services use default bootstrap server: `localhost:29092`
- Dockerized services use compose env var: `KAFKA_BOOTSTRAP_SERVERS=kafka:9092`
- Gateway route is configurable via env var:
  - `ORDER_SERVICE_URL=http://order-service:8081` (Docker)
  - default `http://localhost:8081` (local)

## Prerequisites

- Java 21
- Maven 3.8+
- Docker Desktop
- Postman

## Option A - Run Full Stack in Docker (Recommended)

### 1) Start all containers

```bash
cd /Users/dumindumendis/Downloads/CTSE/Lab06
docker-compose up -d --build
```

### 2) Verify containers

```bash
docker-compose ps
```

Expected exposed ports:

- API Gateway: `8080`
- Order Service: `8081`
- Inventory Service: `8082`
- Billing Service: `8083`
- Kafka internal listener: `9092` (for containers)
- Kafka host listener: `29092` (for host clients)
- Kafka UI: `8088`

### 3) Tail logs

```bash
docker-compose logs -f api-gateway order-service inventory-service billing-service
```

### 4) Kafka UI

Open:

- `http://localhost:8088`

## Option B - Run Services Locally + Kafka in Docker

### 1) Start Kafka only

```bash
docker-compose up -d kafka kafka-ui
```

### 2) Start each service in separate terminals

```bash
cd order-service && mvn spring-boot:run
cd inventory-service && mvn spring-boot:run
cd billing-service && mvn spring-boot:run
cd api-gateway && mvn spring-boot:run
```

## API Test

### Create order via gateway

- Method: `POST`
- URL: `http://localhost:8080/orders`
- Header: `Content-Type: application/json`
- Body:

```json
{
  "orderId": "ORD-1001",
  "item": "Laptop",
  "quantity": 1
}
```

Expected response:

```json
{
  "status": "Order created successfully",
  "orderId": "ORD-1001",
  "item": "Laptop",
  "quantity": "1",
  "message": "OrderCreated event published to Kafka topic 'order-topic'"
}
```

## Postman Collections

Import both collections from `postman/`:

- `postman/Lab06-EndToEnd.postman_collection.json`
- `postman/Lab06-Service-Smoke.postman_collection.json`

### Collection 1: End-to-End Event Flow

Includes requests:

- Gateway health
- Create Order ORD-1001
- Create Order ORD-1002
- Create Order ORD-1003

### Collection 2: Service Smoke Tests

Includes requests:

- Gateway actuator health
- Order service actuator health
- Order service ping
- Inventory service actuator health
- Billing service actuator health

## Expected Logs

Order Service example:

```text
Received order request: OrderEvent{orderId='ORD-1001', item='Laptop', quantity=1}
Publishing OrderCreated event for Order: ORD-1001 to topic: order-topic
OrderCreated event published successfully | Order: ORD-1001 | Partition: 0 | Offset: 0
```

Inventory Service example:

```text
[INVENTORY SERVICE] OrderCreated Event Received
Order ID  : ORD-1001
Item      : Laptop
Quantity  : 1
Action    : Updating stock for 'Laptop' - reducing by 1
Result    : Stock updated successfully for Order ORD-1001
```

Billing Service example:

```text
[BILLING SERVICE] OrderCreated Event Received
Order ID  : ORD-1001
Item      : Laptop
Quantity  : 1
Action    : Generating invoice for Order ORD-1001
Result    : Invoice INV-ORD-1001 generated successfully
```

## Kafka Validation Commands

```bash
# List topics
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --list

# Describe topic
docker exec kafka kafka-topics --bootstrap-server localhost:9092 --describe --topic order-topic

# Consume messages
docker exec kafka kafka-console-consumer --bootstrap-server localhost:9092 --topic order-topic --from-beginning
```

## Stop and Clean Up

```bash
docker-compose down
docker-compose down -v
```

## Troubleshooting

- If image build fails: run `docker-compose build --no-cache` then retry.
- If ports are busy: check `lsof -i :8080`, `:8081`, `:8082`, `:8083`, `:9092`, `:29092`.
- If gateway returns 5xx: check `docker-compose logs -f api-gateway order-service`.
- If consumers do not process events: confirm all services use topic `order-topic` and Kafka is healthy.
# CTSELAB6
