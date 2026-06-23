package com.upt.objetos.service;

import com.upt.objetos.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
public class ObjetoService {
    private final ApiClient api;
    private final CatalogoService catalogoService;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public ObjetoService(ApiClient api, CatalogoService catalogoService) {
        this.api = api;
        this.catalogoService = catalogoService;
    }

    public List<Objeto> listar(String buscar, String estado, Usuario usuario) {
        List<Objeto> todos = api.getObjetos();
        String filtro = (buscar == null || buscar.isBlank()) ? null : buscar.trim().toLowerCase();
        String est = (estado == null || estado.isBlank()) ? null : estado;

        if (esAlumno(usuario)) {
            if (Objeto.ESTADO_PENDIENTE.equals(est) || Objeto.ESTADO_RECHAZADO.equals(est)) est = null;
            String e = est;
            String f = filtro;
            return todos.stream()
                .filter(o -> e == null || o.getEstado().equals(e))
                .filter(o -> !o.isPendienteConfirmacion() && !o.isRechazado())
                .filter(o -> f == null || matchFiltro(o, f))
                .toList();
        }

        String e = est;
        String f = filtro;
        return todos.stream()
            .filter(o -> e == null || o.getEstado().equals(e))
            .filter(o -> f == null || matchFiltro(o, f))
            .toList();
    }

    private boolean matchFiltro(Objeto o, String filtro) {
        if (o.getCodigo() != null && o.getCodigo().toLowerCase().contains(filtro)) return true;
        if (o.getNombreObjeto() != null && o.getNombreObjeto().toLowerCase().contains(filtro)) return true;
        if (o.getPersonaEncontro() != null && o.getPersonaEncontro().toLowerCase().contains(filtro)) return true;
        if (o.getDescripcion() != null && o.getDescripcion().toLowerCase().contains(filtro)) return true;
        if (o.getEstado() != null && o.getEstado().toLowerCase().contains(filtro)) return true;
        return false;
    }

    public List<Objeto> listarTodos() { return api.getObjetos(); }

    public List<Objeto> listarNoEntregados() {
        return api.getObjetos().stream()
            .filter(o -> Objeto.ESTADO_NO_ENTREGADO.equals(o.getEstado()))
            .toList();
    }

    public List<Objeto> listarPendientesConfirmacion() {
        return api.getObjetos().stream()
            .filter(o -> Objeto.ESTADO_PENDIENTE.equals(o.getEstado()))
            .toList();
    }

    public Objeto buscar(Long id) {
        Objeto o = api.getObjeto(id);
        if (o == null) throw new IllegalArgumentException("Objeto no encontrado");
        return o;
    }

    public Objeto nuevoObjeto() {
        Objeto objeto = new Objeto();
        objeto.setCodigo(generarCodigo());
        objeto.setFechaEncontrado(LocalDate.now());
        objeto.setEstado(Objeto.ESTADO_PENDIENTE);
        return objeto;
    }

    public Objeto registrar(Objeto objeto, String tipoUbicacion, Long idUbicacion, Long idClaseObjeto, Usuario usuario, MultipartFile[] fotos) {
        validarUsuario(usuario);
        if (objeto.getCodigo() == null || objeto.getCodigo().isBlank()) objeto.setCodigo(generarCodigo());
        objeto.setClaseObjeto(catalogoService.buscarClase(idClaseObjeto));
        objeto.setUsuarioReporto(usuario);
        objeto.setFechaReporte(LocalDateTime.now());
        if (esTutor(usuario)) {
            objeto.setEstado(Objeto.ESTADO_NO_ENTREGADO);
            objeto.setUsuarioConfirmo(usuario);
            objeto.setFechaPublicacion(LocalDateTime.now());
            objeto.setObservacionRevision("Reporte registrado directamente por tutoria.");
        } else {
            objeto.setEstado(Objeto.ESTADO_PENDIENTE);
            objeto.setFechaPublicacion(null);
            objeto.setUsuarioConfirmo(null);
        }
        asignarUbicacion(objeto, tipoUbicacion, idUbicacion);
        Objeto guardado = api.createObjeto(objeto);
        guardarEvidencias(guardado, null, usuario, ObjetoEvidencia.TIPO_REPORTE, fotos, fotos != null);
        registrarHistorial(guardado, usuario, "Reportado", esTutor(usuario) ? "Objeto registrado y publicado por tutoria." : "Objeto pendiente de confirmacion por tutoria.");
        if (esTutor(usuario)) {
            registrarHistorial(guardado, usuario, "Confirmado", "Confirmacion automatica por registro directo de tutoria.");
        }
        return guardado;
    }

