package com.empresa.sistema.servicio;

import net.sf.jasperreports.engine.JRException;
import net.sf.jasperreports.engine.JasperCompileManager;
import net.sf.jasperreports.engine.JasperFillManager;
import net.sf.jasperreports.engine.JasperPrint;
import net.sf.jasperreports.engine.JasperReport;
import net.sf.jasperreports.engine.data.JRMapCollectionDataSource;
import net.sf.jasperreports.view.JasperViewer;

import com.empresa.sistema.modelo.Asistencia;
import com.empresa.sistema.modelo.Empleado;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class ReporteServicio {

    private final EmpleadoServicio empleadoServicio;
    private final AsistenciaServicio asistenciaServicio;

    public ReporteServicio() {
        this(new EmpleadoServicio(), new AsistenciaServicio());
    }

    public ReporteServicio(EmpleadoServicio empleadoServicio, AsistenciaServicio asistenciaServicio) {
        this.empleadoServicio = empleadoServicio;
        this.asistenciaServicio = asistenciaServicio;
    }

    public Map<String, Object> prepararReporteCompleto(String cedula, YearMonth mes) throws SQLException {
        Empleado empleado = empleadoServicio.buscarPorCedula(cedula)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado"));
        List<Asistencia> asistencias = asistenciaServicio.listarPorCedulaYMes(cedula, mes);
        BigDecimal totalDescuentos = asistenciaServicio.totalDescuentosPorCedulaYMes(cedula, mes);
        BigDecimal sueldoBase = empleado.getSueldoCompleto() != null ? empleado.getSueldoCompleto() : new BigDecimal("1500.00");
        BigDecimal sueldoNeto = sueldoBase.subtract(totalDescuentos).setScale(2, RoundingMode.HALF_UP);

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("CEDULA", cedula);
        parametros.put("MES_ANIO", mes.format(DateTimeFormatter.ofPattern("MM/yyyy")));
        parametros.put("SUELDO_BASE", sueldoBase);
        parametros.put("TOTAL_DESCUENTOS", totalDescuentos);
        parametros.put("SUELDO_NETO", sueldoNeto);
        parametros.put("DETALLE", asistencias.stream().map(this::mapearAsistenciaCompleto).collect(Collectors.toList()));
        return parametros;
    }

    public JasperPrint generarReporteCompleto(String cedula, YearMonth mes) throws SQLException, JRException {
        Map<String, Object> parametros = prepararReporteCompleto(cedula, mes);
        return fillReport("/reportes/reporte_completo.jrxml", parametros, parametros);
    }

    public Map<String, Object> prepararReporteParcial(String cedula, YearMonth mes) throws SQLException {
        Empleado empleado = empleadoServicio.buscarPorCedula(cedula)
                .orElseThrow(() -> new IllegalArgumentException("Empleado no encontrado"));
        List<Asistencia> asistencias = asistenciaServicio.listarPorCedulaYMes(cedula, mes);
        BigDecimal totalDescuentos = asistenciaServicio.totalDescuentosPorCedulaYMes(cedula, mes);

        BigDecimal totalHoras = asistencias.stream()
                .filter(a -> a.getAsiHoraEntrada() != null && a.getAsiHoraSalida() != null)
                .map(this::calcularHoras)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal valorHora = empleado.getValorHora() != null ? empleado.getValorHora() : new BigDecimal("5.00");
        BigDecimal sueldoBruto = totalHoras.multiply(valorHora).setScale(2, RoundingMode.HALF_UP);
        BigDecimal sueldoNeto = sueldoBruto.subtract(totalDescuentos).setScale(2, RoundingMode.HALF_UP);

        Map<String, Object> parametros = new HashMap<>();
        parametros.put("CEDULA", cedula);
        parametros.put("MES_ANIO", mes.format(DateTimeFormatter.ofPattern("MM/yyyy")));
        parametros.put("HORAS_TOTALES", totalHoras);
        parametros.put("SUELDO_BRUTO", sueldoBruto);
        parametros.put("TOTAL_DESCUENTOS", totalDescuentos);
        parametros.put("SUELDO_NETO", sueldoNeto);
        parametros.put("DETALLE", asistencias.stream().map(this::mapearAsistenciaParcial).collect(Collectors.toList()));
        return parametros;
    }

    public JasperPrint generarReporteParcial(String cedula, YearMonth mes) throws SQLException, JRException {
        Map<String, Object> parametros = prepararReporteParcial(cedula, mes);
        return fillReport("/reportes/reporte_parcial.jrxml", parametros, parametros);
    }

    public Map<String, Object> prepararReporteAsistencia(String cedula, LocalDate fecha) throws SQLException {
        Map<String, Object> parametros = new LinkedHashMap<>();
        parametros.put("CEDULA", cedula);
        parametros.put("FECHA", fecha.format(DateTimeFormatter.ISO_DATE));
        Optional<Asistencia> asistencia = asistenciaServicio.consultarPorCedulaYFecha(cedula, fecha);
        parametros.put("DETALLE", asistencia.map(List::of).orElseGet(List::of).stream().map(this::mapearAsistenciaSimple).collect(Collectors.toList()));
        return parametros;
    }

    public JasperPrint generarReporteAsistencia(String cedula, LocalDate fecha) throws SQLException, JRException {
        Map<String, Object> parametros = prepararReporteAsistencia(cedula, fecha);
        return fillReport("/reportes/reporte_asistencia.jrxml", parametros, parametros);
    }

    public void mostrarReporteCompleto(String cedula, YearMonth mes) throws SQLException, JRException {
        JasperViewer.viewReport(generarReporteCompleto(cedula, mes), false);
    }

    public void mostrarReporteParcial(String cedula, YearMonth mes) throws SQLException, JRException {
        JasperViewer.viewReport(generarReporteParcial(cedula, mes), false);
    }

    public void mostrarReporteAsistencia(String cedula, LocalDate fecha) throws SQLException, JRException {
        JasperViewer.viewReport(generarReporteAsistencia(cedula, fecha), false);
    }

    private JasperPrint fillReport(String resourcePath, Map<String, Object> parametros, Map<String, Object> datos) throws JRException {
        try (InputStream input = ReporteServicio.class.getResourceAsStream(resourcePath)) {
            if (input == null) {
                throw new IllegalStateException("No se encontro el reporte: " + resourcePath);
            }
            JasperReport report = JasperCompileManager.compileReport(input);
            @SuppressWarnings("unchecked")
            List<Map<String, ?>> detalle = (List<Map<String, ?>>) datos.getOrDefault("DETALLE", List.of());
            JRMapCollectionDataSource dataSource = new JRMapCollectionDataSource(detalle);
            return JasperFillManager.fillReport(report, parametros, dataSource);
        } catch (java.io.IOException ex) {
            throw new IllegalStateException("No se pudo cerrar el recurso del reporte", ex);
        }
    }

    private Map<String, Object> mapearAsistenciaCompleto(Asistencia asistencia) {
        Map<String, Object> fila = new LinkedHashMap<>();
        fila.put("fecha", asistencia.getAsiFecha() != null ? asistencia.getAsiFecha().toString() : "");
        fila.put("horaEntrada", asistencia.getAsiHoraEntrada() != null ? asistencia.getAsiHoraEntrada().toString() : "");
        fila.put("horaSalida", asistencia.getAsiHoraSalida() != null ? asistencia.getAsiHoraSalida().toString() : "");
        fila.put("minutosAtraso", asistencia.getAsiMinAtraso() != null ? asistencia.getAsiMinAtraso() : 0);
        fila.put("descuento", calcularDescuento(asistencia));
        return fila;
    }

    private Map<String, Object> mapearAsistenciaParcial(Asistencia asistencia) {
        Map<String, Object> fila = new LinkedHashMap<>();
        fila.put("fecha", asistencia.getAsiFecha() != null ? asistencia.getAsiFecha().toString() : "");
        fila.put("horasTrabajadas", calcularHoras(asistencia));
        fila.put("descuento", calcularDescuento(asistencia));
        return fila;
    }

    private Map<String, Object> mapearAsistenciaSimple(Asistencia asistencia) {
        Map<String, Object> fila = new LinkedHashMap<>();
        fila.put("fecha", asistencia.getAsiFecha() != null ? asistencia.getAsiFecha().toString() : "");
        fila.put("horaEntrada", asistencia.getAsiHoraEntrada() != null ? asistencia.getAsiHoraEntrada().toString() : "");
        fila.put("horaSalida", asistencia.getAsiHoraSalida() != null ? asistencia.getAsiHoraSalida().toString() : "");
        return fila;
    }

    private BigDecimal calcularHoras(Asistencia asistencia) {
        if (asistencia.getAsiHoraEntrada() == null || asistencia.getAsiHoraSalida() == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        long minutos = java.time.temporal.ChronoUnit.MINUTES.between(asistencia.getAsiHoraEntrada(), asistencia.getAsiHoraSalida());
        return BigDecimal.valueOf(minutos / 60.0).setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularDescuento(Asistencia asistencia) {
        BigDecimal total = BigDecimal.ZERO;
        if (asistencia.getAsiMinAtraso() != null && asistencia.getAsiMinAtraso() > 0) {
            total = total.add(BigDecimal.valueOf(asistencia.getAsiMinAtraso()).multiply(new BigDecimal("0.20")));
        }
        if (asistencia.getAsiMinSalida() != null && asistencia.getAsiMinSalida() > 0) {
            total = total.add(BigDecimal.valueOf(asistencia.getAsiMinSalida()).multiply(new BigDecimal("0.20")));
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }
}