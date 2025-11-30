package com.example.app;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.view.View;
import android.widget.*;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseError;

import java.util.List;

import java.util.ArrayList;


public class Inbox extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_inbox);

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
        LinearLayout accountListNew = findViewById(R.id.accountListNew);
        LinearLayout accountListOld = findViewById(R.id.accountListOld);

        dbman.getAccountsInSubsection("New", new DatabaseManager.AccountListCallback() {
            @Override
            public void onAccountsSuccess(List<Account> accounts) {
                for(Account account: accounts)
                {
                    accountListNew.addView(new InboxEntry(getApplicationContext(), account, accountListNew, accountListOld));
                }
            }

            @Override
            public void onError(DatabaseError databaseError) {

            }
        });

        dbman.getAccountsInSubsection("Rejected", new DatabaseManager.AccountListCallback() {
            @Override
            public void onAccountsSuccess(List<Account> accounts) {
                for(Account account: accounts)
                {
                    accountListOld.addView(new InboxEntry(getApplicationContext(), account, accountListOld, accountListNew));
                }
            }

            @Override
            public void onError(DatabaseError databaseError) {

            }
        });

        RadioButton newButton = findViewById(R.id.radioButtonNew);
        RadioButton oldButton = findViewById(R.id.radioButtonOld);
        newButton.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                accountListNew.setVisibility(View.VISIBLE);
                accountListOld.setVisibility(View.GONE);
            }
        });
        oldButton.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                accountListOld.setVisibility(View.VISIBLE);
                accountListNew.setVisibility(View.GONE);

            }
        });
    }
}


