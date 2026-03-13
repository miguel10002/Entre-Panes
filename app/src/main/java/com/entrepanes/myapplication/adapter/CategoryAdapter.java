package com.entrepanes.myapplication.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.entrepanes.myapplication.R;

import java.util.List;

/**
 * ADAPTER: CategoryAdapter
 * Muestra los chips de categoría en scroll horizontal
 * en la parte superior de HomeActivity.
 *
 * Chips: [Todos] [Sánguches] [Tacos] [Enchiladas] [Papas] [Bebidas]
 *
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 * USO EN HomeActivity:
 *
 *   CategoryAdapter catAdapter = new CategoryAdapter(
 *       context, categorias, categoria -> {
 *           productAdapter.filtrarPorCategoria(categoria);
 *       });
 *   rvCategorias.setAdapter(catAdapter);
 * ━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━
 */
public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    private final Context context;
    private final List<String> categorias;
    private final OnCategoryClickListener listener;
    private int selectedPosition = 0; // "Todos" seleccionado por defecto

    // ── Interface callback ───────────────────────
    public interface OnCategoryClickListener {
        void onCategoryClick(String categoria);
    }

    // ── Constructor ──────────────────────────────
    public CategoryAdapter(Context context, List<String> categorias,
                           OnCategoryClickListener listener) {
        this.context = context;
        this.categorias = categorias;
        this.listener = listener;
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        String categoria = categorias.get(position);
        holder.tvCategoria.setText(categoria);

        // ── Estado seleccionado / normal ─────────
        boolean seleccionado = (position == selectedPosition);
        holder.tvCategoria.setSelected(seleccionado);

        // Color del texto: negro si seleccionado (sobre amber), gris si no
        if (seleccionado) {
            holder.tvCategoria.setTextColor(
                    context.getResources().getColor(R.color.text_on_amber, null));
        } else {
            holder.tvCategoria.setTextColor(
                    context.getResources().getColor(R.color.text_secondary, null));
        }

        // ── Click en chip ────────────────────────
        holder.tvCategoria.setOnClickListener(v -> {
            int anteriorPos = selectedPosition;
            selectedPosition = holder.getAdapterPosition();

            // Actualizar chip anterior y nuevo
            notifyItemChanged(anteriorPos);
            notifyItemChanged(selectedPosition);

            // Avisar a HomeActivity
            listener.onCategoryClick(categoria);
        });
    }

    @Override
    public int getItemCount() {
        return categorias.size();
    }

    // ── ViewHolder ───────────────────────────────
    static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvCategoria;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategoria = itemView.findViewById(R.id.tv_categoria_chip);
        }
    }
}
