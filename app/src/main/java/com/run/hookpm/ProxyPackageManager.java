package com.run.hookpm;

import android.content.ComponentName;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ActivityInfo;
import android.content.pm.ApplicationInfo;
import android.content.pm.ChangedPackages;
import android.content.pm.FeatureInfo;
import android.content.pm.InstrumentationInfo;
import android.content.pm.PackageInfo;
import android.content.pm.PackageInstaller;
import android.content.pm.PackageManager;
import android.content.pm.PermissionGroupInfo;
import android.content.pm.PermissionInfo;
import android.content.pm.ProviderInfo;
import android.content.pm.ResolveInfo;
import android.content.pm.ServiceInfo;
import android.content.pm.SharedLibraryInfo;
import android.content.pm.VersionedPackage;
import android.content.res.Resources;
import android.content.res.XmlResourceParser;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.UserHandle;
import android.util.Log;


import androidx.annotation.Keep;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;


import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.List;

public class ProxyPackageManager extends PackageManager {
    String TAG = ProxyPackageManager.class.getSimpleName();
    PackageManager originApplicationPackageManager = null;

    public ProxyPackageManager(PackageManager packageManager) {
        this.originApplicationPackageManager = packageManager;
    }

    @Keep
    public String getPermissionControllerPackageName() {
        Class<?> appPmReflect = null;
        try {
            appPmReflect = Class.forName("android.app.ApplicationPackageManager");
            Method method =  appPmReflect.getDeclaredMethod("getPermissionControllerPackageName");
            return (String) method.invoke(this.originApplicationPackageManager);
        } catch (ClassNotFoundException | NoSuchMethodException | InvocationTargetException | IllegalAccessException  e) {
            Log.e(TAG,"getPermissionControllerPackageName");
            e.printStackTrace();
        }
        return "";
    }

    @Override
    public PackageInfo getPackageInfo(@NonNull String packageName, int flags) throws NameNotFoundException {
        Log.d(TAG, "ProxyPackageManager.getPackageInfo packageName = "+packageName+ "flags = "+flags);
        return ReflectPm.getPackInfo(this.originApplicationPackageManager, packageName, flags);
    }

    public PackageInfo getPackageInfo(@NonNull VersionedPackage versionedPackage, int flags) throws NameNotFoundException {
        return originApplicationPackageManager.getPackageInfo(versionedPackage, flags);
    }

    @Override
    public String[] currentToCanonicalPackageNames(@NonNull String[] packageNames) {
        return originApplicationPackageManager.currentToCanonicalPackageNames(packageNames);
    }

    @Override
    public String[] canonicalToCurrentPackageNames(@NonNull String[] packageNames) {
        return originApplicationPackageManager.canonicalToCurrentPackageNames(packageNames);
    }

    @Nullable
    @Override
    public Intent getLaunchIntentForPackage(@NonNull String packageName) {
        return originApplicationPackageManager.getLaunchIntentForPackage(packageName);
    }

    @Nullable
    @Override
    public Intent getLeanbackLaunchIntentForPackage(@NonNull String packageName) {
        return originApplicationPackageManager.getLaunchIntentForPackage(packageName);
    }

    @Override
    public int[] getPackageGids(@NonNull String packageName) throws NameNotFoundException {
        return originApplicationPackageManager.getPackageGids(packageName);
    }

    @Override
    public int[] getPackageGids(@NonNull String packageName, int flags) throws NameNotFoundException {
        return originApplicationPackageManager.getPackageGids(packageName, flags);
    }

    @Override
    public int getPackageUid(@NonNull String packageName, int flags) throws NameNotFoundException {
        return originApplicationPackageManager.getPackageUid(packageName, flags);
    }

    @Override
    public PermissionInfo getPermissionInfo(@NonNull String permName, int flags) throws NameNotFoundException {
        return originApplicationPackageManager.getPermissionInfo(permName, flags);
    }

