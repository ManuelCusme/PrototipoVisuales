package com.empresa.sistema.servicio;

import com.empresa.sistema.dao.IEmpleadoDAO;
import com.empresa.sistema.dao.impl.EmpleadoDAOImpl;
import com.empresa.sistema.modelo.Empleado;
import com.empresa.sistema.modelo.EmpleadoCompleto;
import com.empresa.sistema.modelo.EmpleadoParcial;
import com.empresa.sistema.util.QRGenerador;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.nio.file.Paths;

public class EmpleadoServicio {

    private final IEmpleadoDAO empleadoDAO;

    public EmpleadoServicio() {
        this(new EmpleadoDAOImpl());
    }

    public EmpleadoServicio(IEmpleadoDAO empleadoDAO) {
        this.empleadoDAO = empleadoDAO;
    }

    public boolean registrar(String cedula, String nombre, String apellido, String tipo, LocalDate fechaIngreso) throws SQLException {
        Empleado empleado = new Empleado();
        empleado.setEmpCedula(cedula);
        empleado.setEmpNombre(nombre);
        empleado.setEmpApellido(apellido);
        empleado.setEmpTipo(tipo);
        empleado.setEmpFecha(fechaIngreso);

        EmpleadoCompleto completo = null;
        EmpleadoParcial parcial = null;
        if ("COMPLETO".equalsIgnoreCase(tipo)) {
            completo = new EmpleadoCompleto();
            completo.setEcSueldo(new BigDecimal("1500.00"));
        } else {
            parcial = new EmpleadoParcial();
            parcial.setEpValorHora(new BigDecimal("5.00"));
        }

        boolean registrado = empleadoDAO.registrar(empleado, completo, parcial);
        if (registrado) {
            QRGenerador.guardarQr(cedula, Paths.get("qr"));
        }
        return registrado;
    }

    public boolean modificarNombreApellido(Integer empId, String nombre, String apellido) throws SQLException {
        Empleado empleado = new Empleado();
        empleado.setEmpId(empId);
        empleado.setEmpNombre(nombre);
        empleado.setEmpApellido(apellido);
        return empleadoDAO.actualizarNombreApellido(empleado);
    }

    public boolean eliminarLogico(Integer empId) throws SQLException {
        return empleadoDAO.desactivar(empId);
    }

    public List<Empleado> listarActivos() throws SQLException {
        return empleadoDAO.listarActivos();
    }

    public Optional<Empleado> buscarPorCedula(String cedula) throws SQLException {
        return empleadoDAO.buscarPorCedula(cedula);
    }
}