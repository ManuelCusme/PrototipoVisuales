package com.empresa.sistema.servicio;

import com.empresa.sistema.dao.IAsistenciaDAO;
import com.empresa.sistema.dao.IDescuentoDAO;
import com.empresa.sistema.dao.IEmpleadoDAO;
import com.empresa.sistema.dao.impl.AsistenciaDAOImpl;
import com.empresa.sistema.dao.impl.DescuentoDAOImpl;
import com.empresa.sistema.dao.impl.EmpleadoDAOImpl;
import com.empresa.sistema.modelo.Asistencia;
import com.empresa.sistema.modelo.Descuento;
import com.empresa.sistema.modelo.Empleado;
import com.empresa.sistema.util.DateUtil;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public class AsistenciaServicio {

    private final IAsistenciaDAO asistenciaDAO;
    private final IEmpleadoDAO empleadoDAO;
    private final IDescuentoDAO descuentoDAO;

    public AsistenciaServicio() {
        this(new AsistenciaDAOImpl(), new EmpleadoDAOImpl(), new DescuentoDAOImpl());
    }

    public AsistenciaServicio(IAsistenciaDAO asistenciaDAO, IEmpleadoDAO empleadoDAO, IDescuentoDAO descuentoDAO) {
        this.asistenciaDAO = asistenciaDAO;
        this.empleadoDAO = empleadoDAO;
        this.descuentoDAO = descuentoDAO;
    }

    public String registrarPique(String cedula, LocalDate fecha, LocalTime hora) throws SQLException {
        Optional<Empleado> empleadoOptional = empleadoDAO.buscarPorCedula(cedula);
        if (empleadoOptional.isEmpty() || !empleadoOptional.get().isEmpActivo()) {
            throw new IllegalArgumentException("No existe un empleado activo con esa cedula");
        }

        Empleado empleado = empleadoOptional.get();
        Optional<Asistencia> asistenciaOptional = asistenciaDAO.buscarPorEmpleadoYFecha(empleado.getEmpId(), fecha);

        if (asistenciaOptional.isEmpty()) {
            if (!DateUtil.esHorarioEntradaPermitido(hora)) {
                throw new IllegalArgumentException("La entrada solo puede registrarse en horario valido");
            }
            int minutosAtraso = DateUtil.calcularMinutosAtrasoEntrada(hora);
            Asistencia asistencia = new Asistencia();
            asistencia.setAsiIdEmp(empleado.getEmpId());
            asistencia.setAsiFecha(fecha);
            asistencia.setAsiHoraEntrada(hora);
            asistencia.setAsiMinAtraso(minutosAtraso);
            asistencia.setAsiMinSalida(0);
            asistenciaDAO.insertarEntrada(asistencia);

            if (minutosAtraso > 0) {
                registrarDescuento(asistenciaDAO.buscarPorEmpleadoYFecha(empleado.getEmpId(), fecha).orElseThrow().getAsiId(), minutosAtraso, "ATRASO");
            }
            return "Entrada registrada correctamente";
        }

        Asistencia asistencia = asistenciaOptional.get();
        if (asistencia.getAsiHoraSalida() != null) {
            throw new IllegalArgumentException("Ya se registro entrada y salida para este dia");
        }

        // Permitir registrar la salida aunque sea anticipada; el descuento
        // se aplicará si minutosSalida > 0. No bloqueamos aquí para evitar
        // perjudicar a empleados parciales o completos — la UI puede pedir
        // confirmación cuando corresponda.
        int minutosSalida = DateUtil.calcularMinutosAtrasoSalida(hora);
        asistencia.setAsiHoraSalida(hora);
        asistencia.setAsiMinSalida(minutosSalida);
        asistenciaDAO.actualizarSalida(asistencia);

        if (minutosSalida > 0) {
            registrarDescuento(asistencia.getAsiId(), minutosSalida, "SALIDA_ANTICIPADA");
        }

        return "Salida registrada correctamente";
    }

    private void registrarDescuento(Integer idAsistencia, int minutos, String concepto) throws SQLException {
        Descuento descuento = new Descuento();
        descuento.setDesIdAsi(idAsistencia);
        descuento.setDesMonto(DateUtil.calcularDescuento(minutos));
        descuento.setDesConcepto(concepto);
        descuentoDAO.insertar(descuento);
    }

    public Optional<Asistencia> consultarPorCedulaYFecha(String cedula, LocalDate fecha) throws SQLException {
        return asistenciaDAO.buscarPorCedulaYFecha(cedula, fecha);
    }

    public List<Asistencia> listarPorCedulaYMes(String cedula, YearMonth mes) throws SQLException {
        return asistenciaDAO.listarPorCedulaYMes(cedula, mes);
    }

    public BigDecimal totalDescuentosPorCedulaYMes(String cedula, YearMonth mes) throws SQLException {
        return descuentoDAO.totalDescuentosPorCedulaYMes(cedula, mes.getYear(), mes.getMonthValue());
    }
}