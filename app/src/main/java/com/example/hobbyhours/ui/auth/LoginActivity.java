package com.example.hobbyhours.ui.auth;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.hobbyhours.data.HobbyRepository;
import com.example.hobbyhours.databinding.ActivityLoginBinding;
import com.example.hobbyhours.ui.main.MainActivity;
import com.example.hobbyhours.utils.Constants;

public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private HobbyRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        SharedPreferences prefs = getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        if (prefs.getBoolean(Constants.PREF_IS_LOGGED_IN, false)) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        repository = new HobbyRepository(this);

        binding.buttonLogin.setOnClickListener(v -> {
            String user = binding.editUsername.getText().toString().trim();
            String pass = binding.editPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Please enter username and password", Toast.LENGTH_SHORT).show();
                return;
            }

            long userId = repository.login(user, pass);
            if (userId != -1) {
                prefs.edit()
                    .putBoolean(Constants.PREF_IS_LOGGED_IN, true)
                    .putLong(Constants.PREF_USER_ID, userId)
                    .apply();
                startActivity(new Intent(this, MainActivity.class));
                finish();
            } else {
                Toast.makeText(this, "Invalid credentials", Toast.LENGTH_SHORT).show();
            }
        });

        binding.textSignup.setOnClickListener(v -> {
            startActivity(new Intent(this, SignupActivity.class));
        });
    }
}
