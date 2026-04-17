package com.chery.cherycloud.demand.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "保存指标请求")
public class DemandIndexSaveReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long demandId;

    @NotBlank(message = "指标名称不能为空")
    private String indexName;

    private String indexDesc;
    private String indexDef;
    private String calcFormula;
    private String dimensions;
    private String caliber;

    @NotNull(message = "探源状态不能为空")
    private Integer provenanceStatus;

    private String provenanceContent;
}
