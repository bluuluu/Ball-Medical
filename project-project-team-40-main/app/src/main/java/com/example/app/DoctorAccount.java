package com.example.app;

public class DoctorAccount extends Account{
    protected String employeeId;
    protected String specialty;

    DoctorAccount(
            String firstName,
            String lastName,
            String email,
            String password,
            String phoneNumber,
            String address,
            String uid,
            String employeeId,
            String specialty

    ){
        super(firstName, lastName, email, password, phoneNumber, address, uid);
        this.employeeId=employeeId;
        this.specialty=specialty;
        this.accountType = "Doctor";
    }

    public String getEmployeeId() { return this.employeeId; }
    public void setEmployeeId(String employeeId) { this.employeeId = employeeId; }

    public String getSpecialty(){ return this.specialty; }
    public void setSpecialty(String specialty){ this.specialty = specialty; }

}