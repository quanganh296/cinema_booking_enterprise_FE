package com.ptithcm.movieproject.adapters;

import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.ptithcm.movieproject.response.CinemaResponse;

import java.util.ArrayList;
import java.util.List;

public class CinemaAdapter extends RecyclerView.Adapter<CinemaAdapter.CinemaViewHolder> {

    public interface OnCinemaClickListener {
        void onCinemaClick(CinemaResponse cinema);
    }

    private final List<CinemaResponse> cinemaList = new ArrayList<>();
    private final OnCinemaClickListener listener;

    public CinemaAdapter(OnCinemaClickListener listener) {
        this.listener = listener;
    }

    public void setCinemas(List<CinemaResponse> cinemas) {
        this.cinemaList.clear();
        if (cinemas != null) {
            this.cinemaList.addAll(cinemas);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CinemaViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        android.widget.LinearLayout container = new android.widget.LinearLayout(parent.getContext());
        container.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        container.setOrientation(android.widget.LinearLayout.VERTICAL);
        container.setPadding(24, 24, 24, 24);

        TextView nameView = new TextView(parent.getContext());
        nameView.setId(View.generateViewId());
        nameView.setTextSize(16);
        nameView.setTypeface(null, android.graphics.Typeface.BOLD);
        container.addView(nameView);

        TextView addressView = new TextView(parent.getContext());
        addressView.setId(View.generateViewId());
        addressView.setTextSize(13);
        addressView.setPadding(0, 4, 0, 0);
        container.addView(addressView);

        return new CinemaViewHolder(container, nameView, addressView);
    }

    @Override
    public void onBindViewHolder(@NonNull CinemaViewHolder holder, int position) {
        CinemaResponse cinema = cinemaList.get(position);
        holder.bind(cinema, listener);
    }

    @Override
    public int getItemCount() {
        return cinemaList.size();
    }

    static class CinemaViewHolder extends RecyclerView.ViewHolder {
        private final TextView nameTxt;
        private final TextView addressTxt;

        public CinemaViewHolder(@NonNull View itemView, TextView nameTxt, TextView addressTxt) {
            super(itemView);
            this.nameTxt = nameTxt;
            this.addressTxt = addressTxt;
        }

        public void bind(final CinemaResponse cinema, final OnCinemaClickListener listener) {
            nameTxt.setText(cinema.getName());
            addressTxt.setText(cinema.getAddress());

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onCinemaClick(cinema);
                    }
                }
            });
        }
    }
}
