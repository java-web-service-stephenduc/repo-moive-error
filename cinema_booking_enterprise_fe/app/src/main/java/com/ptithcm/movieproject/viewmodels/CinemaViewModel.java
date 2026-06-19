package com.ptithcm.movieproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.ptithcm.movieproject.repositories.CinemaRepository;
import com.ptithcm.movieproject.repositories.RepositoryCallback;
import com.ptithcm.movieproject.response.CinemaResponse;

import java.util.List;

public class CinemaViewModel extends ViewModel {

    private final CinemaRepository cinemaRepository;

    private final MutableLiveData<List<CinemaResponse>> _cinemas = new MutableLiveData<>();
    public LiveData<List<CinemaResponse>> getCinemas() { return _cinemas; }

    private final MutableLiveData<CinemaResponse> _cinemaDetail = new MutableLiveData<>();
    public LiveData<CinemaResponse> getCinemaDetail() { return _cinemaDetail; }

    private final MutableLiveData<String> _errorState = new MutableLiveData<>();
    public LiveData<String> getErrorState() { return _errorState; }

    private final MutableLiveData<Boolean> _loadingState = new MutableLiveData<>();
    public LiveData<Boolean> getLoadingState() { return _loadingState; }

    public CinemaViewModel() {
        this.cinemaRepository = new CinemaRepository();
    }

    public void fetchAllCinemas() {
        _loadingState.setValue(true);
        cinemaRepository.getAllCinemas(new RepositoryCallback<List<CinemaResponse>>() {
            @Override
            public void onSuccess(List<CinemaResponse> result) {
                _loadingState.setValue(false);
                _cinemas.setValue(result);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void fetchCinemaById(Long id) {
        _loadingState.setValue(true);
        cinemaRepository.getCinemaById(id, new RepositoryCallback<CinemaResponse>() {
            @Override
            public void onSuccess(CinemaResponse result) {
                _loadingState.setValue(false);
                _cinemaDetail.setValue(result);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }

    public void fetchShowtimesByCinema(Long cinemaId, String date) {
        _loadingState.setValue(true);
        cinemaRepository.getShowtimesByCinema(cinemaId, date, new RepositoryCallback<List<Object>>() {
            @Override
            public void onSuccess(List<Object> result) {
                _loadingState.setValue(false);
            }

            @Override
            public void onError(String errorMessage) {
                _loadingState.setValue(false);
                _errorState.setValue(errorMessage);
            }
        });
    }
}
