package com.example.finalapp;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        DatabaseHelper db = new DatabaseHelper(this);
        EditText etNim = findViewById(R.id.etNim);
        EditText etName = findViewById(R.id.etName);
        EditText etPassword = findViewById(R.id.etPassword);
        EditText etConfirm = findViewById(R.id.etConfirm);
        Button btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String nim = etNim.getText().toString().trim();
            String name = etName.getText().toString().trim();
            String pass = etPassword.getText().toString();
            String confirm = etConfirm.getText().toString();

            if (nim.isEmpty() || name.isEmpty() || pass.isEmpty()) {
                toast("Please fill in all fields");
            } else if (pass.length() < 6) {
                toast("Password must be at least 6 characters");
            } else if (!pass.equals(confirm)) {
                toast("Passwords do not match");
            } else if (db.registerStudent(nim, name, pass)) {
                toast("Registration successful. Please log in.");
                finish(); // back to Login
            } else {
                toast("This student ID is already registered");
            }
        });
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}