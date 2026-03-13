package com.entrepanes.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.entrepanes.myapplication.adapter.CategoryAdapter;
import com.entrepanes.myapplication.adapter.ProductAdapter;
import com.entrepanes.myapplication.model.Product;
import com.entrepanes.myapplication.utils.CartManager;
import com.entrepanes.myapplication.utils.ProductRepository;

import java.util.List;

/**
 * PANTALLA: Home — Catálogo de productos
 *
 * Muestra:
 *  - Toolbar con logo + badge del carrito
 *  - Chips de categorías (scroll horizontal)
 *  - Grid de productos (2 columnas)
 *  - Botón flotante "Ver carrito · S/ XX"
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * MODO LOCAL (actual):
 *   Los productos vienen de ProductRepository
 *   que devuelve datos hardcodeados al instante.
 *
 * CUANDO CONECTES LA API:
 *   ProductRepository.getProducts() hará la
 *   llamada HTTP. El callback ya está preparado.
 *   Mostrar un ProgressBar mientras carga.
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class HomeActivity extends AppCompatActivity {

    // ── Vistas ───────────────────────────────────
    private Toolbar toolbar;
    private RecyclerView rvProductos;
    private RecyclerView rvCategorias;
    private View btnVerCarrito;       // Botón flotante inferior
    private TextView tvCarritoCantidad;
    private TextView tvCarritoTotal;
    private TextView tvBadgeToolbar;  // Badge número en toolbar
    private View layoutEmptyState;    // Vista cuando no hay productos
    private View progressLoading;     // ProgressBar de carga

    // ── Adapters ─────────────────────────────────
    private ProductAdapter productAdapter;
    private CategoryAdapter categoryAdapter;

    // ── Helpers ──────────────────────────────────
    private CartManager cartManager;
    private ProductRepository productRepository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // ── Inicializar helpers ──────────────────
        cartManager = CartManager.getInstance();
        productRepository = ProductRepository.getInstance();

        // ── Enlazar vistas ───────────────────────
        inicializarVistas();

        // ── Configurar toolbar ───────────────────
        configurarToolbar();

        // ── Cargar datos ─────────────────────────
        cargarCategorias();
        cargarProductos();

        // ── Botón ver carrito ────────────────────
        btnVerCarrito.setOnClickListener(v -> irAlCarrito());

        // ── Estado inicial del botón carrito ────
        actualizarBotonCarrito();
    }

    /**
     * onResume: se llama al volver de CartActivity.
     * Actualiza el badge y botón por si cambió el carrito.
     */
    @Override
    protected void onResume() {
        super.onResume();
        actualizarBotonCarrito();
    }

    // ════════════════════════════════════════════
    //  INICIALIZACIÓN
    // ════════════════════════════════════════════

    private void inicializarVistas() {
        toolbar           = findViewById(R.id.toolbar_home);
        rvProductos       = findViewById(R.id.rv_productos);
        rvCategorias      = findViewById(R.id.rv_categorias);
        btnVerCarrito     = findViewById(R.id.btn_ver_carrito);
        tvCarritoCantidad = findViewById(R.id.tv_carrito_cantidad);
        tvCarritoTotal    = findViewById(R.id.tv_carrito_total);
        tvBadgeToolbar    = findViewById(R.id.tv_badge_carrito);
        layoutEmptyState  = findViewById(R.id.layout_empty);
        progressLoading   = findViewById(R.id.progress_loading);
    }

    private void configurarToolbar() {
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Entre Panes");
        }
    }

    // ════════════════════════════════════════════
    //  CARGA DE DATOS
    // ════════════════════════════════════════════

    /**
     * Carga las categorías para los chips horizontales.
     * MODO LOCAL: instantáneo desde ProductRepository.
     */
    private void cargarCategorias() {
        List<String> categorias = productRepository.getCategorias();

        categoryAdapter = new CategoryAdapter(this, categorias, categoria -> {
            // Cuando el usuario toca un chip → filtrar productos
            productAdapter.filtrarPorCategoria(categoria);
        });

        rvCategorias.setLayoutManager(
                new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        rvCategorias.setAdapter(categoryAdapter);
    }

    /**
     * Carga los productos del catálogo.
     *
     * MODO LOCAL: llama al repositorio que devuelve
     * datos hardcodeados inmediatamente.
     *
     * CUANDO CONECTES LA API:
     * Muestra el progressBar mientras espera respuesta.
     * El callback onSuccess/onError ya está preparado.
     */
    private void cargarProductos() {
        // Mostrar loading (en local es instantáneo, pero
        // queda preparado para cuando sea API)
        mostrarLoading(true);

        productRepository.getProducts(new ProductRepository.ProductCallback() {

            @Override
            public void onSuccess(List<Product> productos) {
                // Ocultar loading
                mostrarLoading(false);

                if (productos.isEmpty()) {
                    // No hay productos → mostrar estado vacío
                    mostrarEmptyState(true);
                    return;
                }

                mostrarEmptyState(false);

                // ── Configurar RecyclerView grid 2 columnas ──
                productAdapter = new ProductAdapter(
                        HomeActivity.this,
                        productos,
                        product -> {
                            // Agregar al carrito
                            cartManager.addProduct(product);

                            // Feedback visual
                            Toast.makeText(HomeActivity.this,
                                    product.getNombre() + " agregado ✓",
                                    Toast.LENGTH_SHORT).show();

                            // Actualizar badge y botón
                            actualizarBotonCarrito();
                        }
                );

                rvProductos.setLayoutManager(new GridLayoutManager(HomeActivity.this, 2));
                rvProductos.setAdapter(productAdapter);
            }

            @Override
            public void onError(String error) {
                // Error cargando productos
                mostrarLoading(false);
                mostrarEmptyState(true);
                Toast.makeText(HomeActivity.this,
                        "Error cargando productos: " + error,
                        Toast.LENGTH_LONG).show();

                // ── CUANDO CONECTES LA API ────────────
                // Si falla la API, podrías mostrar
                // los datos locales como fallback:
                // List<Product> locales = productRepository.getProductosLocalesFallback();
                // onSuccess(locales);
            }
        });
    }

    // ════════════════════════════════════════════
    //  ACTUALIZAR UI DEL CARRITO
    // ════════════════════════════════════════════

    /**
     * Actualiza el botón flotante y el badge del toolbar
     * con la cantidad y total actuales del carrito.
     */
    private void actualizarBotonCarrito() {
        int cantidad = cartManager.getCount();
        double total = cartManager.getTotal();

        if (cantidad == 0) {
            // Carrito vacío → ocultar botón flotante
            btnVerCarrito.setVisibility(View.GONE);
            tvBadgeToolbar.setVisibility(View.GONE);
        } else {
            // Carrito con items → mostrar botón con info
            btnVerCarrito.setVisibility(View.VISIBLE);
            tvBadgeToolbar.setVisibility(View.VISIBLE);

            // Texto del botón flotante
            tvCarritoCantidad.setText(
                    cantidad == 1 ? "1 producto" : cantidad + " productos");
            tvCarritoTotal.setText(String.format("S/ %.2f", total));

            // Badge en toolbar
            tvBadgeToolbar.setText(String.valueOf(cantidad));
        }
    }

    // ════════════════════════════════════════════
    //  NAVEGACIÓN
    // ════════════════════════════════════════════

    /**
     * Ir al carrito.
     * Solo si el carrito tiene productos.
     */
    private void irAlCarrito() {
        if (cartManager.isEmpty()) {
            Toast.makeText(this, "Tu carrito está vacío", Toast.LENGTH_SHORT).show();
            return;
        }
        Intent intent = new Intent(this, CartActivity.class);
        startActivity(intent);
    }

    // ════════════════════════════════════════════
    //  ESTADOS DE LA UI
    // ════════════════════════════════════════════

    private void mostrarLoading(boolean mostrar) {
        if (progressLoading != null) {
            progressLoading.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        }
        if (rvProductos != null) {
            rvProductos.setVisibility(mostrar ? View.GONE : View.VISIBLE);
        }
    }

    private void mostrarEmptyState(boolean mostrar) {
        if (layoutEmptyState != null) {
            layoutEmptyState.setVisibility(mostrar ? View.VISIBLE : View.GONE);
        }
        if (rvProductos != null) {
            rvProductos.setVisibility(mostrar ? View.GONE : View.VISIBLE);
        }
    }
}
