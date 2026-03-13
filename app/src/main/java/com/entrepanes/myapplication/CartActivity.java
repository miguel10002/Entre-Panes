package com.entrepanes.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.entrepanes.myapplication.adapter.CartAdapter;
import com.entrepanes.myapplication.model.CartItem;
import com.entrepanes.myapplication.utils.CartManager;

import java.util.List;

/**
 * PANTALLA: Carrito de compras
 *
 * Muestra los productos agregados con controles
 * para aumentar, reducir o eliminar cada ítem.
 *
 * Opciones disponibles:
 *  - [−] / [+] por cada ítem
 *  - Papelera: eliminar ítem completo
 *  - "Vaciar carrito": eliminar todo (con confirmación)
 *  - "PROCEDER AL PAGO": ir a Checkout
 *  - Flecha atrás: volver a Home
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * MODO LOCAL: 100% en memoria con CartManager.
 * No necesita cambios cuando conectes la API.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class CartActivity extends AppCompatActivity {

    // ── Vistas ───────────────────────────────────
    private Toolbar toolbar;
    private RecyclerView rvCarrito;
    private TextView tvSubtotal;
    private TextView tvVaciarCarrito;
    private Button btnProcederPago;
    private View layoutCarritoVacio;  // Vista cuando el carrito está vacío
    private View layoutCarritoLleno; // Vista con la lista de productos

    // ── Adapter y CartManager ────────────────────
    private CartAdapter cartAdapter;
    private CartManager cartManager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);

        cartManager = CartManager.getInstance();

        inicializarVistas();
        configurarToolbar();
        configurarRecyclerView();
        configurarBotones();
        actualizarUI();
    }

    // ════════════════════════════════════════════
    //  INICIALIZACIÓN
    // ════════════════════════════════════════════

    private void inicializarVistas() {
        toolbar            = findViewById(R.id.toolbar_cart);
        rvCarrito          = findViewById(R.id.rv_carrito);
        tvSubtotal         = findViewById(R.id.tv_subtotal_cart);
        tvVaciarCarrito    = findViewById(R.id.tv_vaciar_carrito);
        btnProcederPago    = findViewById(R.id.btn_proceder_pago);
        layoutCarritoVacio = findViewById(R.id.layout_carrito_vacio);
        layoutCarritoLleno = findViewById(R.id.layout_carrito_lleno);
    }

    private void configurarToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            // Mostrar flecha de regreso a Home
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Carrito");
        }
    }

    private void configurarRecyclerView() {
        List<CartItem> items = cartManager.getItems();

        cartAdapter = new CartAdapter(this, items, new CartAdapter.OnCartChangeListener() {

            @Override
            public void onIncrease(int productId) {
                // Buscar el producto y agregar 1 unidad
                for (CartItem item : cartManager.getItems()) {
                    if (item.getProduct().getId() == productId) {
                        cartManager.addProduct(item.getProduct());
                        break;
                    }
                }
                actualizarUI();
            }

            @Override
            public void onDecrease(int productId) {
                // Quitar 1 unidad (si llega a 0 lo elimina)
                cartManager.removeOne(productId);
                actualizarUI();
            }

            @Override
            public void onRemove(int productId) {
                // Eliminar ítem completo del carrito
                cartManager.removeItem(productId);
                actualizarUI();
                Toast.makeText(CartActivity.this,
                        "Producto eliminado", Toast.LENGTH_SHORT).show();
            }
        });

        rvCarrito.setLayoutManager(new LinearLayoutManager(this));
        rvCarrito.setAdapter(cartAdapter);
    }

    private void configurarBotones() {

        // ── Botón "Vaciar carrito" ────────────────
        tvVaciarCarrito.setOnClickListener(v -> confirmarVaciarCarrito());

        // ── Botón "PROCEDER AL PAGO" ─────────────
        btnProcederPago.setOnClickListener(v -> {
            if (cartManager.isEmpty()) {
                Toast.makeText(this, "Tu carrito está vacío", Toast.LENGTH_SHORT).show();
                return;
            }
            // Ir a Checkout
            Intent intent = new Intent(CartActivity.this, CheckoutActivity.class);
            startActivity(intent);
        });
    }

    // ════════════════════════════════════════════
    //  ACTUALIZAR UI
    // ════════════════════════════════════════════

    /**
     * Refresca toda la UI del carrito.
     * Se llama después de cada cambio (agregar, quitar, vaciar).
     */
    private void actualizarUI() {
        if (cartManager.isEmpty()) {
            // ── Carrito vacío ────────────────────
            layoutCarritoVacio.setVisibility(View.VISIBLE);
            layoutCarritoLleno.setVisibility(View.GONE);
        } else {
            // ── Carrito con productos ────────────
            layoutCarritoVacio.setVisibility(View.GONE);
            layoutCarritoLleno.setVisibility(View.VISIBLE);

            // Actualizar lista
            cartAdapter.actualizarItems(cartManager.getItems());

            // Actualizar subtotal
            tvSubtotal.setText(String.format("S/ %.2f", cartManager.getTotal()));

            // Actualizar título del toolbar con cantidad
            if (getSupportActionBar() != null) {
                int count = cartManager.getCount();
                getSupportActionBar().setTitle(
                        "Carrito (" + count + ")");
            }
        }
    }

    // ════════════════════════════════════════════
    //  VACIAR CARRITO — Con diálogo de confirmación
    // ════════════════════════════════════════════

    /**
     * Muestra un AlertDialog preguntando si desea
     * vaciar todo el carrito.
     */
    private void confirmarVaciarCarrito() {
        new AlertDialog.Builder(this)
                .setTitle("Vaciar carrito")
                .setMessage("¿Quieres eliminar todos los productos del carrito?")
                .setPositiveButton("Sí, vaciar", (dialog, which) -> {
                    cartManager.clear();
                    actualizarUI();
                    Toast.makeText(this, "Carrito vaciado", Toast.LENGTH_SHORT).show();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    // ════════════════════════════════════════════
    //  NAVEGACIÓN
    // ════════════════════════════════════════════

    /**
     * Manejar click en la flecha de regreso del toolbar.
     */
    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            // Volver a Home
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
