# 项目描述
此项目是javaagent项目，可实现类加载信息、GC信息、线程信息上报nightingale的功能。

## 现状
- 只实现了Opentsdb格式的夜莺数据上报
- 当前只上报类加载信息、GC信息、线程信息 
- 日志打印只输出到控制台
- 引入的第三方依赖已通过maven-shade-plugin打包进javaagent jar包中，并且将第三方依赖包路径重定位到com.ccc.n9e下，避免与目标应用的依赖包发生冲突。

## 未来计划
- 支持更多数据上报格式。如prometheus
- 上报更多类类型的数据。如系统内存、磁盘空间等数据
- 支持日志输出到指定目录

## 指定上报地址
1. 通过代码设置默认地址 com.ccc.n9e.pusher.OpentsdbMetricPusher#N9E_PUSH_URL
2. 通过环境变量设置默认地址 -Dn9e_server=http://127.0.0.1:8080

## 指定上报应用名
通过上报数据tags中的service来区分上报的是哪个应用，通过运行命令添加参数 **-Dn9e_service=yourAppName** 来指定应用名。用户也可以修改制定自己的区分方式。

# 安装+运行
## 打包 n9e-javaagent.jar
mvn package


## 运行
```sh
# 通过n9e_server指定上报地址 通过n9e_service指定上报数据中的service标签，方便以service标签区分应用
java -javaagent:n9e-javaagent.jar -Dn9e_server=http://127.0.0.1:8080 -Dn9e_service=yourAppName -jar app.jar
```

