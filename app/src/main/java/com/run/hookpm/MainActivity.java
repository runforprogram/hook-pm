package com.run.hookpm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    String TAG = MainActivity.class.getSimpleName();
    @Override
    protected void attachBaseContext(Context newBase) {
        super.attachBaseContext(newBase);
    }

    @SuppressLint("NewApi")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        PackageManager packageManager = getPackageManager();
        try {
            packageManager.getPackageInfo("jianqiang.com.hostapp", 0);
            getApplicationContext().getPackageManager().getPackageInfo("jianqiang.com.hostapp", 0);
        } catch (Exception e) {
            Log.e(TAG, "getPackageInfo error", e);
            e.printStackTrace();
        }
    }
}