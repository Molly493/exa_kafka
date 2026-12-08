package com.examen.sismos_service.client;

import com.examen.sismos_service.event.SismoEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class UsgsClient {

    private final RestClient restClient = RestClient.create();
    private final String url;

    public UsgsClient(@Value("${app.usgs.url}") String url) {
        this.url = url;
    }

    /** Cliente API de USGS en un SismoEvent. */
    @SuppressWarnings("unchecked")
    public List<SismoEvent> obtenerSismos() {
        Map<String, Object> raiz = restClient.get().uri(url).retrieve().body(Map.class);
        List<Map<String, Object>> features = (List<Map<String, Object>>) raiz.get("features");

        List<SismoEvent> resultado = new ArrayList<>();
        if (features == null) return resultado;

        for (Map<String, Object> f : features) {
            Map<String, Object> props = (Map<String, Object>) f.get("properties");
            Map<String, Object> geometry = (Map<String, Object>) f.get("geometry");
            List<Object> coords = (List<Object>) geometry.get("coordinates");

            resultado.add(new SismoEvent(
                    (String) f.get("id"),
                    numero(props.get("mag")),
                    (String) props.get("place"),
                    props.get("time") instanceof Number n ? n.longValue() : null,
                    (String) props.get("url"),
                    numero(coords.get(0)),
                    numero(coords.get(1)),
                    numero(coords.get(2))));
        }
        return resultado;
    }

    private static Double numero(Object o) {
        return o instanceof Number n ? n.doubleValue() : null;
    }
}
