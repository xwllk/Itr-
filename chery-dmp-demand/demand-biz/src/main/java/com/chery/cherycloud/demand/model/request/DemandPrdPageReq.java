package com.chery.cherycloud.demand.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "PRD查询请求")
public class DemandPrdPageReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long demandId;
}
