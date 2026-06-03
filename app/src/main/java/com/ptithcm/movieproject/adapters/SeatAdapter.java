package com.ptithcm.movieproject.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.models.Seat;
import java.util.ArrayList;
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

        // Hiển thị số ghế thực tế lên UI (A1, A2...)
        holder.viewSeat.setText(seat.getSeatNumber());

        // UI Logic based on status
        switch (seat.getStatus()) {
            case AVAILABLE:
                holder.viewSeat.setBackgroundResource(R.drawable.seat_available);
                holder.viewSeat.setEnabled(true);
                break;
            case BOOKED:
                holder.viewSeat.setBackgroundResource(R.drawable.seat_booked);
                holder.viewSeat.setEnabled(false);
                break;
            case SELECTED:
                holder.viewSeat.setBackgroundResource(R.drawable.seat_selected);
                holder.viewSeat.setEnabled(true);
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

    // Hoàn thiện hàm tính tổng tiền dựa vào các ghế có trạng thái SELECTED
    private void calculateTotal() {
        List<Seat> selectedSeats = new ArrayList<>();
        double totalAmount = 0;
        for (Seat s : seats) {
            if (s.getStatus() == Seat.SeatStatus.SELECTED) {
                selectedSeats.add(s);
                totalAmount += s.getPrice();
            }
        }
        if (listener != null) {
            listener.onSeatSelected(selectedSeats, totalAmount);
        }
    }

    @Override
    public int getItemCount() { return seats.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView viewSeat; // Sửa thành TextView
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            viewSeat = (TextView) itemView.findViewById(R.id.viewSeat);
        }
    }
}