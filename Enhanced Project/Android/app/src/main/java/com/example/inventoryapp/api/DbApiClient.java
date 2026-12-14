package com.example.inventoryapp.api;

import android.content.Context;
import android.content.SharedPreferences;

import com.example.inventoryapp.models.AuthModel;
import com.example.inventoryapp.models.EventsModel;
import com.example.inventoryapp.models.FriendModel;
import com.example.inventoryapp.models.InventoryItemModel;
import com.example.inventoryapp.models.InventoryModel;
import com.example.inventoryapp.models.requests.AccountRegistrationRequest;
import com.example.inventoryapp.models.requests.SMSRequest;

import java.util.List;

import retrofit2.Call;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.DELETE;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import retrofit2.http.Path;


public class DbApiClient {

    private static Retrofit retrofit;

    // Set URL as local machine alias during development
    private static final String API_BASE_URL = "http://10.0.2.2:3000/api/";

    public static ApiInterface getApiInterface(Context context) {
        if (retrofit == null) {
            OkHttpClient okHttpClient = new OkHttpClient.Builder().addInterceptor(chain -> {
                SharedPreferences prefs = context.getApplicationContext().getSharedPreferences( "ApplicationPreferences", Context.MODE_PRIVATE);
                // Collect and append auth token to request
                String bearer_token = prefs.getString("token", null);
                Request.Builder request = chain.request().newBuilder();
                if (!(bearer_token == null)){
                    request.header("authorization", "Bearer " + bearer_token);
                }
                return chain.proceed(request.build());
            }).build();
            retrofit = new retrofit2.Retrofit.Builder()
                    .baseUrl(API_BASE_URL)
                    .client(okHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }
        return retrofit.create(ApiInterface.class);
    }

    public interface ApiInterface {
        // Registration and Login
        @POST("register")
        Call<AuthModel> registerUser(
                @Body AccountRegistrationRequest request
        );
        @POST("login")
        Call<AuthModel> loginUser(
                @Body AccountRegistrationRequest request
        );
        @GET("profile")
        Call<AccountRegistrationRequest> getUserAccount();

        // Inventory
        @GET("inventories")
        Call<List<InventoryModel>> getUsersInventories();
        @POST("inventories")
        Call<Void> addInventory(
                @Body InventoryModel request
        );
        @GET("inventories/{inventoryID}")
        Call<InventoryModel> getInventory(
                @Path("inventoryID") Long inventoryID
        );
        @PUT("inventories/{inventoryID}")
        Call<Void> updateInventory(
                @Path("inventoryID") Long inventoryID,
                @Body InventoryModel request
        );
        @DELETE("inventories/{inventoryID}")
        Call<Void> removeInventory(
                @Path("inventoryID") Long inventoryID
        );
        @GET("inventories/{inventoryID}/items")
        Call<List<InventoryItemModel>> getInventoryItems(
                @Path("inventoryID") Long inventoryID
        );

        // Users of Inventory
        @GET("inventories/{inventoryID}/users")
        Call<List<FriendModel>> getUsersOfInventory(
                @Path("inventoryID") Long inventoryID
        );
        @POST("inventories/{inventoryID}/users")
        Call<Void> addUserToInventory(
                @Path("inventoryID") Long inventoryID,
                @Body FriendModel user
        );
        @DELETE("inventories/users/{inventoryID}/{username}")
        Call<Void> removeUserFromInventory(
                @Path("inventoryID") Long inventoryID,
                @Path("username") String username
        );
        @GET("inventories/{inventoryID}/users/count")
        Call<Integer> getUsersOfInventoryCount(
                @Path("inventoryID") Long inventoryID
        );

        // Items
        @POST("items")
        Call<Void> addItem(
                @Body InventoryItemModel request
        );

        @GET("items/{itemID}")
        Call<InventoryItemModel> getItem(
                @Path("itemID") Long itemID
        );
        @PUT("items/{itemID}")
        Call<Void> updateItemQuantity(
                @Path("itemID") Long itemID,
                @Body InventoryItemModel request
        );
        @DELETE("items/{itemID}")
        Call<Void> removeItem(
                @Path("itemID") Long itemID
        );
        @GET("inventories/{inventoryID}/items/count")
        Call<Integer> getInventoryItemsCount(
                @Path("inventoryID") Long inventoryID
        );

        // Friends
        @GET("friends")
        Call<List<FriendModel>> getUsersFriends();
        @POST("friends")
        Call<Void> addFriend(
                @Body FriendModel request
        );
        @GET("friends/{username}")
        Call<FriendModel> getFriend(
                @Path("username") String username
        );
        @DELETE("friends/{username}")
        Call<Void> removeFriend(
                @Path("username") String username
        );

        // Event Method
        @GET("events")
        Call<List<EventsModel>> getUsersEvents();

        // Notifications Methods
        @GET("notifications")
        Call<SMSRequest> getNotifications();
        @PUT("notifications")
        Call<Void> updateNotifications(
                @Body SMSRequest request
        );
    }
}
