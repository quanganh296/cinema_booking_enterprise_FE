package com.ptithcm.movieproject.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.models.ShowtimeDTO;
import java.util.List;

public class ShowtimeAdapter extends RecyclerView.Adapter<ShowtimeAdapter.ViewHolder> {
    private List<ShowtimeDTO> showtimes;
    private OnBookClickListener listener;
    private boolean isMovieView; // True if displaying showtimes in MovieDetail, False if in CinemaDetail

    public interface OnBookClickListener {
        void onBookClick(ShowtimeDTO showtime);
    }

    public ShowtimeAdapter(List<ShowtimeDTO> showtimes, boolean isMovieView, OnBookClickListener listener) {
        this.showtimes = showtimes;
        this.isMovieView = isMovieView;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_showtime, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShowtimeDTO showtime = showtimes.get(position);
        
        if (isMovieView) {
            holder.tvMovieOrCinema.setText(showtime.cinemaName != null ? showtime.cinemaName : "Rạp chiếu");
            holder.tvRoomInfo.setText("Phòng: " + (showtime.roomName != null ? showtime.roomName : "") + " (" + (showtime.roomType != null ? showtime.roomType : "") + ")");
        } else {
            holder.tvMovieOrCinema.setText(showtime.movieTitle != null ? showtime.movieTitle : "Tên phim");
            holder.tvRoomInfo.setText("Phòng chiếu: " + (showtime.roomName != null ? showtime.roomName : "") + " (" + (showtime.roomType != null ? showtime.roomType : "") + ")");
        }

        String startTimeStr = formatTime(showtime.startTime);
        String endTimeStr = formatTime(showtime.endTime);
        holder.tvTimeSlot.setText(startTimeStr + " - " + endTimeStr);
        holder.tvPriceInfo.setText("Giá vé cơ bản: " + (int) showtime.basePrice + " VNĐ");

        holder.btnBook.setOnClickListener(v -> listener.onBookClick(showtime));
    }

    @Override
    public int getItemCount() {
        return showtimes.size();
    }

    private String formatTime(String isoTime) {
        if (isoTime == null || isoTime.length() < 16) return "";
        try {
            return isoTime.substring(11, 16);
        } catch (Exception e) {
            return isoTime;
        }
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvMovieOrCinema, tvTimeSlot, tvRoomInfo, tvPriceInfo;
        Button btnBook;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvMovieOrCinema = itemView.findViewById(R.id.tvMovieOrCinema);
            tvTimeSlot = itemView.findViewById(R.id.tvTimeSlot);
            tvRoomInfo = itemView.findViewById(R.id.tvRoomInfo);
            tvPriceInfo = itemView.findViewById(R.id.tvPriceInfo);
            btnBook = itemView.findViewById(R.id.btnBookShowtime);
        }
    }
}
