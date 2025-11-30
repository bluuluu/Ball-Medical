package com.example.app;

import android.app.Application;

import com.google.android.gms.tasks.Tasks;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.GenericTypeIndicator;
import com.google.firebase.database.ValueEventListener;

import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * <p>This class maintains global variables that are required at run time of the app.</p>
 * <p>In particular it has a reference to the currentAccount which is required for sign in and sign up functionality.</p>
 * Most important thing to do when using this class is to run the following line before doing anything else:
 * @code AppState appState = AppState.getInstance();
 */
public class AppState extends Application {

    static private Account currentAccount = null;
    static private AppState instance = null;

    /**
     * First function that must be run when using this class.
     * Uses the Singleton pattern; makes sure only one instance of AppState exists.
     * @return instance; the instance of AppState. Creates it if it has not been created yet.
     */
    public static AppState getInstance()
    {
        if (instance == null)
        {
            instance = new AppState();
        }

        return instance;
    }
    public static Account getCurrentAccount () {
        if (instance == null) {
            getInstance();
        }
        return currentAccount;
    }

    public static void setCurrentAccount(Account account) { currentAccount = account; }


    public interface AccountCallback {
        void onAccountSuccess(Account account);
        void onError(DatabaseError databaseError);
    }

    public static void databaseToAccount(String subsection, String uid, AccountCallback callback) {
        DatabaseReference reference = FirebaseDatabase.getInstance().getReferenceFromUrl("https://seg-project-team-40-default-rtdb.firebaseio.com").child("User").child(subsection).child(uid);
        reference.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                if (dataSnapshot.exists()) {
                    String accountType = dataSnapshot.child("accountType").getValue(String.class);

                    switch (accountType) {
                        case "Doctor":
                            String doctorFirstName = dataSnapshot.child("firstName").getValue(String.class);
                            String doctorLastName = dataSnapshot.child("lastName").getValue(String.class);
                            String doctorEmail = dataSnapshot.child("email").getValue(String.class);
                            String doctorPassword = dataSnapshot.child("password").getValue(String.class);
                            String doctorPhoneNumber = dataSnapshot.child("phoneNumber").getValue(String.class);
                            String doctorAddress = dataSnapshot.child("address").getValue(String.class);
                            String doctorUid = dataSnapshot.child("uid").getValue(String.class);
                            String doctorEmployeeId = dataSnapshot.child("employeeId").getValue(String.class);
                            String doctorSpecialty = dataSnapshot.child("specialty").getValue(String.class);

                            DoctorAccount doctorAccount = new DoctorAccount(doctorFirstName, doctorLastName, doctorEmail, doctorPassword, doctorPhoneNumber, doctorAddress, doctorUid, doctorEmployeeId, doctorSpecialty);
                            callback.onAccountSuccess(doctorAccount);
                            break;

                        case "Patient":
                            String patientFirstName = dataSnapshot.child("firstName").getValue(String.class);
                            String patientLastName = dataSnapshot.child("lastName").getValue(String.class);
                            String patientEmail = dataSnapshot.child("email").getValue(String.class);
                            String patientPassword = dataSnapshot.child("password").getValue(String.class);
                            String patientPhoneNumber = dataSnapshot.child("phoneNumber").getValue(String.class);
                            String patientAddress = dataSnapshot.child("address").getValue(String.class);
                            String patientUid = dataSnapshot.child("uid").getValue(String.class);
                            String patientHealthNumber = dataSnapshot.child("healthNumber").getValue(String.class);

                            PatientAccount patientAccount = new PatientAccount(patientFirstName, patientLastName, patientEmail, patientPassword, patientPhoneNumber, patientAddress, patientUid, patientHealthNumber);
                            callback.onAccountSuccess(patientAccount);
                            break;

                        case "Admin":
                            String adminFirstName = dataSnapshot.child("firstName").getValue(String.class);
                            String adminLastName = dataSnapshot.child("lastName").getValue(String.class);
                            String adminEmail = dataSnapshot.child("email").getValue(String.class);
                            String adminPassword = dataSnapshot.child("password").getValue(String.class);
                            String adminPhoneNumber = dataSnapshot.child("phoneNumber").getValue(String.class);
                            String adminAddress = dataSnapshot.child("address").getValue(String.class);
                            String adminUid = dataSnapshot.child("uid").getValue(String.class);

                            AdminAccount adminAccount = new AdminAccount(adminFirstName, adminLastName, adminEmail, adminPassword, adminPhoneNumber, adminAddress, adminUid);
                            callback.onAccountSuccess(adminAccount);
                            break;
                        default:
                            // Account type not found
                            break;
                    }
                }
            }

            @Override
            public void onCancelled(DatabaseError databaseError) {
                callback.onError(databaseError);
            }
        });
    }
    
    public interface OnUserSuccessCallback {
        void onUserSuccess();
        void onError();
    }
    
    public void getCurrentUser(String subsection, OnUserSuccessCallback callback) {
        FirebaseUser currentUser = FirebaseAuth.getInstance().getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            databaseToAccount(subsection, uid, new AccountCallback() {
                @Override
                public void onAccountSuccess(Account account) {
                    setCurrentAccount(account);
                    callback.onUserSuccess();
                }

                @Override
                public void onError(DatabaseError databaseError) {
                    callback.onError();
                }
            });
        }
    }
}
