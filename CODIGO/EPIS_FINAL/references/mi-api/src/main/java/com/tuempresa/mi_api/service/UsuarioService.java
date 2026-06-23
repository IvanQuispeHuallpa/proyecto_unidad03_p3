/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.tuempresa.mi_api.service;

import com.tuempresa.mi_api.model.Usuario;
import com.tuempresa.mi_api.repository.UsuarioRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository repo;

    public List<Usuario> listar()
    { return repo.findAll(); }
    public Usuario buscar(Long id)
    { return repo.findById(id).orElseThrow(); }
    public Usuario guardar(Usuario u)
    { return repo.save(u); }
    public void eliminar(Long id)
    { repo.deleteById(id); }
}