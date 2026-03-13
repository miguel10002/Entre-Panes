package com.entrepanes.myapplication.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.entrepanes.myapplication.R;
import com.entrepanes.myapplication.model.Product;

import java.util.ArrayList;
import java.util.List;

/**
 * ADAPTER: ProductAdapter
 * Muestra la cuadrícula de productos en HomeActivity.
 *
 * Cada tarjeta muestra:
 *  - Imagen del producto
 *  - Nombre
 *  - Precio en soles
 *  - Botón "+ Agregar"
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * USO EN HomeActivity:
 *
 *   ProductAdapter adapter = new ProductAdapter(context, lista,
 *       product -> {
 *           CartManager.getInstance().addProduct(product);
 *           actualizarBadge();
 *       });
 *   recyclerView.setAdapter(adapter);
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    // ── Datos y contexto ─────────────────────────
    private final Context context;
    private List<Product> productos;
    private List<Product> productosFiltrados; // Para filtro por categoría
    private final OnAddToCartListener listener;

    // ── Interface de callback ────────────────────
    /**
     * Listener que avisa a HomeActivity cuando
     * el usuario presiona "+ Agregar".
     */
    public interface OnAddToCartListener {
        void onAddToCart(Product product);
    }

    // ── Constructor ──────────────────────────────
    public ProductAdapter(Context context, List<Product> productos,
                          OnAddToCartListener listener) {
        this.context = context;
        this.productos = productos;
        this.productosFiltrados = new ArrayList<>(productos);
        this.listener = listener;
    }

    // ════════════════════════════════════════════
    //  RECYCLERVIEW OBLIGATORIOS
    // ════════════════════════════════════════════

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflar la tarjeta de producto
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_product_card, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productosFiltrados.get(position);

        // ── Llenar datos en la tarjeta ───────────
        holder.tvNombre.setText(product.getNombre());
        holder.tvPrecio.setText(String.format("S/ %.2f", product.getPrecio()));
        holder.tvCategoria.setText(product.getCategoria());
        holder.tvDescripcion.setText(product.getDescripcion());

        // ── Imagen del producto ──────────────────
        // MODO LOCAL: imagen del drawable
        holder.ivProducto.setImageResource(product.getImagenRes());

        // ── CUANDO CONECTES LA API ───────────────
        // Si la API devuelve URL de imagen, usa Glide:
        //
        // Glide.with(context)
        //     .load(product.getImagenUrl())  // URL del servidor
        //     .placeholder(R.drawable.img_placeholder)
        //     .error(R.drawable.img_placeholder)
        //     .into(holder.ivProducto);

        // ── Disponibilidad ───────────────────────
        if (product.isDisponible()) {
            holder.btnAgregar.setEnabled(true);
            holder.btnAgregar.setText("+ Agregar");
            holder.btnAgregar.setAlpha(1.0f);
        } else {
            holder.btnAgregar.setEnabled(false);
            holder.btnAgregar.setText("Agotado");
            holder.btnAgregar.setAlpha(0.4f);
        }

        // ── Click en botón agregar ───────────────
        holder.btnAgregar.setOnClickListener(v -> {
            if (product.isDisponible()) {
                listener.onAddToCart(product);
            }
        });
    }

    @Override
    public int getItemCount() {
        return productosFiltrados.size();
    }

    // ════════════════════════════════════════════
    //  FILTRO POR CATEGORÍA
    //  Llamado desde HomeActivity cuando el usuario
    //  toca un chip de categoría.
    // ════════════════════════════════════════════

    /**
     * Filtra la lista por categoría.
     *
     * @param categoria "Todos" muestra todo,
     *                  cualquier otro valor filtra.
     */
    public void filtrarPorCategoria(String categoria) {
        productosFiltrados.clear();

        if (categoria.equals("Todos")) {
            // Mostrar todos
            productosFiltrados.addAll(productos);
        } else {
            // Filtrar por categoría seleccionada
            for (Product p : productos) {
                if (p.getCategoria().equals(categoria)) {
                    productosFiltrados.add(p);
                }
            }
        }

        notifyDataSetChanged();
    }

    /**
     * Actualizar lista completa (cuando llegan datos de la API).
     *
     * @param nuevosProductos Lista actualizada desde servidor
     */
    public void actualizarProductos(List<Product> nuevosProductos) {
        this.productos = nuevosProductos;
        this.productosFiltrados = new ArrayList<>(nuevosProductos);
        notifyDataSetChanged();
    }

    // ════════════════════════════════════════════
    //  VIEWHOLDER — referencias a las vistas
    // ════════════════════════════════════════════

    static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProducto;    // Imagen del producto
        TextView tvNombre;       // Nombre del producto
        TextView tvPrecio;       // Precio en amber
        TextView tvCategoria;    // Badge de categoría
        TextView tvDescripcion;  // Descripción corta
        Button btnAgregar;       // Botón "+ Agregar"

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProducto   = itemView.findViewById(R.id.iv_producto);
            tvNombre     = itemView.findViewById(R.id.tv_nombre);
            tvPrecio     = itemView.findViewById(R.id.tv_precio);
            tvCategoria  = itemView.findViewById(R.id.tv_categoria);
            tvDescripcion= itemView.findViewById(R.id.tv_descripcion);
            btnAgregar   = itemView.findViewById(R.id.btn_agregar);
        }
    }
}
