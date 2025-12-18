package com.example.tp5;

import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.Window;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;

public class FavoritesActivity extends AppCompatActivity {

    RecyclerView recyclerFavorites;
    CompanyAdapter adapter;
    CompanyDatabase companyDb;
    FavoriteDatabase favoriteDb;
    ArrayList<Company> favoriteCompanies;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_favorites);

        // Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        getSupportActionBar().setDisplayShowTitleEnabled(false); // désactiver le titre auto

        // Couleur status bar
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.setStatusBarColor(Color.parseColor("#FACAB9"));
        }

        // Recycler
        recyclerFavorites = findViewById(R.id.recyclerFavorites);
        recyclerFavorites.setLayoutManager(new LinearLayoutManager(this));

        companyDb = new CompanyDatabase(this);
        favoriteDb = new FavoriteDatabase(this);

        loadFavorites();
    }

    private void loadFavorites() {
        ArrayList<Integer> favIds = favoriteDb.getAllFavorites();
        favoriteCompanies = new ArrayList<>();

        for (int id : favIds) {
            Company c = companyDb.getCompanyById(id);
            if (c != null) favoriteCompanies.add(c);
        }

        if (favoriteCompanies.isEmpty()) {
            Toast.makeText(this, "Aucune société favorite", Toast.LENGTH_SHORT).show();
        }

        adapter = new CompanyAdapter(this, favoriteCompanies, "Client");
        recyclerFavorites.setAdapter(adapter);
    }
}
