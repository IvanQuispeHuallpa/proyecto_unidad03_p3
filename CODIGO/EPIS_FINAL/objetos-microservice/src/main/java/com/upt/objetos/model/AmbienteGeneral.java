package com.upt.objetos.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public class AmbienteGeneral {
    private Long idAmbiente;
    private String nombreAmbiente;
    private String tipoAmbiente;

    public Long getIdAmbiente() { return idAmbiente; }
    public void setIdAmbiente(Long idAmbiente) { this.idAmbiente = idAmbiente; }
    public String getNombreAmbiente() { return nombreAmbiente; }
    public void setNombreAmbiente(String nombreAmbiente) { this.nombreAmbiente = nombreAmbiente; }
    public String getTipoAmbiente() { return tipoAmbiente; }
    public void setTipoAmbiente(String tipoAmbiente) { this.tipoAmbiente = tipoAmbiente; }
    public String getNombreMostrar() { return tipoAmbiente + " - " + nombreAmbiente; }
}
