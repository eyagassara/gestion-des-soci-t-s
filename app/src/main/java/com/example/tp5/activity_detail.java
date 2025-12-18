package com.example.tp5;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tp5.utils.LocaleHelper;

import java.io.File;

public class activity_detail extends AppCompatActivity {

    private ImageView imageCompany, iconWebsite, iconCall, iconEmail, iconLocation, iconCalendar;
    private TextView textCompanyName, textPhone, textEmail, textWebsite;
    private String location; // Adresse pour Maps

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // ⚡ Appliquer la langue choisie avant setContentView
        LocaleHelper.setLocale(this, LocaleHelper.getLanguage(this));

        setContentView(R.layout.activity_detail);

        // === BINDING ===
        imageCompany = findViewById(R.id.imageCompany);
        textCompanyName = findViewById(R.id.textCompanyName);
        textPhone = findViewById(R.id.textPhone);
        textEmail = findViewById(R.id.textEmail);
        textWebsite = findViewById(R.id.textWebsite);

        iconWebsite = findViewById(R.id.iconWebsite);
        iconCall = findViewById(R.id.iconCall);
        iconEmail = findViewById(R.id.iconEmail);
        iconLocation = findViewById(R.id.iconLocation);
        iconCalendar = findViewById(R.id.iconCalendar);

        // === RÉCEPTION DES DONNÉES ===
        // === RÉCEPTION DES DONNÉES ===
        // === RÉCEPTION DES DONNÉES ===
        Intent intent = getIntent();
        String name = intent.getStringExtra("name");
        String imagePath = intent.getStringExtra("imagePath");
        String website = intent.getStringExtra("website");
        String phone = intent.getStringExtra("phone");
        String email = intent.getStringExtra("email");
        location = intent.getStringExtra("location");

        // === AFFICHAGE AVEC TRADUCTION ===
        textCompanyName.setText(name);
        textPhone.setText(getString(R.string.phone) + " " + phone);
        textEmail.setText(getString(R.string.email) + " " + email);
        textWebsite.setText(getString(R.string.website) + " " + website);

        if (imagePath != null && !imagePath.isEmpty()) {
            File imgFile = new File(imagePath);
            if (imgFile.exists()) {
                imageCompany.setImageURI(Uri.fromFile(imgFile));
            }
        }

        // === ACTIONS ===
        iconWebsite.setOnClickListener(v -> {
            if (website != null && !website.isEmpty()) {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(website)));
            }
        });

        iconCall.setOnClickListener(v ->
                startActivity(new Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + phone)))
        );

        iconEmail.setOnClickListener(v -> {
            Intent emailIntent = new Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:" + email));
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.contact_with) + " " + name);
            startActivity(emailIntent);
        });

        iconLocation.setOnClickListener(v -> {
            if (location != null && !location.isEmpty()) {
                Uri gmmIntentUri = Uri.parse("geo:0,0?q=" + Uri.encode(location));
                Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
                mapIntent.setPackage("com.google.android.apps.maps");
                startActivity(mapIntent);
            }
        });

        iconCalendar.setOnClickListener(v -> {
            Intent calendarIntent = new Intent(Intent.ACTION_INSERT);
            calendarIntent.setData(Uri.parse("content://com.android.calendar/events"));
            calendarIntent.putExtra("title", getString(R.string.appointment_with) + " " + name);
            calendarIntent.putExtra("description", getString(R.string.plan_appointment));
            startActivity(calendarIntent);
        });
    }
}
