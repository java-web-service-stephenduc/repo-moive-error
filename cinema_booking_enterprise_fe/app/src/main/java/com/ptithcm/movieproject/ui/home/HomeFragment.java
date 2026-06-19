package com.ptithcm.movieproject.ui.home;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.ptithcm.movieproject.adapters.MovieAdapter;
import com.ptithcm.movieproject.databinding.FragmentHomeBinding;
import com.ptithcm.movieproject.response.MovieResponseDTO;
import com.ptithcm.movieproject.response.UserResponse;
import com.ptithcm.movieproject.storage.SharedPrefManager;
import com.ptithcm.movieproject.storage.LanguageManager;
import com.ptithcm.movieproject.viewmodels.MovieViewModel;

public class HomeFragment extends Fragment {

    public interface OnHomeActionListener {
        void onMovieSelected(Long movieId, String movieTitle, String posterUrl);
        void onViewAllMovies(String status);
    }

    private OnHomeActionListener callback;
    private MovieViewModel movieViewModel;
    private MovieAdapter nowShowingAdapter;
    private MovieAdapter comingSoonAdapter;
    private FragmentHomeBinding binding;

    public HomeFragment() {}

    public void setOnHomeActionListener(OnHomeActionListener listener) {
        this.callback = listener;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnHomeActionListener) {
            callback = (OnHomeActionListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        movieViewModel = new androidx.lifecycle.ViewModelProvider(requireActivity()).get(MovieViewModel.class);

        // 1. Set welcome text based on username
        updateWelcomeText();
        
        binding.tvNowShowing.setText(LanguageManager.get(getContext(), "Phim Đang Chiếu", "Now Showing"));
        binding.tvComingSoon.setText(LanguageManager.get(getContext(), "Phim Sắp Chiếu", "Coming Soon"));
        
        binding.btnViewAllNowShowing.setText(LanguageManager.get(getContext(), "Xem tất cả", "See all"));
        binding.btnViewAllComingSoon.setText(LanguageManager.get(getContext(), "Xem tất cả", "See all"));
        
        binding.btnViewAllNowShowing.setOnClickListener(v -> {
            if (callback != null) {
                callback.onViewAllMovies("NOW_SHOWING");
            }
        });
        binding.btnViewAllComingSoon.setOnClickListener(v -> {
            if (callback != null) {
                callback.onViewAllMovies("COMING_SOON");
            }
        });

        // 2. Setup adapters with horizontal scrolling
        nowShowingAdapter = new MovieAdapter(true, new MovieAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(MovieResponseDTO movie) {
                if (callback != null) {
                    callback.onMovieSelected(movie.getId(), movie.getTitle(), movie.getPosterUrl());
                }
            }
        });
        
        binding.rvNowShowing.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvNowShowing.setAdapter(nowShowingAdapter);

        comingSoonAdapter = new MovieAdapter(true, new MovieAdapter.OnMovieClickListener() {
            @Override
            public void onMovieClick(MovieResponseDTO movie) {
                if (callback != null) {
                    callback.onMovieSelected(movie.getId(), movie.getTitle(), movie.getPosterUrl());
                }
            }
        });
        
        binding.rvComingSoon.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        binding.rvComingSoon.setAdapter(comingSoonAdapter);

        // 3. Observe LiveData
        movieViewModel.getNowShowingList().observe(getViewLifecycleOwner(), pagedResponse -> {
            if (pagedResponse != null && pagedResponse.getContent() != null) {
                nowShowingAdapter.setMovies(pagedResponse.getContent());
            }
            checkDataState();
        });

        movieViewModel.getComingSoonList().observe(getViewLifecycleOwner(), pagedResponse -> {
            if (pagedResponse != null && pagedResponse.getContent() != null) {
                comingSoonAdapter.setMovies(pagedResponse.getContent());
            }
            checkDataState();
        });

        movieViewModel.getLoadingState().observe(getViewLifecycleOwner(), isLoading -> {
            if (isLoading != null) {
                if (isLoading) {
                    if (nowShowingAdapter.getItemCount() == 0 && comingSoonAdapter.getItemCount() == 0) {
                        binding.progressBar.setVisibility(View.VISIBLE);
                        binding.layoutError.setVisibility(View.GONE);
                        binding.layoutContent.setVisibility(View.GONE);
                    }
                } else {
                    binding.progressBar.setVisibility(View.GONE);
                    checkDataState();
                }
            }
        });

        movieViewModel.getErrorState().observe(getViewLifecycleOwner(), errorMsg -> {
            if (errorMsg != null && !errorMsg.isEmpty()) {
                binding.progressBar.setVisibility(View.GONE);
                binding.layoutContent.setVisibility(View.GONE);
                binding.layoutError.setVisibility(View.VISIBLE);
                binding.tvError.setText(LanguageManager.get(getContext(), 
                    "Không thể kết nối đến máy chủ: " + errorMsg, 
                    "Failed to connect to server: " + errorMsg));
            }
        });

        binding.btnRetry.setText(LanguageManager.get(getContext(), "Thử Lại", "Retry"));
        binding.btnRetry.setOnClickListener(v -> startFetchingMovies());

        // 4. Fetch movies from backend
        startFetchingMovies();
    }

