package com.upt.api.controller;

import com.upt.api.model.EntregaObjeto;
import com.upt.api.model.HistorialObjeto;
import com.upt.api.model.Objeto;
import com.upt.api.model.ObjetoEvidencia;
import com.upt.api.model.Usuario;
import com.upt.api.repository.EntregaObjetoRepository;
import com.upt.api.repository.HistorialObjetoRepository;
import com.upt.api.repository.ObjetoEvidenciaRepository;
import com.upt.api.service.CatalogoService;
import com.upt.api.service.ObjetoService;
import com.upt.api.service.UsuarioService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ObjetoRestController {

    private final ObjetoService objetoService;
    private final CatalogoService catalogoService;
    private final UsuarioService usuarioService;
    private final EntregaObjetoRepository entregaObjetoRepository;
    private final HistorialObjetoRepository historialObjetoRepository;
    private final ObjetoEvidenciaRepository objetoEvidenciaRepository;

    public ObjetoRestController(ObjetoService objetoService, CatalogoService catalogoService,
                                UsuarioService usuarioService, EntregaObjetoRepository entregaObjetoRepository,
                                HistorialObjetoRepository historialObjetoRepository,
                                ObjetoEvidenciaRepository objetoEvidenciaRepository) {
        this.objetoService = objetoService;
        this.catalogoService = catalogoService;
        this.usuarioService = usuarioService;
        this.entregaObjetoRepository = entregaObjetoRepository;
        this.historialObjetoRepository = historialObjetoRepository;
        this.objetoEvidenciaRepository = objetoEvidenciaRepository;
    }

    private Usuario usuarioActual(Authentication auth) {
        return usuarioService.usuarioActual(auth);
    }

    // --- OBJETOS ---

    @GetMapping("/objetos")
    public List<Objeto> listarObjetos(@RequestParam(required = false) String buscar,
                                       @RequestParam(required = false) String estado,
                                       Authentication auth) {
        return objetoService.listar(buscar, estado, usuarioActual(auth));
    }

    @GetMapping("/objetos/{id}")
    public Objeto obtenerObjeto(@PathVariable Long id) {
        return objetoService.buscar(id);
    }

    @PostMapping("/objetos")
    public ResponseEntity<Map<String, Object>> crearObjeto(@RequestBody Map<String, Object> body, Authentication auth) {
        Usuario usuario = usuarioActual(auth);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No autenticado");
        }
        Objeto objeto = new Objeto();
        objeto.setCodigo((String) body.get("codigo"));
        objeto.setNombreObjeto((String) body.get("nombreObjeto"));
        objeto.setDescripcion((String) body.get("descripcion"));
        objeto.setPersonaEncontro((String) body.get("personaEncontro"));
        String tipoUbicacion = (String) body.get("tipoUbicacion");
        Number idUbicacionNum = (Number) body.get("idUbicacion");
        Number idClaseObjetoNum = (Number) body.get("idClaseObjeto");
        if (tipoUbicacion == null || idUbicacionNum == null || idClaseObjetoNum == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "faltan campos requeridos");
        }
        Objeto guardado = objetoService.registrar(objeto, tipoUbicacion, idUbicacionNum.longValue(),
                idClaseObjetoNum.longValue(), usuario, null);
        Map<String, Object> res = new HashMap<>();
        res.put("id", guardado.getIdObjeto());
        res.put("codigo", guardado.getCodigo());
        res.put("estado", guardado.getEstado());
        return ResponseEntity.status(HttpStatus.CREATED).body(res);
    }

    @PutMapping("/objetos/{id}")
    public ResponseEntity<Map<String, Object>> actualizarObjeto(@PathVariable Long id,
                                                                 @RequestBody Map<String, Object> body,
                                                                 Authentication auth) {
        Usuario usuario = usuarioActual(auth);
        if (usuario == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "No autenticado");
        }
        Objeto datos = new Objeto();
        datos.setCodigo((String) body.get("codigo"));
        datos.setNombreObjeto((String) body.get("nombreObjeto"));
        datos.setDescripcion((String) body.get("descripcion"));
        datos.setPersonaEncontro((String) body.get("personaEncontro"));
        String tipoUbicacion = (String) body.get("tipoUbicacion");
        Number idUbicacionNum = (Number) body.get("idUbicacion");
        Number idClaseObjetoNum = (Number) body.get("idClaseObjeto");
        if (tipoUbicacion == null || idUbicacionNum == null || idClaseObjetoNum == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "faltan campos requeridos");
        }
        Objeto actualizado = objetoService.actualizar(id, datos, tipoUbicacion, idUbicacionNum.longValue(),
                idClaseObjetoNum.longValue(), usuario);
        Map<String, Object> res = new HashMap<>();
        res.put("id", actualizado.getIdObjeto());
        res.put("estado", actualizado.getEstado());
        return ResponseEntity.ok(res);
    }

    @PostMapping("/objetos/{id}/confirmar")
    public ResponseEntity<Map<String, Object>> confirmarObjeto(@PathVariable Long id,
                                                               @RequestBody(required = false) Map<String, Object> body,
                                                               Authentication auth) {
        Usuario tutor = usuarioActual(auth);
        if (tutor == null || !"TUTOR".equalsIgnoreCase(tutor.getTipoUsuario())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo tutoria");
        }
        String observacion = body != null ? (String) body.get("observacion") : null;
        objetoService.confirmar(id, tutor, observacion);
        return ResponseEntity.ok(Map.of("mensaje", "Confirmado"));
    }

    @PostMapping("/objetos/{id}/rechazar")
    public ResponseEntity<Map<String, Object>> rechazarObjeto(@PathVariable Long id,
                                                              @RequestBody(required = false) Map<String, Object> body,
                                                              Authentication auth) {
        Usuario tutor = usuarioActual(auth);
        if (tutor == null || !"TUTOR".equalsIgnoreCase(tutor.getTipoUsuario())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo tutoria");
        }
        String observacion = body != null ? (String) body.get("observacion") : null;
        objetoService.rechazar(id, tutor, observacion);
        return ResponseEntity.ok(Map.of("mensaje", "Rechazado"));
    }

    // --- FOTOS ---

    @GetMapping("/objetos/{id}/fotos")
    public List<ObjetoEvidencia> fotosObjeto(@PathVariable Long id) {
        return objetoService.fotosReporte(id);
    }

    // --- ENTREGAS ---

    @GetMapping("/objetos/{id}/entregas")
    public List<EntregaObjeto> entregasObjeto(@PathVariable Long id) {
        return entregaObjetoRepository.findByObjetoIdObjetoOrderByFechaEntregaDesc(id);
    }

    @GetMapping("/entregas")
    public List<EntregaObjeto> listarEntregas() {
        return entregaObjetoRepository.findAllByOrderByFechaEntregaDesc();
    }

    @PostMapping("/objetos/{id}/entregar")
    public ResponseEntity<Map<String, Object>> entregarObjeto(@PathVariable Long id,
                                                              @RequestBody Map<String, Object> body,
                                                              Authentication auth) {
        Usuario tutor = usuarioActual(auth);
        if (tutor == null || !"TUTOR".equalsIgnoreCase(tutor.getTipoUsuario())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo tutoria");
        }
        EntregaObjeto entrega = new EntregaObjeto();
        entrega.setTipoReceptor((String) body.get("tipoReceptor"));
        entrega.setNombreReceptor((String) body.get("nombreReceptor"));
        entrega.setApellidosReceptor((String) body.get("apellidosReceptor"));
        entrega.setDocumentoReceptor((String) body.get("documentoReceptor"));
        entrega.setCodigoEstudiante((String) body.get("codigoEstudiante"));
        entrega.setTelefono((String) body.get("telefono"));
        entrega.setEmail((String) body.get("email"));
        EntregaObjeto guardada = objetoService.entregar(id, entrega, tutor, null);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("idEntrega", guardada.getIdEntrega(), "mensaje", "Entrega registrada"));
    }

    @PostMapping("/entregas/{id}/anular")
    public ResponseEntity<Map<String, Object>> anularEntrega(@PathVariable Long id,
                                                             @RequestBody Map<String, Object> body,
                                                             Authentication auth) {
        Usuario tutor = usuarioActual(auth);
        if (tutor == null || !"TUTOR".equalsIgnoreCase(tutor.getTipoUsuario())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Solo tutoria");
        }
        String motivo = (String) body.get("motivo");
        if (motivo == null || motivo.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "motivo requerido");
        }
        objetoService.anularEntrega(id, tutor, motivo);
        return ResponseEntity.ok(Map.of("mensaje", "Entrega anulada"));
    }

    // --- HISTORIAL ---

    @GetMapping("/historial")
    public List<HistorialObjeto> listarHistorial() {
        return historialObjetoRepository.findAllByOrderByFechaDesc();
    }

    @GetMapping("/objetos/{id}/historial")
    public List<HistorialObjeto> historialObjeto(@PathVariable Long id) {
        return historialObjetoRepository.findByObjetoIdObjetoOrderByFechaDesc(id);
    }

    // --- ESTADISTICAS ---

    @GetMapping("/estadisticas")
    public Map<String, Long> estadisticas() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total", objetoService.total());
        stats.put("entregados", objetoService.totalEntregados());
        stats.put("noEntregados", objetoService.totalNoEntregados());
        stats.put("pendientes", objetoService.totalPendientes());
        return stats;
    }

    // --- CATALOGOS ---

    @GetMapping("/catalogos/clases")
    public List<?> clases() { return catalogoService.listarClases(); }

    @GetMapping("/catalogos/aulas")
    public List<?> aulas() { return catalogoService.listarAulas(); }

    @GetMapping("/catalogos/laboratorios")
    public List<?> laboratorios() { return catalogoService.listarLaboratorios(); }

    @GetMapping("/catalogos/ambientes")
    public List<?> ambientes() { return catalogoService.listarAmbientes(); }

    @GetMapping("/catalogos/escuelas")
    public List<?> escuelas() { return catalogoService.listarEscuelas(); }
}
