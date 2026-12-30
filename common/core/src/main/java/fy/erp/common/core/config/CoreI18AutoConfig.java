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

    /**
     * 配置消息源
     * @param providers i18n资源文件路径提供者
     * @return 消息源
     */
    @Bean
    public MessageSource messageSource(List<I18nBasenamesProvider> providers) {
        String[] basenames = providers.stream()
                .flatMap(p -> Arrays.stream(p.getBasenames()))
                .distinct()
                .toArray(String[]::new);
        ResourceBundleMessageSource ms = new ResourceBundleMessageSource();
        ms.setBasenames(basenames);
        ms.setDefaultEncoding("UTF-8");
        return ms;
    }
}
