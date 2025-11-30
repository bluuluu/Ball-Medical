package com.example.app;

import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class ShiftEntry extends AbstractEntry {
    LinearLayout layout;
    Shift shift;
    Button deleteButton;  // New delete button
    ShiftEntry me;

    public ShiftEntry(@NonNull Context context, LinearLayout parent, Shift shift) {
        super(context, parent);
        this.shift = shift;
        me = this;

        TextView dateTextView = new TextView(context);
        dateTextView.setText("Date: " + shift.getDateFormatted());
        addContent(context, dateTextView);

        TextView startTimeTextView = new TextView(context);
        startTimeTextView.setText("Start Time: " + shift.getStartTimeFormatted());
        addContent(context, startTimeTextView);

        TextView endTimeTextView = new TextView(context);
        endTimeTextView.setText("End Time: " + shift.getEndTimeFormatted());
        addContent(context, endTimeTextView);

        // Create a horizontal LinearLayout to hold only the delete button
        LinearLayout infoContainer = new LinearLayout(context);
        infoContainer.setOrientation(LinearLayout.HORIZONTAL);
        infoContainer.setGravity(Gravity.END);
        this.addView(infoContainer);

        // Create the delete button
        deleteButton = new Button(context);
        deleteButton.setText("Delete Shift");
        deleteButton.setOnClickListener(new OnClickListener() {
            @Override
            public void onClick(View view) {
                leftButtonCallback();
            }
        });

        // Set layout parameters to make the button small
        LinearLayout.LayoutParams buttonParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );

        // Add the delete button to the horizontal LinearLayout
        infoContainer.addView(deleteButton, buttonParams);
    }

    @Override
    protected void leftButtonCallback() {
        // Implement left button callback to delete the shift
        AlertDialog.Builder builder = new AlertDialog.Builder(getContext());
        builder.setMessage("Are you sure you want to delete this shift?")
                .setPositiveButton("Yes", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        AppState appState = new AppState();
                        appState.getCurrentUser("Accepted", new AppState.OnUserSuccessCallback() {
                            @Override
                            public void onUserSuccess() {

                                Account doctorAccount = appState.getCurrentAccount();
                                String uid = doctorAccount.getUid();

                                DatabaseReference shiftRef = FirebaseDatabase.getInstance().getReference()
                                        .child("User")
                                        .child("Accepted")
                                        .child(uid)
                                        .child("Shifts")
                                        .child(shift.getShiftID());

                                shiftRef.child("Shift ID").addListenerForSingleValueEvent(new ValueEventListener() {
                                    @Override
                                    public void onDataChange(@NonNull DataSnapshot snapshot) {

                                        String specificID = snapshot.getValue(String.class);
                                        deleteShift(uid, specificID);
                                        parent.removeView(me);
                                    }

                                    @Override
                                    public void onCancelled(@NonNull DatabaseError error) {

                                    }
                                });
                            }

                            @Override
                            public void onError() {
                                // Handle error
                            }
                        });

                    }
                })
                .setNegativeButton("No", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialogInterface, int i) {
                        // Do nothing if the user clicks "No"
                    }
                })
                .show();
    }

    private void deleteShift(String uid, String specificShift) {
        DatabaseReference shiftRef = FirebaseDatabase.getInstance().getReference()
                .child("User")
                .child("Accepted")
                .child(uid)
                .child("Shifts")
                .child(shift.getShiftID());

        shiftRef.removeValue();
    }
}
