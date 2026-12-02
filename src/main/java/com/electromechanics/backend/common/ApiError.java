package com.electromechanics.backend.common;

import java.util.Map;

/**
 * Formato unico de error que recibe la app Android.
 * La app lee el campo "mensaje" y lo muestra en pantalla.
 */
public record ApiError(int status, String mensaje, Map<String, String> errores) {
}
