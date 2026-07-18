package pe.ulima.ulibre.be.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * Carga configuracion desde config.properties, permitiendo sobreescritura por
 * variables de entorno (p. ej. SERVER_PORT, DB_URL). ULibre.
 * Estructura inspirada en NexusMonolitico (Henry Wong) - referencia tecnica.
 */
public class ConfiguracionApp {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = ConfiguracionApp.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in != null) {
                PROPS.load(in);
            } else {
                System.err.println("[ConfiguracionApp] No se encontro config.properties en el classpath.");
            }
        } catch (IOException e) {
            System.err.println("[ConfiguracionApp] Error al cargar config.properties: " + e.getMessage());
        }
    }

    private ConfiguracionApp() {
    }

    /** Devuelve el valor priorizando la variable de entorno equivalente. */
    public static String obtener(String clave) {
        String envKey = clave.toUpperCase().replace('.', '_').replace('-', '_');
        String envValue = System.getenv(envKey);
        if (envValue != null && !envValue.isBlank()) {
            return envValue;
        }
        return PROPS.getProperty(clave);
    }

    public static int obtenerEntero(String clave) {
        return Integer.parseInt(obtener(clave));
    }

    /** Normaliza el context-path a la forma "/xxx" (sin barra final). */
    public static String obtenerContextPath() {
        String cp = obtener("server.context-path");
        if (cp == null || cp.isBlank()) {
            return "";
        }
        cp = cp.trim();
        if (!cp.startsWith("/")) {
            cp = "/" + cp;
        }
        if (cp.endsWith("/")) {
            cp = cp.substring(0, cp.length() - 1);
        }
        return cp;
    }
}
