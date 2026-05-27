package com.empresa.sistema.dao;

import com.empresa.sistema.modelo.Empleado;
import com.empresa.sistema.modelo.EmpleadoCompleto;
import com.empresa.sistema.modelo.EmpleadoParcial;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface IEmpleadoDAO {

    boolean registrar(Empleado empleado, EmpleadoCompleto completo, EmpleadoParcial parcial) throws SQLException;

    boolean actualizarNombreApellido(Empleado empleado) throws SQLException;

    boolean desactivar(Integer empId) throws SQLException;

    List<Empleado> listarActivos() throws SQLException;

    Optional<Empleado> buscarPorCedula(String cedula) throws SQLException;

    Optional<Empleado> buscarPorId(Integer empId) throws SQLException;
}