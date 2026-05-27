package com.empresa.sistema.dao.impl;

import com.empresa.sistema.config.Conexion;
import com.empresa.sistema.dao.IDescuentoDAO;
import com.empresa.sistema.modelo.Descuento;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DescuentoDAOImpl implements IDescuentoDAO {

    @Override
    public boolean insertar(Descuento descuento) throws SQLException {
        String sql = "INSERT INTO descuento (desIdAsi, desMonto, desConcepto) VALUES (?, ?, ?)";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, descuento.getDesIdAsi());
            ps.setBigDecimal(2, descuento.getDesMonto());
            ps.setString(3, descuento.getDesConcepto());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public BigDecimal totalDescuentosPorCedulaYMes(String cedula, int anio, int mes) throws SQLException {
        String sql = "SELECT COALESCE(SUM(d.desMonto), 0) AS total "
                + "FROM descuento d INNER JOIN asistencia a ON d.desIdAsi = a.asiId "
                + "INNER JOIN empleado e ON a.asiIdEmp = e.empId "
                + "WHERE e.empCedula = ? AND YEAR(a.asiFecha) = ? AND MONTH(a.asiFecha) = ?";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            ps.setInt(2, anio);
            ps.setInt(3, mes);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
                return BigDecimal.ZERO;
            }
        }
    }
}