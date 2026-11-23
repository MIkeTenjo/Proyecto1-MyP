package modelo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Clase que representa una promoción en la tienda.
 * Solo contiene los datos de la regla de descuento.
 */
public class Oferta implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idOferta;
    private final String descripcion;
    private final BigDecimal porcentajeDescuento; // Ej: 0.20 para 20%
    
    // Criterios de aplicación (pueden ser nulos dependiendo de la regla)
    private final Departamento departamentoAplicable;
    private final String codigoProductoAplicable; 
    private final int cantidadMinimaRequerida;
    
    private final LocalDateTime fechaInicio;
    private final LocalDateTime fechaFin;

    public Oferta(String idOferta, String descripcion, BigDecimal porcentajeDescuento, 
                  Departamento departamentoAplicable, String codigoProductoAplicable, 
                  int cantidadMinimaRequerida, LocalDateTime fechaInicio, LocalDateTime fechaFin) {
        this.idOferta = idOferta;
        this.descripcion = descripcion;
        this.porcentajeDescuento = porcentajeDescuento;
        this.departamentoAplicable = departamentoAplicable;
        this.codigoProductoAplicable = codigoProductoAplicable;
        this.cantidadMinimaRequerida = cantidadMinimaRequerida;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
    }

    public String getIdOferta() { 
        return idOferta; 
    }

    public String getDescripcion() { 
        return descripcion; 
    }
    public BigDecimal getPorcentajeDescuento() { 
        return porcentajeDescuento; 
    }
    public Departamento getDepartamentoAplicable() { 
        return departamentoAplicable; 
    }

    public String getCodigoProductoAplicable() { 
        return codigoProductoAplicable; 
    }

    public int getCantidadMinimaRequerida(){
        return cantidadMinimaRequerida;
    }

    public LocalDateTime getFechaInicio() { 
        return fechaInicio; 
    }

    public LocalDateTime getFechaFin() { 
        return fechaFin; 
    }
}