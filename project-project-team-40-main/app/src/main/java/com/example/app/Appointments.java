package com.example.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.view.View;
import android.widget.*;
import android.os.Bundle;

public class Appointments extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_appointments);

        Button backButton = findViewById(R.id.buttonBackApp);
        backButton.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), Landing.class));
            finish();
        });

    }
}