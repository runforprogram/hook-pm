package com.run.hookpm;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

public class ContextHookProvider extends ContentProvider {
    private final static  String TAG = ContextHookProvider.class.getSimpleName();
    @Override
    public boolean onCreate() {
        Log.e(TAG, "hookContextImpl before provider onCreate ="+ MyApplication.getContext().getPackageManager().getClass().getCanonicalName());
        //xpose 环境会被在 attachBaseContext 之后install Provider之前改回ApplicationPackageManager
        // xpose方法 ContextFixer.fixContext
        //提供一个再次hook pm的时机
        ContextPackageManagerHook.hookContext(MyApplication.getContext());
        Log.d(TAG, ContextHookProvider.class.getName() +" onCreate");
        return true;
    }

    @Override
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        return null;
    }

    @Override
    public String getType(Uri uri) {
        return null;
    }

    @Override
    public Uri insert(Uri uri, ContentValues values) {
        return null;
    }

    @Override
    public int delete(Uri uri, String selection, String[] selectionArgs) {
        return 0;
    }

    @Override
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) {
        return 0;
    }
}
