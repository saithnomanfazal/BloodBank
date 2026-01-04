package com.android.iunoob.bloodbank.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.android.iunoob.bloodbank.R;
import com.android.iunoob.bloodbank.viewmodels.UserData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

public class ProfileActivity extends AppCompatActivity {

    private EditText inputemail, inputpassword, retypePassword, fullName, address, contact;
    private FirebaseAuth mAuth;
    private Button btnSignup;
    private ProgressDialog pd;
    private Spinner gender, bloodgroup, division;
    private CheckBox isDonor;

    private boolean isUpdate = false;

    private DatabaseReference db_ref, donor_ref;
    private FirebaseDatabase db_User;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        pd = new ProgressDialog(this);
        pd.setMessage("Loading...");
        pd.setCancelable(true);
        pd.setCanceledOnTouchOutside(false);

        mAuth = FirebaseAuth.getInstance();
        db_User = FirebaseDatabase.getInstance();
        db_ref = db_User.getReference("users");
        donor_ref = db_User.getReference("donors");

        inputemail = findViewById(R.id.input_userEmail);
        inputpassword = findViewById(R.id.input_password);
        retypePassword = findViewById(R.id.input_password_confirm);
        fullName = findViewById(R.id.input_fullName);
        gender = findViewById(R.id.gender);
        address = findViewById(R.id.inputAddress);
        division = findViewById(R.id.inputDivision);
        bloodgroup = findViewById(R.id.inputBloodGroup);
        contact = findViewById(R.id.inputMobile);
        isDonor = findViewById(R.id.checkbox);
        btnSignup = findViewById(R.id.button_register);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        if (mAuth.getCurrentUser() != null) {
            isUpdate = true;
            btnSignup.setText("Update Profile");
            inputemail.setVisibility(View.GONE);
            inputpassword.setVisibility(View.GONE);
            retypePassword.setVisibility(View.GONE);
            findViewById(R.id.image_logo).setVisibility(View.GONE);

            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Profile");
            }

            loadUserProfile();
        }

        btnSignup.setOnClickListener(v -> handleSubmit());
    }

    private void loadUserProfile() {
        pd.show();
        Query profile = db_ref.child(mAuth.getCurrentUser().getUid());
        profile.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                pd.dismiss();
                UserData user = snapshot.getValue(UserData.class);
                if (user != null) {
                    fullName.setText(user.getName());
                    gender.setSelection(user.getGender());
                    address.setText(user.getAddress());
                    contact.setText(user.getContact());
                    bloodgroup.setSelection(user.getBloodGroup());
                    division.setSelection(user.getDivision());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                pd.dismiss();
                Log.e("PROFILE", error.getMessage());
            }
        });
    }

    private void handleSubmit() {

        String Name = fullName.getText().toString().trim();
        String Contact = contact.getText().toString().trim();
        String Address = address.getText().toString().trim();

        if (Name.length() <= 2) {
            showError("Name");
            return;
        }
        if (Contact.length() < 11) {
            showError("Contact Number");
            return;
        }
        if (Address.length() <= 2) {
            showError("Address");
            return;
        }

        pd.show();

        if (!isUpdate) {
            createUser();
        } else {
            updateUser();
        }
    }

    private void createUser() {

        String email = inputemail.getText().toString().trim();
        String password = inputpassword.getText().toString().trim();
        String confirm = retypePassword.getText().toString().trim();

        if (email.isEmpty() || password.length() <= 5 || !password.equals(confirm)) {
            pd.dismiss();
            Toast.makeText(this, "Invalid signup information", Toast.LENGTH_LONG).show();
            return;
        }

        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(this, task -> {
                    if (task.isSuccessful()) {
                        saveUserData();
                    } else {
                        pd.dismiss();
                        Toast.makeText(this, "Registration failed", Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void updateUser() {
        saveUserData();
    }

    private void saveUserData() {

        String id = mAuth.getCurrentUser().getUid();

        db_ref.child(id).child("Name").setValue(fullName.getText().toString());
        db_ref.child(id).child("Gender").setValue(gender.getSelectedItemPosition());
        db_ref.child(id).child("Contact").setValue(contact.getText().toString());
        db_ref.child(id).child("BloodGroup").setValue(bloodgroup.getSelectedItemPosition());
        db_ref.child(id).child("Address").setValue(address.getText().toString());
        db_ref.child(id).child("Division").setValue(division.getSelectedItemPosition());

        String div = division.getSelectedItem().toString();
        String blood = bloodgroup.getSelectedItem().toString();

        if (isDonor.isChecked()) {
            donor_ref.child(div).child(blood).child(id).child("UID").setValue(id);
        } else {
            donor_ref.child(div).child(blood).child(id).removeValue();
        }

        pd.dismiss();
        Toast.makeText(this, "Profile saved successfully", Toast.LENGTH_LONG).show();
        startActivity(new Intent(this, Dashboard.class));
        finish();
    }

    private void showError(String field) {
        Toast.makeText(this, "Please enter valid " + field, Toast.LENGTH_LONG).show();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            onBackPressed();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
