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
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.Observer;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ptithcm.movieproject.viewmodels.AuthViewModel;
import com.ptithcm.movieproject.storage.LanguageManager;

public class RegisterFragment extends Fragment {

    private static final int COLOR_BG = Color.parseColor("#0F111E");
    private static final int COLOR_CARD = Color.parseColor("#131520");
    private static final int COLOR_ACCENT = Color.parseColor("#E11D48");
    private static final int COLOR_SECONDARY = Color.parseColor("#A0AEC0");

    public interface OnRegisterListener {
        void onRegistered();
        void onNavigateToLogin();
    }

    private OnRegisterListener callback;
    private AuthViewModel authViewModel;
    private TextInputLayout nameInputLayout;
    private TextInputLayout phoneInputLayout;
    private TextInputLayout emailInputLayout;
    private TextInputLayout passwordInputLayout;
    private TextInputLayout confirmPasswordInputLayout;
    private TextInputEditText nameEditText;
    private TextInputEditText phoneEditText;
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private TextInputEditText confirmPasswordEditText;
    private CheckBox termsCheckBox;
    private View registerButton;
    private TextView registerButtonText;
    private ProgressBar progressBar;
    private TextView errorTextView;

    public RegisterFragment() {}

    public void setOnRegisterListener(OnRegisterListener listener) {
        this.callback = listener;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnRegisterListener) {
            callback = (OnRegisterListener) context;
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
        root.setGravity(Gravity.CENTER);
        root.setBackgroundColor(COLOR_BG);
        root.setPadding(48, 48, 48, 48);

        root.addView(createTitle(LanguageManager.get(getContext(), "Đăng Ký", "Register")));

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
        errorLp.bottomMargin = 12;
        errorTextView.setLayoutParams(errorLp);
        card.addView(errorTextView);

        nameInputLayout = createTextInputLayout(LanguageManager.get(getContext(), "Họ và tên", "Full name"));
        nameEditText = new TextInputEditText(getContext());
        nameEditText.setInputType(InputType.TYPE_CLASS_TEXT);
        nameEditText.setTextColor(Color.WHITE);
        nameInputLayout.addView(nameEditText);
        card.addView(nameInputLayout);

        phoneInputLayout = createTextInputLayout(LanguageManager.get(getContext(), "Số điện thoại", "Phone number"));
        phoneEditText = new TextInputEditText(getContext());
        phoneEditText.setInputType(InputType.TYPE_CLASS_PHONE);
        phoneEditText.setTextColor(Color.WHITE);
        phoneInputLayout.addView(phoneEditText);
        card.addView(phoneInputLayout);

        emailInputLayout = createTextInputLayout("Email");
        emailEditText = new TextInputEditText(getContext());
        emailEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        emailEditText.setTextColor(Color.WHITE);
        emailInputLayout.addView(emailEditText);
        card.addView(emailInputLayout);

        passwordInputLayout = createTextInputLayout(LanguageManager.get(getContext(), "Mật khẩu", "Password"));
        passwordEditText = new TextInputEditText(getContext());
        passwordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        passwordEditText.setTextColor(Color.WHITE);
        passwordInputLayout.addView(passwordEditText);
        card.addView(passwordInputLayout);

        confirmPasswordInputLayout = createTextInputLayout(LanguageManager.get(getContext(), "Xác nhận mật khẩu", "Confirm password"));
        confirmPasswordEditText = new TextInputEditText(getContext());
        confirmPasswordEditText.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        confirmPasswordEditText.setTextColor(Color.WHITE);
        confirmPasswordInputLayout.addView(confirmPasswordEditText);
        card.addView(confirmPasswordInputLayout);

        termsCheckBox = new CheckBox(getContext());
        termsCheckBox.setText(LanguageManager.get(getContext(), "Tôi đồng ý với điều khoản sử dụng", "I agree to the terms of use"));
        termsCheckBox.setTextColor(Color.WHITE);
        termsCheckBox.setButtonTintList(ColorStateList.valueOf(COLOR_ACCENT));
        LinearLayout.LayoutParams termsLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        termsLp.topMargin = 8;
        termsLp.bottomMargin = 8;
        termsCheckBox.setLayoutParams(termsLp);
        card.addView(termsCheckBox);

        registerButton = createAccentButton();
        card.addView(registerButton);

        TextView loginLink = new TextView(getContext());
        loginLink.setText(LanguageManager.get(getContext(), "Đã có tài khoản? Đăng nhập", "Already have an account? Sign in"));
        loginLink.setTextColor(COLOR_ACCENT);
        loginLink.setGravity(Gravity.CENTER);
        loginLink.setTextSize(14);
        LinearLayout.LayoutParams loginLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        loginLp.topMargin = 24;
        loginLink.setLayoutParams(loginLp);
        loginLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null) callback.onNavigateToLogin();
            }
        });
        card.addView(loginLink);

        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new AuthViewModel();

        authViewModel.getRegisterResult().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean success) {
                if (success != null && success) {
                    if (callback != null) callback.onRegistered();
                }
            }
        });

        authViewModel.getErrorState().observe(getViewLifecycleOwner(), new Observer<String>() {
            @Override
            public void onChanged(String error) {
                if (error != null) {
                    errorTextView.setText(error);
                    errorTextView.setVisibility(View.VISIBLE);
                } else {
                    errorTextView.setVisibility(View.GONE);
                }
            }
        });

        authViewModel.getLoadingState().observe(getViewLifecycleOwner(), new Observer<Boolean>() {
            @Override
            public void onChanged(Boolean isLoading) {
                if (isLoading != null && isLoading) {
                    progressBar.setVisibility(View.VISIBLE);
                    registerButtonText.setVisibility(View.GONE);
                    setInputsEnabled(false);
                } else {
                    progressBar.setVisibility(View.GONE);
                    registerButtonText.setVisibility(View.VISIBLE);
                    setInputsEnabled(true);
                }
            }
        });
    }

    private void setInputsEnabled(boolean enabled) {
        nameEditText.setEnabled(enabled);
        phoneEditText.setEnabled(enabled);
        emailEditText.setEnabled(enabled);
        passwordEditText.setEnabled(enabled);
        confirmPasswordEditText.setEnabled(enabled);
        termsCheckBox.setEnabled(enabled);
        registerButton.setEnabled(enabled);
    }

    private void attemptRegister() {
        errorTextView.setVisibility(View.GONE);
        String name = nameEditText.getText().toString().trim();
        String phone = phoneEditText.getText().toString().trim();
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();
        String confirmPassword = confirmPasswordEditText.getText().toString().trim();

        if (name.isEmpty() || phone.isEmpty() || email.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            errorTextView.setText(LanguageManager.get(getContext(), "Vui lòng điền đầy đủ thông tin", "Please fill in all information"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }
        if (!email.toLowerCase().contains("@gmail.com")) {
            errorTextView.setText(LanguageManager.get(getContext(), "Email phải có định dạng @gmail.com", "Email must be formatted as @gmail.com"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }
        if (password.length() < 6) {
            errorTextView.setText(LanguageManager.get(getContext(), "Mật khẩu phải có ít nhất 6 ký tự", "Password must be at least 6 characters"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }
        if (!password.equals(confirmPassword)) {
            errorTextView.setText(LanguageManager.get(getContext(), "Mật khẩu xác nhận không khớp", "Confirm password does not match"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }
        if (phone.length() < 10) {
            errorTextView.setText(LanguageManager.get(getContext(), "Số điện thoại phải có ít nhất 10 chữ số", "Phone number must have at least 10 digits"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }
        if (!termsCheckBox.isChecked()) {
            errorTextView.setText(LanguageManager.get(getContext(), "Vui lòng đồng ý với điều khoản sử dụng", "Please agree to the terms of use"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }

        authViewModel.register(name, email, password, phone);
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
        lp.bottomMargin = 24;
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
        lp.bottomMargin = 12;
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
        lp.topMargin = 8;
        buttonLayout.setLayoutParams(lp);
        buttonLayout.setClickable(true);
        buttonLayout.setFocusable(true);

        registerButtonText = new TextView(getContext());
        registerButtonText.setText(LanguageManager.get(getContext(), "Đăng Ký", "Register"));
        registerButtonText.setTextColor(Color.WHITE);
        registerButtonText.setTypeface(null, Typeface.BOLD);
        registerButtonText.setTextSize(16);
        buttonLayout.addView(registerButtonText);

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
                attemptRegister();
            }
        });

        return buttonLayout;
    }
}
