package com.upt.objetos.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Objeto {
    public static final String ESTADO_PENDIENTE = "Pendiente confirmacion";
    public static final String ESTADO_NO_ENTREGADO = "No entregado";
    public static final String ESTADO_ENTREGADO = "Entregado";
    public static final String ESTADO_RECHAZADO = "Rechazado";

    private Long idObjeto;
    private String codigo;
    private String nombreObjeto;
    private String descripcion;
    private Aula aula;
    private Laboratorio laboratorio;
    private AmbienteGeneral ambienteGeneral;

    @DateTimeFormat(pattern = "yyyy-MM-dd")
    private LocalDate fechaEncontrado;

    private String personaEncontro;
    private ClaseObjeto claseObjeto;
    private String estado = ESTADO_NO_ENTREGADO;
    private Usuario usuarioReporto;
    private Usuario usuarioConfirmo;
    private LocalDateTime fechaReporte;
    private LocalDateTime fechaPublicacion;
    private String observacionRevision;

    public Long getIdObjeto() { return idObjeto; }
    public void setIdObjeto(Long idObjeto) { this.idObjeto = idObjeto; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombreObjeto() { return nombreObjeto; }
    public void setNombreObjeto(String nombreObjeto) { this.nombreObjeto = nombreObjeto; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Aula getAula() { return aula; }
    public void setAula(Aula aula) { this.aula = aula; }
    public Laboratorio getLaboratorio() { return laboratorio; }
    public void setLaboratorio(Laboratorio laboratorio) { this.laboratorio = laboratorio; }
    public AmbienteGeneral getAmbienteGeneral() { return ambienteGeneral; }
    public void setAmbienteGeneral(AmbienteGeneral ambienteGeneral) { this.ambienteGeneral = ambienteGeneral; }
    public LocalDate getFechaEncontrado() { return fechaEncontrado; }
    public void setFechaEncontrado(LocalDate fechaEncontrado) { this.fechaEncontrado = fechaEncontrado; }
    public String getPersonaEncontro() { return personaEncontro; }
    public void setPersonaEncontro(String personaEncontro) { this.personaEncontro = personaEncontro; }
    public ClaseObjeto getClaseObjeto() { return claseObjeto; }
    public void setClaseObjeto(ClaseObjeto claseObjeto) { this.claseObjeto = claseObjeto; }
    public String getEstado() { return estado; }
    public void setEstado(String estado) { this.estado = estado; }
    public Usuario getUsuarioReporto() { return usuarioReporto; }
    public void setUsuarioReporto(Usuario usuarioReporto) { this.usuarioReporto = usuarioReporto; }
    public Usuario getUsuarioConfirmo() { return usuarioConfirmo; }
    public void setUsuarioConfirmo(Usuario usuarioConfirmo) { this.usuarioConfirmo = usuarioConfirmo; }
    public LocalDateTime getFechaReporte() { return fechaReporte; }
    public void setFechaReporte(LocalDateTime fechaReporte) { this.fechaReporte = fechaReporte; }
    public LocalDateTime getFechaPublicacion() { return fechaPublicacion; }
    public void setFechaPublicacion(LocalDateTime fechaPublicacion) { this.fechaPublicacion = fechaPublicacion; }
    public String getObservacionRevision() { return observacionRevision; }
    public void setObservacionRevision(String observacionRevision) { this.observacionRevision = observacionRevision; }
    public String getUbicacionTexto() {
        if (aula != null) return "Aula: " + aula.getCodigoAula();
        if (laboratorio != null) return "Laboratorio: " + laboratorio.getCodigoLaboratorio();
        if (ambienteGeneral != null) return ambienteGeneral.getTipoAmbiente() + ": " + ambienteGeneral.getNombreAmbiente();
        return "Sin ubicacion";
    }
    public boolean isPendienteConfirmacion() { return ESTADO_PENDIENTE.equalsIgnoreCase(estado); }
    public boolean isNoEntregado() { return ESTADO_NO_ENTREGADO.equalsIgnoreCase(estado); }
    public boolean isEntregado() { return ESTADO_ENTREGADO.equalsIgnoreCase(estado); }
    public boolean isRechazado() { return ESTADO_RECHAZADO.equalsIgnoreCase(estado); }
}
