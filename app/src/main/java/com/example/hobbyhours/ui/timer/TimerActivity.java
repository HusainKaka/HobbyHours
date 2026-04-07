package com.example.hobbyhours.ui.timer;

import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.hobbyhours.data.HobbyRepository;
import com.example.hobbyhours.databinding.ActivityTimerBinding;
import com.example.hobbyhours.model.Session;
import com.example.hobbyhours.utils.Constants;
import com.example.hobbyhours.utils.DateUtils;
import com.example.hobbyhours.utils.FormatUtils;

import android.os.Handler;
import android.os.Looper;
import com.example.hobbyhours.model.HobbyWithStats;

public class TimerActivity extends AppCompatActivity {
    private ActivityTimerBinding binding;
    private long hobbyId;
    private HobbyRepository repository;
    private boolean isTimerRunning = false;
    private long secondsElapsed = 0;
    private CountDownTimer timer;
    private String startTime;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityTimerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        hobbyId = getIntent().getLongExtra(Constants.EXTRA_HOBBY_ID, -1);
        repository = new HobbyRepository(this);

        binding.buttonStartPause.setOnClickListener(v -> toggleTimer());
        binding.buttonStop.setOnClickListener(v -> stopTimer());
        binding.buttonBack.setOnClickListener(v -> finish());

        updateTimerUI();
    }

    private void toggleTimer() {
        if (isTimerRunning) {
            pauseTimer();
        } else {
            startTimer();
        }
    }

    private void startTimer() {
        if (startTime == null) {
            startTime = DateUtils.formatNow();
        }
        isTimerRunning = true;
        binding.buttonStartPause.setText("Pause");
        timer = new CountDownTimer(Long.MAX_VALUE, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                secondsElapsed++;
                updateTimerUI();
            }

            @Override
            public void onFinish() {}
        }.start();
    }

    private void pauseTimer() {
        isTimerRunning = false;
        binding.buttonStartPause.setText("Resume");
        if (timer != null) {
            timer.cancel();
        }
    }

    private void stopTimer() {
        if (timer != null) {
            timer.cancel();
        }
        if (secondsElapsed >= 60) {
            long minutes = secondsElapsed / 60;
            int xp = (int) (minutes * Constants.XP_PER_MINUTE);
            Session session = new Session(hobbyId, startTime, DateUtils.formatNow(), minutes, xp);
            repository.insertSession(session);
            
            // Check for 10,000 hours milestone
            HobbyWithStats hobby = repository.getHobbyWithStats(hobbyId);
            boolean isMilestone = hobby != null && hobby.getTotalMinutes() >= 600000;

            binding.confettiView.setVisibility(View.VISIBLE);
            binding.confettiView.start(isMilestone);

            Toast.makeText(this, isMilestone ? "UNBELIEVABLE! 10,000 HOURS REACHED!" : "Session saved! +" + xp + " XP", Toast.LENGTH_LONG).show();
            
            binding.buttonStartPause.setEnabled(false);
            binding.buttonStop.setEnabled(false);
            
            new Handler(Looper.getMainLooper()).postDelayed(this::finish, 3000);
        } else {
            Toast.makeText(this, "Session too short to save.", Toast.LENGTH_SHORT).show();
            finish();
        }
    }

    private void updateTimerUI() {
        binding.textTimer.setText(FormatUtils.formatDurationDetailed(secondsElapsed));
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) {
            timer.cancel();
        }
    }
}
