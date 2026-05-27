package com.empresa.sistema.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

public final class DateUtil {

    public static final LocalTime HORA_ENTRADA = LocalTime.of(8, 0);
    public static final LocalTime HORA_ALMUERZO_INICIO = LocalTime.of(13, 0);
    public static final LocalTime HORA_ALMUERZO_FIN = LocalTime.of(14, 0);
    public static final LocalTime HORA_SALIDA = LocalTime.of(17, 0);
    public static final BigDecimal MULTA_MINUTO = new BigDecimal("0.20");

    private DateUtil() {
    }

    public static boolean esHorarioEntradaPermitido(LocalTime hora) {
        return hora.isBefore(HORA_ALMUERZO_INICIO) || (!hora.isBefore(HORA_ALMUERZO_FIN) && !hora.isAfter(HORA_SALIDA));
    }

    public static boolean esHorarioSalidaPermitido(LocalTime hora) {
        return !hora.isBefore(HORA_ALMUERZO_FIN) && !hora.isAfter(HORA_SALIDA);
    }

    public static int calcularMinutosAtrasoEntrada(LocalTime hora) {
        if (!hora.isAfter(HORA_ENTRADA)) {
            return 0;
        }
        return (int) ChronoUnit.MINUTES.between(HORA_ENTRADA, hora);
    }

    public static int calcularMinutosAtrasoSalida(LocalTime hora) {
        if (!hora.isBefore(HORA_SALIDA)) {
            return 0;
        }
        return (int) ChronoUnit.MINUTES.between(hora, HORA_SALIDA);
    }

    public static BigDecimal calcularDescuento(int minutos) {
        return MULTA_MINUTO.multiply(BigDecimal.valueOf(minutos)).setScale(2, RoundingMode.HALF_UP);
    }
}