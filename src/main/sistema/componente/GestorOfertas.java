package sistema.componente;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import modelo.Oferta;
import modelo.Producto;
import sistema.componente.bdd.BaseDeDatos;
import sistema.componente.bdd.BaseDeDatosOfertasSerializable;

public class GestorOfertas implements Componente {
    private final String nombreComponente = "Gestor de Ofertas";
    private boolean activo;
    private MonitorSistema monitor;
    
    private BaseDeDatos<String, Oferta> bdOfertas;
    private final String urlBD;
    private final String nombreBD;

    public GestorOfertas(String urlBD, String nombreBD) {
        this.urlBD = urlBD;
        this.nombreBD = nombreBD;
    }

    @Override
    public String getNombre() { return nombreComponente; }

    @Override
    public void setMonitor(MonitorSistema monitor) { this.monitor = monitor; }

    @Override
    public void inicializar() {
        try {
            this.bdOfertas = new BaseDeDatosOfertasSerializable(urlBD, nombreBD);
            this.activo = true;
        } catch (Exception e) {
            reportarError("Fallo al inicializar base de datos de ofertas", e, true);
        }
    }

    @Override
    public void detener() { this.activo = false; }

    @Override
    public boolean estaActivo() { return activo; }

    // --- Administración de Ofertas (CRUD) ---

    public synchronized boolean registrarOferta(Oferta oferta) {
        if (!activo || oferta == null) return false;
        try {
            bdOfertas.guardar(oferta);
            return true;
        } catch (Exception e) {
            reportarError("Error al guardar oferta " + oferta.getIdOferta(), e, false);
            return false;
        }
    }

    public synchronized boolean eliminarOferta(String idOferta) {
        if (!activo) return false;
        try {
            return bdOfertas.eliminar(idOferta);
        } catch (Exception e) {
            reportarError("Error al eliminar oferta " + idOferta, e, false);
            return false;
        }
    }

    /**
     * Retorna solo las ofertas cuya fecha actual está entre su fecha de inicio y fin.
     */
    public List<Oferta> obtenerOfertasVigentes() {
        if (!activo) return List.of();
        LocalDateTime ahora = LocalDateTime.now();
        try {
            return bdOfertas.obtenerTodos().stream()
                    .filter(o -> !ahora.isBefore(o.getFechaInicio()) && !ahora.isAfter(o.getFechaFin()))
                    .collect(Collectors.toList());
        } catch (Exception e) {
            reportarError("Error al leer ofertas vigentes", e, false);
            return List.of();
        }
    }

    // --- Motor de Cálculo ---

    /**
     * Evalúa si un producto tiene un descuento aplicable y calcula su precio final.
     * No modifica el objeto Producto original, solo retorna el nuevo precio a cobrar.
     */
    public BigDecimal calcularPrecioFinal(Producto producto) {
        if (!activo || producto == null) return producto.getPrecio(); // Si no hay sistema, se cobra precio normal

        List<Oferta> vigentes = obtenerOfertasVigentes();
        
        // Busca la primera oferta que le aplique al producto
        Optional<Oferta> ofertaAplicable = vigentes.stream()
                .filter(o -> aplicaAProducto(o, producto))
                .findFirst();

        if (ofertaAplicable.isPresent()) {
            BigDecimal descuentoMultiplicador = ofertaAplicable.get().getPorcentajeDescuento();
            BigDecimal cantidadDescontada = producto.getPrecio().multiply(descuentoMultiplicador);
            return producto.getPrecio().subtract(cantidadDescontada);
        }

        return producto.getPrecio(); // Sin descuento
    }

    /**
     * Regla de negocio: Determina si una oferta específica afecta a un producto.
     */
    private boolean aplicaAProducto(Oferta oferta, Producto producto) {
        // Regla 1: Aplica por código de barras específico
        if (oferta.getCodigoProductoAplicable() != null && 
            oferta.getCodigoProductoAplicable().equals(producto.getCodigoBarras())) {
            return true;
        }
        
        // Regla 2: Aplica por departamento completo
        if (oferta.getDepartamentoAplicable() != null && 
            oferta.getDepartamentoAplicable() == producto.getDepartamento()) {
            return true;
        }

        return false;
    }

    private void reportarError(String detalle, Exception e, boolean apagar) {
        if (apagar) this.activo = false;
        if (monitor != null) monitor.reportarFallo(this, detalle, e);
    }
}
