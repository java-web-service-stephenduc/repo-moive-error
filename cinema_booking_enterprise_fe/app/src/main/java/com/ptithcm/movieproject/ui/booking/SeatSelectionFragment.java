package com.ptithcm.movieproject.ui.booking;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.ptithcm.movieproject.models.BookingRequest;
import com.ptithcm.movieproject.repositories.BookingRepository;
import com.ptithcm.movieproject.repositories.RepositoryCallback;
import com.ptithcm.movieproject.response.BookingResponse;
import com.ptithcm.movieproject.response.ShowtimeSeatResponse;
import com.ptithcm.movieproject.response.UserResponse;
import com.ptithcm.movieproject.storage.SharedPrefManager;
import com.ptithcm.movieproject.storage.LanguageManager;

import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeMap;

public class SeatSelectionFragment extends Fragment {

    public interface OnBookingConfirmedListener {
        void onBookingConfirmed(BookingResponse booking);
        void onNavigateToLogin();
    }

    private static final String ARG_SHOWTIME_ID = "showtime_id";
    private static final String ARG_MOVIE_TITLE = "movie_title";
    private static final String ARG_SHOWTIME = "showtime";

    private static final int ROWS = 12;
    private static final int COLS = 11;
    private static final char[] ROW_LABELS = {'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L'};
    private static final double PRICE_NORMAL = 75000;
    private static final double PRICE_VIP = 105000;
    private static final double PRICE_DOUBLE = 140000;
    private static final double POPCORN_PRICE = 85000;
    private static final double DISCOUNT_RATE = 0.1;

    private OnBookingConfirmedListener listener;
    private Long showtimeId;
    private String movieTitle;
    private String showtime;
    
    private List<ShowtimeSeatResponse> allSeatsList = new ArrayList<>();
    private Set<ShowtimeSeatResponse> selectedSeatsList = new HashSet<>();
    private Set<String> selectedSeatLabels = new HashSet<>(); // for display compatibility
    private final java.util.Map<Long, String> seatCategoryMap = new java.util.HashMap<>();
    private LinearLayout selectedSeatsListContainer;
    
    private TextView ticketCostView;
    private TextView foodCostView;
    private TextView discountView;
    private TextView totalView;
    private CheckBox popcornCheckBox;
    private EditText voucherInput;
    private boolean voucherApplied = false;
    private double popcornPrice = 85000; // default, we can read from concession ID 1 or fallback
    
    private BookingRepository bookingRepository;
    private LinearLayout seatGridContainer;

