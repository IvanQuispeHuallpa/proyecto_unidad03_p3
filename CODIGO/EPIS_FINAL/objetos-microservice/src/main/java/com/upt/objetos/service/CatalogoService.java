package com.upt.objetos.service;

import com.upt.objetos.model.*;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class CatalogoService {
    private final ApiClient api;

    public CatalogoService(ApiClient api) { this.api = api; }

    public List<ClaseObjeto> listarClases() { return api.getClases(); }
    public List<Aula> listarAulas() { return api.getAulas(); }
    public List<Laboratorio> listarLaboratorios() { return api.getLaboratorios(); }
    public List<AmbienteGeneral> listarAmbientes() { return api.getAmbientes(); }
    public ClaseObjeto buscarClase(Long id) { return api.getClase(id); }
    public Aula buscarAula(Long id) { return api.getAula(id); }
    public Laboratorio buscarLaboratorio(Long id) { return api.getLaboratorio(id); }
    public AmbienteGeneral buscarAmbiente(Long id) { return api.getAmbiente(id); }
}
