package com.example.myapplicationfinal.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import com.example.myapplicationfinal.bean.Community;
import com.example.myapplicationfinal.net.Api;
import com.example.myapplicationfinal.net.RetrofitClient;
import java.util.ArrayList;
import java.util.List;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * 社区管理工具类
 * 负责管理用户社区绑定、社区信息存储和获取等操作
 */
public class CommunityManager {
    private static final String TAG = "CommunityManager";

    // SharedPreferences相关常量
    private static final String PREF_NAME = "community_pref";
    private static final String KEY_CURRENT_COMMUNITY_ID = "current_community_id";
    private static final String KEY_CURRENT_COMMUNITY_NAME = "current_community_name";
    private static final String KEY_CURRENT_COMMUNITY_ADDRESS = "current_community_address";
    private static final String KEY_LAST_UPDATE_TIME = "last_update_time";

    private static CommunityManager instance;
    private SharedPreferences sharedPreferences;
    private List<Community> communityList = new ArrayList<>();
    private Community currentCommunity;

    // 私有构造函数
    private CommunityManager(Context context) {
        sharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        loadCurrentCommunityFromPrefs();
    }

    /**
     * 获取单例实例
     */
    public static synchronized CommunityManager getInstance(Context context) {
        if (instance == null) {
            instance = new CommunityManager(context);
        }
        return instance;
    }

    /**
     * 从服务器加载社区列表
     */
    public void loadCommunitiesFromServer(OnCommunitiesLoadedListener listener) {
        RetrofitClient.getInstance()
                .create(Api.class)
                .listCommunities()
                .enqueue(new Callback<List<Community>>() {
                    @Override
                    public void onResponse(Call<List<Community>> call, Response<List<Community>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            communityList = response.body();
                            if (listener != null) {
                                listener.onCommunitiesLoaded(communityList);
                            }
                            Log.d(TAG, "成功加载 " + communityList.size() + " 个社区");
                        } else {
                            Log.e(TAG, "加载社区列表失败: " + response.message());
                            if (listener != null) {
                                listener.onLoadFailed("加载社区列表失败");
                            }
                            // 加载模拟数据
                            loadMockCommunities(listener);
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Community>> call, Throwable t) {
                        Log.e(TAG, "网络错误: " + t.getMessage());
                        if (listener != null) {
                            listener.onLoadFailed("网络连接失败");
                        }
                        // 加载模拟数据
                        loadMockCommunities(listener);
                    }
                });
    }

    /**
     * 加载模拟社区数据（用于测试或网络失败时）
     */
    private void loadMockCommunities(OnCommunitiesLoadedListener listener) {
        communityList.clear();

        // 添加模拟社区数据
        communityList.add(new Community(1, "幸福小区", "北京市朝阳区幸福路1号"));
        communityList.add(new Community(2, "阳光花园", "北京市海淀区阳光大道88号"));
        communityList.add(new Community(3, "金色家园", "北京市西城区金水路66号"));
        communityList.add(new Community(4, "和谐社区", "北京市东城区和谐街99号"));
        communityList.add(new Community(5, "绿城小区", "北京市丰台区绿城路33号"));

        if (listener != null) {
            listener.onCommunitiesLoaded(communityList);
        }

        Log.d(TAG, "加载模拟社区数据: " + communityList.size() + " 个社区");
    }

    /**
     * 绑定用户到社区
     */
    public void bindUserToCommunity(int userId, int communityId, OnBindCompleteListener listener) {
        RetrofitClient.getInstance()
                .create(Api.class)
                .bindCommunity(userId, communityId)
                .enqueue(new Callback<String>() {
                    @Override
                    public void onResponse(Call<String> call, Response<String> response) {
                        if (response.isSuccessful()) {
                            // 绑定成功，更新本地存储
                            Community community = getCommunityById(communityId);
                            if (community != null) {
                                setCurrentCommunity(community);
                                if (listener != null) {
                                    listener.onBindSuccess(community);
                                }
                            } else {
                                if (listener != null) {
                                    listener.onBindFailed("社区信息不存在");
                                }
                            }
                        } else {
                            Log.e(TAG, "绑定社区失败: " + response.message());
                            if (listener != null) {
                                listener.onBindFailed("绑定社区失败");
                            }
                        }
                    }

                    @Override
                    public void onFailure(Call<String> call, Throwable t) {
                        Log.e(TAG, "网络错误: " + t.getMessage());
                        // 模拟绑定成功（用于测试）
                        Community community = getCommunityById(communityId);
                        if (community != null) {
                            setCurrentCommunity(community);
                            if (listener != null) {
                                listener.onBindSuccess(community);
                            }
                        } else {
                            if (listener != null) {
                                listener.onBindFailed("社区信息不存在");
                            }
                        }
                    }
                });
    }

