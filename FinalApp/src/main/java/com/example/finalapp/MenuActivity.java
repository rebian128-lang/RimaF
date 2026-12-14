package com.example.finalapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MenuActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_menu);

        SessionManager session = new SessionManager(this);
        ((TextView) findViewById(R.id.tvWelcome)).setText("Welcome, " + session.getName());
        ((TextView) findViewById(R.id.tvNim)).setText("NIM: " + session.getNim());

        ((Button) findViewById(R.id.btnSelectSubject)).setOnClickListener(v ->
                startActivity(new Intent(this, SelectSubjectActivity.class)));

        ((Button) findViewById(R.id.btnSummary)).setOnClickListener(v ->
                startActivity(new Intent(this, SummaryActivity.class)));

        ((Button) findViewById(R.id.btnLogout)).setOnClickListener(v -> {
            session.logout();
            Intent i = new Intent(this, LoginActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }
}