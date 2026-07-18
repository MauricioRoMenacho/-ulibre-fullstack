package pe.ulima.ulibre.be;

import com.sun.net.httpserver.HttpContext;
import com.sun.net.httpserver.HttpServer;
import pe.ulima.ulibre.be.config.ConfiguracionApp;
import pe.ulima.ulibre.be.config.CorsFilter;
import pe.ulima.ulibre.be.controller.DisponibilidadController;
import pe.ulima.ulibre.be.controller.MovimientoController;
import pe.ulima.ulibre.be.controller.ReporteController;
import pe.ulima.ulibre.be.controller.UsuarioController;
import pe.ulima.ulibre.be.controller.ValidacionController;
import pe.ulima.ulibre.be.controller.VehiculoController;
import pe.ulima.ulibre.be.controller.ZonaController;

import java.io.IOException;
import java.net.InetSocketAddress;
import java.util.concurrent.Executors;

/**
 * Punto de entrada del backend ULibre. Arranca un HttpServer nativo y registra
 * un contexto por recurso, aplicando el filtro CORS. Sin autenticacion.
 *
 * Estructura inspirada en NexusMonolitico (Henry Wong) - solo referencia tecnica.
 * Uso academico. Prohibido uso comercial o de produccion (Apache-2.0).
 */
public class App {

    public static void main(String[] args) {
        try {
            int puerto = ConfiguracionApp.obtenerEntero("server.port");
            String cp = ConfiguracionApp.obtenerContextPath();

            System.out.println("Iniciando el servidor ULibre...");
            System.out.println("Context path: '" + (cp.isEmpty() ? "/" : cp) + "'");

            HttpServer server = HttpServer.create(new InetSocketAddress(puerto), 0);
            CorsFilter cors = new CorsFilter();

            registrar(server, cp + "/zonas", new ZonaController(), cors);
            registrar(server, cp + "/disponibilidad", new DisponibilidadController(), cors);
            registrar(server, cp + "/validaciones", new ValidacionController(), cors);
            registrar(server, cp + "/movimientos", new MovimientoController(), cors);
            registrar(server, cp + "/usuarios", new UsuarioController(), cors);
            registrar(server, cp + "/vehiculos", new VehiculoController(), cors);
            registrar(server, cp + "/reportes", new ReporteController(), cors);

            server.setExecutor(Executors.newCachedThreadPool());
            server.start();

            System.out.println("Servidor ULibre iniciado con exito.");
            System.out.println("Escuchando en el puerto: " + puerto);
            System.out.println("Presione Ctrl+C para detener el servidor.");

            Runtime.getRuntime().addShutdownHook(new Thread(() -> {
                System.out.println("Deteniendo el servidor ULibre...");
                server.stop(2);
                System.out.println("Servidor detenido.");
            }));

        } catch (IOException e) {
            System.err.println("Error critico al iniciar el servidor: " + e.getMessage());
            e.printStackTrace();
        } catch (RuntimeException e) {
            System.err.println("Error de configuracion: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private static void registrar(HttpServer server, String ruta,
                                  com.sun.net.httpserver.HttpHandler handler, CorsFilter cors) {
        HttpContext ctx = server.createContext(ruta, handler);
        ctx.getFilters().add(cors);
    }
}
