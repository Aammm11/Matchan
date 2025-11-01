package com.example.matchan.api;

import com.example.matchan.models.AuthResponse;
import com.example.matchan.models.Category;
import com.example.matchan.models.Order;
import com.example.matchan.models.OrderItem;
import com.example.matchan.models.Product;
import com.example.matchan.models.TopProductAggregate;
import com.example.matchan.models.User;
import com.example.matchan.models.OrdersRevenueAggregate;

import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.DELETE;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.Headers;
import retrofit2.http.PATCH;
import retrofit2.http.POST;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface SupabaseApiService {
    
    // Authentication endpoints
    @POST("auth/v1/signup")
    Call<AuthResponse> signUp(@Body Map<String, String> credentials);
    
    @POST("auth/v1/token?grant_type=password")
    Call<AuthResponse> signIn(@Body Map<String, String> credentials);
    
    @POST("auth/v1/logout")
    Call<Void> signOut(@Header("Authorization") String token);
    
    // Products endpoints
    @GET("rest/v1/products")
    Call<List<Product>> getProducts(@Header("Authorization") String token,
                                   @Header("apikey") String apiKey);
    
    @Headers({
        "Prefer: return=representation",
        "Accept: application/vnd.pgrst.object+json"
    })
    @POST("rest/v1/products?select=*")
    Call<Product> createProduct(@Header("Authorization") String token,
                               @Header("apikey") String apiKey,
                               @Body Product product);
    
    @Headers({
        "Prefer: return=representation",
        "Accept: application/vnd.pgrst.object+json"
    })
    @PATCH("rest/v1/products?select=*")
    Call<Product> updateProduct(@Header("Authorization") String token,
                               @Header("apikey") String apiKey,
                               @Query("id") String id,
                               @Body Product product);
    
    @Headers({
        "Prefer: return=representation"
    })
    @DELETE("rest/v1/products")
    Call<List<Product>> deleteProduct(@Header("Authorization") String token,
                                     @Header("apikey") String apiKey,
                                     @Query("id") String id);
    
    // Orders endpoints
    @GET("rest/v1/orders")
    Call<List<Order>> getOrders(@Header("Authorization") String token,
                               @Header("apikey") String apiKey,
                               @Query("user_id") String userId,
                               @Query("order") String order,
                               @Query("limit") Integer limit);

    // Count orders using header Content-Range with Prefer: count=exact (set small limit)
    @Headers({
        "Prefer: count=exact"
    })
    @GET("rest/v1/orders")
    Call<List<Order>> getOrdersForCount(@Header("Authorization") String token,
                                       @Header("apikey") String apiKey,
                                       @Query("user_id") String userId,
                                       @Query("select") String select,
                                       @Query("limit") Integer limit);
    
    @Headers({
        "Prefer: return=representation",
        "Accept: application/vnd.pgrst.object+json"
    })
    @POST("rest/v1/orders?select=*")
    Call<Order> createOrder(@Header("Authorization") String token,
                           @Header("apikey") String apiKey,
                           @Body Order order);
    
    // Order Items endpoints
    @GET("rest/v1/order_items")
    Call<List<OrderItem>> getOrderItems(@Header("Authorization") String token,
                                       @Header("apikey") String apiKey,
                                       @Query("order_id") String orderId);
    
    @GET("rest/v1/order_items")
    Call<List<OrderItem>> getOrderItemsWithProduct(@Header("Authorization") String token,
                                                  @Header("apikey") String apiKey,
                                                  @Query("order_id") String orderId,
                                                  @Query("select") String select);
    
    // Aggregations for dashboard: top products by qty
    @GET("rest/v1/order_items")
    Call<List<TopProductAggregate>> getTopProducts(@Header("Authorization") String token,
                                                  @Header("apikey") String apiKey,
                                                  @Query("select") String select,
                                                  @Query("group") String group,
                                                  @Query("order") String order,
                                                  @Query("limit") int limit);

    // Aggregation for total revenue
    @GET("rest/v1/orders")
    Call<List<OrdersRevenueAggregate>> getOrdersRevenue(@Header("Authorization") String token,
                                                       @Header("apikey") String apiKey,
                                                       @Query("user_id") String userId,
                                                       @Query("select") String select);

    @Headers({
        "Prefer: return=representation",
        "Accept: application/vnd.pgrst.object+json"
    })
    @POST("rest/v1/order_items?select=*")
    Call<OrderItem> createOrderItem(@Header("Authorization") String token,
                                   @Header("apikey") String apiKey,
                                   @Body OrderItem orderItem);
    
    // Categories endpoints (Manager & Super Admin only)
    @GET("rest/v1/categories")
    Call<List<Category>> getCategories(@Header("Authorization") String token,
                                      @Header("apikey") String apiKey);
    
    @Headers({
        "Prefer: return=representation",
        "Accept: application/vnd.pgrst.object+json"
    })
    @POST("rest/v1/categories?select=*")
    Call<Category> createCategory(@Header("Authorization") String token,
                                 @Header("apikey") String apiKey,
                                 @Body Category category);
    
    @PATCH("rest/v1/categories")
    Call<Category> updateCategory(@Header("Authorization") String token,
                                 @Header("apikey") String apiKey,
                                 @Query("id") String id,
                                 @Body Category category);
    
    @DELETE("rest/v1/categories")
    Call<Void> deleteCategory(@Header("Authorization") String token,
                             @Header("apikey") String apiKey,
                             @Query("id") String id);
    
    // Users endpoints (Super Admin only)
    @GET("rest/v1/users")
    Call<List<User>> getUsers(@Header("Authorization") String token,
                             @Header("apikey") String apiKey);
    
    @Headers({
        "Prefer: return=representation",
        "Accept: application/vnd.pgrst.object+json"
    })
    @POST("rest/v1/users?select=*")
    Call<User> createUser(@Header("Authorization") String token,
                         @Header("apikey") String apiKey,
                         @Body User user);
    
    @PATCH("rest/v1/users")
    Call<User> updateUser(@Header("Authorization") String token,
                         @Header("apikey") String apiKey,
                         @Query("id") String id,
                         @Body User user);
    
    @DELETE("rest/v1/users")
    Call<Void> deleteUser(@Header("Authorization") String token,
                         @Header("apikey") String apiKey,
                         @Query("id") String id);
    
    // Reports endpoints (Super Admin only)
    @GET("rest/v1/rpc/sales_report")
    Call<Map<String, Object>> getSalesReport(@Header("Authorization") String token,
                                            @Header("apikey") String apiKey,
                                            @Query("start_date") String startDate,
                                            @Query("end_date") String endDate);
}
