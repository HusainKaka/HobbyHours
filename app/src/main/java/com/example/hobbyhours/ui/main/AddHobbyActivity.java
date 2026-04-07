package com.example.hobbyhours.ui.main;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.example.hobbyhours.R;
import com.example.hobbyhours.data.HobbyRepository;
import com.example.hobbyhours.databinding.ActivityAddHobbyBinding;
import com.example.hobbyhours.model.Hobby;
import com.example.hobbyhours.utils.Constants;

public class AddHobbyActivity extends AppCompatActivity {
    private ActivityAddHobbyBinding binding;
    private HobbyRepository repository;
    private long hobbyId = -1;
    private long userId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        SharedPreferences prefs = getSharedPreferences(Constants.PREF_NAME, Context.MODE_PRIVATE);
        userId = prefs.getLong(Constants.PREF_USER_ID, -1);
        if (userId == -1) {
            finish();
            return;
        }

        binding = ActivityAddHobbyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        repository = new HobbyRepository(this);

        hobbyId = getIntent().getLongExtra(Constants.EXTRA_HOBBY_ID, -1);
        if (hobbyId != -1) {
            setTitle("Edit Hobby");
            loadHobbyData();
        } else {
            setTitle("Add Hobby");
        }

        binding.buttonSaveHobby.setOnClickListener(v -> saveHobby());
    }

    private void loadHobbyData() {
        Hobby hobby = repository.getHobbyById(hobbyId);
        if (hobby != null) {
            binding.editHobbyName.setText(hobby.getName());
            binding.editHobbyDescription.setText(hobby.getDescription());
            
            String color = hobby.getColor();
            if ("#E53935".equalsIgnoreCase(color)) binding.radioRed.setChecked(true);
            else if ("#1E88E5".equalsIgnoreCase(color)) binding.radioBlue.setChecked(true);
            else if ("#43A047".equalsIgnoreCase(color)) binding.radioGreen.setChecked(true);
            else binding.radioOrange.setChecked(true);
        }
    }

    private void saveHobby() {
        String name = binding.editHobbyName.getText().toString().trim();
        String description = binding.editHobbyDescription.getText().toString().trim();
        
        if (name.isEmpty()) {
            Toast.makeText(this, "Please enter a hobby name", Toast.LENGTH_SHORT).show();
            return;
        }

        String color = "#FF6F00"; // Default Orange
        int checkedId = binding.radioGroupColors.getCheckedRadioButtonId();
        if (checkedId == R.id.radio_red) color = "#E53935";
        else if (checkedId == R.id.radio_blue) color = "#1E88E5";
        else if (checkedId == R.id.radio_green) color = "#43A047";

        if (hobbyId != -1) {
            Hobby hobby = new Hobby(name, description, color);
            hobby.setId(hobbyId);
            repository.updateHobby(hobby);
            Toast.makeText(this, "Hobby updated!", Toast.LENGTH_SHORT).show();
        } else {
            Hobby hobby = new Hobby(name, description, color);
            repository.insertHobby(userId, hobby);
            Toast.makeText(this, "Hobby saved!", Toast.LENGTH_SHORT).show();
        }
        
        finish();
    }
}
