package com.entrepanes.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.ScaleAnimation;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.entrepanes.myapplication.model.CartItem;
import com.entrepanes.myapplication.model.Order;
import com.entrepanes.myapplication.utils.CartManager;
import com.entrepanes.myapplication.utils.Constants;

import java.util.List;

/**
 * PANTALLA: Confirmación del pedido ✅
 *
 * Muestra al cliente:
 *  - Animación del check verde
 *  - Número de pedido
 *  - Resumen de productos pedidos
 *  - Tipo de entrega y tiempo estimado
 *  - Total final
 *  - Botón "VOLVER AL INICIO"
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * MODO LOCAL: Recibe datos del Intent desde
 * CheckoutActivity y los muestra directamente.
 * Vacía el carrito al llegar aquí.
 *
 * CUANDO CONECTES LA API:
 * Los datos ya vienen confirmados del servidor.
 * Solo muestra lo que el servidor devolvió.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class OrderConfirmActivity extends AppCompatActivity {

    // ── Vistas ───────────────────────────────────
    private View ivCheckCircle;          // Círculo verde animado
    private TextView tvOrderId;          // Número de pedido
    private TextView tvOrderTitle;       // "¡Pedido confirmado!"
    private TextView tvOrderSub;         // Subtítulo
    private LinearLayout layoutItems;    // Lista dinámica de productos
    private TextView tvTipoEntrega;      // Recojo o Delivery
    private TextView tvDireccionConfirm; // Dirección si es delivery
    private TextView tvTiempoEstimado;   // Tiempo estimado
    private TextView tvMetodoPago;       // Método de pago
    private TextView tvTotalFinal;       // Total en amber
    private Button btnVolverInicio;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_confirm);

        inicializarVistas();

        // ── Recibir datos del pedido ─────────────
        Intent intent = getIntent();
        String orderId       = intent.getStringExtra(Constants.EXTRA_ORDER_ID);
        double subtotal      = intent.getDoubleExtra(Constants.EXTRA_SUBTOTAL, 0.0);
        double deliveryCosto = intent.getDoubleExtra(Constants.EXTRA_DELIVERY_COST, 0.0);
        String deliveryType  = intent.getStringExtra(Constants.EXTRA_DELIVERY_TYPE);
        String metodoPago    = intent.getStringExtra(Constants.EXTRA_METODO_PAGO);
        String direccion     = intent.getStringExtra(Constants.EXTRA_DIRECCION);

        double totalFinal = subtotal + deliveryCosto;

        // ── Obtener ítems ANTES de vaciar el carrito ──
        List<CartItem> items = CartManager.getInstance().getItems();

        // ── Vaciar el carrito al confirmar ───────
        // El pedido fue confirmado, el carrito debe quedar limpio
        CartManager.getInstance().clear();

        // ── Mostrar datos del pedido ─────────────
        mostrarDatosPedido(orderId, items, subtotal,
                deliveryCosto, totalFinal, deliveryType,
                metodoPago, direccion);

        // ── Animación del check verde ────────────
        animarCheckVerde();

        // ── Botón volver al inicio ───────────────
        btnVolverInicio.setOnClickListener(v -> volverAInicio());
    }

    // ════════════════════════════════════════════
    //  INICIALIZACIÓN
    // ════════════════════════════════════════════

    private void inicializarVistas() {
        ivCheckCircle      = findViewById(R.id.iv_check_circle);
        tvOrderId          = findViewById(R.id.tv_order_id);
        tvOrderTitle       = findViewById(R.id.tv_order_title);
        tvOrderSub         = findViewById(R.id.tv_order_sub);
        layoutItems        = findViewById(R.id.layout_items_confirm);
        tvTipoEntrega      = findViewById(R.id.tv_tipo_entrega_confirm);
        tvDireccionConfirm = findViewById(R.id.tv_direccion_confirm);
        tvTiempoEstimado   = findViewById(R.id.tv_tiempo_estimado);
        tvMetodoPago       = findViewById(R.id.tv_metodo_pago_confirm);
        tvTotalFinal       = findViewById(R.id.tv_total_final_confirm);
        btnVolverInicio    = findViewById(R.id.btn_volver_inicio);
    }

    // ════════════════════════════════════════════
    //  MOSTRAR DATOS DEL PEDIDO
    // ════════════════════════════════════════════

    private void mostrarDatosPedido(String orderId, List<CartItem> items,
                                     double subtotal, double deliveryCosto,
                                     double totalFinal, String deliveryType,
                                     String metodoPago, String direccion) {
        // ── Número de pedido ─────────────────────
        tvOrderId.setText("Pedido " + orderId);

        // ── Lista de productos ───────────────────
        // Crear un TextView por cada producto pedido
        layoutItems.removeAllViews();
        for (CartItem item : items) {
            TextView tvItem = new TextView(this);
            tvItem.setText(String.format("• %s  x%d  S/ %.2f",
                    item.getProduct().getNombre(),
                    item.getCantidad(),
                    item.getSubtotal()));
            tvItem.setTextColor(getResources().getColor(R.color.text_secondary, null));
            tvItem.setTextSize(14);
            tvItem.setPadding(0, 4, 0, 4);
            layoutItems.addView(tvItem);
        }

        // ── Tipo de entrega ──────────────────────
        boolean esDelivery = "ENVIO_CASA".equals(deliveryType);
        if (esDelivery) {
            tvTipoEntrega.setText("🛵 Envío a domicilio");
            tvTiempoEstimado.setText("Tiempo estimado: " + Constants.TIME_DELIVERY);

            // Mostrar dirección de entrega
            if (tvDireccionConfirm != null && direccion != null) {
                tvDireccionConfirm.setVisibility(View.VISIBLE);
                tvDireccionConfirm.setText("📍 " + direccion);
            }
        } else {
            tvTipoEntrega.setText("🏪 Recojo en local");
            tvTiempoEstimado.setText("Tiempo estimado: " + Constants.TIME_PICKUP);

            // Mostrar dirección del local
            if (tvDireccionConfirm != null) {
                tvDireccionConfirm.setVisibility(View.VISIBLE);
                tvDireccionConfirm.setText("📍 " + Constants.LOCAL_ADDRESS);
            }
        }

        // ── Método de pago ───────────────────────
        String pagoLabel;
        switch (metodoPago != null ? metodoPago : "") {
            case "YAPE_PLIN": pagoLabel = "📱 Yape / Plin"; break;
            case "TARJETA":   pagoLabel = "💳 Tarjeta";     break;
            default:          pagoLabel = "💵 Efectivo al recibir";
        }
        tvMetodoPago.setText(pagoLabel);

        // ── Total final ──────────────────────────
        tvTotalFinal.setText(String.format("S/ %.2f", totalFinal));
    }

    // ════════════════════════════════════════════
    //  ANIMACIÓN CHECK VERDE
    // ════════════════════════════════════════════

    /**
     * El círculo verde aparece con un efecto de
     * "pop" (escala 0 → 1.1 → 1.0).
     */
    private void animarCheckVerde() {
        ScaleAnimation scale = new ScaleAnimation(
                0f, 1.1f,   // escala X: 0 → 1.1
                0f, 1.1f,   // escala Y: 0 → 1.1
                Animation.RELATIVE_TO_SELF, 0.5f,  // pivote X centro
                Animation.RELATIVE_TO_SELF, 0.5f   // pivote Y centro
        );
        scale.setDuration(400);
        scale.setFillAfter(true);

        scale.setAnimationListener(new Animation.AnimationListener() {
            @Override public void onAnimationStart(Animation a) {}
            @Override public void onAnimationRepeat(Animation a) {}

            @Override
            public void onAnimationEnd(Animation animation) {
                // Pequeño rebote final: reduce a tamaño normal
                ScaleAnimation bounce = new ScaleAnimation(
                        1.1f, 1.0f, 1.1f, 1.0f,
                        Animation.RELATIVE_TO_SELF, 0.5f,
                        Animation.RELATIVE_TO_SELF, 0.5f
                );
                bounce.setDuration(150);
                bounce.setFillAfter(true);
                ivCheckCircle.startAnimation(bounce);
            }
        });

        ivCheckCircle.startAnimation(scale);
    }

    // ════════════════════════════════════════════
    //  NAVEGACIÓN
    // ════════════════════════════════════════════

    /**
     * Volver al Home limpiando todo el backstack.
     * El cliente no puede volver al checkout con "atrás".
     */
    private void volverAInicio() {
        Intent intent = new Intent(OrderConfirmActivity.this, HomeActivity.class);
        // Limpiar el backstack: Home es la nueva raíz
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        startActivity(intent);
        finish();
    }

    /**
     * Bloquear el botón físico de "atrás".
     * No tiene sentido volver al checkout después de confirmar.
     */
    @Override
    public void onBackPressed() {
        volverAInicio();
    }
}
