package com.example.trust_track;

import android.content.Context;
import android.content.SharedPreferences;

public class Preferences {

    private static final String PREF_NAME = "UserData";
    private final SharedPreferences sp;
    private final SharedPreferences.Editor editor;

    public Preferences(Context context){
        sp = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        editor = sp.edit();
    }

    // ✅ Save Data
    public void saveUser(String userId, String userName){
        editor.putString("user_id", userId);
        editor.putString("user_name", userName);
        editor.apply();
    }

    // ✅ Get User ID
    public String getUserId(){
        return sp.getString("user_id", null);
    }

    // ✅ Get User Name
    public String getUserName(){
        return sp.getString("user_name", null);
    }

    // ✅ Logout / Clear
    public void clear(){
        editor.clear();
        editor.apply();
    }
}