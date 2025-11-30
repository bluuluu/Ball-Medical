package com.example.app;

import androidx.appcompat.app.AppCompatActivity;
import android.content.Intent;


import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;


import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;


public class signup extends AppCompatActivity {

    private EditText editFirstName;
    private EditText editLastName;
    private EditText editTextEmail;
    private EditText editTextPassword;
    private EditText editTextConfirmPassword;
    private EditText editPhone;
    private Button btn_register;
    private EditText editEmployee;
    private EditText editHealth;
    private EditText editaddress;
    int role = 1;

    String createdUid;

    FirebaseAuth fAuth;


    DatabaseReference reference;

    String[] item = {"Neurology", "Cardiology", "Pediatrics", "Urology", "Dermatology"};
    AutoCompleteTextView autoCompleteTextView;
    ArrayAdapter<String> adapterItems;
    @Override

    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_signup);

        editFirstName = findViewById(R.id.first_name);
        editLastName = findViewById(R.id.last_name);
        editTextEmail = findViewById(R.id.email);
        editTextPassword = findViewById(R.id.password);
        editTextConfirmPassword = findViewById(R.id.confirm_password);
        editPhone = findViewById(R.id.phone);
        editEmployee = findViewById(R.id.employee_id);
        editHealth = findViewById(R.id.healthcard_number);
        btn_register = findViewById(R.id.btn_signup);
        editaddress = findViewById(R.id.address);

        fAuth = FirebaseAuth.getInstance();

        editFirstName.addTextChangedListener(loginTextWatcher);
        editLastName.addTextChangedListener(loginTextWatcher);
        editTextEmail.addTextChangedListener(loginTextWatcher);
        editTextPassword.addTextChangedListener(loginTextWatcher);
        editTextConfirmPassword.addTextChangedListener(loginTextWatcher);
        editPhone.addTextChangedListener(loginTextWatcher);



        autoCompleteTextView = findViewById(R.id.auto_complete_txt);
        adapterItems = new ArrayAdapter<>(this, R.layout.list_item, item);
        autoCompleteTextView.setAdapter((adapterItems));
        autoCompleteTextView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                String item =adapterView.getItemAtPosition(i).toString();
                Toast.makeText(signup.this, "Item: " + item, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private TextWatcher loginTextWatcher = new TextWatcher() {
        @Override
        public void beforeTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            String Special = autoCompleteTextView.getText().toString().trim();
            if (role == 2) { //ROLE == 2 MEANS PATIENT and ROLE == 1 means DOCTOR
                autoCompleteTextView.getText().clear();
            }
        }

        //converting input to strings
        @Override
        public void onTextChanged(CharSequence charSequence, int i, int i1, int i2) {
            String FirstNameInput = editFirstName.getText().toString().trim();
            String LastNameInput = editLastName.getText().toString().trim();
            String EmailInput = editTextEmail.getText().toString().trim();
            String PasswordInput = editTextPassword.getText().toString().trim();
            String ConfirmPasswordInput = editTextConfirmPassword.getText().toString().trim();
            String PhoneInput = editPhone.getText().toString().trim();
            String HealthNumber = editHealth.getText().toString().trim();
            String Special = autoCompleteTextView.getText().toString().trim();
            String Employee = editEmployee.getText().toString().trim();
            String address = editaddress.getText().toString().trim();



            //LOGIC ADDED FOR BUTTON WHEN IT COMES TO ROLE
            if (role == 2) { //ROLE == 2 MEANS PATIENT and ROLE == 1 means DOCTOR
                autoCompleteTextView.getText().clear();
                btn_register.setEnabled(PasswordInput.length() >= 6 &&PhoneInput.length() == 10&&!address.isEmpty() &&!HealthNumber.isEmpty() && !FirstNameInput.isEmpty() && !LastNameInput.isEmpty() && !PhoneInput.isEmpty() && !EmailInput.isEmpty() && !PasswordInput.isEmpty() && !ConfirmPasswordInput.isEmpty()  && PasswordInput.equals(ConfirmPasswordInput));
            }

            else{
                btn_register.setEnabled(PasswordInput.length() >= 6 && PhoneInput.length() == 10&& !address.isEmpty() &&!Special.isEmpty() &&!Employee.isEmpty() && !FirstNameInput.isEmpty() && !LastNameInput.isEmpty() && !PhoneInput.isEmpty() && !EmailInput.isEmpty() && !PasswordInput.isEmpty() && !ConfirmPasswordInput.isEmpty() && PasswordInput.equals(ConfirmPasswordInput));
            }

        }
        @Override
        public void afterTextChanged(Editable editable) {
            validatePhone();
            validateEmail();
            validateHealth();
            validateAdress();
            validatePassword();
            validateConfirm();
            validateEmployee();
            validateFirst();
            validateLast();

            reference =FirebaseDatabase.getInstance().getReferenceFromUrl("https://seg-project-team-40-default-rtdb.firebaseio.com").child("User").child("New");


            btn_register = (Button) findViewById(R.id.btn_signup);

            btn_register.setOnClickListener(new View.OnClickListener() { ///THIS IS WHERE YOU HAVE TO ADD THE THING TO THE FIREBASE
                @Override
                public void onClick(View view) {
                    if (role == 1){
                        insertDoctorData();
                        
                    }
                    else{
                        insertPatientData();
                    }

                }
            });
        }
    };
    private boolean validatePhone(){
        String Phone_input = editPhone.getText().toString().trim();

        if (Phone_input.isEmpty()){
            editPhone.setError("Field can't be empty");
            return false;
        }
        else if(Phone_input.length() <= 9){
            editPhone.setError("Needs to be 10 digits");
            return false;
        }
        else{
            editPhone.setError(null);
            return true;

        }
    }

    private boolean validateAdress(){
        String Address_input = editaddress.getText().toString().trim();

        if (Address_input.isEmpty()){
            editaddress.setError("Field can't be empty");
            return false;
        }

        else{
            editaddress.setError(null);
            return true;

        }
    }

    private boolean validateHealth(){
        String Health_card = editHealth.getText().toString().trim();

        if (Health_card.isEmpty()){
            editHealth.setError("Field can't be empty");
            return false;
        }
        else if(Health_card.length() <= 9){
            editHealth.setError("Needs to be 10 characters");
            return false;
        }
        else{
            editHealth.setError(null);
            return true;

        }
    }

    private boolean validateEmployee(){
        String Employee_input = editEmployee.getText().toString().trim();

        if (Employee_input.isEmpty()){
            editEmployee.setError("Field can't be empty");
            return false;
        }

        else{
            editEmployee.setError(null);
            return true;

        }
    }

    private boolean validateFirst(){
        String First_input = editFirstName.getText().toString().trim();

        if (First_input.isEmpty()){
            editFirstName.setError("Field can't be empty");
            return false;
        }

        else{
            editFirstName.setError(null);
            return true;

        }
    }
    private boolean validateLast(){
        String Last_input = editLastName.getText().toString().trim();

        if (Last_input.isEmpty()){
            editLastName.setError("Field can't be empty");
            return false;
        }

        else{
            editLastName.setError(null);
            return true;

        }
    }


    private boolean validateEmail(){
        String EmailInput = editTextEmail.getText().toString().trim();

        if (EmailInput.isEmpty()){
            editTextEmail.setError("Field can't be empty");
            return false;
        }
        else if(!Patterns.EMAIL_ADDRESS.matcher(EmailInput).matches()){
            editTextEmail.setError("Please enter a valid email address");
            return false;
        }
        else{
            editTextEmail.setError(null);
            return true;

        }
    }

    private boolean validatePassword(){
        String Password_input = editTextPassword.getText().toString().trim();

        if (Password_input.isEmpty()){
            editTextPassword.setError("Field can't be empty");
            return false;
        }
        else if(Password_input.length() <= 5){
            editTextPassword.setError("Please enter a valid Password");
            return false;
        }
        else{
            editTextPassword.setError(null);
            return true;

        }
    }


    private boolean validateConfirm(){
        String Password_input = editTextPassword.getText().toString().trim();
        String Confirm_input = editTextConfirmPassword.getText().toString().trim();
        if (Confirm_input.isEmpty()){
            editTextConfirmPassword.setError("Field can't be empty");
            return false;
        }
        else if(!Confirm_input.equals(Password_input)){
            editTextConfirmPassword.setError("Passwords do not match");
            return false;
        }
        else{
            editTextConfirmPassword.setError(null);
            return true;

        }
    }
    public void btn_doctor(View view){
        role = 1; //Role
        autoCompleteTextView.setVisibility(View.VISIBLE);
        editEmployee.setVisibility(View.VISIBLE);
        editHealth.setVisibility(View.GONE);
        editHealth.getText().clear();
        editTextPassword.getText().clear();
        editTextConfirmPassword.getText().clear();
        autoCompleteTextView.getText().clear();
    }
    public void btn_patient(View view){
        role = 2; //Role
        autoCompleteTextView.setVisibility(View.GONE);
        editEmployee.setVisibility(View.GONE);
        autoCompleteTextView.dismissDropDown();
        editHealth.setVisibility(View.VISIBLE);
        editEmployee.getText().clear();
        autoCompleteTextView.getText().clear();
        editTextPassword.getText().clear();
        editTextConfirmPassword.getText().clear();
    }

    public void insertDoctorData(){
        String first_name = editFirstName.getText().toString();
        String last_name= editLastName.getText().toString();
        String email = editTextEmail.getText().toString();
        String password = editTextPassword.getText().toString();
        String phone_number = editPhone.getText().toString().trim();
        String employee_id = editEmployee.getText().toString().trim();
        String special = autoCompleteTextView.getText().toString().trim();
        String address = editaddress.getText().toString().trim();
        String[] specialties = {special};



        fAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {

                            FirebaseUser user = fAuth.getCurrentUser();
                            DoctorAccount doctorAccount= new DoctorAccount(first_name, last_name, email, password, phone_number, address, user.getUid(),  employee_id, special);
                            handleDatabaseOperation(doctorAccount, user.getUid());

                        } else {
                            Toast.makeText(signup.this, "Authentication failed.",
                                    Toast.LENGTH_SHORT).show();

                        }
                    }
                });


        Toast.makeText(signup.this, "REGISTER SUCCESS", Toast.LENGTH_SHORT).show();


        Intent intent = new Intent(signup.this, signin.class);
        startActivity(intent);
        finish();
    }
    public void insertPatientData(){
        String first_name = editFirstName.getText().toString();
        String last_name= editLastName.getText().toString();
        String email = editTextEmail.getText().toString();
        String password = editTextPassword.getText().toString();
        String phone_number = editPhone.getText().toString().trim();
        String health_card = editHealth.getText().toString().trim();
        String address = editaddress.getText().toString().trim();



        fAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(new OnCompleteListener<AuthResult>() {
                    @Override
                    public void onComplete(@NonNull Task<AuthResult> task) {
                        if (task.isSuccessful()) {

                            FirebaseUser user = fAuth.getCurrentUser();
                            PatientAccount patientAccount= new PatientAccount(first_name, last_name, email, password, phone_number, address, user.getUid(), health_card);
                            handleDatabaseOperation(patientAccount, user.getUid());

                        } else {
                            Toast.makeText(signup.this, "Authentication failed.",
                                    Toast.LENGTH_SHORT).show();

                        }
                    }
                });


        Toast.makeText(signup.this, "REGISTER SUCCESS", Toast.LENGTH_SHORT).show();
        Intent intent = new Intent(signup.this, signin.class);
        startActivity(intent);
        finish();
    }

    private void handleDatabaseOperation(Account account, String uid) {
        // Check if uid is not null before using it
        if (uid != null) {
            reference.child(uid).setValue(account);
        } else {
            // Handle the case where createdUid is null
            Toast.makeText(signup.this, "uid is null. Database operation not performed.", Toast.LENGTH_SHORT).show();
        }
    }
}