package com.example.myapplicationfinal.net;

import com.example.myapplicationfinal.bean.*;
import java.util.List;
import retrofit2.Call;
import retrofit2.http.*;

public interface Api {
    // 商品相关
    @GET("product/list")
    Call<List<Product>> listProduct();

    @GET("product/{id}")
    Call<Product> getProduct(@Path("id") int id);

    // 团购组相关
    @GET("group/list/{productId}")
    Call<List<Group>> listGroup(@Path("productId") int productId);

    @FormUrlEncoded
    @POST("group/create")
    Call<Group> createGroup(@Field("productId") int productId,
                            @Field("userId") int userId);

    // 订单相关
    @FormUrlEncoded
    @POST("order/add")
    Call<Order> addOrder(@Field("productId") int productId,
                         @Field("groupId") int groupId,
                         @Field("userId") int userId,
                         @Field("quantity") int quantity);

    @GET("order/list/{userId}")
    Call<List<Order>> listOrders(@Path("userId") int userId); // 新增：获取用户订单列表

    // 用户相关
    @FormUrlEncoded
    @POST("user/login")
    Call<User> login(@Field("username") String username,
                     @Field("password") String password); // 新增：用户登录

    @FormUrlEncoded
    @POST("user/register")
    Call<User> register(@Field("username") String username,
                        @Field("password") String password,
                        @Field("communityId") int communityId); // 新增：用户注册，可选社区绑定

    // 分类相关
    @GET("category/list")
    Call<List<Category>> listCategories(); // 新增：获取分类列表

    // 社区相关
    @GET("community/list")
    Call<List<Community>> listCommunities(); // 新增：获取社区列表

    @FormUrlEncoded
    @POST("user/bindCommunity")
    Call<String> bindCommunity(@Field("userId") int userId,
                               @Field("communityId") int communityId); // 新增：绑定用户到社区
}
