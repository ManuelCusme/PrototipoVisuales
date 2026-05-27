package com.empresa.sistema.dao.impl;

import com.empresa.sistema.config.Conexion;
import com.empresa.sistema.dao.IAsistenciaDAO;
import com.empresa.sistema.modelo.Asistencia;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Time;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class AsistenciaDAOImpl implements IAsistenciaDAO {

    @Override
    public Optional<Asistencia> buscarPorEmpleadoYFecha(Integer empId, LocalDate fecha) throws SQLException {
        String sql = "SELECT asiId, asiIdEmp, asiFecha, asiHoraEntrada, asiHoraSalida, asiMinAtraso, asiMinSalida FROM asistencia WHERE asiIdEmp = ? AND asiFecha = ?";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            ps.setDate(2, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public boolean insertarEntrada(Asistencia asistencia) throws SQLException {
        String sql = "INSERT INTO asistencia (asiIdEmp, asiFecha, asiHoraEntrada, asiHoraSalida, asiMinAtraso, asiMinSalida) VALUES (?, ?, ?, NULL, ?, 0)";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, asistencia.getAsiIdEmp());
            ps.setDate(2, Date.valueOf(asistencia.getAsiFecha()));
            ps.setTime(3, Time.valueOf(asistencia.getAsiHoraEntrada()));
            ps.setInt(4, asistencia.getAsiMinAtraso() != null ? asistencia.getAsiMinAtraso() : 0);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean actualizarSalida(Asistencia asistencia) throws SQLException {
        String sql = "UPDATE asistencia SET asiHoraSalida = ?, asiMinSalida = ? WHERE asiId = ?";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setTime(1, Time.valueOf(asistencia.getAsiHoraSalida()));
            ps.setInt(2, asistencia.getAsiMinSalida() != null ? asistencia.getAsiMinSalida() : 0);
            ps.setInt(3, asistencia.getAsiId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Asistencia> listarPorCedulaYMes(String cedula, YearMonth mes) throws SQLException {
        String sql = "SELECT a.asiId, a.asiIdEmp, a.asiFecha, a.asiHoraEntrada, a.asiHoraSalida, a.asiMinAtraso, a.asiMinSalida "
                + "FROM asistencia a INNER JOIN empleado e ON a.asiIdEmp = e.empId "
                + "WHERE e.empCedula = ? AND YEAR(a.asiFecha) = ? AND MONTH(a.asiFecha) = ? "
                + "ORDER BY a.asiFecha";
        List<Asistencia> asistencias = new ArrayList<>();
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            ps.setInt(2, mes.getYear());
            ps.setInt(3, mes.getMonthValue());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    asistencias.add(mapear(rs));
                }
            }
        }
        return asistencias;
    }

    @Override
    public Optional<Asistencia> buscarPorCedulaYFecha(String cedula, LocalDate fecha) throws SQLException {
        String sql = "SELECT a.asiId, a.asiIdEmp, a.asiFecha, a.asiHoraEntrada, a.asiHoraSalida, a.asiMinAtraso, a.asiMinSalida "
                + "FROM asistencia a INNER JOIN empleado e ON a.asiIdEmp = e.empId "
                + "WHERE e.empCedula = ? AND a.asiFecha = ?";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            ps.setDate(2, Date.valueOf(fecha));
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        }
    }

    private Asistencia mapear(ResultSet rs) throws SQLException {
        Asistencia asistencia = new Asistencia();
        asistencia.setAsiId(rs.getInt("asiId"));
        asistencia.setAsiIdEmp(rs.getInt("asiIdEmp"));
        Date fecha = rs.getDate("asiFecha");
        if (fecha != null) {
            asistencia.setAsiFecha(fecha.toLocalDate());
        }
        Time horaEntrada = rs.getTime("asiHoraEntrada");
        if (horaEntrada != null) {
            asistencia.setAsiHoraEntrada(horaEntrada.toLocalTime());
        }
        Time horaSalida = rs.getTime("asiHoraSalida");
        if (horaSalida != null) {
            asistencia.setAsiHoraSalida(horaSalida.toLocalTime());
        }
        asistencia.setAsiMinAtraso(rs.getInt("asiMinAtraso"));
        asistencia.setAsiMinSalida(rs.getInt("asiMinSalida"));
        return asistencia;
    }
}