package com.petsync.service;

import com.petsync.dao.UsuarioDAO;
import com.petsync.model.Usuario;
import java.sql.SQLException;

public class AuthService {

    private final UsuarioDAO usuarioDAO = new UsuarioDAO();

    public Usuario login(String usuario, String senha) throws SQLException {
        if (usuario == null || usuario.trim().isEmpty()) {
            throw new IllegalArgumentException("Usuario e obrigatorio.");
        }
        if (senha == null || senha.trim().isEmpty()) {
            throw new IllegalArgumentException("Senha e obrigatoria.");
        }
        return usuarioDAO.autenticar(usuario.trim(), senha.trim());
    }
}
