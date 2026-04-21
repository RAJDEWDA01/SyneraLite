package com.example.syneralite;

import java.util.List;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface SyneraApi {

    // Your existing chat history endpoint
    @GET("/api/messages/{user1}/{user2}")
    Call<List<NetworkMessage>> getChatHistory(
            @Path("user1") Long user1,
            @Path("user2") Long user2
    );

    @GET("/api/users/{id}")
    Call<User> getUserById(@Path("id") Long id);

    @GET("/api/users")
    Call<List<User>> getUsers();

    // --- NEW: The Login Endpoint ---
    @POST("/api/users/login")
    Call<User> loginUser(@Query("username") String username);

    @POST("/api/users/register")
    Call<User> registerUser(@Query("username") String username);

    @POST("/api/users/signup")
    Call<User> signupUser(@Query("username") String username);

    @POST("/api/users")
    Call<User> createUser(@Query("username") String username);
}
