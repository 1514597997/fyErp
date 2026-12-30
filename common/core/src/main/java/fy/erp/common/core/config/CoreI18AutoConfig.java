package fy.erp.common.core.config;

import fy.erp.common.core.I18.I18nBasenamesProvider;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.context.MessageSourceAutoConfiguration;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.support.ResourceBundleMessageSource;

import java.util.Arrays;
import java.util.List;

@AutoConfiguration(before = MessageSourceAutoConfiguration.class)
public class CoreI18AutoConfig {

    /**
     * 提供i18n资源文件的basenames
     * @return i18n资源文件路径
     */
    @Bean
    public I18nBasenamesProvider coreI18nBasenamesProvider() {
        return () -> new String[]{"i18n/core_messages"};
    }

    @Bean
    public MessageSource messageSource(List<I18nBasenamesProvider> providers) {
        String[] basenames = providers.stream()
                .flatMap(p -> Arrays.stream(p.getBasenames()))
                .distinct()
                .toArray(String[]::new);
        ResourceBundleMessageSource ms = new ResourceBundleMessageSource();
        ms.setBasenames(basenames);
        ms.setDefaultEncoding("UTF-8");
//        ms.setFallbackToSystemLocale(false);   // 找不到语言时回落到默认文件而不是操作系统语言
//        ms.setUseCodeAsDefaultMessage(true);   // key 缺失时返回 key 本身，便于排查
        return ms;
    }
}
