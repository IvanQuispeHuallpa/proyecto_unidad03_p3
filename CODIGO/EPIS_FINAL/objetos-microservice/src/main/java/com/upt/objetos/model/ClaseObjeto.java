package com.upt.objetos.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class ClaseObjeto {
    private Long idClaseObjeto;
    private String nombreClase;

    public Long getIdClaseObjeto() { return idClaseObjeto; }
    public void setIdClaseObjeto(Long idClaseObjeto) { this.idClaseObjeto = idClaseObjeto; }
    public String getNombreClase() { return nombreClase; }
    public void setNombreClase(String nombreClase) { this.nombreClase = nombreClase; }
}
