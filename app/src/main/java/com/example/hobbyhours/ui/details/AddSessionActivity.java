package com.example.hobbyhours.ui.details;

import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.hobbyhours.data.HobbyRepository;
import com.example.hobbyhours.databinding.ActivityAddSessionBinding;
import com.example.hobbyhours.model.Session;
import com.example.hobbyhours.utils.Constants;
import com.example.hobbyhours.utils.DateUtils;
import java.util.Calendar;

import android.os.Handler;
import android.os.Looper;
import android.view.View;
import com.example.hobbyhours.model.HobbyWithStats;

public class AddSessionActivity extends AppCompatActivity {
    private ActivityAddSessionBinding binding;
    private HobbyRepository repository;
    private long hobbyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddSessionBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        hobbyId = getIntent().getLongExtra(Constants.EXTRA_HOBBY_ID, -1);
        repository = new HobbyRepository(this);

        binding.buttonSaveSession.setOnClickListener(v -> saveSession());
    }

    private void saveSession() {
        String durationStr = binding.editDuration.getText().toString().trim();
        if (durationStr.isEmpty()) {
            Toast.makeText(this, "Enter duration", Toast.LENGTH_SHORT).show();
            return;
        }

        long durationMinutes = Long.parseLong(durationStr);
        int year = binding.datePicker.getYear();
        int month = binding.datePicker.getMonth();
        int day = binding.datePicker.getDayOfMonth();

        Calendar cal = Calendar.getInstance();
        cal.set(year, month, day);
        String dateStr = DateUtils.formatDate(cal.getTime());

        Session session = new Session();
        session.setHobbyId(hobbyId);
        session.setDurationMinutes(durationMinutes);
        session.setStartTime(dateStr);
        session.setEndTime(dateStr);
        session.setXpEarned((int) (durationMinutes * Constants.XP_PER_MINUTE));

        repository.insertSession(session);
        
        // Check for 10,000 hours milestone
        HobbyWithStats hobby = repository.getHobbyWithStats(hobbyId);
        boolean isMilestone = hobby != null && hobby.getTotalMinutes() >= 600000; // 10,000 hours

        binding.confettiView.setVisibility(View.VISIBLE);
        binding.confettiView.start(isMilestone);

        Toast.makeText(this, isMilestone ? "UNBELIEVABLE! 10,000 HOURS REACHED!" : "Session added!", Toast.LENGTH_LONG).show();
        
        new Handler(Looper.getMainLooper()).postDelayed(this::finish, 3000);
    }
}
