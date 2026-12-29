package fy.erp.common.core.utils;


import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
@RequiredArgsConstructor
public class MessageUtils {

    private final MessageSource messageSource;

    /**
     * 宽松模式：找不到 key 时降级返回 key 本身，不抛异常。
     * 适用于给终端用户展示的文案，缺配置也不应导致业务崩溃。
     * @param code 资源文件 key
     * @param args MessageFormat 占位符参数（{0}、{1}...），可空
     */
    public String getMessage(String code, Object... args) {
        return messageSource.getMessage(code, args, code, LocaleContextHolder.getLocale());
    }

    /**
     * 严格模式：找不到 key 时抛 NoSuchMessageException
     * @param code 资源文件 key
     * @param args MessageFormat 占位符参数（{0}、{1}...），可空
     */
    public String getMessageStrict(String code, Object... args) {
        return messageSource.getMessage(code, args, LocaleContextHolder.getLocale());
    }

    /**
     * 兜底模式：找不到 key 时返回指定的默认文案。
     * @param code 资源文件 key
     * @param args MessageFormat 占位符参数（{0}、{1}...），可空
     * @param defaultMessage 默认文案，作为占位符参数时无效
     */
    public String getMessageOrDefault(String code, String defaultMessage, Object... args) {
        return messageSource.getMessage(code, args, defaultMessage, LocaleContextHolder.getLocale());
    }

    /**
     * 显式指定 Locale（可选，仅异步/跨语言场景需要）。
     * @param code 资源文件 key
     * @param args MessageFormat 占位符参数（{0}、{1}...），可空
     * @param locale 区域信息
     */
    public String getMessage(String code, Object[] args, Locale locale) {
        return messageSource.getMessage(code, args, code, locale);
    }
}
