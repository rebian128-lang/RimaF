package com.example.finalapp;

import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Base64;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "enrollment.db";
    private static final int DB_VERSION = 1;

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE students ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "nim TEXT NOT NULL UNIQUE,"
                + "name TEXT NOT NULL,"
                + "salt TEXT NOT NULL,"
                + "password_hash TEXT NOT NULL)");

        db.execSQL("CREATE TABLE subjects ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "code TEXT NOT NULL UNIQUE,"
                + "name TEXT NOT NULL,"
                + "credits INTEGER NOT NULL)");

        db.execSQL("CREATE TABLE enrollments ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "student_id INTEGER NOT NULL,"
                + "subject_id INTEGER NOT NULL,"
                + "UNIQUE(student_id, subject_id),"
                + "FOREIGN KEY(student_id) REFERENCES students(id) ON DELETE CASCADE,"
                + "FOREIGN KEY(subject_id) REFERENCES subjects(id) ON DELETE CASCADE)");

        seedSubjects(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS enrollments");
        db.execSQL("DROP TABLE IF EXISTS subjects");
        db.execSQL("DROP TABLE IF EXISTS students");
        onCreate(db);
    }

    private void seedSubjects(SQLiteDatabase db) {
        Object[][] data = {
                {"IT101", "Programming Fundamentals", 3},
                {"IT102", "Data Structures", 3},
                {"IT103", "Database Systems", 3},
                {"IT104", "Computer Networks", 3},
                {"IT105", "Operating Systems", 3},
                {"IT106", "Mobile Application Development", 3},
                {"MA101", "Discrete Mathematics", 2},
                {"EN101", "English for IT", 2}
        };
        for (Object[] row : data) {
            ContentValues cv = new ContentValues();
            cv.put("code", (String) row[0]);
            cv.put("name", (String) row[1]);
            cv.put("credits", (Integer) row[2]);
            db.insert("subjects", null, cv);
        }
    }

    // ---------- Password helpers ----------

    private static String newSalt() {
        byte[] bytes = new byte[16];
        new SecureRandom().nextBytes(bytes);
        return Base64.encodeToString(bytes, Base64.NO_WRAP);
    }

    private static String hash(String password, String salt) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] out = md.digest((salt + password).getBytes(StandardCharsets.UTF_8));
            return Base64.encodeToString(out, Base64.NO_WRAP);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    // ---------- Student ----------

    /** @return true if registered, false if the NIM already exists. */
    public boolean registerStudent(String nim, String name, String password) {
        SQLiteDatabase db = getWritableDatabase();
        String salt = newSalt();
        ContentValues cv = new ContentValues();
        cv.put("nim", nim);
        cv.put("name", name);
        cv.put("salt", salt);
        cv.put("password_hash", hash(password, salt));
        return db.insert("students", null, cv) != -1; // -1 on UNIQUE violation
    }

    /** @return the Student if credentials are valid, otherwise null. */
    public Student login(String nim, String password) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT id, name, salt, password_hash FROM students WHERE nim = ?",
                new String[]{nim})) {
            if (c.moveToFirst()) {
                String salt = c.getString(2);
                String stored = c.getString(3);
                if (stored.equals(hash(password, salt))) {
                    return new Student(c.getLong(0), nim, c.getString(1));
                }
            }
        }
        return null;
    }

    // ---------- Subjects & enrollment ----------

    public List<Subject> getAllSubjects() {
        List<Subject> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT id, code, name, credits FROM subjects ORDER BY code", null)) {
            while (c.moveToNext()) {
                list.add(new Subject(c.getLong(0), c.getString(1),
                        c.getString(2), c.getInt(3)));
            }
        }
        return list;
    }

    public Set<Long> getEnrolledSubjectIds(long studentId) {
        Set<Long> ids = new HashSet<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT subject_id FROM enrollments WHERE student_id = ?",
                new String[]{String.valueOf(studentId)})) {
            while (c.moveToNext()) ids.add(c.getLong(0));
        }
        return ids;
    }

    /** Replaces the student's enrollment with the given subjects, atomically. */
    public void saveEnrollment(long studentId, List<Long> subjectIds) {
        SQLiteDatabase db = getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("enrollments", "student_id = ?",
                    new String[]{String.valueOf(studentId)});
            for (long subjectId : subjectIds) {
                ContentValues cv = new ContentValues();
                cv.put("student_id", studentId);
                cv.put("subject_id", subjectId);
                db.insert("enrollments", null, cv);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    public List<Subject> getEnrolledSubjects(long studentId) {
        List<Subject> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT s.id, s.code, s.name, s.credits FROM enrollments e "
                        + "JOIN subjects s ON s.id = e.subject_id "
                        + "WHERE e.student_id = ? ORDER BY s.code",
                new String[]{String.valueOf(studentId)})) {
            while (c.moveToNext()) {
                list.add(new Subject(c.getLong(0), c.getString(1),
                        c.getString(2), c.getInt(3)));
            }
        }
        return list;
    }

    public int getTotalCredits(long studentId) {
        SQLiteDatabase db = getReadableDatabase();
        try (Cursor c = db.rawQuery(
                "SELECT COALESCE(SUM(s.credits), 0) FROM enrollments e "
                        + "JOIN subjects s ON s.id = e.subject_id WHERE e.student_id = ?",
                new String[]{String.valueOf(studentId)})) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }
}

class Student {
    private final long id;
    private final String nim;
    private final String name;

    public Student(long id, String nim, String name) {
        this.id = id;
        this.nim = nim;
        this.name = name;
    }

    public long getId() { return id; }
    public String getNim() { return nim; }
    public String getName() { return name; }
}

class Subject {
    private final long id;
    private final String code;
    private final String name;
    private final int credits;

    public Subject(long id, String code, String name, int credits) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.credits = credits;
    }

    public long getId() { return id; }
    public String getCode() { return code; }
    public String getName() { return name; }
    public int getCredits() { return credits; }

    public String label() {
        return code + " - " + name + " (" + credits + " credits)";
    }
}

class SessionManager {
    private static final String PREF = "session";
    private final SharedPreferences prefs;

    public SessionManager(Context context) {
        prefs = context.getSharedPreferences(PREF, Context.MODE_PRIVATE);
    }

    public void save(Student s) {
        prefs.edit()
                .putLong("id", s.getId())
                .putString("nim", s.getNim())
                .putString("name", s.getName())
                .apply();
    }

    public boolean isLoggedIn() { return prefs.getLong("id", -1) != -1; }
    public long getStudentId() { return prefs.getLong("id", -1); }
    public String getName() { return prefs.getString("name", ""); }
    public String getNim() { return prefs.getString("nim", ""); }
    public void logout() { prefs.edit().clear().apply(); }
}
