package com.ptithcm.movieproject.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.ptithcm.movieproject.response.MovieResponseDTO;

import java.util.ArrayList;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    public interface OnMovieClickListener {
        void onMovieClick(MovieResponseDTO movie);
    }

    private final List<MovieResponseDTO> movieList = new ArrayList<>();
    private final OnMovieClickListener listener;

    public MovieAdapter(OnMovieClickListener listener) {
        this.listener = listener;
    }

    public void setMovies(List<MovieResponseDTO> movies) {
        this.movieList.clear();
        if (movies != null) {
            this.movieList.addAll(movies);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Since we want dynamic fallback if layout item is omitted, we build a simple view programmatically
        // or inflate a custom card if it exists. Building simple card programmatically ensures compile-safe guarantees
        android.widget.LinearLayout container = new android.widget.LinearLayout(parent.getContext());
        container.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        container.setOrientation(android.widget.LinearLayout.HORIZONTAL);
        container.setPadding(16, 16, 16, 16);

        ImageView imageView = new ImageView(parent.getContext());
        imageView.setId(View.generateViewId());
        android.widget.LinearLayout.LayoutParams imgLp = new android.widget.LinearLayout.LayoutParams(160, 240);
        imgLp.setMargins(0, 0, 16, 0);
        imageView.setLayoutParams(imgLp);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        container.addView(imageView);

        android.widget.LinearLayout textContainer = new android.widget.LinearLayout(parent.getContext());
        textContainer.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        ));
        textContainer.setOrientation(android.widget.LinearLayout.VERTICAL);

        TextView titleView = new TextView(parent.getContext());
        titleView.setId(View.generateViewId());
        titleView.setTextSize(16);
        titleView.setTypeface(null, android.graphics.Typeface.BOLD);
        textContainer.addView(titleView);

        TextView descView = new TextView(parent.getContext());
        descView.setId(View.generateViewId());
        descView.setTextSize(14);
        descView.setMaxLines(2);
        descView.setEllipsize(android.text.TextUtils.TruncateAt.END);
        descView.setPadding(0, 8, 0, 0);
        textContainer.addView(descView);

        container.addView(textContainer);

        return new MovieViewHolder(container, imageView, titleView, descView);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        MovieResponseDTO movie = movieList.get(position);
        holder.bind(movie, listener);
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    static class MovieViewHolder extends RecyclerView.ViewHolder {
        private final ImageView posterImg;
        private final TextView titleTxt;
        private final TextView descTxt;

        public MovieViewHolder(@NonNull View itemView, ImageView posterImg, TextView titleTxt, TextView descTxt) {
            super(itemView);
            this.posterImg = posterImg;
            this.titleTxt = titleTxt;
            this.descTxt = descTxt;
        }

        public void bind(final MovieResponseDTO movie, final OnMovieClickListener listener) {
            titleTxt.setText(movie.getTitle());
            descTxt.setText(movie.getDescription());

            if (movie.getPosterUrl() != null && !movie.getPosterUrl().isEmpty()) {
                Glide.with(itemView.getContext())
                        .load(com.ptithcm.movieproject.helpers.ImageUtils.resolveImageUrl(movie.getPosterUrl()))
                        .placeholder(android.R.drawable.ic_menu_gallery)
                        .into(posterImg);
            } else {
                posterImg.setImageResource(android.R.drawable.ic_menu_gallery);
            }

            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onMovieClick(movie);
                    }
                }
            });
        }
    }
}
