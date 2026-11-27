package modelo;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Representa una vista inmutable de las ofertas de la tienda en un momento específico.
 * Permite realizar consultas locales tanto al gestor de ofertas como al cliente.
 */
public class CatalogoOfertas implements Serializable {

    private static final long serialVersionUID = 1L;

    private final List<Oferta> ofertas;
    private final LocalDateTime fechaGeneracion;

    public CatalogoOfertas(List<Oferta> ofertas) {
        this.ofertas = (ofertas == null) ? List.of() : List.copyOf(ofertas);
        this.fechaGeneracion = LocalDateTime.now();
    }

    public List<Oferta> getOfertas() {
        return ofertas;
    }

    public LocalDateTime getFechaGeneracion() {
        return fechaGeneracion;
    }

    /**
     * Genera una nueva vista filtrada únicamente con las ofertas vigentes
     * en la fecha indicada (ideal para enviar al Cliente).
     */
    public CatalogoOfertas filtrarVigentes(LocalDateTime fecha) {
        List<Oferta> vigentes = ofertas.stream()
                .filter(o -> o.estaVigente(fecha))
                .collect(Collectors.toList());
        return new CatalogoOfertas(vigentes);
    }

    /**
     * Filtra las ofertas según su clasificación (INDIVIDUAL, MAYOREO, etc.).
     */
    public List<Oferta> filtrarPorTipo(TipoOferta tipo) {
        return ofertas.stream()
                .filter(o -> o.getTipo() == tipo)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene todas las ofertas (específicas o globales) que aplican
     * a un código de barras determinado.
     */
    public List<Oferta> obtenerOfertasParaProducto(String codigoBarras) {
        return ofertas.stream()
                .filter(o -> o.aplicaA(codigoBarras))
                .collect(Collectors.toList());
    }

    /**
     * Busca una oferta específica por su identificador único.
     */
    public Optional<Oferta> buscarPorId(String idOferta) {
        return ofertas.stream()
                .filter(o -> o.getIdOferta().equals(idOferta))
                .findFirst();
    }
}