    @NonNull
    @Override
    public List<PermissionInfo> queryPermissionsByGroup(@Nullable String permissionGroup, int flags) throws NameNotFoundException {
        return originApplicationPackageManager.queryPermissionsByGroup(permissionGroup, flags);
    }

    @NonNull
    @Override
    public PermissionGroupInfo getPermissionGroupInfo(@NonNull String groupName, int flags) throws NameNotFoundException {
        return originApplicationPackageManager.getPermissionGroupInfo(groupName, flags);
    }

    @NonNull
    @Override
    public List<PermissionGroupInfo> getAllPermissionGroups(int flags) {
        return originApplicationPackageManager.getAllPermissionGroups(flags);
    }

    @NonNull
    @Override
    public ApplicationInfo getApplicationInfo(@NonNull String packageName, int flags) throws NameNotFoundException {
        return this.originApplicationPackageManager.getApplicationInfo(packageName, flags);
    }

    @NonNull
    @Override
    public ActivityInfo getActivityInfo(@NonNull ComponentName component, int flags) throws NameNotFoundException {
        return this.originApplicationPackageManager.getActivityInfo(component, flags);
    }

    @NonNull
    @Override
    public ActivityInfo getReceiverInfo(@NonNull ComponentName component, int flags) throws NameNotFoundException {
        return this.originApplicationPackageManager.getReceiverInfo(component, flags);
    }

    @NonNull
    @Override
    public ServiceInfo getServiceInfo(@NonNull ComponentName component, int flags) throws NameNotFoundException {
        return this.originApplicationPackageManager.getServiceInfo(component,flags);
    }

    @NonNull
    @Override
    public ProviderInfo getProviderInfo(@NonNull ComponentName component, int flags) throws NameNotFoundException {
        return originApplicationPackageManager.getProviderInfo(component, flags);
    }

    @NonNull
    @Override
    public List<PackageInfo> getInstalledPackages(int flags) {
        return originApplicationPackageManager.getInstalledPackages(flags);
    }

    @NonNull
    @Override
    public List<PackageInfo> getPackagesHoldingPermissions(@NonNull String[] permissions, int flags) {
        return originApplicationPackageManager.getPackagesHoldingPermissions(permissions, flags);
    }

    @Override
    public int checkPermission(@NonNull String permName, @NonNull String packageName) {
        return originApplicationPackageManager.checkPermission(permName, packageName);
    }

    @Override
    public boolean isPermissionRevokedByPolicy(@NonNull String permName, @NonNull String packageName) {
        return originApplicationPackageManager.isPermissionRevokedByPolicy(permName, packageName);
    }

    @Override
    public boolean addPermission(@NonNull PermissionInfo info) {
        return originApplicationPackageManager.addPermission(info);
    }

    @Override
    public boolean addPermissionAsync(@NonNull PermissionInfo info) {
        return originApplicationPackageManager.addPermissionAsync(info);
    }

    @Override
    public void removePermission(@NonNull String permName) {
        originApplicationPackageManager.removePermission(permName);
    }

    @Override
    public int checkSignatures(@NonNull String packageName1, @NonNull String packageName2) {
        return originApplicationPackageManager.checkSignatures(packageName1, packageName2);
    }

    @Override
    public int checkSignatures(int uid1, int uid2) {
        return originApplicationPackageManager.checkSignatures(uid1, uid2);
    }

    @Nullable
    @Override
    public String[] getPackagesForUid(int uid) {
        return originApplicationPackageManager.getPackagesForUid(uid);
    }

    @Nullable
    @Override
    public String getNameForUid(int uid) {
        return originApplicationPackageManager.getNameForUid(uid);
    }

    @NonNull
    @Override
    public List<ApplicationInfo> getInstalledApplications(int flags) {
        return originApplicationPackageManager.getInstalledApplications(flags);
    }

    @Override
    public boolean isInstantApp() {
        return originApplicationPackageManager.isInstantApp();
    }

    @Override
    public boolean isInstantApp(@NonNull String packageName) {
        return originApplicationPackageManager.isInstantApp(packageName);
    }

