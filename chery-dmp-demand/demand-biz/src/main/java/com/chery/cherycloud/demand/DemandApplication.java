package com.chery.cherycloud.demand;

import com.chery.cherycloud.core.cloud.client.UShareCloudApplication;
import com.chery.cherycloud.core.launch.UShareApplication;

/**
 * 数据资产门户启动类（首页、目录等聚合能力）。
 */
@UShareCloudApplication
public class DemandApplication {

    private static String APPLICATION_NAME = "chery-dmp-demand";
    public static void main(String[] args) {
        UShareApplication.run(APPLICATION_NAME, DemandApplication.class, args);
    }
}
