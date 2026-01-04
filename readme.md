# 项目描述
此项目是javaagent项目，可实现类加载信息、GC信息、线程信息上报nightingale的功能。
## 现状
当前只实现了Opentsdb格式的夜莺数据上报，当前只上报类加载信息、GC信息、线程信息，并且日志打印只输出到控制台，可自行修改。
引入的第三方依赖以通过maven-shade-plugin打包进jar中，并且将这些第三方包的路径重定位到com.ccc.n9e下，避免与目标应用的依赖冲突。

# 指定夜莺服务地址
1. 通过代码设置默认地址
2. 通过环境变量设置默认地址 -Dn9e_server=http://127.0.0.1:8080

# 打包 n9e-javaagent.jar
mvn package

# 运行
java -javaagent:n9e-javaagent.jar -Dn9e_server=http://127.0.0.1:8080 -jar app.jar