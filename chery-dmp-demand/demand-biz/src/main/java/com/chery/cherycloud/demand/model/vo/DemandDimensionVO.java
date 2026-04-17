package com.chery.cherycloud.demand.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "需求维度视图对象")
public class DemandDimensionVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long demandId;
    private String dimName;
    private String dimDesc;
    private Integer provenanceStatus;
    private String provenanceContent;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
