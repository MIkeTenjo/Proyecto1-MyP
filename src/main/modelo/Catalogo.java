package modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Clase que representa el catálogo de productos disponibles en la tienda.
 * Funciona como una vista de algún Catalogo del inventario en un momento específico,
 * permitiendo a los Clientes realizar consultas y búsquedas locales sin necesidad
 * de comunicarse constantemente con el servidor.
 * Implementa Serializable para poder ser enviada a través de la red.
 */
public class Catalogo implements Serializable {
    private static final long serialVersionUID = 1L;

    private final List<Producto> productos;
    private final Set<Departamento> departamentosActivos;
    private final LocalDateTime fechaGeneracion;

    /**
     * Construye un nuevo catálogo a partir de una lista de productos.
     * Calcula automáticamente los departamentos que tienen al menos un producto
     * y registra la fecha y hora exacta de su generación.
     * 
     * Se deduce que un Catálogo puede estar o no vacío, por lo cuál puede haber o no
     * objetos de tipo {@link Departamento} por lo que evitamos errores y mayor flexibilidad
     * usando {@link EnumSet} para conjuntos de enumeraciones.
     *
     * @param productos La lista de productos que conformarán el catálogo.
     */
    public Catalogo(List<Producto> productos) {
        this.productos = List.copyOf(productos);
        
        // Usamos EnumSet para catálogos vacíos
        EnumSet<Departamento> deps = EnumSet.noneOf(Departamento.class);
        for (Producto p : productos) {
            if (p.getDepartamento() != null) {
                deps.add(p.getDepartamento());
            }
        }
        this.departamentosActivos = Collections.unmodifiableSet(deps);
        this.fechaGeneracion = LocalDateTime.now();
    }

    /**
     * Obtiene la lista inmodificable de productos contenidos en el catálogo.
     *
     * @return Lista de productos.
     */
    public List<Producto> getProductos() {
        return productos;
    }

    /**
     * Obtiene un conjunto inmodificable de tipo {@link Set} con los departamentos que tienen 
     * al menos un producto disponible en este catálogo.
     *
     * @return Conjunto de departamentos activos.
     */
    public Set<Departamento> getDepartamentosActivos() {
        return departamentosActivos;
    }

    /**
     * Obtiene la fecha y hora exacta en la que se generó este catálogo.
     * 
     * Utilizamos {@link LocalDateTime} para obtener la fecha y hora.
     *
     * @return Fecha y hora de generación.
     */
    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    /**
     * Filtra y devuelve los productos que pertenecen a un departamento específico.
     * 
     * Utilizamos este método como alguna búsqueda que haría cualquier cliente.
     *
     * @param departamento El departamento por el cual filtrar.
     * @return Lista de productos pertenecientes al departamento indicado.
     */
    public List<Producto> filtrarPorDepartamento(Departamento departamento) {
        return productos.stream()
                .filter(p -> p.getDepartamento() == departamento)
                .collect(Collectors.toList());
    }

    /**
     * Busca productos cuyo nombre contenga la cadena de texto especificada 
     * (ignorando mayúsculas y minúsculas). 
     * Utilizamos este método como alguna búsqueda que haría cualquier cliente.
     *
     * @param texto El texto a buscar en el nombre de los productos.
     * @return Lista de productos que coinciden con el criterio de búsqueda.
     */
    public List<Producto> buscarPorNombre(String texto) {
        String filtro = texto.toLowerCase();
        return productos.stream()
                .filter(p -> p.getNombre().toLowerCase().contains(filtro))
                .collect(Collectors.toList());
    }

    /**
     * Busca un producto específico a través de su código de barras.
     *
     * @param id El código de barras del producto a buscar.
     * @return Un objeto de clase {@link Optional} que contiene el 
     * producto si se encuentra, o vacío si no existe.
     */
    public Optional<Producto> buscarPorCodigo(String id) {
        return productos.stream()
                .filter(p -> p.getCodigoBarras().equals(id))
                .findFirst();
    }
}