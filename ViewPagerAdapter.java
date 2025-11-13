package com.maya.jayantitraders;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class ViewPagerAdapter extends FragmentStateAdapter {

    public ViewPagerAdapter(@NonNull FragmentActivity fragmentActivity) {
        super(fragmentActivity);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        switch (position) {
            case 0:
                return new StockFragment();
            case 1:
                return new PurchaseFragment();
            case 2:
                return new SalesFragment();
            case 3:
                return new CustomersFragment();
            case 4:
                return new UdhariFragment();
            case 5:
                return new DailyRegisterFragment();
            default:
                return new StockFragment();
        }
    }

    @Override
    public int getItemCount() {
        return 6;
    }
}
