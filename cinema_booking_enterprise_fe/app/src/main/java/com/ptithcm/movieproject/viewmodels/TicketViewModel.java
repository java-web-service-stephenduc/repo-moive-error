package com.ptithcm.movieproject.viewmodels;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.ArrayList;
import java.util.List;

public class TicketViewModel extends ViewModel {

    private final MutableLiveData<List<TicketItem>> _tickets = new MutableLiveData<>();
    public LiveData<List<TicketItem>> getTickets() { return _tickets; }

    private final MutableLiveData<Integer> _currentPage = new MutableLiveData<>(0);
    public LiveData<Integer> getCurrentPage() { return _currentPage; }

    private final MutableLiveData<String> _errorState = new MutableLiveData<>();
    public LiveData<String> getErrorState() { return _errorState; }

    private final MutableLiveData<Boolean> _loadingState = new MutableLiveData<>();
    public LiveData<Boolean> getLoadingState() { return _loadingState; }

    private List<TicketItem> allTickets;

    public TicketViewModel() {
        this.allTickets = new ArrayList<>();
    }

    public void setTickets(List<TicketItem> tickets) {
        this.allTickets.clear();
        if (tickets != null) {
            this.allTickets.addAll(tickets);
        }
        _currentPage.setValue(0);
        _tickets.setValue(getTicketsForCurrentPage(0, 10));
    }

    public void loadTickets() {
        _loadingState.setValue(true);
        _currentPage.setValue(0);
        _tickets.setValue(getTicketsForCurrentPage(0, 10));
        _loadingState.setValue(false);
    }

    public void refreshTickets() {
        loadTickets();
    }

    public int getTicketCount() {
        return allTickets.size();
    }

    public List<TicketItem> getTicketsForCurrentPage(int page, int pageSize) {
        int start = page * pageSize;
        int end = Math.min(start + pageSize, allTickets.size());
        if (start >= allTickets.size()) {
            return new ArrayList<>();
        }
        return new ArrayList<>(allTickets.subList(start, end));
    }

    public void loadNextPage(int pageSize) {
        int currentPage = _currentPage.getValue() != null ? _currentPage.getValue() : 0;
        int nextPage = currentPage + 1;
        int start = nextPage * pageSize;
        if (start < allTickets.size()) {
            List<TicketItem> existing = _tickets.getValue();
            if (existing == null) {
                existing = new ArrayList<>();
            }
            List<TicketItem> nextPageItems = getTicketsForCurrentPage(nextPage, pageSize);
            existing.addAll(nextPageItems);
            _tickets.setValue(existing);
            _currentPage.setValue(nextPage);
        }
    }

    public static class TicketItem {
        public String userEmail;
        public String movieTitle;
        public String showtime;
        public String seats;
        public String orderCode;
        public boolean isPaid;
        public double subtotalTicket;
        public double subtotalFood;
        public double discount;
        public double total;
        public String bookingDate;
        public long bookingTimestamp;

        public TicketItem(String userEmail, String movieTitle, String showtime, String seats,
                          String orderCode, boolean isPaid, double subtotalTicket, double subtotalFood,
                          double discount, double total, String bookingDate, long bookingTimestamp) {
            this.userEmail = userEmail;
            this.movieTitle = movieTitle;
            this.showtime = showtime;
            this.seats = seats;
            this.orderCode = orderCode;
            this.isPaid = isPaid;
            this.subtotalTicket = subtotalTicket;
            this.subtotalFood = subtotalFood;
            this.discount = discount;
            this.total = total;
            this.bookingDate = bookingDate;
            this.bookingTimestamp = bookingTimestamp;
        }
    }
}
