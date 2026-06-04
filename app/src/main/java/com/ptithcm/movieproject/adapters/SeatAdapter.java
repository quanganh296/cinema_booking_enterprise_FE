package com.ptithcm.movieproject.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.response.ShowtimeSeatResponse;
import java.util.ArrayList;
import java.util.List;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.ViewHolder> {
    private List<ShowtimeSeatResponse> seats;
    private OnSeatSelectedListener listener;

    public interface OnSeatSelectedListener {
        void onSeatSelected(List<ShowtimeSeatResponse> selectedSeats, double totalAmount);
    }

    public SeatAdapter(List<ShowtimeSeatResponse> seats, OnSeatSelectedListener listener) {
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
        ShowtimeSeatResponse seat = seats.get(position);

        // Hiển thị số ghế thực tế lên UI (A1, A2...)
        holder.viewSeat.setText(seat.seatName != null ? seat.seatName : String.valueOf(seat.seatId));

        // UI Logic based on status
        if ("AVAILABLE".equalsIgnoreCase(seat.status)) {
            if (seat.isSelected) {
                holder.viewSeat.setBackgroundResource(R.drawable.seat_selected);
            } else {
                holder.viewSeat.setBackgroundResource(R.drawable.seat_available);
            }
            holder.viewSeat.setEnabled(true);
        } else {
            // BOOKED, HOLD, UNAVAILABLE
            holder.viewSeat.setBackgroundResource(R.drawable.seat_booked);
            holder.viewSeat.setEnabled(false);
        }

        holder.itemView.setOnClickListener(v -> {
            if ("AVAILABLE".equalsIgnoreCase(seat.status)) {
                seat.isSelected = !seat.isSelected;
                notifyItemChanged(position);
                calculateTotal();
            }
        });
    }

    private void calculateTotal() {
        List<ShowtimeSeatResponse> selectedSeats = new ArrayList<>();
        double totalAmount = 0;
        for (ShowtimeSeatResponse s : seats) {
            if (s.isSelected) {
                selectedSeats.add(s);
                totalAmount += s.price;
            }
        }
        if (listener != null) {
            listener.onSeatSelected(selectedSeats, totalAmount);
        }
    }

    @Override
    public int getItemCount() { return seats.size(); }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView viewSeat;
        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            viewSeat = (TextView) itemView.findViewById(R.id.viewSeat);
        }
    }
}