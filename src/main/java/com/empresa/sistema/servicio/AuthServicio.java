package com.empresa.sistema.servicio;

import com.empresa.sistema.dao.IUsuarioDAO;
import com.empresa.sistema.dao.impl.UsuarioDAOImpl;
import com.empresa.sistema.modelo.Usuario;
import com.empresa.sistema.util.PasswordUtil;
import java.sql.SQLException;
import java.util.Optional;

public class AuthServicio {

    private final IUsuarioDAO usuarioDAO;

    public AuthServicio() {
        this(new UsuarioDAOImpl());
    }

    public AuthServicio(IUsuarioDAO usuarioDAO) {
        this.usuarioDAO = usuarioDAO;
    }

    public Optional<Usuario> autenticar(String cedula, String clavePlana) throws SQLException {
        String hash = PasswordUtil.hashSha256(clavePlana);
        return usuarioDAO.autenticar(cedula, hash);
    }
}