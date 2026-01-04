package com.android.iunoob.bloodbank.activities;

import android.app.ProgressDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.android.iunoob.bloodbank.R;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.FirebaseAuth;

public class RestorePassword extends AppCompatActivity {

    private EditText useremail;
    private FirebaseAuth mAuth;
    private ProgressDialog pd;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_restore_password);

        mAuth = FirebaseAuth.getInstance();

        pd = new ProgressDialog(this);
        pd.setMessage("Loading...");
        pd.setCancelable(true);
        pd.setCanceledOnTouchOutside(false);

        useremail = findViewById(R.id.resetUsingEmail);

        findViewById(R.id.resetPassbtn).setOnClickListener(v -> {

            String email = useremail.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                useremail.setError("Email required!");
                return;
            }

            pd.show();
            mAuth.sendPasswordResetEmail(email)
                    .addOnCompleteListener(task -> {
                        pd.dismiss();

                        if (task.isSuccessful()) {
                            Toast.makeText(
                                    RestorePassword.this,
                                    "Password reset email sent to " + email,
                                    Toast.LENGTH_LONG
                            ).show();

                            startActivity(new Intent(RestorePassword.this, LoginActivity.class));
                            finish();
                        } else {
                            Toast.makeText(
                                    RestorePassword.this,
                                    "Something went wrong. Please try again later.",
                                    Toast.LENGTH_LONG
                            ).show();
                        }
                    });
        });
    }
}
