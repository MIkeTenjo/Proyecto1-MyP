package sistema.componente.bdd;

import java.io.IOException;
import modelo.Producto;

/**
 * Implementación concreta de la base de datos serializable para manejar objetos  de tipo
 * {@link Producto}.
 */
public class BaseDeDatosProductosSerializable extends BaseDeDatosSerializable<Producto> {

    /**
     * Constructor que construye la base de datos para los productos.
     *
     * @param url Directorio base para la base de datos.
     * @param nombreBD Nombre lógico de la base de datos.
     * @throws IOException Si ocurre un error al crear los directorios o leer el archivo.
     */
    public BaseDeDatosProductosSerializable(String url, String nombreBD) throws IOException {
        super(url, nombreBD);
    }

    /**
     * Extrae el identificador único del producto, que en este caso es su código de barras.
     *
     * @param producto El producto del cual extraer el ID.
     * @return El código de barras del producto.
     */
    @Override
    protected String extraerId(Producto producto) {
        return producto.getCodigoBarras();
    }
}