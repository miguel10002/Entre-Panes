package com.entrepanes.myapplication.utils;

import com.entrepanes.myapplication.R;
import com.entrepanes.myapplication.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * REPOSITORIO DE PRODUCTOS
 *
 * Este es el punto central de datos de la app.
 * Aquí decides si los productos vienen de datos
 * locales (ahora) o de la API (después).
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * MODO LOCAL (actual — funciona sin internet):
 *   Los productos están hardcodeados abajo.
 *   Para agregar un producto nuevo, simplemente
 *   añade una línea en getProductosLocales().
 *
 * CUANDO CONECTES LA API:
 *   1. Descomenta la sección "CONEXIÓN API" abajo
 *   2. Comenta la sección "DATOS LOCALES"
 *   3. El resto de la app NO cambia nada
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class ProductRepository {

    // ── Instancia única ──────────────────────────
    private static ProductRepository instance;

    private ProductRepository() {}

    public static ProductRepository getInstance() {
        if (instance == null) {
            instance = new ProductRepository();
        }
        return instance;
    }

    // ════════════════════════════════════════════
    //  MÉTODO PRINCIPAL — getProducts()
    //
    //  HomeActivity llama a este método.
    //  Cambia el modo aquí cuando tengas la API.
    // ════════════════════════════════════════════

    /**
     * Obtener lista de productos.
     *
     * MODO LOCAL: devuelve datos hardcodeados.
     * MODO API:   hace llamada al servidor.
     *
     * Callback: interfaz para manejar la respuesta
     * (necesario para cuando la API sea asíncrona).
     */
    public void getProducts(ProductCallback callback) {

        // ════════════════════════════════════════
        //  ✅ MODO LOCAL — DATOS HARDCODEADOS
        //  Funciona sin internet, sin servidor.
        //  Descomenta "MODO API" cuando esté listo.
        // ════════════════════════════════════════
        List<Product> productos = getProductosLocales();
        callback.onSuccess(productos);

        // ════════════════════════════════════════
        //  🔌 MODO API — DESCOMENTAR CUANDO TENGAS SERVIDOR
        //  Requiere: Retrofit o Volley en build.gradle.kts
        //
        //  Retrofit retrofit = new Retrofit.Builder()
        //      .baseUrl(Constants.BASE_URL)
        //      .addConverterFactory(GsonConverterFactory.create())
        //      .build();
        //
        //  ApiService apiService = retrofit.create(ApiService.class);
        //  Call<List<Product>> call = apiService.getProducts();
        //  call.enqueue(new Callback<List<Product>>() {
        //      @Override
        //      public void onResponse(Call<List<Product>> call,
        //                             Response<List<Product>> response) {
        //          if (response.isSuccessful() && response.body() != null) {
        //              callback.onSuccess(response.body());
        //          } else {
        //              callback.onError("Error del servidor: " + response.code());
        //          }
        //      }
        //      @Override
        //      public void onFailure(Call<List<Product>> call, Throwable t) {
        //          callback.onError("Sin conexión: " + t.getMessage());
        //      }
        //  });
        // ════════════════════════════════════════
    }

    /**
     * Obtener categorías únicas de los productos.
     * Se usa para los chips horizontales en Home.
     */
    public List<String> getCategorias() {
        List<String> cats = new ArrayList<>();
        cats.add("Todos"); // Primera opción siempre

        // ════════════════════════════════════════
        //  MODO LOCAL: extraer categorías de la lista local
        // ════════════════════════════════════════
        List<Product> todos = getProductosLocales();
        for (Product p : todos) {
            if (!cats.contains(p.getCategoria())) {
                cats.add(p.getCategoria());
            }
        }

        // ════════════════════════════════════════
        //  MODO API: pedir al endpoint de categorías
        //  GET Constants.BASE_URL + Constants.ENDPOINT_CATEGORIES
        // ════════════════════════════════════════

        return cats;
    }

    // ════════════════════════════════════════════
    //  DATOS LOCALES — MENÚ DE ENTRE PANES
    //
    //  Para agregar producto nuevo:
    //  new Product(id, nombre, categoria, precio,
    //              descripcion, R.drawable.IMAGEN, disponible)
    //
    //  Para la imagen: agrega el archivo en res/drawable/
    //  con el nombre img_nombre.png o .jpg
    // ════════════════════════════════════════════
    private List<Product> getProductosLocales() {
        List<Product> lista = new ArrayList<>();

        // ─── SÁNGUCHES ───────────────────────────
        lista.add(new Product(
                1,
                "Sánguche de Pollo",
                "Sánguches",
                27.00,
                "Pechuga de pollo a la plancha, lechuga, tomate y mayonesa",
                R.drawable.img_placeholder, // ← reemplaza con tu imagen
                true
        ));

        lista.add(new Product(
                2,
                "Sánguche de Carne",
                "Sánguches",
                32.00,
                "Carne molida jugosa, lechuga, tomate y ketchup",
                R.drawable.img_placeholder,
                true
        ));

        lista.add(new Product(
                3,
                "Sánguche Mixto",
                "Sánguches",
                35.00,
                "Pollo + carne con queso fundido. El favorito de la casa",
                R.drawable.img_placeholder,
                true
        ));

        // ─── TACOS ───────────────────────────────
        lista.add(new Product(
                4,
                "Taco de Pollo",
                "Tacos",
                28.00,
                "Tortilla de trigo, pollo, cebolla morada y crema de ají",
                R.drawable.img_placeholder,
                true
        ));

        lista.add(new Product(
                5,
                "Taco de Carne",
                "Tacos",
                30.00,
                "Tortilla de trigo, carne, cebolla morada y crema de ají",
                R.drawable.img_placeholder,
                true
        ));

        // ─── ENCHILADAS ──────────────────────────
        lista.add(new Product(
                6,
                "Enchilada de Pollo",
                "Enchiladas",
                30.00,
                "Tortilla enrollada con pollo, queso fundido y crema de ají",
                R.drawable.img_placeholder,
                true
        ));

        // ─── PAPAS ───────────────────────────────
        lista.add(new Product(
                7,
                "Salchipapa Personal",
                "Papas",
                18.00,
                "Papas fritas crocantes con salchicha. Porción individual",
                R.drawable.img_placeholder,
                true
        ));

        lista.add(new Product(
                8,
                "Salchipapa Familiar",
                "Papas",
                32.00,
                "Papas fritas crocantes con salchicha. Porción para compartir",
                R.drawable.img_placeholder,
                true
        ));

        // ─── COMBOS ──────────────────────────────
        lista.add(new Product(
                9,
                "Combo Pollo + Bebida",
                "Combos",
                32.00,
                "Sánguche de pollo + Inca Kola 500ml. ¡El combo perfecto!",
                R.drawable.img_placeholder,
                true
        ));

        // ─── BEBIDAS ─────────────────────────────
        lista.add(new Product(
                10,
                "Inca Kola 500ml",
                "Bebidas",
                4.00,
                "La bebida de sabor nacional",
                R.drawable.img_placeholder,
                true
        ));

        lista.add(new Product(
                11,
                "Coca Cola 500ml",
                "Bebidas",
                4.00,
                "Refrescante y burbujeante",
                R.drawable.img_placeholder,
                true
        ));

        return lista;
    }

    // ════════════════════════════════════════════
    //  INTERFACE CALLBACK
    //  Maneja respuesta tanto local como de API
    // ════════════════════════════════════════════

    /**
     * Callback para recibir productos.
     * onSuccess: lista de productos lista para mostrar
     * onError:   mensaje de error (sin conexión, etc.)
     */
    public interface ProductCallback {
        void onSuccess(List<Product> productos);
        void onError(String error);
    }
}
