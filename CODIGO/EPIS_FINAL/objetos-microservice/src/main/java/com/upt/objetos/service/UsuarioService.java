package com.upt.objetos.service;

import com.upt.objetos.model.Usuario;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

@Service
public class UsuarioService {
    private final ApiClient api;

    public UsuarioService(ApiClient api) { this.api = api; }

    public Usuario usuarioActual(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) return null;
        return api.getUsuarioByUsername(authentication.getName());
    }
}
