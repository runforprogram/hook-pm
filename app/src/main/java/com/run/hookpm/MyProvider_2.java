package com.run.hookpm;

import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.net.Uri;
import android.util.Log;

public class MyProvider_2 extends ContentProvider {
    private final static  String TAG = MyProvider_2.class.getSimpleName();
    @Override
    public boolean onCreate() {
        Log.e(TAG, "hookContextImpl before provider onCreate ="+ MyApplication.getContext().getPackageManager().getClass().getCanonicalName());
        Log.d(TAG,  MyProvider_2.class.getName()+"onCreate");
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
