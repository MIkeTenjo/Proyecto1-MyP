package sistema.componente;

import modelo.Carrito;
import modelo.Catalogo;
import modelo.Producto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class GestorCarrito implements Componente {

    private final String nombreComponente = "Gestor de Carritos";
    private boolean activo;
    private MonitorSistema monitor;
    private GestorInventario gestorInventario;
    private GestorOfertas gestorOfertas;
    private Map<String, Carrito> carritosActivos;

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

    public void recibirCarrito(Carrito carrito) {
        if (!activo || carrito == null || carrito.getIdCliente() == null) return;
        carritosActivos.put(carrito.getIdCliente(), carrito);
    }

    public Carrito obtenerCarrito(String idCliente) {
        if (!activo || idCliente == null) return null;
        return carritosActivos.get(idCliente);
    }

    public void limpiarCarrito(String idCliente) {
        if (activo && carritosActivos != null && idCliente != null) {
            carritosActivos.remove(idCliente);
        }
    }

    public boolean validarDisponibilidad(String idCliente) {
        Carrito carrito = obtenerCarrito(idCliente);
        if (carrito == null || carrito.estaVacio()) return false;

        for (Map.Entry<String, Integer> articulo : carrito.getArticulos().entrySet()) {
            if (!gestorInventario.hayProducto(articulo.getKey(), articulo.getValue())) {
                return false;
            }
        }
        return true;
    }

    /**
     * El precio total del carrito sin ofertas.
     */
    public BigDecimal cotizarEstimado(String idCliente) {
        Carrito carrito = obtenerCarrito(idCliente);
        if (carrito == null || carrito.estaVacio()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        Catalogo catalogo = obtenerCatalogoDisponible();
        BigDecimal subtotal = BigDecimal.ZERO;

        for (Map.Entry<String, Integer> articulo : carrito.getArticulos().entrySet()) {
            Producto producto = catalogo.buscarPorCodigo(articulo.getKey())
                    .orElseThrow(() -> new IllegalStateException(
                            "El producto con código " + articulo.getKey() + " no existe en el catálogo."
                    ));
            BigDecimal importeLinea = producto.getPrecio().multiply(BigDecimal.valueOf(articulo.getValue()));
            subtotal = subtotal.add(importeLinea);
        }

        return subtotal.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * El precio total del carrito con ofertas, delegando el cálculo a GestorOfertas.
     */
    public BigDecimal cotizarTotal(String idCliente) {
        Carrito carrito = obtenerCarrito(idCliente);
        if (carrito == null || carrito.estaVacio()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        Catalogo catalogo = obtenerCatalogoDisponible();
        BigDecimal subtotal = cotizarEstimado(idCliente);
        BigDecimal descuento = gestorOfertas.calcularDescuentoTotal(carrito, catalogo);

        return subtotal.subtract(descuento)
                .max(BigDecimal.ZERO)
                .setScale(2, RoundingMode.HALF_UP);
    }

    private Catalogo obtenerCatalogoDisponible() {
        Catalogo catalogo = gestorInventario.obtenerCatalogo();
        if (catalogo == null) {
            throw new IllegalStateException("El catálogo de inventario no está disponible.");
        }
        return catalogo;
    }

    private void reportarError(String detalle, Exception e) {
        this.activo = false;
        if (monitor != null) {
            monitor.reportarFallo(this, detalle, e);
        }
    }
}