# Demo Microservices Project

Многокомпонентный проект на **Spring Boot 4.2.0 + Java 21** с тремя микросервисами, Apache Kafka, OpenTelemetry tracing и Grafana observability stack.

## 📦 Архитектура

### Диаграмма компонентов

```mermaid
flowchart LR
    Client["🖥️ Client"] --> REST["🌐 REST Service\n:8081\nWebFlux"]
    REST --> Kafka["📨 Kafka\ntopic: messages\n:9092"]
    Producer["🔁 Producer Service\n:8082\n@Scheduled 5s"] --> Kafka
    Kafka --> Consumer["📥 Consumer Service\n:8083\n@KafkaListener"]
    REST -.-> OTLP["📡 OTLP Exporter"]
    Producer -.-> OTLP
    Consumer -.-> OTLP
    OTLP --> Tempo["⏱️ Tempo\n:3100, :4318\nTracing"]
    Tempo --> Grafana["📊 Grafana\n:3000"]
    Kafka --> ZK["🗂️ Zookeeper\n:2181"]
    REST -.-> PROM["📈 Micrometer\nPrometheus"]
    Producer -.-> PROM
    Consumer -.-> PROM
    PROM --> Prometheus["📊 Prometheus\n:9090\nMetrics"]
    Prometheus --> Grafana
```

### Data Flow

```mermaid
sequenceDiagram
    participant C as Client
    participant R as REST Service
    participant K as Kafka
    participant P as Producer Service
    participant Co as Consumer Service
    participant G as Grafana/Tempo

    C->>R: POST /api/messages
    R->>K: send(messageId, content)
    R-->>C: {messageId, status: "SENT"}

    P->>K: produce(scheduled every 5s)

    K->>Co: consume("messages")
    Co->>Co: process with traceId
    Co-->>G: OTLP trace export

    R-->>G: OTLP trace export
    P-->>G: OTLP trace export
```

### Docker Compose Topology

```mermaid
flowchart TB
    subgraph Services["Java Services"]
        R["rest-service\n:8081"]
        P["producer-service\n:8082"]
        Co["consumer-service\n:8083"]
    end

    subgraph Infra["Infrastructure"]
        K["kafka\n:9092"]
        ZK["zookeeper\n:2181"]
    end

    subgraph Observability["Observability"]
        Tempo["tempo\n:3100, :4318"]
        Loki["loki\n:3101"]
        Grafana["grafana\n:3000"]
    end

    R -->|kafka:29092| K
    P -->|kafka:29092| K
    Co -->|kafka:29092| K
    K --> ZK

    R -->|OTLP| Tempo
    P -->|OTLP| Tempo
    Co -->|OTLP| Tempo

    Grafana --> Tempo
    Grafana --> Loki
```

### Сервисы

| Сервис | Порт | Описание |
|--------|------|----------|
| **rest-service** | 8081 | Reactive REST API (WebFlux). Принимает HTTP запросы и отправляет сообщения в Kafka |
| **producer-service** | 8082 | Генерирует и отправляет сообщения в Kafka каждые 5 секунд |
| **consumer-service** | 8083 | Потребляет сообщения из Kafka и обрабатывает их |

### Observability Stack

| Компонент | Технология | Порты |
|-----------|-----------|-------|
| **Tracing** | Grafana Tempo (OTLP) | 3100, 4318 |
| **Logging** | Grafana Loki | 3101 |
| **Dashboard** | Grafana | 3000 |
| **Metrics** | Prometheus | 9090 |
| **Message Broker** | Apache Kafka | 9092 |
| **Coordination** | Zookeeper | 2181 |

---

## 🚀 Быстрый старт

### Требования

- **Docker Desktop** с Docker Compose v2
- **Java 21** (для локальной разработки, опционально)
- **Maven 3.8+** (для локальной сборки)

### Запуск всего стека

```powershell
# Перейти в корень проекта
cd "C:\Not Work\Projects\demo"

# Собрать Docker-образы
docker-compose up --build -d

# Проверить статус
docker-compose ps
```

Через 1-2 минуты все сервисы будут доступны:

- **REST API**: http://localhost:8081
- **Grafana**: http://localhost:3000 (anonymous access, логин не нужен)
- **Kafka**: localhost:9092

### Остановка

```powershell
# Остановить все контейнеры
docker-compose down

# Остановить и удалить volumes (очищает Kafka data)
docker-compose down -v
```

---

## 🧪 Тестирование

