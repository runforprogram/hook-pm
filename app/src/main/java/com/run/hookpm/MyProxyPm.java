package com.run.hookpm;

import android.content.Context;
import android.util.Log;

import com.android.cglib.proxy.Enhancer;
import com.android.cglib.proxy.MethodInterceptor;
import com.android.cglib.proxy.MethodProxy;

import java.io.File;
import java.util.Arrays;

public class MyProxyPm implements MethodInterceptor {

    private Context context;
    private Object original;
    MyProxyPm(Context context, Object original){
        this.context = context;
        this.original = original;
    }
    public  Object getProxy(){
        String clsName = original.getClass().getName().replace(".", "/");
        File clsDir = new File(context.getCacheDir(), clsName);
        if (clsDir.exists()) {
            deleteDirectory(clsDir);
        }
        clsDir.mkdirs();
        Enhancer enhancer = new Enhancer(context);
        enhancer.setSuperclass(original.getClass());
        enhancer.setInterceptor(this);
        return enhancer.create(clsDir);
    }
    private static void deleteDirectory(File directory) {
        File[] files = directory.listFiles();
        if (files != null) {
            for (File file : files) {
                if (file.isDirectory()) {
                    deleteDirectory(file);
                } else {
                    file.delete();
                }
            }
        }
        directory.delete();
    }
    @Override
    public Object intercept(Object enhancer, Object[] args, MethodProxy methodProxy) throws Exception {
        Log.i("MyProxyPm", "methodName:" + methodProxy.getMethodName() + "\n" +
                "originalMethod:" + methodProxy.getEnhancerMethod() + "\n" +
                "proxyMethod:" + methodProxy.getSuperProxyEnhancerMethod() + "\n" +
                "enhancerClassName:" + (enhancer != null ? enhancer.getClass().getName() : "") + "\n" +
                "args:" + Arrays.toString(args));
        return methodProxy.invokeSuper(original, args);
    }
}
