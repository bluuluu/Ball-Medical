package com.example.app;

public class PatientAccount extends Account {
    protected String healthNumber;

    PatientAccount(String firstName,
                   String lastName,
                   String email,
                   String password,
                   String phoneNumber,
                   String address,
                   String uid,
                   String healthNumber) {

        super(firstName,
                lastName,
                email,
                password,
                phoneNumber,
                address,
                uid);

        this.healthNumber = healthNumber;
        this.accountType = "Patient";

    }

    public String getHealthNumber() { return this.healthNumber; }

}
