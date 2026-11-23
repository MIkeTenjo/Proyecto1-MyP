package sistema.componente;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import modelo.Catalogo;
import modelo.Producto;
import sistema.componente.bdd.BaseDeDatos;
import sistema.componente.bdd.BaseDeDatosProductosSerializable;

/**
 * Componente central encargado de la gestión del inventario del sistema.
 * Actúa como intermediario entre la base de datos física de productos y el resto del sistema,
 * manteniendo una vista en memoria (Catálogo) actualizada para su distribución.
 * Garantiza la seguridad en entornos concurrentes mediante sincronización de operaciones de escritura.
 */
public class GestorInventario implements Componente {
    private final String nombreComponente = "Gestor de Inventario";
    private boolean activo;
    private MonitorSistema monitor;
    
    private BaseDeDatos<String, Producto> bdProductos;
    private final String urlBD;
    private final String nombreBD;

    /** 
     * Única instancia compartida en la memoria del servidor para todos los clientes.
     * Se marca como volatile para garantizar que las lecturas desde diferentes hilos 
     * siempre vean la versión más reciente tras una actualización.
     */
    private volatile Catalogo catalogoActual;

    /**
     * Construye un nuevo Gestor de Inventario.
     *
     * @param urlBD    Ruta del directorio donde reside la base de datos.
     * @param nombreBD Nombre del archivo de la base de datos.
     */
    public GestorInventario(String urlBD, String nombreBD) {
        this.urlBD = urlBD;
        this.nombreBD = nombreBD;
        this.catalogoActual = new Catalogo(List.of());
    }

    @Override
    public String getNombre() {
        return nombreComponente;
    }

    @Override
    public void setMonitor(MonitorSistema monitor) {
        this.monitor = monitor;
    }

    /**
     * Inicializa la base de datos de productos y genera el primer catálogo.
     * Si ocurre un error crítico de lectura, el componente se marca como inactivo
     * y reporta el fallo.
     */
    @Override
    public void inicializar() {
        try {
            this.bdProductos = new BaseDeDatosProductosSerializable(urlBD, nombreBD);
            refrescarCatalogo();
            this.activo = true;
            System.out.println(getNombre() + " activo. Productos en BD: " + bdProductos.elementos());
        } catch (Exception e) {
            reportarError("Error crítico al inicializar la base de datos de inventario", e, true);
        }
    }

    /**
     * Detiene el componente de manera segura, desactivando las operaciones
     * y liberando la memoria ocupada por el catálogo actual.
     */
    @Override
    public void detener() {
        this.activo = false;
        this.catalogoActual = new Catalogo(List.of());
    }

    @Override
    public boolean estaActivo() {
        return activo;
    }

    /**
     * Proporciona la versión más reciente del catálogo de productos disponibles.
     * 
     * @return El catálogo actual si el componente está activo, o un catálogo vacío en caso contrario.
     */
    public Catalogo obtenerCatalogo() {
        return activo ? catalogoActual : new Catalogo(List.of());
    }

    /**
     * Reconstruye el catálogo en memoria consultando la base de datos.
     * Solo incluye productos que tengan un stock mayor a cero.
     */
    private void refrescarCatalogo() {
        try {
            List<Producto> disponibles = bdProductos.obtenerTodos().stream()
                    .filter(p -> p.getCantidad() > 0)
                    .collect(Collectors.toList());
            this.catalogoActual = new Catalogo(disponibles);
        } catch (Exception e) {
            reportarError("Error al refrescar el catálogo", e, false);
        }
    }

    /**
     * Registra un nuevo producto en la base de datos o sobrescribe uno existente,
     * actualizando posteriormente el catálogo. Operación sincronizada.
     *
     * @param producto El producto a registrar.
     * @return true si se registró correctamente, false si el componente está inactivo,
     *         el producto es nulo o hubo un error de escritura.
     */
    public synchronized boolean registrarProducto(Producto producto) {
        if (!activo || producto == null) return false;
        try {
            bdProductos.guardar(producto);
            refrescarCatalogo();
            return true;
        } catch (Exception e) {
            reportarError("No se pudo registrar el producto " + producto.getNombre(), e, false);
            return false;
        }
    }

