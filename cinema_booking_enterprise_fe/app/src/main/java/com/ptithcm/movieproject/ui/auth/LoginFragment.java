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
import androidx.lifecycle.Observer;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.ptithcm.movieproject.response.LoginResponse;
import com.ptithcm.movieproject.viewmodels.AuthViewModel;
import com.ptithcm.movieproject.storage.LanguageManager;

public class LoginFragment extends Fragment {

    private static final int COLOR_BG = Color.parseColor("#0F111E");
    private static final int COLOR_CARD = Color.parseColor("#131520");
    private static final int COLOR_ACCENT = Color.parseColor("#E11D48");
    private static final int COLOR_SECONDARY = Color.parseColor("#A0AEC0");

    public interface OnLoginSuccessListener {
        void onLoggedIn();
        void onNavigateToRegister();
    }

    private OnLoginSuccessListener callback;
    private AuthViewModel authViewModel;
    private TextInputLayout emailInputLayout;
    private TextInputLayout passwordInputLayout;
    private TextInputEditText emailEditText;
    private TextInputEditText passwordEditText;
    private View loginButton;
    private TextView loginButtonText;
    private ProgressBar progressBar;
    private TextView errorTextView;

    public LoginFragment() {}

    public void setOnLoginSuccessListener(OnLoginSuccessListener listener) {
        this.callback = listener;
    }

    @Override
    public void onAttach(@NonNull android.content.Context context) {
        super.onAttach(context);
        if (context instanceof OnLoginSuccessListener) {
            callback = (OnLoginSuccessListener) context;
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
        root.setPadding(48, 64, 48, 48);

        root.addView(createTitle(LanguageManager.get(getContext(), "Đăng Nhập", "Sign In")));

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

        loginButton = createAccentButton();
        card.addView(loginButton);

        TextView registerLink = new TextView(getContext());
        registerLink.setText(LanguageManager.get(getContext(), "Chưa có tài khoản? Đăng ký", "Don't have an account? Register"));
        registerLink.setTextColor(COLOR_ACCENT);
        registerLink.setGravity(Gravity.CENTER);
        registerLink.setTextSize(14);
        LinearLayout.LayoutParams regLp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        regLp.topMargin = 24;
        regLp.bottomMargin = 16;
        registerLink.setLayoutParams(regLp);
        registerLink.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (callback != null) callback.onNavigateToRegister();
            }
        });
        card.addView(registerLink);



        return root;
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authViewModel = new AuthViewModel();

        authViewModel.getLoginResult().observe(getViewLifecycleOwner(), new Observer<LoginResponse>() {
            @Override
            public void onChanged(LoginResponse loginResponse) {
                if (loginResponse != null) {
                    if (callback != null) callback.onLoggedIn();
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
                    loginButtonText.setVisibility(View.GONE);
                    setInputsEnabled(false);
                } else {
                    progressBar.setVisibility(View.GONE);
                    loginButtonText.setVisibility(View.VISIBLE);
                    setInputsEnabled(true);
                }
            }
        });
    }

    private void setInputsEnabled(boolean enabled) {
        emailEditText.setEnabled(enabled);
        passwordEditText.setEnabled(enabled);
        loginButton.setEnabled(enabled);
    }

    private void attemptLogin() {
        errorTextView.setVisibility(View.GONE);
        String email = emailEditText.getText().toString().trim();
        String password = passwordEditText.getText().toString().trim();

        if (!isValidEmail(email)) {
            errorTextView.setText(LanguageManager.get(getContext(), "Email phải có định dạng @gmail.com", "Email must be formatted as @gmail.com"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }
        if (!isValidPassword(password)) {
            errorTextView.setText(LanguageManager.get(getContext(), "Mật khẩu phải có ít nhất 6 ký tự", "Password must be at least 6 characters"));
            errorTextView.setVisibility(View.VISIBLE);
            return;
        }

        authViewModel.login(email, password);
    }

    private boolean isValidEmail(String email) {
        return email != null && email.toLowerCase().contains("@gmail.com");
    }

    private boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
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
        lp.bottomMargin = 8;
        buttonLayout.setLayoutParams(lp);
        buttonLayout.setClickable(true);
        buttonLayout.setFocusable(true);

        loginButtonText = new TextView(getContext());
        loginButtonText.setText(LanguageManager.get(getContext(), "Đăng Nhập", "Sign In"));
        loginButtonText.setTextColor(Color.WHITE);
        loginButtonText.setTypeface(null, Typeface.BOLD);
        loginButtonText.setTextSize(16);
        buttonLayout.addView(loginButtonText);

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
                attemptLogin();
            }
        });

        return buttonLayout;
    }
}
