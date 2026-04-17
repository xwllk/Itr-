package com.chery.cherycloud.demand.constant;

/**
 * 需求管理模块常量。
 */
public final class DemandConstant {

    private DemandConstant() {
    }

    public static final Integer DEMAND_STATUS_DRAFT = 1;
    public static final Integer DEMAND_STATUS_REVIEWING = 2;
    public static final Integer DEMAND_STATUS_REJECTED = 3;

    public static final Integer RECORD_ENABLED = 1;
    public static final Integer NOT_DELETED = 0;
    public static final Integer DELETED = 1;

    public static final Integer NO_FILL = 0;
    public static final String DEFAULT_PRD_VERSION = "V1.0";
    public static final String DEMAND_CODE_PREFIX = "REQ";
}
