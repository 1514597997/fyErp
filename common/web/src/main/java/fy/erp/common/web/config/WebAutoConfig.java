package fy.erp.common.web.config;

import fy.erp.common.core.I18.I18nBasenamesProvider;
import fy.erp.common.web.exception.GlobalExceptionHandler;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

/**
 * Web 自动配置类
 * 扫描异常拦截器、统一返回结果类
 */
@AutoConfiguration
@Import(GlobalExceptionHandler.class)
public class WebAutoConfig {

    @Bean
    public I18nBasenamesProvider webI18nBasenamesProvider() {
        return () -> new String[]{"i18n/web_messages"};
    }
}
