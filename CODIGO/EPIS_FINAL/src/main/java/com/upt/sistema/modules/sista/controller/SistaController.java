package com.upt.sistema.modules.sista.controller;

import com.upt.sistema.modules.sista.entity.SistaRegistro;
import com.upt.sistema.modules.sista.repository.SistaRegistroRepository;
import com.upt.sistema.modules.sista.service.SistaMigradoService;
import com.upt.sistema.shared.service.NotificationService;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class SistaController {

    private final SistaMigradoService service;
    private final NotificationService notificationService;
    private final SistaRegistroRepository registroRepository;

    public SistaController(SistaMigradoService service, NotificationService notificationService,
                           SistaRegistroRepository registroRepository) {
        this.service = service;
        this.notificationService = notificationService;
        this.registroRepository = registroRepository;
    }

    // --- PANEL ---

    @GetMapping({"/sista", "/sista/"})
    public String panel(Model model) {
        model.addAttribute("stats", service.obtenerDashboard());
        model.addAttribute("correoAlertas", service.obtenerConfiguracion("correo_alertas_inasistencia", "tutoria@upt.edu.pe"));
        model.addAttribute("alertasInasistencia", service.listarAlertasInasistencia());
        return "sista/index";
    }

    @PostMapping("/sista/configuracion/correo-alertas")
    public String guardarCorreoAlertas(@RequestParam String correoAlertas, RedirectAttributes redirect) {
        service.guardarConfiguracion("correo_alertas_inasistencia", correoAlertas);
        redirect.addFlashAttribute("ok", "Correo de alertas actualizado correctamente.");
        return "redirect:/sista";
    }

    @GetMapping("/sista/enviar-alertas")
    public String enviarAlertas(RedirectAttributes redirect) {
        try {
            var alertas = service.listarAlertasInasistencia();
            if (alertas.isEmpty()) {
                redirect.addFlashAttribute("ok", "No hay alertas de inasistencia que enviar.");
                return "redirect:/sista";
            }
            String destinatario = service.obtenerConfiguracion("correo_alertas_inasistencia", "");
            if (destinatario.isBlank()) {
                redirect.addFlashAttribute("error", "Configure un correo destino primero.");
                return "redirect:/sista";
            }
            StringBuilder html = new StringBuilder();
            html.append("<h2>Alertas de inasistencia - EPIS</h2>");
            html.append("<p>Estudiantes con 3 o mas inasistencias consecutivas:</p><table border='1' cellpadding='6' style='border-collapse:collapse'><tr><th>Estudiante</th><th>Inasistencias</th><th>Periodo</th></tr>");
            for (var a : alertas) {
                html.append("<tr><td>").append(a.get("nombre_estudiante")).append("</td><td>").append(a.get("inasistencias_consecutivas")).append("</td><td>").append(a.get("fecha_inicio")).append(" a ").append(a.get("fecha_fin")).append("</td></tr>");
            }
            html.append("</table>");
            notificationService.sendHtmlMessage(destinatario, "[EPIS] Alertas de inasistencia", html.toString());
            service.guardarConfiguracion("ultima_alerta_inasistencia_enviada", LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));
            redirect.addFlashAttribute("ok", "Alerta enviada correctamente a " + destinatario);
        } catch (Exception e) {
            redirect.addFlashAttribute("error", "Error al enviar alerta: " + e.getMessage());
        }
        return "redirect:/sista";
    }

    // --- ESTUDIANTES ---

    @GetMapping("/sista/estudiantes")
    public String estudiantes(@RequestParam(required = false) String buscar, Model model) {
        model.addAttribute("buscar", buscar);
        model.addAttribute("estudiantes", service.listarEstudiantes(buscar));
        return "sista/estudiantes";
    }

    @GetMapping("/sista/estudiantes/{codigo}")
    public String fichaEstudiante(@PathVariable String codigo, Model model, RedirectAttributes redirect) {
        Map<String, Object> estudiante = service.obtenerEstudiante(codigo);
        if (estudiante == null) {
            redirect.addFlashAttribute("error", "No se encontro el estudiante solicitado.");
            return "redirect:/sista/estudiantes";
        }
        model.addAttribute("estudiante", estudiante);
        model.addAttribute("calificaciones", service.listarCalificaciones(codigo));
        model.addAttribute("historialCalificaciones", service.listarHistorialCalificaciones(codigo));
        model.addAttribute("academico", service.calcularFichaAcademica(codigo));
        return "sista/estudiante-ficha";
    }

    // --- DOCENTES ---

    @GetMapping("/sista/docentes")
    public String docentes(@RequestParam(required = false) Integer idCiclo, @RequestParam(required = false) Integer idCurso,
                           @RequestParam(required = false) Integer idDocente, Model model) {
        model.addAttribute("idCiclo", idCiclo);
        model.addAttribute("idCurso", idCurso);
        model.addAttribute("idDocente", idDocente);
        model.addAttribute("ciclos", service.listarCiclos());
        model.addAttribute("cursos", service.listarCursosPorCiclo(idCiclo));
        model.addAttribute("docentes", service.listarDocentes(idCiclo, idCurso));
        model.addAttribute("estudiantesDocente", service.listarEstudiantesPorDocenteCurso(idDocente, idCurso));
        return "sista/docentes";
    }

    // --- APODERADOS ---

    @GetMapping("/sista/apoderados")
    public String apoderados(@RequestParam(required = false) String dni, @RequestParam(required = false) String parentesco, Model model) {
        model.addAttribute("dni", dni);
        model.addAttribute("parentesco", parentesco);
        model.addAttribute("parentescos", service.listarParentescos());
        model.addAttribute("apoderados", service.listarApoderados(dni, parentesco));
        return "sista/apoderados";
    }

    @GetMapping("/sista/apoderados/nuevo")
    public String nuevoApoderado(Model model) {
        model.addAttribute("apoderado", new HashMap<String, Object>());
        model.addAttribute("parentescos", service.listarParentescos());
        model.addAttribute("formAction", "/sista/apoderados/guardar");
        model.addAttribute("modo", "nuevo");
        return "sista/apoderado-formulario";
    }

    @GetMapping("/sista/apoderados/editar/{id}")
    public String editarApoderado(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Map<String, Object> apoderado = service.buscarApoderado(id);
        if (apoderado == null) {
            redirect.addFlashAttribute("error", "No se encontro el apoderado solicitado.");
            return "redirect:/sista/apoderados";
        }
        model.addAttribute("apoderado", apoderado);
        model.addAttribute("parentescos", service.listarParentescos());
        model.addAttribute("formAction", "/sista/apoderados/guardar");
        model.addAttribute("modo", "editar");
        return "sista/apoderado-formulario";
    }

    @PostMapping("/sista/apoderados/guardar")
    public String guardarApoderado(@RequestParam(required = false) Integer idApoderado, @RequestParam String dni,
                                   @RequestParam String nombres, @RequestParam String apellidos, @RequestParam String telefono,
                                   @RequestParam(required = false) String email, @RequestParam String direccion,
                                   @RequestParam String parentesco, RedirectAttributes redirect) {
        try {
            if ((idApoderado == null || idApoderado <= 0) && service.buscarApoderadoPorDni(dni) != null) {
                redirect.addFlashAttribute("error", "Ya existe un apoderado con el DNI " + dni);
                return "redirect:/sista/apoderados/nuevo";
            }
            service.guardarApoderado(idApoderado, dni, nombres, apellidos, telefono, email, direccion, parentesco);
            redirect.addFlashAttribute("ok", "Apoderado guardado correctamente.");
        } catch (Exception e) {
            redirect.addFlashAttribute("error", "Error al guardar apoderado: " + e.getMessage());
            return (idApoderado == null || idApoderado <= 0) ? "redirect:/sista/apoderados/nuevo" : "redirect:/sista/apoderados/editar/" + idApoderado;
        }
        return "redirect:/sista/apoderados";
    }

    // --- INTERVENCIONES ---

    @GetMapping("/sista/intervenciones")
    public String intervenciones(@RequestParam(required = false) String estado, @RequestParam(required = false) Integer idTipo, Model model) {
        model.addAttribute("estado", estado);
        model.addAttribute("idTipo", idTipo);
        model.addAttribute("estados", service.listarEstadosIntervencion());
        model.addAttribute("tipos", service.listarTiposIntervencion());
        model.addAttribute("intervenciones", service.listarIntervenciones(estado, idTipo));
        return "sista/intervenciones";
    }

    @GetMapping("/sista/intervenciones/nuevo")
    public String nuevaIntervencion(Model model) {
        Map<String, Object> intervencion = new HashMap<>();
        intervencion.put("fecha", LocalDate.now().toString());
        intervencion.put("estado", "PENDIENTE");
        model.addAttribute("intervencion", intervencion);
        model.addAttribute("estudiantes", service.listarEstudiantes(null));
        model.addAttribute("tipos", service.listarTiposIntervencion());
        model.addAttribute("estados", service.listarEstadosIntervencion());
        model.addAttribute("formAction", "/sista/intervenciones/guardar");
        model.addAttribute("modo", "nuevo");
        return "sista/intervencion-formulario";
    }

    @GetMapping("/sista/intervenciones/editar/{id}")
    public String editarIntervencion(@PathVariable Integer id, Model model, RedirectAttributes redirect) {
        Map<String, Object> intervencion = service.buscarIntervencion(id);
        if (intervencion == null) {
            redirect.addFlashAttribute("error", "No se encontro la intervencion solicitada.");
            return "redirect:/sista/intervenciones";
        }
        model.addAttribute("intervencion", intervencion);
        model.addAttribute("estudiantes", service.listarEstudiantes(null));
        model.addAttribute("tipos", service.listarTiposIntervencion());
        model.addAttribute("estados", service.listarEstadosIntervencion());
        model.addAttribute("formAction", "/sista/intervenciones/guardar");
        model.addAttribute("modo", "editar");
        return "sista/intervencion-formulario";
    }

    @PostMapping("/sista/intervenciones/guardar")
    public String guardarIntervencion(@RequestParam(required = false) Integer idIntervencion,
                                      @RequestParam(required = false) String codigoEstudiante, @RequestParam(required = false) Integer idTipo,
                                      @RequestParam(required = false) String fecha, @RequestParam(required = false) String motivo,
                                      @RequestParam(required = false) String responsable, @RequestParam(required = false) String estado,
                                      @RequestParam(required = false) String derivacion, @RequestParam(required = false) String observaciones,
                                      RedirectAttributes redirect) {
        try {
            if (idTipo == null || idTipo <= 0) throw new IllegalArgumentException("Debe seleccionar un tipo de intervencion.");
            if (fecha == null || fecha.trim().isEmpty()) throw new IllegalArgumentException("Debe ingresar la fecha de la intervencion.");
            if (motivo == null || motivo.trim().isEmpty()) throw new IllegalArgumentException("Debe ingresar el motivo de la intervencion.");
            if (responsable == null || responsable.trim().isEmpty()) throw new IllegalArgumentException("Debe ingresar el responsable de la intervencion.");
            if (estado == null || estado.trim().isEmpty()) throw new IllegalArgumentException("Debe seleccionar el estado de la intervencion.");
            if ((idIntervencion == null || idIntervencion <= 0) && (codigoEstudiante == null || codigoEstudiante.trim().isEmpty()))
                throw new IllegalArgumentException("Debe seleccionar un estudiante.");
            service.guardarIntervencion(idIntervencion, codigoEstudiante, idTipo, fecha, motivo, responsable, estado, derivacion, observaciones);
            redirect.addFlashAttribute("ok", "Intervencion guardada correctamente.");
        } catch (Exception e) {
            redirect.addFlashAttribute("error", "Error al guardar intervencion: " + e.getMessage());
            return (idIntervencion == null || idIntervencion <= 0) ? "redirect:/sista/intervenciones/nuevo" : "redirect:/sista/intervenciones/editar/" + idIntervencion;
        }
        return "redirect:/sista/intervenciones";
    }

    @GetMapping("/sista/intervenciones/{id}/seguimiento")
    public String seguimiento(@PathVariable Integer id, @RequestParam(required = false) Integer idRegistro,
                              Model model, RedirectAttributes redirect) {
        Map<String, Object> intervencion = service.buscarIntervencion(id);
        if (intervencion == null) {
            redirect.addFlashAttribute("error", "No se encontro la intervencion solicitada.");
            return "redirect:/sista/intervenciones";
        }
        Map<String, Object> seguimiento;
        if (idRegistro == null || idRegistro <= 0) {
            seguimiento = new HashMap<>();
            seguimiento.put("fecha_seguimiento", LocalDate.now().toString());
        } else {
            seguimiento = service.buscarSeguimiento(idRegistro);
            if (seguimiento == null) {
                seguimiento = new HashMap<>();
                seguimiento.put("fecha_seguimiento", LocalDate.now().toString());
            }
        }
        model.addAttribute("intervencion", intervencion);
        model.addAttribute("seguimientos", service.listarSeguimientos(id));
        model.addAttribute("seguimiento", seguimiento);
        return "sista/seguimiento";
    }

    @PostMapping("/sista/intervenciones/{id}/seguimiento/guardar")
    public String guardarSeguimiento(@PathVariable Integer id, @RequestParam(required = false) Integer idRegistro,
                                     @RequestParam(required = false) String fechaSeguimiento, @RequestParam(required = false) String descripcion,
                                     @RequestParam(required = false) String acuerdos, RedirectAttributes redirect) {
        try {
            if (fechaSeguimiento == null || fechaSeguimiento.trim().isEmpty())
                throw new IllegalArgumentException("Debe ingresar la fecha del seguimiento.");
            if (descripcion == null || descripcion.trim().isEmpty())
                throw new IllegalArgumentException("Debe ingresar la descripcion del seguimiento.");
            service.guardarSeguimiento(idRegistro, id, fechaSeguimiento, descripcion, acuerdos);
            redirect.addFlashAttribute("ok", "Seguimiento guardado correctamente.");
        } catch (Exception e) {
            redirect.addFlashAttribute("error", "Error al guardar seguimiento: " + e.getMessage());
        }
        return "redirect:/sista/intervenciones/" + id + "/seguimiento";
    }

    // --- REGISTROS (antes SistaRegistroController) ---

    @GetMapping("/sista/registros")
    public String listarRegistros(Model model) {
        model.addAttribute("tituloModulo", "Registros SISTA");
        model.addAttribute("registros", registroRepository.findAll());
        return "sista/lista";
    }

    @GetMapping("/sista/registros/nuevo")
    public String nuevoRegistro(Model model) {
        model.addAttribute("tituloModulo", "Registros SISTA");
        model.addAttribute("registro", new SistaRegistro());
        model.addAttribute("modo", "nuevo");
        model.addAttribute("formAction", "/sista/registros/guardar");
        return "sista/formulario";
    }

    @GetMapping("/sista/registros/editar/{id}")
    public String editarRegistro(@PathVariable Long id, Model model) {
        model.addAttribute("tituloModulo", "Registros SISTA");
        model.addAttribute("registro", registroRepository.findById(id).orElseThrow(() -> new RuntimeException("Registro no encontrado: " + id)));
        model.addAttribute("modo", "editar");
        model.addAttribute("formAction", "/sista/registros/guardar");
        return "sista/formulario";
    }

    @PostMapping("/sista/registros/guardar")
    public String guardarRegistro(@ModelAttribute SistaRegistro registro) {
        registroRepository.save(registro);
        return "redirect:/sista/registros";
    }

    @GetMapping("/sista/registros/eliminar/{id}")
    public String eliminarRegistro(@PathVariable Long id) {
        registroRepository.findById(id).ifPresent(e -> { e.setActivo(false); registroRepository.save(e); });
        return "redirect:/sista/registros";
    }
}
