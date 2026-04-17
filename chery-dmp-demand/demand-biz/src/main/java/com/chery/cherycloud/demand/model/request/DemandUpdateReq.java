package com.chery.cherycloud.demand.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "更新需求请求")
public class DemandUpdateReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "需求ID不能为空")
    private Long id;

    private String demandTitle;
    private Integer demandType;
    private String busDomain;
    private String prodBear;
    private Long pmId;
    private String demandParty;
    private Integer priority;
    private String demandDesc;
    private String valueDesc;
    private String valueRecovery;
    private String fillDesc;
    private Integer isFill;
}
