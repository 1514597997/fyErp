package fy.erp.common.core.config;

import org.jspecify.annotations.NonNull;
import org.springframework.boot.EnvironmentPostProcessor;
import org.springframework.boot.SpringApplication;
import org.springframework.core.env.ConfigurableEnvironment;

import java.util.TimeZone;

public class CoreGlobalTimezoneConfig implements EnvironmentPostProcessor {


    /**
     * 设置全局时区
     * @param environment 环境
     * @param application 应用程序
     */
    @Override
    public void postProcessEnvironment(ConfigurableEnvironment environment, @NonNull SpringApplication application) {
        // 读取配置文件中的时区设置，默认为GMT+8
        String timeZone = environment.getProperty("application.timezone", "GMT+8");
        TimeZone.setDefault(TimeZone.getTimeZone(timeZone));
    }
}
