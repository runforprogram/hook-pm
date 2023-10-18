## Hook PackageManager 解决合规getPackageInfo调用频率问题
### 实现方式
#### 继承PackageManager
##### 问题
- 有一些hide的方法,会导致运行起来时,报未实现方法的错误
  - 是不是可以动态的来实现继承PackageManager,使用cglib这种方式?
#### 继承实现ApplicationPackageManager


