package com.example.inkverse.api;

import com.example.inkverse.model.*;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;

public interface ApiService {

    @POST("inkverse/signup.php")
    Call<SignupResponse> signup(@Body SignupRequest request);

    @POST("inkverse/login.php")
    Call<LoginResponse> login(@Body LoginRequest request);

    @POST("inkverse/forgot_password.php")
    Call<ForgotPasswordResponse> forgotPassword(@Body ForgotPasswordRequest request);

    @POST("inkverse/save_user_genres.php")
    Call<SaveGenresResponse> saveUserGenres(@Body SaveGenresRequest request);

    @GET("inkverse/get_homepage.php")
    Call<HomepageResponse> getHomepage(@Query("user_id") int userId);

    @POST("inkverse/search_books.php")
    Call<SearchBooksResponse> searchBooks(@Body SearchBooksRequest request);

    @POST("inkverse/get_library.php")
    Call<LibraryResponse> getLibrary(@Body LibraryRequest request);

    @POST("inkverse/save_to_library.php")
    Call<SaveToLibraryResponse> saveToLibrary(@Body SaveToLibraryRequest request);

    @POST("inkverse/remove_from_library.php")
    Call<RemoveFromLibraryResponse> removeFromLibrary(@Body RemoveFromLibraryRequest request);

    @POST("inkverse/get_story_details.php")
    Call<StoryDetailsResponse> getStoryDetails(@Body StoryDetailsRequest request);

    @POST("inkverse/get_drafts.php")
    Call<GetDraftsResponse> getDrafts(@Body GetDraftsRequest request);

    @POST("inkverse/get_draft.php")
    Call<GetDraftResponse> getDraft(@Body GetDraftRequest request);

    @POST("inkverse/save_draft.php")
    Call<SaveDraftResponse> saveDraft(@Body SaveDraftRequest request);

    @POST("inkverse/update_draft.php")
    Call<UpdateDraftResponse> updateDraft(@Body UpdateDraftRequest request);

    @POST("inkverse/publish_story.php")
    Call<PublishStoryResponse> publishStory(@Body PublishStoryRequest request);

    @POST("inkverse/update_story.php")
    Call<UpdateStoryResponse> updateStory(@Body UpdateStoryRequest request);

    @Multipart
    @POST("inkverse/upload_image.php")
    Call<ResponseBody> uploadImage(@Part MultipartBody.Part image, @Part("story_id") RequestBody storyId);

    @POST("inkverse/profile.php")
    Call<ProfileResponse> getProfile(@Body ProfileRequest request);

    @POST("inkverse/update_profile.php")
    Call<UpdateProfileResponse> updateProfile(@Body UpdateProfileRequest request);

    @Multipart
    @POST("inkverse/update_profile_image.php")
    Call<UpdateProfileImageResponse> updateProfileImage(@Part MultipartBody.Part image, @Part("user_id") RequestBody userId);
}