### 1. Проверка здоровья REST сервиса

```powershell
curl http://localhost:8081/api/health
```

Ожидаемый ответ: `REST service is healthy`

### 2. Отправка сообщения через REST API

```powershell
curl -X POST http://localhost:8081/api/messages `
  -H "Content-Type: application/json" `
  -d '{"content":"Hello from REST API"}'
```

Ожидаемый ответ:
```json
{
  "messageId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "SENT",
  "timestamp": "2026-11-23T21:00:00.000Z"
}
```

### 3. Отправка нескольких сообщений

```powershell
for ($i = 1; $i -le 5; $i++) {
  curl -X POST http://localhost:8081/api/messages `
    -H "Content-Type: application/json" `
    -d "{\"content\":\"Test message $i\"}"
}
```

### 4. Проверка логов через Docker

```powershell
# Логи REST сервиса
docker-compose logs -f rest-service

# Логи Producer сервиса
docker-compose logs -f producer-service

# Логи Consumer сервиса
docker-compose logs -f consumer-service

# Логи Kafka
docker-compose logs -f kafka
```

### 5. Проверка Kafka сообщений через консоль

```powershell
# Подключиться к контейнеру Kafka
docker-compose exec kafka kafka-console-consumer.sh `
  --bootstrap-server localhost:9092 `
  --topic messages `
  --from-beginning
```

---

## 📊 Grafana Observability

### Доступ

Открыть http://localhost:3000 в браузере.

**Авторизация**: Anonymous access включён, никаких логина/пароля не требуется.

### Tracing (Tempo)

1. В боковом меню выбрать **Explore**
2. В dropdown datasource выбрать **Tempo**
3. В query введите запрос, например:
   ```
   {app="rest-service"}
   ```
4. Вы увидите все трейсы с разбивкой по сервисам
5. Кликните на любой трейс — увидите span-диаграмму (Gantt chart)

**Что видно в трейсах:**
- HTTP запрос → Kafka send → Message processing
- TraceId/spanId между сервисами
- Время обработки каждого span
- Ошибки (если есть)

### Logs (Loki)

1. В боковом меню выбрать **Explore**
2. В datasource выбрать **Loki**
3. В log explorer введите filter:
   ```
   {app="rest-service"}
   ```
   или
   ```
   {app=~"rest-service|producer-service|consumer-service"}
   ```
4. Логи содержат traceId и spanId для корреляции с трейсами

### Доступные datasource'ы

- **Tempo** — tracing (default)
- **Loki** — logging
- **Prometheus** — metrics (JVM, HTTP, Kafka, process)

---

### Метрики (Prometheus)

Prometheus автоматически собирает метрики со всех сервисов через `/actuator/prometheus`.

**Доступные метрики:**
- **JVM** — память, GC, потоки, загрузка классов
- **HTTP** — запросы, latency, статус-коды
- **Kafka** — producer/consumer latency, throughput
- **Process** — CPU, uptime, файловые дескрипторы
- **Logback** — количество логов по уровням

**Проверка метрик:**
```powershell
# Prometheus UI: http://localhost:9090
# Query: up
# Query: jvm_memory_used_bytes{service=`"rest-service`"}
# Query: http_server_requests_seconds_count
```

**Доступные endpoints:**
| Сервис | URL | Порт |
|--------|-----|------|
| REST | `/actuator/prometheus` | 8081 |
| Producer | `/actuator/prometheus` | 8082 |
| Consumer | `/actuator/prometheus` | 8083 |

---

## 🛠️ Локальная разработка

### Запуск одного сервиса без Docker

```powershell
# 1. Сначала запустить инфраструктуру
docker-compose up zookeeper kafka -d

# 2. Запустить сервис через Maven
$env:JAVA_HOME = "C:\Program Files\GIGA IDE\GIGA IDE 2026.1\jbr"

# REST service
cd rest-service
mvn spring-boot:run

# Producer service
cd ..\producer-service
mvn spring-boot:run

