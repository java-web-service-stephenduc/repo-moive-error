package com.ptithcm.movieproject.ui.ticket;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.ptithcm.movieproject.repositories.BookingRepository;
import com.ptithcm.movieproject.repositories.RepositoryCallback;
import com.ptithcm.movieproject.response.BookingResponse;
import com.ptithcm.movieproject.response.UserResponse;
import com.ptithcm.movieproject.storage.SharedPrefManager;
import com.ptithcm.movieproject.storage.LanguageManager;
import com.ptithcm.movieproject.R;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MyTicketsFragment extends Fragment {

    private static final int PAGE_SIZE = 6;

    private OnTicketActionListener listener;
    private SharedPrefManager prefManager;
    private BookingRepository bookingRepository;
    private List<TicketData> allTickets;
    private int currentPage;
    private ScrollView scrollView;
    private LinearLayout containerLayout;
    private View guestView;
    private View emptyView;
    private View listView;
    private LinearLayout ticketListLayout;
    private Button loadMoreButton;
    private List<CountDownTimer> activeTimers;
    private ProgressBar progressBar;
    private LinearLayout errorLayout;
    private TextView errorTextView;

    public interface OnTicketActionListener {
        void onTicketPay(TicketData ticket);
        void onTicketViewQR(TicketData ticket);
        void onNavigateToLogin();
    }

    public static class TicketData {
        public String movieTitle;
        public String moviePosterUrl;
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
        public Long bookingId;

        public TicketData(String movieTitle, String moviePosterUrl, String showtime, String seats, String orderCode, boolean isPaid,
                          double subtotalTicket, double subtotalFood, double discount, double total,
                          String bookingDate, long bookingTimestamp, Long bookingId) {
            this.movieTitle = movieTitle;
            this.moviePosterUrl = moviePosterUrl;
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
            this.bookingId = bookingId;
        }
    }

    public MyTicketsFragment() {
        this.currentPage = 0;
        this.activeTimers = new ArrayList<>();
        this.allTickets = new ArrayList<>();
    }

    public void setOnTicketActionListener(OnTicketActionListener listener) {
        this.listener = listener;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnTicketActionListener) {
            listener = (OnTicketActionListener) context;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefManager = SharedPrefManager.getInstance(requireContext());
        bookingRepository = new BookingRepository();
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        int bgColor = Color.parseColor("#0F111E");
        int cardBg = Color.parseColor("#131520");
        int accentColor = Color.parseColor("#E11D48");
        int textWhite = Color.WHITE;
        int textSecondary = Color.parseColor("#A0AEC0");

        scrollView = new ScrollView(getContext());
        scrollView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        scrollView.setBackgroundColor(bgColor);
        scrollView.setFillViewport(true);

        containerLayout = new LinearLayout(getContext());
        containerLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        containerLayout.setOrientation(LinearLayout.VERTICAL);

        buildGuestView(cardBg, accentColor, textWhite, textSecondary);
        buildEmptyView(cardBg, accentColor, textWhite, textSecondary);
        buildListView(cardBg, accentColor, textWhite, textSecondary);

        // Build ProgressBar programmatically
        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleLarge);
        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        progressLp.gravity = Gravity.CENTER_HORIZONTAL;
        progressLp.topMargin = dpToPx(80);
        progressBar.setLayoutParams(progressLp);
        progressBar.setVisibility(View.GONE);

        // Build Error Layout programmatically
        errorLayout = new LinearLayout(getContext());
        errorLayout.setOrientation(LinearLayout.VERTICAL);
        errorLayout.setGravity(Gravity.CENTER);
        errorLayout.setPadding(dpToPx(32), dpToPx(32), dpToPx(32), dpToPx(32));
        LinearLayout.LayoutParams errorLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        errorLp.gravity = Gravity.CENTER;
        errorLp.topMargin = dpToPx(80);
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
        btnLp.topMargin = dpToPx(16);
        retryBtn.setLayoutParams(btnLp);
        retryBtn.setText(LanguageManager.get(getContext(), "Thử Lại", "Retry"));
        retryBtn.setTextColor(Color.WHITE);
        retryBtn.setBackgroundColor(Color.parseColor("#E11D48"));
        retryBtn.setOnClickListener(v -> {
            refreshState();
        });
        errorLayout.addView(retryBtn);

        containerLayout.addView(progressBar);
        containerLayout.addView(errorLayout);
        containerLayout.addView(guestView);
        containerLayout.addView(emptyView);
        containerLayout.addView(listView);

        scrollView.addView(containerLayout);
        return scrollView;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshState();
    }

    @Override
    public void onDestroyView() {
        cancelAllTimers();
        super.onDestroyView();
    }

    private void buildGuestView(int cardBg, int accentColor, int textWhite, int textSecondary) {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(dpToPx(40), dpToPx(80), dpToPx(40), dpToPx(40));

        ImageView icon = new ImageView(getContext());
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                dpToPx(80), dpToPx(80)
        );
        iconLp.gravity = Gravity.CENTER;
        iconLp.setMargins(0, 0, 0, dpToPx(24));
        icon.setLayoutParams(iconLp);
        icon.setImageResource(R.drawable.ic_profile);
        icon.setColorFilter(textSecondary);
        layout.addView(icon);

        TextView title = new TextView(getContext());
        title.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        title.setText(LanguageManager.get(getContext(), "Vui lòng Đăng Nhập", "Please Log In"));
        title.setTextSize(22);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(textWhite);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dpToPx(8));
        layout.addView(title);

        TextView subtitle = new TextView(getContext());
        subtitle.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        subtitle.setText(LanguageManager.get(getContext(), "Đăng nhập để xem lịch sử vé đã đặt", "Sign in to view your booking history"));
        subtitle.setTextSize(14);
        subtitle.setTextColor(textSecondary);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, dpToPx(24));
        layout.addView(subtitle);

        GradientDrawable btnShape = new GradientDrawable();
        btnShape.setShape(GradientDrawable.RECTANGLE);
        btnShape.setCornerRadius(dpToPx(24));
        btnShape.setColor(accentColor);

        Button loginButton = new Button(getContext());
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                dpToPx(200),
                dpToPx(48)
        );
        btnLp.gravity = Gravity.CENTER;
        loginButton.setLayoutParams(btnLp);
        loginButton.setText(LanguageManager.get(getContext(), "Đăng Nhập", "Sign In"));
        loginButton.setTextSize(16);
        loginButton.setTypeface(null, Typeface.BOLD);
        loginButton.setTextColor(Color.WHITE);
        loginButton.setBackground(btnShape);
        loginButton.setAllCaps(false);
        loginButton.setTransformationMethod(null);
        loginButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onNavigateToLogin();
                }
            }
        });
        layout.addView(loginButton);

        guestView = layout;
    }

    private void buildEmptyView(int cardBg, int accentColor, int textWhite, int textSecondary) {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setGravity(Gravity.CENTER);
        layout.setPadding(dpToPx(40), dpToPx(80), dpToPx(40), dpToPx(40));

        ImageView icon = new ImageView(getContext());
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                dpToPx(72), dpToPx(72)
        );
        iconLp.gravity = Gravity.CENTER;
        iconLp.setMargins(0, 0, 0, dpToPx(24));
        icon.setLayoutParams(iconLp);
        icon.setImageResource(R.drawable.ic_ticket);
        icon.setColorFilter(textSecondary);
        layout.addView(icon);

        TextView title = new TextView(getContext());
        title.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        title.setText(LanguageManager.get(getContext(), "Chưa có vé", "No tickets yet"));
        title.setTextSize(20);
        title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(textWhite);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dpToPx(8));
        layout.addView(title);

        TextView subtitle = new TextView(getContext());
        subtitle.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        subtitle.setText(LanguageManager.get(getContext(), "Các vé bạn đặt sẽ hiển thị ở đây", "Your booked tickets will appear here"));
        subtitle.setTextSize(14);
        subtitle.setTextColor(textSecondary);
        subtitle.setGravity(Gravity.CENTER);
        layout.addView(subtitle);

        emptyView = layout;
    }

    private void buildListView(int cardBg, int accentColor, int textWhite, int textSecondary) {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

        TextView headerTitle = new TextView(getContext());
        headerTitle.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        headerTitle.setText(LanguageManager.get(getContext(), "Vé Của Tôi", "My Tickets"));
        headerTitle.setTextSize(24);
        headerTitle.setTypeface(null, Typeface.BOLD);
        headerTitle.setTextColor(textWhite);
        headerTitle.setPadding(0, 0, 0, dpToPx(16));
        layout.addView(headerTitle);

        ticketListLayout = new LinearLayout(getContext());
        ticketListLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        ticketListLayout.setOrientation(LinearLayout.VERTICAL);
        layout.addView(ticketListLayout);

        GradientDrawable btnShape = new GradientDrawable();
        btnShape.setShape(GradientDrawable.RECTANGLE);
        btnShape.setCornerRadius(dpToPx(24));
        btnShape.setColor(accentColor);

        loadMoreButton = new Button(getContext());
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                dpToPx(180),
                dpToPx(44)
        );
        btnLp.gravity = Gravity.CENTER;
        btnLp.setMargins(0, dpToPx(16), 0, 0);
        loadMoreButton.setLayoutParams(btnLp);
        loadMoreButton.setText(LanguageManager.get(getContext(), "Xem Thêm", "Load More"));
        loadMoreButton.setTextSize(14);
        loadMoreButton.setTypeface(null, Typeface.BOLD);
        loadMoreButton.setTextColor(Color.WHITE);
        loadMoreButton.setBackground(btnShape);
        loadMoreButton.setAllCaps(false);
        loadMoreButton.setTransformationMethod(null);
        loadMoreButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadNextPage();
            }
        });
        layout.addView(loadMoreButton);

        listView = layout;
    }

    private void refreshState() {
        cancelAllTimers();

        if (!prefManager.isLoggedIn()) {
            guestView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            listView.setVisibility(View.GONE);
            progressBar.setVisibility(View.GONE);
            errorLayout.setVisibility(View.GONE);
            return;
        }

        guestView.setVisibility(View.GONE);
        emptyView.setVisibility(View.GONE);
        listView.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
        errorLayout.setVisibility(View.GONE);

        UserResponse user = prefManager.getUser();
        if (user == null) {
            progressBar.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
            listView.setVisibility(View.GONE);
            return;
        }

        bookingRepository.getBookingsByUser(user.getId(), new RepositoryCallback<List<BookingResponse>>() {
            @Override
            public void onSuccess(List<BookingResponse> bookings) {
                if (getActivity() == null) return;
                progressBar.setVisibility(View.GONE);
                errorLayout.setVisibility(View.GONE);
                allTickets.clear();

                // Sắp xếp ID giảm dần (mới nhất lên trên)
                java.util.Collections.sort(bookings, (b1, b2) -> b2.getId().compareTo(b1.getId()));

                for (BookingResponse b : bookings) {
                    boolean isPaid = "PAID".equalsIgnoreCase(b.getStatus());

                    if ("CANCELLED".equalsIgnoreCase(b.getStatus())) {
                        continue;
                    }

                    long timestamp = parseTimestamp(b.getCreatedAt());

                    allTickets.add(new TicketData(
                            b.getMovieTitle() != null ? b.getMovieTitle() : "CinePass Movie",
                            b.getMoviePosterUrl(),
                            b.getShowtime() != null ? b.getShowtime() : "",
                            b.getSeats() != null ? b.getSeats() : "",
                            b.getBookingCode(),
                            isPaid,
                            b.getSubtotalTicket() != null ? b.getSubtotalTicket() : 0.0,
                            b.getSubtotalFood() != null ? b.getSubtotalFood() : 0.0,
                            b.getDiscountAmount() != null ? b.getDiscountAmount() : 0.0,
                            b.getFinalAmount() != null ? b.getFinalAmount() : 0.0,
                            b.getCreatedAt(),
                            timestamp,
                            b.getId()
                    ));
                }

                if (allTickets.isEmpty()) {
                    emptyView.setVisibility(View.VISIBLE);
                    listView.setVisibility(View.GONE);
                } else {
                    emptyView.setVisibility(View.GONE);
                    listView.setVisibility(View.VISIBLE);
                    currentPage = 0;
                    ticketListLayout.removeAllViews();
                    loadNextPage();
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() == null) return;
                progressBar.setVisibility(View.GONE);
                errorLayout.setVisibility(View.VISIBLE);
                errorTextView.setText(LanguageManager.get(getContext(), 
                    "Không thể kết nối đến máy chủ: " + error, 
                    "Failed to connect to server: " + error));
                listView.setVisibility(View.GONE);
                emptyView.setVisibility(View.GONE);
            }
        });
    }

    private void loadNextPage() {
        int start = currentPage * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, allTickets.size());

        int accentColor = Color.parseColor("#E11D48");
        int cardBg = Color.parseColor("#131520");
        int textWhite = Color.WHITE;
        int textSecondary = Color.parseColor("#A0AEC0");

        for (int i = start; i < end; i++) {
            TicketData ticket = allTickets.get(i);
            ticketListLayout.addView(createTicketCard(ticket, cardBg, accentColor, textWhite, textSecondary));
        }

        currentPage++;
        loadMoreButton.setVisibility(currentPage * PAGE_SIZE < allTickets.size() ? View.VISIBLE : View.GONE);
    }

    private View createTicketCard(final TicketData ticket, int cardBg, int accentColor, int textWhite, int textSecondary) {
        LinearLayout card = new LinearLayout(getContext());
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardLp.setMargins(0, 0, 0, dpToPx(12));
        card.setLayoutParams(cardLp);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPadding(dpToPx(12), dpToPx(12), dpToPx(12), dpToPx(12));

        GradientDrawable cardShape = new GradientDrawable();
        cardShape.setShape(GradientDrawable.RECTANGLE);
        cardShape.setCornerRadius(dpToPx(12));
        cardShape.setColor(cardBg);
        card.setBackground(cardShape);

        ImageView posterView = new ImageView(getContext());
        LinearLayout.LayoutParams posterLp = new LinearLayout.LayoutParams(
                dpToPx(72),
                dpToPx(96)
        );
        posterLp.setMargins(0, 0, dpToPx(12), 0);
        posterView.setLayoutParams(posterLp);
        posterView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        GradientDrawable posterShape = new GradientDrawable();
        posterShape.setShape(GradientDrawable.RECTANGLE);
        posterShape.setCornerRadius(dpToPx(8));
        posterView.setBackground(posterShape);
        
        if (ticket.moviePosterUrl != null && !ticket.moviePosterUrl.isEmpty()) {
            GlideUrl glideUrl = new GlideUrl(ticket.moviePosterUrl, new LazyHeaders.Builder()
                    .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .build());
            Glide.with(this)
                 .load(glideUrl)
                 .placeholder(R.drawable.ic_ticket)
                 .into(posterView);
        } else {
            posterView.setImageResource(R.drawable.ic_ticket);
            posterView.setColorFilter(textSecondary);
        }
        
        card.addView(posterView);

        LinearLayout infoLayout = new LinearLayout(getContext());
        infoLayout.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
        ));
        infoLayout.setOrientation(LinearLayout.VERTICAL);

        TextView titleView = new TextView(getContext());
        titleView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        titleView.setText(ticket.movieTitle);
        titleView.setTextSize(15);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setTextColor(textWhite);
        titleView.setMaxLines(2);
        titleView.setEllipsize(TextUtils.TruncateAt.END);
        infoLayout.addView(titleView);

        TextView showtimeView = new TextView(getContext());
        showtimeView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        showtimeView.setText(ticket.showtime);
        showtimeView.setTextSize(13);
        showtimeView.setTextColor(textSecondary);
        showtimeView.setPadding(0, dpToPx(4), 0, 0);
        infoLayout.addView(showtimeView);

        TextView seatsView = new TextView(getContext());
        seatsView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        seatsView.setText(LanguageManager.get(getContext(), "Ghế: ", "Seats: ") + ticket.seats);
        seatsView.setTextSize(13);
        seatsView.setTextColor(textSecondary);
        infoLayout.addView(seatsView);

        DecimalFormat df = new DecimalFormat("#,##0");
        TextView priceView = new TextView(getContext());
        priceView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        priceView.setText(df.format(ticket.total) + " VND");
        priceView.setTextSize(14);
        priceView.setTypeface(null, Typeface.BOLD);
        priceView.setTextColor(ticket.isPaid ? Color.parseColor("#22C55E") : accentColor);
        priceView.setPadding(0, dpToPx(4), 0, 0);
        infoLayout.addView(priceView);

        GradientDrawable statusShape = new GradientDrawable();
        statusShape.setShape(GradientDrawable.RECTANGLE);
        statusShape.setCornerRadius(dpToPx(20));
        if (ticket.isPaid) {
            statusShape.setColor(Color.parseColor("#1A22C55E"));
        } else {
            statusShape.setColor(Color.parseColor("#1AE11D48"));
        }

        LinearLayout statusBadge = new LinearLayout(getContext());
        LinearLayout.LayoutParams badgeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                dpToPx(28)
        );
        badgeLp.setMargins(0, dpToPx(8), 0, 0);
        statusBadge.setLayoutParams(badgeLp);
        statusBadge.setPadding(dpToPx(12), 0, dpToPx(12), 0);
        statusBadge.setGravity(Gravity.CENTER);
        statusBadge.setBackground(statusShape);

        TextView statusText = new TextView(getContext());
        statusText.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        statusText.setText(ticket.isPaid ? LanguageManager.get(getContext(), "Đã Thanh Toán", "Paid") : LanguageManager.get(getContext(), "Chờ Thanh Toán", "Pending"));
        statusText.setTextSize(12);
        statusText.setTypeface(null, Typeface.BOLD);
        statusText.setTextColor(ticket.isPaid ? Color.parseColor("#22C55E") : accentColor);
        statusBadge.addView(statusText);
        infoLayout.addView(statusBadge);

        if (!ticket.isPaid) {
            GradientDrawable payBtnShape = new GradientDrawable();
            payBtnShape.setShape(GradientDrawable.RECTANGLE);
            payBtnShape.setCornerRadius(dpToPx(20));
            payBtnShape.setColor(accentColor);

            Button payButton = new Button(getContext());
            LinearLayout.LayoutParams payLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    dpToPx(32)
            );
            payLp.setMargins(0, dpToPx(8), 0, 0);
            payButton.setLayoutParams(payLp);
            payButton.setText(LanguageManager.get(getContext(), "Thanh Toán Ngay", "Pay Now"));
            payButton.setTextSize(13);
            payButton.setTypeface(null, Typeface.BOLD);
            payButton.setTextColor(Color.WHITE);
            payButton.setBackground(payBtnShape);
            payButton.setAllCaps(false);
            payButton.setTransformationMethod(null);
            payButton.setPadding(dpToPx(16), 0, dpToPx(16), 0);
            payButton.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (listener != null) {
                        listener.onTicketPay(ticket);
                    }
                }
            });
            infoLayout.addView(payButton);

            final TextView timerView = new TextView(getContext());
            timerView.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            timerView.setTextSize(12);
            timerView.setTextColor(textSecondary);
            timerView.setPadding(0, dpToPx(4), 0, 0);
            infoLayout.addView(timerView);

            long elapsed = System.currentTimeMillis() - ticket.bookingTimestamp;
            final long remaining = Math.max(0, 600000 - elapsed);
            if (remaining > 0) {
                CountDownTimer timer = new CountDownTimer(remaining, 1000) {
                    @Override
                    public void onTick(long millisUntilFinished) {
                        long minutes = millisUntilFinished / 60000;
                        long seconds = (millisUntilFinished % 60000) / 1000;
                        timerView.setText(LanguageManager.get(getContext(), "Giữ ghế: ", "Holding seats: ") + String.format("%02d:%02d", minutes, seconds));
                    }

                    @Override
                    public void onFinish() {
                        timerView.setText(LanguageManager.get(getContext(), "Hết hạn thanh toán", "Payment expired"));
                        timerView.setTextColor(accentColor);
                    }
                }.start();
                activeTimers.add(timer);
            } else {
                timerView.setText(LanguageManager.get(getContext(), "Hết hạn thanh toán", "Payment expired"));
                timerView.setTextColor(accentColor);
            }
        }

        card.addView(infoLayout);

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (ticket.isPaid) {
                    showQRDialog(ticket);
                } else {
                    if (listener != null) {
                        listener.onTicketPay(ticket);
                    }
                }
            }
        });

        return card;
    }

    private void showQRDialog(TicketData ticket) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle(LanguageManager.get(getContext(), "Mã QR Vé Xem Phim", "Movie Ticket QR Code"));

        LinearLayout dialogLayout = new LinearLayout(getContext());
        dialogLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(dpToPx(24), dpToPx(16), dpToPx(24), dpToPx(8));
        dialogLayout.setGravity(Gravity.CENTER);

        ImageView qrPlaceholder = new ImageView(getContext());
        LinearLayout.LayoutParams qrLp = new LinearLayout.LayoutParams(
                dpToPx(200),
                dpToPx(200)
        );
        qrLp.gravity = Gravity.CENTER;
        qrPlaceholder.setLayoutParams(qrLp);
        qrPlaceholder.setScaleType(ImageView.ScaleType.CENTER_CROP);
        qrPlaceholder.setImageResource(R.drawable.ic_qr_code);
        qrPlaceholder.setColorFilter(Color.parseColor("#E11D48"));

        GradientDrawable qrBg = new GradientDrawable();
        qrBg.setShape(GradientDrawable.RECTANGLE);
        qrBg.setCornerRadius(dpToPx(12));
        qrBg.setColor(Color.WHITE);
        qrPlaceholder.setBackground(qrBg);
        qrPlaceholder.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));
        dialogLayout.addView(qrPlaceholder);

        TextView orderInfo = new TextView(getContext());
        orderInfo.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        orderInfo.setPadding(0, dpToPx(16), 0, 0);
        orderInfo.setText(LanguageManager.get(getContext(), "Mã Đơn Vé: ", "Booking Code: ") + ticket.orderCode);
        orderInfo.setTextSize(14);
        orderInfo.setTextColor(Color.parseColor("#A0AEC0"));
        dialogLayout.addView(orderInfo);

        builder.setView(dialogLayout);
        builder.setPositiveButton(LanguageManager.get(getContext(), "Đóng", "Close"), null);
        builder.show();
    }

    private void cancelAllTimers() {
        for (CountDownTimer timer : activeTimers) {
            timer.cancel();
        }
        activeTimers.clear();
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }

    private long parseTimestamp(String dateStr) {
        if (dateStr == null) return System.currentTimeMillis();
        try {
            if (dateStr.contains("T")) {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US);
                Date date = sdf.parse(dateStr);
                if (date != null) return date.getTime();
            } else {
                SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US);
                Date date = sdf.parse(dateStr);
                if (date != null) return date.getTime();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return System.currentTimeMillis();
    }
}
