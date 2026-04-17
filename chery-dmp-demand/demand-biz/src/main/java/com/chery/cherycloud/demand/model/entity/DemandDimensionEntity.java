package com.chery.cherycloud.demand.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.chery.cherycloud.core.mp.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 需求维度实体。
 */
@Data
@TableName("demand_dimension")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "需求维度实体")
public class DemandDimensionEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long demandId;
    private String dimName;
    private String dimDesc;
    private Integer provenanceStatus;
    private String provenanceContent;
}
