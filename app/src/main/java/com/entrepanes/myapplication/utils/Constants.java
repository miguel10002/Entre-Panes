package com.entrepanes.myapplication.utils;

/**
 * CONSTANTES GLOBALES — Entre Panes Delivery
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * MODO LOCAL (actual):
 *   Cambia los valores directamente aquí.
 *   El dueño puede ajustar precio de delivery,
 *   dirección del local, etc.
 *
 * CUANDO CONECTES LA API:
 *   Cambia BASE_URL por la URL real de tu servidor.
 *   Los demás valores pueden venir de la API también
 *   (endpoint de configuración).
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class Constants {

    // ════════════════════════════════════════════
    //  CONFIGURACIÓN DEL NEGOCIO
    //  El dueño edita estos valores
    // ════════════════════════════════════════════

    /** Precio del delivery en soles */
    public static final double DELIVERY_PRICE = 5.00;

    /**
     * Si el subtotal supera este monto, el delivery es GRATIS.
     * Poner 0.0 para que NUNCA sea gratis.
     * Poner 999999 para que SIEMPRE cobre.
     */
    public static final double DELIVERY_FREE_FROM = 50.00;

    /** Dirección del local para mostrar al cliente */
    public static final String LOCAL_ADDRESS = "Av. Jesús María 123, Lima";

    /** WhatsApp del negocio (con código de país) */
    public static final String WHATSAPP = "51999888777";

    /** Tiempo estimado si recoge en el local */
    public static final String TIME_PICKUP = "10–15 min";

    /** Tiempo estimado si pide delivery */
    public static final String TIME_DELIVERY = "25–40 min";

    // ════════════════════════════════════════════
    //  CONEXIÓN A LA API
    //  ↓ EDITA ESTO CUANDO TENGAS EL SERVIDOR ↓
    // ════════════════════════════════════════════

    /**
     * URL base del servidor backend.
     *
     * MODO LOCAL: no se usa (datos hardcodeados).
     *
     * CUANDO TENGAS EL SERVIDOR:
     *   Ejemplo: "https://api.entrepanes.pe/"
     *   O si es local en red: "http://192.168.1.XX:8000/"
     *
     *   Luego en ProductRepository.java descomenta
     *   la sección "CONEXIÓN API" y usa esta URL
     *   con Retrofit o Volley.
     */
    public static final String BASE_URL = "https://api.entrepanes.pe/"; // ← CAMBIAR

    /** Endpoint de productos */
    public static final String ENDPOINT_PRODUCTS = "api/products";

    /** Endpoint para crear pedidos */
    public static final String ENDPOINT_ORDERS = "api/orders";

    /** Endpoint de categorías */
    public static final String ENDPOINT_CATEGORIES = "api/categories";

    // ════════════════════════════════════════════
    //  INTENT EXTRAS
    //  Claves para pasar datos entre Activities
    // ════════════════════════════════════════════
    public static final String EXTRA_ORDER_ID      = "EXTRA_ORDER_ID";
    public static final String EXTRA_ORDER_TOTAL   = "EXTRA_ORDER_TOTAL";
    public static final String EXTRA_DELIVERY_TYPE = "EXTRA_DELIVERY_TYPE";
    public static final String EXTRA_DELIVERY_COST = "EXTRA_DELIVERY_COST";
    public static final String EXTRA_METODO_PAGO   = "EXTRA_METODO_PAGO";
    public static final String EXTRA_DIRECCION     = "EXTRA_DIRECCION";
    public static final String EXTRA_SUBTOTAL      = "EXTRA_SUBTOTAL";
    public static final String EXTRA_ITEMS_JSON    = "EXTRA_ITEMS_JSON";

    // ════════════════════════════════════════════
    //  SHARED PREFERENCES
    // ════════════════════════════════════════════
    public static final String PREFS_NAME      = "entrepanes_prefs";
    public static final String PREF_LAST_ORDER = "last_order_id";
}
