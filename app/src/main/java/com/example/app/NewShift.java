package com.example.app;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.DialogFragment;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.TextView;


import android.widget.Button;
import android.widget.Toast;


import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicBoolean;

public class NewShift extends AppCompatActivity implements DatePickerDialog.OnDateSetListener {
    private Button startTime, endTime, backBTN, confirmBTN;
    private int hour, minute;
    private String dateString;
    DatabaseReference reference;
    DatabaseManager dbman = new DatabaseManager();
    String startTimeText;
    String endTimeText;
    DateTimeFormatter formatted1 = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy");
    DateTimeFormatter formatted2 = DateTimeFormatter.ofPattern("HH:mm"); // StartTime + EndTime

    @Override
    protected void onCreate(Bundle savedInstanceState){
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_newshift);
        startTime = findViewById(R.id.btn_starttime);
        endTime = findViewById(R.id.btn_endtime);
        backBTN = findViewById(R.id.btn_back);
        confirmBTN = findViewById(R.id.btn_confirm);

        backBTN.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                backButton();
            }
        });

        Button dateButton = (Button) findViewById(R.id.btn_pickDate);
        dateButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                DialogFragment datePicker = new DatePickerFragment();
                datePicker.show(getSupportFragmentManager(), "Date picker");
            }
        });
    }

    public void popTimePickerStart(View view){
        TimePickerDialog.OnTimeSetListener onTimeSetListener = (timePicker, selectedHour, selectedMinute) -> {
            hour = selectedHour;
            minute = fixMinute(selectedMinute);
            startTimeText = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
            startTime.setText(startTimeText);
        };
        showTimePickerDialog(onTimeSetListener);
    }

    public void popTimePickerEnd(View view){
        TimePickerDialog.OnTimeSetListener onTimeSetListener = (timePicker, selectedHour, selectedMinute) -> {
            hour = selectedHour;
            minute = fixMinute(selectedMinute);
            endTimeText = String.format(Locale.getDefault(), "%02d:%02d", hour, minute);
            endTime.setText(endTimeText);
        };
        showTimePickerDialog(onTimeSetListener);
    }

    private void showTimePickerDialog(TimePickerDialog.OnTimeSetListener onTimeSetListener) {
        int style = AlertDialog.THEME_HOLO_LIGHT;
        TimePickerDialog timePickerDialog = new TimePickerDialog(this, style, onTimeSetListener, hour, minute, true);
        timePickerDialog.setTitle("Select Time");
        timePickerDialog.show();
    }

    private int fixMinute(int minute) {
        if (minute < 30){
            return 0;
        }
        return 30;
    }

    @Override
    public void onDateSet(DatePicker view, int year, int month, int day) {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.YEAR, year);
        c.set(Calendar.MONTH, month);
        c.set(Calendar.DAY_OF_MONTH, day);
        String currentDateString = DateFormat.getDateInstance(DateFormat.FULL).format(c.getTime());
        dateString = currentDateString;
        TextView textView = (TextView) findViewById(R.id.textView2);
        textView.setText(currentDateString);
    }

    public void backButton(){
        Intent intent = new Intent(this, Landing.class);
        startActivity(intent);
    }

    public void Confirm_button(View view) {

        AppState appState = new AppState();
        appState.getCurrentUser("Accepted", new AppState.OnUserSuccessCallback() {
            @Override
            public void onUserSuccess() {
                try{
                    LocalDate localDate = LocalDate.parse(dateString, formatted1);
                    LocalTime localStart = LocalTime.parse(startTimeText, formatted2);
                    LocalTime localEnd = LocalTime.parse(endTimeText, formatted2);
                } catch(Exception e) {
                    Toast.makeText(NewShift.this, "Please Validate inputs", Toast.LENGTH_SHORT).show();
                    return;
                }

                Account doctorAccount=appState.getCurrentAccount();
                String uid = doctorAccount.getUid();

                if (!validateDate() || !validateEndTime()){
                    Toast.makeText(NewShift.this, "Please Validate inputs", Toast.LENGTH_SHORT).show();
                }
                else{
                    reference = FirebaseDatabase.getInstance().getReference()
                            .child("User").child("Accepted")
                            .child(uid).child("Shifts")
                            .push();

                    reference.child("Date")
                            .setValue(dateString);

                    reference.child("Start Time")
                            .setValue(startTimeText);

                    reference.child("End Time")
                            .setValue(endTimeText);

                    reference.child("Shift ID")
                            .setValue(reference.getKey());

                    Toast.makeText(NewShift.this, "Shift has been added", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError() {
                // Handle error
            }
        });
    }

    private boolean validateDate(){
        LocalDate localDate = LocalDate.parse(dateString, formatted1);
        return localDate.isAfter(LocalDate.now());
    }

    private boolean validateEndTime() {
        LocalTime localStart = LocalTime.parse(startTimeText, formatted2);
        LocalTime localEnd = LocalTime.parse(endTimeText, formatted2);
        return localStart.isBefore(localEnd);
    }








    private boolean shiftConflict() {
        String date = dateString;
        AtomicBoolean conflict = new AtomicBoolean(false);

        DateTimeFormatter formatted2 = DateTimeFormatter.ofPattern("HH:mm"); // StartTime + EndTime
        LocalTime localStart = LocalTime.parse(startTimeText, formatted2);
        LocalTime localEnd = LocalTime.parse(endTimeText, formatted2);

        CountDownLatch latch = new CountDownLatch(1);

        // Get current account
        Account doctorAccount = AppState.getCurrentAccount();
        String uid = doctorAccount.getUid();

        dbman.getShifts(uid, new DatabaseManager.ShiftListCallback() {
            @Override
            public void onSuccess(List<Shift> shifts) {
                for (Shift tmp : shifts) {
                    if (date.equals(tmp.getDateFormatted())) {
                        if ((localStart.isAfter(tmp.getStartTime()) && localStart.isBefore(tmp.getEndTime())) ||
                                (localEnd.isAfter(tmp.getStartTime()) && localEnd.isBefore(tmp.getEndTime()))) {
                            conflict.set(true);
                            break;
                        }
                    }
                }
                latch.countDown();
            }

            @Override
            public void onError(DatabaseError databaseError) {
                // Handle error
                latch.countDown();
            }
        });

        try {
            latch.await(); // Wait for the Firebase call to complete
        } catch (InterruptedException e) {

        }

        return conflict.get();
    }

}