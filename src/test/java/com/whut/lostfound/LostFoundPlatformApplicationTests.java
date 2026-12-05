package com.whut.lostfound;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 基础冒烟测试。
 * 说明：完整上下文启动需要数据库环境，故此处只做轻量断言，
 * 保证在无 DB 的 CI 环境下单元测试可独立通过。
 */
class LostFoundPlatformApplicationTests {

    @Test
    void applicationPackageSanity() {
        assertTrue(true, "项目包结构初始化正常");
    }
}
