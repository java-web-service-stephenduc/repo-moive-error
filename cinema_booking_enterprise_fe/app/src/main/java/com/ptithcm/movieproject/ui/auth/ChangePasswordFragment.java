package com.ptithcm.movieproject.ui.auth;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ptithcm.movieproject.storage.LanguageManager;

public class ChangePasswordFragment extends Fragment {

    private static final int COLOR_BG = Color.parseColor("#0F111E");
    private static final int COLOR_CARD = Color.parseColor("#131520");
    private static final int COLOR_ACCENT = Color.parseColor("#E11D48");
    private static final int COLOR_SECONDARY = Color.parseColor("#A0AEC0");

    public interface OnPasswordChangedListener {
        void onPasswordChanged();
        void onNavigateBack();
    }

    private OnPasswordChangedListener callback;
    private TextInputLayout oldPasswordInputLayout;
    private TextInputLayout newPasswordInputLayout;
    private TextInputLayout confirmPasswordInputLayout;
    private TextInputEditText oldPasswordEditText;
    private TextInputEditText newPasswordEditText;
    private TextInputEditText confirmPasswordEditText;
    private View saveButton;
    private TextView saveButtonText;
    private ProgressBar progressBar;
    private TextView errorTextView;

    public ChangePasswordFragment() {}

