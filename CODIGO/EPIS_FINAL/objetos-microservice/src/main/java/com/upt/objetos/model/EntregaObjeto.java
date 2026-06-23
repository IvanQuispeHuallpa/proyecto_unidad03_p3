package com.upt.objetos.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class EntregaObjeto {
    private Long idEntrega;
    private Objeto objeto;
    private Usuario usuarioEntrego;
    private String tipoReceptor;
    private String nombreReceptor;
    private String apellidosReceptor;
    private String documentoReceptor;
    private String codigoEstudiante;
    private String telefono;
    private String email;
    private LocalDateTime fechaEntrega;
    private Boolean anulada = false;
    private LocalDateTime fechaAnulacion;
    private String motivoAnulacion;
    private Usuario usuarioAnulo;

    public Long getIdEntrega() { return idEntrega; }
    public void setIdEntrega(Long idEntrega) { this.idEntrega = idEntrega; }
    public Objeto getObjeto() { return objeto; }
    public void setObjeto(Objeto objeto) { this.objeto = objeto; }
    public Usuario getUsuarioEntrego() { return usuarioEntrego; }
    public void setUsuarioEntrego(Usuario usuarioEntrego) { this.usuarioEntrego = usuarioEntrego; }
    public String getTipoReceptor() { return tipoReceptor; }
    public void setTipoReceptor(String tipoReceptor) { this.tipoReceptor = tipoReceptor; }
    public String getNombreReceptor() { return nombreReceptor; }
    public void setNombreReceptor(String nombreReceptor) { this.nombreReceptor = nombreReceptor; }
    public String getApellidosReceptor() { return apellidosReceptor; }
    public void setApellidosReceptor(String apellidosReceptor) { this.apellidosReceptor = apellidosReceptor; }
    public String getDocumentoReceptor() { return documentoReceptor; }
    public void setDocumentoReceptor(String documentoReceptor) { this.documentoReceptor = documentoReceptor; }
    public String getCodigoEstudiante() { return codigoEstudiante; }
    public void setCodigoEstudiante(String codigoEstudiante) { this.codigoEstudiante = codigoEstudiante; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public Boolean getAnulada() { return anulada; }
    public void setAnulada(Boolean anulada) { this.anulada = anulada; }
    public LocalDateTime getFechaAnulacion() { return fechaAnulacion; }
    public void setFechaAnulacion(LocalDateTime fechaAnulacion) { this.fechaAnulacion = fechaAnulacion; }
    public String getMotivoAnulacion() { return motivoAnulacion; }
    public void setMotivoAnulacion(String motivoAnulacion) { this.motivoAnulacion = motivoAnulacion; }
    public Usuario getUsuarioAnulo() { return usuarioAnulo; }
    public void setUsuarioAnulo(Usuario usuarioAnulo) { this.usuarioAnulo = usuarioAnulo; }
}
