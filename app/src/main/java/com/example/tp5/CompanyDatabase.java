package com.example.tp5;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class CompanyDatabase extends SQLiteOpenHelper {

    private static final String DB_NAME = "companies.db";
    private static final int DB_VERSION = 2;

    public CompanyDatabase(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(
                "CREATE TABLE company (" +
                        "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "name TEXT, " +
                        "website TEXT, " +
                        "phone TEXT, " +
                        "email TEXT, " +
                        "location TEXT, " +
                        "imageUri TEXT" +
                        ")"
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS company");
        onCreate(db);
    }

    public Company getCompanyById(int id) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM company WHERE id=?", new String[]{String.valueOf(id)});

        if (cursor != null && cursor.moveToFirst()) {
            int companyId = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
            String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
            String website = cursor.getString(cursor.getColumnIndexOrThrow("website"));
            String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
            String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
            String location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
            String imageUri = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"));

            cursor.close();
            db.close();

            return new Company(companyId, name, website, phone, email, location, imageUri);
        }

        if (cursor != null) cursor.close();
        db.close();
        return null; // si aucun résultat
    }


    public long addCompanyWithImageUri(String name, String website, String phone,
                                       String email, String location, String imageUri) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("website", website);
        cv.put("phone", phone);
        cv.put("email", email);
        cv.put("location", location);
        cv.put("imageUri", imageUri);
        return db.insert("company", null, cv);
    }

    public void deleteCompany(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete("company", "id=?", new String[]{String.valueOf(id)});
        db.close();
    }

    public int updateCompany(int id, String name, String website, String phone,
                             String email, String location, String imageUri) {

        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("name", name);
        cv.put("website", website);
        cv.put("phone", phone);
        cv.put("email", email);
        cv.put("location", location);
        cv.put("imageUri", imageUri);

        return db.update("company", cv, "id=?", new String[]{String.valueOf(id)});
    }



    public ArrayList<Company> getAllCompanies() {
        ArrayList<Company> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM company", null);

        if (cursor.moveToFirst()) {
            do {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                String website = cursor.getString(cursor.getColumnIndexOrThrow("website"));
                String phone = cursor.getString(cursor.getColumnIndexOrThrow("phone"));
                String email = cursor.getString(cursor.getColumnIndexOrThrow("email"));
                String location = cursor.getString(cursor.getColumnIndexOrThrow("location"));
                String imageUri = cursor.getString(cursor.getColumnIndexOrThrow("imageUri"));
                list.add(new Company(id, name, website, phone, email, location, imageUri));
            } while (cursor.moveToNext());
        }
        cursor.close();
        db.close();
        return list;
    }
}
