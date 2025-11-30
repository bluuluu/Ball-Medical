package com.example.app;

public abstract class Account {

    protected String accountType;
    protected String firstName;
    protected String lastName;
    protected String email;
    protected String password;
    protected String phoneNumber;
    protected String address;
    protected String uid;
    Account(String firstName,
            String lastName,
            String email,
            String password,
            String phoneNumber,
            String address,
            String uid)
    {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
        this.password = password;
        this.phoneNumber = phoneNumber;
        this.address = address;
        this.uid = uid;
    }
    public String getAccountType() {return this.accountType;}
    public String getFirstName() { return this.firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return this.lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return this.email; }
    public void setEmail(String email) { this.email = email; }
    public String getPassword() { return this.password; }
    public void setPassword(String password) { this.password = password; }
    public String getPhoneNumber() { return this.phoneNumber; }
    public void setPhoneNumber(String phoneNumber) { this.phoneNumber = phoneNumber; }
    public String getAddress(){return this.address;}
    public void setAddress(String address){this.address = address;}
    public String getUid(){return this.uid;}

}
