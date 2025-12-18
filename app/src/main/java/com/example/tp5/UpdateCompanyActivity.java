package com.example.tp5;

import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.*;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;

public class UpdateCompanyActivity extends AppCompatActivity {

    EditText etName, etWebsite, etPhone, etEmail, etLocation;
    Button btnUpdate;
    ImageView companyImage;
    Uri selectedImageUri = null;
    ActivityResultLauncher<String> pickImg;
    CompanyDatabase db;
    Company oldCompany;
    int companyId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_company);

        db = new CompanyDatabase(this);

        companyId = getIntent().getIntExtra("id", -1);
        oldCompany = db.getCompanyById(companyId);

        etName = findViewById(R.id.etName);
        etWebsite = findViewById(R.id.etWebsite);
        etPhone = findViewById(R.id.etPhone);
        etEmail = findViewById(R.id.etEmail);
        etLocation = findViewById(R.id.etLocation);
        btnUpdate = findViewById(R.id.btnSave);
        companyImage = findViewById(R.id.companyImage);

        btnUpdate.setText("Modifier");

        etName.setText(oldCompany.getName());
        etWebsite.setText(oldCompany.getWebsite());
        etPhone.setText(oldCompany.getPhone());
        etEmail.setText(oldCompany.getEmail());
        etLocation.setText(oldCompany.getLocation());

        if (oldCompany.getImageUri() != null && !oldCompany.getImageUri().isEmpty()) {
            companyImage.setImageURI(Uri.fromFile(new File(oldCompany.getImageUri())));
        }

        pickImg = registerForActivityResult(new ActivityResultContracts.GetContent(), uri -> {
            if (uri != null) {
                selectedImageUri = uri;
                companyImage.setImageURI(uri);
            }
        });

        companyImage.setOnClickListener(v -> pickImg.launch("image/*"));

        btnUpdate.setOnClickListener(v -> updateCompany());
    }

    private void updateCompany() {
        String name = etName.getText().toString();
        String website = etWebsite.getText().toString();
        String phone = etPhone.getText().toString();
        String email = etEmail.getText().toString();
        String location = etLocation.getText().toString();

        String imgPath = oldCompany.getImageUri();

        if (selectedImageUri != null) {
            try {
                Bitmap bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), selectedImageUri);
                File file = new File(getFilesDir(), System.currentTimeMillis() + ".jpg");
                FileOutputStream fos = new FileOutputStream(file);
                bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                fos.close();
                imgPath = file.getAbsolutePath();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        db.updateCompany(companyId, name, website, phone, email, location, imgPath);

        Toast.makeText(this, "Société modifiée !", Toast.LENGTH_SHORT).show();
        finish();
    }
}