    @Override
    public int getInstantAppCookieMaxBytes() {
        return originApplicationPackageManager.getInstantAppCookieMaxBytes();
    }

    @NonNull
    @Override
    public byte[] getInstantAppCookie() {
        return originApplicationPackageManager.getInstantAppCookie();
    }

    @Override
    public void clearInstantAppCookie() {
        originApplicationPackageManager.clearInstantAppCookie();
    }

    @Override
    public void updateInstantAppCookie(@Nullable byte[] cookie) {
        originApplicationPackageManager.updateInstantAppCookie(cookie);
    }

    @Nullable
    @Override
    public String[] getSystemSharedLibraryNames() {
        return originApplicationPackageManager.getSystemSharedLibraryNames();
    }

    @NonNull
    @Override
    public List<SharedLibraryInfo> getSharedLibraries(int flags) {
        return originApplicationPackageManager.getSharedLibraries(flags);
    }

    @Nullable
    @Override
    public ChangedPackages getChangedPackages(int sequenceNumber) {
        return originApplicationPackageManager.getChangedPackages(sequenceNumber);
    }

    @NonNull
    @Override
    public FeatureInfo[] getSystemAvailableFeatures() {
        return originApplicationPackageManager.getSystemAvailableFeatures();
    }

    @Override
    public boolean hasSystemFeature(@NonNull String featureName) {
        return this.originApplicationPackageManager.hasSystemFeature(featureName);
    }

    @Override
    public boolean hasSystemFeature(@NonNull String featureName, int version) {
        return this.originApplicationPackageManager.hasSystemFeature(featureName, version);
    }

    @Nullable
    @Override
    public ResolveInfo resolveActivity(@NonNull Intent intent, int flags) {
        return originApplicationPackageManager.resolveActivity(intent, flags);
    }

    @NonNull
    @Override
    public List<ResolveInfo> queryIntentActivities(@NonNull Intent intent, int flags) {
        return originApplicationPackageManager.queryIntentActivities(intent, flags);
    }

    @NonNull
    @Override
    public List<ResolveInfo> queryIntentActivityOptions(@Nullable ComponentName caller, @Nullable Intent[] specifics, @NonNull Intent intent, int flags) {
        return originApplicationPackageManager.queryIntentActivityOptions(caller, specifics, intent, flags);
    }

    @NonNull
    @Override
    public List<ResolveInfo> queryBroadcastReceivers(@NonNull Intent intent, int flags) {
        return originApplicationPackageManager.queryBroadcastReceivers(intent, flags);
    }

    @Nullable
    @Override
    public ResolveInfo resolveService(@NonNull Intent intent, int flags) {
        return originApplicationPackageManager.resolveService(intent, flags);
    }

    @NonNull
    @Override
    public List<ResolveInfo> queryIntentServices(@NonNull Intent intent, int flags) {
        return originApplicationPackageManager.queryIntentServices(intent, flags);
    }

    @NonNull
    @Override
    public List<ResolveInfo> queryIntentContentProviders(@NonNull Intent intent, int flags) {
        return originApplicationPackageManager.queryIntentContentProviders(intent, flags);
    }

    @Nullable
    @Override
    public ProviderInfo resolveContentProvider(@NonNull String authority, int flags) {
        return originApplicationPackageManager.resolveContentProvider(authority, flags);
    }

    @NonNull
    @Override
    public List<ProviderInfo> queryContentProviders(@Nullable String processName, int uid, int flags) {
        return originApplicationPackageManager.queryContentProviders(processName, uid, flags);
    }

    @NonNull
    @Override
    public InstrumentationInfo getInstrumentationInfo(@NonNull ComponentName className, int flags) throws NameNotFoundException {
        return originApplicationPackageManager.getInstrumentationInfo(className, flags);
    }

    @NonNull
    @Override
    public List<InstrumentationInfo> queryInstrumentation(@NonNull String targetPackage, int flags) {
        return originApplicationPackageManager.queryInstrumentation(targetPackage, flags);
    }

