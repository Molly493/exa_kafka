package com.examen.sismos_service.producer;

import com.examen.sismos_service.client.UsgsClient;
import com.examen.sismos_service.event.SismoEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SismoProducer {
    private static final Logger log = LoggerFactory.getLogger(SismoProducer.class);

    private final UsgsClient usgsClient;
    private final KafkaTemplate<String, SismoEvent> kafkaTemplate;
    private final String topic;

    // ids ya publicados: el feed "all_hour" repite sismos entre una consulta y otra
    private final Set<String> yaEnviados = ConcurrentHashMap.newKeySet();

    public SismoProducer(UsgsClient usgsClient,
                         KafkaTemplate<String, SismoEvent> kafkaTemplate,
                         @Value("${app.kafka.topic}") String topic) {
        this.usgsClient = usgsClient;
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /** Ejecución automática cada app.usgs.poll-interval-ms. */
    @Scheduled(initialDelay = 5000, fixedDelayString = "${app.usgs.poll-interval-ms}")
    public void sincronizarProgramado() {
        try {
            sincronizar();
        } catch (Exception e) {
            log.error("Error consultando USGS o publicando en Kafka", e);
        }
    }

    /** Consulta USGS y publica solo los sismos nuevos. Devuelve cuántos publicó. */
    public int sincronizar() {
        List<SismoEvent> sismos = usgsClient.obtenerSismos();
        int publicados = 0;
        for (SismoEvent s : sismos) {
            if (!yaEnviados.add(s.id())) continue;
            kafkaTemplate.send(topic, s.id(), s)          // key = id del sismo
                    .whenComplete((res, ex) -> {
                        if (ex != null) {
                            log.error("Error al enviar sismo {} al topic {}", s.id(), topic, ex);
                        }
                    });
            publicados++;
        }
        log.info("USGS: {} sismos recibidos, {} nuevos publicados en topic={}", sismos.size(), publicados, topic);
        return publicados;
    }
}
