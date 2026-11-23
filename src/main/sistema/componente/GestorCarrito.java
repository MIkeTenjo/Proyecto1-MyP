package sistema.componente;

import modelo.Carrito;
import modelo.Producto;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public class GestorCarrito implements Componente{

    private final String nombreComponente = "Gestor de Carritos";
    private boolean activo;
    private MonitorSistema monitor;
    private GestorInventario gestorInventario;
    private GestorOfertas gestorOfertas;
    private Map<String, Carrito> carritosActivos;

    /**
     * Construye el gestor inyectando sus dependencias necesarias.
     * 
     * @param gestorInventario Para consultar existencia física de productos.
     * @param gestorOfertas    Para calcular descuentos aplicables.
     */
    public GestorCarrito(GestorInventario gestorInventario, GestorOfertas gestorOfertas) {
        this.gestorInventario = gestorInventario;
        this.gestorOfertas = gestorOfertas;
        this.activo = false;
    }

    @Override
    public String getNombre() {
        return nombreComponente;
    }

    @Override
    public void inicializar() {
        if (gestorInventario == null || gestorOfertas == null) {
            reportarError("No se pueden inicializar carritos sin Gestor de Inventario u Ofertas", null);
            return;
        }

        this.carritosActivos = new ConcurrentHashMap<>();
        this.activo = true;
    }

    @Override
    public void detener() {
        this.activo = false;
        if (this.carritosActivos != null) {
            this.carritosActivos.clear();
        }
    }

    @Override
    public boolean estaActivo() {
        return activo;
    }

    @Override
    public void setMonitor(MonitorSistema monitor) {
        this.monitor = monitor;
    }

    /**
     * Recibe un carrito desde internet (el cliente) y lo guarda/actualiza en la memoria del servidor.
     * 
     * @param carrito El objeto DTO enviado por el cliente.
     */
    public void recibirCarrito(Carrito carrito) {
        if (!activo || carrito == null || carrito.getIdCliente() == null) return;
        carritosActivos.put(carrito.getIdCliente(), carrito);
    }

    /**
     * Recupera el carrito activo de un cliente específico.
     */
    public Carrito obtenerCarrito(String idCliente) {
        if (!activo) return null;
        return carritosActivos.get(idCliente);
    }

    /**
     * Destruye la sesión del carrito una vez que el cliente pagó o canceló.
     */
    public void limpiarCarrito(String idCliente) {
        if (activo && carritosActivos != null) {
            carritosActivos.remove(idCliente);
        }
    }

    /**
     * Valida si TODOS los artículos dentro del carrito del cliente tienen stock suficiente en el inventario.
     * 
     * @param idCliente El identificador del cliente.
     * @return true si la compra puede proceder, false si algún artículo está agotado o excede el stock.
     */
    public boolean validarDisponibilidad(String idCliente) {
        Carrito carrito = obtenerCarrito(idCliente);
        if (carrito == null || carrito.getArticulos().isEmpty()) return false;

        for (Map.Entry<String, Integer> articulo : carrito.getArticulos().entrySet()) {
            String codigoBarras = articulo.getKey();
            int cantidadDeseada = articulo.getValue();

            // Interacción con GestorInventario
            if (!gestorInventario.hayProducto(codigoBarras, cantidadDeseada)) {
                return false; // Al primer producto sin stock, se rechaza la validación global
            }
        }
        return true;
    }

    /**
     * Calcula el monto total a pagar por el carrito, aplicando todas las promociones vigentes.
     * 
     * @param idCliente El identificador del cliente.
     * @return El total final en formato BigDecimal seguro para finanzas.
     */
    public BigDecimal cotizarTotal(String idCliente) {
        Carrito carrito = obtenerCarrito(idCliente);
        if (carrito == null || carrito.getArticulos().isEmpty()) {
            return BigDecimal.ZERO;
        }

        BigDecimal total = BigDecimal.ZERO;

        for (Map.Entry<String, Integer> articulo : carrito.getArticulos().entrySet()) {
            String codigoBarras = articulo.getKey();
            int cantidad = articulo.getValue();

            // 1. Obtener la entidad real del producto desde la BD central
            Optional<Producto> optProducto = gestorInventario.consultarProducto(codigoBarras);
            
            if (optProducto.isPresent()) {
                Producto productoFisico = optProducto.get();
                
                // 2. Interacción con GestorOfertas para obtener el precio rebajado (o normal si no hay oferta)
                BigDecimal precioUnitarioFinal = gestorOfertas.calcularPrecioFinal(productoFisico);
                
                // 3. Multiplicar precio unitario por la cantidad llevada
                BigDecimal subtotalArticulo = precioUnitarioFinal.multiply(BigDecimal.valueOf(cantidad));
                
                // 4. Acumular al gran total
                total = total.add(subtotalArticulo);
            }
        }

        return total;
    }

    // --- Reporte de fallos ---

    private void reportarError(String detalle, Exception e) {
        this.activo = false;
        if (monitor != null) {
            monitor.reportarFallo(this, detalle, e);
        }
    }

}
