package sistema.componente;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import modelo.Oferta;
import modelo.Producto;
import sistema.componente.bdd.BaseDeDatos;
import sistema.componente.bdd.BaseDeDatosOfertasSerializable;

public class GestorOfertas implements Componente {

    private static final BigDecimal CIEN = new BigDecimal("100");

    private final String nombreComponente = "Gestor de Ofertas";
    private boolean activo;
    private MonitorSistema monitor;

    private BaseDeDatos<String, Oferta> bdOfertas;
    private final HashMap<String, List<Oferta>> ofertas;
    private final List<Oferta> ofertasGlobales;
    private final String urlBD;
    private final String nombreBD;

    public GestorOfertas(String urlBD, String nombreBD) {
        this.urlBD = urlBD;
        this.nombreBD = nombreBD;
        this.ofertas = new HashMap<>();
        this.ofertasGlobales = new ArrayList<>();
    }

    // --- Métodos del ciclo de vida (Componente) ---

    @Override
    public String getNombre() {
        return nombreComponente;
    }

    @Override
    public void setMonitor(MonitorSistema monitor) {
        this.monitor = monitor;
    }

    @Override
    public void inicializar() {
        try {
            this.bdOfertas = new BaseDeDatosOfertasSerializable(urlBD, nombreBD);
            cargarOfertasVigentes();
            this.activo = true;
        } catch (Exception e) {
            reportarError("Fallo al inicializar base de datos de ofertas", e, true);
        }
    }

    @Override
    public void detener() {
        this.activo = false;
        this.ofertas.clear();
        this.ofertasGlobales.clear();
    }

    @Override
    public boolean estaActivo() {
        return activo;
    }

    // --- Carga y actualización de datos ---

    /**
     * Limpia la caché en memoria y recarga desde la BD únicamente las ofertas vigentes.
     */
    public void cargarOfertasVigentes() {
        this.ofertas.clear();
        this.ofertasGlobales.clear();

        // Ajusta "obtenerTodas()" al nombre exacto del método en tu interfaz BaseDeDatos
        List<Oferta> todasLasOfertas = new ArrayList<Oferta>();
        try {
            todasLasOfertas = this.bdOfertas.obtenerTodos();
        } catch (Exception e) {
            // TODO Auto-generated catch block
            e.printStackTrace();
        }
        LocalDateTime ahora = LocalDateTime.now();

        for (Oferta oferta : todasLasOfertas) {
            if (oferta != null && oferta.estaVigente(ahora)) {
                if (oferta.esGlobal()) {
                    this.ofertasGlobales.add(oferta);
                } else {
                    for (String codigoBarras : oferta.getCodigosProductosAplicables()) {
                        this.ofertas
                            .computeIfAbsent(codigoBarras, k -> new ArrayList<>())
                            .add(oferta);
                    }
                }
            }
        }
    }

    // --- Métodos de consulta y negocio ---

    /**
     * Devuelve todas las ofertas vigentes aplicables a un código de barras
     * (tanto las específicas del producto como las globales).
     */
    public List<Oferta> obtenerOfertasParaProducto(String codigoBarras) {
        if (!activo || codigoBarras == null || codigoBarras.isBlank()) {
            return List.of();
        }

        LocalDateTime ahora = LocalDateTime.now();
        List<Oferta> aplicables = new ArrayList<>();

        for (Oferta global : this.ofertasGlobales) {
            if (global.estaVigente(ahora)) {
                aplicables.add(global);
            }
        }

        List<Oferta> especificas = this.ofertas.get(codigoBarras);
        if (especificas != null) {
            for (Oferta oferta : especificas) {
                if (oferta.estaVigente(ahora)) {
                    aplicables.add(oferta);
                }
            }
        }

        return aplicables;
    }

    /**
     * Busca la oferta vigente con mayor porcentaje de descuento que cumpla
     * con la cantidad mínima requerida para el producto dado.
     */
    public Optional<Oferta> obtenerMejorOferta(Producto producto, int cantidad) {
        if (producto == null || cantidad < 1) {
            return Optional.empty();
        }

        return obtenerOfertasParaProducto(producto.getCodigoBarras()).stream()
            .filter(oferta -> cantidad >= oferta.getCantidadMinimaRequerida())
            .max(Comparator.comparing(Oferta::getPorcentajeDescuento));
    }

    /**
     * Calcula el monto total a descontar para una línea de venta (producto y cantidad).
     * Devuelve BigDecimal.ZERO si no hay ofertas aplicables.
     */
    public BigDecimal calcularDescuento(Producto producto, int cantidad) {
        if (producto == null || cantidad < 1) {
            return BigDecimal.ZERO;
        }

        return obtenerMejorOferta(producto, cantidad)
            .map(oferta -> {
                BigDecimal subtotal = producto.getPrecio().multiply(BigDecimal.valueOf(cantidad));
                BigDecimal factor = oferta.getPorcentajeDescuento()
                        .divide(CIEN, 4, RoundingMode.HALF_UP);
                return subtotal.multiply(factor).setScale(2, RoundingMode.HALF_UP);
            })
            .orElse(BigDecimal.ZERO);
    }

    // --- Manejo de errores ---

    private void reportarError(String detalle, Exception e, boolean apagar) {
        if (apagar) this.activo = false;
        if (monitor != null) monitor.reportarFallo(this, detalle, e);
    }
}