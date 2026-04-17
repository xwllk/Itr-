package com.chery.cherycloud.demand.model.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.chery.cherycloud.core.mp.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 需求指标实体。
 */
@Data
@TableName("demand_index")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "需求指标实体")
public class DemandIndexEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long demandId;
    private String indexName;
    private String indexDesc;

    @TableField("index_definition")
    private String indexDef;

    private String calcFormula;
    private String dimensions;
    private String caliber;
    private Integer provenanceStatus;
    private String provenanceContent;
}
