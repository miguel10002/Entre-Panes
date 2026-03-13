package com.entrepanes.myapplication.model;

import java.util.List;

/**
 * MODELO: Order
 * Representa un pedido completo listo para enviar.
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * MODO LOCAL (actual):
 *   El pedido se guarda en memoria y se muestra
 *   en la pantalla de confirmación.
 *
 * CUANDO CONECTES LA API:
 *   En OrderRepository.java convertirás este objeto
 *   a JSON y lo enviarás con Retrofit/Volley:
 *
 *   POST /api/orders  → body: { items, total, ... }
 *
 *   La API responderá con el orderId real del servidor.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class Order {

    // ── Enums de opciones ────────────────────────

    /** Tipo de entrega elegido por el cliente */
    public enum DeliveryType {
        RECOJO_LOCAL,   // Viene al local
        ENVIO_CASA      // Le enviamos a su dirección
    }

    /** Método de pago elegido */
    public enum MetodoPago {
        EFECTIVO,   // Paga al recibir
        YAPE_PLIN,  // Transferencia digital
        TARJETA     // Tarjeta débito/crédito
    }

    // ── Campos del pedido ────────────────────────
    private String orderId;              // ID del pedido (local: timestamp, API: UUID)
    private List<CartItem> items;        // Lista de productos pedidos
    private double subtotal;             // Total sin delivery
    private DeliveryType deliveryType;   // RECOJO_LOCAL o ENVIO_CASA
    private double deliveryCosto;        // 0.0 si es recojo, 5.0 si es envío
    private double totalFinal;           // subtotal + deliveryCosto
    private MetodoPago metodoPago;       // EFECTIVO, YAPE_PLIN, TARJETA
    private String direccion;            // Dirección de entrega (null si recojo)
    private long timestamp;              // Momento en que se creó el pedido

    // ── Constructor ──────────────────────────────
    public Order(String orderId, List<CartItem> items,
                 double subtotal, DeliveryType deliveryType,
                 double deliveryCosto, MetodoPago metodoPago,
                 String direccion) {
        this.orderId = orderId;
        this.items = items;
        this.subtotal = subtotal;
        this.deliveryType = deliveryType;
        this.deliveryCosto = deliveryCosto;
        this.totalFinal = subtotal + deliveryCosto;
        this.metodoPago = metodoPago;
        this.direccion = direccion;
        this.timestamp = System.currentTimeMillis();
    }

    // ── Getters ──────────────────────────────────
    public String getOrderId()           { return orderId; }
    public List<CartItem> getItems()     { return items; }
    public double getSubtotal()          { return subtotal; }
    public DeliveryType getDelivery()    { return deliveryType; }
    public double getDeliveryCosto()     { return deliveryCosto; }
    public double getTotalFinal()        { return totalFinal; }
    public MetodoPago getMetodo()        { return metodoPago; }
    public String getDireccion()         { return direccion; }
    public long getTimestamp()           { return timestamp; }

    // Setter para cuando la API devuelve el orderId real
    public void setOrderId(String orderId) { this.orderId = orderId; }
}
