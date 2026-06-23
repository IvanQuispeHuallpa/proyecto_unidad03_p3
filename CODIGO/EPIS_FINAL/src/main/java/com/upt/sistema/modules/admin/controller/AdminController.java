package com.upt.sistema.modules.admin.controller;

import com.upt.sistema.modules.objetos.model.Usuario;
import com.upt.sistema.modules.objetos.service.UsuarioService;
import static com.upt.sistema.modules.objetos.service.UsuarioService.EMAIL_INSTITUCIONAL_REGEX;
import com.upt.sistema.modules.sista.service.SistaMigradoService;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AdminController {

    private final UsuarioService usuarioService;
    private final SistaMigradoService sistaService;

    public AdminController(UsuarioService usuarioService, SistaMigradoService sistaService) {
        this.usuarioService = usuarioService;
        this.sistaService = sistaService;
    }

    // --- SMTP ---

    @GetMapping("/admin/smtp")
    public String smtpConfig(Model model) {
        model.addAttribute("smtpHost", sistaService.obtenerConfiguracion("smtp_host", ""));
        model.addAttribute("smtpPort", sistaService.obtenerConfiguracion("smtp_port", "587"));
        model.addAttribute("smtpUsername", sistaService.obtenerConfiguracion("smtp_username", ""));
        model.addAttribute("smtpFrom", sistaService.obtenerConfiguracion("smtp_from", ""));
        model.addAttribute("smtpTls", sistaService.obtenerConfiguracion("smtp_tls", "true"));
        return "admin/smtp-config";
    }

    @PostMapping("/admin/smtp")
    public String guardarSmtp(@RequestParam String smtpHost, @RequestParam String smtpPort,
                              @RequestParam String smtpUsername, @RequestParam(required = false) String smtpPassword,
                              @RequestParam String smtpFrom, @RequestParam String smtpTls, RedirectAttributes redirect) {
        try {
            sistaService.guardarConfiguracion("smtp_host", smtpHost.trim());
            sistaService.guardarConfiguracion("smtp_port", smtpPort.trim());
            sistaService.guardarConfiguracion("smtp_username", smtpUsername.trim());
            sistaService.guardarConfiguracion("smtp_from", smtpFrom.trim());
            sistaService.guardarConfiguracion("smtp_tls", smtpTls.trim());
            if (smtpPassword != null && !smtpPassword.isBlank()) {
                sistaService.guardarConfiguracion("smtp_password", smtpPassword.trim());
            }
            redirect.addFlashAttribute("ok", "Configuracion SMTP guardada correctamente.");
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", "Error al guardar: " + ex.getMessage());
        }
        return "redirect:/admin/smtp";
    }

    // --- USUARIOS ---

    @GetMapping("/admin/usuarios")
    public String listarUsuarios(@RequestParam(required = false) String buscar, @RequestParam(required = false) String rol,
                                 @RequestParam(required = false, defaultValue = "asc") String orden,
                                 @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "10") int size, Model model) {
        Page<Usuario> paginaUsuarios = usuarioService.filtrarUsuarios(buscar, rol, orden, page, size);
        model.addAttribute("usuariosPage", paginaUsuarios);
        model.addAttribute("usuarios", paginaUsuarios.getContent());
        model.addAttribute("buscar", buscar);
        model.addAttribute("rol", rol);
        model.addAttribute("orden", orden);
        model.addAttribute("currentPage", page);
        model.addAttribute("totalPages", paginaUsuarios.getTotalPages());
        model.addAttribute("totalItems", paginaUsuarios.getTotalElements());
        return "admin/usuarios-lista";
    }

    @GetMapping("/admin/usuarios/exportar")
    public void exportarCSV(@RequestParam(required = false) String buscar, @RequestParam(required = false) String rol,
                            @RequestParam(required = false, defaultValue = "asc") String orden, HttpServletResponse response) throws IOException {
        response.setContentType("text/csv; charset=UTF-8");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment; filename=\"usuarios_epis.csv\"");
        List<Usuario> usuarios = usuarioService.filtrarUsuariosSinPaginacion(buscar, rol, orden);
        try (PrintWriter writer = response.getWriter()) {
            writer.write('\uFEFF');
            writer.println("Nombre,Apellidos,Email,DNI,Telefono,Rol,Codigo Alumno,Acceso");
            for (Usuario u : usuarios) {
                String acceso = u.getLogin() != null ? (u.getLogin().getActivo() ? "Activo" : "Inactivo") : "Sin acceso";
                writer.println(String.format("\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\"",
                    u.getNombre() == null ? "" : u.getNombre().replace("\"", "\"\""),
                    u.getApellidos() == null ? "" : u.getApellidos().replace("\"", "\"\""),
                    u.getEmail() == null ? "" : u.getEmail().replace("\"", "\"\""),
                    u.getDocumento() == null ? "" : u.getDocumento().replace("\"", "\"\""),
                    u.getTelefono() == null ? "" : u.getTelefono().replace("\"", "\"\""),
                    u.getRolEtiqueta() == null ? "" : u.getRolEtiqueta().replace("\"", "\"\""),
                    u.getCodigoAlumno() == null ? "" : u.getCodigoAlumno().replace("\"", "\"\""),
                    acceso));
            }
        }
    }

    @GetMapping("/admin/usuarios/nuevo")
    public String nuevoUsuario(Model model) {
        model.addAttribute("usuario", new Usuario());
        model.addAttribute("modo", "nuevo");
        model.addAttribute("formAction", "/admin/usuarios/guardar");
        return "admin/usuarios-formulario";
    }

    @PostMapping("/admin/usuarios/guardar")
    public String guardarUsuario(@ModelAttribute Usuario usuario, @RequestParam(required = false) String username,
                                 @RequestParam String password, Model model, RedirectAttributes redirect) {
        String usernameIngresado = username;
        try {
            username = normalizarUsername(username, usuario.getEmail());
            if (usuarioService.existeUsername(username)) {
                return mostrarFormularioError(model, usuario, usernameIngresado, "El correo de acceso ya existe.");
            }
            usuarioService.guardarUsuarioConLogin(usuario, username, password);
            redirect.addFlashAttribute("ok", "Usuario registrado correctamente.");
            return "redirect:/admin/usuarios";
        } catch (Exception ex) {
            return mostrarFormularioError(model, usuario, usernameIngresado, ex.getMessage());
        }
    }

    @GetMapping("/admin/usuarios/editar/{id}")
    public String editarUsuario(@PathVariable Long id, Model model) {
        model.addAttribute("usuario", usuarioService.buscarUsuario(id).orElseThrow());
        model.addAttribute("modo", "editar");
        model.addAttribute("formAction", "/admin/usuarios/actualizar/" + id);
        return "admin/usuarios-formulario";
    }

    @PostMapping("/admin/usuarios/actualizar/{id}")
    public String actualizarUsuario(@PathVariable Long id, @ModelAttribute Usuario usuario,
                                    @RequestParam(required = false) String username, @RequestParam(required = false) String password,
                                    RedirectAttributes redirect) {
        try {
            username = normalizarUsername(username, usuario.getEmail());
            usuarioService.actualizarUsuario(id, usuario, username, password);
            redirect.addFlashAttribute("ok", "Usuario actualizado correctamente.");
        } catch (Exception ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/usuarios";
    }

    @GetMapping("/admin/usuarios/estado/{idLogin}")
    public String cambiarEstado(@PathVariable Long idLogin, RedirectAttributes redirect) {
        usuarioService.cambiarEstadoLogin(idLogin);
        redirect.addFlashAttribute("ok", "Estado de acceso actualizado.");
        return "redirect:/admin/usuarios";
    }

    private String normalizarUsername(String username, String email) {
        String value = (username == null || username.isBlank()) ? email : username;
        if (value == null || !value.trim().toLowerCase().matches(EMAIL_INSTITUCIONAL_REGEX)) {
            throw new IllegalArgumentException("El acceso debe ser un correo usuario@virtual.upt.pe");
        }
        return value.trim().toLowerCase();
    }

    private String mostrarFormularioError(Model model, Usuario usuario, String username, String error) {
        model.addAttribute("usuario", usuario);
        model.addAttribute("username", username);
        model.addAttribute("modo", "nuevo");
        model.addAttribute("formAction", "/admin/usuarios/guardar");
        model.addAttribute("error", error);
        return "admin/usuarios-formulario";
    }
}
