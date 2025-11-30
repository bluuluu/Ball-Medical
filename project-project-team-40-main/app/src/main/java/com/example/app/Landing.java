package com.example.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseUser;

public class Landing extends AppCompatActivity {
    Button logOffButton, inboxButtonForAdmin, inboxButtonForDoctor, appointmentButton;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_landing);

        logOffButton = findViewById(R.id.button_log_out);
        logOffButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                FirebaseAuth.getInstance().signOut();
                Intent i = new Intent(getApplicationContext(), signin.class);
                startActivity(i);
                finish();
            }
        });


        inboxButtonForAdmin = findViewById(R.id.btn_inbox_admin);
        inboxButtonForDoctor = findViewById(R.id.btn_inbox_doctor);

        appointmentButton=findViewById(R.id.btn_appointment);


        AppState appState = new AppState();
        appState.getCurrentUser("Accepted", new AppState.OnUserSuccessCallback() {
            @Override
            public void onUserSuccess() {
                Account acc = AppState.getCurrentAccount();

                if (acc.getAccountType() == "Admin") inboxButtonForAdmin.setVisibility(View.VISIBLE);
                else if (acc.getAccountType() == "Doctor") inboxButtonForDoctor.setVisibility(View.VISIBLE);

            }
            @Override
            public void onError() {
                // Handle error
            }
        });

        inboxButtonForAdmin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), Inbox.class);
                startActivity(i);
            }
        });
        appointmentButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent n= new Intent(getApplicationContext(), Appointments.class);
                startActivity(n);
            }
        });

        inboxButtonForDoctor.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), InboxForShifts2.class);
                startActivity(i);
            }
        });

        setWelcomeMessage();
    }

    public void setWelcomeMessage() {

        AppState appState = AppState.getInstance();

        final TextView welcomeTV = (TextView) findViewById(R.id.welcomeMessageTextView);
        welcomeTV.setText("No information on this account");

        appState.getCurrentUser("Accepted", new AppState.OnUserSuccessCallback() {
            @Override
            public void onUserSuccess() {
                Account acc = AppState.getCurrentAccount();
                String welcomeMessage = "Welcome " + acc.getFirstName() + ", you are a " + acc.getAccountType();
                welcomeTV.setText(welcomeMessage);
            }

            @Override
            public void onError() {
                // Handle error
            }
        });

    }
}