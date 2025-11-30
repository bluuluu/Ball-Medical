package com.example.app;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import java.util.List;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseError;

public class signin extends AppCompatActivity {
    FirebaseAuth mAuth;
    TextInputEditText editEmail;
    TextInputEditText editPassword;
    Button btnSignIn;
    TextView textView;

    @Override
    public void onStart() {
        super.onStart();
        FirebaseUser currentUser = mAuth.getCurrentUser();
        
        if (currentUser != null) {
            Intent i = new Intent(getApplicationContext(), Landing.class);
            startActivity(i);
            finish();
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signin);

        mAuth = FirebaseAuth.getInstance();
        editEmail = findViewById(R.id.email);
        editPassword = findViewById(R.id.password);
        btnSignIn = findViewById(R.id.signIn_button);
        textView = findViewById(R.id.sign_up);

        textView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent i = new Intent(getApplicationContext(), signup.class);
                startActivity(i);
                finish();
            }
        });

        btnSignIn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String email;
                String password;

                email = String.valueOf(editEmail.getText());
                password = String.valueOf(editPassword.getText());

                if (TextUtils.isEmpty(email)) {
                    Toast.makeText(signin.this, "Enter email", Toast.LENGTH_SHORT).show();
                    return;
                }

                if (TextUtils.isEmpty(password)) {
                    Toast.makeText(signin.this, "Enter password", Toast.LENGTH_SHORT).show();
                    return;
                }

                mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {
                            AppState.databaseToAccount("Accepted", mAuth.getCurrentUser().getUid(), new AppState.AccountCallback() {
                                @Override
                                public void onAccountSuccess(Account account) {
                                    if(account != null){
                                        Toast.makeText(getApplicationContext(), "Signed in!", Toast.LENGTH_SHORT).show();
                                        Intent i = new Intent(getApplicationContext(), Landing.class); //Sends to LANDING
                                        startActivity(i);
                                        finish();
                                    }
                                }
                                @Override
                                public void onError(DatabaseError databaseError) {

                                }
                            });
                            AppState.databaseToAccount("New", mAuth.getCurrentUser().getUid(), new AppState.AccountCallback() {
                                @Override
                                public void onAccountSuccess(Account account) {
                                    if(account != null){
                                        Toast.makeText(getApplicationContext(), "Your account has not been processed yet!", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override
                                public void onError(DatabaseError databaseError) {

                                }
                            });

                            AppState.databaseToAccount("Rejected", mAuth.getCurrentUser().getUid(), new AppState.AccountCallback() {
                                @Override
                                public void onAccountSuccess(Account account) {
                                    if(account != null){
                                        Toast.makeText(getApplicationContext(), "Your account has been rejected! Please contact an admin", Toast.LENGTH_SHORT).show();
                                    }
                                }
                                @Override
                                public void onError(DatabaseError databaseError) {

                                }
                            });
                        }
                        else {
                            Toast.makeText(signin.this, "Authentication failed", Toast.LENGTH_SHORT).show();
                        }
                    }
                });
            }
        });
    }
}