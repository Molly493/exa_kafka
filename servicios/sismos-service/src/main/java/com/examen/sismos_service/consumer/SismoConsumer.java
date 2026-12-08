package com.examen.sismos_service.consumer;

import com.examen.sismos_service.event.SismoEvent;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class SismoConsumer {

    @KafkaListener(topics = "${app.kafka.topic}")
    public void consumir(ConsumerRecord<String, SismoEvent> registro) {
        SismoEvent s = registro.value();
        System.out.printf("[CONSUMIDO] partición=%d offset=%d | M%.1f | %s | lon=%.3f lat=%.3f prof=%.1fkm | id=%s%n",
                registro.partition(), registro.offset(),
                s.magnitud() == null ? 0.0 : s.magnitud(),
                s.lugar(),
                s.longitud(), s.latitud(), s.profundidadKm(),
                s.id());
    }
}
