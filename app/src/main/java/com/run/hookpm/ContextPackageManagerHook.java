package com.run.hookpm;

import android.app.ApplicationPackageManager;
import android.app.ExtendApplicationPackageManager;
import android.content.Context;
import android.content.ContextWrapper;
import android.content.pm.PackageManager;
import android.os.Build;
import android.util.Log;

import com.android.dx.stock.ProxyBuilder;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.Arrays;

public class ContextPackageManagerHook {
    private final static String TAG = ContextPackageManagerHook.class.getSimpleName();
    private final static boolean useCglib = true;
    private final static boolean selectUseExtend = false;//使用继承ApplicationPackageManager的方式实现替换类
    private final static boolean canUseExtend = Build.VERSION.SDK_INT>Build.VERSION_CODES.M;
    private final static boolean useExtend = selectUseExtend&&canUseExtend;
    public static void hookContext(Context context) {
        try {
            Context contextImpl = context;
            int deep = 0;
            // copy from virtualXposed。Androidx 的Activity包装了一层，插件可能包装不只一层，
            while (contextImpl instanceof ContextWrapper) {
                contextImpl = ((ContextWrapper) contextImpl).getBaseContext();
                deep++;
                if (deep >= 10) {
                    Log.e(TAG,"hook context fail,"+contextImpl.getClass().getCanonicalName());
                    return;
                }
            }
            Class<?> contextImplClass = Class.forName("android.app.ContextImpl");
            Field packageManagerFiled = contextImplClass.getDeclaredField("mPackageManager");
            packageManagerFiled.setAccessible(true);
            Object applicationPM = packageManagerFiled.get(contextImpl);
            if (applicationPM == null) {
                context.getPackageManager();
                applicationPM = packageManagerFiled.get(contextImpl);
            } else if (applicationPM instanceof ProxyPackageManager) {
                return;
            }
            if (useCglib){
                PackageManager originPm = context.getPackageManager();
                PackageManager proxyPm = (PackageManager) new MyProxyPm(context, originPm).getProxy();
                packageManagerFiled.set(contextImpl,proxyPm);
            }else if (useExtend) {
                Class<?> extendPmClass = Class.forName("android.app.ExtendApplicationPackageManager");
                ExtendApplicationPackageManager  extendPm= new ExtendApplicationPackageManager((PackageManager) applicationPM);
                // 将ApplicationPackageManager的mContext和mPm设置到新ExtendApplicationPackageManager对象的对应Filed上
                // 因为没有办法直接构造 ExtendApplicationPackageManager?
                // aosp的 ApplicationPackageManager构造方法初始化了这两个变量
                Field mContextField = extendPmClass.getSuperclass().getDeclaredField("mContext");
                mContextField.setAccessible(true);
                mContextField.set(extendPm,mContextField.get(applicationPM));
                Field mPmField = extendPmClass.getSuperclass().getDeclaredField("mPM");
                mPmField.setAccessible(true);
                mPmField.set(extendPm,mPmField.get(applicationPM));
                //  oppo可能构造方法里面有其他的属性初始化,调用其方法时，没有初始化,导致NPE
                //  由于不知道怎么调用父类的构造方法实现,将所有属性的值复制到子类对象中。
                for (Field declaredField : extendPmClass.getSuperclass().getDeclaredFields()) {
                    declaredField.setAccessible(true);
                    declaredField.set(extendPm, declaredField.get(applicationPM));
                }
                packageManagerFiled.set(contextImpl,extendPm);
            } else {
                packageManagerFiled.set(contextImpl, new ProxyPackageManager((PackageManager) applicationPM));
            }
        } catch (Exception e) {
            Log.e(TAG, "hook context context error", e);
            e.printStackTrace();
        }
    }
}
