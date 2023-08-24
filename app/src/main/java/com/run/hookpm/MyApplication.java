package com.run.hookpm;

import android.app.Activity;
import android.app.Application;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import me.weishu.reflection.Reflection;


public class MyApplication extends Application {
    private final static String TAG = MyApplication.class.getSimpleName();
    private static Context sContext;

    @Override
    protected void attachBaseContext(Context base) {
        // base的实际类为ContextImpl
        ContextPackageManagerHook.hookContext(base);
        //非公开api可以被调用
        Reflection.unseal(base);
        super.attachBaseContext(base);
        Log.e(TAG, "hookContextImpl after attachBaseContext ="+this.getPackageManager().getClass().getCanonicalName());

        try {
            checkMethod();
            sContext = base;
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
        registerActivityLifecycleCallbacks(new ActivityLifecycleCallbacks() {
            @Override
            public void onActivityPreCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
                ContextPackageManagerHook.hookContext(activity);
                Log.e(TAG, "onActivityPreCreated app pm =  "+getApplicationContext().getPackageManager().getClass().getCanonicalName());
            }

            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {

            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {

            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {

            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {

            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {

            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {

            }
        });
    }


    private void checkMethod() throws ClassNotFoundException {

    }

    @Override
    public void onCreate() {
        Log.e(TAG, "hookContextImpl before onCreate ="+this.getPackageManager().getClass().getCanonicalName());
        //xpose 环境会被在 attachBaseContext 之后install Provider之前改回ApplicationPackageManager
        // xpose方法ContextFixer.fixContext
        ContextPackageManagerHook.hookContext(this);
        super.onCreate();
        Log.e(TAG, "hookContextImpl after onCreate ="+this.getPackageManager().getClass().getCanonicalName());
        try {
//            if (PackageManagerHook.checkPMProxy(getContext())) {
//                Log.d(TAG, "not hook ");
//            } else {
//                Log.d(TAG, "has hook ");
//            }
            PackageManager packageManager = getPackageManager();
            packageManager.getPackageInfo("jianqiang.com.hostapp", 0);
        } catch (PackageManager.NameNotFoundException e) {
            e.printStackTrace();
        }
    }

    public static Context getContext() {
        return sContext;
    }
}
