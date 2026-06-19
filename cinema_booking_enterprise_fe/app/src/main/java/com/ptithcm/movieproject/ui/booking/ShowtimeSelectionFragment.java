package com.ptithcm.movieproject.ui.booking;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.model.GlideUrl;
import com.bumptech.glide.load.model.LazyHeaders;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.storage.SharedPrefManager;
import com.ptithcm.movieproject.storage.LanguageManager;
import com.ptithcm.movieproject.repositories.MovieRepository;
import com.ptithcm.movieproject.repositories.RepositoryCallback;
import com.ptithcm.movieproject.response.ShowtimeByMovieResponse;
import com.ptithcm.movieproject.response.MovieResponseDTO;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ShowtimeSelectionFragment extends Fragment {

    public interface OnShowtimeConfirmedListener {
        void onShowtimeConfirmed(Long showtimeId, String movieTitle, String showtime);
    }

    private static final String ARG_MOVIE_ID = "movie_id";
    private static final String ARG_MOVIE_TITLE = "movie_title";
    private static final String ARG_MOVIE_POSTER = "movie_poster";

    private OnShowtimeConfirmedListener listener;
    private Long movieId;
    private String movieTitle;
    private String moviePoster;
    private String selectedDate;
    private Long selectedShowtimeId;
    private String selectedTime;
    private LinearLayout dateContainer;
    private LinearLayout timeContainer;
    private Button confirmButton;
    private MovieRepository movieRepository;
    private List<ShowtimeByMovieResponse> showtimesList = new ArrayList<>();

    public static ShowtimeSelectionFragment newInstance(Long movieId, String title, String poster) {
        ShowtimeSelectionFragment fragment = new ShowtimeSelectionFragment();
        Bundle args = new Bundle();
        args.putLong(ARG_MOVIE_ID, movieId);
        args.putString(ARG_MOVIE_TITLE, title);
        args.putString(ARG_MOVIE_POSTER, poster);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        movieRepository = new MovieRepository();
        if (getArguments() != null) {
            movieId = getArguments().getLong(ARG_MOVIE_ID);
            movieTitle = getArguments().getString(ARG_MOVIE_TITLE);
            moviePoster = getArguments().getString(ARG_MOVIE_POSTER);
        }
        if (listener == null && getParentFragment() instanceof OnShowtimeConfirmedListener) {
            listener = (OnShowtimeConfirmedListener) getParentFragment();
        }
    }

    public void setOnShowtimeConfirmedListener(OnShowtimeConfirmedListener listener) {
        this.listener = listener;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnShowtimeConfirmedListener) {
            listener = (OnShowtimeConfirmedListener) context;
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
        scrollView.setPadding(24, 24, 24, 24);

        LinearLayout mainLayout = new LinearLayout(getContext());
        mainLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        mainLayout.setOrientation(LinearLayout.VERTICAL);

        ImageView posterView = new ImageView(getContext());
        LinearLayout.LayoutParams posterLp = new LinearLayout.LayoutParams(
                200, 280
        );
        posterLp.gravity = Gravity.CENTER_HORIZONTAL;
        posterLp.bottomMargin = 16;
        posterView.setLayoutParams(posterLp);
        if (moviePoster != null && !moviePoster.isEmpty()) {
            GlideUrl glideUrl = new GlideUrl(moviePoster, new LazyHeaders.Builder()
                    .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                    .build());
            Glide.with(this)
                    .load(glideUrl)
                    .placeholder(R.drawable.ic_ticket)
                    .into(posterView);
        } else {
            posterView.setImageDrawable(ContextCompat.getDrawable(getContext(), R.drawable.ic_ticket));
        }
        GradientDrawable posterBg = new GradientDrawable();
        posterBg.setCornerRadius(12);
        posterBg.setColor(Color.parseColor("#131520"));
        posterView.setBackground(posterBg);
        posterView.setPadding(4, 4, 4, 4);
        mainLayout.addView(posterView);

        TextView titleView = new TextView(getContext());
        LinearLayout.LayoutParams titleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        titleLp.bottomMargin = 4;
        titleView.setLayoutParams(titleLp);
        titleView.setText(movieTitle != null ? movieTitle : LanguageManager.get(getContext(), "Chọn Suất Chiếu", "Select Showtime"));
        titleView.setTextSize(22);
        titleView.setTextColor(Color.WHITE);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setGravity(Gravity.CENTER);
        mainLayout.addView(titleView);

        TextView subtitleView = new TextView(getContext());
        LinearLayout.LayoutParams subtitleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            );
        subtitleLp.bottomMargin = 24;
        subtitleView.setLayoutParams(subtitleLp);
        subtitleView.setText(LanguageManager.get(getContext(), "Vui lòng chọn ngày và suất chiếu", "Please select date and showtime"));
        subtitleView.setTextSize(14);
        subtitleView.setTextColor(Color.parseColor("#A0AEC0"));
        subtitleView.setGravity(Gravity.CENTER);
        mainLayout.addView(subtitleView);

        LinearLayout detailsContainer = new LinearLayout(getContext());
        detailsContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        detailsContainer.setOrientation(LinearLayout.VERTICAL);
        detailsContainer.setPadding(0, 0, 0, 16);
        mainLayout.addView(detailsContainer);

        loadMovieDetails(detailsContainer, posterView);

        TextView dateLabel = new TextView(getContext());
        LinearLayout.LayoutParams dateLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        dateLabelLp.bottomMargin = 12;
        dateLabel.setLayoutParams(dateLabelLp);
        dateLabel.setText(LanguageManager.get(getContext(), "Chọn Ngày", "Select Date"));
        dateLabel.setTextSize(16);
        dateLabel.setTextColor(Color.WHITE);
        dateLabel.setTypeface(null, Typeface.BOLD);
        mainLayout.addView(dateLabel);

        HorizontalScrollView dateScroll = new HorizontalScrollView(getContext());
        dateScroll.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        dateScroll.setHorizontalScrollBarEnabled(false);

        dateContainer = new LinearLayout(getContext());
        dateContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        dateContainer.setOrientation(LinearLayout.HORIZONTAL);
        dateScroll.addView(dateContainer);
        mainLayout.addView(dateScroll);

        LinearLayout.LayoutParams dateSpacing = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                24
        );
        mainLayout.addView(new TextView(getContext()), dateSpacing);

        TextView timeLabel = new TextView(getContext());
        LinearLayout.LayoutParams timeLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        timeLabelLp.bottomMargin = 12;
        timeLabel.setLayoutParams(timeLabelLp);
        timeLabel.setText(LanguageManager.get(getContext(), "Chọn Giờ Chiếu", "Select Showtime"));
        timeLabel.setTextSize(16);
        timeLabel.setTextColor(Color.WHITE);
        timeLabel.setTypeface(null, Typeface.BOLD);
        mainLayout.addView(timeLabel);

        timeContainer = new LinearLayout(getContext());
        timeContainer.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        timeContainer.setOrientation(LinearLayout.VERTICAL);
        mainLayout.addView(timeContainer);

        LinearLayout.LayoutParams btnSpacing = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                32
        );
        mainLayout.addView(new TextView(getContext()), btnSpacing);

        confirmButton = new Button(getContext());
        LinearLayout.LayoutParams confirmLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                52
        );
        confirmButton.setLayoutParams(confirmLp);
        confirmButton.setText(LanguageManager.get(getContext(), "Xác Nhận Đặt Vé", "Confirm Booking"));
        confirmButton.setTextColor(Color.WHITE);
        confirmButton.setTextSize(16);
        confirmButton.setTypeface(null, Typeface.BOLD);
        GradientDrawable confirmBg = new GradientDrawable();
        confirmBg.setCornerRadius(12);
        confirmBg.setColor(Color.parseColor("#E11D48"));
        confirmButton.setBackground(confirmBg);
        confirmButton.setEnabled(false);
        confirmButton.setAlpha(0.5f);
        confirmButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null && selectedDate != null && selectedTime != null && selectedShowtimeId != null) {
                    listener.onShowtimeConfirmed(selectedShowtimeId, movieTitle, selectedDate + " " + selectedTime);
                }
            }
        });
        mainLayout.addView(confirmButton);

        scrollView.addView(mainLayout);
        return scrollView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        populateDates();
        if (dateContainer.getChildCount() > 0) {
            dateContainer.getChildAt(0).performClick();
        }
    }

    private void populateDates() {
        Locale dateLocale = "en".equals(SharedPrefManager.getInstance(getContext()).getLanguage()) ? Locale.US : new Locale("vi", "VN");
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM (EEE)", dateLocale);
        SimpleDateFormat fullFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        Calendar calendar = Calendar.getInstance();

        for (int i = 0; i < 5; i++) {
            final String fullDate = fullFormat.format(calendar.getTime());
            final String displayDate = dateFormat.format(calendar.getTime());

            TextView dateChip = new TextView(getContext());
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
            );
            chipLp.rightMargin = 12;
            chipLp.setMargins(0, 0, 12, 0);
            dateChip.setLayoutParams(chipLp);
            dateChip.setText(displayDate);
            dateChip.setTextSize(14);
            dateChip.setTextColor(Color.parseColor("#A0AEC0"));
            dateChip.setGravity(Gravity.CENTER);
            dateChip.setPadding(20, 12, 20, 12);

            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setCornerRadius(20);
            chipBg.setColor(Color.parseColor("#131520"));
            chipBg.setStroke(1, Color.parseColor("#2D3748"));
            dateChip.setBackground(chipBg);

            dateChip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedDate = fullDate;
                    resetDateSelection();
                    GradientDrawable bg = (GradientDrawable) dateChip.getBackground();
                    bg.setColor(Color.parseColor("#E11D48"));
                    bg.setStroke(1, Color.parseColor("#E11D48"));
                    dateChip.setTextColor(Color.WHITE);
                    fetchShowtimesForDate(fullDate);
                }
            });

            dateContainer.addView(dateChip);
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }
    }

    private void resetDateSelection() {
        for (int i = 0; i < dateContainer.getChildCount(); i++) {
            TextView chip = (TextView) dateContainer.getChildAt(i);
            chip.setTextColor(Color.parseColor("#A0AEC0"));
            GradientDrawable bg = (GradientDrawable) chip.getBackground();
            bg.setColor(Color.parseColor("#131520"));
            bg.setStroke(1, Color.parseColor("#2D3748"));
        }
    }

    private void fetchShowtimesForDate(String date) {
        selectedTime = null;
        selectedShowtimeId = null;
        confirmButton.setEnabled(false);
        confirmButton.setAlpha(0.5f);
        timeContainer.removeAllViews();

        ProgressBar progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleLarge);
        LinearLayout.LayoutParams progressLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        progressLp.gravity = Gravity.CENTER_HORIZONTAL;
        progressLp.topMargin = 40;
        progressLp.bottomMargin = 40;
        progressBar.setLayoutParams(progressLp);
        timeContainer.addView(progressBar);

        movieRepository.getShowtimesByMovie(movieId, date, new RepositoryCallback<List<ShowtimeByMovieResponse>>() {
            @Override
            public void onSuccess(List<ShowtimeByMovieResponse> result) {
                if (getActivity() == null) return;
                timeContainer.removeView(progressBar);
                showtimesList.clear();
                if (result != null) {
                    showtimesList.addAll(result);
                }
                populateTimeSlotsDynamic();
            }

            @Override
            public void onError(String errorMessage) {
                if (getActivity() == null) return;
                timeContainer.removeAllViews();
                
                TextView errorText = new TextView(getContext());
                errorText.setText(LanguageManager.get(getContext(), 
                    "Không thể kết nối đến máy chủ: " + errorMessage, 
                    "Failed to connect to server: " + errorMessage));
                errorText.setTextColor(Color.parseColor("#A0AEC0"));
                errorText.setTextSize(14);
                errorText.setGravity(Gravity.CENTER);
                errorText.setPadding(0, 40, 0, 40);
                timeContainer.addView(errorText);
                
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
                    fetchShowtimesForDate(date);
                });
                timeContainer.addView(retryBtn);
            }
        });
    }

    private void populateTimeSlotsDynamic() {
        timeContainer.removeAllViews();
        if (showtimesList.isEmpty()) {
            TextView emptyText = new TextView(getContext());
            emptyText.setText(LanguageManager.get(getContext(), "Không có suất chiếu nào cho ngày này", "No showtimes available for this date"));
            emptyText.setTextColor(Color.parseColor("#A0AEC0"));
            emptyText.setTextSize(14);
            emptyText.setGravity(Gravity.CENTER);
            emptyText.setPadding(0, 40, 0, 40);
            timeContainer.addView(emptyText);
            return;
        }

        LinearLayout currentRow = null;
        for (int i = 0; i < showtimesList.size(); i++) {
            if (i % 3 == 0) {
                currentRow = new LinearLayout(getContext());
                LinearLayout.LayoutParams rowLp = new LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                );
                rowLp.bottomMargin = 12;
                currentRow.setLayoutParams(rowLp);
                currentRow.setOrientation(LinearLayout.HORIZONTAL);
                currentRow.setWeightSum(3);
                timeContainer.addView(currentRow);
            }

            final ShowtimeByMovieResponse slot = showtimesList.get(i);

            String timeStr = slot.getStartTime();
            if (timeStr.contains("T")) {
                String[] parts = timeStr.split("T");
                if (parts.length > 1) {
                    timeStr = parts[1].substring(0, 5);
                }
            } else if (timeStr.contains(" ")) {
                String[] parts = timeStr.split(" ");
                if (parts.length > 1) {
                    timeStr = parts[1].substring(0, 5);
                }
            }

            TextView timeChip = new TextView(getContext());
            LinearLayout.LayoutParams chipLp = new LinearLayout.LayoutParams(
                    0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
            );
            chipLp.rightMargin = (i % 3 < 2) ? 8 : 0;
            timeChip.setLayoutParams(chipLp);

            String displayName = timeStr + " - " + slot.getRoomName() + "\n" + slot.getCinemaName();
            timeChip.setText(displayName);
            timeChip.setTextSize(11);
            timeChip.setGravity(Gravity.CENTER);
            timeChip.setPadding(8, 12, 8, 12);

            GradientDrawable chipBg = new GradientDrawable();
            chipBg.setCornerRadius(10);
            chipBg.setColor(Color.parseColor("#131520"));
            chipBg.setStroke(1, Color.parseColor("#2D3748"));
            timeChip.setBackground(chipBg);
            timeChip.setTextColor(Color.parseColor("#A0AEC0"));

            final String finalTimeStr = timeStr + " (" + slot.getCinemaName() + ")";
            timeChip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    selectedShowtimeId = slot.getId();
                    selectedTime = finalTimeStr;
                    resetTimeSelection();
                    GradientDrawable bg = (GradientDrawable) timeChip.getBackground();
                    bg.setColor(Color.parseColor("#E11D48"));
                    bg.setStroke(1, Color.parseColor("#E11D48"));
                    timeChip.setTextColor(Color.WHITE);
                    checkConfirmEnabled();
                }
            });

            currentRow.addView(timeChip);
        }
    }

    private void resetTimeSelection() {
        for (int i = 0; i < timeContainer.getChildCount(); i++) {
            View child = timeContainer.getChildAt(i);
            if (child instanceof LinearLayout) {
                LinearLayout row = (LinearLayout) child;
                for (int j = 0; j < row.getChildCount(); j++) {
                    View item = row.getChildAt(j);
                    if (item instanceof TextView) {
                        TextView chip = (TextView) item;
                        chip.setTextColor(Color.parseColor("#A0AEC0"));
                        GradientDrawable bg = (GradientDrawable) chip.getBackground();
                        bg.setColor(Color.parseColor("#131520"));
                        bg.setStroke(1, Color.parseColor("#2D3748"));
                    }
                }
            }
        }
    }

    private void checkConfirmEnabled() {
        boolean enabled = selectedDate != null && selectedTime != null && selectedShowtimeId != null;
        confirmButton.setEnabled(enabled);
        confirmButton.setAlpha(enabled ? 1.0f : 0.5f);
    }

    private void loadMovieDetails(LinearLayout detailsContainer, ImageView posterView) {
        movieRepository.getMovieById(movieId, new RepositoryCallback<MovieResponseDTO>() {
            @Override
            public void onSuccess(MovieResponseDTO movie) {
                if (getActivity() == null || getContext() == null) return;
                
                // Update poster image in case the CDN bypass is needed or we got new info
                if (movie.getPosterUrl() != null && !movie.getPosterUrl().isEmpty()) {
                    GlideUrl glideUrl = new GlideUrl(movie.getPosterUrl(), new LazyHeaders.Builder()
                            .addHeader("User-Agent", "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36")
                            .build());
                    Glide.with(ShowtimeSelectionFragment.this)
                            .load(glideUrl)
                            .placeholder(R.drawable.ic_ticket)
                            .into(posterView);
                }

                detailsContainer.removeAllViews();
                
                boolean isComingSoon = "COMING_SOON".equalsIgnoreCase(movie.getStatus());
                
                if (!isComingSoon) {
                    addDetailRow(detailsContainer, 
                        LanguageManager.get(getContext(), "Giới hạn tuổi:", "Age Limit:"), 
                        (movie.getAgeLimit() != null ? movie.getAgeLimit() + "+" : "N/A"));
                        
                    addDetailRow(detailsContainer, 
                        LanguageManager.get(getContext(), "Thời lượng:", "Duration:"), 
                        (movie.getDurationMinutes() != null ? movie.getDurationMinutes() + " " + LanguageManager.get(getContext(), "phút", "mins") : "N/A"));
                        
                    addDetailRow(detailsContainer, 
                        LanguageManager.get(getContext(), "Quốc gia:", "Country:"), 
                        (movie.getCountry() != null ? movie.getCountry() : "N/A"));
                        
                    addDetailRow(detailsContainer, 
                        LanguageManager.get(getContext(), "Ngôn ngữ:", "Language:"), 
                        (movie.getLanguage() != null ? movie.getLanguage() : "N/A"));
                }
                
                // Always add Description
                if (movie.getDescription() != null && !movie.getDescription().isEmpty()) {
                    TextView descLabel = new TextView(getContext());
                    LinearLayout.LayoutParams descLabelLp = new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    );
                    descLabelLp.topMargin = 12;
                    descLabelLp.bottomMargin = 4;
                    descLabel.setLayoutParams(descLabelLp);
                    descLabel.setText(LanguageManager.get(getContext(), "Mô tả", "Description"));
                    descLabel.setTextSize(16);
                    descLabel.setTextColor(Color.WHITE);
                    descLabel.setTypeface(null, Typeface.BOLD);
                    detailsContainer.addView(descLabel);
                    
                    TextView descVal = new TextView(getContext());
                    descVal.setLayoutParams(new LinearLayout.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                    ));
                    descVal.setText(movie.getDescription());
                    descVal.setTextSize(14);
                    descVal.setTextColor(Color.parseColor("#A0AEC0"));
                    detailsContainer.addView(descVal);
                }
            }

            @Override
            public void onError(String errorMessage) {
                // Ignore or log error
            }
        });
    }

    private void addDetailRow(LinearLayout container, String label, String value) {
        LinearLayout row = new LinearLayout(getContext());
        row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 4, 0, 4);
        
        TextView labelTv = new TextView(getContext());
        LinearLayout.LayoutParams labelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        labelLp.rightMargin = 8;
        labelTv.setLayoutParams(labelLp);
        labelTv.setText(label);
        labelTv.setTextSize(14);
        labelTv.setTextColor(Color.parseColor("#A0AEC0"));
        labelTv.setTypeface(null, Typeface.BOLD);
        
        TextView valTv = new TextView(getContext());
        valTv.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        valTv.setText(value);
        valTv.setTextSize(14);
        valTv.setTextColor(Color.WHITE);
        
        row.addView(labelTv);
        row.addView(valTv);
        container.addView(row);
    }
}
