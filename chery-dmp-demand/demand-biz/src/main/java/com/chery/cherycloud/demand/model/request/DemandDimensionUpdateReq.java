package com.chery.cherycloud.demand.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "更新维度请求")
public class DemandDimensionUpdateReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "维度ID不能为空")
    private Long id;

    @NotNull(message = "需求ID不能为空")
    private Long demandId;

    private String dimName;
    private String dimDesc;
    private Integer provenanceStatus;
    private String provenanceContent;
}
