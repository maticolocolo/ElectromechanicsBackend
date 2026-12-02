package com.electromechanics.backend.usuario;

/** Normaliza y valida el RUT chileno con su digito verificador (modulo 11). */
public final class RutUtil {

    private RutUtil() {
    }

    /** "12.345.678-5" -> "12345678-5" */
    public static String normalizar(String rut) {
        if (rut == null) {
            return "";
        }
        String limpio = rut.replace(".", "").replace(" ", "").trim().toUpperCase();
        if (!limpio.contains("-") && limpio.length() > 1) {
            limpio = limpio.substring(0, limpio.length() - 1) + "-" + limpio.charAt(limpio.length() - 1);
        }
        return limpio;
    }

    public static boolean esValido(String rut) {
        String normalizado = normalizar(rut);
        if (!normalizado.matches("^\\d{7,8}-[\\dK]$")) {
            return false;
        }
        String cuerpo = normalizado.substring(0, normalizado.indexOf('-'));
        char dv = normalizado.charAt(normalizado.length() - 1);
        return calcularDv(cuerpo) == dv;
    }

    static char calcularDv(String cuerpo) {
        int suma = 0;
        int multiplicador = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * multiplicador;
            multiplicador = multiplicador == 7 ? 2 : multiplicador + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) return '0';
        if (resto == 10) return 'K';
        return (char) ('0' + resto);
    }
}
