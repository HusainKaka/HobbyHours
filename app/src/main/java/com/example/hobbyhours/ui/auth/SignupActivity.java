package com.example.hobbyhours.ui.auth;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.hobbyhours.data.HobbyRepository;
import com.example.hobbyhours.databinding.ActivitySignupBinding;
import com.example.hobbyhours.ui.main.MainActivity;
import com.example.hobbyhours.utils.Constants;

public class SignupActivity extends AppCompatActivity {
    private ActivitySignupBinding binding;
    private HobbyRepository repository;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySignupBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        repository = new HobbyRepository(this);

        binding.buttonSignup.setOnClickListener(v -> {
            String user = binding.editUsername.getText().toString().trim();
            String pass = binding.editPassword.getText().toString().trim();
            String confirm = binding.editConfirmPassword.getText().toString().trim();

            if (user.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
                return;
            }

            if (!pass.equals(confirm)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
                return;
            }

            long userId = repository.insertUser(user, pass);
            if (userId != -1) {
                SharedPreferences prefs = getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
                prefs.edit()
                    .putBoolean(Constants.PREF_IS_LOGGED_IN, true)
                    .putLong(Constants.PREF_USER_ID, userId)
                    .apply();
                
                Intent intent = new Intent(this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Username already exists", Toast.LENGTH_SHORT).show();
            }
        });

        binding.textLogin.setOnClickListener(v -> finish());
    }
}
