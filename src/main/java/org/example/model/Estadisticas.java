package org.example.model;

import java.time.YearMonth;
import java.util.List;

/**
 * Resumen calculado de las candidaturas para el panel de estadísticas.
 *
 * @param totalOfertas    número total de ofertas
 * @param porEmpresa      ofertas agrupadas por empresa, de más a menos
 * @param porEstado       ofertas agrupadas por estado, con su porcentaje sobre el total
 * @param porMes          ofertas agrupadas por mes de postulación, en orden cronológico
 * @param porcentajeExito porcentaje de ofertas en estado ACEPTADO sobre el total, con un decimal
 */
public record Estadisticas(
        long totalOfertas,
        List<OfertasPorEmpresa> porEmpresa,
        List<OfertasPorEstado> porEstado,
        List<OfertasPorMes> porMes,
        double porcentajeExito) {

    /** Número de ofertas de una empresa. */
    public record OfertasPorEmpresa(String empresa, long total) {
    }

    /** Número de ofertas en un estado y su porcentaje sobre el total. */
    public record OfertasPorEstado(EstadoOferta estado, long total, double porcentaje) {
    }

    /** Número de ofertas postuladas en un mes. */
    public record OfertasPorMes(YearMonth mes, long total) {
    }
}