    public void setOnPasswordChangedListener(OnPasswordChangedListener listener) {
        this.callback = listener;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnPasswordChangedListener) {
            callback = (OnPasswordChangedListener) context;
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        LinearLayout root = new LinearLayout(getContext());
        root.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(COLOR_BG);
        root.setPadding(48, 48, 48, 48);

        LinearLayout topBar = new LinearLayout(getContext());
        topBar.setOrientation(LinearLayout.HORIZONTAL);
        topBar.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        ));

        TextView backButton = new TextView(getContext());
        backButton.setText(LanguageManager.get(getContext(), "< Quay lại", "< Back"));
        backButton.setTextColor(COLOR_ACCENT);
        backButton.setTextSize(16);
        backButton.setTypeface(null, Typeface.BOLD);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null) callback.onNavigateBack();
            }
        });
        topBar.addView(backButton);
        root.addView(topBar);

        root.addView(createTitle(LanguageManager.get(getContext(), "Đổi Mật Khẩu", "Change Password")));

        LinearLayout card = createCard();
        root.addView(card);

        errorTextView = new TextView(getContext());
        errorTextView.setTextColor(Color.parseColor("#FF5252"));
        errorTextView.setGravity(Gravity.CENTER);
        errorTextView.setVisibility(View.GONE);
        LinearLayout.LayoutParams errorLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        errorLp.bottomMargin = 16;
        errorTextView.setLayoutParams(errorLp);
        card.addView(errorTextView);

        oldPasswordInputLayout = createTextInputLayout(LanguageManager.get(getContext(), "Mật khẩu cũ", "Current password"));
        oldPasswordEditText = new TextInputEditText(getContext());
        oldPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        oldPasswordEditText.setTextColor(Color.WHITE);
        oldPasswordInputLayout.addView(oldPasswordEditText);
        card.addView(oldPasswordInputLayout);

        newPasswordInputLayout = createTextInputLayout(LanguageManager.get(getContext(), "Mật khẩu mới", "New password"));
        newPasswordEditText = new TextInputEditText(getContext());
        newPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        newPasswordEditText.setTextColor(Color.WHITE);
        newPasswordInputLayout.addView(newPasswordEditText);
        card.addView(newPasswordInputLayout);

        confirmPasswordInputLayout = createTextInputLayout(LanguageManager.get(getContext(), "Xác nhận mật khẩu mới", "Confirm new password"));
        confirmPasswordEditText = new TextInputEditText(getContext());
        confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        confirmPasswordEditText.setTextColor(Color.WHITE);
        confirmPasswordInputLayout.addView(confirmPasswordEditText);
        card.addView(confirmPasswordInputLayout);

        saveButton = createAccentButton();
        card.addView(saveButton);

        return root;
    }

    private void attemptSave() {
        errorTextView.setVisibility(View.GONE);
        String oldPassword = oldPasswordEditText.getText().toString().trim();
        String newPassword = newPasswordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (oldPassword.isEmpty() || newPassword.isEmpty() || confirmPassword.isEmpty()) {
            errorTextView.setText(LanguageManager.get(getContext(), "Vui lòng điền đầy đủ thông tin", "Please fill in all information"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }
        if (newPassword.length() < 6) {
            errorTextView.setText(LanguageManager.get(getContext(), "Mật khẩu mới phải có ít nhất 6 ký tự", "New password must be at least 6 characters"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }
        if (!newPassword.equals(confirmPassword)) {
            errorTextView.setText(LanguageManager.get(getContext(), "Mật khẩu xác nhận không khớp", "Confirm password does not match"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        saveButtonText.setVisibility(View.GONE);
        setInputsEnabled(false);

        if (callback != null) callback.onPasswordChanged();
    }

    private void setInputsEnabled(boolean enabled) {
        oldPasswordEditText.setEnabled(enabled);
        newPasswordEditText.setEnabled(enabled);
        confirmPasswordEditText.setEnabled(enabled);
        saveButton.setEnabled(enabled);
    }

    private LinearLayout createCard() {
        LinearLayout card = new LinearLayout(getContext());
        card.setOrientation(LinearLayout.VERTICAL);
        card.setBackgroundColor(COLOR_CARD);
        card.setPadding(24, 32, 24, 32);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        card.setLayoutParams(lp);
        return card;
    }

    private TextView createTitle(String text) {
        TextView title = new TextView(getContext());
        title.setText(text);
        title.setTextSize(28);
        title.setTextColor(Color.WHITE);
        title.setTypeface(null, Typeface.BOLD);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = 32;
        title.setLayoutParams(lp);
        return title;
    }

    private TextInputLayout createTextInputLayout(String hint) {
        TextInputLayout layout = new TextInputLayout(getContext());
        layout.setHint(hint);
        layout.setBoxBackgroundMode(TextInputLayout.BOX_BACKGROUND_OUTLINE);
        layout.setBoxStrokeColor(COLOR_ACCENT);
        layout.setDefaultHintTextColor(ColorStateList.valueOf(COLOR_SECONDARY));
        layout.setHintTextColor(ColorStateList.valueOf(COLOR_ACCENT));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.bottomMargin = 16;
        layout.setLayoutParams(lp);
        return layout;
    }

    private View createAccentButton() {
        LinearLayout buttonLayout = new LinearLayout(getContext());
        buttonLayout.setOrientation(LinearLayout.HORIZONTAL);
        buttonLayout.setGravity(Gravity.CENTER);
        buttonLayout.setBackgroundColor(COLOR_ACCENT);
        buttonLayout.setPadding(0, 16, 0, 16);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        lp.topMargin = 16;
        buttonLayout.setLayoutParams(lp);
        buttonLayout.setClickable(true);
        buttonLayout.setFocusable(true);

        saveButtonText = new TextView(getContext());
        saveButtonText.setText(LanguageManager.get(getContext(), "Lưu", "Save"));
        saveButtonText.setTextColor(Color.WHITE);
        saveButtonText.setTypeface(null, Typeface.BOLD);
        saveButtonText.setTextSize(16);
        buttonLayout.addView(saveButtonText);

        progressBar = new ProgressBar(getContext(), null, android.R.attr.progressBarStyleSmall);
        progressBar.setVisibility(View.GONE);
        LinearLayout.LayoutParams progLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        progLp.leftMargin = 12;
        progressBar.setLayoutParams(progLp);
        buttonLayout.addView(progressBar);

        buttonLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                attemptSave();
            }
        });

        return buttonLayout;
    }
}
