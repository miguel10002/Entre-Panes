package com.entrepanes.myapplication.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.entrepanes.myapplication.R;
import com.entrepanes.myapplication.model.CartItem;

import java.util.List;

/**
 * ADAPTER: CartAdapter
 * Muestra los ítems del carrito en CartActivity.
 *
 * Cada fila muestra:
 *  - Imagen del producto
 *  - Nombre y descripción
 *  - Botones [−] cantidad [+]
 *  - Subtotal del ítem
 *  - Botón eliminar (papelera)
 */
public class CartAdapter extends RecyclerView.Adapter<CartAdapter.CartViewHolder> {

    private final Context context;
    private List<CartItem> items;
    private final OnCartChangeListener listener;

    // ── Interface: avisar a CartActivity los cambios ──
    public interface OnCartChangeListener {
        void onIncrease(int productId);   // presionó [+]
        void onDecrease(int productId);   // presionó [−]
        void onRemove(int productId);     // presionó papelera
    }

    public CartAdapter(Context context, List<CartItem> items,
                       OnCartChangeListener listener) {
        this.context = context;
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CartViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_cart_row, parent, false);
        return new CartViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartViewHolder holder, int position) {
        CartItem item = items.get(position);

        // ── Datos del ítem ───────────────────────
        holder.tvNombre.setText(item.getProduct().getNombre());
        holder.tvCantidad.setText(String.valueOf(item.getCantidad()));
        holder.tvSubtotal.setText(String.format("S/ %.2f", item.getSubtotal()));
        holder.tvPrecioUnit.setText(
                String.format("S/ %.2f c/u", item.getProduct().getPrecio()));

        // ── Imagen ───────────────────────────────
        // MODO LOCAL: imagen del drawable
        holder.ivProducto.setImageResource(item.getProduct().getImagenRes());

        // ── CUANDO CONECTES LA API ───────────────
        // Glide.with(context)
        //     .load(item.getProduct().getImagenUrl())
        //     .placeholder(R.drawable.img_placeholder)
        //     .into(holder.ivProducto);

        // ── Botón [+] aumentar cantidad ──────────
        holder.btnAumentar.setOnClickListener(v ->
                listener.onIncrease(item.getProduct().getId()));

        // ── Botón [−] reducir cantidad ───────────
        holder.btnReducir.setOnClickListener(v ->
                listener.onDecrease(item.getProduct().getId()));

        // ── Botón eliminar ítem completo ─────────
        holder.btnEliminar.setOnClickListener(v ->
                listener.onRemove(item.getProduct().getId()));

        // ── Deshabilitar [−] si cantidad es 1 ───
        // (el siguiente click lo elimina, no reduce a 0)
        holder.btnReducir.setAlpha(item.getCantidad() <= 1 ? 0.4f : 1.0f);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /**
     * Actualizar lista cuando cambia el carrito.
     * CartActivity llama esto después de cada operación.
     */
    public void actualizarItems(List<CartItem> nuevosItems) {
        this.items = nuevosItems;
        notifyDataSetChanged();
    }

    // ── ViewHolder ───────────────────────────────
    static class CartViewHolder extends RecyclerView.ViewHolder {
        ImageView ivProducto;
        TextView tvNombre;
        TextView tvPrecioUnit;
        TextView tvCantidad;
        TextView tvSubtotal;
        ImageButton btnAumentar;
        ImageButton btnReducir;
        ImageButton btnEliminar;

        public CartViewHolder(@NonNull View itemView) {
            super(itemView);
            ivProducto   = itemView.findViewById(R.id.iv_producto_cart);
            tvNombre     = itemView.findViewById(R.id.tv_nombre_cart);
            tvPrecioUnit = itemView.findViewById(R.id.tv_precio_unit);
            tvCantidad   = itemView.findViewById(R.id.tv_cantidad);
            tvSubtotal   = itemView.findViewById(R.id.tv_subtotal_item);
            btnAumentar  = itemView.findViewById(R.id.btn_aumentar);
            btnReducir   = itemView.findViewById(R.id.btn_reducir);
            btnEliminar  = itemView.findViewById(R.id.btn_eliminar_item);
        }
    }
}
