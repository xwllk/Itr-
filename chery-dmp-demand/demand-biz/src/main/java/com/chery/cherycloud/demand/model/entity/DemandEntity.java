package com.chery.cherycloud.demand.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.chery.cherycloud.core.tenant.mp.TenantEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;

/**
 * 需求实体。
 */
@Data
@TableName("demand")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "需求实体")
public class DemandEntity extends TenantEntity {

    @Serial
    private static final long serialVersionUID = 1L;

    private String demandCode;
    private String demandTitle;
    private Integer demandType;
    private String busDomain;
    private String prodBear;
    private Long pmId;
    private String pmName;
    private String demandParty;
    private Integer priority;
    private Integer currStatus;
    private String demandDesc;
    private String valueDesc;
    private String valueRecovery;
    private String fillDesc;
    private Integer isFill;
}
