package com.example.matchan.api;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class ApiClient {
    private static final String BASE_URL = "https://nvcwbfnugqulfgqbcptd.supabase.co/";
    public static final String API_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im52Y3diZm51Z3F1bGZncWJjcHRkIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTU2MDgxODIsImV4cCI6MjA3MTE4NDE4Mn0.KxLJQVYgNFdfNB994k-rLSFYUjF1rdqdK-QcTP-7JH8";
    
    private static Retrofit retrofit;
    private static SupabaseApiService apiService;

    public static Retrofit getRetrofitInstance() {
        if (retrofit == null) {
            HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
            loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client = new OkHttpClient.Builder()
                    .addInterceptor((Interceptor.Chain chain) -> {
                        Request original = chain.request();
                        String path = original.url().encodedPath();

                        Request.Builder builder = original.newBuilder();

                        // Supabase Auth requires apikey and Authorization with the anon key
                        if (path.startsWith("/auth/v1")) {
                            builder.addHeader("apikey", API_KEY);
                            builder.addHeader("Authorization", "Bearer " + API_KEY);
                        }

                        return chain.proceed(builder.build());
                    })
                    .addInterceptor(loggingInterceptor)
                    .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit;
    }

    public static SupabaseApiService getApiService() {
        if (apiService == null) {
            apiService = getRetrofitInstance().create(SupabaseApiService.class);
        }
        return apiService;
    }
}
