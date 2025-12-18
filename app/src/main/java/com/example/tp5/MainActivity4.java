package com.example.tp5;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.appcompat.widget.Toolbar;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tp5.utils.LocaleHelper;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.navigation.NavigationView;

import java.util.ArrayList;

public class MainActivity4 extends AppCompatActivity {

    RecyclerView recyclerCompanies;
    CompanyAdapter adapter;
    CompanyDatabase db;
    ArrayList<Company> companies;
    FloatingActionButton btnAdd;
    SearchView searchBar;

    String userRole = "Client"; // valeur par défaut

    TextView toolbarTitle, toolbarSubtitle;
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    ActionBarDrawerToggle toggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Appliquer la langue avant setContentView
        LocaleHelper.setLocale(this, LocaleHelper.getLanguage(this));

        setContentView(R.layout.activity_main4);

        // Récupération du rôle
        userRole = getIntent().getStringExtra("role");
        if (userRole == null) userRole = "Client";

        // Toolbar + Drawer
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayShowTitleEnabled(false);

        toolbarTitle = toolbar.findViewById(R.id.toolbarTitle);
        toolbarSubtitle = toolbar.findViewById(R.id.toolbarSubtitle);
        toolbarTitle.setText(getString(R.string.app_name));
        toolbarSubtitle.setText(getString(R.string.discover_company));

        // Logo dans la Toolbar
        ImageView toolbarLogo = toolbar.findViewById(R.id.toolbarLogo);
        toolbarLogo.setOnClickListener(v -> {
            // Optionnel : action si on clique sur le logo
        });

        // Drawer toggle (hamburger)

        ImageView hamburger = toolbar.findViewById(R.id.toolbarHamburger);
         navigationView = findViewById(R.id.navigationView);
        hamburger.setOnClickListener(v -> {
            if (drawerLayout.isDrawerOpen(Gravity.START)) {
                drawerLayout.closeDrawer(Gravity.START);
            } else {
                drawerLayout.openDrawer(Gravity.START);
            }
        });
// Masquer Favoris si Admin
        Menu drawerMenu = navigationView.getMenu();
        if ("Admin".equals(userRole)) {
            MenuItem favItem = drawerMenu.findItem(R.id.nav_favorites);
            if (favItem != null) {
                favItem.setVisible(false);
            }
        }

        // Navigation Drawer click
        navigationView.setNavigationItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_favorites) {
                startActivity(new Intent(this, FavoritesActivity.class));
            } else if (id == R.id.nav_language) {
                showLanguageDialog();
            } else if (id == R.id.nav_logout) {
                startActivity(new Intent(this, LoginActivity.class));
                finish();
            }
            drawerLayout.closeDrawers();
            return true;
        });

        // Recherche
        searchBar = findViewById(R.id.searchBar);
        searchBar.setIconifiedByDefault(false);
        searchBar.setQueryHint(getString(R.string.search_hint));
        searchBar.clearFocus();
        searchBar.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                if (adapter != null) adapter.filter(query);
                return false;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (adapter != null) adapter.filter(newText);
                return false;
            }
        });

        btnAdd = findViewById(R.id.btnAddSociete);
        recyclerCompanies = findViewById(R.id.recyclerCompanies);
        recyclerCompanies.setLayoutManager(new LinearLayoutManager(this));

        if (userRole.equals("Client")) btnAdd.setVisibility(FloatingActionButton.GONE);

        btnAdd.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity4.this, AddCompanyActivity.class));
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCompanies();
    }

    private void loadCompanies() {
        db = new CompanyDatabase(this);
        companies = db.getAllCompanies();
        if (companies == null) companies = new ArrayList<>();
        adapter = new CompanyAdapter(this, companies, userRole);
        recyclerCompanies.setAdapter(adapter);
    }

    private void showLanguageDialog() {
        String[] languages = {"Français", "English", "Arabe"};
        new AlertDialog.Builder(this)
                .setTitle(R.string.choose_language)
                .setItems(languages, (dialog, which) -> {
                    if (which == 0) LocaleHelper.setLocale(this, "fr");
                    else if (which == 1) LocaleHelper.setLocale(this, "en");
                    else LocaleHelper.setLocale(this, "ar");
                    recreate();
                }).show();
    }

    // Détails
    public void openDetailActivity(String name, String imagePath,
                                   String website, String phone,
                                   String email, String location) {
        Intent intent = new Intent(this, activity_detail.class);
        intent.putExtra("name", name);
        intent.putExtra("imagePath", imagePath);
        intent.putExtra("website", website);
        intent.putExtra("phone", phone);
        intent.putExtra("email", email);
        intent.putExtra("location", location);
        startActivity(intent);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        // Gérer le logo et logout
        if (id == R.id.action_logo || id == R.id.nav_logout) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return true;
        } else if (id == R.id.action_favorites) {
            startActivity(new Intent(this, FavoritesActivity.class));
            return true;
        }

        return super.onOptionsItemSelected(item);
    }

}
