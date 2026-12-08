package com.examen.sismos_service.event;

/** Evento del GeoJSON de USGS. */
public record SismoEvent(
        String id,
        Double magnitud,
        String lugar,
        Long fechaEpochMs,
        String url,
        Double longitud,
        Double latitud,
        Double profundidadKm) {
}
