package com.example.partiekarte;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.util.Log;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;
import androidx.navigation.ui.AppBarConfiguration;
import androidx.navigation.ui.NavigationUI;
import androidx.viewpager2.widget.ViewPager2;

import com.example.partiekarte.databinding.ActivityFragmentBinding;
import com.google.android.material.bottomnavigation.BottomNavigationView;

public class FragmentActivity extends AppCompatActivity {
    public static final int FIRST_FRAGMENT_ID = R.id.PartieFragment;
    public static final int SECOND_FRAGMENT_ID = R.id.StatisticsFragment;
    public static final int THIRD_FRAGMENT_ID = R.id.PlayerFragment;
   // public static final int FOURTH_FRAGMENT_ID = R.id.CounterFragment;

    private AppBarConfiguration appBarConfiguration;
    private ActivityFragmentBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        Log.d("FragmentActivity", "onCreate: Started");

        EdgeToEdge.enable(this);
        super.onCreate(savedInstanceState);
        binding = ActivityFragmentBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        setupBottomNavigation();
        setupViewPager();
        // Set up bottom navigation
        setDestinations();
    }

    private void setupViewPager() {
        ViewPager2 viewPager = findViewById(R.id.viewPager);
        MyPagerAdapter pagerAdapter = new MyPagerAdapter(getSupportFragmentManager(), getLifecycle());
        viewPager.setPageTransformer((ViewPager2.PageTransformer) new DepthPageTransformer());
        viewPager.setAdapter(pagerAdapter);
    }

    private void setupBottomNavigation() {
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_fragment);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        NavigationUI.setupWithNavController(bottomNav, navController);
    }

    // Method to set destinations for the three fragments
    @SuppressLint("NonConstantResourceId")
    private void setDestinations() {
        ViewPager2 viewPager = findViewById(R.id.viewPager);
        MyPagerAdapter pagerAdapter = new MyPagerAdapter(getSupportFragmentManager(), getLifecycle());
        viewPager.setAdapter(pagerAdapter);
        NavController navController = Navigation.findNavController(this, R.id.nav_host_fragment_content_fragment);
        BottomNavigationView bottomNav = findViewById(R.id.bottom_navigation);
        NavigationUI.setupWithNavController(bottomNav, navController);

        // Set destinations for each item in the bottom navigation menu
        bottomNav.setOnNavigationItemSelectedListener(item -> {
            int itemId = item.getItemId();

            if (itemId == FIRST_FRAGMENT_ID) {
                Log.d("FragmentActivity", "Navigating to First Fragment");
                viewPager.setCurrentItem(0, false); // Set ViewPager2 position to 0 (First Fragment)
                return true;
            } else if (itemId == SECOND_FRAGMENT_ID) {
                Log.d("FragmentActivity", "Navigating to Second Fragment");
                viewPager.setCurrentItem(1, false); // Set ViewPager2 position to 1 (Second Fragment)
                return true;
            } else if (itemId == THIRD_FRAGMENT_ID) {
                Log.d("FragmentActivity", "Navigating to Third Fragment");
                viewPager.setCurrentItem(2, false); // Set ViewPager2 position to 2 (Third Fragment)
                return true;
            }
            Log.d("FragmentActivity", "Unknown destination");
            return false;
        });

        // Add a listener to synchronize ViewPager2 position with BottomNavigationView selection
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                // Set the selected item in the BottomNavigationView based on ViewPager2 position
                switch (position) {
                    case 0:
                        bottomNav.setSelectedItemId(FIRST_FRAGMENT_ID);
                        break;
                    case 1:
                        bottomNav.setSelectedItemId(SECOND_FRAGMENT_ID);
                        break;
                    case 2:
                        bottomNav.setSelectedItemId(THIRD_FRAGMENT_ID);
                        break;
                }
            }
        });
    }
}