package com.example.tp5;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

public class UserDatabase extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "users.db";
    private static final String TABLE_NAME = "users";

    public UserDatabase(Context context) {
        super(context, DATABASE_NAME, null, 2); // version 2 pour ajouter role
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME +
                "(id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "firstName TEXT," +
                "secondName TEXT," +
                "email TEXT UNIQUE," +
                "age INTEGER," +
                "gender TEXT," +
                "phone TEXT," +
                "password TEXT," +
                "role TEXT)"); // 🔥 ajout role
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public boolean insertUser(String firstName, String secondName, String email,
                              int age, String gender, String phone, String password, String role) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        String hashedPassword = hashPassword(password);
        Log.d("HASH_TEST", "Mot de passe haché (inscription) : " + hashedPassword);

        cv.put("firstName", firstName);
        cv.put("secondName", secondName);
        cv.put("email", email);
        cv.put("age", age);
        cv.put("gender", gender);
        cv.put("phone", phone);
        cv.put("password", hashedPassword);
        cv.put("role", role); // 🔥 insérer rôle

        long res = db.insert(TABLE_NAME, null, cv);
        return res != -1;
    }

    public boolean login(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String hashedPassword = hashPassword(password);

        Log.d("HASH_TEST", "Mot de passe haché (login) : " + hashedPassword);

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_NAME + " WHERE email=? AND password=?",
                new String[]{email, hashedPassword}
        );

        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public String getRole(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT role FROM users WHERE email=?", new String[]{email});

        if (cursor.moveToFirst()) {
            String role = cursor.getString(0);
            cursor.close();
            return role;
        }

        cursor.close();
        return null;
    }

    public static String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(password.getBytes());
            StringBuilder hexString = new StringBuilder();
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            e.printStackTrace();
            return null;
        }
    }
}
