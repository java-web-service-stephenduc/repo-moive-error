package com.ptithcm.movieproject.ui.cinema;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.ptithcm.movieproject.adapters.CinemaAdapter;
import com.ptithcm.movieproject.response.CinemaResponse;
import com.ptithcm.movieproject.viewmodels.CinemaViewModel;

import com.ptithcm.movieproject.storage.LanguageManager;

import java.util.List;

public class CinemaListFragment extends Fragment {

    public interface OnCinemaListActionListener {
        void onCinemaSelected(CinemaResponse cinema);
    }

    private OnCinemaListActionListener callback;
    private CinemaAdapter cinemaAdapter;
    private ProgressBar progressBar;
    private CinemaViewModel cinemaViewModel;
    private RecyclerView recyclerView;
    private LinearLayout errorLayout;
    private TextView errorTextView;

    public CinemaListFragment() {}

    public void setOnCinemaListActionListener(OnCinemaListActionListener listener) {
        this.callback = listener;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnCinemaListActionListener) {
            callback = (OnCinemaListActionListener) context;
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
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(32, 32, 32, 32);

        TextView titleTextView = new TextView(getContext());
        titleTextView.setText(LanguageManager.get(getContext(), "Danh Sách Rạp Chiếu Phim", "List of Cinema Theaters"));
        titleTextView.setTextSize(24);
        titleTextView.setTypeface(null, android.graphics.Typeface.BOLD);
        titleTextView.setPadding(0, 0, 0, 16);
        mainLayout.addView(titleTextView);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleLarge);
        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        progressLp.gravity = Gravity.CENTER;
        progressBar.setLayoutParams(progressLp);
        mainLayout.addView(progressBar);

        recyclerView = new RecyclerView(getContext());
        recyclerView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                0, 1.0f
        ));
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        cinemaAdapter = new CinemaAdapter(new CinemaAdapter.OnCinemaClickListener() {
            @Override
            public void onCinemaClick(CinemaResponse cinema) {
                if (callback != null) {
                    callback.onCinemaSelected(cinema);
                }
            }
        });
        recyclerView.setAdapter(cinemaAdapter);
        mainLayout.addView(recyclerView);

        // Programmatic Error Layout
        errorLayout = new LinearLayout(getContext());
        errorLayout.setOrientation(LinearLayout.VERTICAL);
        errorLayout.setGravity(Gravity.CENTER);
        errorLayout.setPadding(32, 32, 32, 32);
        LinearLayout.LayoutParams errorLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        errorLp.gravity = Gravity.CENTER;
        errorLayout.setLayoutParams(errorLp);
        errorLayout.setVisibility(View.GONE);

        errorTextView = new TextView(getContext());
        errorTextView.setGravity(Gravity.CENTER);
        errorTextView.setTextColor(Color.parseColor("#A0AEC0"));
        errorTextView.setTextSize(15);
        errorLayout.addView(errorTextView);

        Button retryBtn = new Button(getContext());
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        btnLp.topMargin = 24;
        retryBtn.setLayoutParams(btnLp);
        retryBtn.setText(LanguageManager.get(getContext(), "Thử Lại", "Retry"));
        retryBtn.setTextColor(Color.WHITE);
        retryBtn.setBackgroundColor(Color.parseColor("#E11D48"));
        retryBtn.setOnClickListener(v -> {
            errorLayout.setVisibility(View.GONE);
            progressBar.setVisibility(View.VISIBLE);
            recyclerView.setVisibility(View.GONE);
            cinemaViewModel.fetchAllCinemas();
        });
        errorLayout.addView(retryBtn);

        mainLayout.addView(errorLayout);

        return mainLayout;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        cinemaViewModel = new CinemaViewModel();

        cinemaViewModel.getCinemas().observe(getViewLifecycleOwner(), cinemas -> {
            if (cinemas != null && !cinemas.isEmpty()) {
                cinemaAdapter.setCinemas(cinemas);
                recyclerView.setVisibility(View.VISIBLE);
                errorLayout.setVisibility(View.GONE);
            } else {
                recyclerView.setVisibility(View.GONE);
                errorLayout.setVisibility(View.VISIBLE);
                errorTextView.setText(LanguageManager.get(getContext(), "Không có rạp chiếu phim nào", "No cinemas available"));
            }
        });

        cinemaViewModel.getLoadingState().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
                if (isLoading) {
                    recyclerView.setVisibility(View.GONE);
                    errorLayout.setVisibility(View.GONE);
                }
            }
        });

        cinemaViewModel.getErrorState().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                progressBar.setVisibility(View.GONE);
                recyclerView.setVisibility(View.GONE);
                errorLayout.setVisibility(View.VISIBLE);
                errorTextView.setText(LanguageManager.get(getContext(), 
                    "Không thể kết nối đến máy chủ: " + error, 
                    "Failed to connect to server: " + error));
            }
        });

        cinemaViewModel.fetchAllCinemas();
    }
}
