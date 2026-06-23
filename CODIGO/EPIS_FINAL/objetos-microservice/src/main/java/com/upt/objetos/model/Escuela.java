package com.upt.objetos.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class Escuela {
    private Long idEscuela;
    private Facultad facultad;
    private String nombreEscuela;

    public Long getIdEscuela() { return idEscuela; }
    public void setIdEscuela(Long idEscuela) { this.idEscuela = idEscuela; }
    public Facultad getFacultad() { return facultad; }
    public void setFacultad(Facultad facultad) { this.facultad = facultad; }
    public String getNombreEscuela() { return nombreEscuela; }
    public void setNombreEscuela(String nombreEscuela) { this.nombreEscuela = nombreEscuela; }
}
