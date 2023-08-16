package android.app;

import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.util.Log;
//和系统一样的包名，只是为了继承关系，运行时，不会被系统加载
public class ApplicationPackageManager {
    public PackageInfo getPackageInfo(String packageName, int flags) throws PackageManager.NameNotFoundException {
        return null;
    }
}