# Consumer service
cd ..\consumer-service
mvn spring-boot:run
```

### Полный Maven билд

```powershell
cd "C:\Not Work\Projects\demo"
$env:JAVA_HOME = "C:\Program Files\GIGA IDE\GIGA IDE 2026.1\jbr"
mvn clean install -DskipTests
```

---

## 📁 Структура проекта

```mermaid
graph LR
    Root["demo/"] --> Pom["pom.xml\nparent POM"]
    Root --> DC["docker-compose.yml"]
    Root --> Rest["rest-service/"]
    Root --> Prod["producer-service/"]
    Root --> Cons["consumer-service/"]
    Root --> Graf["grafana/"]

    Rest --> R_Pom["pom.xml"]
    Rest --> R_Df["Dockerfile"]
    Rest --> R_App["RestServiceApplication.java"]
    Rest --> R_Ctrl["controller/\nMessageController.java"]
    Rest --> R_Svc["service/\nMessageService.java"]
    Rest --> R_DTO["dto/\nMessageRequest.java\nMessageResponse.java"]

    Prod --> P_Pom["pom.xml"]
    Prod --> P_Df["Dockerfile"]
    Prod --> P_App["ProducerServiceApplication.java"]
    Prod --> P_Msg["producer/\nMessageProducer.java"]
    Prod --> P_Sch["scheduler/\nMessageScheduler.java"]
    Prod --> P_Cfg["config/\nKafkaProducerConfig.java"]

    Cons --> C_Pom["pom.xml"]
    Cons --> C_Df["Dockerfile"]
    Cons --> C_App["ConsumerServiceApplication.java"]
    Cons --> C_Msg["consumer/\nMessageConsumer.java"]
    Cons --> C_Cfg["config/\nKafkaConsumerConfig.java"]

    Graf --> G_Tempo["tempo-config.yml"]
    Graf --> G_DS["provisioning/\ndatasources.yml"]
    Graf --> G_Dash["provisioning/\ndashboards.yml"]
```

---

## 🔧 Конфигурация

### application.yml (каждый сервис)

```yaml
spring:
  application:
    name: <service-name>       # Для логирования и трейсинга
  kafka:
    bootstrap-servers: localhost:9092  # Для Docker: kafka:29092

management:
  tracing:
    sampling:
      probability: 1.0       # Сэмплинг 100% трейсов

logging:
  pattern:
    console: "%d{...} traceId=%X{traceId:-} spanId=%X{spanId:-} %msg%n"
```

### Docker Compose environment variables

```yaml
environment:
  SPRING_KAFKA_BOOTSTRAP-SERVERS: kafka:29092      # Kafka внутри Docker network
  OTEL_EXPORTER_OTLP_TRACES_ENDPOINT: http://tempo:4318/v1/traces
  OTEL_SERVICE_NAME: <service-name>
```

---

## 🐛 Troubleshooting

### Порт уже занят

```powershell
# Найти процесс на порту
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

### Docker не запускается

```powershell
# Проверить Docker Desktop
docker info

# Проверить логи контейнера
docker-compose logs <service-name>

# Пересобрать образы
docker-compose build --no-cache
```

### Kafka не подключается

```powershell
# Проверить что Kafka запущен
docker-compose ps kafka

# Проверить логи Kafka
docker-compose logs kafka

# Перезапустить Kafka
docker-compose restart kafka
```

### Grafana не показывает данные

```powershell
# Проверить что Tempo и Loki запущены
docker-compose ps tempo loki

# Проверить подключение datasource
# Grafana → Settings → Data Sources
```

---

## 📝 API Endpoints

| Method | Path | Description | Request Body |
|--------|------|-------------|--------------|
| `POST` | `/api/messages` | Отправить сообщение в Kafka | `{"content": "text"}` |
| `GET` | `/api/health` | Health check | — |

### Примеры

```powershell
# Отправить сообщение
curl -X POST http://localhost:8081/api/messages `
  -H "Content-Type: application/json" `
  -d '{"content":"Test message"}'

# Ответ
{
  "messageId": "550e8400-e29b-41d4-a716-446655440000",
  "status": "SENT",
  "timestamp": "2026-11-23T21:00:00.000Z"
}
```

---

## 🔐 Безопасность

- Grafana работает в **anonymous mode** (только для локального использования)
- Kafka настроен без аутентификации (только для локального использования)
- Docker network `demo-network` изолирует сервисы

---

## 📚 Технологии

- **Java 21**
- **Spring Boot 4.2.0**
- **Spring WebFlux** (reactive REST)
- **Spring Kafka** (message broker integration)
- **Micrometer Tracing + Brave** (tracing abstraction)
- **OpenTelemetry OTLP Exporter** (tracing export)
- **Apache Kafka + Zookeeper** (message broker)
- **Grafana Tempo** (distributed tracing)
- **Grafana Loki** (log aggregation)
- **Docker + Docker Compose** (containerization)
- **Micrometer + Prometheus** (metrics collection)
