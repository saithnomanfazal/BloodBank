package com.android.iunoob.bloodbank.activities;

import static androidx.core.content.ContextCompat.startActivity;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.android.iunoob.bloodbank.R;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private Button signin, signup, resetpass;
    private EditText inputemail, inputpassword;
    private FirebaseAuth mAuth;
    private ProgressDialog pd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        pd = new ProgressDialog(this);
        pd.setMessage("Loading...");
        pd.setCancelable(true);
        pd.setCanceledOnTouchOutside(false);

        mAuth = FirebaseAuth.getInstance();

        if (mAuth.getCurrentUser() != null) {
            startActivity(new Intent(LoginActivity.this, Dashboard.class));
            finish();
        }

        inputemail = findViewById(R.id.input_username);
        inputpassword = findViewById(R.id.input_password);

        signin = findViewById(R.id.button_login);
        signup = findViewById(R.id.button_register);
        resetpass = findViewById(R.id.button_forgot_password);

        signin.setOnClickListener(v -> {

            String email = inputemail.getText().toString().trim();
            String password = inputpassword.getText().toString().trim();

            if (!email.isEmpty() && !password.isEmpty()) {
                pd.show();
                mAuth.signInWithEmailAndPassword(email, password)
                        .addOnCompleteListener(LoginActivity.this, task -> {
                            pd.dismiss();
                            if (!task.isSuccessful()) {
                                Toast.makeText(LoginActivity.this,
                                        "Authentication Failed",
                                        Toast.LENGTH_LONG).show();
                                if (task.getException() != null) {
                                    Log.e("LOGIN_ERROR", task.getException().getMessage());
                                }
                            } else {
                                startActivity(new Intent(LoginActivity.this, Dashboard.class));
                                finish();
                            }
                        });
            } else {
                Toast.makeText(LoginActivity.this,
                        "Please fill all fields",
                        Toast.LENGTH_LONG).show();
            }
        });

        signup.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, ProfileActivity.class)));

        resetpass.setOnClickListener(v ->
                startActivity(new Intent(LoginActivity.this, RestorePassword.class)));
    }
}
