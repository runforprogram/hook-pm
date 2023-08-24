package com.run.hookpm;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;


import androidx.annotation.Nullable;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * 通过反射调用getPackageInfo的最终实现方法，避免被合规检测到ApplicationPackageManager的getPackageInfo方法调用
 */
public class ReflectPm {
    public static final String TAG = ReflectPm.class.getSimpleName();
    public static @Nullable  PackageInfo getPackInfo(PackageManager pm, String packageName, int flag){
        PackageManager appPm;
        if (pm instanceof ProxyPackageManager) {
            appPm = ((ProxyPackageManager) pm).originApplicationPackageManager;
        } else {
            appPm = pm;
        }
        final int apiLevel = Build.VERSION.SDK_INT;

        try {
            PackageInfo pi = null;
            Class<?> appPmReflect = Class.forName("android.app.ApplicationPackageManager");
            if (apiLevel >=  Build.VERSION_CODES.TIRAMISU){
                Method userIdMethod = appPmReflect.getDeclaredMethod("getUserId");
                userIdMethod.setAccessible(true);
                Method updateFlags = appPmReflect.getDeclaredMethod("updateFlagsForPackage",long.class,int.class);
                updateFlags.setAccessible(true);

                Method getPackageInfoAsUserCached = appPmReflect.getMethod("getPackageInfoAsUserCached",String.class,long.class,int.class);
                getPackageInfoAsUserCached.setAccessible(true);
                int userId = (int) userIdMethod.invoke(appPm);
                long flags = PackageManager.PackageInfoFlags.of(flag).getValue();
                long flagsForPackage = (long) updateFlags.invoke(appPm, flags, userId);
                pi = (PackageInfo) getPackageInfoAsUserCached.invoke(appPm, packageName, flagsForPackage, userId);
            } else if (apiLevel >=  Build.VERSION_CODES.R){
                Method userIdMethod = appPmReflect.getDeclaredMethod("getUserId");
                userIdMethod.setAccessible(true);
                Method updateFlags = appPmReflect.getDeclaredMethod("updateFlagsForPackage",int.class,int.class);
                updateFlags.setAccessible(true);
                Method getPackageInfoAsUserCached = appPmReflect.getMethod("getPackageInfoAsUserCached",String.class,int.class,int.class);
                getPackageInfoAsUserCached.setAccessible(true);
                int userId = (int) userIdMethod.invoke(appPm);
                int flagsForPackage = (int) updateFlags.invoke(appPm, flag, userId);
                pi = (PackageInfo) getPackageInfoAsUserCached.invoke(appPm, packageName, flagsForPackage, userId);
            }else  if(apiLevel == Build.VERSION_CODES.Q){
                Method userIdMethod = appPmReflect.getDeclaredMethod("getUserId");
                userIdMethod.setAccessible(true);
                Method updateFlags = appPmReflect.getDeclaredMethod("updateFlagsForPackage",int.class,int.class);
                updateFlags.setAccessible(true);
                int userId = (int) userIdMethod.invoke(appPm);
                int flagsForPackage = (int) updateFlags.invoke(appPm, flag, userId);
                Field mPM  = appPmReflect.getDeclaredField("mPM");
                mPM.setAccessible(true);
                Class<?>  iPackageManagerClass = Class.forName("android.content.pm.IPackageManager");
                Method getPackageInfoMethod = iPackageManagerClass.getMethod("getPackageInfo", String.class, int.class, int.class);
                pi = (PackageInfo) getPackageInfoMethod.invoke(mPM.get(appPm), packageName, flagsForPackage, userId);
            }else {
                Field mPM  = appPmReflect.getDeclaredField("mPM");
                mPM.setAccessible(true);
                Field mContext = appPmReflect.getDeclaredField("mContext");
                mContext.setAccessible(true);
                Class<?>  contextImplClass = Class.forName("android.app.ContextImpl");
                Method getUserIdMethod = contextImplClass.getMethod("getUserId");
                Class<?>  iPackageManagerClass = Class.forName("android.content.pm.IPackageManager");
                Method getPackageInfoMethod = iPackageManagerClass.getMethod("getPackageInfo", String.class, int.class, int.class);
                int userId = (int) getUserIdMethod.invoke(mContext.get(appPm));
                pi = (PackageInfo) getPackageInfoMethod.invoke(mPM.get(appPm), packageName, flag, userId);
            }
            if (pi == null) {
                Log.d(TAG, "package info is null");
            } else {
                Log.d(TAG,  "package infi is ok name= "+pi.packageName);
            }
            return pi;
        } catch (ClassNotFoundException | InvocationTargetException | NoSuchMethodException | IllegalAccessException | NoSuchFieldException e ) {
            Log.e(TAG, "pm reflect error", e);
            e.printStackTrace();
            return null;
        }
    }
}
