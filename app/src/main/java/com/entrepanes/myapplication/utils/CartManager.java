package com.entrepanes.myapplication.utils;

import com.entrepanes.myapplication.model.CartItem;
import com.entrepanes.myapplication.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * CARRITO MANAGER — Singleton
 *
 * Maneja el estado del carrito en toda la app.
 * Al ser Singleton, los datos persisten mientras
 * la app esté abierta (en memoria).
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * USO DESDE CUALQUIER ACTIVITY:
 *
 *   CartManager cart = CartManager.getInstance();
 *   cart.addProduct(product);
 *   cart.getTotal();
 *   cart.getCount();
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * MODO LOCAL (actual):
 *   Los items viven en memoria RAM.
 *   Se pierden si se cierra la app (normal en delivery).
 *
 * CUANDO CONECTES LA API:
 *   No necesitas cambiar CartManager.
 *   Solo en CheckoutActivity.java, al confirmar,
 *   llamas al OrderRepository que envía el pedido.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class CartManager {

    // ── Instancia única (Singleton) ──────────────
    private static CartManager instance;

    // ── Lista interna del carrito ────────────────
    private final List<CartItem> items = new ArrayList<>();

    // Constructor privado: nadie puede hacer new CartManager()
    private CartManager() {}

    /**
     * Obtener la instancia única del carrito.
     * Siempre usar este método.
     */
    public static CartManager getInstance() {
        if (instance == null) {
            instance = new CartManager();
        }
        return instance;
    }

    // ════════════════════════════════════════════
    //  OPERACIONES DEL CARRITO
    // ════════════════════════════════════════════

    /**
     * Agregar un producto al carrito.
     * Si ya existe, incrementa la cantidad en 1.
     * Si no existe, lo agrega con cantidad = 1.
     *
     * @param product Producto a agregar
     */
    public void addProduct(Product product) {
        // Buscar si el producto ya está en el carrito
        for (CartItem item : items) {
            if (item.getProduct().getId() == product.getId()) {
                // Ya existe → solo sumar 1
                item.setCantidad(item.getCantidad() + 1);
                return;
            }
        }
        // No existe → agregar nuevo con cantidad 1
        items.add(new CartItem(product, 1));
    }

    /**
     * Quitar UNA unidad de un producto.
     * Si la cantidad llega a 0, elimina el ítem completo.
     *
     * @param productId ID del producto a reducir
     */
    public void removeOne(int productId) {
        for (int i = 0; i < items.size(); i++) {
            if (items.get(i).getProduct().getId() == productId) {
                int nuevaCantidad = items.get(i).getCantidad() - 1;
                if (nuevaCantidad <= 0) {
                    // Cantidad llegó a 0 → eliminar del carrito
                    items.remove(i);
                } else {
                    // Reducir cantidad
                    items.get(i).setCantidad(nuevaCantidad);
                }
                return;
            }
        }
    }

    /**
     * Eliminar un ítem completo del carrito (todas sus unidades).
     *
     * @param productId ID del producto a eliminar
     */
    public void removeItem(int productId) {
        items.removeIf(item -> item.getProduct().getId() == productId);
    }

    /**
     * Vaciar el carrito completamente.
     * Se usa cuando el cliente confirma el pedido
     * o cuando presiona "Vaciar carrito".
     */
    public void clear() {
        items.clear();
    }

    // ════════════════════════════════════════════
    //  CONSULTAS
    // ════════════════════════════════════════════

    /**
     * Obtener todos los ítems del carrito.
     * Retorna una copia para evitar modificaciones externas.
     */
    public List<CartItem> getItems() {
        return new ArrayList<>(items);
    }

    /**
     * Cantidad TOTAL de unidades en el carrito.
     * Ejemplo: 2 sánguches + 1 bebida = 3
     */
    public int getCount() {
        int total = 0;
        for (CartItem item : items) {
            total += item.getCantidad();
        }
        return total;
    }

    /**
     * Total en soles de todos los ítems.
     * NO incluye el costo de delivery.
     */
    public double getTotal() {
        double total = 0;
        for (CartItem item : items) {
            total += item.getSubtotal();
        }
        return total;
    }

    /**
     * Verifica si el carrito está vacío.
     */
    public boolean isEmpty() {
        return items.isEmpty();
    }

    /**
     * Calcula el costo de delivery según el subtotal.
     * Si el total supera DELIVERY_FREE_FROM → GRATIS.
     */
    public double calcularDelivery() {
        if (getTotal() >= Constants.DELIVERY_FREE_FROM) {
            return 0.0; // Delivery gratis
        }
        return Constants.DELIVERY_PRICE;
    }
}
