package com.ptithcm.movieproject.adapters;

import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.response.MovieResponseDTO;

import java.util.ArrayList;
import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    public interface OnMovieClickListener {
        void onMovieClick(MovieResponseDTO movie);
    }

    private final List<MovieResponseDTO> movieList = new ArrayList<>();
    private final OnMovieClickListener listener;
    private boolean isHorizontal = false;

    public MovieAdapter(OnMovieClickListener listener) {
        this.listener = listener;
    }

    public MovieAdapter(boolean isHorizontal, OnMovieClickListener listener) {
        this.isHorizontal = isHorizontal;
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
        float density = parent.getContext().getResources().getDisplayMetrics().density;
        
        if (isHorizontal) {
            // Horizontal card item layout
            android.widget.LinearLayout container = new android.widget.LinearLayout(parent.getContext());
            android.widget.LinearLayout.LayoutParams containerLp = new android.widget.LinearLayout.LayoutParams(
                    (int) (130 * density),
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            containerLp.setMargins((int) (8 * density), 0, (int) (8 * density), 0);
            container.setLayoutParams(containerLp);
            container.setOrientation(android.widget.LinearLayout.VERTICAL);
            container.setGravity(android.view.Gravity.CENTER_HORIZONTAL);

            ImageView imageView = new ImageView(parent.getContext());
            imageView.setId(View.generateViewId());
            android.widget.LinearLayout.LayoutParams imgLp = new android.widget.LinearLayout.LayoutParams(
                    (int) (114 * density),
                    (int) (166 * density)
            );
            imageView.setLayoutParams(imgLp);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            
            GradientDrawable posterShape = new GradientDrawable();
            posterShape.setShape(GradientDrawable.RECTANGLE);
            posterShape.setCornerRadius(8 * density);
            imageView.setBackground(posterShape);
            imageView.setClipToOutline(true);
            
            container.addView(imageView);

            TextView titleView = new TextView(parent.getContext());
            titleView.setId(View.generateViewId());
            android.widget.LinearLayout.LayoutParams titleLp = new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            titleLp.setMargins(0, (int) (6 * density), 0, 0);
            titleView.setLayoutParams(titleLp);
            titleView.setTextSize(13);
            titleView.setTextColor(Color.WHITE);
            titleView.setTypeface(null, android.graphics.Typeface.BOLD);
            titleView.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
            titleView.setEllipsize(android.text.TextUtils.TruncateAt.END);
            titleView.setMaxLines(2);
            container.addView(titleView);

            TextView descView = new TextView(parent.getContext());
            descView.setId(View.generateViewId());
            android.widget.LinearLayout.LayoutParams descLp = new android.widget.LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            descLp.setMargins(0, (int) (2 * density), 0, 0);
            descView.setLayoutParams(descLp);
            descView.setTextSize(11);
            descView.setTextColor(Color.parseColor("#A0AEC0"));
            descView.setGravity(android.view.Gravity.CENTER_HORIZONTAL);
            descView.setEllipsize(android.text.TextUtils.TruncateAt.END);
            descView.setMaxLines(1);
            container.addView(descView);

            return new MovieViewHolder(container, imageView, titleView, descView);
        } else {
            // Vertical card item layout (horizontal orientation row)
            android.widget.LinearLayout container = new android.widget.LinearLayout(parent.getContext());
            container.setLayoutParams(new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            container.setOrientation(android.widget.LinearLayout.HORIZONTAL);
            container.setPadding((int) (16 * density), (int) (16 * density), (int) (16 * density), (int) (16 * density));

            ImageView imageView = new ImageView(parent.getContext());
            imageView.setId(View.generateViewId());
            android.widget.LinearLayout.LayoutParams imgLp = new android.widget.LinearLayout.LayoutParams(
                    (int) (100 * density),
                    (int) (150 * density)
            );
            imgLp.setMargins(0, 0, (int) (16 * density), 0);
            imageView.setLayoutParams(imgLp);
            imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
            
            GradientDrawable posterShape = new GradientDrawable();
            posterShape.setShape(GradientDrawable.RECTANGLE);
            posterShape.setCornerRadius(8 * density);
            imageView.setBackground(posterShape);
            imageView.setClipToOutline(true);
            
            container.addView(imageView);

            android.widget.LinearLayout textContainer = new android.widget.LinearLayout(parent.getContext());
            textContainer.setLayoutParams(new android.widget.LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
            ));
            textContainer.setOrientation(android.widget.LinearLayout.VERTICAL);

            TextView titleView = new TextView(parent.getContext());
            titleView.setId(View.generateViewId());
            titleView.setTextSize(16);
            titleView.setTextColor(Color.WHITE);
            titleView.setTypeface(null, android.graphics.Typeface.BOLD);
            textContainer.addView(titleView);

            TextView descView = new TextView(parent.getContext());
            descView.setId(View.generateViewId());
            descView.setTextSize(14);
            descView.setTextColor(Color.parseColor("#A0AEC0"));
            descView.setMaxLines(2);
            descView.setEllipsize(android.text.TextUtils.TruncateAt.END);
            descView.setPadding(0, (int) (8 * density), 0, 0);
            textContainer.addView(descView);

            container.addView(textContainer);

            return new MovieViewHolder(container, imageView, titleView, descView);
        }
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
                GlideUrl glideUrl = new GlideUrl(movie.getPosterUrl(), new LazyHeaders.Builder()
                        .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                        .build());
                Glide.with(itemView.getContext())
                        .load(glideUrl)
                        .placeholder(R.drawable.ic_ticket)
                        .into(posterImg);
            } else {
                posterImg.setImageResource(R.drawable.ic_ticket);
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
