package com.example.inkverse;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.Toast;

import com.example.inkverse.api.ApiService;
import com.example.inkverse.api.RetrofitClient;
import com.example.inkverse.model.HomepageResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class homepage extends AppCompatActivity {

    RecyclerView topPicksRecycler, recommendedRecycler, continueReadingRecycler;

    ImageView navHome, navSearch, navLibrary, navWrite, navProfile;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_homepage);

        // Apply window insets to handle status bar padding
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, v.getPaddingBottom());
            return insets;
        });

        initViews();
        setupRecyclerViews();
        setupBottomNav();

        // Initialize API service
        apiService = RetrofitClient.getClient().create(ApiService.class);

        // Load homepage data
        loadHomepageData();
    }

    private void initViews() {
        topPicksRecycler = findViewById(R.id.topPicksRecycler);
        recommendedRecycler = findViewById(R.id.recommendedRecycler);
        continueReadingRecycler = findViewById(R.id.continueReadingRecycler);

        navHome = findViewById(R.id.navHome);
        navSearch = findViewById(R.id.navSearch);
        navLibrary = findViewById(R.id.navLibrary);
        navWrite = findViewById(R.id.navWrite);
        navProfile = findViewById(R.id.navProfile);
    }

    private void setupRecyclerViews() {
        // Set up layout managers
        topPicksRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        recommendedRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false));
        continueReadingRecycler.setLayoutManager(new LinearLayoutManager(this, LinearLayoutManager.VERTICAL, false));
    }

    private void loadHomepageData() {
        // Get user_id from shared preferences (assuming user is logged in)
        int userId = getUserId();

        Call<HomepageResponse> call = apiService.getHomepage(userId);
        call.enqueue(new Callback<HomepageResponse>() {
            @Override
            public void onResponse(Call<HomepageResponse> call, Response<HomepageResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    HomepageResponse homepageResponse = response.body();
                    if (homepageResponse.isSuccess()) {
                        updateRecyclerViews(homepageResponse.getHomepage());
                    } else {
                        Toast.makeText(homepage.this, "Failed to load homepage data", Toast.LENGTH_SHORT).show();
                        loadFallbackData();
                    }
                } else {
                    Toast.makeText(homepage.this, "Network error", Toast.LENGTH_SHORT).show();
                    loadFallbackData();
                }
            }

            @Override
            public void onFailure(Call<HomepageResponse> call, Throwable t) {
                Toast.makeText(homepage.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                loadFallbackData();
            }
        });
    }

    private int getUserId() {
        // Get user_id from SharedPreferences
        // Assuming you have a SharedPreferences with user_id stored after login
        // For now, returning 1 as default - replace with actual implementation
        return getSharedPreferences("InkVersePrefs", MODE_PRIVATE)
                .getInt("user_id", 1);
    }

    private void updateRecyclerViews(HomepageResponse.HomepageData data) {
        // Top Picks
        if (data.getTopPicks() != null && !data.getTopPicks().isEmpty()) {
            List<Bookmodel> topPicks = convertToBookModelList(data.getTopPicks(), false);
            Booksadapter topAdapter = new Booksadapter(this, (ArrayList<Bookmodel>) topPicks);
            topPicksRecycler.setAdapter(topAdapter);
        }

        // Continue Reading
        if (data.getContinueReading() != null && !data.getContinueReading().isEmpty()) {
            List<Bookmodel> continueReading = convertToBookModelList(data.getContinueReading(), true);
            ContinueReadingAdapter continueAdapter = new ContinueReadingAdapter(this, (ArrayList<Bookmodel>) continueReading);
            continueReadingRecycler.setAdapter(continueAdapter);
        }

        // Recommended (now dynamic!)
        if (data.getRecommended() != null && !data.getRecommended().isEmpty()) {
            List<Bookmodel> recommended = convertToBookModelList(data.getRecommended(), false);
            Booksadapter recAdapter = new Booksadapter(this, (ArrayList<Bookmodel>) recommended);
            recommendedRecycler.setAdapter(recAdapter);
        }
    }

    private List<Bookmodel> convertToBookModelList(List<HomepageResponse.BookItem> items, boolean includeProgress) {
        List<Bookmodel> books = new ArrayList<>();
        for (HomepageResponse.BookItem item : items) {
            int drawableRes = getDrawableForBook(item.getId());
            if (includeProgress) {
                // For continue reading, add some default progress
                int progress = (item.getId() % 2 == 0) ? 75 : 30; // Alternate between 75 and 30
                books.add(new Bookmodel(item.getId(), item.getTitle(), item.getAuthor(), drawableRes, "", "", progress));
            } else {
                books.add(new Bookmodel(item.getId(), item.getTitle(), item.getAuthor(), drawableRes, "", ""));
            }
        }
        return books;
    }

    private int getDrawableForBook(int bookId) {
        // Map book IDs to drawable resources (you'll need to add these)
        switch (bookId % 10) { // Simple mapping for demo
            case 1: return R.drawable.rec1;
            case 2: return R.drawable.rec2;
            case 3: return R.drawable.rec3;
            case 4: return R.drawable.top1;
            case 5: return R.drawable.top2;
            case 6: return R.drawable.top3;
            case 7: return R.drawable.con1;
            case 8: return R.drawable.con2;
            default: return R.drawable.rec1;
        }
    }

    private void loadFallbackData() {
        // Fallback to hardcoded data if API fails
        ArrayList<Bookmodel> topPicks = new ArrayList<>();
        topPicks.add(new Bookmodel("The Last Mystery", "John Carter", R.drawable.top1, "", ""));
        topPicks.add(new Bookmodel("Dark Whispers", "Victoria Black", R.drawable.top2, "", ""));
        topPicks.add(new Bookmodel("The Shadow", "Emma Stone", R.drawable.top3, "", ""));

        ArrayList<Bookmodel> continueReading = new ArrayList<>();
        continueReading.add(new Bookmodel("The Shadow Kingdom", "Emma Stone", R.drawable.con1, "", "", 75));
        continueReading.add(new Bookmodel("Moonlight Romance", "Sophie Turner", R.drawable.con2, "", "", 30));

        ArrayList<Bookmodel> recommended = new ArrayList<>();
        recommended.add(new Bookmodel("Moonlight Romance", "Sophie Turner", R.drawable.rec1, "", ""));
        recommended.add(new Bookmodel("Dark Whispers", "Victoria Black", R.drawable.rec2, "", ""));
        recommended.add(new Bookmodel("The Last Mystery", "John Carter", R.drawable.rec3, "", ""));

        // Set adapters
        Booksadapter topAdapter = new Booksadapter(this, topPicks);
        topPicksRecycler.setAdapter(topAdapter);

        ContinueReadingAdapter continueAdapter = new ContinueReadingAdapter(this, continueReading);
        continueReadingRecycler.setAdapter(continueAdapter);

        Booksadapter recAdapter = new Booksadapter(this, recommended);
        recommendedRecycler.setAdapter(recAdapter);
    }

    private void setupBottomNav() {
        navHome.setOnClickListener(v -> {
            // Already on the homepage, do nothing
        });

        navSearch.setOnClickListener(v -> {
            Intent intent = new Intent(this, search.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            startActivity(intent);
        });

        navLibrary.setOnClickListener(v -> {
            Intent intent = new Intent(this, library.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            startActivity(intent);
        });

        navWrite.setOnClickListener(v -> {
            Intent intent = new Intent(this, write.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            startActivity(intent);
        });

        navProfile.setOnClickListener(v -> {
            Intent intent = new Intent(this, profile.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION);
            startActivity(intent);
        });
    }
}