    public Objeto actualizar(Long id, Objeto datos, String tipoUbicacion, Long idUbicacion, Long idClaseObjeto, Usuario usuario) {
        Objeto objeto = buscar(id);
        objeto.setCodigo(datos.getCodigo());
        objeto.setNombreObjeto(datos.getNombreObjeto());
        objeto.setDescripcion(datos.getDescripcion());
        objeto.setFechaEncontrado(datos.getFechaEncontrado());
        objeto.setPersonaEncontro(datos.getPersonaEncontro());
        objeto.setClaseObjeto(catalogoService.buscarClase(idClaseObjeto));
        asignarUbicacion(objeto, tipoUbicacion, idUbicacion);
        api.updateObjeto(id, objeto);
        registrarHistorial(objeto, usuario, "Modificado", null);
        return objeto;
    }

    public void confirmar(Long idObjeto, Usuario tutor, String observacion) {
        validarTutor(tutor);
        Objeto objeto = buscar(idObjeto);
        if (!objeto.isPendienteConfirmacion()) {
            throw new IllegalStateException("Solo se pueden confirmar objetos pendientes.");
        }
        objeto.setEstado(Objeto.ESTADO_NO_ENTREGADO);
        objeto.setUsuarioConfirmo(tutor);
        objeto.setFechaPublicacion(LocalDateTime.now());
        objeto.setObservacionRevision(limpiarObservacion(observacion));
        api.updateObjeto(idObjeto, objeto);
        registrarHistorial(objeto, tutor, "Confirmado", objeto.getObservacionRevision());
    }

    public void rechazar(Long idObjeto, Usuario tutor, String observacion) {
        validarTutor(tutor);
        Objeto objeto = buscar(idObjeto);
        if (!objeto.isPendienteConfirmacion()) {
            throw new IllegalStateException("Solo se pueden rechazar objetos pendientes.");
        }
        objeto.setEstado(Objeto.ESTADO_RECHAZADO);
        objeto.setUsuarioConfirmo(tutor);
        objeto.setObservacionRevision(limpiarObservacion(observacion));
        api.updateObjeto(idObjeto, objeto);
        registrarHistorial(objeto, tutor, "Rechazado", objeto.getObservacionRevision());
    }

    public EntregaObjeto entregar(Long idObjeto, EntregaObjeto entrega, Usuario usuarioEntrego, MultipartFile[] fotos) {
        validarTutor(usuarioEntrego);
        Objeto objeto = buscar(idObjeto);
        if (!objeto.isNoEntregado()) {
            throw new IllegalStateException("Solo se pueden entregar objetos confirmados y no entregados.");
        }
        if (api.getEntregaActiva(idObjeto) != null) {
            throw new IllegalStateException("El objeto ya tiene una entrega activa.");
        }
        entrega.setObjeto(objeto);
        entrega.setUsuarioEntrego(usuarioEntrego);
        entrega.setAnulada(false);
        EntregaObjeto guardada = api.createEntrega(entrega);
        guardarEvidencias(objeto, guardada, usuarioEntrego, ObjetoEvidencia.TIPO_ENTREGA, fotos, fotos != null);
        objeto.setEstado(Objeto.ESTADO_ENTREGADO);
        api.updateObjeto(idObjeto, objeto);
        registrarHistorial(objeto, usuarioEntrego, "Entregado", "Entrega registrada por tutoria.");
        return guardada;
    }

    public void anularEntrega(Long idEntrega, Usuario tutor, String motivo) {
        validarTutor(tutor);
        api.anularEntrega(idEntrega, limpiarObservacion(motivo));
        // ponytail: API handles the estado toggle for the related objeto
    }

    public List<ObjetoEvidencia> fotosReporte(Long idObjeto) {
        return List.of();
        // ponytail: evidencia is stored locally, API endpoint needed if cross-ref needed
    }

    public List<ObjetoEvidencia> fotosEntrega(Long idEntrega) {
        return List.of();
        // ponytail: evidencia is stored locally
    }

    public EntregaObjeto entregaActiva(Long idObjeto) {
        return api.getEntregaActiva(idObjeto);
    }

    public List<EntregaObjeto> listarEntregas() {
        return api.getEntregas();
    }

    public List<HistorialObjeto> listarHistorial() {
        return api.getHistorial();
    }

    public long total() { return api.getObjetos().size(); }
    public long totalEntregados() { return api.getObjetos().stream().filter(Objeto::isEntregado).count(); }
    public long totalNoEntregados() { return api.getObjetos().stream().filter(Objeto::isNoEntregado).count(); }
    public long totalPendientes() { return api.getObjetos().stream().filter(Objeto::isPendienteConfirmacion).count(); }

