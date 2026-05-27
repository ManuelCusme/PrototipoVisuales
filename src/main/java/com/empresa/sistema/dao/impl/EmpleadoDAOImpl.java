package com.empresa.sistema.dao.impl;

import com.empresa.sistema.config.Conexion;
import com.empresa.sistema.dao.IEmpleadoDAO;
import com.empresa.sistema.modelo.Empleado;
import com.empresa.sistema.modelo.EmpleadoCompleto;
import com.empresa.sistema.modelo.EmpleadoParcial;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EmpleadoDAOImpl implements IEmpleadoDAO {

    @Override
    public boolean registrar(Empleado empleado, EmpleadoCompleto completo, EmpleadoParcial parcial) throws SQLException {
        String sqlEmpleado = "INSERT INTO empleado (empCedula, empNombre, empApellido, empTipo, empFecha, empActivo) VALUES (?, ?, ?, ?, ?, 1)";
        String sqlCompleto = "INSERT INTO empleadoCompleto (empId, ecSueldo) VALUES (?, ?)";
        String sqlParcial = "INSERT INTO empleadoParcial (empId, epValorHora) VALUES (?, ?)";

        try (Connection conn = Conexion.getInstancia().getConexion()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps = conn.prepareStatement(sqlEmpleado, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, empleado.getEmpCedula());
                ps.setString(2, empleado.getEmpNombre());
                ps.setString(3, empleado.getEmpApellido());
                ps.setString(4, empleado.getEmpTipo());
                ps.setDate(5, Date.valueOf(empleado.getEmpFecha()));
                ps.executeUpdate();

                int empId;
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (!keys.next()) {
                        throw new SQLException("No se obtuvo ID del empleado");
                    }
                    empId = keys.getInt(1);
                }

                if ("COMPLETO".equalsIgnoreCase(empleado.getEmpTipo())) {
                    try (PreparedStatement psc = conn.prepareStatement(sqlCompleto)) {
                        psc.setInt(1, empId);
                        psc.setBigDecimal(2, completo != null && completo.getEcSueldo() != null ? completo.getEcSueldo() : new BigDecimal("1500.00"));
                        psc.executeUpdate();
                    }
                } else {
                    try (PreparedStatement psp = conn.prepareStatement(sqlParcial)) {
                        psp.setInt(1, empId);
                        psp.setBigDecimal(2, parcial != null && parcial.getEpValorHora() != null ? parcial.getEpValorHora() : new BigDecimal("5.00"));
                        psp.executeUpdate();
                    }
                }

                conn.commit();
                return true;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    @Override
    public boolean actualizarNombreApellido(Empleado empleado) throws SQLException {
        String sql = "UPDATE empleado SET empNombre = ?, empApellido = ? WHERE empId = ? AND empActivo = 1";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, empleado.getEmpNombre());
            ps.setString(2, empleado.getEmpApellido());
            ps.setInt(3, empleado.getEmpId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean desactivar(Integer empId) throws SQLException {
        String sql = "UPDATE empleado SET empActivo = 0 WHERE empId = ?";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public List<Empleado> listarActivos() throws SQLException {
        String sql = "SELECT e.empId, e.empCedula, e.empNombre, e.empApellido, e.empTipo, e.empFecha, e.empActivo, ec.ecSueldo, ep.epValorHora "
                + "FROM empleado e "
                + "LEFT JOIN empleadoCompleto ec ON e.empId = ec.empId "
                + "LEFT JOIN empleadoParcial ep ON e.empId = ep.empId "
                + "WHERE e.empActivo = 1 ORDER BY e.empApellido, e.empNombre";
        List<Empleado> empleados = new ArrayList<>();
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                empleados.add(mapear(rs));
            }
        }
        return empleados;
    }

    @Override
    public Optional<Empleado> buscarPorCedula(String cedula) throws SQLException {
        String sql = "SELECT e.empId, e.empCedula, e.empNombre, e.empApellido, e.empTipo, e.empFecha, e.empActivo, ec.ecSueldo, ep.epValorHora "
                + "FROM empleado e "
                + "LEFT JOIN empleadoCompleto ec ON e.empId = ec.empId "
                + "LEFT JOIN empleadoParcial ep ON e.empId = ep.empId "
                + "WHERE e.empCedula = ?";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public Optional<Empleado> buscarPorId(Integer empId) throws SQLException {
        String sql = "SELECT e.empId, e.empCedula, e.empNombre, e.empApellido, e.empTipo, e.empFecha, e.empActivo, ec.ecSueldo, ep.epValorHora "
                + "FROM empleado e "
                + "LEFT JOIN empleadoCompleto ec ON e.empId = ec.empId "
                + "LEFT JOIN empleadoParcial ep ON e.empId = ep.empId "
                + "WHERE e.empId = ?";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        }
    }

    private Empleado mapear(ResultSet rs) throws SQLException {
        Empleado empleado = new Empleado();
        empleado.setEmpId(rs.getInt("empId"));
        empleado.setEmpCedula(rs.getString("empCedula"));
        empleado.setEmpNombre(rs.getString("empNombre"));
        empleado.setEmpApellido(rs.getString("empApellido"));
        empleado.setEmpTipo(rs.getString("empTipo"));
        Date fecha = rs.getDate("empFecha");
        if (fecha != null) {
            empleado.setEmpFecha(fecha.toLocalDate());
        }
        empleado.setEmpActivo(rs.getBoolean("empActivo"));
        BigDecimal sueldo = rs.getBigDecimal("ecSueldo");
        if (sueldo != null) {
            empleado.setSueldoCompleto(sueldo);
        }
        BigDecimal valorHora = rs.getBigDecimal("epValorHora");
        if (valorHora != null) {
            empleado.setValorHora(valorHora);
        }
        return empleado;
    }
}