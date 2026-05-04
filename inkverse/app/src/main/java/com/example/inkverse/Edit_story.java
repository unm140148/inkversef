package com.example.inkverse;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.inkverse.api.ApiService;
import com.example.inkverse.api.RetrofitClient;
import com.example.inkverse.model.GetDraftRequest;
import com.example.inkverse.model.GetDraftResponse;
import com.example.inkverse.model.PublishStoryRequest;
import com.example.inkverse.model.PublishStoryResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class Edit_story extends AppCompatActivity {

    ImageView backBtn;
    TextView storyTitleHeader;
    EditText storyContent;
    Button publishBtn;
    int draftId = -1;

    private ApiService apiService;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_story);

        // Initialize API service
        apiService = RetrofitClient.getClient().create(ApiService.class);

        // --- FIND VIEWS ---
        backBtn = findViewById(R.id.backBtn);
        storyTitleHeader = findViewById(R.id.storyTitleHeader);
        storyContent = findViewById(R.id.storyEditor); // Corrected ID
        publishBtn = findViewById(R.id.publishBtn);

        // --- ONCLICK LISTENERS ---
        backBtn.setOnClickListener(v -> finish());

        // get draft id if passed
        if (getIntent() != null && getIntent().hasExtra("DRAFT_ID")) {
            draftId = getIntent().getIntExtra("DRAFT_ID", -1);
            loadDraftContent(draftId);
        }

        publishBtn.setOnClickListener(v -> {
            String storyText = storyContent.getText().toString().trim();

            if (storyText.isEmpty()) {
                Toast.makeText(Edit_story.this, "Please write something to publish.", Toast.LENGTH_SHORT).show();
                return;
            }

            if (draftId != -1) {
                publishStory(draftId);
            } else {
                Toast.makeText(Edit_story.this, "Invalid draft ID", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void loadDraftContent(int draftId) {
        GetDraftRequest request = new GetDraftRequest(draftId);
        Call<GetDraftResponse> call = apiService.getDraft(request);
        call.enqueue(new Callback<GetDraftResponse>() {
            @Override
            public void onResponse(Call<GetDraftResponse> call, Response<GetDraftResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    GetDraftResponse draftResponse = response.body();
                    if (draftResponse.isSuccess() && draftResponse.getDraft() != null) {
                        GetDraftResponse.Draft draft = draftResponse.getDraft();

                        // Set the title and content
                        storyTitleHeader.setText(draft.getTitle() != null ? draft.getTitle() : "Untitled Draft");
                        storyContent.setText(draft.getContent() != null ? draft.getContent() : "");

                        Toast.makeText(Edit_story.this, "Draft loaded successfully", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(Edit_story.this, "Failed to load draft: " + draftResponse.getMessage(), Toast.LENGTH_SHORT).show();
                        finish(); // Go back if draft not found
                    }
                } else {
                    Toast.makeText(Edit_story.this, "Failed to load draft", Toast.LENGTH_SHORT).show();
                    finish(); // Go back on error
                }
            }

            @Override
            public void onFailure(Call<GetDraftResponse> call, Throwable t) {
                Toast.makeText(Edit_story.this, "Error loading draft: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                finish(); // Go back on error
            }
        });
    }

    private void publishStory(int draftId) {
        PublishStoryRequest request = new PublishStoryRequest(draftId);
        Call<PublishStoryResponse> call = apiService.publishStory(request);
        call.enqueue(new Callback<PublishStoryResponse>() {
            @Override
            public void onResponse(Call<PublishStoryResponse> call, Response<PublishStoryResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    PublishStoryResponse publishResponse = response.body();
                    if (publishResponse.isSuccess()) {
                        Toast.makeText(Edit_story.this, "Story published successfully!", Toast.LENGTH_SHORT).show();
                        finish(); // Go back to previous screen
                    } else {
                        Toast.makeText(Edit_story.this, "Failed: " + publishResponse.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                } else {
                    Toast.makeText(Edit_story.this, "Failed to publish story", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<PublishStoryResponse> call, Throwable t) {
                Toast.makeText(Edit_story.this, "Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}
