package com.example.tp5;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

public class MainActivity extends AppCompatActivity {

    TextInputEditText firstName, secondName, email, password, age, phone;
    RadioGroup genderGroup, roleGroup;
    RadioButton selectedGender, selectedRole;
    MaterialButton submitButton;

    UserDatabase db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = new UserDatabase(this);

        firstName = findViewById(R.id.firstName);
        secondName = findViewById(R.id.secondName);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        age = findViewById(R.id.age);
        phone = findViewById(R.id.phoneNumber);

        genderGroup = findViewById(R.id.genderGroup);
        roleGroup = findViewById(R.id.roleGroup);

        submitButton = findViewById(R.id.submitButton);

        submitButton.setOnClickListener(v -> saveUser());
    }

    private void saveUser() {

        String fName = firstName.getText().toString().trim();
        String sName = secondName.getText().toString().trim();
        String mail = email.getText().toString().trim();
        String pass = password.getText().toString().trim();
        String ageStr = age.getText().toString().trim();
        String phoneStr = phone.getText().toString().trim();

        if (fName.isEmpty() || sName.isEmpty() || mail.isEmpty() || pass.isEmpty()
                || ageStr.isEmpty() || phoneStr.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }

        if (genderGroup.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Choisissez votre genre", Toast.LENGTH_SHORT).show();
            return;
        }

        if (roleGroup.getCheckedRadioButtonId() == -1) {
            Toast.makeText(this, "Choisissez votre rôle", Toast.LENGTH_SHORT).show();
            return;
        }

        selectedGender = findViewById(genderGroup.getCheckedRadioButtonId());
        String gender = selectedGender.getText().toString();

        selectedRole = findViewById(roleGroup.getCheckedRadioButtonId());
        String role = selectedRole.getText().toString();

        int ageValue = Integer.parseInt(ageStr);

        boolean inserted = db.insertUser(
                fName,
                sName,
                mail,
                ageValue,
                gender,
                phoneStr,
                pass,
                role
        );

        if (inserted) {
            Toast.makeText(this, "Inscription réussie !", Toast.LENGTH_LONG).show();

            // 🔥 Redirection vers LoginActivity
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Erreur : Email déjà utilisé", Toast.LENGTH_LONG).show();
        }
    }
}
