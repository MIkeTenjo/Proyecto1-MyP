package modelo;

/**
 * Clase que clasifica los diferentes tipos  de ofertas que tiene la Tienda.
 * TipoOferta es una oferta que ofrece descuentos en ciertos productos seleccionados.
 */
public enum TipoOferta {
    INDIVIDUAL, // Ofrece una oferta a un solo producto.
    MAYOREO, // Ofrece una oferta de acuerdo a una n cantidad del mismo producto.
    DEPARTAMENTO, // Ofrece una oferta para productos de un mismo departamento.
    GRUPO_COMBO // Ofrece una oferta para un grupo de productos seleccionados.

}
