package com.examen.sismos_service.controller;

import com.examen.sismos_service.producer.SismoProducer;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/v1/sismos")
public class SismoController {

    private final SismoProducer producer;

    public SismoController(SismoProducer producer) {
        this.producer = producer;
    }

    /** Controller USGS manualmente (además del scheduler). */
    @PostMapping("/sincronizar")
    public ResponseEntity<Map<String, Integer>> sincronizar() {
        return ResponseEntity.accepted().body(Map.of("publicados", producer.sincronizar()));
    }
}
