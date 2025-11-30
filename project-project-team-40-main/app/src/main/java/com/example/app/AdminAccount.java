package com.example.app;

public class AdminAccount extends Account {

    AdminAccount(String firstName,
            String lastName,
            String email,
            String password,
            String phoneNumber,
            String address,
            String uid)
    {
        super(firstName,
                lastName,
                email,
                password,
                phoneNumber,
                address,
                uid);
        this.accountType = "Admin";


    }
}
