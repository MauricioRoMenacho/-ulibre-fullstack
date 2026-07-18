package pe.ulima.ulibre.be.controller;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonSyntaxException;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import pe.ulima.ulibre.be.exception.DataIntegrityViolationException;
import pe.ulima.ulibre.be.exception.ReglaNegocioException;
import pe.ulima.ulibre.be.exception.ResourceNotFoundException;
import pe.ulima.ulibre.be.exception.ULibreException;
import pe.ulima.ulibre.be.util.LocalDateTimeAdapter;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * Controlador base: centraliza serializacion Gson, lectura de cuerpo,
 * parseo de query y mapeo uniforme de excepciones a codigos HTTP.
 */
public abstract class BaseController implements HttpHandler {

    protected final Gson gson = new GsonBuilder()
            .registerTypeAdapter(LocalDateTime.class, new LocalDateTimeAdapter())
            .create();

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        try {
            exchange.getResponseHeaders().set("Content-Type", "application/json");
            procesar(exchange);
        } catch (ResourceNotFoundException e) {
            responder(exchange, 404, Map.of("error", e.getMessage()));
        } catch (DataIntegrityViolationException e) {
            responder(exchange, 409, Map.of("error", e.getMessage()));
        } catch (ReglaNegocioException e) {
            responder(exchange, 422, Map.of("error", e.getMessage()));
        } catch (JsonSyntaxException | NumberFormatException | java.time.format.DateTimeParseException e) {
            responder(exchange, 400, Map.of("error", "Solicitud invalida: " + e.getMessage()));
        } catch (ULibreException e) {
            responder(exchange, 500, Map.of("error", e.getMessage()));
        } catch (RuntimeException e) {
            responder(exchange, 500, Map.of("error", "Error interno del servidor: " + e.getMessage()));
        }
    }

    protected abstract void procesar(HttpExchange exchange) throws IOException;

    protected void responder(HttpExchange exchange, int status, Object body) throws IOException {
        if (status == 204 || body == null) {
            exchange.sendResponseHeaders(status, -1);
            exchange.close();
            return;
        }
        byte[] bytes = gson.toJson(body).getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    protected void metodoNoPermitido(HttpExchange exchange) throws IOException {
        responder(exchange, 405, Map.of("error", "Metodo HTTP no permitido para este recurso"));
    }

    protected <T> T leerCuerpo(HttpExchange exchange, Class<T> clazz) throws IOException {
        try (InputStreamReader reader = new InputStreamReader(exchange.getRequestBody(), StandardCharsets.UTF_8)) {
            T dto = gson.fromJson(reader, clazz);
            if (dto == null) throw new ReglaNegocioException("El cuerpo de la solicitud es obligatorio");
            return dto;
        }
    }

    protected Map<String, String> parseQuery(HttpExchange exchange) {
        Map<String, String> params = new HashMap<>();
        String query = exchange.getRequestURI().getRawQuery();
        if (query == null || query.isBlank()) return params;
        for (String par : query.split("&")) {
            int i = par.indexOf('=');
            if (i > 0) {
                String k = java.net.URLDecoder.decode(par.substring(0, i), StandardCharsets.UTF_8);
                String v = java.net.URLDecoder.decode(par.substring(i + 1), StandardCharsets.UTF_8);
                if (!v.isBlank()) params.put(k, v);
            }
        }
        return params;
    }
}
