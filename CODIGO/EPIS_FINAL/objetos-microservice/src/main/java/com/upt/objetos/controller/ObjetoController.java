package com.upt.objetos.controller;

import com.upt.objetos.model.EntregaObjeto;
import com.upt.objetos.model.Objeto;
import com.upt.objetos.model.Usuario;
import com.upt.objetos.service.CatalogoService;
import com.upt.objetos.service.ObjetoService;
import com.upt.objetos.service.UsuarioService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ObjetoController {

    private final ObjetoService objetoService;
    private final CatalogoService catalogoService;
    private final UsuarioService usuarioService;

    public ObjetoController(ObjetoService objetoService, CatalogoService catalogoService,
                            UsuarioService usuarioService) {
        this.objetoService = objetoService;
        this.catalogoService = catalogoService;
        this.usuarioService = usuarioService;
    }

    @ModelAttribute("usuarioActual")
    public Usuario usuarioActual(Authentication authentication) {
        return usuarioService.usuarioActual(authentication);
    }

    // --- OBJETOS ---

    @GetMapping({"/", "/objetos"})
    public String listar(@RequestParam(required = false) String buscar, @RequestParam(required = false) String estado,
                         Model model, Authentication authentication) {
        Usuario usuario = usuarioService.usuarioActual(authentication);
        List<Objeto> objetos = objetoService.listar(buscar, estado, usuario);
        model.addAttribute("objetos", objetos);
        model.addAttribute("noEntregados", objetos.stream().filter(Objeto::isNoEntregado).count());
        model.addAttribute("entregados", objetos.stream().filter(Objeto::isEntregado).count());
        model.addAttribute("pendientes", objetos.stream().filter(Objeto::isPendienteConfirmacion).count());
        model.addAttribute("totalObjetos", objetos.size());
        model.addAttribute("buscar", buscar);
        model.addAttribute("estado", estado);
        return "objetos/lista";
    }

    @GetMapping("/objetos/nuevo")
    public String nuevo(Model model) {
        cargarCatalogos(model);
        model.addAttribute("objeto", objetoService.nuevoObjeto());
        model.addAttribute("modo", "nuevo");
        model.addAttribute("formAction", "/objetos/guardar");
        return "objetos/formulario";
    }

    @PostMapping("/objetos/guardar")
    public String guardar(@ModelAttribute Objeto objeto, @RequestParam String tipoUbicacion,
                          @RequestParam Long idUbicacion, @RequestParam Long idClaseObjeto,
                          @RequestParam(required = false) MultipartFile[] fotos,
                          Authentication authentication, RedirectAttributes redirect) {
        try {
            Usuario usuario = usuarioService.usuarioActual(authentication);
            Objeto guardado = objetoService.registrar(objeto, tipoUbicacion, idUbicacion, idClaseObjeto, usuario, fotos);
            redirect.addFlashAttribute("ok", guardado.isPendienteConfirmacion()
                    ? "Objeto reportado. Queda pendiente de confirmacion por la tutora."
                    : "Objeto registrado y publicado correctamente.");
            return "redirect:/objetos";
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/objetos/nuevo";
        }
    }

    @GetMapping("/objetos/pendientes")
    public String pendientes(Model model) {
        List<Objeto> objetos = objetoService.listarPendientesConfirmacion();
        model.addAttribute("objetos", objetos);
        return "objetos/pendientes";
    }

    @PostMapping("/objetos/confirmar/{id}")
    public String confirmar(@PathVariable Long id, @RequestParam(required = false) String observacion,
                            Authentication authentication, RedirectAttributes redirect) {
        try {
            objetoService.confirmar(id, usuarioService.usuarioActual(authentication), observacion);
            redirect.addFlashAttribute("ok", "Objeto confirmado y publicado en el catalogo.");
        } catch (Exception ex) { redirect.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/objetos/pendientes";
    }

    @PostMapping("/objetos/rechazar/{id}")
    public String rechazar(@PathVariable Long id, @RequestParam(required = false) String observacion,
                           Authentication authentication, RedirectAttributes redirect) {
        try {
            objetoService.rechazar(id, usuarioService.usuarioActual(authentication), observacion);
            redirect.addFlashAttribute("ok", "Reporte rechazado correctamente.");
        } catch (Exception ex) { redirect.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/objetos/pendientes";
    }

    @GetMapping("/objetos/editar/{id}")
    public String editar(@PathVariable Long id, Model model) {
        cargarCatalogos(model);
        model.addAttribute("objeto", objetoService.buscar(id));
        model.addAttribute("modo", "editar");
        model.addAttribute("formAction", "/objetos/actualizar/" + id);
        return "objetos/formulario";
    }

    @PostMapping("/objetos/actualizar/{id}")
    public String actualizar(@PathVariable Long id, @ModelAttribute Objeto objeto,
                             @RequestParam String tipoUbicacion, @RequestParam Long idUbicacion,
                             @RequestParam Long idClaseObjeto, Authentication authentication, RedirectAttributes redirect) {
        try {
            objetoService.actualizar(id, objeto, tipoUbicacion, idUbicacion, idClaseObjeto, usuarioService.usuarioActual(authentication));
            redirect.addFlashAttribute("ok", "Objeto modificado correctamente.");
        } catch (Exception ex) { redirect.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/objetos";
    }

    // --- ENTREGAS ---

    @GetMapping("/entregas")
    public String listarEntregas(Model model) {
        try {
            List<EntregaObjeto> entregas = objetoService.listarEntregas();
            model.addAttribute("entregas", entregas);
            model.addAttribute("fotosPorEntrega", entregas.stream().collect(Collectors.toMap(EntregaObjeto::getIdEntrega, e -> objetoService.fotosEntrega(e.getIdEntrega()))));
            model.addAttribute("objetosPendientes", objetoService.listarNoEntregados());
        } catch (Exception ex) {
            model.addAttribute("entregas", List.of());
            model.addAttribute("objetosPendientes", List.of());
            model.addAttribute("error", "No se pudieron cargar las entregas. Intente nuevamente.");
        }
        return "entregas/lista";
    }

    @GetMapping("/entregas/nuevo/{idObjeto}")
    public String nuevaEntrega(@PathVariable Long idObjeto, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("objeto", objetoService.buscar(idObjeto));
            model.addAttribute("entrega", new EntregaObjeto());
            return "entregas/formulario";
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", "Objeto no encontrado.");
            return "redirect:/entregas";
        }
    }

    @PostMapping("/entregas/guardar")
    public String guardarEntrega(@RequestParam Long idObjeto, @ModelAttribute EntregaObjeto entrega,
                                 @RequestParam(required = false) MultipartFile[] fotos,
                                 Authentication authentication, RedirectAttributes redirect) {
        try {
            objetoService.entregar(idObjeto, entrega, usuarioService.usuarioActual(authentication), fotos);
            redirect.addFlashAttribute("ok", "Entrega registrada correctamente.");
        } catch (Exception ex) { redirect.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/entregas";
    }

    @PostMapping("/entregas/anular/{idEntrega}")
    public String anularEntrega(@PathVariable Long idEntrega, @RequestParam String motivo,
                                Authentication authentication, RedirectAttributes redirect) {
        try {
            objetoService.anularEntrega(idEntrega, usuarioService.usuarioActual(authentication), motivo);
            redirect.addFlashAttribute("ok", "Entrega anulada. El objeto volvio a estado no entregado.");
        } catch (Exception ex) { redirect.addFlashAttribute("error", ex.getMessage()); }
        return "redirect:/entregas";
    }

    // --- HISTORIAL ---

    @GetMapping("/historial")
    public String listarHistorial(Model model) {
        model.addAttribute("historial", objetoService.listarHistorial());
        return "historial/lista";
    }

    // --- LOGIN ---

    @GetMapping("/login")
    public String login(@RequestParam(required = false) String error, @RequestParam(required = false) String logout, Model model) {
        if (Boolean.TRUE.toString().equals(error)) model.addAttribute("error", true);
        if (Boolean.TRUE.toString().equals(logout)) model.addAttribute("logout", true);
        return "login";
    }

    @GetMapping("/acceso-denegado")
    public String accesoDenegado() {
        return "acceso-denegado";
    }

    // --- HELPERS ---

    private void cargarCatalogos(Model model) {
        model.addAttribute("clases", catalogoService.listarClases());
        model.addAttribute("aulas", catalogoService.listarAulas());
        model.addAttribute("laboratorios", catalogoService.listarLaboratorios());
        model.addAttribute("ambientes", catalogoService.listarAmbientes());
    }
}
