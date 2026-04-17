package com.chery.cherycloud.demand.model.request;

import com.chery.cherycloud.core.mp.support.Query;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "维度分页请求")
public class DemandDimensionPageReq extends Query {

    private Long demandId;

    private Integer provenanceStatus;
}
