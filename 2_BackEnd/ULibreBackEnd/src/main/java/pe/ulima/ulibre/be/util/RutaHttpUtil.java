package pe.ulima.ulibre.be.util;

import com.sun.net.httpserver.HttpExchange;

/**
 * Utilidades para interpretar la ruta HTTP relativa al contexto del recurso.
 */
public final class RutaHttpUtil {

    private RutaHttpUtil() {
    }

    /** Ruta relativa al contexto (p. ej. "/12" o "" para el recurso base). */
    public static String obtenerRutaRelativa(HttpExchange exchange) {
        String base = exchange.getHttpContext().getPath();
        String full = exchange.getRequestURI().getPath();
        String rel = full.substring(base.length());
        if (!rel.startsWith("/") && !rel.isEmpty()) {
            rel = "/" + rel;
        }
        return rel;
    }

    /** Ultimo segmento de la ruta como Integer (id de recurso). */
    public static Integer obtenerUltimoSegmentoComoEntero(String path) {
        String[] partes = path.split("/");
        return Integer.valueOf(partes[partes.length - 1]);
    }
}
