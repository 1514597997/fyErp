package fy.erp.common.core.utils;

import java.time.OffsetDateTime;
import java.time.ZoneId;

public class OffsetDateTimeUtil {
    private OffsetDateTimeUtil() {
        /* 工具类，禁止实例化 */
        throw new UnsupportedOperationException("工具类，禁止实例化");
    }


    /**
     * 获取默认系统时区的当前时间
     * @return 当前时间
     */
    public static OffsetDateTime getNow(){
        return OffsetDateTime.now(ZoneId.systemDefault());
    }

    /**
     * 获取指定时区的当前时间
     * @param zoneId 时区
     * @return 当前时间
     */
    public static OffsetDateTime getNow(ZoneId zoneId){
        return OffsetDateTime.now(zoneId);
    }
}
