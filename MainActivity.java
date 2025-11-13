package com.maya.jayantitraders;

import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.MenuItem;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity {

    private ViewPager2 viewPager;
    private BottomNavigationView bottomNav;
    private TextView toolbarTitle;
    private Handler handler;
    private Runnable animationRunnable;
    private int[] colors = {Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.CYAN, Color.MAGENTA};
    private int colorIndex = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        toolbarTitle = findViewById(R.id.toolbar_title);
        viewPager = findViewById(R.id.view_pager);
        bottomNav = findViewById(R.id.bottom_navigation);

        ViewPagerAdapter adapter = new ViewPagerAdapter(this);
        viewPager.setAdapter(adapter);

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                bottomNav.getMenu().getItem(position).setChecked(true);
            }
        });

        bottomNav.setOnNavigationItemSelectedListener(new BottomNavigationView.OnNavigationItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {
                int itemId = item.getItemId();
                if (itemId == R.id.navigation_stock) {
                    viewPager.setCurrentItem(0);
                } else if (itemId == R.id.navigation_purchase) {
                    viewPager.setCurrentItem(1);
                } else if (itemId == R.id.navigation_sales) {
                    viewPager.setCurrentItem(2);
                } else if (itemId == R.id.navigation_customers) {
                    viewPager.setCurrentItem(3);
                } else if (itemId == R.id.navigation_udhari) {
                    viewPager.setCurrentItem(4);
                } else if (itemId == R.id.navigation_daily_register) {
                    viewPager.setCurrentItem(5);
                }
                return true;
            }
        });

        handler = new Handler(Looper.getMainLooper());
        animationRunnable = new Runnable() {
            @Override
            public void run() {
                Animation animation = AnimationUtils.loadAnimation(getApplicationContext(), R.anim.slide_in_out);
                toolbarTitle.startAnimation(animation);
                toolbarTitle.setTextColor(colors[colorIndex]);
                colorIndex = (colorIndex + 1) % colors.length;
                handler.postDelayed(this, 5000); // 5 seconds
            }
        };
        handler.post(animationRunnable);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (handler != null && animationRunnable != null) {
            handler.removeCallbacks(animationRunnable);
        }
    }
}
