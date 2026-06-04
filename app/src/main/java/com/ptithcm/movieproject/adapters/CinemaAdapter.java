package com.ptithcm.movieproject.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.models.Cinema;
import java.util.List;

public class CinemaAdapter extends RecyclerView.Adapter<CinemaAdapter.ViewHolder> {
    private List<Cinema> cinemas;
    private OnCinemaClickListener listener;

    public interface OnCinemaClickListener {
        void onCinemaClick(Cinema cinema);
    }

    public CinemaAdapter(List<Cinema> cinemas, OnCinemaClickListener listener) {
        this.cinemas = cinemas;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_cinema, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Cinema cinema = cinemas.get(position);
        holder.tvCinemaName.setText(cinema.getName());
        holder.tvCinemaAddress.setText(cinema.getAddress());
        holder.tvCinemaPhone.setText("SĐT: " + (cinema.getPhone() != null ? cinema.getPhone() : "Chưa cập nhật"));
        holder.tvRoomCount.setText(cinema.getRoomCount() != null ? cinema.getRoomCount() + " phòng chiếu" : "");

        holder.itemView.setOnClickListener(v -> listener.onCinemaClick(cinema));
    }

    @Override
    public int getItemCount() {
        return cinemas.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCinemaName, tvCinemaAddress, tvCinemaPhone, tvRoomCount;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCinemaName = itemView.findViewById(R.id.tvCinemaName);
            tvCinemaAddress = itemView.findViewById(R.id.tvCinemaAddress);
            tvCinemaPhone = itemView.findViewById(R.id.tvCinemaPhone);
            tvRoomCount = itemView.findViewById(R.id.tvRoomCount);
        }
    }
}
