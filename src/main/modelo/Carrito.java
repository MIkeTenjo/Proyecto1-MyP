package modelo;

import java.io.Serializable;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Representa el carrito de compras del cliente.
 * Funciona como un DTO (Data Transfer Object) ligero para viajar por la red.
 */
public class Carrito implements Serializable {
    private static final long serialVersionUID = 1L;

    private final String idCliente;
    // Mapa de Código de Barras (String) -> Cantidad (Integer)
    private final Map<String, Integer> articulos;

    public Carrito(String idCliente) {
        this.idCliente = idCliente;
        this.articulos = new HashMap<>();
    }

    public String getIdCliente() {
        return idCliente;
    }

    public Map<String, Integer> getArticulos() {
        return Collections.unmodifiableMap(articulos);
    }

    public void agregarArticulo(String codigoBarras, int cantidad) {
        if (cantidad <= 0) return;
        articulos.put(codigoBarras, articulos.getOrDefault(codigoBarras, 0) + cantidad);
    }

    public void removerArticulo(String codigoBarras) {
        articulos.remove(codigoBarras);
    }

    // --- Métodos de consulta encapsulados ---

    public boolean estaVacio() {
        return articulos.isEmpty();
    }

    public int getCantidadDe(String codigoBarras) {
        return articulos.getOrDefault(codigoBarras, 0);
    }

    public boolean contieneArticulo(String codigoBarras) {
        return getCantidadDe(codigoBarras) > 0;
    }

    public boolean contieneTodos(Collection<String> codigosBarras) {
        if (codigosBarras == null || codigosBarras.isEmpty()) return false;
        for (String codigo : codigosBarras) {
            if (!contieneArticulo(codigo)) {
                return false;
            }
        }
        return true;
    }
}