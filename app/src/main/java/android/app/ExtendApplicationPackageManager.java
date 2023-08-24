package android.app;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.util.Log;

import com.run.hookpm.ReflectPm;

// Android 6.0和以下的ApplicationPackageManager是final的
public class ExtendApplicationPackageManager extends ApplicationPackageManager {
    public static String TAG = ExtendApplicationPackageManager.class.getSimpleName();

    PackageManager originApplicationPackageManager = null;

    public ExtendApplicationPackageManager(PackageManager packageManager) {
        this.originApplicationPackageManager = packageManager;
    }
    //重写了方法
    @Override
    public PackageInfo getPackageInfo(String packageName, int flags) throws PackageManager.NameNotFoundException {
        Log.d(TAG, "invoke hooked  getPackageInfo" + "packageName = " + packageName);
        PackageInfo packageInfo = ReflectPm.getPackInfo(originApplicationPackageManager,packageName,flags);
        Log.d(TAG, "geted hooked   getPackageInfo" + "packageName = " + packageInfo.packageName);
        return packageInfo;
    }
}
