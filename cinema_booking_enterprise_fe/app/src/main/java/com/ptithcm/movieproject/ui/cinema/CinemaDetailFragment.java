package com.ptithcm.movieproject.ui.cinema;

import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CenterCrop;
import com.bumptech.glide.load.resource.bitmap.RoundedCorners;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.storage.LanguageManager;

public class CinemaDetailFragment extends Fragment {

    private static final String ARG_CINEMA_NAME = "cinema_name";
    private static final String ARG_ADDRESS = "address";
    private static final String ARG_HOURS = "hours";
    private static final String ARG_PHONE = "phone";
    private static final String ARG_AMENITIES = "amenities";
    private static final String ARG_ACCENT_COLOR = "accent_color";
    private static final String ARG_IMAGE_URL = "image_url";

    private OnCinemaDetailListener listener;

    public interface OnCinemaDetailListener {
        void onNavigateBack();
    }

    public static CinemaDetailFragment newInstance(String cinemaName, String address, String hours, String phone, String amenities, int accentColor, String imageUrl) {
        CinemaDetailFragment fragment = new CinemaDetailFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CINEMA_NAME, cinemaName);
        args.putString(ARG_ADDRESS, address);
        args.putString(ARG_HOURS, hours);
        args.putString(ARG_PHONE, phone);
        args.putString(ARG_AMENITIES, amenities);
        args.putInt(ARG_ACCENT_COLOR, accentColor);
        args.putString(ARG_IMAGE_URL, imageUrl);
        fragment.setArguments(args);
        return fragment;
    }

    public void setOnCinemaDetailListener(OnCinemaDetailListener listener) {
        this.listener = listener;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnCinemaDetailListener) {
            listener = (OnCinemaDetailListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Bundle args = getArguments();
        String cinemaName = args != null ? args.getString(ARG_CINEMA_NAME, "") : "";
        String address = args != null ? args.getString(ARG_ADDRESS, "") : "";
        String hours = args != null ? args.getString(ARG_HOURS, "") : "";
        String phone = args != null ? args.getString(ARG_PHONE, "") : "";
        String amenities = args != null ? args.getString(ARG_AMENITIES, "") : "";
        int accentColor = args != null ? args.getInt(ARG_ACCENT_COLOR, Color.parseColor("#E11D48")) : Color.parseColor("#E11D48");
        String imageUrl = args != null ? args.getString(ARG_IMAGE_URL, "") : "";

        int bgColor = Color.parseColor("#0F111E");
        int cardBg = Color.parseColor("#131520");
        int textWhite = Color.WHITE;
        int textSecondary = Color.parseColor("#A0AEC0");

        ScrollView scrollView = new ScrollView(getContext());
        scrollView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        scrollView.setBackgroundColor(bgColor);
        scrollView.setFillViewport(true);

        LinearLayout mainLayout = new LinearLayout(getContext());
        mainLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        mainLayout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout headerLayout = new LinearLayout(getContext());
        headerLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(220)
        ));
        headerLayout.setOrientation(LinearLayout.VERTICAL);
        headerLayout.setGravity(Gravity.CENTER);
        headerLayout.setBackgroundColor(accentColor);
        headerLayout.setPadding(dpToPx(24), dpToPx(48), dpToPx(24), dpToPx(24));

        if (!TextUtils.isEmpty(imageUrl)) {
            ImageView headerImage = new ImageView(getContext());
            LinearLayout.LayoutParams imgLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.MATCH_PARENT
            );
            headerImage.setLayoutParams(imgLp);
            headerImage.setScaleType(ImageView.ScaleType.CENTER_CROP);
            Glide.with(this)
                    .load(imageUrl)
                    .transform(new CenterCrop(), new RoundedCorners(0))
                    .into(headerImage);
            headerLayout.addView(headerImage);
        }

        TextView nameText = new TextView(getContext());
        nameText.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        nameText.setText(cinemaName);
        nameText.setTextSize(26);
        nameText.setTypeface(null, Typeface.BOLD);
        nameText.setTextColor(textWhite);
        nameText.setGravity(Gravity.CENTER);
        nameText.setShadowLayer(6, 0, 2, Color.parseColor("#80000000"));
        if (TextUtils.isEmpty(imageUrl)) {
            headerLayout.addView(nameText);
        } else {
            nameText.setPadding(0, dpToPx(8), 0, 0);
            headerLayout.addView(nameText);
        }

        mainLayout.addView(headerLayout);

        LinearLayout contentLayout = new LinearLayout(getContext());
        contentLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setPadding(dpToPx(20), dpToPx(24), dpToPx(20), dpToPx(24));

        if (!TextUtils.isEmpty(address)) {
            contentLayout.addView(createInfoCard("address", address, cardBg, textWhite, textSecondary));
        }
        if (!TextUtils.isEmpty(hours)) {
            contentLayout.addView(createInfoCard("schedule", hours, cardBg, textWhite, textSecondary));
        }
        if (!TextUtils.isEmpty(phone)) {
            contentLayout.addView(createInfoCard("phone", phone, cardBg, textWhite, textSecondary));
        }
        if (!TextUtils.isEmpty(amenities)) {
            contentLayout.addView(createInfoCard("amenities", amenities, cardBg, textWhite, textSecondary));
        }

        GradientDrawable shape = new GradientDrawable();
        shape.setShape(GradientDrawable.RECTANGLE);
        shape.setCornerRadius(dpToPx(12));
        shape.setColor(accentColor);

        Button bookButton = new Button(getContext());
        LinearLayout.LayoutParams btnLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(52)
        );
        btnLp.setMargins(0, dpToPx(24), 0, 0);
        bookButton.setLayoutParams(btnLp);
        bookButton.setText(LanguageManager.get(getContext(), "Đặt Vé Ngay", "Book Tickets Now"));
        bookButton.setTextSize(16);
        bookButton.setTypeface(null, Typeface.BOLD);
        bookButton.setTextColor(textWhite);
        bookButton.setBackground(shape);
        bookButton.setAllCaps(false);
        bookButton.setTransformationMethod(null);
        bookButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onNavigateBack();
                }
            }
        });
        contentLayout.addView(bookButton);

        mainLayout.addView(contentLayout);
        scrollView.addView(mainLayout);

        return scrollView;
    }

    private View createInfoCard(String iconName, String detail, int cardBg, int textWhite, int textSecondary) {
        LinearLayout card = new LinearLayout(getContext());
        LinearLayout.LayoutParams cardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        cardLp.setMargins(0, 0, 0, dpToPx(12));
        card.setLayoutParams(cardLp);
        card.setOrientation(LinearLayout.HORIZONTAL);
        card.setPadding(dpToPx(16), dpToPx(16), dpToPx(16), dpToPx(16));

        GradientDrawable cardShape = new GradientDrawable();
        cardShape.setShape(GradientDrawable.RECTANGLE);
        cardShape.setCornerRadius(dpToPx(12));
        cardShape.setColor(cardBg);
        card.setBackground(cardShape);

        ImageView iconView = new ImageView(getContext());
        LinearLayout.LayoutParams iconLp = new LinearLayout.LayoutParams(
                dpToPx(40),
                dpToPx(40)
        );
        iconLp.setMargins(0, 0, dpToPx(12), 0);
        iconLp.gravity = Gravity.CENTER_VERTICAL;
        iconView.setLayoutParams(iconLp);
        iconView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        int iconRes = getIconResId(iconName);
        if (iconRes != 0) {
            iconView.setImageResource(iconRes);
        }
        iconView.setColorFilter(textSecondary);

        GradientDrawable iconBg = new GradientDrawable();
        iconBg.setShape(GradientDrawable.OVAL);
        iconBg.setColor(Color.parseColor("#1A202C"));
        iconView.setBackground(iconBg);
        iconView.setPadding(dpToPx(8), dpToPx(8), dpToPx(8), dpToPx(8));
        card.addView(iconView);

        LinearLayout textContainer = new LinearLayout(getContext());
        textContainer.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
        ));
        textContainer.setOrientation(LinearLayout.VERTICAL);

        String label;
        switch (iconName) {
            case "address": label = LanguageManager.get(getContext(), "Địa Chỉ", "Address"); break;
            case "schedule": label = LanguageManager.get(getContext(), "Giờ Hoạt Động", "Working Hours"); break;
            case "phone": label = LanguageManager.get(getContext(), "Số Điện Thoại", "Phone"); break;
            case "amenities": label = LanguageManager.get(getContext(), "Dịch Vụ Tiện Ích", "Amenities"); break;
            default: label = "";
        }

        TextView labelView = new TextView(getContext());
        labelView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        labelView.setText(label);
        labelView.setTextSize(12);
        labelView.setTextColor(textSecondary);
        textContainer.addView(labelView);

        TextView detailView = new TextView(getContext());
        detailView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        detailView.setText(detail);
        detailView.setTextSize(15);
        detailView.setTextColor(textWhite);
        detailView.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        detailView.setPadding(0, dpToPx(4), 0, 0);
        textContainer.addView(detailView);

        card.addView(textContainer);

        return card;
    }

    private int getIconResId(String iconName) {
        switch (iconName) {
            case "address": return R.drawable.ic_place;
            case "schedule": return R.drawable.ic_schedule;
            case "phone": return R.drawable.ic_phone;
            case "amenities": return R.drawable.ic_info;
            default: return 0;
        }
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }
}
