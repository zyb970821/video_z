package com.videoz;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 视频网站后端启动类（整个项目的入口）。
 *
 * @SpringBootApplication 做了什么？
 * 它是一个「组合注解」，等价于同时标注了下面三个注解：
 * - @SpringBootConfiguration —— 标记当前类是一个配置类
 * - @EnableAutoConfiguration —— 开启自动配置：Spring Boot 会根据 pom.xml 里引入的依赖
 *   （比如引入了 web、mybatis-plus、redis），自动帮我们装配对应的 Bean，
 *   省去了大量手写 XML 或配置类的功夫
 * - @ComponentScan —— 扫描本类所在包（com.videoz）及其所有子包，
 *   把标注了 @Component / @Service / @Controller / @RestController / @Configuration
 *   等注解的类自动注册成 Spring Bean
 *
 * @MapperScan("com.videoz.**.mapper") 做了什么？
 * 告诉 MyBatis-Plus 到 com.videoz 各模块下的 mapper 包去扫描 Mapper 接口。
 * 被扫描到的接口（如 UserMapper）会被「动态生成代理实现类」并注册成 Spring Bean，
 * 所以我们只写接口、不写实现类，就能直接调用增删改查方法。
 *
 * 注意：扫描范围必须精确到 mapper 包，不能写成 com.videoz。
 * 否则会把 auth.service.AuthService、user.service.UserService 等 Service 接口
 * 也误当成 Mapper 注册，导致调用时抛出
 * 「Invalid bound statement (not found): ...AuthService.register」。
 */
@SpringBootApplication
@MapperScan("com.videoz.**.mapper")
public class VideoZApplication {


    public static void main(String[] args) {


        // 这行代码会：启动内嵌的 Tomcat 服务器 -> 创建 Spring 容器 -> 加载所有 Bean -> 等待请求
        SpringApplication.run(VideoZApplication.class, args);


    }
}
