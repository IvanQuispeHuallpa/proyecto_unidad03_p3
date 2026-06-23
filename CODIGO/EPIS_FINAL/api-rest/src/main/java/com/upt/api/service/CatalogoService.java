package com.upt.api.service;

import com.upt.api.model.*;
import com.upt.api.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CatalogoService {
    private final EscuelaRepository escuelaRepository;
    private final AulaRepository aulaRepository;
    private final LaboratorioRepository laboratorioRepository;
    private final AmbienteGeneralRepository ambienteGeneralRepository;
    private final ClaseObjetoRepository claseObjetoRepository;

    public CatalogoService(EscuelaRepository escuelaRepository,
                           AulaRepository aulaRepository, LaboratorioRepository laboratorioRepository,
                           AmbienteGeneralRepository ambienteGeneralRepository, ClaseObjetoRepository claseObjetoRepository) {
        this.escuelaRepository = escuelaRepository;
        this.aulaRepository = aulaRepository;
        this.laboratorioRepository = laboratorioRepository;
        this.ambienteGeneralRepository = ambienteGeneralRepository;
        this.claseObjetoRepository = claseObjetoRepository;
    }

    public List<Escuela> listarEscuelas() {
        return escuelaRepository.findAllByOrderByNombreEscuelaAsc().stream()
                .filter(e -> e.getNombreEscuela() != null && e.getNombreEscuela().contains("Ingenieria de Sistemas"))
                .collect(Collectors.toList());
    }
    public List<Aula> listarAulas() { return aulaRepository.findAllByOrderByCodigoAulaAsc(); }
    public List<Laboratorio> listarLaboratorios() { return laboratorioRepository.findAllByOrderByCodigoLaboratorioAsc(); }
    public List<AmbienteGeneral> listarAmbientes() { return ambienteGeneralRepository.findAllByOrderByTipoAmbienteAscNombreAmbienteAsc(); }
    public List<ClaseObjeto> listarClases() { return claseObjetoRepository.findAllByOrderByNombreClaseAsc(); }

    public ClaseObjeto buscarClase(Long id) { return claseObjetoRepository.findById(id).orElseThrow(); }
    public Aula buscarAula(Long id) { return aulaRepository.findById(id).orElseThrow(); }
    public Laboratorio buscarLaboratorio(Long id) { return laboratorioRepository.findById(id).orElseThrow(); }
    public AmbienteGeneral buscarAmbiente(Long id) { return ambienteGeneralRepository.findById(id).orElseThrow(); }
    public Escuela buscarEscuela(Long id) { return escuelaRepository.findById(id).orElseThrow(); }

    public ClaseObjeto guardarClase(String nombre) {
        ClaseObjeto clase = new ClaseObjeto();
        clase.setNombreClase(nombre);
        return claseObjetoRepository.save(clase);
    }

    @Transactional
    public Aula guardarAula(Long idEscuela, String codigo, String descripcion) {
        Aula aula = new Aula();
        aula.setEscuela(buscarEscuela(idEscuela));
        aula.setCodigoAula(codigo);
        aula.setDescripcion(descripcion);
        return aulaRepository.save(aula);
    }

    @Transactional
    public Laboratorio guardarLaboratorio(Long idEscuela, String codigo, String descripcion) {
        Laboratorio laboratorio = new Laboratorio();
        laboratorio.setEscuela(buscarEscuela(idEscuela));
        laboratorio.setCodigoLaboratorio(codigo);
        laboratorio.setDescripcion(descripcion);
        return laboratorioRepository.save(laboratorio);
    }

    public AmbienteGeneral guardarAmbiente(String nombre, String tipo) {
        AmbienteGeneral ambiente = new AmbienteGeneral();
        ambiente.setNombreAmbiente(nombre);
        ambiente.setTipoAmbiente(tipo);
        return ambienteGeneralRepository.save(ambiente);
    }

    @Transactional
    public void eliminarClase(Long id) { claseObjetoRepository.deleteById(id); }
    @Transactional
    public void eliminarAula(Long id) { aulaRepository.deleteById(id); }
    @Transactional
    public void eliminarLaboratorio(Long id) { laboratorioRepository.deleteById(id); }
    @Transactional
    public void eliminarAmbiente(Long id) { ambienteGeneralRepository.deleteById(id); }
}
