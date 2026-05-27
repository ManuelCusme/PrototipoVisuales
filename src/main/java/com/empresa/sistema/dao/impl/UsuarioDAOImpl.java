package com.empresa.sistema.dao.impl;

import com.empresa.sistema.config.Conexion;
import com.empresa.sistema.dao.IUsuarioDAO;
import com.empresa.sistema.modelo.Usuario;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class UsuarioDAOImpl implements IUsuarioDAO {

    @Override
    public Optional<Usuario> autenticar(String cedula, String claveHash) throws SQLException {
        String sql = "SELECT usuId, usuCedula, usuClave, usuRol, usuActivo FROM usuario WHERE usuCedula = ? AND usuClave = ? AND usuActivo = 1";
        try (Connection conn = Conexion.getInstancia().getConexion(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cedula);
            ps.setString(2, claveHash);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public Optional<Usuario> buscarActivoPorCedula(String cedula) throws SQLException {
        String sql = "SELECT usuId, usuCedula, usuClave, usuRol, usuActivo FROM usuario WHERE usuCedula = ? AND usuActivo = 1";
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

    private Usuario mapear(ResultSet rs) throws SQLException {
        Usuario usuario = new Usuario();
        usuario.setUsuId(rs.getInt("usuId"));
        usuario.setUsuCedula(rs.getString("usuCedula"));
        usuario.setUsuClave(rs.getString("usuClave"));
        usuario.setUsuRol(rs.getString("usuRol"));
        usuario.setUsuActivo(rs.getBoolean("usuActivo"));
        return usuario;
    }
}