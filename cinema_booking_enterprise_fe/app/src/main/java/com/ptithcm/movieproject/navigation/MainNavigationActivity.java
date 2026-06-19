package com.ptithcm.movieproject.navigation;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.res.ResourcesCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentTransaction;
import androidx.viewpager2.widget.ViewPager2;

import com.ptithcm.movieproject.databinding.ActivityMainBinding;
import com.ptithcm.movieproject.storage.SharedPrefManager;
import com.ptithcm.movieproject.storage.LanguageManager;
import com.ptithcm.movieproject.api.ApiClient;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import androidx.appcompat.app.AlertDialog;
import com.ptithcm.movieproject.response.CinemaResponse;
import com.ptithcm.movieproject.ui.auth.ChangePasswordFragment;
import com.ptithcm.movieproject.ui.auth.LoginFragment;
import com.ptithcm.movieproject.ui.auth.RegisterFragment;
import com.ptithcm.movieproject.ui.booking.PaymentFragment;
import com.ptithcm.movieproject.ui.booking.SeatSelectionFragment;
import com.ptithcm.movieproject.ui.booking.ShowtimeSelectionFragment;
import com.ptithcm.movieproject.ui.cinema.CinemaDetailFragment;
import com.ptithcm.movieproject.ui.cinema.CinemaListFragment;
import com.ptithcm.movieproject.ui.home.HomeFragment;
import com.ptithcm.movieproject.ui.home.MovieListFragment;
import com.ptithcm.movieproject.ui.profile.ProfileFragment;
import com.ptithcm.movieproject.ui.ticket.MyTicketsFragment;

