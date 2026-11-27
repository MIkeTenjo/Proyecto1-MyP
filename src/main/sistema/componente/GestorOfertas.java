package sistema.componente;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import modelo.Carrito;
import modelo.Catalogo;
import modelo.CatalogoOfertas;
import modelo.Departamento;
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

    private volatile CatalogoOfertas catalogoActual;

    public GestorOfertas(String urlBD, String nombreBD) {
        this.urlBD = urlBD;
        this.nombreBD = nombreBD;
        this.ofertas = new HashMap<>();
        this.ofertasGlobales = new ArrayList<>();
        this.catalogoActual = new CatalogoOfertas(List.of());
    }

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
            refrescarCatalogo();
            this.activo = true;
            System.out.println(getNombre() + " activo. Ofertas en BD: " + bdOfertas.elementos());
        } catch (Exception e) {
            reportarError("Error crítico al inicializar la base de datos de ofertas", e, true);
        }
    }

    @Override
    public synchronized void detener() {
        this.activo = false;
        this.ofertas.clear();
        this.ofertasGlobales.clear();
        this.catalogoActual = new CatalogoOfertas(List.of());
    }

    @Override
    public boolean estaActivo() {
        return activo;
    }

    // --- Sincronización y gestión de ofertas ---

    /**
     * Reconstruye los índices en memoria (por producto y globales) y actualiza
     * la instantánea inmutable del catálogo a partir de la base de datos.
     */
    public synchronized void refrescarCatalogo() {
        ofertas.clear();
        ofertasGlobales.clear();

        // Ajusta el nombre del método si en tu interfaz BaseDeDatos se llama valores() o listar()
        List<Oferta> todasLasOfertas = new ArrayList<>(bdOfertas.obtenerTodos());

        for (Oferta oferta : todasLasOfertas) {
            if (oferta.esGlobal()) {
                ofertasGlobales.add(oferta);
            } else {
                for (String codigoBarras : oferta.getCodigosProductosAplicables()) {
                    ofertas.computeIfAbsent(codigoBarras, k -> new ArrayList<>())
                           .add(oferta);
                }
            }
        }

        this.catalogoActual = new CatalogoOfertas(todasLasOfertas);
    }

    public synchronized void registrarOferta(Oferta oferta) {
        verificarActivo();
        if (oferta == null) {
            throw new IllegalArgumentException("La oferta no puede ser nula.");
        }
        bdOfertas.guardar(oferta.getIdOferta(), oferta);
        refrescarCatalogo();
    }

    public synchronized void eliminarOferta(String idOferta) {
        verificarActivo();
        if (idOferta == null || idOferta.isBlank()) {
            throw new IllegalArgumentException("El ID de la oferta no puede estar vacío.");
        }
        bdOfertas.eliminar(idOferta);
        refrescarCatalogo();
    }

    // --- Consultas de catálogo (Gestor vs. Cliente) ---

    /**
     * Devuelve el catálogo completo (vigentes, futuras y expiradas) para el gestor.
     */
    public CatalogoOfertas getCatalogoActual() {
        return catalogoActual;
    }

    /**
     * Devuelve únicamente las ofertas vigentes en este momento para enviar al cliente.
     */
    public CatalogoOfertas getCatalogoVigente() {
        return catalogoActual.filtrarVigentes(LocalDateTime.now());
    }

    // --- Métodos solicitados ---

    /**
     * Devuelve un mapa inmutable donde la clave es el código de barras del producto
     * y el valor es la lista de ofertas específicas ligadas a ese producto.
     */
    public synchronized Map<String, List<Oferta>> obtenerMapaOfertasPorProducto() {
        Map<String, List<Oferta>> copiaSegura = new HashMap<>();
        for (Map.Entry<String, List<Oferta>> entrada : ofertas.entrySet()) {
            copiaSegura.put(entrada.getKey(), List.copyOf(entrada.getValue()));
        }
        return Collections.unmodifiableMap(copiaSegura);
    }

    /**
     * Calcula el precio final de un producto asumiendo que se cumplen todos los
     * requisitos (cantidad mínima, combos, etc.) de todas las ofertas vigentes
     * aplicables al producto (tanto específicas como globales).
     */
    public BigDecimal calcularPrecioConOfertas(Producto producto) {
        return calcularPrecioConOfertas(producto, LocalDateTime.now());
    }

    /**
     * Sobrecarga que permite evaluar las ofertas vigentes en una fecha específica.
     */
    public synchronized BigDecimal calcularPrecioConOfertas(Producto producto, LocalDateTime fechaEvaluacion) {
        if (producto == null) {
            throw new IllegalArgumentException("El producto no puede ser nulo.");
        }
        if (fechaEvaluacion == null) {
            throw new IllegalArgumentException("La fecha de evaluación no puede ser nula.");
        }

        List<Oferta> aplicables = new ArrayList<>(
                ofertas.getOrDefault(producto.getCodigoBarras(), List.of())
        );
        aplicables.addAll(ofertasGlobales);

        BigDecimal precioFinal = producto.getPrecio();

        for (Oferta oferta : aplicables) {
            if (oferta.estaVigente(fechaEvaluacion)) {
                // Factor restante: (100 - porcentajeDescuento) / 100
                BigDecimal porcentajeRestante = CIEN.subtract(oferta.getPorcentajeDescuento());
                BigDecimal factor = porcentajeRestante.divide(CIEN, 4, RoundingMode.HALF_UP);
                precioFinal = precioFinal.multiply(factor);
            }
        }

        return precioFinal.setScale(2, RoundingMode.HALF_UP);
    }

    /**
     * Revisa los productos de un carrito y devuelve un conjunto sin duplicados
     * con todas las ofertas vigentes cuyos criterios se cumplen.
     *
     * @param carrito  Carrito del cliente a evaluar.
     * @param catalogo Catálogo de productos (necesario para validar ofertas por DEPARTAMENTO).
     * @return Conjunto inmodificable de ofertas aplicables al carrito (sin duplicados).
     */
    public Set<Oferta> obtenerOfertasAplicables(Carrito carrito, Catalogo catalogo) {
        return obtenerOfertasAplicables(carrito, catalogo, LocalDateTime.now());
    }

    /**
     * Sobrecarga que permite evaluar las ofertas vigentes en una fecha específica.
     */
    public synchronized Set<Oferta> obtenerOfertasAplicables(Carrito carrito,
                                                             Catalogo catalogo,
                                                             LocalDateTime fechaEvaluacion) {
        if (carrito == null || carrito.estaVacio()) {
            return Set.of();
        }
        if (fechaEvaluacion == null) {
            throw new IllegalArgumentException("La fecha de evaluación no puede ser nula.");
        }

        // 1. Reunir ofertas candidatas únicas (evita evaluar 2 veces el mismo combo o depto)
        Set<Oferta> candidatas = new LinkedHashSet<>(ofertasGlobales);

        for (String codigoBarras : carrito.getArticulos().keySet()) {
            List<Oferta> ligadasAlProducto = ofertas.get(codigoBarras);
            if (ligadasAlProducto != null) {
                candidatas.addAll(ligadasAlProducto);
            }

            // Si las ofertas de departamento se registraron usando el código del departamento (ej. "01")
            if (catalogo != null) {
                catalogo.buscarPorCodigo(codigoBarras)
                        .map(Producto::getDepartamento)
                        .ifPresent(depto -> {
                            List<Oferta> ligadasAlDepto = ofertas.get(depto.getCodigo());
                            if (ligadasAlDepto != null) {
                                candidatas.addAll(ligadasAlDepto);
                            }
                        });
            }
        }

        // 2. Evaluar criterios según TipoOferta; el Set garantiza 1 sola aplicación por oferta
        Set<Oferta> ofertasCumplidas = new LinkedHashSet<>();

        for (Oferta oferta : candidatas) {
            if (oferta.estaVigente(fechaEvaluacion)
                    && cumpleCriterioOferta(oferta, carrito, catalogo)) {
                ofertasCumplidas.add(oferta);
            }
        }

        return Collections.unmodifiableSet(ofertasCumplidas);
    }

    /**
     * Valida si el contenido del carrito satisface el criterio específico del TipoOferta.
     */
    private boolean cumpleCriterioOferta(Oferta oferta, Carrito carrito, Catalogo catalogo) {
        int minimo = oferta.getCantidadMinimaRequerida();

        switch (oferta.getTipo()) {
            case INDIVIDUAL:
                // Se cumple si al menos uno de los productos aplicables está en el carrito
                // con la cantidad mínima (por defecto 1)
                if (oferta.esGlobal()) {
                    return carrito.getArticulos().values().stream()
                            .anyMatch(cant -> cant >= minimo);
                }
                for (String codigo : oferta.getCodigosProductosAplicables()) {
                    if (carrito.getCantidadDe(codigo) >= minimo) {
                        return true;
                    }
                }
                return false;

            case MAYOREO:
                // Se cumple si un mismo producto aplicable alcanza la cantidad N (minimo)
                if (oferta.esGlobal()) {
                    return carrito.getArticulos().values().stream()
                            .anyMatch(cant -> cant >= minimo);
                }
                for (String codigo : oferta.getCodigosProductosAplicables()) {
                    if (carrito.getCantidadDe(codigo) >= minimo) {
                        return true;
                    }
                }
                return false;

            case DEPARTAMENTO:
                // Suma todas las unidades en el carrito que pertenezcan al departamento
                // o a los códigos de producto ligados a ese departamento
                if (catalogo == null) {
                    return false;
                }
                int unidadesDepartamento = 0;
                for (Map.Entry<String, Integer> entry : carrito.getArticulos().entrySet()) {
                    String codigo = entry.getKey();
                    int cantidad = entry.getValue();

                    Optional<Producto> prodOpt = catalogo.buscarPorCodigo(codigo);
                    if (prodOpt.isPresent()) {
                        Departamento depto = prodOpt.get().getDepartamento();
                        boolean coincide = oferta.aplicaA(codigo)
                                || (depto != null && oferta.getCodigosProductosAplicables().contains(depto.getCodigo()));
                        if (coincide) {
                            unidadesDepartamento += cantidad;
                        }
                    }
                }
                return unidadesDepartamento >= minimo;

            case GRUPO_COMBO:
            Set<String> productosCombo = oferta.getCodigosProductosAplicables();
            if (productosCombo.isEmpty() || !carrito.contieneTodos(productosCombo)) {
                return false;
            }
            for (String codigoCombo : productosCombo) {
                int requerida = oferta.getCantidadRequeridaPara(codigoCombo);
                if (carrito.getCantidadDe(codigoCombo) < requerida) {
                    return false;
                }
            }
            return true;

            default:
                return false;
        }
    }

    /**
     * Calcula el monto total a descontar para un carrito, evaluando únicamente
     * las ofertas vigentes cuyos criterios se cumplen.
     *
     * @param carrito  Carrito del cliente.
     * @param catalogo Catálogo actual para consultar precios y departamentos.
     * @return Monto total del descuento redondeado a 2 decimales.
     */
    public synchronized BigDecimal calcularDescuentoTotal(Carrito carrito, Catalogo catalogo) {
        if (carrito == null || carrito.estaVacio() || catalogo == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        Set<Oferta> ofertasAplicables = obtenerOfertasAplicables(carrito, catalogo);
        if (ofertasAplicables.isEmpty()) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }

        BigDecimal descuentoTotal = BigDecimal.ZERO;
        for (Oferta oferta : ofertasAplicables) {
            descuentoTotal = descuentoTotal.add(calcularDescuentoDeOferta(oferta, carrito, catalogo));
        }

        return descuentoTotal.setScale(2, RoundingMode.HALF_UP);
    }

    private BigDecimal calcularDescuentoDeOferta(Oferta oferta, Carrito carrito, Catalogo catalogo) {
        BigDecimal baseDescontable = BigDecimal.ZERO;
        int minimo = oferta.getCantidadMinimaRequerida();

        switch (oferta.getTipo()) {
            case INDIVIDUAL:
            case MAYOREO:
                for (Map.Entry<String, Integer> entry : carrito.getArticulos().entrySet()) {
                    String codigo = entry.getKey();
                    int cantidad = entry.getValue();

                    if (oferta.aplicaA(codigo) && cantidad >= minimo) {
                        BigDecimal precio = obtenerPrecioProducto(catalogo, codigo);
                        baseDescontable = baseDescontable.add(precio.multiply(BigDecimal.valueOf(cantidad)));
                    }
                }
                break;

            case DEPARTAMENTO:
                for (Map.Entry<String, Integer> entry : carrito.getArticulos().entrySet()) {
                    String codigo = entry.getKey();
                    int cantidad = entry.getValue();

                    Optional<Producto> prodOpt = catalogo.buscarPorCodigo(codigo);
                    if (prodOpt.isPresent()) {
                        Producto producto = prodOpt.get();
                        Departamento depto = producto.getDepartamento();
                        boolean aplicaPorDepto = oferta.aplicaA(codigo)
                                || (depto != null && oferta.getCodigosProductosAplicables().contains(depto.getCodigo()));

                        if (aplicaPorDepto) {
                            baseDescontable = baseDescontable.add(
                                    producto.getPrecio().multiply(BigDecimal.valueOf(cantidad))
                            );
                        }
                    }
                }
                break;

            case GRUPO_COMBO:
                // Aplica el descuento únicamente a 1 paquete del combo (sin duplicar sobre excedentes)
                for (String codigoCombo : oferta.getCodigosProductosAplicables()) {
                    BigDecimal precio = obtenerPrecioProducto(catalogo, codigoCombo);
                    int unidadesCombo = oferta.getCantidadRequeridaPara(codigoCombo);
                    baseDescontable = baseDescontable.add(precio.multiply(BigDecimal.valueOf(unidadesCombo)));
                }
                break;
        }

        BigDecimal factorDescuento = oferta.getPorcentajeDescuento().divide(CIEN, 4, RoundingMode.HALF_UP);
        return baseDescontable.multiply(factorDescuento);
    }

    private BigDecimal obtenerPrecioProducto(Catalogo catalogo, String codigoBarras) {
        return catalogo.buscarPorCodigo(codigoBarras)
                .map(Producto::getPrecio)
                .orElseThrow(() -> new IllegalStateException(
                        "El producto con código " + codigoBarras + " no existe en el catálogo."
                ));
    }

    // --- Validación y manejo de errores ---

    private void verificarActivo() {
        if (!activo) {
            throw new IllegalStateException(nombreComponente + " no está activo.");
        }
    }

    private void reportarError(String detalle, Exception e, boolean apagar) {
        if (apagar) this.activo = false;
        if (monitor != null) monitor.reportarFallo(this, detalle, e);
    }
}