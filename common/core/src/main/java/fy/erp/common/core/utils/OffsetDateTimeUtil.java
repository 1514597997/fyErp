package fy.erp.common.core.utils;

import java.time.OffsetDateTime;

public class OffsetDateTimeUtil {
    private OffsetDateTimeUtil() {
        /* 工具类，禁止实例化 */
        throw new UnsupportedOperationException("工具类，禁止实例化");
    }


    public static OffsetDateTime getNow(){
        return OffsetDateTime.now();
    }
}
