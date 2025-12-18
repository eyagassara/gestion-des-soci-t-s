package com.example.tp5;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity2 extends AppCompatActivity {

    TextView userInfo;
    ImageView successIcon;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main2);

        // 🔹 Récupération des vues du layout
        userInfo = findViewById(R.id.userInfo);
        successIcon = findViewById(R.id.successIcon);

        // 🔹 Récupération des données envoyées par MainActivity
        String firstName = getIntent().getStringExtra("firstName");
        String secondName = getIntent().getStringExtra("secondName");
        String email = getIntent().getStringExtra("email");
        int age = getIntent().getIntExtra("age", 0);
        String gender = getIntent().getStringExtra("gender");

        // 🔹 Construction du message à afficher
        String info =
                "✅ Informations utilisateur :\n\n" +
                        "👤 Nom complet : " + firstName + " " + secondName + "\n" +
                        "📧 Email : " + email + "\n" +
                        "🎂 Âge : " + age + " ans\n" +
                        "⚧ Genre : " + gender;

        // 🔹 Affichage du texte
        userInfo.setText(info);
    }
}