    public static SeatSelectionFragment newInstance(Long showtimeId, String title, String showtime) {
        SeatSelectionFragment fragment = new SeatSelectionFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_SHOWTIME_ID, showtimeId);
        args.putString(ARG_MOVIE_TITLE, title);
        args.putString(ARG_SHOWTIME, showtime);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bookingRepository = new BookingRepository();
        if (getArguments() != null) {
            showtimeId = getArguments().getLong(ARG_SHOWTIME_ID);
            movieTitle = getArguments().getString(ARG_MOVIE_TITLE);
            showtime = getArguments().getString(ARG_SHOWTIME);
        }
        if (listener == null && getParentFragment() instanceof OnBookingConfirmedListener) {
            listener = (OnBookingConfirmedListener) getParentFragment();
        }
    }

    public void setOnBookingConfirmedListener(OnBookingConfirmedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnBookingConfirmedListener) {
            listener = (OnBookingConfirmedListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ScrollView scrollView = new ScrollView(getContext());
        scrollView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        scrollView.setBackgroundColor(Color.parseColor("#0F111E"));
        scrollView.setPadding(16, 16, 16, 16);

        LinearLayout mainLayout = new LinearLayout(getContext());
        mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        mainLayout.setOrientation(LinearLayout.VERTICAL);

        TextView headerView = new TextView(getContext());
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        headerLp.bottomMargin = 4;
        headerView.setLayoutParams(headerLp);
        headerView.setText(movieTitle != null ? movieTitle : LanguageManager.get(getContext(), "Chọn Ghế", "Select Seats"));
        headerView.setTextSize(24);
        headerView.setTextColor(Color.WHITE);
        headerView.setTypeface(null, Typeface.BOLD);
        mainLayout.addView(headerView);

        TextView showtimeView = new TextView(getContext());
        LinearLayout.LayoutParams showtimeLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        showtimeLp.bottomMargin = 20;
        showtimeView.setLayoutParams(showtimeLp);
        showtimeView.setText(showtime != null ? showtime : "");
        showtimeView.setTextSize(14);
        showtimeView.setTextColor(Color.parseColor("#A0AEC0"));
        mainLayout.addView(showtimeView);

        LinearLayout legendLayout = new LinearLayout(getContext());
        legendLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        legendLayout.setOrientation(LinearLayout.HORIZONTAL);
        legendLayout.setWeightSum(4);

        legendLayout.addView(createLegendItem(LanguageManager.get(getContext(), "Có Thể Chọn", "Available"), "#131520", "#2D3748"));
        legendLayout.addView(createLegendItem(LanguageManager.get(getContext(), "Đã Chọn", "Selected"), "#E11D48", "#E11D48"));
        legendLayout.addView(createLegendItem(LanguageManager.get(getContext(), "Đã Đặt", "Booked"), "#1A202C", "#4A5568"));
        legendLayout.addView(createLegendItem("VIP", "#F59E0B", "#F59E0B"));

        mainLayout.addView(legendLayout);

        LinearLayout.LayoutParams legendSpacing = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 20
        );
        mainLayout.addView(new TextView(getContext()), legendSpacing);

        TextView screenLabel = new TextView(getContext());
        LinearLayout.LayoutParams screenLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        screenLp.bottomMargin = 16;
        screenLabel.setLayoutParams(screenLp);
        screenLabel.setText(LanguageManager.get(getContext(), "MÀN HÌNH", "SCREEN"));
        screenLabel.setTextSize(12);
        screenLabel.setTextColor(Color.parseColor("#A0AEC0"));
        screenLabel.setGravity(Gravity.CENTER);
        screenLabel.setPadding(0, 8, 0, 8);

        GradientDrawable screenBg = new GradientDrawable();
        screenBg.setCornerRadius(4);
        screenBg.setColor(Color.parseColor("#131520"));
        screenLabel.setBackground(screenBg);
        mainLayout.addView(screenLabel);

        HorizontalScrollView gridScroll = new HorizontalScrollView(getContext());
        gridScroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        gridScroll.setHorizontalScrollBarEnabled(false);

        seatGridContainer = new LinearLayout(getContext());
        seatGridContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        seatGridContainer.setOrientation(LinearLayout.VERTICAL);
        gridScroll.addView(seatGridContainer);
        mainLayout.addView(gridScroll);

        selectedSeatsListContainer = new LinearLayout(getContext());
        selectedSeatsListContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        selectedSeatsListContainer.setOrientation(LinearLayout.VERTICAL);
        selectedSeatsListContainer.setPadding(0, 16, 0, 16);
        mainLayout.addView(selectedSeatsListContainer);

        LinearLayout.LayoutParams priceSpacing = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 24
        );
        mainLayout.addView(new TextView(getContext()), priceSpacing);

        TextView priceLabel = new TextView(getContext());
        LinearLayout.LayoutParams priceLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        priceLabelLp.bottomMargin = 8;
        priceLabel.setLayoutParams(priceLabelLp);
        priceLabel.setText(LanguageManager.get(getContext(), "Chi Tiết Giá", "Price Details"));
        priceLabel.setTextSize(18);
        priceLabel.setTextColor(Color.WHITE);
        priceLabel.setTypeface(null, Typeface.BOLD);
        mainLayout.addView(priceLabel);

        LinearLayout priceCard = new LinearLayout(getContext());
        priceCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        priceCard.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable cardBg = new GradientDrawable();
        cardBg.setCornerRadius(12);
        cardBg.setColor(Color.parseColor("#131520"));
        priceCard.setBackground(cardBg);
        priceCard.setPadding(16, 16, 16, 16);

        ticketCostView = createPriceRow(priceCard, LanguageManager.get(getContext(), "Tiền Vé", "Ticket Cost"), "0 đ");
        foodCostView = createPriceRow(priceCard, LanguageManager.get(getContext(), "Bắp Rang (85k)", "Popcorn (85k)"), "0 đ");
        discountView = createPriceRow(priceCard, LanguageManager.get(getContext(), "Giảm Giá", "Discount"), "0 đ");
        totalView = createPriceRow(priceCard, LanguageManager.get(getContext(), "Tổng Cộng", "Total"), "0 đ");

        mainLayout.addView(priceCard);

        LinearLayout.LayoutParams foodSpacing = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 16
        );
        mainLayout.addView(new TextView(getContext()), foodSpacing);

        popcornCheckBox = new CheckBox(getContext());
        popcornCheckBox.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        popcornCheckBox.setText(LanguageManager.get(getContext(), " Thêm Bắp Rang + 85,000đ", " Add Popcorn + 85,000 VND"));
        popcornCheckBox.setTextColor(Color.WHITE);
        popcornCheckBox.setTextSize(15);
        popcornCheckBox.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                recalculatePrice();
            }
        });
        mainLayout.addView(popcornCheckBox);

        LinearLayout.LayoutParams voucherSpacing = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 12
        );
        mainLayout.addView(new TextView(getContext()), voucherSpacing);

        voucherInput = new EditText(getContext());
        voucherInput.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        voucherInput.setHint(LanguageManager.get(getContext(), "Nhập mã giảm giá (vd: CINEPASS10)", "Enter promo code (e.g. CINEPASS10)"));
        voucherInput.setHintTextColor(Color.parseColor("#4A5568"));
        voucherInput.setTextColor(Color.WHITE);
        voucherInput.setPadding(16, 14, 16, 14);
        GradientDrawable voucherBg = new GradientDrawable();
        voucherBg.setCornerRadius(10);
        voucherBg.setColor(Color.parseColor("#131520"));
        voucherBg.setStroke(1, Color.parseColor("#2D3748"));
        voucherInput.setBackground(voucherBg);
        voucherInput.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                voucherApplied = "CINEPASS10".equalsIgnoreCase(s.toString().trim());
                recalculatePrice();
            }
        });
        mainLayout.addView(voucherInput);

        LinearLayout.LayoutParams btnSpacing = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 24
        );
        mainLayout.addView(new TextView(getContext()), btnSpacing);

        Button confirmButton = new Button(getContext());
        confirmButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                52
        ));
        confirmButton.setText(LanguageManager.get(getContext(), "Xác Nhận Đặt Vé", "Confirm Booking"));
        confirmButton.setTextColor(Color.WHITE);
        confirmButton.setTextSize(16);
        confirmButton.setTypeface(null, Typeface.BOLD);
        GradientDrawable confirmBg = new GradientDrawable();
        confirmBg.setCornerRadius(12);
        confirmBg.setColor(Color.parseColor("#E11D48"));
        confirmButton.setBackground(confirmBg);
        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmBooking();
            }
        });
        mainLayout.addView(confirmButton);

        loadSeats();

        scrollView.addView(mainLayout);
        return scrollView;
    }

    private LinearLayout createLegendItem(String label, String bgColor, String borderColor) {
        LinearLayout item = new LinearLayout(getContext());
        LinearLayout.LayoutParams itemLp = new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        );
        item.setLayoutParams(itemLp);
        item.setOrientation(LinearLayout.HORIZONTAL);
        item.setGravity(Gravity.CENTER);

        View dot = new View(getContext());
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(14, 14);
        dotLp.rightMargin = 6;
        dot.setLayoutParams(dotLp);
        GradientDrawable dotBg = new GradientDrawable();
        dotBg.setCornerRadius(3);
        dotBg.setColor(Color.parseColor(bgColor));
        dotBg.setStroke(1, Color.parseColor(borderColor));
        dot.setBackground(dotBg);
        item.addView(dot);

        TextView dotLabel = new TextView(getContext());
        dotLabel.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        dotLabel.setText(label);
        dotLabel.setTextSize(10);
        dotLabel.setTextColor(Color.parseColor("#A0AEC0"));
        item.addView(dotLabel);

        return item;
    }

    private TextView createPriceRow(LinearLayout parent, String label, String value) {
        LinearLayout row = new LinearLayout(getContext());
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setWeightSum(2);

        TextView labelView = new TextView(getContext());
        labelView.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        ));
        labelView.setText(label);
        labelView.setTextSize(14);
        labelView.setTextColor(Color.parseColor("#A0AEC0"));
        labelView.setPadding(0, 4, 0, 4);
        row.addView(labelView);

        TextView valueView = new TextView(getContext());
        valueView.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        ));
        valueView.setText(value);
        valueView.setTextSize(14);
        valueView.setTextColor(Color.WHITE);
        valueView.setGravity(Gravity.END);
        valueView.setTypeface(null, Typeface.BOLD);
        valueView.setPadding(0, 4, 0, 4);
        row.addView(valueView);

        parent.addView(row);
        return valueView;
    }

    private void loadSeats() {
        seatGridContainer.removeAllViews();
        
        ProgressBar progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleLarge);
        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        progressLp.gravity = Gravity.CENTER_HORIZONTAL;
        progressLp.topMargin = 60;
        progressLp.bottomMargin = 60;
        progressBar.setLayoutParams(progressLp);
        seatGridContainer.addView(progressBar);

        bookingRepository.getSeatsByShowtime(showtimeId, new RepositoryCallback<List<ShowtimeSeatResponse>>() {
            @Override
            public void onSuccess(List<ShowtimeSeatResponse> seats) {
                if (getActivity() == null) return;
                seatGridContainer.removeView(progressBar);
                allSeatsList.clear();
                allSeatsList.addAll(seats);
                setupSeatGrid();
            }

            @Override
            public void onError(String error) {
                if (getActivity() == null) return;
                seatGridContainer.removeAllViews();
                
                TextView errorText = new TextView(getContext());
                errorText.setText(LanguageManager.get(getContext(), 
                    "Không thể kết nối đến máy chủ: " + error, 
                    "Failed to connect to server: " + error));
                errorText.setTextColor(Color.parseColor("#A0AEC0"));
                errorText.setTextSize(14);
                errorText.setGravity(Gravity.CENTER);
                errorText.setPadding(0, 40, 0, 40);
                seatGridContainer.addView(errorText);
                
                Button retryBtn = new Button(getContext());
                LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                btnLp.gravity = Gravity.CENTER_HORIZONTAL;
                retryBtn.setLayoutParams(btnLp);
                retryBtn.setText(LanguageManager.get(getContext(), "Thử Lại", "Retry"));
                retryBtn.setTextColor(Color.WHITE);
                retryBtn.setBackgroundColor(Color.parseColor("#E11D48"));
                retryBtn.setOnClickListener(v -> {
                    loadSeats();
                });
                seatGridContainer.addView(retryBtn);
            }
        });
    }

    private void setupSeatGrid() {
        if (getContext() == null || seatGridContainer == null) return;
        seatGridContainer.removeAllViews();

        for (int r = 0; r < ROWS; r++) {
            LinearLayout rowLayout = new LinearLayout(getContext());
            rowLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            rowLayout.setOrientation(LinearLayout.HORIZONTAL);

            TextView rowLabel = new TextView(getContext());
            LinearLayout.LayoutParams rowLabelLp = new LinearLayout.LayoutParams(40, 44);
            rowLabel.setLayoutParams(rowLabelLp);
            rowLabel.setText(String.valueOf(ROW_LABELS[r]));
            rowLabel.setTextColor(Color.parseColor("#A0AEC0"));
            rowLabel.setTextSize(13);
            rowLabel.setTypeface(null, Typeface.BOLD);
            rowLabel.setGravity(Gravity.CENTER);
            rowLayout.addView(rowLabel);

            for (int c = 0; c < COLS; c++) {
                final String rowChar = String.valueOf(ROW_LABELS[r]);
                final int seatNum = c + 1;
                final ShowtimeSeatResponse matchingSeat = findMatchingSeat(rowChar, seatNum);

                TextView seatView = new TextView(getContext());
                LinearLayout.LayoutParams seatLp = new LinearLayout.LayoutParams(44, 44);
                seatLp.rightMargin = 6;
                seatLp.bottomMargin = 6;
                seatView.setLayoutParams(seatLp);
                seatView.setText(String.valueOf(seatNum));
                seatView.setTextSize(10);
                seatView.setGravity(Gravity.CENTER);

                GradientDrawable seatBg = new GradientDrawable();
                seatBg.setCornerRadius(6);

                if (matchingSeat == null) {
                    seatBg.setColor(Color.parseColor("#1A202C"));
                    seatBg.setStroke(1, Color.parseColor("#4A5568"));
                    seatView.setTextColor(Color.parseColor("#4A5568"));
                    seatView.setEnabled(false);
                } else {
                    boolean isBooked = !"AVAILABLE".equalsIgnoreCase(matchingSeat.getStatus());

                    if (isBooked) {
                        seatBg.setColor(Color.parseColor("#1A202C"));
                        seatBg.setStroke(1, Color.parseColor("#4A5568"));
                        seatView.setTextColor(Color.parseColor("#4A5568"));
                        seatView.setEnabled(false);
                    } else {
                        seatBg.setColor(Color.parseColor("#131520"));

                        boolean isSelected = selectedSeatsList.contains(matchingSeat);
                        if (isSelected) {
                            seatBg.setColor(Color.parseColor("#E11D48"));
                            seatBg.setStroke(1, Color.parseColor("#E11D48"));
                            seatView.setTextColor(Color.WHITE);
                        } else {
                            String type = matchingSeat.getSeatType();
                            if ("VIP".equalsIgnoreCase(type)) {
                                seatBg.setStroke(2, Color.parseColor("#F59E0B"));
                            } else if ("COUPLE".equalsIgnoreCase(type) || "DOUBLE".equalsIgnoreCase(type)) {
                                seatBg.setStroke(2, Color.parseColor("#8B5CF6"));
                            } else {
                                seatBg.setStroke(1, Color.parseColor("#2D3748"));
                            }
                            seatView.setTextColor(Color.parseColor("#A0AEC0"));
                        }

                        seatView.setOnClickListener(new View.OnClickListener() {
                            @Override
                            public void onClick(View v) {
                                toggleSeat(matchingSeat, seatView);
                            }
                        });
                    }
                }

                seatView.setBackground(seatBg);
                rowLayout.addView(seatView);
            }

            seatGridContainer.addView(rowLayout);
        }
    }

    private ShowtimeSeatResponse findMatchingSeat(String row, int seatNumber) {
        for (ShowtimeSeatResponse seat : allSeatsList) {
            if (row.equalsIgnoreCase(seat.getRow()) && seat.getSeatNumber() != null && seat.getSeatNumber() == seatNumber) {
                return seat;
            }
        }
        return null;
    }

    private void toggleSeat(ShowtimeSeatResponse seat, TextView seatView) {
        if (selectedSeatsList.contains(seat)) {
            selectedSeatsList.remove(seat);
            selectedSeatLabels.remove(seat.getRow() + seat.getSeatNumber());
            seatCategoryMap.remove(seat.getSeatId());
            GradientDrawable bg = (GradientDrawable) seatView.getBackground();
            bg.setColor(Color.parseColor("#131520"));
            String type = seat.getSeatType();
            if ("VIP".equalsIgnoreCase(type)) {
                bg.setStroke(2, Color.parseColor("#F59E0B"));
            } else if ("COUPLE".equalsIgnoreCase(type) || "DOUBLE".equalsIgnoreCase(type)) {
                bg.setStroke(2, Color.parseColor("#8B5CF6"));
            } else {
                bg.setStroke(1, Color.parseColor("#2D3748"));
            }
            seatView.setTextColor(Color.parseColor("#A0AEC0"));
        } else {
            selectedSeatsList.add(seat);
            selectedSeatLabels.add(seat.getRow() + seat.getSeatNumber());
            seatCategoryMap.put(seat.getSeatId(), "ADULT");
            GradientDrawable bg = (GradientDrawable) seatView.getBackground();
            bg.setColor(Color.parseColor("#E11D48"));
            bg.setStroke(1, Color.parseColor("#E11D48"));
            seatView.setTextColor(Color.WHITE);
        }
        recalculatePrice();
        updateSelectedSeatsListUI();
    }

    private void recalculatePrice() {
        DecimalFormat fmt = new DecimalFormat("#,###");
        double ticketTotal = 0;

        for (ShowtimeSeatResponse seat : selectedSeatsList) {
            double basePrice = 0;
            if (seat.getPrice() != null) {
                basePrice = seat.getPrice();
            } else {
                char row = seat.getRow() != null && !seat.getRow().isEmpty() ? seat.getRow().charAt(0) : 'A';
                if (row >= 'A' && row <= 'C') basePrice = PRICE_NORMAL;
                else if (row >= 'D' && row <= 'I') basePrice = PRICE_VIP;
                else if (row >= 'J' && row <= 'L') basePrice = PRICE_DOUBLE;
            }
            
            String category = seatCategoryMap.get(seat.getSeatId());
            if ("CHILD".equalsIgnoreCase(category)) {
                ticketTotal += basePrice * 0.8;
            } else {
                ticketTotal += basePrice;
            }
        }

        double foodCost = popcornCheckBox.isChecked() ? popcornPrice : 0;
        double discount = 0;
        if (voucherApplied) {
            discount = (ticketTotal + foodCost) * DISCOUNT_RATE;
        }

        double grandTotal = ticketTotal + foodCost - discount;

        ticketCostView.setText(fmt.format(ticketTotal) + " đ");
        foodCostView.setText(fmt.format(foodCost) + " đ");
        discountView.setText("-" + fmt.format(discount) + " đ");
        totalView.setText(fmt.format(grandTotal) + " đ");
    }

    private void confirmBooking() {
        if (selectedSeatsList.isEmpty()) {
            Toast.makeText(getContext(), LanguageManager.get(getContext(), "Vui lòng chọn ít nhất 1 ghế", "Please select at least 1 seat"), Toast.LENGTH_SHORT).show();
            return;
        }

        UserResponse user = SharedPrefManager.getInstance(getContext()).getUser();
        if (user == null) {
            Toast.makeText(getContext(), LanguageManager.get(getContext(), "Vui lòng đăng nhập để tiếp tục", "Please log in to continue"), Toast.LENGTH_SHORT).show();
            if (listener != null) {
                listener.onNavigateToLogin();
            }
            return;
        }

        Long userId = user.getId();
        List<Long> seatIds = new ArrayList<>();
        for (ShowtimeSeatResponse seat : selectedSeatsList) {
            seatIds.add(seat.getSeatId());
        }

        BookingRequest request = new BookingRequest(userId, showtimeId, seatIds);
        bookingRepository.createBooking(request, new RepositoryCallback<BookingResponse>() {
            @Override
            public void onSuccess(BookingResponse initialBooking) {
                if (getActivity() == null) return;
                
                if (popcornCheckBox.isChecked()) {
                    bookingRepository.addComboToBooking(initialBooking.getId(), 1L, 1, new RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            checkAndApplyVoucher(initialBooking.getId());
                        }

                        @Override
                        public void onError(String error) {
                            if (getActivity() == null) return;
                            Toast.makeText(getContext(), LanguageManager.get(getContext(), "Lỗi thêm bắp rang: ", "Failed to add popcorn: ") + error, Toast.LENGTH_SHORT).show();
                            checkAndApplyVoucher(initialBooking.getId());
                        }
                    });
                } else {
                    checkAndApplyVoucher(initialBooking.getId());
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() == null) return;
                Toast.makeText(getContext(), LanguageManager.get(getContext(), "Lỗi đặt vé: ", "Failed to create booking: ") + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkAndApplyVoucher(Long bookingId) {
        String voucherCode = voucherInput.getText().toString().trim();
        if (!voucherCode.isEmpty() && voucherApplied) {
            bookingRepository.applyPromotion(bookingId, voucherCode, new RepositoryCallback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    fetchFinalBookingAndNavigate(bookingId);
                }

                @Override
                public void onError(String error) {
                    if (getActivity() == null) return;
                    Toast.makeText(getContext(), LanguageManager.get(getContext(), "Mã giảm giá không hợp lệ: ", "Invalid promo code: ") + error, Toast.LENGTH_SHORT).show();
                    fetchFinalBookingAndNavigate(bookingId);
                }
            });
        } else {
            fetchFinalBookingAndNavigate(bookingId);
        }
    }

    private void fetchFinalBookingAndNavigate(Long bookingId) {
        bookingRepository.getBookingById(bookingId, new RepositoryCallback<BookingResponse>() {
            @Override
            public void onSuccess(BookingResponse finalBooking) {
                if (getActivity() == null) return;
                if (listener != null) {
                    listener.onBookingConfirmed(finalBooking);
                }
            }

            @Override
            public void onError(String error) {
                if (getActivity() == null) return;
                Toast.makeText(getContext(), LanguageManager.get(getContext(), "Lỗi tải thông tin hóa đơn: ", "Failed to load invoice details: ") + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void updateSelectedSeatsListUI() {
        if (selectedSeatsListContainer == null) return;
        selectedSeatsListContainer.removeAllViews();
        if (selectedSeatsList.isEmpty()) {
            return;
        }

        TextView header = new TextView(getContext());
        header.setText(LanguageManager.get(getContext(), "Ghế Đã Chọn & Loại Vé", "Selected Seats & Categories"));
        header.setTextColor(Color.WHITE);
        header.setTextSize(16);
        header.setTypeface(null, Typeface.BOLD);
        header.setPadding(0, 8, 0, 8);
        selectedSeatsListContainer.addView(header);

        for (final ShowtimeSeatResponse seat : selectedSeatsList) {
            LinearLayout row = new LinearLayout(getContext());
            row.setLayoutParams(new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            ));
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, 4, 0, 4);

            TextView seatName = new TextView(getContext());
            LinearLayout.LayoutParams seatNameLp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
            seatName.setLayoutParams(seatNameLp);
            seatName.setText(LanguageManager.get(getContext(), "Ghế ", "Seat ") + seat.getRow() + seat.getSeatNumber() + " (" + seat.getSeatType() + ")");
            seatName.setTextColor(Color.WHITE);
            seatName.setTextSize(14);
            row.addView(seatName);

            TextView seatPrice = new TextView(getContext());
            LinearLayout.LayoutParams seatPriceLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            seatPriceLp.rightMargin = 16;
            seatPrice.setLayoutParams(seatPriceLp);
            
            double originalPrice = 0;
            if (seat.getPrice() != null) {
                originalPrice = seat.getPrice();
            } else {
                char r = seat.getRow() != null && !seat.getRow().isEmpty() ? seat.getRow().charAt(0) : 'A';
                if (r >= 'A' && r <= 'C') originalPrice = PRICE_NORMAL;
                else if (r >= 'D' && r <= 'I') originalPrice = PRICE_VIP;
                else if (r >= 'J' && r <= 'L') originalPrice = PRICE_DOUBLE;
            }
            
            String category = seatCategoryMap.get(seat.getSeatId());
            if (category == null) {
                category = "ADULT";
                seatCategoryMap.put(seat.getSeatId(), "ADULT");
            }
            
            double price = "CHILD".equals(category) ? originalPrice * 0.8 : originalPrice;
            DecimalFormat fmt = new DecimalFormat("#,###");
            seatPrice.setText(fmt.format(price) + " đ");
            seatPrice.setTextColor(Color.parseColor("#F59E0B"));
            seatPrice.setTextSize(14);
            seatPrice.setTypeface(null, Typeface.BOLD);
            row.addView(seatPrice);

            android.widget.Spinner spinner = new android.widget.Spinner(getContext());
            List<String> options = Arrays.asList(
                LanguageManager.get(getContext(), "Người lớn", "Adult"),
                LanguageManager.get(getContext(), "Trẻ em (-20%)", "Child (-20%)")
            );
            android.widget.ArrayAdapter<String> adapter = new android.widget.ArrayAdapter<String>(
                getContext(), 
                android.R.layout.simple_spinner_item, 
                options
            ) {
                @NonNull
                @Override
                public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                    View v = super.getView(position, convertView, parent);
                    if (v instanceof TextView) {
                        ((TextView) v).setTextColor(Color.WHITE);
                        ((TextView) v).setTextSize(14);
                    }
                    return v;
                }
                
                @Override
                public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
                    View v = super.getDropDownView(position, convertView, parent);
                    if (v instanceof TextView) {
                        ((TextView) v).setTextColor(Color.BLACK);
                        ((TextView) v).setTextSize(14);
                    }
                    return v;
                }
            };
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinner.setAdapter(adapter);
            
            if ("CHILD".equals(category)) {
                spinner.setSelection(1);
            } else {
                spinner.setSelection(0);
            }
            
            spinner.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(android.widget.AdapterView<?> parent, View view, int position, long id) {
                    String newCat = position == 1 ? "CHILD" : "ADULT";
                    String currentCat = seatCategoryMap.get(seat.getSeatId());
                    if (!newCat.equals(currentCat)) {
                        seatCategoryMap.put(seat.getSeatId(), newCat);
                        recalculatePrice();
                        updateSelectedSeatsListUI();
                    }
                }

                @Override
                public void onNothingSelected(android.widget.AdapterView<?> parent) {}
            });
            
            row.addView(spinner);
            selectedSeatsListContainer.addView(row);
        }
    }
}