    /**
     * Elimina un producto permanentemente de la base de datos mediante su identificador.
     * Operación sincronizada.
     *
     * @param idProducto El código o ID del producto a eliminar.
     * @return true si se eliminó con éxito, false en caso de error o si no existía.
     */
    public synchronized boolean eliminarProducto(String idProducto) {
        if (!activo) return false;
        try {
            boolean eliminado = bdProductos.eliminar(idProducto);
            if (eliminado) {
                refrescarCatalogo();
            }
            return eliminado;
        } catch (Exception e) {
            reportarError("No se pudo eliminar el producto " + idProducto, e, false);
            return false;
        }
    }

    /**
     * Consulta directamente la base de datos para obtener los detalles de un producto.
     *
     * @param idProducto El código o ID del producto buscado.
     * @return Un Optional con el producto si existe, o un Optional vacío.
     */
    public Optional<Producto> consultarProducto(String idProducto) {
        if (!activo) return Optional.empty();
        return bdProductos.obtenerPorId(idProducto);
    }

    /**
     * Verifica si existe inventario suficiente de un producto específico.
     *
     * @param idProducto El código o ID del producto.
     * @param cantidad La cantidad requerida.
     * @return true si el producto existe y tiene al menos la cantidad solicitada.
     */
    public synchronized boolean hayProducto(String idProducto, int cantidad) {
        if (!activo || cantidad <= 0) return false;
        return bdProductos.obtenerPorId(idProducto)
                .map(p -> p.getCantidad() >= cantidad)
                .orElse(false);
    }

    /**
     * Reduce la cantidad disponible de un producto en el inventario.
     * Garantiza que el stock no sea negativo verificando la disponibilidad antes de actualizar.
     *
     * @param idProducto El código o ID del producto.
     * @param cantidad La cantidad a descontar.
     * @return true si el descuento se realizó exitosamente, false si no hay stock suficiente o hubo un error.
     */
    public synchronized boolean descontarProducto(String idProducto, int cantidad) {
        if (!activo || cantidad <= 0) return false;

        try {
            Optional<Producto> optProducto = bdProductos.obtenerPorId(idProducto);
            if (optProducto.isPresent() && optProducto.get().getCantidad() >= cantidad) {
                Producto p = optProducto.get();
                p.setCantidad(p.getCantidad() - cantidad);
                
                bdProductos.actualizar(idProducto, p); 
                refrescarCatalogo();
                return true;
            }
            return false;
        } catch (Exception e) {
            reportarError("Fallo al descontar stock de " + idProducto, e, false);
            return false;
        }
    }

    /**
     * Incrementa la cantidad disponible de un producto existente en el inventario.
     *
     * @param idProducto El código o ID del producto.
     * @param cantidad La cantidad a añadir.
     * @return true si se actualizó el stock exitosamente, false si el producto no existe o hubo un error.
     */
    public synchronized boolean agregarProducto(String idProducto, int cantidad) {
        if (!activo || cantidad <= 0) return false;

        try {
            Optional<Producto> optProducto = bdProductos.obtenerPorId(idProducto);
            if (optProducto.isPresent()) {
                Producto p = optProducto.get();
                p.setCantidad(p.getCantidad() + cantidad);
                
                bdProductos.actualizar(idProducto, p); 
                refrescarCatalogo();
                return true;
            }
            return false;
        } catch (Exception e) {
            reportarError("Fallo al agregar stock a " + idProducto, e, false);
            return false;
        }
    }

    // --- Reporte de fallos ---

    /**
     * Reporta un error al sistema central de monitoreo.
     * 
     * @param detalle Descripción del fallo ocurrido.
     * @param e La excepción capturada.
     * @param apagarComponente Si es true, fuerza la desactivación del componente (para errores críticos).
     */
    private void reportarError(String detalle, Exception e, boolean apagarComponente) {
        if (apagarComponente) {
            this.activo = false;
        }
        if (monitor != null) {
            monitor.reportarFallo(this, detalle, e);
        }
    }
}