    private void startFetchingMovies() {
        if (Boolean.TRUE.equals(movieViewModel.getLoadingState().getValue())) {
            return;
        }
        if (movieViewModel.getNowShowingList().getValue() != null || movieViewModel.getComingSoonList().getValue() != null) {
            checkDataState();
            return;
        }
        binding.progressBar.setVisibility(View.VISIBLE);
        binding.layoutContent.setVisibility(View.GONE);
        binding.layoutError.setVisibility(View.GONE);
        
        movieViewModel.fetchNowShowingMovies(0, 20);
        movieViewModel.fetchComingSoonMovies(0, 20);
    }

    private void checkDataState() {
        if (binding == null) return;
        boolean hasNowShowing = (nowShowingAdapter.getItemCount() > 0);
        boolean hasComingSoon = (comingSoonAdapter.getItemCount() > 0);
        Boolean isLoading = movieViewModel.getLoadingState().getValue();
        String error = movieViewModel.getErrorState().getValue();

        if (isLoading != null && isLoading) {
            return;
        }

        if (hasNowShowing || hasComingSoon) {
            binding.layoutContent.setVisibility(View.VISIBLE);
            binding.layoutError.setVisibility(View.GONE);
        } else {
            binding.layoutContent.setVisibility(View.GONE);
            binding.layoutError.setVisibility(View.VISIBLE);
            if (error != null && !error.isEmpty()) {
                binding.tvError.setText(LanguageManager.get(getContext(), 
                    "Không thể kết nối đến máy chủ: " + error, 
                    "Failed to connect to server: " + error));
            } else {
                binding.tvError.setText(LanguageManager.get(getContext(), 
                    "Không có dữ liệu phim", 
                    "No movies available"));
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        updateWelcomeText();
    }

    private void updateWelcomeText() {
        if (binding == null || getContext() == null) return;
        SharedPrefManager prefManager = SharedPrefManager.getInstance(requireContext());
        if (prefManager.isLoggedIn()) {
            UserResponse user = prefManager.getUser();
            if (user != null && user.getFullName() != null) {
                binding.tvWelcome.setText(LanguageManager.get(getContext(), "Xin chào, ", "Welcome, ") + user.getFullName());
            } else {
                binding.tvWelcome.setText(LanguageManager.get(getContext(), "Xin chào, CinePasser", "Welcome, CinePasser"));
            }
        } else {
            binding.tvWelcome.setText(LanguageManager.get(getContext(), "Xin chào, Guest", "Welcome, Guest"));
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
