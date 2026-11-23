package modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

/**
 * Representa el comprobante fiscal o recibo definitivo de una transacción exitosa.
 */
public class Factura implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idFactura;
    private final String idCliente;
    private final LocalDateTime fechaEmision;
    
    // Resumen de lo que se cobró (Código Producto -> Precio Cobrado)
    // Se guarda el precio histórico, por si el precio del producto cambia en el futuro.
    private final Map<String, BigDecimal> detalleArticulos;
    
    private final BigDecimal subtotal;
    private final BigDecimal descuento;
    private final BigDecimal totalPagado;
    private final String folioTransaccionPago; // El ID que devolvió el banco

    public Factura(String idFactura, String idCliente, Map<String, BigDecimal> detalleArticulos, 
                   BigDecimal subtotal, BigDecimal descuento, BigDecimal totalPagado, String folioTransaccionPago) {
        this.idFactura = idFactura;
        this.idCliente = idCliente;
        this.fechaEmision = LocalDateTime.now();
        this.detalleArticulos = detalleArticulos;
        this.subtotal = subtotal;
        this.descuento = descuento;
        this.totalPagado = totalPagado;
        this.folioTransaccionPago = folioTransaccionPago;
    }

    // Getters correspondientes (omitidos por brevedad, pero estándar para todos los campos finales)
    public String getIdFactura() { return idFactura; }
    public BigDecimal getTotalPagado() { return totalPagado; }
}
