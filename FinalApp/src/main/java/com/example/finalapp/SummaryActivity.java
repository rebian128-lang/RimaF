package com.example.finalapp;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;


import java.util.ArrayList;
import java.util.List;

public class SummaryActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_summary);

        DatabaseHelper db = new DatabaseHelper(this);
        SessionManager session = new SessionManager(this);
        long studentId = session.getStudentId();

        ((TextView) findViewById(R.id.tvStudent))
                .setText(session.getName() + " (" + session.getNim() + ")");

        List<Subject> enrolled = db.getEnrolledSubjects(studentId);
        List<String> labels = new ArrayList<>();
        for (Subject s : enrolled) labels.add(s.label());

        ListView lv = findViewById(R.id.lvEnrolled);
        lv.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, labels));

        findViewById(R.id.tvEmpty).setVisibility(enrolled.isEmpty() ? View.VISIBLE : View.GONE);

        ((TextView) findViewById(R.id.tvTotal))
                .setText("Total credits: " + db.getTotalCredits(studentId));
    }
}