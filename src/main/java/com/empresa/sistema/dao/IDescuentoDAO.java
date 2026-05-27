package com.empresa.sistema.dao;

import com.empresa.sistema.modelo.Descuento;
import java.math.BigDecimal;
import java.sql.SQLException;

public interface IDescuentoDAO {

    boolean insertar(Descuento descuento) throws SQLException;

    BigDecimal totalDescuentosPorCedulaYMes(String cedula, int anio, int mes) throws SQLException;
}