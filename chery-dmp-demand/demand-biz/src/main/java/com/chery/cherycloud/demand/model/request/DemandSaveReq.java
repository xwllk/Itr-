package com.chery.cherycloud.demand.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.util.List;

@Data
@Schema(description = "保存需求请求")
public class DemandSaveReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private String demandCode;

    @NotBlank(message = "需求标题不能为空")
    private String demandTitle;

    @NotNull(message = "需求类型不能为空")
    private Integer demandType;

    @NotBlank(message = "业务域不能为空")
    private String busDomain;

    @NotBlank(message = "产品承载不能为空")
    private String prodBear;

    @NotNull(message = "产品经理不能为空")
    private Long pmId;

    @NotBlank(message = "需求方信息不能为空")
    private String demandParty;

    @NotNull(message = "优先级不能为空")
    private Integer priority;

    private String demandDesc;
    private String valueDesc;
    private String valueRecovery;
    private String fillDesc;

    @NotNull(message = "是否填报不能为空")
    private Integer isFill;

    @Valid
    private List<DemandIndexSaveReq> indexList;

    @Valid
    private List<DemandDimensionSaveReq> dimensionList;
}
