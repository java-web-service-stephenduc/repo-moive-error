package com.ptithcm.movieproject.navigation;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.ptithcm.movieproject.ui.cinema.CinemaListFragment;
import com.ptithcm.movieproject.ui.home.HomeFragment;
import com.ptithcm.movieproject.ui.profile.ProfileFragment;
import com.ptithcm.movieproject.ui.ticket.MyTicketsFragment;

public class BottomNavAdapter extends FragmentStateAdapter {

    private static final int TAB_COUNT = 4;

    public BottomNavAdapter(@NonNull Fragment fragment) {
        super(fragment);
    }

    public BottomNavAdapter(@NonNull FragmentActivity activity) {
        super(activity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new HomeFragment();
            case 1:
                return new CinemaListFragment();
            case 2:
                return new MyTicketsFragment();
            case 3:
                return new ProfileFragment();
            default:
                return new HomeFragment();
        }
    }

    @Override
    public int getItemCount() {
        return TAB_COUNT;
    }
}
