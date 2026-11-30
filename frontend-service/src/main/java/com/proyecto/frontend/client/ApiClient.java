package com.proyecto.frontend.client;

import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

// Todas las llamadas a la API van al api-gateway.
// Si el usuario ya inició sesión, se envía su token en la cabecera Authorization.
@Component
public class ApiClient {

    private final RestClient restClient;
    private final HttpSession sesion;

    public ApiClient(@Value("${gateway.url}") String url, HttpSession sesion) {
        this.restClient = RestClient.create(url);
        this.sesion = sesion;
    }

    public Object get(String ruta, Object... ids) {
        return peticion(HttpMethod.GET, ruta, ids).retrieve().body(Object.class);
    }

    public Object post(String ruta, Object datos, Object... ids) {
        return peticion(HttpMethod.POST, ruta, ids).body(datos).retrieve().body(Object.class);
    }

    public Object put(String ruta, Object datos, Object... ids) {
        return peticion(HttpMethod.PUT, ruta, ids).body(datos).retrieve().body(Object.class);
    }

    public void delete(String ruta, Object... ids) {
        peticion(HttpMethod.DELETE, ruta, ids).retrieve().toBodilessEntity();
    }

    private RestClient.RequestBodySpec peticion(HttpMethod metodo, String ruta, Object[] ids) {
        RestClient.RequestBodySpec peticion = restClient.method(metodo).uri(ruta, ids);
        Object token = sesion.getAttribute("token");
        if (token != null) {
            peticion.header("Authorization", "Bearer " + token);
        }
        return peticion;
    }
}
