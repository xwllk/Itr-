package com.chery.cherycloud.demand.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "需求确认请求")
public class DemandConfirmReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @NotNull(message = "需求ID不能为空")
    private Long id;
}