    @Nullable
    @Override
    public Drawable getDrawable(@NonNull String packageName, int resid, @Nullable ApplicationInfo appInfo) {
        return originApplicationPackageManager.getDrawable(packageName, resid, appInfo);
    }

    @NonNull
    @Override
    public Drawable getActivityIcon(@NonNull ComponentName activityName) throws NameNotFoundException {
        return originApplicationPackageManager.getActivityIcon(activityName);
    }

    @NonNull
    @Override
    public Drawable getActivityIcon(@NonNull Intent intent) throws NameNotFoundException {
        return originApplicationPackageManager.getActivityIcon(intent);
    }

    @Nullable
    @Override
    public Drawable getActivityBanner(@NonNull ComponentName activityName) throws NameNotFoundException {
        return originApplicationPackageManager.getActivityBanner(activityName);
    }

    @Nullable
    @Override
    public Drawable getActivityBanner(@NonNull Intent intent) throws NameNotFoundException {
        return originApplicationPackageManager.getActivityBanner(intent);
    }

    @NonNull
    @Override
    public Drawable getDefaultActivityIcon() {
        return originApplicationPackageManager.getDefaultActivityIcon();
    }

    @NonNull
    @Override
    public Drawable getApplicationIcon(@NonNull ApplicationInfo info) {
        return originApplicationPackageManager.getApplicationIcon(info);
    }

    @NonNull
    @Override
    public Drawable getApplicationIcon(@NonNull String packageName) throws NameNotFoundException {
        return originApplicationPackageManager.getApplicationIcon(packageName);
    }

    @Nullable
    @Override
    public Drawable getApplicationBanner(@NonNull ApplicationInfo info) {
        return originApplicationPackageManager.getApplicationBanner(info);
    }

    @Nullable
    @Override
    public Drawable getApplicationBanner(@NonNull String packageName) throws NameNotFoundException {
        return originApplicationPackageManager.getApplicationBanner(packageName);
    }

    @Nullable
    @Override
    public Drawable getActivityLogo(@NonNull ComponentName activityName) throws NameNotFoundException {
        return originApplicationPackageManager.getActivityLogo(activityName);
    }

    @Nullable
    @Override
    public Drawable getActivityLogo(@NonNull Intent intent) throws NameNotFoundException {
        return originApplicationPackageManager.getActivityLogo(intent);
    }

    @Nullable
    @Override
    public Drawable getApplicationLogo(@NonNull ApplicationInfo info) {
        return originApplicationPackageManager.getApplicationLogo(info);
    }

    @Nullable
    @Override
    public Drawable getApplicationLogo(@NonNull String packageName) throws NameNotFoundException {
        return originApplicationPackageManager.getApplicationLogo(packageName);
    }

    @NonNull
    @Override
    public Drawable getUserBadgedIcon(@NonNull Drawable drawable, @NonNull UserHandle user) {
        return originApplicationPackageManager.getUserBadgedIcon(drawable, user);
    }

    @NonNull
    @Override
    public Drawable getUserBadgedDrawableForDensity(@NonNull Drawable drawable, @NonNull UserHandle user, @Nullable Rect badgeLocation, int badgeDensity) {
        return originApplicationPackageManager.getUserBadgedDrawableForDensity(drawable, user, badgeLocation, badgeDensity);
    }

    @NonNull
    @Override
    public CharSequence getUserBadgedLabel(@NonNull CharSequence label, @NonNull UserHandle user) {
        return originApplicationPackageManager.getUserBadgedLabel(label, user);
    }

    @Nullable
    @Override
    public CharSequence getText(@NonNull String packageName, int resid, @Nullable ApplicationInfo appInfo) {
        return originApplicationPackageManager.getText(packageName, resid, appInfo);
    }

    @Nullable
    @Override
    public XmlResourceParser getXml(@NonNull String packageName, int resid, @Nullable ApplicationInfo appInfo) {
        return originApplicationPackageManager.getXml(packageName, resid, appInfo);
    }

    @NonNull
    @Override
    public CharSequence getApplicationLabel(@NonNull ApplicationInfo info) {
        return originApplicationPackageManager.getApplicationLabel(info);
    }

