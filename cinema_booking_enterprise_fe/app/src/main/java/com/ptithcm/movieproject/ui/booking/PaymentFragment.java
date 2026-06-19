package com.ptithcm.movieproject.ui.booking;

import android.app.AlertDialog;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.MediaPlayer;
import android.media.RingtoneManager;
import android.net.Uri;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.ptithcm.movieproject.R;

import com.ptithcm.movieproject.repositories.BookingRepository;
import com.ptithcm.movieproject.repositories.RepositoryCallback;
import com.ptithcm.movieproject.response.BookingResponse;
import com.ptithcm.movieproject.storage.SharedPrefManager;
import com.ptithcm.movieproject.storage.LanguageManager;

import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class PaymentFragment extends Fragment {

    public interface OnPaymentCompleteListener {
        void onPaymentCompleted();
        void onPaymentCancelled();
    }

    private static final String ARG_BOOKING_JSON = "booking_json";

    private OnPaymentCompleteListener listener;
    private CountDownTimer countDownTimer;
    private TextView timerView;
    private TextView statusView;
    private Button confirmButton;
    private boolean isPaid = false;
    private MediaPlayer mediaPlayer;
    
    private BookingResponse booking;
    private BookingRepository bookingRepository;
    private String transactionCode;
    private TextView transCodeValueView;
    
    private String movieTitle;
    private String showtime;
    private double totalPrice;

    public static PaymentFragment newInstance(BookingResponse booking) {
        PaymentFragment fragment = new PaymentFragment();
        Bundle args = new Bundle();
        args.putString(ARG_BOOKING_JSON, new com.google.gson.Gson().toJson(booking));
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        bookingRepository = new BookingRepository();
        if (getArguments() != null) {
            String bookingJson = getArguments().getString(ARG_BOOKING_JSON);
            if (bookingJson != null) {
                booking = new com.google.gson.Gson().fromJson(bookingJson, BookingResponse.class);
            }
        }
        if (booking != null) {
            movieTitle = booking.getMovieTitle();
            showtime = booking.getShowtime();
            totalPrice = booking.getFinalAmount() != null ? booking.getFinalAmount() : 0.0;
        }
        if (listener == null && getParentFragment() instanceof OnPaymentCompleteListener) {
            listener = (OnPaymentCompleteListener) getParentFragment();
        }
    }

    public void setOnPaymentCompleteListener(OnPaymentCompleteListener listener) {
        this.listener = listener;
    }

    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        if (context instanceof OnPaymentCompleteListener) {
            listener = (OnPaymentCompleteListener) context;
        }
        try {
            Uri notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION);
            if (notificationUri != null) {
                mediaPlayer = new MediaPlayer();
                mediaPlayer.setAudioAttributes(
                        new android.media.AudioAttributes.Builder()
                                .setUsage(android.media.AudioAttributes.USAGE_NOTIFICATION)
                                .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                                .build()
                );
                mediaPlayer.setDataSource(context, notificationUri);
                mediaPlayer.setOnPreparedListener(MediaPlayer::start);
                mediaPlayer.prepareAsync();
            }
        } catch (Exception ignored) {
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        if (mediaPlayer != null) {
            mediaPlayer.release();
            mediaPlayer = null;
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

        TextView headerView = new TextView(getContext());
        LinearLayout.LayoutParams headerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        headerLp.bottomMargin = 4;
        headerView.setLayoutParams(headerLp);
        headerView.setText(LanguageManager.get(getContext(), "Thanh Toán", "Payment"));
        headerView.setTextSize(24);
        headerView.setTextColor(Color.WHITE);
        headerView.setTypeface(null, Typeface.BOLD);
        mainLayout.addView(headerView);

        LinearLayout.LayoutParams infoSpacing = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 20
        );
        mainLayout.addView(new TextView(getContext()), infoSpacing);

        LinearLayout infoCard = new LinearLayout(getContext());
        infoCard.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        infoCard.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable infoCardBg = new GradientDrawable();
        infoCardBg.setCornerRadius(12);
        infoCardBg.setColor(Color.parseColor("#131520"));
        infoCard.setBackground(infoCardBg);
        infoCard.setPadding(20, 20, 20, 20);

        addInfoRow(infoCard, LanguageManager.get(getContext(), "Phim", "Movie"), movieTitle != null ? movieTitle : "");
        addInfoRow(infoCard, LanguageManager.get(getContext(), "Suất Chiếu", "Showtime"), showtime != null ? showtime : "");
        addInfoRow(infoCard, LanguageManager.get(getContext(), "Ghế", "Seats"), booking != null && booking.getSeats() != null ? booking.getSeats() : "");
        
        boolean hasPopcorn = booking != null && booking.getSubtotalFood() != null && booking.getSubtotalFood() > 0;
        addInfoRow(infoCard, LanguageManager.get(getContext(), "Bắp Rang", "Popcorn"), hasPopcorn ? LanguageManager.get(getContext(), "Có", "Yes") : LanguageManager.get(getContext(), "Không", "No"));

        Locale langLocale = "en".equals(SharedPrefManager.getInstance(getContext()).getLanguage()) ? Locale.US : new Locale("vi", "VN");
        String bookingDate = booking != null && booking.getCreatedAt() != null ? booking.getCreatedAt() : new SimpleDateFormat("dd/MM/yyyy HH:mm",
                langLocale).format(new Date());
        addInfoRow(infoCard, LanguageManager.get(getContext(), "Ngày Đặt", "Booking Date"), bookingDate);

        DecimalFormat fmt = new DecimalFormat("#,###");
        addInfoRow(infoCard, LanguageManager.get(getContext(), "Tổng Tiền", "Total Price"), fmt.format(totalPrice) + " VND");

        addInfoRow(infoCard, LanguageManager.get(getContext(), "Ngân hàng", "Bank"), "CINEPASS BANK");
        addInfoRow(infoCard, LanguageManager.get(getContext(), "Số tài khoản", "Account Number"), "9999-CINE-PASS");
        transCodeValueView = addInfoRow(infoCard, LanguageManager.get(getContext(), "Nội dung chuyển khoản", "Transfer Description"), LanguageManager.get(getContext(), "Đang khởi tạo...", "Initializing..."));

        mainLayout.addView(infoCard);

        LinearLayout.LayoutParams qrSpacing = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 24
        );
        mainLayout.addView(new TextView(getContext()), qrSpacing);

        TextView qrLabel = new TextView(getContext());
        LinearLayout.LayoutParams qrLabelLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        qrLabelLp.bottomMargin = 12;
        qrLabel.setLayoutParams(qrLabelLp);
        qrLabel.setText(LanguageManager.get(getContext(), "Quét Mã QR Để Thanh Toán", "Scan QR Code To Pay"));
        qrLabel.setTextSize(16);
        qrLabel.setTextColor(Color.WHITE);
        qrLabel.setTypeface(null, Typeface.BOLD);
        qrLabel.setGravity(Gravity.CENTER);
        mainLayout.addView(qrLabel);

        ImageView qrView = new ImageView(getContext());
        LinearLayout.LayoutParams qrLp = new LinearLayout.LayoutParams(240, 240);
        qrLp.gravity = Gravity.CENTER_HORIZONTAL;
        qrLp.bottomMargin = 8;
        qrView.setLayoutParams(qrLp);
        qrView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        Bitmap qrPlaceholder = BitmapFactory.decodeResource(getResources(), R.drawable.ic_qr_code);
        if (qrPlaceholder != null) {
            qrView.setImageBitmap(qrPlaceholder);
        }
        GradientDrawable qrBg = new GradientDrawable();
        qrBg.setCornerRadius(12);
        qrBg.setColor(Color.WHITE);
        qrView.setBackground(qrBg);
        qrView.setPadding(16, 16, 16, 16);
        qrView.setClipToOutline(true);
        mainLayout.addView(qrView);

        TextView qrHint = new TextView(getContext());
        LinearLayout.LayoutParams qrHintLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        qrHintLp.bottomMargin = 24;
        qrHint.setLayoutParams(qrHintLp);
        qrHint.setText(LanguageManager.get(getContext(), "Vui lòng quét mã QR bằng ứng dụng ngân hàng", "Please scan the QR code using your banking app"));
        qrHint.setTextSize(12);
        qrHint.setTextColor(Color.parseColor("#A0AEC0"));
        qrHint.setGravity(Gravity.CENTER);
        mainLayout.addView(qrHint);

        timerView = new TextView(getContext());
        LinearLayout.LayoutParams timerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        timerLp.bottomMargin = 8;
        timerView.setLayoutParams(timerLp);
        timerView.setText("10:00");
        timerView.setTextSize(36);
        timerView.setTextColor(Color.parseColor("#E11D48"));
        timerView.setTypeface(null, Typeface.BOLD);
        timerView.setGravity(Gravity.CENTER);
        mainLayout.addView(timerView);

        statusView = new TextView(getContext());
        LinearLayout.LayoutParams statusLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        statusLp.bottomMargin = 24;
        statusView.setLayoutParams(statusLp);
        statusView.setText(LanguageManager.get(getContext(), "Chờ thanh toán...", "Waiting for payment..."));
        statusView.setTextSize(14);
        statusView.setTextColor(Color.parseColor("#A0AEC0"));
        statusView.setGravity(Gravity.CENTER);
        mainLayout.addView(statusView);

        confirmButton = new Button(getContext());
        confirmButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                52
        ));
        confirmButton.setText(LanguageManager.get(getContext(), "Xác Nhận Thanh Toán", "Confirm Payment"));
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
                processPayment();
            }
        });
        mainLayout.addView(confirmButton);

        LinearLayout.LayoutParams cancelSpacing = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 12
        );
        mainLayout.addView(new TextView(getContext()), cancelSpacing);

        Button cancelButton = new Button(getContext());
        cancelButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                48
        ));
        cancelButton.setText(LanguageManager.get(getContext(), "Hủy Thanh Toán", "Cancel Payment"));
        cancelButton.setTextColor(Color.parseColor("#A0AEC0"));
        cancelButton.setTextSize(14);
        GradientDrawable cancelBg = new GradientDrawable();
        cancelBg.setCornerRadius(12);
        cancelBg.setColor(Color.parseColor("#131520"));
        cancelBg.setStroke(1, Color.parseColor("#2D3748"));
        cancelButton.setBackground(cancelBg);
        cancelButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (countDownTimer != null) {
                    countDownTimer.cancel();
                }
                if (listener != null) {
                    listener.onPaymentCancelled();
                }
            }
        });
        mainLayout.addView(cancelButton);

        scrollView.addView(mainLayout);
        return scrollView;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        startTimer();
        if (booking != null) {
            bookingRepository.initiatePayment(booking.getId(), new RepositoryCallback<String>() {
                @Override
                public void onSuccess(String paymentUrl) {
                    if (getActivity() == null) return;
                    if (paymentUrl != null && paymentUrl.contains("transactionCode=")) {
                        int idx = paymentUrl.indexOf("transactionCode=");
                        transactionCode = paymentUrl.substring(idx + "transactionCode=".length());
                    } else {
                        transactionCode = "VNP_" + java.util.UUID.randomUUID().toString().substring(0, 10).toUpperCase();
                    }
                    if (transCodeValueView != null) {
                        transCodeValueView.setText(transactionCode);
                    }
                }

                @Override
                public void onError(String error) {
                    if (getActivity() == null) return;
                    Toast.makeText(getContext(), LanguageManager.get(getContext(), "Lỗi khởi tạo thanh toán: ", "Failed to initialize payment: ") + error, Toast.LENGTH_SHORT).show();
                    transactionCode = "VNP_" + java.util.UUID.randomUUID().toString().substring(0, 10).toUpperCase();
                    if (transCodeValueView != null) {
                        transCodeValueView.setText(transactionCode);
                    }
                }
            });
        }
    }

    private TextView addInfoRow(LinearLayout parent, String label, String value) {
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
        labelView.setPadding(0, 6, 0, 6);
        row.addView(labelView);

        TextView valueView = new TextView(getContext());
        valueView.setLayoutParams(new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f
        ));
        valueView.setText(value);
        valueView.setTextSize(14);
        valueView.setTextColor(Color.WHITE);
        valueView.setTypeface(null, Typeface.BOLD);
        valueView.setGravity(Gravity.END);
        valueView.setPadding(0, 6, 0, 6);
        row.addView(valueView);

        parent.addView(row);
        return valueView;
    }

    private void startTimer() {
        countDownTimer = new CountDownTimer(600000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                long minutes = millisUntilFinished / 60000;
                long seconds = (millisUntilFinished % 60000) / 1000;
                timerView.setText(String.format(Locale.US, "%02d:%02d", minutes, seconds));

                if (millisUntilFinished < 60000) {
                    timerView.setTextColor(Color.parseColor("#E11D48"));
                    statusView.setText(LanguageManager.get(getContext(), "Sắp hết thời gian!", "Time is running out!"));
                    statusView.setTextColor(Color.parseColor("#E11D48"));
                }
            }

            @Override
            public void onFinish() {
                timerView.setText("00:00");
                statusView.setText(LanguageManager.get(getContext(), "Đã hết thời gian thanh toán", "Payment time expired"));
                statusView.setTextColor(Color.parseColor("#E11D48"));
                confirmButton.setEnabled(false);
                confirmButton.setAlpha(0.5f);
                if (!isPaid && listener != null) {
                    listener.onPaymentCancelled();
                }
            }
        }.start();
    }

    private void processPayment() {
        if (isPaid) return;
        if (transactionCode == null) {
            Toast.makeText(getContext(), LanguageManager.get(getContext(), "Vui lòng đợi khởi tạo giao dịch", "Please wait for transaction initialization"), Toast.LENGTH_SHORT).show();
            return;
        }

        confirmButton.setEnabled(false);
        confirmButton.setAlpha(0.5f);

        bookingRepository.confirmPaymentViaWebhook(transactionCode, new RepositoryCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                if (getActivity() == null) return;
                isPaid = true;

                if (countDownTimer != null) {
                    countDownTimer.cancel();
                }

                playSuccessSound();

                timerView.setText("00:00");
                statusView.setText(LanguageManager.get(getContext(), "Thanh toán thành công!", "Payment successful!"));
                statusView.setTextColor(Color.parseColor("#22C55E"));
                confirmButton.setText(LanguageManager.get(getContext(), "Đã Thanh Toán", "Paid"));

                new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        showSuccessDialog();
                    }
                }, 600);
            }

            @Override
            public void onError(String error) {
                if (getActivity() == null) return;
                confirmButton.setEnabled(true);
                confirmButton.setAlpha(1.0f);
                Toast.makeText(getContext(), LanguageManager.get(getContext(), "Lỗi xác nhận thanh toán: ", "Failed to confirm payment: ") + error, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void playSuccessSound() {
        if (mediaPlayer != null) {
            try {
                mediaPlayer.start();
            } catch (Exception ignored) {
            }
        }
    }

    private void showSuccessDialog() {
        int estimatedPoints = (int) (totalPrice / 1000);

        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setCancelable(false);

        LinearLayout dialogLayout = new LinearLayout(getContext());
        dialogLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        dialogLayout.setOrientation(LinearLayout.VERTICAL);
        dialogLayout.setPadding(32, 32, 32, 32);

        TextView checkView = new TextView(getContext());
        checkView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        checkView.setText("\u2705");
        checkView.setTextSize(48);
        checkView.setGravity(Gravity.CENTER);
        dialogLayout.addView(checkView);

        TextView successTitle = new TextView(getContext());
        LinearLayout.LayoutParams successTitleLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        successTitleLp.topMargin = 12;
        successTitleLp.bottomMargin = 8;
        successTitle.setLayoutParams(successTitleLp);
        successTitle.setText(LanguageManager.get(getContext(), "Thanh Toán Thành Công!", "Payment Successful!"));
        successTitle.setTextSize(20);
        successTitle.setGravity(Gravity.CENTER);
        successTitle.setTextColor(Color.WHITE);
        successTitle.setTypeface(null, Typeface.BOLD);
        dialogLayout.addView(successTitle);

        TextView pointsText = new TextView(getContext());
        pointsText.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        DecimalFormat fmt = new DecimalFormat("#,###");
        pointsText.setText(LanguageManager.get(getContext(), "Bạn đã nhận được +", "You received +") + fmt.format(estimatedPoints) + LanguageManager.get(getContext(), " điểm CinePass!", " CinePass points!"));
        pointsText.setTextSize(15);
        pointsText.setGravity(Gravity.CENTER);
        pointsText.setTextColor(Color.parseColor("#F59E0B"));
        dialogLayout.addView(pointsText);

        TextView thanksText = new TextView(getContext());
        LinearLayout.LayoutParams thanksLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        thanksLp.topMargin = 16;
        thanksText.setLayoutParams(thanksLp);
        thanksText.setText(LanguageManager.get(getContext(), "Cảm ơn bạn đã đặt vé tại CinePass!", "Thank you for booking at CinePass!"));
        thanksText.setTextSize(13);
        thanksText.setGravity(Gravity.CENTER);
        thanksText.setTextColor(Color.parseColor("#A0AEC0"));
        dialogLayout.addView(thanksText);

        builder.setView(dialogLayout);

        Button okButton = new Button(getContext());
        okButton.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                48
        ));
        okButton.setText(LanguageManager.get(getContext(), "Hoàn Tất", "Finish"));
        okButton.setTextColor(Color.WHITE);
        okButton.setTextSize(15);
        okButton.setTypeface(null, Typeface.BOLD);
        GradientDrawable okBg = new GradientDrawable();
        okBg.setCornerRadius(10);
        okBg.setColor(Color.parseColor("#E11D48"));
        okButton.setBackground(okBg);

        final AlertDialog dialog = builder.create();
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        dialog.show();
        dialog.getWindow().setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );

        okButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                if (listener != null) {
                    listener.onPaymentCompleted();
                }
            }
        });

        dialogLayout.addView(okButton);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
