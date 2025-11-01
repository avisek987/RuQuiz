package com.example.ruquiz;

import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.FragmentTransaction;

import com.example.ruquiz.databinding.ActivityMainBinding;
import com.google.android.material.navigation.NavigationBarView;

public class MainActivity extends AppCompatActivity {

    ActivityMainBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        //setSupportActionBar(binding.toolbar);

        // ✅ Load HomeFragment by default
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.content, new HomeFragment())
                .commit();

        // ✅ Handle BottomNavigation item selection
        binding.bottomBar.setOnItemSelectedListener(item -> {
            FragmentTransaction transaction = getSupportFragmentManager().beginTransaction();
            int itemId = item.getItemId();

            if (itemId == R.id.home) {
                transaction.replace(R.id.content, new HomeFragment());
            } else if (itemId == R.id.leaderboard) {
                transaction.replace(R.id.content, new LeaderboardsFragment());
            } else if (itemId == R.id.wallet) {
                transaction.replace(R.id.content, new WalletFragment());
            } else if (itemId == R.id.profile) {
                transaction.replace(R.id.content, new ProfileFragment());
            } else {
                return false;
            }

            transaction.commit();
            return true; // important: returning true signals selection handled
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.home_menu, menu);
        return super.onCreateOptionsMenu(menu);
    }


}