    @NonNull
    @Override
    public Resources getResourcesForActivity(@NonNull ComponentName activityName) throws NameNotFoundException {
        return this.originApplicationPackageManager.getResourcesForActivity(activityName);
    }

    @NonNull
    @Override
    public Resources getResourcesForApplication(@NonNull ApplicationInfo app) throws NameNotFoundException {
        return this.originApplicationPackageManager.getResourcesForApplication(app);
    }

    @NonNull
    @Override
    public Resources getResourcesForApplication(@NonNull String packageName) throws NameNotFoundException {
        return this.originApplicationPackageManager.getResourcesForApplication(packageName);
    }

    @Override
    public void verifyPendingInstall(int id, int verificationCode) {
        this.originApplicationPackageManager.verifyPendingInstall(id,verificationCode);
    }

    @Override
    public void extendVerificationTimeout(int id, int verificationCodeAtTimeout, long millisecondsToDelay) {
        originApplicationPackageManager.extendVerificationTimeout(id,verificationCodeAtTimeout,millisecondsToDelay);
    }

    @Override
    public void setInstallerPackageName(@NonNull String targetPackage, @Nullable String installerPackageName) {
        originApplicationPackageManager.setInstallerPackageName(targetPackage,installerPackageName);
    }

    @Nullable
    @Override
    public String getInstallerPackageName(@NonNull String packageName) {
        return originApplicationPackageManager.getInstallerPackageName(packageName);
    }

    @Override
    public void addPackageToPreferred(@NonNull String packageName) {
        originApplicationPackageManager.addPackageToPreferred(packageName);
    }

    @Override
    public void removePackageFromPreferred(@NonNull String packageName) {
        originApplicationPackageManager.removePackageFromPreferred(packageName);
    }

    @NonNull
    @Override
    public List<PackageInfo> getPreferredPackages(int flags) {
        return originApplicationPackageManager.getPreferredPackages(flags);
    }

    @Override
    public void addPreferredActivity(@NonNull IntentFilter filter, int match, @Nullable ComponentName[] set, @NonNull ComponentName activity) {
        originApplicationPackageManager.addPreferredActivity(filter,match,set,activity);
    }

    @Override
    public void clearPackagePreferredActivities(@NonNull String packageName) {
        originApplicationPackageManager.clearPackagePreferredActivities(packageName);
    }

    @Override
    public int getPreferredActivities(@NonNull List<IntentFilter> outFilters, @NonNull List<ComponentName> outActivities, @Nullable String packageName) {
        return originApplicationPackageManager.getPreferredActivities(outFilters, outActivities, packageName);
    }

    @Override
    public void setComponentEnabledSetting(@NonNull ComponentName componentName, int newState, int flags) {
        originApplicationPackageManager.setComponentEnabledSetting(componentName,newState,flags);
    }

    @Override
    public int getComponentEnabledSetting(@NonNull ComponentName componentName) {
        return originApplicationPackageManager.getComponentEnabledSetting(componentName);
    }

    @Override
    public void setApplicationEnabledSetting(@NonNull String packageName, int newState, int flags) {
        originApplicationPackageManager.setApplicationEnabledSetting(packageName,newState,flags);
    }

    @Override
    public int getApplicationEnabledSetting(@NonNull String packageName) {
        return originApplicationPackageManager.getApplicationEnabledSetting(packageName);
    }

    @Override
    public boolean isSafeMode() {
        return originApplicationPackageManager.isSafeMode();
    }

    @Override
    public void setApplicationCategoryHint(@NonNull String packageName, int categoryHint) {
        originApplicationPackageManager.setApplicationCategoryHint(packageName,categoryHint);
    }

    @NonNull
    @Override
    public PackageInstaller getPackageInstaller() {
        return originApplicationPackageManager.getPackageInstaller();
    }

    @Override
    public boolean canRequestPackageInstalls() {
        return originApplicationPackageManager.canRequestPackageInstalls();
    }
}