    /**
     * 设置当前社区
     */
    public void setCurrentCommunity(Community community) {
        this.currentCommunity = community;
        saveCurrentCommunityToPrefs(community);
        Log.d(TAG, "设置当前社区: " + community.getName());
    }

    /**
     * 获取当前社区
     */
    public Community getCurrentCommunity() {
        return currentCommunity;
    }

    /**
     * 获取社区列表
     */
    public List<Community> getCommunityList() {
        return communityList;
    }

    /**
     * 根据ID获取社区
     */
    public Community getCommunityById(int communityId) {
        for (Community community : communityList) {
            if (community.getId() == communityId) {
                return community;
            }
        }
        return null;
    }

    /**
     * 检查是否有绑定的社区
     */
    public boolean hasBoundCommunity() {
        return currentCommunity != null;
    }

    /**
     * 清除当前社区绑定
     */
    public void clearCurrentCommunity() {
        this.currentCommunity = null;
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.remove(KEY_CURRENT_COMMUNITY_ID);
        editor.remove(KEY_CURRENT_COMMUNITY_NAME);
        editor.remove(KEY_CURRENT_COMMUNITY_ADDRESS);
        editor.apply();
        Log.d(TAG, "清除当前社区绑定");
    }

    /**
     * 保存当前社区到SharedPreferences
     */
    private void saveCurrentCommunityToPrefs(Community community) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putInt(KEY_CURRENT_COMMUNITY_ID, community.getId());
        editor.putString(KEY_CURRENT_COMMUNITY_NAME, community.getName());
        editor.putString(KEY_CURRENT_COMMUNITY_ADDRESS, community.getAddress());
        editor.putLong(KEY_LAST_UPDATE_TIME, System.currentTimeMillis());
        editor.apply();
    }

    /**
     * 从SharedPreferences加载当前社区
     */
    private void loadCurrentCommunityFromPrefs() {
        int communityId = sharedPreferences.getInt(KEY_CURRENT_COMMUNITY_ID, -1);
        if (communityId != -1) {
            String name = sharedPreferences.getString(KEY_CURRENT_COMMUNITY_NAME, "");
            String address = sharedPreferences.getString(KEY_CURRENT_COMMUNITY_ADDRESS, "");

            currentCommunity = new Community(communityId, name, address);
            Log.d(TAG, "从本地加载当前社区: " + currentCommunity.getName());
        }
    }

    /**
     * 获取社区列表的最后更新时间
     */
    public long getLastUpdateTime() {
        return sharedPreferences.getLong(KEY_LAST_UPDATE_TIME, 0);
    }

    /**
     * 检查是否需要更新社区列表（比如超过24小时）
     */
    public boolean shouldUpdateCommunities() {
        long lastUpdate = getLastUpdateTime();
        long currentTime = System.currentTimeMillis();
        // 24小时更新一次
        return (currentTime - lastUpdate) > 24 * 60 * 60 * 1000;
    }

    // 回调接口

    /**
     * 社区列表加载完成回调接口
     */
    public interface OnCommunitiesLoadedListener {
        void onCommunitiesLoaded(List<Community> communities);
        void onLoadFailed(String errorMessage);
    }

    /**
     * 社区绑定完成回调接口
     */
    public interface OnBindCompleteListener {
        void onBindSuccess(Community community);
        void onBindFailed(String errorMessage);
    }
}
