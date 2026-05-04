package com.example.inkverse;

import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.inkverse.api.ApiService;
import com.example.inkverse.api.RetrofitClient;
import com.example.inkverse.model.ProfileRequest;
import com.example.inkverse.model.ProfileResponse;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class profile extends AppCompatActivity {

    // Bottom Nav Icons
    ImageView navHome, navSearch, navLibrary, navWrite, navProfile;

    // Profile buttons
    Button editProfileBtn, logoutBtn;

    // Profile views
    ImageView profileImage;
    TextView usernameText;

    private ApiService apiService;
    private SharedPreferences sharedPreferences;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile); // your XML file

        // Initialize API service
        apiService = RetrofitClient.getApiService();
        sharedPreferences = getSharedPreferences("InkVersePrefs", MODE_PRIVATE);

        // ---------------------------- FIND VIEWS ----------------------------
        editProfileBtn = findViewById(R.id.editProfileBtn);
        logoutBtn = findViewById(R.id.logoutBtn);
        profileImage = findViewById(R.id.profileImage);
        usernameText = findViewById(R.id.username);

        navHome = findViewById(R.id.navHome);
        navSearch = findViewById(R.id.navSearch);
        navLibrary = findViewById(R.id.navLibrary);
        navWrite = findViewById(R.id.navWrite);
        navProfile = findViewById(R.id.navProfile);

        // Highlight the current tab
        navProfile.setColorFilter(Color.parseColor("#00BCD4"));

        // Fetch and display profile data
        loadProfile();

        // ---------------------------- EDIT PROFILE ----------------------------
        editProfileBtn.setOnClickListener(v -> {
            Intent intent = new Intent(profile.this, Edit_profile.class);
            startActivity(intent);
        });

        // ---------------------------- LOGOUT ----------------------------
        logoutBtn.setOnClickListener(v -> {
            // Clear shared preferences
            SharedPreferences.Editor editor = sharedPreferences.edit();
            editor.clear();
            editor.apply();

            startActivity(new Intent(profile.this, login.class));
            finish();
        });

        // ---------------------------- BOTTOM NAV ----------------------------

        navHome.setOnClickListener(v -> {
            startActivity(new Intent(profile.this, homepage.class));
            overridePendingTransition(0,0);
            finish();
        });

        navSearch.setOnClickListener(v -> {
            startActivity(new Intent(profile.this, search.class));
            overridePendingTransition(0,0);
            finish();
        });

        navLibrary.setOnClickListener(v -> {
            startActivity(new Intent(profile.this, library.class));
            overridePendingTransition(0,0);
            finish();
        });

        navWrite.setOnClickListener(v -> {
            startActivity(new Intent(profile.this, write.class));
            overridePendingTransition(0,0);
            finish();
        });

        // navProfile → STAY HERE (no action)
        navProfile.setOnClickListener(v -> {});
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Refresh profile data when returning from edit profile
        loadProfile();
    }

    private void loadProfile() {
        int userId = sharedPreferences.getInt("user_id", -1);
        if (userId == -1) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, login.class));
            finish();
            return;
        }

        ProfileRequest request = new ProfileRequest(userId);
        Call<ProfileResponse> call = apiService.getProfile(request);
        call.enqueue(new Callback<ProfileResponse>() {
            @Override
            public void onResponse(Call<ProfileResponse> call, Response<ProfileResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    ProfileResponse profileResponse = response.body();
                    if (profileResponse.isSuccess()) {
                        ProfileResponse.ProfileData data = profileResponse.getData();
                        usernameText.setText(data.getUsername());
                        
                        // Cache username and email
                        SharedPreferences.Editor editor = sharedPreferences.edit();
                        editor.putString("username", data.getUsername());
                        editor.putString("email", data.getEmail());
                        
                        String imageUrl = data.getProfile_image_url();
                        
                        // Log for debugging
                        android.util.Log.d("ProfileDebug", "Image URL: " + imageUrl);
                        
                        if (imageUrl != null && !imageUrl.isEmpty() && imageUrl.contains("uploads/profile/")) {
                            // Load actual uploaded image with cache buster
                            String urlWithCache = imageUrl + "?t=" + System.currentTimeMillis();
                            android.util.Log.d("ProfileDebug", "Loading image: " + urlWithCache);
                            
                            Glide.with(profile.this)
                                    .load(urlWithCache)
                                    .skipMemoryCache(true)
                                    .diskCacheStrategy(com.bumptech.glide.load.engine.DiskCacheStrategy.NONE)
                                    .placeholder(R.drawable.ic_user)
                                    .error(R.drawable.ic_user)
                                    .into(profileImage);
                            
                            editor.putString("profile_image_url", imageUrl);
                        } else {
                            // Show default icon if no image uploaded
                            android.util.Log.d("ProfileDebug", "No valid image URL, showing default");
                            profileImage.setImageResource(R.drawable.ic_user);
                            editor.putString("profile_image_url", "");
                        }
                        editor.apply();
                    } else {
                        Toast.makeText(profile.this, profileResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(profile.this, "Failed to load profile", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<ProfileResponse> call, Throwable t) {
                android.util.Log.e("ProfileError", "Network error: " + t.getMessage());
                Toast.makeText(profile.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
