package com.ptithcm.movieproject.adapters;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.models.Seat;
import java.util.List;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.ViewHolder> {
    private List<Seat> seats;
    private OnSeatSelectedListener listener;

    public interface OnSeatSelectedListener {
        void onSeatSelected(List<Seat> selectedSeats, double totalAmount);
    }

    public SeatAdapter(List<Seat> seats, OnSeatSelectedListener listener) {
        this.seats = seats;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_seat, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Seat seat = seats.get(position);

        // UI Logic based on status
        switch (seat.getStatus()) {
            case AVAILABLE:
                holder.viewSeat.setBackgroundResource(R.drawable.seat_available);
                break;
            case BOOKED:
                holder.viewSeat.setBackgroundResource(R.drawable.seat_booked);
                holder.viewSeat.setEnabled(false);
                break;
            case SELECTED:
                holder.viewSeat.setBackgroundResource(R.drawable.seat_selected);
                break;
            case MAINTENANCE:
                holder.viewSeat.setBackgroundResource(R.drawable.seat_maintenance);
                holder.viewSeat.setEnabled(false);
                break;
        }

        holder.itemView.setOnClickListener(v -> {
            if (seat.getStatus() == Seat.SeatStatus.AVAILABLE) {
                seat.setStatus(Seat.SeatStatus.SELECTED);
            } else if (seat.getStatus() == Seat.SeatStatus.SELECTED) {
                seat.setStatus(Seat.SeatStatus.AVAILABLE);
            }
            notifyItemChanged(position);
            calculateTotal();
        });
    }

    private void calculateTotal() {
        // Logic to filter selected seats and notify listener
    }

    @Override
    public int getItemCount() { return seats.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        View viewSeat;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            viewSeat = itemView.findViewById(R.id.viewSeat);
        }
    }
}
