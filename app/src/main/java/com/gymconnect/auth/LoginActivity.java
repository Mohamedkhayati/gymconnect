package com.gymconnect.auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.gymconnect.R;
import com.gymconnect.home.HomeActivity;
import com.gymconnect.utils.FirebaseUtils;
import com.google.firebase.auth.FirebaseAuth;

public class LoginActivity extends AppCompatActivity {

    private EditText loginEmail, loginPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        loginEmail = findViewById(R.id.loginEmail);
        loginPassword = findViewById(R.id.loginPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnForgot = findViewById(R.id.btnForgot);

        btnLogin.setOnClickListener(v -> doLogin());

        btnForgot.setOnClickListener(v -> {
            String email = loginEmail.getText().toString().trim();
            if (TextUtils.isEmpty(email)) {
                Toast.makeText(this, "Enter email to reset", Toast.LENGTH_SHORT).show();
                return;
            }
            FirebaseUtils.getAuth()
                    .sendPasswordResetEmail(email);                  // reset email via Firebase Auth [web:7]
            Toast.makeText(this, "Reset email sent", Toast.LENGTH_SHORT).show();
        });
    }

    private void doLogin() {
        String email = loginEmail.getText().toString().trim();
        String password = loginPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseAuth auth = FirebaseUtils.getAuth();
        auth.signInWithEmailAndPassword(email, password)             // sign in with email/password [web:7]
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        startActivity(new Intent(this, HomeActivity.class));
                        finish();
                    } else {
                        Toast.makeText(this,
                                "Login failed: " + task.getException().getMessage(),
                                Toast.LENGTH_LONG).show();
                    }
                });
    }
}
