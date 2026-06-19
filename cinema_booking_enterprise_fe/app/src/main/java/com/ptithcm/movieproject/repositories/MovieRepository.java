package com.ptithcm.movieproject.repositories;

import com.ptithcm.movieproject.api.ApiClient;
import com.ptithcm.movieproject.api.MovieBookingApi;
import com.ptithcm.movieproject.response.ApiResponse;
import com.ptithcm.movieproject.response.MovieResponseDTO;
import com.ptithcm.movieproject.response.PagedResponseMovieResponseDTO;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MovieRepository {

    private MovieBookingApi getApi() {
        return ApiClient.getInstance().getApi();
    }

    public void getMovies(String status, Integer page, Integer size, RepositoryCallback<PagedResponseMovieResponseDTO> callback) {
        getApi().getMovies(status, page, size).enqueue(new Callback<ApiResponse<PagedResponseMovieResponseDTO>>() {
            @Override
            public void onResponse(Call<ApiResponse<PagedResponseMovieResponseDTO>> call, Response<ApiResponse<PagedResponseMovieResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<PagedResponseMovieResponseDTO> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Không thể lấy danh sách phim (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PagedResponseMovieResponseDTO>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void getMovieById(Long id, RepositoryCallback<MovieResponseDTO> callback) {
        getApi().getMovieById(id).enqueue(new Callback<ApiResponse<MovieResponseDTO>>() {
            @Override
            public void onResponse(Call<ApiResponse<MovieResponseDTO>> call, Response<ApiResponse<MovieResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<MovieResponseDTO> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Không thể tải thông tin phim (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<MovieResponseDTO>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void searchMovies(String keyword, Integer genreId, String country, Integer year, Integer page, Integer size, RepositoryCallback<PagedResponseMovieResponseDTO> callback) {
        getApi().searchMovies(keyword, genreId, country, year, page, size).enqueue(new Callback<ApiResponse<PagedResponseMovieResponseDTO>>() {
            @Override
            public void onResponse(Call<ApiResponse<PagedResponseMovieResponseDTO>> call, Response<ApiResponse<PagedResponseMovieResponseDTO>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<PagedResponseMovieResponseDTO> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Tìm kiếm không thành công (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<PagedResponseMovieResponseDTO>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }

    public void getShowtimesByMovie(Long movieId, String date, RepositoryCallback<List<com.ptithcm.movieproject.response.ShowtimeByMovieResponse>> callback) {
        getApi().getShowtimesByMovie(movieId, date).enqueue(new Callback<ApiResponse<List<com.ptithcm.movieproject.response.ShowtimeByMovieResponse>>>() {
            @Override
            public void onResponse(Call<ApiResponse<List<com.ptithcm.movieproject.response.ShowtimeByMovieResponse>>> call, Response<ApiResponse<List<com.ptithcm.movieproject.response.ShowtimeByMovieResponse>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ApiResponse<List<com.ptithcm.movieproject.response.ShowtimeByMovieResponse>> body = response.body();
                    if (body.isSuccess()) {
                        callback.onSuccess(body.getData());
                    } else {
                        callback.onError(body.getMessage());
                    }
                } else {
                    callback.onError("Không thể tải lịch chiếu phim (" + response.code() + ")");
                }
            }

            @Override
            public void onFailure(Call<ApiResponse<List<com.ptithcm.movieproject.response.ShowtimeByMovieResponse>>> call, Throwable t) {
                callback.onError(t.getLocalizedMessage());
            }
        });
    }
}
