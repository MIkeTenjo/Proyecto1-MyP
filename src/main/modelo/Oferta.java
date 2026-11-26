package modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.Objects;
import java.util.Set;

public class Oferta implements Serializable {

    private static final long serialVersionUID = 1L;
    private static final BigDecimal CIEN = new BigDecimal("100");

    private final String idOferta;
    private final TipoOferta tipo;
    private final String descripcion;
    private final BigDecimal porcentajeDescuento;
    private final Set<String> codigosProductosAplicables;
    private final int cantidadMinimaRequerida;
    private final LocalDateTime fechaInicio;
    private final LocalDateTime fechaFin;

    public Oferta(String idOferta,
                  TipoOferta tipo,
                  String descripcion,
                  BigDecimal porcentajeDescuento,
                  Collection<String> codigosProductosAplicables,
                  int cantidadMinimaRequerida,
                  LocalDateTime fechaInicio,
                  LocalDateTime fechaFin) {

        if (idOferta == null || idOferta.isBlank()) {
            throw new IllegalArgumentException("El ID de la oferta no puede estar vacío.");
        }
        if (tipo == null || descripcion == null || porcentajeDescuento == null 
                || fechaInicio == null || fechaFin == null) {
            throw new IllegalArgumentException("Los campos obligatorios no pueden ser nulos.");
        }
        if (porcentajeDescuento.compareTo(BigDecimal.ZERO) < 0 
                || porcentajeDescuento.compareTo(CIEN) > 0) {
            throw new IllegalArgumentException("El porcentaje de descuento debe estar entre 0 y 100.");
        }
        if (cantidadMinimaRequerida < 1) {
            throw new IllegalArgumentException("La cantidad mínima requerida debe ser al menos 1.");
        }
        if (fechaFin.isBefore(fechaInicio)) {
            throw new IllegalArgumentException("La fecha de fin no puede ser anterior a la fecha de inicio.");
        }

        this.idOferta = idOferta;
        this.tipo = tipo;
        this.descripcion = descripcion;
        this.porcentajeDescuento = porcentajeDescuento;
        // Si pasan null, se guarda un Set vacío (oferta global)
        this.codigosProductosAplicables = (codigosProductosAplicables == null)
                ? Set.of()
                : Set.copyOf(codigosProductosAplicables);
        this.cantidadMinimaRequerida = cantidadMinimaRequerida;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    // --- Métodos de dominio (lógica propia de la oferta) ---

    public boolean estaVigente(LocalDateTime fecha) {
        return !fecha.isBefore(fechaInicio) && !fecha.isAfter(fechaFin);
    }

    public boolean esGlobal() {
        return codigosProductosAplicables.isEmpty();
    }

    public boolean aplicaA(String codigoBarras) {
        return esGlobal() || codigosProductosAplicables.contains(codigoBarras);
    }

    // --- Getters ---

    public String getIdOferta() { return idOferta; }
    public TipoOferta getTipo() { return tipo; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getPorcentajeDescuento() { return porcentajeDescuento; }
    public Set<String> getCodigosProductosAplicables() { return codigosProductosAplicables; }
    public int getCantidadMinimaRequerida() { return cantidadMinimaRequerida; }
    public LocalDateTime getFechaInicio() { return fechaInicio; }
    public LocalDateTime getFechaFin() { return fechaFin; }

    // --- Identidad y depuración ---

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Oferta otra)) return false;
        return Objects.equals(idOferta, otra.idOferta);
    }

    @Override
    public int hashCode() {
        return Objects.hash(idOferta);
    }

    @Override
    public String toString() {
        return String.format("Oferta[id=%s, tipo=%s, descuento=%s%%, global=%b]",
                idOferta, tipo, porcentajeDescuento, esGlobal());
    }
}