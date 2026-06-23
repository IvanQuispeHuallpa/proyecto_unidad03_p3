package com.upt.objetos.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.time.LocalDateTime;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ObjetoEvidencia {
    public static final String TIPO_REPORTE = "REPORTE";
    public static final String TIPO_ENTREGA = "ENTREGA";

    private Long idEvidencia;
    private Objeto objeto;
    private EntregaObjeto entrega;
    private Usuario usuario;
    private String tipo;
    private String rutaArchivo;
    private String nombreArchivo;
    private LocalDateTime fechaSubida;

    public Long getIdEvidencia() { return idEvidencia; }
    public void setIdEvidencia(Long idEvidencia) { this.idEvidencia = idEvidencia; }
    public Objeto getObjeto() { return objeto; }
    public void setObjeto(Objeto objeto) { this.objeto = objeto; }
    public EntregaObjeto getEntrega() { return entrega; }
    public void setEntrega(EntregaObjeto entrega) { this.entrega = entrega; }
    public Usuario getUsuario() { return usuario; }
    public void setUsuario(Usuario usuario) { this.usuario = usuario; }
    public String getTipo() { return tipo; }
    public void setTipo(String tipo) { this.tipo = tipo; }
    public String getRutaArchivo() { return rutaArchivo; }
    public void setRutaArchivo(String rutaArchivo) { this.rutaArchivo = rutaArchivo; }
    public String getNombreArchivo() { return nombreArchivo; }
    public void setNombreArchivo(String nombreArchivo) { this.nombreArchivo = nombreArchivo; }
    public LocalDateTime getFechaSubida() { return fechaSubida; }
    public void setFechaSubida(LocalDateTime fechaSubida) { this.fechaSubida = fechaSubida; }
}