    public String generarCodigo() {
        long numero = api.getObjetos().size() + 1;
        String codigo;
        do {
            codigo = String.format("%04d", numero++);
        } while (codigoYaExiste(codigo));
        return codigo;
    }

    private boolean codigoYaExiste(String codigo) {
        return api.getObjetos().stream().anyMatch(o -> codigo.equals(o.getCodigo()));
    }

    private void asignarUbicacion(Objeto objeto, String tipoUbicacion, Long idUbicacion) {
        objeto.setAula(null);
        objeto.setLaboratorio(null);
        objeto.setAmbienteGeneral(null);
        if (idUbicacion == null) throw new IllegalArgumentException("Debe seleccionar una ubicacion.");
        if ("AULA".equalsIgnoreCase(tipoUbicacion)) objeto.setAula(catalogoService.buscarAula(idUbicacion));
        else if ("LABORATORIO".equalsIgnoreCase(tipoUbicacion)) objeto.setLaboratorio(catalogoService.buscarLaboratorio(idUbicacion));
        else if ("AMBIENTE".equalsIgnoreCase(tipoUbicacion)) objeto.setAmbienteGeneral(catalogoService.buscarAmbiente(idUbicacion));
        else throw new IllegalArgumentException("Tipo de ubicacion invalido.");
    }

    private void guardarEvidencias(Objeto objeto, EntregaObjeto entrega, Usuario usuario, String tipo, MultipartFile[] fotos, boolean obligatorio) {
        List<MultipartFile> validas = fotos == null ? List.of() : java.util.Arrays.stream(fotos)
                .filter(f -> f != null && !f.isEmpty())
                .toList();
        if (obligatorio && validas.isEmpty()) {
            throw new IllegalArgumentException("Debe adjuntar al menos una foto como evidencia.");
        }
        if (validas.size() > 2) {
            throw new IllegalArgumentException("Solo puede adjuntar una o dos fotos como evidencia.");
        }
        for (MultipartFile foto : validas) {
            guardarArchivo(foto);
        }
    }

    private String guardarArchivo(MultipartFile foto) {
        String contentType = foto.getContentType();
        if (contentType == null || !contentType.toLowerCase(Locale.ROOT).startsWith("image/")) {
            throw new IllegalArgumentException("Las evidencias deben ser imagenes.");
        }
        String extension = extension(foto.getOriginalFilename());
        String nombre = UUID.randomUUID() + extension;
        try {
            Path carpeta = Paths.get(uploadDir, "objetos").toAbsolutePath().normalize();
            Files.createDirectories(carpeta);
            Files.copy(foto.getInputStream(), carpeta.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
            return "/uploads/objetos/" + nombre;
        } catch (IOException ex) {
            throw new IllegalStateException("No se pudo guardar la evidencia fotografica.");
        }
    }

    private String extension(String nombreOriginal) {
        if (nombreOriginal == null || !nombreOriginal.contains(".")) return ".jpg";
        String ext = nombreOriginal.substring(nombreOriginal.lastIndexOf('.')).toLowerCase(Locale.ROOT);
        if (!List.of(".jpg", ".jpeg", ".png", ".gif", ".webp").contains(ext)) {
            throw new IllegalArgumentException("Formato de imagen no permitido. Use JPG, PNG, GIF o WEBP.");
        }
        return ext;
    }

    private String limpiarObservacion(String observacion) {
        if (observacion == null || observacion.isBlank()) return null;
        String texto = observacion.trim();
        return texto.length() > 300 ? texto.substring(0, 300) : texto;
    }

    private void registrarHistorial(Objeto objeto, Usuario usuario, String accion, String detalle) {
        // ponytail: historial is managed by the API
    }

    private void validarUsuario(Usuario usuario) {
        if (usuario == null) throw new IllegalStateException("No se pudo identificar al usuario autenticado.");
    }

    private void validarTutor(Usuario usuario) {
        validarUsuario(usuario);
        if (!esTutor(usuario)) {
            throw new IllegalStateException("Esta accion solo puede realizarla la tutora.");
        }
    }

    private boolean esTutor(Usuario usuario) {
        return usuario != null && "TUTOR".equalsIgnoreCase(usuario.getTipoUsuario());
    }

    private boolean esAlumno(Usuario usuario) {
        return usuario != null && "ALUMNO".equalsIgnoreCase(usuario.getTipoUsuario());
    }
}
