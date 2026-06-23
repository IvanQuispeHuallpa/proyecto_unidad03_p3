package com.upt.objetos.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Laboratorio {
    private Long idLaboratorio;
    private Escuela escuela;
    private String codigoLaboratorio;
    private String descripcion;

    public Long getIdLaboratorio() { return idLaboratorio; }
    public void setIdLaboratorio(Long idLaboratorio) { this.idLaboratorio = idLaboratorio; }
    public Escuela getEscuela() { return escuela; }
    public void setEscuela(Escuela escuela) { this.escuela = escuela; }
    public String getCodigoLaboratorio() { return codigoLaboratorio; }
    public void setCodigoLaboratorio(String codigoLaboratorio) { this.codigoLaboratorio = codigoLaboratorio; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getNombreMostrar() { return codigoLaboratorio + (descripcion != null && !descripcion.isBlank() ? " - " + descripcion : ""); }
}
