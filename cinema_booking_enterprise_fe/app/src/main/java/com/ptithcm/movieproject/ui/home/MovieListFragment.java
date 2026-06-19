package com.ptithcm.movieproject.ui.home;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ptithcm.movieproject.adapters.MovieAdapter;
import com.ptithcm.movieproject.repositories.MovieRepository;
import com.ptithcm.movieproject.repositories.RepositoryCallback;
import com.ptithcm.movieproject.response.MovieResponseDTO;
import com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO;
import com.ptithcm.movieproject.storage.LanguageManager;

public class MovieListFragment extends Fragment {

    public interface OnMovieListActionListener {
        void onMovieSelected(Long movieId, String movieTitle, String posterUrl);
    }

    private static final String ARG_STATUS = "status";

    private String status; // "NOW_SHOWING" or "COMING_SOON"
    private MovieRepository movieRepository;
    private MovieAdapter movieAdapter;
    private OnMovieListActionListener listener;

    private ProgressBar progressBar;
    private RecyclerView recyclerView;
    private LinearLayout errorLayout;
    private TextView errorText;
    private Button retryButton;

    public static MovieListFragment newInstance(String status) {
        MovieListFragment fragment = new MovieListFragment();
        Bundle args = new Bundle();
        args.putString(ARG_STATUS, status);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        movieRepository = new MovieRepository();
        if (getArguments() != null) {
            status = getArguments().getString(ARG_STATUS);
        }
        if (getActivity() instanceof OnMovieListActionListener) {
            listener = (OnMovieListActionListener) getActivity();
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        LinearLayout mainLayout = new LinearLayout(getContext());
        mainLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        mainLayout.setBackgroundColor(Color.parseColor("#0F111E"));
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(16, 24, 16, 16);

        // Header Layout
        LinearLayout headerLayout = new LinearLayout(getContext());
        headerLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        headerLayout.setOrientation(LinearLayout.HORIZONTAL);
        headerLayout.setGravity(Gravity.CENTER_VERTICAL);
        headerLayout.setPadding(0, 0, 0, 16);

        TextView btnBack = new TextView(getContext());
        LinearLayout.LayoutParams backLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        backLp.rightMargin = 16;
        btnBack.setLayoutParams(backLp);
        btnBack.setText("←");
        btnBack.setTextSize(26);
        btnBack.setTextColor(Color.parseColor("#E11D48"));
        btnBack.setTypeface(null, Typeface.BOLD);
        btnBack.setClickable(true);
        btnBack.setFocusable(true);
        btnBack.setOnClickListener(v -> {
            if (getActivity() != null) {
                getActivity().onBackPressed();
            }
        });
        headerLayout.addView(btnBack);

        TextView titleView = new TextView(getContext());
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        titleView.setLayoutParams(titleLp);
        
        String titleText = "NOW_SHOWING".equals(status) ? 
                LanguageManager.get(getContext(), "Phim Đang Chiếu", "Now Showing") :
                LanguageManager.get(getContext(), "Phim Sắp Chiếu", "Coming Soon");
        titleView.setText(titleText);
        titleView.setTextSize(20);
        titleView.setTextColor(Color.WHITE);
        titleView.setTypeface(null, Typeface.BOLD);
        headerLayout.addView(titleView);

        mainLayout.addView(headerLayout);

        // ProgressBar
        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleLarge);
        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        progressLp.gravity = Gravity.CENTER;
        progressLp.topMargin = 100;
        progressBar.setLayoutParams(progressLp);
        mainLayout.addView(progressBar);

        // Error Layout
        errorLayout = new LinearLayout(getContext());
        errorLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        errorLayout.setOrientation(LinearLayout.VERTICAL);
        errorLayout.setGravity(Gravity.CENTER);
        errorLayout.setPadding(24, 24, 24, 24);
        errorLayout.setVisibility(View.GONE);

        errorText = new TextView(getContext());
        errorText.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        errorText.setTextColor(Color.parseColor("#A0AEC0"));
        errorText.setTextSize(15);
        errorText.setGravity(Gravity.CENTER);
        errorLayout.addView(errorText);

        retryButton = new Button(getContext());
        LinearLayout.LayoutParams retryLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        retryLp.topMargin = 16;
        retryButton.setLayoutParams(retryLp);
        retryButton.setText(LanguageManager.get(getContext(), "Thử Lại", "Retry"));
        retryButton.setTextColor(Color.WHITE);
        retryButton.setBackgroundColor(Color.parseColor("#E11D48"));
        retryButton.setOnClickListener(v -> fetchMovies());
        errorLayout.addView(retryButton);

        mainLayout.addView(errorLayout);

        // RecyclerView
        recyclerView = new RecyclerView(getContext());
        recyclerView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1.0f
        ));
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        
        movieAdapter = new MovieAdapter(false, new MovieAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(MovieResponseDTO movie) {
                if (listener != null) {
                    listener.onMovieSelected(movie.getId(), movie.getTitle(), movie.getPosterUrl());
                }
            }
        });
        recyclerView.setAdapter(movieAdapter);
        recyclerView.setVisibility(View.GONE);

        mainLayout.addView(recyclerView);

        fetchMovies();

        return mainLayout;
    }

    private void fetchMovies() {
        progressBar.setVisibility(View.VISIBLE);
        recyclerView.setVisibility(View.GONE);
        errorLayout.setVisibility(View.GONE);

        movieRepository.getMovies(status, 0, 50, new RepositoryCallback<PagedResponseMovieResponseDTO>() {
            @Override
            public void onSuccess(PagedResponseMovieResponseDTO result) {
                if (getActivity() == null) return;
                progressBar.setVisibility(View.GONE);
                
                if (result != null && result.getContent() != null && !result.getContent().isEmpty()) {
                    movieAdapter.setMovies(result.getContent());
                    recyclerView.setVisibility(View.VISIBLE);
                } else {
                    errorLayout.setVisibility(View.VISIBLE);
                    errorText.setText(LanguageManager.get(getContext(), "Không có phim nào", "No movies available"));
                    retryButton.setVisibility(View.GONE);
                }
            }

            @Override
            public void onError(String errorMessage) {
                if (getActivity() == null) return;
                progressBar.setVisibility(View.GONE);
                errorLayout.setVisibility(View.VISIBLE);
                errorText.setText(LanguageManager.get(getContext(), 
                        "Không thể kết nối đến máy chủ: " + errorMessage, 
                        "Failed to connect to server: " + errorMessage));
                retryButton.setVisibility(View.VISIBLE);
            }
        });
    }
}
