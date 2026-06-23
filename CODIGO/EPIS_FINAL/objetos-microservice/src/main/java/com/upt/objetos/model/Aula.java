package com.upt.objetos.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Aula {
    private Long idAula;
    private Escuela escuela;
    private String codigoAula;
    private String descripcion;

    public Long getIdAula() { return idAula; }
    public void setIdAula(Long idAula) { this.idAula = idAula; }
    public Escuela getEscuela() { return escuela; }
    public void setEscuela(Escuela escuela) { this.escuela = escuela; }
    public String getCodigoAula() { return codigoAula; }
    public void setCodigoAula(String codigoAula) { this.codigoAula = codigoAula; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public String getNombreMostrar() { return codigoAula + (descripcion != null && !descripcion.isBlank() ? " - " + descripcion : ""); }
}
