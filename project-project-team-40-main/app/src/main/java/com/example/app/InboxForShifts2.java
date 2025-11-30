package com.example.app;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.DatabaseError;

import java.sql.SQLOutput;
import java.util.List;

public class InboxForShifts2 extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inbox_shifts2);

        DatabaseManager dbman = new DatabaseManager();

        // set up backbutton
        Button backButton = findViewById(R.id.buttonBack);
        backButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), Landing.class);
                startActivity(i);
                finish();
            }
        });

        // set up newshiftbutton

        Button NewShiftButton = findViewById(R.id.newshiftbutton);
        NewShiftButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), NewShift.class);
                startActivity(i);
                finish();
            }
        });

        LinearLayout newShifts = findViewById(R.id.shiftListNew);


        AppState appState = new AppState();


        appState.getCurrentUser("Accepted", new AppState.OnUserSuccessCallback() {
            @Override
            public void onUserSuccess() {

                Account doctorAccount=appState.getCurrentAccount();
                String uid = doctorAccount.getUid();

                dbman.getShifts(uid, new DatabaseManager.ShiftListCallback() {
                    @Override
                    public void onSuccess(List<Shift> shifts) {
                        for(Shift shift: shifts)
                        {

                            newShifts.addView(new ShiftEntry(getApplicationContext(), newShifts, shift));
                        }
                    }

                    @Override
                    public void onError(DatabaseError databaseError) {

                    }
                });
            }
            @Override
            public void onError() {
                // Handle error

            }

        });
    }
}
