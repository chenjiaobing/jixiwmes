//操作说明：
    //1.首先根据swagger-codegen-cli-2.4.13.jar和json文件生成对应的项目
    //2.打包报错，加入sellingpartnerapi-aa-java-1.0.jar 依赖，<dependency>
    //            <groupId>com.google.guava</groupId>
    //            <artifactId>guava</artifactId>
    //            <version>23.6.1-jre</version>
    //        </dependency>
    //        <dependency>
    //            <groupId>com.sellingpartnerapi</groupId>
    //            <artifactId>sellingpartnerapi</artifactId>
    //            <version>1.0</version>
    //        </dependency>
    //3.properties加入<maven.test.skip>true</maven.test.skip>
    //               <maven.javadoc.skip>true</maven.javadoc.skip>
    //4.打包好的项目加入到lib包下