package com.example.hobbyhours.ui.details;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import com.example.hobbyhours.R;
import com.example.hobbyhours.data.HobbyRepository;
import com.example.hobbyhours.databinding.ActivityHobbyDetailsBinding;
import com.example.hobbyhours.model.HobbyWithStats;
import com.example.hobbyhours.model.Session;
import com.example.hobbyhours.ui.main.AddHobbyActivity;
import com.example.hobbyhours.ui.timer.TimerActivity;
import com.example.hobbyhours.utils.Constants;
import com.example.hobbyhours.utils.FormatUtils;
import java.util.List;

public class HobbyDetailsActivity extends AppCompatActivity {
    private ActivityHobbyDetailsBinding binding;
    private HobbyRepository repository;
    private long hobbyId;
    private SessionAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHobbyDetailsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        hobbyId = getIntent().getLongExtra(Constants.EXTRA_HOBBY_ID, -1);
        if (hobbyId == -1) {
            Toast.makeText(this, "Error: Hobby ID not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        repository = new HobbyRepository(this);
        adapter = new SessionAdapter();

        setSupportActionBar(binding.toolbarDetails);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }

        binding.recyclerViewSessions.setLayoutManager(new LinearLayoutManager(this));
        binding.recyclerViewSessions.setAdapter(adapter);

        binding.buttonStartTimer.setOnClickListener(v -> {
            Intent intent = new Intent(this, TimerActivity.class);
            intent.putExtra(Constants.EXTRA_HOBBY_ID, hobbyId);
            startActivity(intent);
        });

        binding.buttonAddManualSession.setOnClickListener(v -> {
            Intent intent = new Intent(this, AddSessionActivity.class);
            intent.putExtra(Constants.EXTRA_HOBBY_ID, hobbyId);
            startActivity(intent);
        });

        loadData();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_hobby_details, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            finish();
            return true;
        } else if (id == R.id.action_edit) {
            Intent intent = new Intent(this, AddHobbyActivity.class);
            intent.putExtra(Constants.EXTRA_HOBBY_ID, hobbyId);
            startActivity(intent);
            return true;
        } else if (id == R.id.action_delete) {
            showDeleteConfirmation();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Hobby")
                .setMessage("Are you sure you want to delete this hobby and all its sessions? This action cannot be undone.")
                .setPositiveButton("DELETE", (dialog, which) -> {
                    repository.deleteHobby(hobbyId);
                    finish();
                })
                .setNegativeButton("CANCEL", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        HobbyWithStats hobby = repository.getHobbyWithStats(hobbyId);
        if (hobby == null) {
            finish();
            return;
        }

        binding.textHobbyName.setText(hobby.getName());
        binding.textLevelValue.setText(String.valueOf(hobby.getLevel()));
        binding.textXpValue.setText(String.format("%d / %d XP", hobby.getXp(), hobby.getXpToNextLevel()));
        binding.progressBarLevel.setProgress(hobby.getProgressPercent());
        binding.textTotalTimeValue.setText(FormatUtils.formatDuration(hobby.getTotalMinutes()));
        binding.textStreakValue.setText(String.format("%d days", hobby.getCurrentStreak()));

        List<Session> sessions = repository.getSessionsForHobby(hobbyId);
        adapter.setSessions(sessions);

        if (sessions.isEmpty()) {
            binding.recyclerViewSessions.setVisibility(View.GONE);
            binding.textNoSessions.setVisibility(View.VISIBLE);
        } else {
            binding.recyclerViewSessions.setVisibility(View.VISIBLE);
            binding.textNoSessions.setVisibility(View.GONE);
        }
    }
}
