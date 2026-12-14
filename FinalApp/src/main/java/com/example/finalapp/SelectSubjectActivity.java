package com.example.finalapp;

import android.content.Intent;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;


import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class SelectSubjectActivity extends AppCompatActivity {

    private static final int MAX_CREDITS = 24;

    private ListView lvSubjects;
    private TextView tvSelectedCredits;
    private List<Subject> subjects;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_select_subject);

        DatabaseHelper db = new DatabaseHelper(this);
        long studentId = new SessionManager(this).getStudentId();

        lvSubjects = findViewById(R.id.lvSubjects);
        tvSelectedCredits = findViewById(R.id.tvSelectedCredits);
        Button btnSave = findViewById(R.id.btnSave);

        subjects = db.getAllSubjects();
        List<String> labels = new ArrayList<>();
        for (Subject s : subjects) labels.add(s.label());

        lvSubjects.setChoiceMode(ListView.CHOICE_MODE_MULTIPLE);
        lvSubjects.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_multiple_choice, labels));

        // Pre-check subjects the student is already enrolled in
        Set<Long> enrolled = db.getEnrolledSubjectIds(studentId);
        for (int i = 0; i < subjects.size(); i++) {
            if (enrolled.contains(subjects.get(i).getId())) {
                lvSubjects.setItemChecked(i, true);
            }
        }
        updateCredits();

        lvSubjects.setOnItemClickListener((parent, view, pos, id) -> updateCredits());

        btnSave.setOnClickListener(v -> {
            List<Long> ids = new ArrayList<>();
            SparseBooleanArray checked = lvSubjects.getCheckedItemPositions();
            for (int i = 0; i < subjects.size(); i++) {
                if (checked.get(i)) ids.add(subjects.get(i).getId());
            }

            if (ids.isEmpty()) {
                toast("Select at least one subject");
            } else if (selectedCredits() > MAX_CREDITS) {
                toast("Maximum is " + MAX_CREDITS + " credits");
            } else {
                db.saveEnrollment(studentId, ids);
                toast("Enrollment saved");
                startActivity(new Intent(this, SummaryActivity.class));
                finish();
            }
        });
    }

    private int selectedCredits() {
        int total = 0;
        SparseBooleanArray checked = lvSubjects.getCheckedItemPositions();
        for (int i = 0; i < subjects.size(); i++) {
            if (checked.get(i)) total += subjects.get(i).getCredits();
        }
        return total;
    }

    private void updateCredits() {
        tvSelectedCredits.setText("Selected: " + selectedCredits()
                + " / " + MAX_CREDITS + " credits");
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}