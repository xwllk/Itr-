package com.chery.cherycloud.demand.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@Schema(description = "需求视图对象")
public class DemandVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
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
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private List<DemandIndexVO> indexList;
    private List<DemandDimensionVO> dimensionList;
    private List<DemandPrdVO> prdList;
}
