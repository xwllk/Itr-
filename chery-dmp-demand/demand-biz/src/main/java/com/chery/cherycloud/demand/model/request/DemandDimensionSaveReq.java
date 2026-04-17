package com.chery.cherycloud.demand.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "保存维度请求")
public class DemandDimensionSaveReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long demandId;

    @NotBlank(message = "维度名称不能为空")
    private String dimName;

    private String dimDesc;

    @NotNull(message = "探源状态不能为空")
    private Integer provenanceStatus;

    private String provenanceContent;
}
