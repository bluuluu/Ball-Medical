package com.example.app;

import android.content.Context;
import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.ColorInt;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;

import com.google.firebase.database.DatabaseError;

public class InboxEntry extends CardView {
    TextView nameTypeView, phoneEmailView, addressView;
    Button approvalButton, rejectionButton;
    LinearLayout layout;
    Account account;
    LinearLayout parent;
    LinearLayout neighbour;
    public InboxEntry(@NonNull Context context, Account account, LinearLayout parent, LinearLayout neighbour) {
        super(context);
        InboxEntry me = this;
        this.account = account;
        this.parent = parent;
        this.neighbour = neighbour;

        // Linear layout to contain all of the views in an InboxEntry
        this.layout = new LinearLayout(context);
        this.layout.setOrientation(LinearLayout.VERTICAL);
        this.addView(layout);

        // Create all the textViews
        this.nameTypeView = new TextView(context);
        String nameTypeString = this.account.getAccountType()+ " " + this.account.getLastName().toUpperCase() + " " + this.account.getFirstName();
        this.nameTypeView.setText(nameTypeString);
        this.layout.addView(this.nameTypeView);

        this.phoneEmailView = new TextView(context);
        String phoneEmailString = "Phone: " + this.account.getPhoneNumber() + "      Email: " + this.account.getEmail();
        this.phoneEmailView.setText(phoneEmailString);
        this.layout.addView(this.phoneEmailView);

        this.addressView = new TextView(context);
        this.addressView.setText("Address: " + this.account.getAddress());
        this.layout.addView(this.addressView);

        TextView healthOrEmployeeNum = new TextView(context);

        // Check if the account is a patient or doctor and display the respective information
        if(account instanceof PatientAccount)
        {
            healthOrEmployeeNum.setText("Health Number: " + ((PatientAccount) account).getHealthNumber());
            this.layout.addView(healthOrEmployeeNum);
        } else if(account instanceof DoctorAccount)
        {
            healthOrEmployeeNum.setText("Employee Number: " + ((DoctorAccount) account).getEmployeeId());
            this.layout.addView(healthOrEmployeeNum);
        }

        // set up the approval and rejection buttons layout
        LinearLayout approvalOptions = new LinearLayout(context);
        approvalOptions.setHorizontalGravity(Gravity.CENTER_HORIZONTAL);
        this.layout.addView(approvalOptions);

        this.approvalButton = new Button(context);
        this.approvalButton.setText("O");
        approvalOptions.addView(this.approvalButton);

        this.rejectionButton = new Button(context);
        this.rejectionButton.setText("X");
        approvalOptions.addView(this.rejectionButton);

        // set up approval and rejection button callbacks
        DatabaseManager dbman = new DatabaseManager();
        //AppState appState = AppState.getInstance();
        this.approvalButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // move account from where it is to accepted, then delete card
                // check if account is in New
                AppState.databaseToAccount("New", account.getUid(), new AppState.AccountCallback() {
                    @Override
                    public void onAccountSuccess(Account returnedAccount) {
                        if(returnedAccount != null){
                            dbman.moveAccount(returnedAccount.getUid(), "New", "Accepted");
                            parent.removeView(me);
                        }
                    }

                    @Override
                    public void onError(DatabaseError databaseError) {
                        Toast.makeText(context, "DATABASE ERROR", Toast.LENGTH_SHORT).show();
                    }
                });
                // check if account is in Rejected
                AppState.databaseToAccount("Rejected", account.getUid(), new AppState.AccountCallback() {
                    @Override
                    public void onAccountSuccess(Account returnedAccount) {
                        if(returnedAccount != null){
                            dbman.moveAccount(returnedAccount.getUid(), "Rejected", "Accepted");
                            parent.removeView(me);
                        }
                    }

                    @Override
                    public void onError(DatabaseError databaseError) {
                        Toast.makeText(context, "DATABASE ERROR", Toast.LENGTH_SHORT).show();
                    }
                });
                //Toast.makeText(context, "APPROVED", Toast.LENGTH_SHORT).show();
            }
        });

        this.rejectionButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                // move card from where it is to rejected, then delete card
                // check if account is in New
                AppState.databaseToAccount("New", account.getUid(), new AppState.AccountCallback() {
                    @Override
                    public void onAccountSuccess(Account returnedAccount) {
                        if(returnedAccount != null){
                            dbman.moveAccount(returnedAccount.getUid(), "New", "Rejected");
                            // swap parent and neighbour
                            swapParentNeighbour();
                        }
                    }

                    @Override
                    public void onError(DatabaseError databaseError) {
                        Toast.makeText(context, "DATABASE ERROR", Toast.LENGTH_SHORT).show();
                    }
                });
                //Toast.makeText(context, "REJECTED", Toast.LENGTH_SHORT).show();
            }
        });

    }

    // to swap neighbour and parent
    private void swapParentNeighbour()
    {
        this.parent.removeView(this);
        this.neighbour.addView(this);
        LinearLayout tmp = this.parent;
        this.parent = this.neighbour;
        this.neighbour = tmp;
    }
}
