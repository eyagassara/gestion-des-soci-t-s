package com.example.tp5;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

/**
 * Activité permettant d’ajouter une société (nom, site, contacts, localisation + image)
 */
public class AddCompanyActivity extends AppCompatActivity {

    // Déclaration des vues du formulaire
    EditText etName, etWebsite, etPhone, etEmail, etLocation;
    Button btnSave;
    ImageView companyImage;
    TextView tvAddImage;
    View overlay;
    FrameLayout imageContainer;

    // URI de l'image sélectionnée par l’utilisateur
    Uri selectedImageUri = null;

    // Base de données
    CompanyDatabase db;

    // Lanceur pour récupérer une image depuis la galerie
    ActivityResultLauncher<String> pickImageLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_company);

        // Initialisation de la base de données
        db = new CompanyDatabase(this);

        // Liaison des éléments graphiques
        etName = findViewById(R.id.etName);
        etWebsite = findViewById(R.id.etWebsite);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etLocation = findViewById(R.id.etLocation);
        btnSave = findViewById(R.id.btnSave);

        companyImage = findViewById(R.id.companyImage);
        tvAddImage = findViewById(R.id.tvAddImage);
        overlay = findViewById(R.id.overlay);
        imageContainer = findViewById(R.id.imageContainer);

        // Configuration du launcher pour sélectionner une image dans la galerie
        pickImageLauncher = registerForActivityResult(
                new ActivityResultContracts.GetContent(),
                uri -> {
                    // Si l’utilisateur a choisi une image
                    if (uri != null) {
                        selectedImageUri = uri;
                        // On affiche l'image dans l'ImageView
                        companyImage.setImageURI(uri);
                        // On cache le texte et l'overlay
                        overlay.setVisibility(View.GONE);
                        tvAddImage.setVisibility(View.GONE);
                    }
                }
        );

        // Clic sur la zone d'image → choisir une image
        imageContainer.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        tvAddImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));

        // Clic sur enregistrer → méthode de sauvegarde
        btnSave.setOnClickListener(v -> saveCompany());
    }

    /**
     * Sauvegarde une nouvelle société dans la base de données
     * + enregistre l'image localement si l'utilisateur en a choisi une
     */
    private void saveCompany() {
        // Récupération des valeurs saisies
        String name = etName.getText().toString().trim();
        String website = etWebsite.getText().toString().trim();
        String phone = etPhone.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String location = etLocation.getText().toString().trim();

        // Vérifie que le nom n'est pas vide
        if (name.isEmpty()) {
            etName.setError("Nom requis");
            return;
        }

        String savedImagePath = null;

        // Si une image a été sélectionnée, on la convertit et on l'enregistre dans un fichier local
        if (selectedImageUri != null) {
            try {
                // Récupération du bitmap
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);

                // Création du fichier dans le stockage interne
                File file = new File(getFilesDir(), System.currentTimeMillis() + ".jpg");
                FileOutputStream fos = new FileOutputStream(file);

                // Compression en JPEG (90%)
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                fos.flush();
                fos.close();

                // Chemin de l'image sauvegardée
                savedImagePath = file.getAbsolutePath();

            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        // Insertion dans la base avec ou sans image
        long result = db.addCompanyWithImageUri(
                name, website, phone, email, location,
                savedImagePath != null ? savedImagePath : ""
        );

        // Retour utilisateur
        if (result > 0) {
            Toast.makeText(this, "Société ajoutée !", Toast.LENGTH_SHORT).show();
            finish(); // revient à l’écran précédent
        } else {
            Toast.makeText(this, "Erreur", Toast.LENGTH_SHORT).show();
        }
    }
}
