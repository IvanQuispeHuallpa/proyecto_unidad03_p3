package com.upt.objetos.service;

import com.upt.objetos.model.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import java.util.Collections;
import java.util.List;
import java.util.Map;

@Component
public class ApiClient {
    private final RestTemplate rest;
    private final String baseUrl;

    public ApiClient(RestTemplate rest, @Value("${app.api.base-url}") String baseUrl) {
        this.rest = rest;
        this.baseUrl = baseUrl;
        // ponytail: trust all certs for dev
    }

    // --- Objetos ---
    public List<Objeto> getObjetos() {
        return safeList(baseUrl + "/objetos", Objeto.class);
    }
    public List<Objeto> getObjetosPendientes() {
        return safeList(baseUrl + "/objetos?estado=" + java.net.URLEncoder.encode("Pendiente confirmacion", java.nio.charset.StandardCharsets.UTF_8), Objeto.class);
    }
    public Objeto getObjeto(Long id) {
        return rest.getForObject(baseUrl + "/objetos/{id}", Objeto.class, id);
    }
    public Objeto createObjeto(Objeto objeto) {
        return rest.postForObject(baseUrl + "/objetos", objeto, Objeto.class);
    }
    public void updateObjeto(Long id, Objeto objeto) {
        rest.put(baseUrl + "/objetos/{id}", objeto, id);
    }
    public Objeto getObjetoResumen() {
        return rest.getForObject(baseUrl + "/objetos/resumen", Objeto.class);
    }

    // --- Catalogos ---
    public List<ClaseObjeto> getClases() {
        return safeList(baseUrl + "/catalogos/clase-objeto", ClaseObjeto.class);
    }
    public List<Aula> getAulas() {
        return safeList(baseUrl + "/catalogos/aula", Aula.class);
    }
    public List<Laboratorio> getLaboratorios() {
        return safeList(baseUrl + "/catalogos/laboratorio", Laboratorio.class);
    }
    public List<AmbienteGeneral> getAmbientes() {
        return safeList(baseUrl + "/catalogos/ambiente-general", AmbienteGeneral.class);
    }
    public ClaseObjeto getClase(Long id) {
        return rest.getForObject(baseUrl + "/catalogos/clase-objeto/{id}", ClaseObjeto.class, id);
    }
    public Aula getAula(Long id) {
        return rest.getForObject(baseUrl + "/catalogos/aula/{id}", Aula.class, id);
    }
    public Laboratorio getLaboratorio(Long id) {
        return rest.getForObject(baseUrl + "/catalogos/laboratorio/{id}", Laboratorio.class, id);
    }
    public AmbienteGeneral getAmbiente(Long id) {
        return rest.getForObject(baseUrl + "/catalogos/ambiente-general/{id}", AmbienteGeneral.class, id);
    }

    // --- Entregas ---
    public List<EntregaObjeto> getEntregas() {
        return safeList(baseUrl + "/entregas", EntregaObjeto.class);
    }
    public EntregaObjeto getEntregaActiva(Long objetoId) {
        try {
            return rest.getForObject(baseUrl + "/entregas/activa/{objetoId}", EntregaObjeto.class, objetoId);
        } catch (Exception e) {
            return null;
        }
    }
    public EntregaObjeto createEntrega(EntregaObjeto entrega) {
        return rest.postForObject(baseUrl + "/entregas", entrega, EntregaObjeto.class);
    }
    public void anularEntrega(Long id, String motivo) {
        Map<String, String> body = Collections.singletonMap("motivo", motivo);
        rest.put(baseUrl + "/entregas/{id}/anular", body, id);
    }

    // --- Historial ---
    public List<HistorialObjeto> getHistorial() {
        return safeList(baseUrl + "/historial", HistorialObjeto.class);
    }

    // --- Estadisticas ---
    @SuppressWarnings("unchecked")
    public Map<String, Object> getEstadisticasGenerales() {
        return rest.getForObject(baseUrl + "/estadisticas/general", Map.class);
    }

    // --- Usuarios (from api-usuarios on :8091) ---
    public Usuario getUsuarioByUsername(String username) {
        try {
            String usuariosUrl = usuariosBaseUrl();
            return rest.getForObject(usuariosUrl + "/usuarios/username/{username}", Usuario.class, username);
        } catch (Exception e) {
            return null;
        }
    }

    public UsuarioLogin getUsuarioLoginByUsername(String username) {
        try {
            String usuariosUrl = usuariosBaseUrl();
            return rest.getForObject(usuariosUrl + "/usuarios/login/username/{username}", UsuarioLogin.class, username);
        } catch (Exception e) {
            return null;
        }
    }

    private String usuariosBaseUrl() {
        return baseUrl.replace(":8089", ":8091");
    }

    // Helper
    private <T> List<T> safeList(String url, Class<T> elementClass) {
        try {
            ResponseEntity<List<T>> resp = rest.exchange(
                url, HttpMethod.GET, null,
                new ParameterizedTypeReference<List<T>>() {});
            return resp.getBody() != null ? resp.getBody() : List.of();
        } catch (Exception e) {
            return List.of();
        }
    }
}
