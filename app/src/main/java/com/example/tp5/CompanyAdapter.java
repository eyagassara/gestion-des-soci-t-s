package com.example.tp5;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.File;
import java.util.ArrayList;
import java.util.Locale;

public class CompanyAdapter extends RecyclerView.Adapter<CompanyAdapter.CompanyViewHolder> {

    private Context context;
    private ArrayList<Company> companies;
    private ArrayList<Company> fullList;
    private FavoriteDatabase favoriteDb;
    private CompanyDatabase db;

    private ImageButton currentlyVisibleShareButton = null;
    private String userRole;

    public CompanyAdapter(Context context, ArrayList<Company> companies, String role) {
        this.context = context;
        this.companies = companies;
        this.fullList = new ArrayList<>(companies); // pour le filtrage
        this.userRole = role;
        db = new CompanyDatabase(context);
        favoriteDb = new FavoriteDatabase(context);
    }

    @NonNull
    @Override
    public CompanyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.activity_company_adapter, parent, false);
        return new CompanyViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CompanyViewHolder holder, int position) {
        Company company = companies.get(position);

        holder.tvName.setText(company.getName());
        holder.tvLocation.setText(company.getLocation());

        // Image
        if (company.getImageUri() != null && !company.getImageUri().isEmpty()) {
            File imgFile = new File(company.getImageUri());
            if (imgFile.exists()) {
                holder.imageView.setImageURI(Uri.fromFile(imgFile));
            } else {
                holder.imageView.setImageResource(R.drawable.default_company_image);
            }
        } else holder.imageView.setImageResource(R.drawable.default_company_image);

        // Favoris / Share
        holder.btnShare.setVisibility(View.GONE);

        // Click pour ouvrir détail
        holder.itemView.setOnClickListener(v -> {
            hideShareButton();

            Intent intent = new Intent(context, activity_detail.class);
            intent.putExtra("name", company.getName());
            intent.putExtra("imagePath", company.getImageUri());
            intent.putExtra("website", company.getWebsite());
            intent.putExtra("phone", company.getPhone());
            intent.putExtra("email", company.getEmail());
            intent.putExtra("location", company.getLocation());

            context.startActivity(intent);
        });

        // Gestion des favoris
        if (userRole.equals("Client")) {
            holder.btnEdit.setVisibility(View.GONE);
            holder.btnDelete.setVisibility(View.GONE);

            holder.btnFavorite.setVisibility(View.VISIBLE);
            boolean isFav = favoriteDb.isFavorite(company.getId());
            holder.btnFavorite.setImageResource(isFav ? R.drawable.ic_favorite_filled : R.drawable.ic_favorite_border);

            holder.btnFavorite.setOnClickListener(v -> {
                if (favoriteDb.isFavorite(company.getId())) {
                    favoriteDb.removeFavorite(company.getId());
                    holder.btnFavorite.setImageResource(R.drawable.ic_favorite_border);
                } else {
                    favoriteDb.addFavorite(company.getId());
                    holder.btnFavorite.setImageResource(R.drawable.ic_favorite_filled);
                }
            });

            // Long click = afficher bouton share
            holder.itemView.setOnLongClickListener(v -> {
                hideShareButton();
                holder.btnShare.setVisibility(View.VISIBLE);
                currentlyVisibleShareButton = holder.btnShare;
                return true;
            });

            holder.btnShare.setOnClickListener(v -> {
                hideShareButton();

                String shareText = "📌 Société : " + company.getName() +
                        "\n🌐 Site web : " + company.getWebsite() +
                        "\n📧 Email : " + company.getEmail() +
                        "\n📞 Téléphone : " + company.getPhone() +
                        "\n📍 Localisation : " + company.getLocation();

                Intent sendIntent = new Intent(Intent.ACTION_SEND);
                sendIntent.putExtra(Intent.EXTRA_TEXT, shareText);
                sendIntent.setType("text/plain");
                context.startActivity(Intent.createChooser(sendIntent, "Partager avec"));
            });

        } else {
            holder.btnFavorite.setVisibility(View.GONE);
            holder.btnShare.setVisibility(View.GONE);
        }

        // Edit / Delete
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, UpdateCompanyActivity.class);
            intent.putExtra("id", company.getId());
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            db.deleteCompany(company.getId());
            companies.remove(position);
            notifyItemRemoved(position);
        });

        // Scrolling cache share
        holder.itemView.setOnTouchListener((v, event) -> {
            if (event.getAction() == MotionEvent.ACTION_MOVE || event.getAction() == MotionEvent.ACTION_DOWN) {
                hideShareButton();
            }
            return false;
        });
    }

    private void hideShareButton() {
        if (currentlyVisibleShareButton != null) {
            currentlyVisibleShareButton.setVisibility(View.GONE);
            currentlyVisibleShareButton = null;
        }
    }

    @Override
    public int getItemCount() {
        return companies.size();
    }

    // ✅ Méthode pour filtrer la liste par SearchView
    public void filter(String query) {
        query = query.toLowerCase(Locale.ROOT);
        companies.clear();

        if (query.isEmpty()) {
            companies.addAll(fullList);
        } else {
            for (Company c : fullList) {
                if (c.getName().toLowerCase().contains(query) ||
                        c.getLocation().toLowerCase().contains(query)) {
                    companies.add(c);
                }
            }
        }
        notifyDataSetChanged();
    }

    static class CompanyViewHolder extends RecyclerView.ViewHolder {

        ImageView imageView;
        TextView tvName, tvLocation;
        ImageButton btnEdit, btnDelete, btnFavorite, btnShare;

        public CompanyViewHolder(@NonNull View itemView) {
            super(itemView);
            imageView = itemView.findViewById(R.id.companyImage);
            tvName = itemView.findViewById(R.id.companyName);
            tvLocation = itemView.findViewById(R.id.companyLocation);
            btnEdit = itemView.findViewById(R.id.btnEdit);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnFavorite = itemView.findViewById(R.id.btnFavorite);
            btnShare = itemView.findViewById(R.id.btnShare);
        }
    }
}
