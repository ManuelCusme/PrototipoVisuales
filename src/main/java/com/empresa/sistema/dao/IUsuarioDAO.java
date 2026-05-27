package com.empresa.sistema.dao;

import com.empresa.sistema.modelo.Usuario;
import java.sql.SQLException;
import java.util.Optional;

public interface IUsuarioDAO {

    Optional<Usuario> autenticar(String cedula, String claveHash) throws SQLException;

    Optional<Usuario> buscarActivoPorCedula(String cedula) throws SQLException;
}