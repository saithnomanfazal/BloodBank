package com.android.iunoob.bloodbank.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.android.iunoob.bloodbank.R;
import com.android.iunoob.bloodbank.viewmodels.UserData;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.ValueEventListener;

import java.util.Calendar;

public class PostActivity extends AppCompatActivity {

    ProgressDialog pd;

    EditText text1, text2;
    Spinner spinner1, spinner2;
    Button btnpost;

    FirebaseDatabase fdb;
    DatabaseReference db_ref;
    FirebaseAuth mAuth;

    Calendar cal;
    String uid;
    String Time, Date;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_post);

        pd = new ProgressDialog(this);
        pd.setMessage("Loading...");
        pd.setCancelable(true);
        pd.setCanceledOnTouchOutside(false);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Post Blood Request");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        text1 = findViewById(R.id.getMobile);
        text2 = findViewById(R.id.getLocation);

        spinner1 = findViewById(R.id.SpinnerBlood);
        spinner2 = findViewById(R.id.SpinnerDivision);

        btnpost = findViewById(R.id.postbtn);

        // Firebase init
        mAuth = FirebaseAuth.getInstance();
        fdb = FirebaseDatabase.getInstance();
        db_ref = fdb.getReference("posts");

        // Time & Date
        cal = Calendar.getInstance();
        int day = cal.get(Calendar.DAY_OF_MONTH);
        int month = cal.get(Calendar.MONTH) + 1;
        int year = cal.get(Calendar.YEAR);
        int hour = cal.get(Calendar.HOUR);
        int min = cal.get(Calendar.MINUTE);

        String ampm = cal.get(Calendar.AM_PM) == Calendar.PM ? "PM" : "AM";

        Time = String.format("%02d:%02d %s", hour, min, ampm);
        Date = day + "/" + month + "/" + year;

        FirebaseUser curUser = mAuth.getCurrentUser();
        if (curUser == null) {
            startActivity(new Intent(PostActivity.this, LoginActivity.class));
            finish();
            return;
        } else {
            uid = curUser.getUid();
        }

        btnpost.setOnClickListener(v -> {

            if (text1.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "Enter your contact number!", Toast.LENGTH_LONG).show();
                return;
            }

            if (text2.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "Enter your location!", Toast.LENGTH_LONG).show();
                return;
            }

            pd.show();
            Query findname = fdb.getReference("users").child(uid);

            findname.addListenerForSingleValueEvent(new ValueEventListener() {
                @Override
                public void onDataChange(@NonNull DataSnapshot snapshot) {
                    pd.dismiss();

                    if (snapshot.exists()) {
                        UserData user = snapshot.getValue(UserData.class);

                        if (user != null) {
                            db_ref.child(uid).child("Name").setValue(user.getName());
                            db_ref.child(uid).child("Contact").setValue(text1.getText().toString());
                            db_ref.child(uid).child("Address").setValue(text2.getText().toString());
                            db_ref.child(uid).child("Division").setValue(spinner2.getSelectedItem().toString());
                            db_ref.child(uid).child("BloodGroup").setValue(spinner1.getSelectedItem().toString());
                            db_ref.child(uid).child("Time").setValue(Time);
                            db_ref.child(uid).child("Date").setValue(Date);

                            Toast.makeText(PostActivity.this,
                                    "Your post has been created successfully",
                                    Toast.LENGTH_LONG).show();

                            startActivity(new Intent(PostActivity.this, Dashboard.class));
                            finish();
                        }
                    } else {
                        Toast.makeText(PostActivity.this,
                                "Database error occurred",
                                Toast.LENGTH_LONG).show();
                    }
                }

                @Override
                public void onCancelled(@NonNull DatabaseError error) {
                    pd.dismiss();
                    Log.e("POST_ERROR", error.getMessage());
                }
            });
        });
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
