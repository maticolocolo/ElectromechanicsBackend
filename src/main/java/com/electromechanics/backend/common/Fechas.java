package com.electromechanics.backend.common;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/** Formato de fecha comun entre la app y el backend: yyyy-MM-dd HH:mm */
public final class Fechas {

    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private Fechas() {
    }

    public static String formatear(LocalDateTime fecha) {
        return fecha == null ? null : fecha.format(FORMATO);
    }

    public static LocalDateTime parsear(String texto) {
        try {
            return LocalDateTime.parse(texto.trim(), FORMATO);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new IllegalArgumentException("La fecha debe tener el formato AAAA-MM-DD HH:MM");
        }
    }
}
