## 用处
- Hook PackageManager 解决合规getPackageInfo调用频率问题
## 实现原理
- 通过cglib 动态生成PackageManager的实现类，拦截 getPackageInfo 的方法调用，然后反射调用 `getPackageInfoAsUserCached`而不是直接调用`getPackageInfo`方法


