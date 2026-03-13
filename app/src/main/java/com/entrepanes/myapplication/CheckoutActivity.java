package com.entrepanes.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.entrepanes.myapplication.model.Order;
import com.entrepanes.myapplication.utils.CartManager;
import com.entrepanes.myapplication.utils.Constants;

/**
 * PANTALLA: Checkout — Confirmar pedido
 *
 * El cliente elige:
 *  1. Tipo de entrega: Recojo en local / Envío a domicilio
 *  2. Dirección (solo si elige delivery)
 *  3. Método de pago: Efectivo / Yape-Plin / Tarjeta
 *
 * Muestra el resumen del pedido con el total final.
 * Botón "CONFIRMAR PEDIDO" → pasa a OrderConfirmActivity.
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * MODO LOCAL (actual):
 *   El pedido se crea en memoria y se pasa como
 *   extras al Intent hacia OrderConfirmActivity.
 *
 * CUANDO CONECTES LA API:
 *   Al presionar "CONFIRMAR PEDIDO", enviar el
 *   pedido al servidor con POST /api/orders.
 *   Ver sección marcada "CONEXIÓN API" abajo.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class CheckoutActivity extends AppCompatActivity {

    // ── Vistas ───────────────────────────────────
    private Toolbar toolbar;

    // Tipo de entrega
    private RadioGroup rgEntrega;
    private RadioButton rbRecojo;
    private RadioButton rbDelivery;
    private TextView tvDireccionLocal;
    private TextView tvTiempoRecojo;
    private View layoutDireccion;     // Solo visible si elige delivery
    private EditText etDireccion;

    // Método de pago
    private RadioGroup rgPago;
    private RadioButton rbEfectivo;
    private RadioButton rbYape;
    private RadioButton rbTarjeta;

    // Resumen
    private TextView tvResumenSubtotal;
    private TextView tvResumenDelivery;
    private TextView tvResumenTotal;

    // Botón confirmar
    private Button btnConfirmar;

    // ── Helpers ──────────────────────────────────
    private CartManager cartManager;

    // ── Estado actual ────────────────────────────
    private double costoDelivery = 0.0;
    private boolean esDelivery = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_checkout);

        cartManager = CartManager.getInstance();

        inicializarVistas();
        configurarToolbar();
        configurarEntrega();
        configurarPago();
        actualizarResumen();
        configurarBotonConfirmar();
    }

    // ════════════════════════════════════════════
    //  INICIALIZACIÓN
    // ════════════════════════════════════════════

    private void inicializarVistas() {
        toolbar             = findViewById(R.id.toolbar_checkout);
        rgEntrega           = findViewById(R.id.rg_entrega);
        rbRecojo            = findViewById(R.id.rb_recojo);
        rbDelivery          = findViewById(R.id.rb_delivery);
        tvDireccionLocal    = findViewById(R.id.tv_direccion_local);
        tvTiempoRecojo      = findViewById(R.id.tv_tiempo_recojo);
        layoutDireccion     = findViewById(R.id.layout_direccion);
        etDireccion         = findViewById(R.id.et_direccion);
        rgPago              = findViewById(R.id.rg_pago);
        rbEfectivo          = findViewById(R.id.rb_efectivo);
        rbYape              = findViewById(R.id.rb_yape);
        rbTarjeta           = findViewById(R.id.rb_tarjeta);
        tvResumenSubtotal   = findViewById(R.id.tv_resumen_subtotal);
        tvResumenDelivery   = findViewById(R.id.tv_resumen_delivery);
        tvResumenTotal      = findViewById(R.id.tv_resumen_total);
        btnConfirmar        = findViewById(R.id.btn_confirmar_pedido);

        // Dirección del local
        tvDireccionLocal.setText(Constants.LOCAL_ADDRESS);

        // Recojo seleccionado por defecto
        rbRecojo.setChecked(true);
        layoutDireccion.setVisibility(View.GONE);
    }

    private void configurarToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Confirmar pedido");
        }
    }

    // ════════════════════════════════════════════
    //  CONFIGURAR TIPO DE ENTREGA
    // ════════════════════════════════════════════

    private void configurarEntrega() {
        rgEntrega.setOnCheckedChangeListener((group, checkedId) -> {

            if (checkedId == R.id.rb_recojo) {
                // ── Recojo en local ──────────────
                esDelivery = false;
                costoDelivery = 0.0;

                // Ocultar campo de dirección
                layoutDireccion.setVisibility(View.GONE);

                // Mostrar info del local
                tvDireccionLocal.setVisibility(View.VISIBLE);
                tvTiempoRecojo.setVisibility(View.VISIBLE);
                tvTiempoRecojo.setText(Constants.TIME_PICKUP);

            } else if (checkedId == R.id.rb_delivery) {
                // ── Envío a domicilio ────────────
                esDelivery = true;
                costoDelivery = cartManager.calcularDelivery();

                // Mostrar campo de dirección
                layoutDireccion.setVisibility(View.VISIBLE);

                // Actualizar info de tiempo
                tvTiempoRecojo.setText(Constants.TIME_DELIVERY);
                tvDireccionLocal.setVisibility(View.GONE);
            }

            // Actualizar resumen de precios
            actualizarResumen();
        });
    }

    // ════════════════════════════════════════════
    //  CONFIGURAR MÉTODO DE PAGO
    // ════════════════════════════════════════════

    private void configurarPago() {
        // Efectivo seleccionado por defecto
        rbEfectivo.setChecked(true);

        // ── CUANDO CONECTES LA API ───────────────
        // Si el sistema tiene pagos online (Yape, tarjeta),
        // aquí manejarías la lógica de pago digital.
        // Por ahora todos son confirmación manual.
        rgPago.setOnCheckedChangeListener((group, checkedId) -> {
            // Puedes agregar lógica específica por método de pago
            // Por ejemplo: mostrar QR de Yape si selecciona Yape
        });
    }

    // ════════════════════════════════════════════
    //  RESUMEN DEL PEDIDO
    // ════════════════════════════════════════════

    /**
     * Actualiza los textos del resumen de precios.
     * Se llama cada vez que cambia el tipo de entrega.
     */
    private void actualizarResumen() {
        double subtotal = cartManager.getTotal();
        double total = subtotal + costoDelivery;

        tvResumenSubtotal.setText(String.format("S/ %.2f", subtotal));

        if (costoDelivery == 0.0 && esDelivery) {
            tvResumenDelivery.setText("GRATIS");
        } else if (costoDelivery == 0.0) {
            tvResumenDelivery.setText("GRATIS");
        } else {
            tvResumenDelivery.setText(String.format("S/ %.2f", costoDelivery));
        }

        tvResumenTotal.setText(String.format("S/ %.2f", total));
    }

    // ════════════════════════════════════════════
    //  CONFIRMAR PEDIDO
    // ════════════════════════════════════════════

    private void configurarBotonConfirmar() {
        btnConfirmar.setOnClickListener(v -> {

            // ── Validar dirección si es delivery ──
            if (esDelivery) {
                String direccion = etDireccion.getText().toString().trim();
                if (direccion.isEmpty()) {
                    etDireccion.setError("Ingresa tu dirección de entrega");
                    etDireccion.requestFocus();
                    return;
                }
            }

            // ── Obtener método de pago seleccionado ──
            Order.MetodoPago metodoPago = obtenerMetodoPago();

            // ── Obtener tipo de entrega ───────────
            Order.DeliveryType deliveryType = esDelivery
                    ? Order.DeliveryType.ENVIO_CASA
                    : Order.DeliveryType.RECOJO_LOCAL;

            // ── Dirección (null si es recojo) ─────
            String direccion = esDelivery
                    ? etDireccion.getText().toString().trim()
                    : null;

            // ── Crear ID del pedido local ─────────
            // MODO LOCAL: usamos timestamp como ID
            // CUANDO CONECTES LA API: el servidor devolverá el ID real
            String orderId = "EP-" + System.currentTimeMillis() % 10000;

            // ════════════════════════════════════
            //  MODO LOCAL — Pasar datos al Intent
            //  El pedido se "confirma" localmente.
            // ════════════════════════════════════
            Intent intent = new Intent(CheckoutActivity.this, OrderConfirmActivity.class);
            intent.putExtra(Constants.EXTRA_ORDER_ID, orderId);
            intent.putExtra(Constants.EXTRA_SUBTOTAL, cartManager.getTotal());
            intent.putExtra(Constants.EXTRA_DELIVERY_COST, costoDelivery);
            intent.putExtra(Constants.EXTRA_DELIVERY_TYPE, deliveryType.name());
            intent.putExtra(Constants.EXTRA_METODO_PAGO, metodoPago.name());
            intent.putExtra(Constants.EXTRA_DIRECCION, direccion);
            startActivity(intent);

            // ════════════════════════════════════
            //  CUANDO CONECTES LA API:
            //  En lugar del Intent directo, primero
            //  envías el pedido al servidor:
            //
            //  btnConfirmar.setEnabled(false); // evitar doble click
            //  mostrarLoading(true);
            //
            //  Order order = new Order(orderId, cartManager.getItems(),
            //      cartManager.getTotal(), deliveryType,
            //      costoDelivery, metodoPago, direccion);
            //
            //  OrderRepository.getInstance().createOrder(order,
            //      new OrderRepository.OrderCallback() {
            //          @Override
            //          public void onSuccess(String orderIdServidor) {
            //              // El servidor confirmó el pedido
            //              cartManager.clear();
            //              Intent intent = new Intent(...OrderConfirmActivity);
            //              intent.putExtra(EXTRA_ORDER_ID, orderIdServidor);
            //              startActivity(intent);
            //          }
            //          @Override
            //          public void onError(String error) {
            //              btnConfirmar.setEnabled(true);
            //              mostrarLoading(false);
            //              Toast.makeText(ctx, "Error: " + error, LENGTH_LONG).show();
            //          }
            //      }
            //  );
            // ════════════════════════════════════
        });
    }

    /**
     * Obtiene el método de pago según el RadioButton seleccionado.
     */
    private Order.MetodoPago obtenerMetodoPago() {
        int selectedId = rgPago.getCheckedRadioButtonId();
        if (selectedId == R.id.rb_yape) {
            return Order.MetodoPago.YAPE_PLIN;
        } else if (selectedId == R.id.rb_tarjeta) {
            return Order.MetodoPago.TARJETA;
        }
        return Order.MetodoPago.EFECTIVO; // Default
    }

    // ── Flecha atrás del toolbar ─────────────────
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
