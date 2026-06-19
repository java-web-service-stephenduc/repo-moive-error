package com.ptithcm.movieproject.ui.profile;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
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
import androidx.fragment.app.Fragment;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.resource.bitmap.CircleCrop;
import com.ptithcm.movieproject.R;
import com.ptithcm.movieproject.response.UserResponse;
import com.ptithcm.movieproject.storage.SharedPrefManager;
import com.ptithcm.movieproject.storage.LanguageManager;

import java.io.InputStream;

public class ProfileFragment extends Fragment {

    private static final int PICK_IMAGE_REQUEST = 1001;

    private OnProfileActionListener listener;
    private SharedPrefManager prefManager;
    private ImageView avatarView;
    private TextView nameView;
    private TextView rankView;
    private TextView pointsView;
    private TextView emailView;
    private TextView phoneView;
    private View guestView;
    private View profileView;
    private Uri selectedAvatarUri;

    public interface OnProfileActionListener {
        void onChangePassword();
        void onLogout();
        void onNavigateToLogin();
    }

    public ProfileFragment() {}

    public void setOnProfileActionListener(OnProfileActionListener listener) {
        this.listener = listener;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnProfileActionListener) {
            listener = (OnProfileActionListener) context;
        }
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefManager = SharedPrefManager.getInstance(requireContext());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        int bgColor = Color.parseColor("#0F111E");
        int cardBg = Color.parseColor("#131520");
        int accentColor = Color.parseColor("#E11D48");
        int textWhite = Color.WHITE;
        int textSecondary = Color.parseColor("#A0AEC0");

        ScrollView scrollView = new ScrollView(getContext());
        scrollView.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        scrollView.setBackgroundColor(bgColor);
        scrollView.setFillViewport(true);

        LinearLayout containerLayout = new LinearLayout(getContext());
        containerLayout.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        containerLayout.setOrientation(LinearLayout.VERTICAL);

        buildGuestView(containerLayout, cardBg, accentColor, textWhite, textSecondary);
        buildProfileView(containerLayout, cardBg, accentColor, textWhite, textSecondary);

