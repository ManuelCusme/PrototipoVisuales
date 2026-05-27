package com.empresa.sistema.dao;

import com.empresa.sistema.modelo.Asistencia;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

public interface IAsistenciaDAO {

    Optional<Asistencia> buscarPorEmpleadoYFecha(Integer empId, LocalDate fecha) throws SQLException;

    boolean insertarEntrada(Asistencia asistencia) throws SQLException;

    boolean actualizarSalida(Asistencia asistencia) throws SQLException;

    List<Asistencia> listarPorCedulaYMes(String cedula, YearMonth mes) throws SQLException;

    Optional<Asistencia> buscarPorCedulaYFecha(String cedula, LocalDate fecha) throws SQLException;
}