public class MainNavigationActivity extends AppCompatActivity implements
        HomeFragment.OnHomeActionListener,
        MovieListFragment.OnMovieListActionListener,
        CinemaListFragment.OnCinemaListActionListener,
        LoginFragment.OnLoginSuccessListener,
        RegisterFragment.OnRegisterListener,
        ChangePasswordFragment.OnPasswordChangedListener,
        ProfileFragment.OnProfileActionListener,
        MyTicketsFragment.OnTicketActionListener,
        ShowtimeSelectionFragment.OnShowtimeConfirmedListener,
        SeatSelectionFragment.OnBookingConfirmedListener,
        PaymentFragment.OnPaymentCompleteListener,
        CinemaDetailFragment.OnCinemaDetailListener {

    private static final int COLOR_SELECTED = Color.parseColor("#E11D48");
    private static final int COLOR_UNSELECTED = Color.parseColor("#A0AEC0");

    private ActivityMainBinding binding;
    private BottomNavAdapter adapter;
    private int currentTabIndex = 0;

    private View[] navItems;
    private ImageView[] navIcons;
    private TextView[] navLabels;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize Base API URL from SharedPreferences
        String savedUrl = SharedPrefManager.getInstance(this).getBaseUrl();
        ApiClient.setCustomBaseUrl(savedUrl);
        ApiClient.getInstance().updateBaseUrl(savedUrl);

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupViewPager();
        setupBottomNav();
        updateNavSelection(0);
        
        // Translate UI elements on start
        updateLanguageUI();

        // Header Menu Drawer Click Listener
        binding.btnOpenMenuDrawer.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSettingsDialog();
            }
        });

        // Start Connection Check Retry Loop
        checkBackendConnection(1);
    }

    private void updateLanguageUI() {
        binding.tvHeaderBrandingTitle.setText(LanguageManager.get(this, "ĐẶT VÉ CINEPASS", "CINEPASS BOOKING"));
        binding.tvHeaderBrandingSubtitle.setText(LanguageManager.get(this, "Trung tâm Đặt vé CinePass", "CinePass Booking Center"));
        
        binding.navTextHome.setText(LanguageManager.get(this, "Trang chủ", "Home"));
        binding.navTextCinemas.setText(LanguageManager.get(this, "Rạp phim", "Cinemas"));
        binding.navTextTickets.setText(LanguageManager.get(this, "Vé của tôi", "My Tickets"));
        binding.navTextProfile.setText(LanguageManager.get(this, "Tài khoản", "Profile"));
    }

    private void setupViewPager() {
        adapter = new BottomNavAdapter(this);
        binding.viewPager.setAdapter(adapter);
        binding.viewPager.setOffscreenPageLimit(3);

        binding.viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                currentTabIndex = position;
                updateNavSelection(position);
            }
        });
    }

    private void setupBottomNav() {
        navItems = new View[]{
                binding.navHome,
                binding.navCinemas,
                binding.navTickets,
                binding.navProfile
        };

        navIcons = new ImageView[]{
                binding.navIconHome,
                binding.navIconCinemas,
                binding.navIconTickets,
                binding.navIconProfile
        };

        navLabels = new TextView[]{
                binding.navTextHome,
                binding.navTextCinemas,
                binding.navTextTickets,
                binding.navTextProfile
        };

        for (int i = 0; i < navItems.length; i++) {
            final int index = i;
            navItems[i].setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    binding.viewPager.setCurrentItem(index, false);
                }
            });
        }
    }

    private void updateNavSelection(int position) {
        for (int i = 0; i < navIcons.length; i++) {
            boolean selected = i == position;
            navIcons[i].setColorFilter(selected ? COLOR_SELECTED : COLOR_UNSELECTED);
            navLabels[i].setTextColor(selected ? COLOR_SELECTED : COLOR_UNSELECTED);
            navLabels[i].setTypeface(null, selected ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        }
    }

    public void showFragment(Fragment fragment) {
        binding.fragmentOverlay.setVisibility(View.VISIBLE);
        binding.mainContent.setVisibility(View.GONE);

        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(binding.fragmentOverlay.getId(), fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    public void showBottomNavigation() {
        binding.fragmentOverlay.setVisibility(View.GONE);
        binding.mainContent.setVisibility(View.VISIBLE);
        getSupportFragmentManager().popBackStack();
    }

    public void hideBottomNavigation() {
        binding.fragmentOverlay.setVisibility(View.VISIBLE);
        binding.mainContent.setVisibility(View.GONE);
    }

    private void showFullscreenFragment(Fragment fragment) {
        hideBottomNavigation();
        FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
        transaction.replace(binding.fragmentOverlay.getId(), fragment);
        transaction.addToBackStack(null);
        transaction.commit();
    }

    @Override
    public void onMovieSelected(Long movieId, String movieTitle, String posterUrl) {
        ShowtimeSelectionFragment fragment = ShowtimeSelectionFragment.newInstance(movieId, movieTitle, posterUrl);
        fragment.setOnShowtimeConfirmedListener(this);
        showFullscreenFragment(fragment);
    }

    @Override
    public void onViewAllMovies(String status) {
        MovieListFragment fragment = MovieListFragment.newInstance(status);
        showFullscreenFragment(fragment);
    }

    @Override
    public void onCinemaSelected(CinemaResponse cinema) {
        CinemaDetailFragment fragment = CinemaDetailFragment.newInstance(
                cinema.getName(),
                cinema.getAddress(),
                "",
                cinema.getPhone(),
                "",
                Color.parseColor("#E11D48"),
                ""
        );
        fragment.setOnCinemaDetailListener(this);
        showFullscreenFragment(fragment);
    }

    @Override
    public void onLoggedIn() {
        showBottomNavigation();
    }

    @Override
    public void onNavigateToRegister() {
        RegisterFragment fragment = new RegisterFragment();
        fragment.setOnRegisterListener(this);
        showFullscreenFragment(fragment);
    }

    @Override
    public void onRegistered() {
        showBottomNavigation();
    }

    @Override
    public void onPasswordChanged() {
        showBottomNavigation();
    }

    @Override
    public void onNavigateBack() {
        showBottomNavigation();
    }

    @Override
    public void onChangePassword() {
        ChangePasswordFragment fragment = new ChangePasswordFragment();
        fragment.setOnPasswordChangedListener(this);
        showFullscreenFragment(fragment);
    }

    @Override
    public void onLogout() {
        showBottomNavigation();
    }

    @Override
    public void onNavigateToLogin() {
        LoginFragment fragment = new LoginFragment();
        fragment.setOnLoginSuccessListener(this);
        showFullscreenFragment(fragment);
    }

    @Override
    public void onTicketPay(MyTicketsFragment.TicketData ticket) {
        if (ticket != null && ticket.bookingId != null) {
            com.ptithcm.movieproject.repositories.BookingRepository repo = new com.ptithcm.movieproject.repositories.BookingRepository();
            repo.getBookingById(ticket.bookingId, new com.ptithcm.movieproject.repositories.RepositoryCallback<com.ptithcm.movieproject.response.BookingResponse>() {
                @Override
                public void onSuccess(com.ptithcm.movieproject.response.BookingResponse booking) {
                    if (booking != null) {
                        onBookingConfirmed(booking);
                    }
                }

                @Override
                public void onError(String error) {
                    android.widget.Toast.makeText(MainNavigationActivity.this, "Lỗi tải thông tin thanh toán: " + error, android.widget.Toast.LENGTH_SHORT).show();
                }
            });
        }
    }

    @Override
    public void onTicketViewQR(MyTicketsFragment.TicketData ticket) {
    }

    @Override
    public void onShowtimeConfirmed(Long showtimeId, String movieTitle, String showtimeDetails) {
        SeatSelectionFragment fragment = SeatSelectionFragment.newInstance(showtimeId, movieTitle, showtimeDetails);
        fragment.setOnBookingConfirmedListener(this);
        showFullscreenFragment(fragment);
    }

    @Override
    public void onBookingConfirmed(com.ptithcm.movieproject.response.BookingResponse booking) {
        PaymentFragment fragment = PaymentFragment.newInstance(booking);
        fragment.setOnPaymentCompleteListener(this);
        showFullscreenFragment(fragment);
    }

    @Override
    public void onPaymentCompleted() {
        showBottomNavigation();
    }

    @Override
    public void onPaymentCancelled() {
        showBottomNavigation();
    }

    @Override
    public void onBackPressed() {
        if (binding.fragmentOverlay.getVisibility() == View.VISIBLE) {
            if (getSupportFragmentManager().getBackStackEntryCount() > 0) {
                getSupportFragmentManager().popBackStack();
            }
            if (getSupportFragmentManager().getBackStackEntryCount() == 0) {
                showBottomNavigation();
            }
        } else {
            super.onBackPressed();
        }
    }

    private void showSettingsDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert);
        
        TextView titleView = new TextView(this);
        titleView.setText(LanguageManager.get(this, "Cài đặt CinePass", "CinePass Settings"));
        titleView.setTextSize(20);
        titleView.setTypeface(null, Typeface.BOLD);
        titleView.setTextColor(Color.WHITE);
        titleView.setPadding(48, 48, 48, 24);
        titleView.setGravity(Gravity.CENTER_HORIZONTAL);
        
        LinearLayout optionsLayout = new LinearLayout(this);
        optionsLayout.setOrientation(LinearLayout.VERTICAL);
        optionsLayout.setPadding(32, 16, 32, 48);
        
        final AlertDialog dialog = builder.create();
        dialog.setCustomTitle(titleView);
        
        final boolean loggedIn = SharedPrefManager.getInstance(this).isLoggedIn();
        
        addButton(optionsLayout, LanguageManager.get(this, "Ngôn ngữ: Tiếng Việt", "Language: English"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String currentLang = SharedPrefManager.getInstance(MainNavigationActivity.this).getLanguage();
                if ("vi".equals(currentLang)) {
                    SharedPrefManager.getInstance(MainNavigationActivity.this).saveLanguage("en");
                } else {
                    SharedPrefManager.getInstance(MainNavigationActivity.this).saveLanguage("vi");
                }
                recreate();
            }
        }, dialog);
        
        addButton(optionsLayout, LanguageManager.get(this, "Đổi Mật Khẩu", "Change Password"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loggedIn) {
                    onChangePassword();
                } else {
                    android.widget.Toast.makeText(MainNavigationActivity.this, LanguageManager.get(MainNavigationActivity.this, "Vui lòng đăng nhập để đổi mật khẩu", "Please log in to change password"), android.widget.Toast.LENGTH_SHORT).show();
                }
            }
        }, dialog);

        addButton(optionsLayout, LanguageManager.get(this, "Thông tin ứng dụng", "App Information"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showAppInfoDialog();
            }
        }, dialog);
        
        addButton(optionsLayout, loggedIn ? LanguageManager.get(this, "Đăng Xuất", "Sign Out") : LanguageManager.get(this, "Đăng Nhập", "Sign In"), new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (loggedIn) {
                    String refreshToken = SharedPrefManager.getInstance(MainNavigationActivity.this).getRefreshToken();
                    com.ptithcm.movieproject.repositories.AuthRepository authRepo = new com.ptithcm.movieproject.repositories.AuthRepository();
                    authRepo.logout(refreshToken, new com.ptithcm.movieproject.repositories.RepositoryCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                            SharedPrefManager.getInstance(MainNavigationActivity.this).clearSession();
                            android.widget.Toast.makeText(MainNavigationActivity.this, LanguageManager.get(MainNavigationActivity.this, "Đăng xuất thành công", "Logged out successfully"), android.widget.Toast.LENGTH_SHORT).show();
                            setupViewPager();
                        }
                        @Override
                        public void onError(String error) {
                            SharedPrefManager.getInstance(MainNavigationActivity.this).clearSession();
                            setupViewPager();
                        }
                    });
                } else {
                    onNavigateToLogin();
                }
            }
        }, dialog);
        
        dialog.setView(optionsLayout);
        dialog.setButton(AlertDialog.BUTTON_NEGATIVE, LanguageManager.get(this, "Đóng", "Close"), (android.content.DialogInterface.OnClickListener) null);
        dialog.show();
    }

    private void addButton(LinearLayout container, String text, final View.OnClickListener onClickListener, final AlertDialog dialog) {
        Button button = new Button(this);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
        );
        float density = getResources().getDisplayMetrics().density;
        lp.setMargins(0, (int) (8 * density), 0, (int) (8 * density));
        button.setLayoutParams(lp);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(15);
        button.setAllCaps(false);
        button.setPadding(0, (int) (12 * density), 0, (int) (12 * density));

        GradientDrawable bg = new GradientDrawable();
        bg.setShape(GradientDrawable.RECTANGLE);
        bg.setCornerRadius(8 * density);
        bg.setColor(Color.parseColor("#1F2937"));
        button.setBackground(bg);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                dialog.dismiss();
                onClickListener.onClick(v);
            }
        });
        container.addView(button);
    }


    private void showAppInfoDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert);
        builder.setTitle(LanguageManager.get(this, "Thông tin ứng dụng", "App Information"));
        
        TextView text = new TextView(this);
        text.setText(LanguageManager.get(this,
            "CinePass Booking App\nPhiên bản: 1.0.0\nNhóm phát triển: CinePass Enterprise Team\n\nỨng dụng đặt vé xem phim trực tuyến kết nối với hệ thống RESTful API của CinePass.",
            "CinePass Booking App\nVersion: 1.0.0\nDeveloper: CinePass Enterprise Team\n\nOnline cinema booking application connected to CinePass RESTful API."
        ));
        text.setTextColor(Color.WHITE);
        text.setTextSize(14);
        float density = getResources().getDisplayMetrics().density;
        text.setPadding((int) (24 * density), (int) (16 * density), (int) (24 * density), (int) (16 * density));
        
        builder.setView(text);
        builder.setPositiveButton(LanguageManager.get(this, "Đóng", "Close"), null);
        builder.show();
    }

    private void checkBackendConnection(final int attempt) {
        com.ptithcm.movieproject.ActuatorServiceClient serviceClient = new com.ptithcm.movieproject.ActuatorServiceClient();
        serviceClient.getApi().getHealth().enqueue(new retrofit2.Callback<okhttp3.ResponseBody>() {
            @Override
            public void onResponse(retrofit2.Call<okhttp3.ResponseBody> call, retrofit2.Response<okhttp3.ResponseBody> response) {
                if (response.isSuccessful()) {
                    // Connection success, do nothing
                } else {
                    retryConnection(attempt);
                }
            }

            @Override
            public void onFailure(retrofit2.Call<okhttp3.ResponseBody> call, Throwable t) {
                retryConnection(attempt);
            }
        });
    }

    private void retryConnection(final int attempt) {
        if (attempt < 3) {
            new android.os.Handler(android.os.Looper.getMainLooper()).postDelayed(new Runnable() {
                @Override
                public void run() {
                    checkBackendConnection(attempt + 1);
                }
            }, 1500);
        } else {
            showConnectionFailedDialog();
        }
    }

    private void showConnectionFailedDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Dialog_Alert);
        builder.setTitle(LanguageManager.get(this, "Không thể kết nối đến máy chủ", "Server Connection Failed"));
        builder.setMessage(LanguageManager.get(this, 
                "Không thể kết nối đến máy chủ CinePass. Vui lòng kiểm tra xem máy chủ đã được bật chưa.", 
                "Failed to connect to the CinePass server. Please check if the server is running."));
        builder.setCancelable(false);
        builder.setPositiveButton(LanguageManager.get(this, "Thử lại", "Retry"), new android.content.DialogInterface.OnClickListener() {
            @Override
            public void onClick(android.content.DialogInterface dialog, int which) {
                dialog.dismiss();
                checkBackendConnection(1);
            }
        });
        
        AlertDialog dialog = builder.create();
        dialog.show();
    }
}
