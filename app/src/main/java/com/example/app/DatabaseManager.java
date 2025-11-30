package com.example.app;
import android.widget.Toast;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.ValueEventListener;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class DatabaseManager {
    private DatabaseReference mDatabase;

    public DatabaseManager() {
        mDatabase = FirebaseDatabase.getInstance().getReference();
    }

    public void moveAccount(String uid, String from, String to) {
        DatabaseReference fromAcc = mDatabase.child("User").child(from).child(uid);
        DatabaseReference toAcc = mDatabase.child("User").child(to).child(uid);

        fromAcc.addListenerForSingleValueEvent(new ValueEventListener() {
            public void onDataChange(DataSnapshot data) {
                toAcc.setValue(data.getValue(), new DatabaseReference.CompletionListener() {
                    public void onComplete(DatabaseError databaseError, DatabaseReference databaseReference) {
                        fromAcc.removeValue();
                    }
                });
            }
            public void onCancelled(DatabaseError databaseError) {
                System.out.println("data error: " + databaseError.getMessage());
            }
        });
    }

    public interface AccountListCallback {
        void onAccountsSuccess(List<Account> accounts);
        void onError(DatabaseError databaseError);
    }

    public void getAccountsInSubsection(String subsection, AccountListCallback callback) {
        DatabaseReference reference = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://seg-project-team-40-default-rtdb.firebaseio.com")
                .child("User")
                .child(subsection);

        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<Account> accounts = new ArrayList<>();

                for (DataSnapshot child : dataSnapshot.getChildren()) {
                    String uid = child.getKey();
                    AppState.databaseToAccount(subsection, uid, new AppState.AccountCallback() {
                        @Override
                        public void onAccountSuccess(Account account) {
                            accounts.add(account);
                            if (accounts.size() == dataSnapshot.getChildrenCount()) {
                                callback.onAccountsSuccess(accounts);
                            }
                        }

                        @Override
                        public void onError(DatabaseError databaseError) {
                            callback.onError(databaseError);
                        }
                    });
                }
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError);
            }
        });
    }

    public interface ShiftListCallback {
        void onSuccess(List<Shift> shifts);
        void onError(DatabaseError databaseError);
    }

    public void getShifts(String uid, ShiftListCallback callback) {
        DatabaseReference reference = FirebaseDatabase.getInstance()
                .getReferenceFromUrl("https://seg-project-team-40-default-rtdb.firebaseio.com")
                .child("User")
                .child("Accepted")
                .child(uid)
                .child("Shifts");

        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                List<Shift> shiftsList = new ArrayList<>();

                for (DataSnapshot child : dataSnapshot.getChildren()) {
                    String tmp = child.getKey();

                    // make string into shift
                    String dateString = child.child("Date").getValue(String.class);
                    String startTimeText = child.child("Start Time").getValue(String.class);
                    String endTimeText = child.child("End Time").getValue(String.class);

                    DateTimeFormatter formatted1 = DateTimeFormatter.ofPattern("EEEE, MMMM dd, yyyy");
                    LocalDate localDate = LocalDate.parse(dateString, formatted1);

                    DateTimeFormatter formatted2 = DateTimeFormatter.ofPattern("HH:mm"); // StartTime + EndTime
                    LocalTime localStart = LocalTime.parse(startTimeText, formatted2);
                    LocalTime localEnd = LocalTime.parse(endTimeText, formatted2);

                    Shift shift = new Shift(localDate, localStart, localEnd, tmp);

                    // add shift to list
                    shiftsList.add(shift);
                }

                callback.onSuccess(shiftsList);
            }
            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError);
            }
        });
    }
}


