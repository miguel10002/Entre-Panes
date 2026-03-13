package com.entrepanes.myapplication.model;

/**
 * MODELO: CartItem
 * Representa un producto dentro del carrito con su cantidad.
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * Este modelo es solo local (carrito en memoria).
 * Cuando envíes el pedido a la API, se convierte
 * a JSON en OrderRepository.java.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class CartItem {

    private Product product; // Producto completo
    private int cantidad;    // Cuántas unidades quiere el cliente

    // ── Constructor ──────────────────────────────
    public CartItem(Product product, int cantidad) {
        this.product = product;
        this.cantidad = cantidad;
    }

    // ── Getters / Setters ────────────────────────
    public Product getProduct()           { return product; }
    public int getCantidad()              { return cantidad; }
    public void setCantidad(int cantidad) { this.cantidad = cantidad; }

    /**
     * Calcula el subtotal de este ítem.
     * Ejemplo: Sánguche Pollo x2 = 27.00 x 2 = S/ 54.00
     */
    public double getSubtotal() {
        return product.getPrecio() * cantidad;
    }
}