        scrollView.addView(containerLayout);
        return scrollView;
    }

    @Override
    public void onResume() {
        super.onResume();
        refreshState();
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE_REQUEST && resultCode == Activity.RESULT_OK && data != null && data.getData() != null) {
            selectedAvatarUri = data.getData();
            Glide.with(this)
                    .load(selectedAvatarUri)
                    .transform(new CircleCrop())
                    .into(avatarView);
            String uriString = selectedAvatarUri.toString();
            UserResponse user = prefManager.getUser();
            if (user != null) {
                user.setAvatarUrl(uriString);
                prefManager.saveUser(user);
            }
        }
    }

    private void buildGuestView(LinearLayout container, int cardBg, int accentColor, int textWhite, int textSecondary) {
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
        title.setText(LanguageManager.get(getContext(), "Hồ Sơ Của Tôi", "My Profile"));
        title.setTextSize(24);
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
        subtitle.setText(LanguageManager.get(getContext(), "Đăng nhập để xem và chỉnh sửa hồ sơ", "Sign in to view and edit your profile"));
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
        container.addView(guestView);
    }

    private void buildProfileView(LinearLayout container, int cardBg, int accentColor, int textWhite, int textSecondary) {
        LinearLayout layout = new LinearLayout(getContext());
        layout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        layout.setOrientation(LinearLayout.VERTICAL);

        LinearLayout headerSection = new LinearLayout(getContext());
        headerSection.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        headerSection.setOrientation(LinearLayout.VERTICAL);
        headerSection.setGravity(Gravity.CENTER);
        headerSection.setPadding(0, dpToPx(40), 0, dpToPx(24));

        avatarView = new ImageView(getContext());
        LinearLayout.LayoutParams avatarLp = new LinearLayout.LayoutParams(
                dpToPx(96),
                dpToPx(96)
        );
        avatarLp.gravity = Gravity.CENTER;
        avatarLp.setMargins(0, 0, 0, dpToPx(16));
        avatarView.setLayoutParams(avatarLp);
        avatarView.setScaleType(ImageView.ScaleType.CENTER_CROP);

        GradientDrawable avatarBg = new GradientDrawable();
        avatarBg.setShape(GradientDrawable.OVAL);
        avatarBg.setColor(Color.parseColor("#1A202C"));
        avatarView.setBackground(avatarBg);
        avatarView.setImageResource(R.drawable.ic_profile);
        avatarView.setColorFilter(textSecondary);
        avatarView.setPadding(dpToPx(20), dpToPx(20), dpToPx(20), dpToPx(20));

        avatarView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openImagePicker();
            }
        });
        headerSection.addView(avatarView);

        nameView = new TextView(getContext());
        nameView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        nameView.setTextSize(22);
        nameView.setTypeface(null, Typeface.BOLD);
        nameView.setTextColor(textWhite);
        nameView.setGravity(Gravity.CENTER);
        headerSection.addView(nameView);

        rankView = new TextView(getContext());
        rankView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        rankView.setPadding(dpToPx(16), dpToPx(4), dpToPx(16), dpToPx(4));
        rankView.setTextSize(13);
        rankView.setTypeface(null, Typeface.BOLD);
        rankView.setTextColor(accentColor);
        rankView.setGravity(Gravity.CENTER);

        GradientDrawable rankBg = new GradientDrawable();
        rankBg.setShape(GradientDrawable.RECTANGLE);
        rankBg.setCornerRadius(dpToPx(20));
        rankBg.setColor(Color.parseColor("#1AE11D48"));
        rankView.setBackground(rankBg);

        LinearLayout rankContainer = new LinearLayout(getContext());
        LinearLayout.LayoutParams rankContainerLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        rankContainerLp.setMargins(0, dpToPx(8), 0, 0);
        rankContainer.setLayoutParams(rankContainerLp);
        rankContainer.setGravity(Gravity.CENTER);
        rankContainer.addView(rankView);
        headerSection.addView(rankContainer);

        layout.addView(headerSection);

        LinearLayout pointsCard = new LinearLayout(getContext());
        LinearLayout.LayoutParams pointsCardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        pointsCardLp.setMargins(dpToPx(20), dpToPx(8), dpToPx(20), dpToPx(16));
        pointsCard.setLayoutParams(pointsCardLp);
        pointsCard.setOrientation(LinearLayout.HORIZONTAL);
        pointsCard.setGravity(Gravity.CENTER);
        pointsCard.setPadding(dpToPx(20), dpToPx(16), dpToPx(20), dpToPx(16));

        GradientDrawable pointsCardShape = new GradientDrawable();
        pointsCardShape.setShape(GradientDrawable.RECTANGLE);
        pointsCardShape.setCornerRadius(dpToPx(12));
        pointsCardShape.setColor(cardBg);
        pointsCard.setBackground(pointsCardShape);

        ImageView pointsIcon = new ImageView(getContext());
        LinearLayout.LayoutParams pointsIconLp = new LinearLayout.LayoutParams(
                dpToPx(32), dpToPx(32)
        );
        pointsIconLp.setMargins(0, 0, dpToPx(12), 0);
        pointsIcon.setLayoutParams(pointsIconLp);
        pointsIcon.setImageResource(R.drawable.ic_gift);
        pointsIcon.setColorFilter(accentColor);
        pointsCard.addView(pointsIcon);

        LinearLayout pointsTextLayout = new LinearLayout(getContext());
        pointsTextLayout.setLayoutParams(new LinearLayout.LayoutParams(
                0,
                ViewGroup.LayoutParams.WRAP_CONTENT,
                1.0f
        ));
        pointsTextLayout.setOrientation(LinearLayout.VERTICAL);

        TextView pointsLabel = new TextView(getContext());
        pointsLabel.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        pointsLabel.setText(LanguageManager.get(getContext(), "Điểm Tích Lũy", "Loyalty Points"));
        pointsLabel.setTextSize(13);
        pointsLabel.setTextColor(textSecondary);
        pointsTextLayout.addView(pointsLabel);

        pointsView = new TextView(getContext());
        pointsView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        pointsView.setTextSize(20);
        pointsView.setTypeface(null, Typeface.BOLD);
        pointsView.setTextColor(textWhite);
        pointsView.setPadding(0, dpToPx(4), 0, 0);
        pointsTextLayout.addView(pointsView);

        pointsCard.addView(pointsTextLayout);
        layout.addView(pointsCard);

        LinearLayout infoCard = new LinearLayout(getContext());
        LinearLayout.LayoutParams infoCardLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        infoCardLp.setMargins(dpToPx(20), 0, dpToPx(20), dpToPx(16));
        infoCard.setLayoutParams(infoCardLp);
        infoCard.setOrientation(LinearLayout.VERTICAL);
        infoCard.setPadding(dpToPx(16), dpToPx(4), dpToPx(16), dpToPx(4));

        GradientDrawable infoCardShape = new GradientDrawable();
        infoCardShape.setShape(GradientDrawable.RECTANGLE);
        infoCardShape.setCornerRadius(dpToPx(12));
        infoCardShape.setColor(cardBg);
        infoCard.setBackground(infoCardShape);

        emailView = new TextView(getContext());
        emailView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        emailView.setPadding(0, dpToPx(12), 0, dpToPx(12));
        emailView.setTextSize(14);
        emailView.setTextColor(textWhite);
        infoCard.addView(emailView);

        View divider = new View(getContext());
        divider.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                1
        ));
        divider.setBackgroundColor(Color.parseColor("#1A202C"));
        infoCard.addView(divider);

        phoneView = new TextView(getContext());
        phoneView.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        phoneView.setPadding(0, dpToPx(12), 0, dpToPx(12));
        phoneView.setTextSize(14);
        phoneView.setTextColor(textWhite);
        infoCard.addView(phoneView);

        layout.addView(infoCard);

        GradientDrawable btnOutline = new GradientDrawable();
        btnOutline.setShape(GradientDrawable.RECTANGLE);
        btnOutline.setCornerRadius(dpToPx(24));
        btnOutline.setStroke(2, accentColor);
        btnOutline.setColor(Color.TRANSPARENT);

        GradientDrawable btnSolid = new GradientDrawable();
        btnSolid.setShape(GradientDrawable.RECTANGLE);
        btnSolid.setCornerRadius(dpToPx(24));
        btnSolid.setColor(accentColor);

        LinearLayout buttonLayout = new LinearLayout(getContext());
        buttonLayout.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));
        buttonLayout.setOrientation(LinearLayout.VERTICAL);
        buttonLayout.setPadding(dpToPx(20), 0, dpToPx(20), dpToPx(24));

        Button changePasswordButton = new Button(getContext());
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(48)
        );
        cpLp.setMargins(0, 0, 0, dpToPx(12));
        changePasswordButton.setLayoutParams(cpLp);
        changePasswordButton.setText(LanguageManager.get(getContext(), "Đổi Mật Khẩu", "Change Password"));
        changePasswordButton.setTextSize(15);
        changePasswordButton.setTypeface(null, Typeface.BOLD);
        changePasswordButton.setTextColor(accentColor);
        changePasswordButton.setBackground(btnOutline);
        changePasswordButton.setAllCaps(false);
        changePasswordButton.setTransformationMethod(null);
        changePasswordButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onChangePassword();
                }
            }
        });
        buttonLayout.addView(changePasswordButton);

        Button logoutButton = new Button(getContext());
        LinearLayout.LayoutParams loLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dpToPx(48)
        );
        logoutButton.setLayoutParams(loLp);
        logoutButton.setText(LanguageManager.get(getContext(), "Đăng Xuất", "Logout"));
        logoutButton.setTextSize(15);
        logoutButton.setTypeface(null, Typeface.BOLD);
        logoutButton.setTextColor(Color.WHITE);
        logoutButton.setBackground(btnSolid);
        logoutButton.setAllCaps(false);
        logoutButton.setTransformationMethod(null);
        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (listener != null) {
                    listener.onLogout();
                }
            }
        });
        buttonLayout.addView(logoutButton);

        layout.addView(buttonLayout);

        profileView = layout;
        container.addView(profileView);
    }

    private void refreshState() {
        if (!prefManager.isLoggedIn()) {
            guestView.setVisibility(View.VISIBLE);
            profileView.setVisibility(View.GONE);
            return;
        }

        guestView.setVisibility(View.GONE);
        profileView.setVisibility(View.VISIBLE);

        UserResponse user = prefManager.getUser();
        if (user == null) {
            return;
        }

        String displayName = user.getFullName();
        if (TextUtils.isEmpty(displayName)) {
            displayName = user.getEmail();
        }
        nameView.setText(displayName);

        if (!TextUtils.isEmpty(user.getAvatarUrl())) {
            Glide.with(this)
                    .load(user.getAvatarUrl())
                    .transform(new CircleCrop())
                    .into(avatarView);
        } else {
            avatarView.setImageResource(R.drawable.ic_profile);
            avatarView.setColorFilter(Color.parseColor("#A0AEC0"));
            avatarView.setPadding(dpToPx(20), dpToPx(20), dpToPx(20), dpToPx(20));
        }

        rankView.setText(LanguageManager.get(getContext(), "Thành Viên Thường", "Regular Member"));

        pointsView.setText(LanguageManager.get(getContext(), "0 điểm", "0 pts"));

        String emailText = user.getEmail();
        if (!TextUtils.isEmpty(emailText)) {
            emailView.setText(emailText);
        } else {
            emailView.setText(LanguageManager.get(getContext(), "Không có email", "No email"));
        }

        String phoneText = user.getPhone();
        if (!TextUtils.isEmpty(phoneText)) {
            phoneView.setText(phoneText);
        } else {
            phoneView.setText(LanguageManager.get(getContext(), "Không có số điện thoại", "No phone number"));
        }
    }

    private void openImagePicker() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, LanguageManager.get(getContext(), "Chọn Ảnh Đại Diện", "Select Avatar")), PICK_IMAGE_REQUEST);
    }

    private int dpToPx(int dp) {
        float density = getResources().getDisplayMetrics().density;
        return (int) (dp * density + 0.5f);
    }
}
