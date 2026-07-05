package guat.lxy.smartshop.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 静态资源配置
 * 让上传到源码目录的图片能被浏览器直接访问
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload-dir:d:/prejacts/smart-shop/src/main/resources/static/goodsPic/}")
    private String uploadDir;

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将 /goodsPic/** URL 映射到文件系统的实际文件夹
        // 解决：上传到 src 目录的图片，运行时 target 目录里没有的问题
        registry.addResourceHandler("/goodsPic/**")
                .addResourceLocations("file:" + uploadDir);
    }
}
