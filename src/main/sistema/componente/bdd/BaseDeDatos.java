package sistema.componente.bdd;

import java.util.List;
import java.util.Optional;

/**
 * Interfaz genérica para las operaciones CRUD (Crear, Leer, Actualizar, Eliminar) 
 * de una base de datos.
 *
 * @param <K> el tipo de dato de la clave primaria (ID).
 * @param <T> el tipo de dato de la entidad a persistir.
 */
public interface BaseDeDatos<K, T> {

    /**
     * Guarda una nueva entidad en la base de datos.
     *
     * @param entidad la entidad que se desea guardar.
     * @throws Exception si ocurre un error de conexión o escritura en la base de datos.
     */
    void guardar(T entidad) throws Exception;

    /**
     * Busca y devuelve una entidad basándose en su identificador único.
     *
     * @param id el identificador de la entidad a buscar.
     * @return un {@link Optional} que contiene la entidad si fue encontrada, o vacío si no existe.
     */
    Optional<T> obtenerPorId(K id);

    /**
     * Elimina una entidad de la base de datos utilizando su identificador.
     *
     * @param id el identificador de la entidad a eliminar.
     * @return true si se eliminó correctamente, false en caso contrario.
     * @throws Exception si ocurre un error durante la operación de eliminación.
     */
    boolean eliminar(K id) throws Exception;

    /**
     * Actualiza los datos de una entidad existente.
     *
     * @param id el identificador de la entidad a actualizar.
     * @param entidad la entidad que contiene los datos actualizados.
     */
    void actualizar(K id, T entidad) throws Exception;

    /**
     * Obtiene una lista con todas las entidades almacenadas.
     *
     * @return una {@link List} con todas las entidades recuperadas.
     * @throws Exception si ocurre un error al consultar la base de datos.
     */
    List<T> obtenerTodos() throws Exception;

    /**
     * Verifica si una entidad específica existe en la base de datos.
     *
     * @param id el identificador de la entidad a verificar.
     * @return true si la entidad existe, false de lo contrario.
     */
    boolean existe(K id);

    /**
     * Cuenta el número total de elementos almacenados en la base de datos.
     *
     * @return la cantidad total de registros.
     */
    int elementos();
}
