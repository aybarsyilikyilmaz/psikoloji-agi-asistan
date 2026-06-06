package com.psikolojiagi.asistan.api;

import com.psikolojiagi.asistan.api.models.MatchOptionsResponse;
import com.psikolojiagi.asistan.api.models.MatchRequest;
import com.psikolojiagi.asistan.api.models.MatchResponse;
import com.psikolojiagi.asistan.api.models.MatchResultResponse;
import com.psikolojiagi.asistan.api.models.MoodChartResponse;
import com.psikolojiagi.asistan.api.models.MoodCreateRequest;
import com.psikolojiagi.asistan.api.models.MoodEntryResponse;
import com.psikolojiagi.asistan.api.models.MoodEnumsResponse;
import com.psikolojiagi.asistan.api.models.MoodListResponse;
import com.psikolojiagi.asistan.api.models.MoodStatsResponse;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Psikoloji Ağı Asistanı - Retrofit Arayüz Sınıfı
 * Backend Eşleştirme ve Mood Rotalarıyla Tam Entegre Edilmiştir.
 */
public interface ApiInterface {

    // ═══════════════════════════════════════════════
    // ███  EŞLEŞTIRME API  ███
    // ═══════════════════════════════════════════════

    @GET("api/match/options")
    Call<MatchOptionsResponse> getMatchOptions();

    @POST("api/match/submit")
    Call<MatchResponse> submitMatchTest(@Body MatchRequest request);

    @GET("api/match/result/{id}")
    Call<MatchResultResponse> getMatchResult(@Path("id") String recordId);

    @GET("api/detail/slug/{slug}")
    Call<com.psikolojiagi.asistan.api.models.PsychologistDetailResponse> getPsychologistBySlug(@Path("slug") String slug);

    @POST("api/appointment/book")
    Call<com.psikolojiagi.asistan.api.models.AppointmentResponse> bookAppointment(@Body com.psikolojiagi.asistan.models.AppointmentRequest request);


    // ═══════════════════════════════════════════════
    // ███  MOOD TAKİP API  ███
    // ═══════════════════════════════════════════════

    /** Mod formu seçeneklerini çeker (duygular, aktiviteler, tetikleyiciler) */
    @GET("api/mood/enums")
    Call<MoodEnumsResponse> getMoodEnums();

    /** Bugünkü mod kaydını çeker */
    @GET("api/mood/today")
    Call<MoodEntryResponse> getMoodToday();

    /** Son N günlük mod istatistiklerini çeker */
    @GET("api/mood/stats")
    Call<MoodStatsResponse> getMoodStats(@Query("days") int days);

    /** Grafik için zaman serisi verisini çeker */
    @GET("api/mood/chart")
    Call<MoodChartResponse> getMoodChart(@Query("days") int days);

    /** Tüm mod kayıtlarını sayfalı olarak listeler */
    @GET("api/mood")
    Call<MoodListResponse> getMoodList(@Query("page") int page, @Query("limit") int limit);

    /** Yeni mod kaydı oluşturur */
    @POST("api/mood")
    Call<MoodEntryResponse> createMoodEntry(@Body MoodCreateRequest request);

    /** Var olan mod kaydını günceller */
    @PUT("api/mood/{id}")
    Call<MoodEntryResponse> updateMoodEntry(@Path("id") String id, @Body MoodCreateRequest request);

    /** Mod kaydını siler */
    @DELETE("api/mood/{id}")
    Call<Void> deleteMoodEntry(@Path("id") String id);

    // ═══════════════════════════════════════════════
    // ███  KULLANICI AUTH (GİRİŞ/KAYIT) API  ███
    // ═══════════════════════════════════════════════

    @POST("api/users/login")
    Call<com.psikolojiagi.asistan.api.models.AuthResponse> login(@Body com.psikolojiagi.asistan.api.models.UserLoginRequest request);

    @POST("api/users/register")
    Call<com.psikolojiagi.asistan.api.models.AuthResponse> register(@Body com.psikolojiagi.asistan.api.models.UserRegisterRequest request);

    @POST("api/users/verify-otp")
    Call<com.psikolojiagi.asistan.api.models.AuthResponse> verifyOtp(@Body com.psikolojiagi.asistan.api.models.OtpVerifyRequest request);

    // ═══════════════════════════════════════════════
    // ███  PSİKOLOG PANELİ API  ███
    // ═══════════════════════════════════════════════

    @GET("api/appointment/my-list")
    Call<com.psikolojiagi.asistan.api.models.AppointmentListResponse> getPsychologistAppointments(@Query("page") int page);

    @POST("api/appointment/expert-request/{id}/action")
    Call<com.psikolojiagi.asistan.api.models.AppointmentActionResponse> respondToAppointment(
        @Path("id") String appointmentId,
        @Body com.psikolojiagi.asistan.api.models.AppointmentActionRequest request
    );

    @GET("api/appointment/expert-request/{id}")
    Call<com.psikolojiagi.asistan.api.models.AppointmentDetailResponse> getAppointmentDetail(
        @Path("id") String appointmentId
    );

    @GET("api/therapist-link/my-clients")
    Call<com.psikolojiagi.asistan.api.models.ClientListResponse> getMyClients();

    @GET("api/therapist-link/client/{id}/mood")
    Call<com.psikolojiagi.asistan.api.models.ClientMoodResponse> getClientMoodHistory(
        @Path("id") String clientId,
        @Query("days") int days
    );

    @POST("api/appointment/{id}/transcribe")
    Call<com.psikolojiagi.asistan.api.models.TranscriptResponse> transcribeSession(
        @Path("id") String appointmentId,
        @Body com.psikolojiagi.asistan.api.models.TranscriptRequest request
    );

    @GET("api/detail/me")
    Call<com.psikolojiagi.asistan.api.models.PsychologistDetailResponse> getMyProfile();

    @POST("api/detail/update")
    Call<Void> updateProfile(@Body com.psikolojiagi.asistan.api.models.ProfileUpdateRequest request);
}
