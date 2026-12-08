# Sismos USGS -> Kafka

## 1. Levantar Kafka
```bash
cd infraestructura/kafka
docker compose -f docker-compose.yaml up -d
```
## 2. Crear el topic
```bash
docker exec -it sismos-kafka /opt/kafka/bin/kafka-topics.sh --create --topic sismos-events --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```
## 3. Verificar los topics
```bash
docker exec -it sismos-kafka /opt/kafka/bin/kafka-topics.sh --list --bootstrap-server localhost:9092
```
## 4. Ejecutar el servicio
```bash
cd servicios/sismos-service
./mvnw spring-boot:run
```
## 5. Disparar la consulta manualmente (opcional; también corre cada 60 s)
```bash
curl -i -X POST http://localhost:8092/api/v1/sismos/sincronizar
```
## 6. Verificar mensajes en el broker
```bash
docker exec -it sismos-kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic sismos-events --from-beginning --formatter-property print.key=true --formatter-property key.separator=" | "
```
## 7. Consumer group
```bash
docker exec -it sismos-kafka /opt/kafka/bin/kafka-consumer-groups.sh --bootstrap-server localhost:9092 --describe --group sismos-group
```
