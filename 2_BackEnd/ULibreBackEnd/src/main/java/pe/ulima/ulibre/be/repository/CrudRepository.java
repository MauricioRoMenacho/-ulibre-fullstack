package pe.ulima.ulibre.be.repository;

import java.util.List;

/** Contrato CRUD basico de lectura reutilizable. */
public interface CrudRepository<T> {
    List<T> listar();
    T buscarPorId(Integer id);
}
