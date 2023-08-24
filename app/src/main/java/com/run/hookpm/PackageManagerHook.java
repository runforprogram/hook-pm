package com.run.hookpm;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.util.Log;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;

public class PackageManagerHook {
    public static final String TAG = PackageManagerHook.class.getSimpleName();

    public static void hook(Context context) throws ClassNotFoundException, NoSuchMethodException, InvocationTargetException, IllegalAccessException, NoSuchFieldException {
        // 获取全局的ActivityThread对象
        Class<?> activityThreadClass = Class.forName("android.app.ActivityThread");
        Method currentActivityThreadMethod = activityThreadClass.getDeclaredMethod("currentActivityThread");
        Object currentActivityThread = currentActivityThreadMethod.invoke(null);
// 获取ActivityThread里面原始的 sPackageManager
        Field sPackageManagerField = activityThreadClass.getDeclaredField("sPackageManager");
        sPackageManagerField.setAccessible(true);
        Object sPackageManager = sPackageManagerField.get(currentActivityThread);

// 准备好代理对象, 用来替换原始的对象
        Class<?> iPackageManagerInterface = Class.forName("android.content.pm.IPackageManager");
        Object proxy = Proxy.newProxyInstance(iPackageManagerInterface.getClassLoader(), new Class<?>[]{iPackageManagerInterface}, new InvocationHandler() {
            @Override
            public Object invoke(Object proxy, Method method, Object[] objArr) throws Throwable {
                if ("getPackageInfo".equals(method.getName())) {
                    Log.d(TAG, "proxy instance invoke getPackageInfo ", new Throwable("fake exception"));
                    return null;
                } else {

                }
                return method.invoke(sPackageManager, objArr);
            }
        });
// 1. 替换掉ActivityThread里面的 sPackageManager 字段
        sPackageManagerField.set(currentActivityThread, proxy);
// 2. 替换 ApplicationPackageManager里面的 mPM对象
        PackageManager pm = context.getPackageManager();
        Field mPmField = pm.getClass().getDeclaredField("mPM");
        mPmField.setAccessible(true);
        mPmField.set(pm, proxy);
    }

    /**
     * 检测 PM 是否被动态代理
     */
    @SuppressLint("PrivateApi")
    public static boolean checkPMProxy(Context context) {
        String truePMName = "android.content.pm.IPackageManager$Stub$Proxy";
        String nowPMName = "";
        try {
            // 被代理的对象是 PackageManager.mPM
            PackageManager packageManager = context.getPackageManager();
            Field mPMField = packageManager.getClass().getDeclaredField("mPM");
            mPMField.setAccessible(true);
            Object mPM = mPMField.get(packageManager);
            // 系统提供的方法，用来判断类是否是动态代理生成的
            if (Proxy.isProxyClass(mPMField.get(context.getPackageManager()).getClass())) {

            }
            assert mPM != null;
            // 取得类名
            nowPMName = mPM.getClass().getName();
            Log.d(TAG, "mpm class name=" + nowPMName);
        } catch (Exception e) {
            e.printStackTrace();
        }
        // 类名改变说明被代理了,因为生成动态代理生成的类名类似3$Proxy
        return truePMName.equals(nowPMName);
    }
}
