package com.ptithcm.movieproject.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.models.Combo;
import java.util.List;

public class ComboAdapter extends RecyclerView.Adapter<ComboAdapter.ViewHolder> {
    private final List<Combo> combos;
    private final OnComboQuantityChangeListener listener;

    public interface OnComboQuantityChangeListener {
        void onComboQuantityChanged(List<Combo> updatedCombos);
    }

    public ComboAdapter(List<Combo> combos, OnComboQuantityChangeListener listener) {
        this.combos = combos;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_combo, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Combo combo = combos.get(position);
        holder.tvName.setText(combo.getName());
        holder.tvDesc.setText(combo.getDescription());
        holder.tvPrice.setText(String.format("%,.0f VNĐ", combo.getPrice()));
        holder.tvQuantity.setText(String.valueOf(combo.quantity));

        holder.btnMinus.setOnClickListener(v -> {
            if (combo.quantity > 0) {
                combo.quantity--;
                holder.tvQuantity.setText(String.valueOf(combo.quantity));
                if (listener != null) {
                    listener.onComboQuantityChanged(combos);
                }
            }
        });

        holder.btnPlus.setOnClickListener(v -> {
            combo.quantity++;
            holder.tvQuantity.setText(String.valueOf(combo.quantity));
            if (listener != null) {
                listener.onComboQuantityChanged(combos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return combos.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDesc, tvPrice, tvQuantity;
        Button btnMinus, btnPlus;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvComboName);
            tvDesc = itemView.findViewById(R.id.tvComboDesc);
            tvPrice = itemView.findViewById(R.id.tvComboPrice);
            tvQuantity = itemView.findViewById(R.id.tvQuantity);
            btnMinus = itemView.findViewById(R.id.btnMinus);
            btnPlus = itemView.findViewById(R.id.btnPlus);
        }
    }
}
