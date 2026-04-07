package com.example.hobbyhours.ui.main;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.hobbyhours.R;
import com.example.hobbyhours.data.HobbyRepository;
import com.example.hobbyhours.databinding.ActivityMainBinding;
import com.example.hobbyhours.model.GlobalStats;
import com.example.hobbyhours.model.Hobby;
import com.example.hobbyhours.ui.details.HobbyDetailsActivity;
import com.example.hobbyhours.ui.auth.LoginActivity;
import com.example.hobbyhours.utils.Constants;
import java.util.List;

public class MainActivity extends AppCompatActivity implements HobbyAdapter.OnHobbyClickListener {
    private ActivityMainBinding binding;
    private HobbyRepository repository;
    private HobbyAdapter adapter;
    private long userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        SharedPreferences prefs = getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        userId = prefs.getLong(Constants.PREF_USER_ID, -1);
        
        if (userId == -1) {
            startActivity(new Intent(this, com.example.hobbyhours.ui.auth.LoginActivity.class));
            finish();
            return;
        }

        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        setSupportActionBar(binding.toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        repository = new HobbyRepository(this);
        adapter = new HobbyAdapter(this);

        binding.recyclerViewHobbies.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewHobbies.setAdapter(adapter);

        binding.fabAddHobby.setOnClickListener(v -> {
            startActivity(new Intent(this, AddHobbyActivity.class));
        });

        loadData();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            SharedPreferences prefs = getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
            prefs.edit()
                    .remove(Constants.PREF_IS_LOGGED_IN)
                    .remove(Constants.PREF_USER_ID)
                    .apply();
            
            Intent intent = new Intent(this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void loadData() {
        List<Hobby> hobbies = repository.getAllHobbies(userId);
        adapter.setHobbies(hobbies);

        GlobalStats stats = repository.getGlobalStats(userId);
        binding.textTotalHours.setText(String.format("%d hrs", stats.totalMinutes / 60));
        binding.textActiveStreaks.setText(String.format("%d streak", stats.activeStreaks));
        binding.textTotalXp.setText(String.format("%d XP", stats.totalXp));
        
        if (hobbies.isEmpty()) {
            binding.recyclerViewHobbies.setVisibility(View.GONE);
            binding.textEmptyState.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerViewHobbies.setVisibility(View.VISIBLE);
            binding.textEmptyState.setVisibility(View.GONE);
        }
    }

    @Override
    public void onHobbyClick(Hobby hobby) {
        Intent intent = new Intent(this, HobbyDetailsActivity.class);
        intent.putExtra(Constants.EXTRA_HOBBY_ID, hobby.getId());
        startActivity(intent);
    }
}
