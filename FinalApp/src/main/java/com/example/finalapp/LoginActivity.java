package com.example.finalapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;


public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        SessionManager session = new SessionManager(this);
        if (session.isLoggedIn()) { // skip login if already signed in
            openMenu();
            return;
        }

        setContentView(R.layout.activity_login);
        DatabaseHelper db = new DatabaseHelper(this);
        EditText etNim = findViewById(R.id.etNim);
        EditText etPassword = findViewById(R.id.etPassword);
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnGoRegister = findViewById(R.id.btnGoRegister);

        btnLogin.setOnClickListener(v -> {
            String nim = etNim.getText().toString().trim();
            String pass = etPassword.getText().toString();

            if (nim.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Enter student ID and password",
                        Toast.LENGTH_SHORT).show();
                return;
            }
            Student student = db.login(nim, pass);
            if (student != null) {
                session.save(student);
                openMenu();
            } else {
                Toast.makeText(this, "Invalid student ID or password",
                        Toast.LENGTH_SHORT).show();
            }
        });

        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void openMenu() {
        startActivity(new Intent(this, MenuActivity.class));
        finish();
    }
}