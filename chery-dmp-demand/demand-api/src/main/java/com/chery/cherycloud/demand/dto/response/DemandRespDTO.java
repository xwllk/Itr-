package com.chery.cherycloud.demand.dto.response;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class DemandRespDTO implements Serializable {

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
    private List<DemandIndexRespDTO> indexList;
    private List<DemandDimensionRespDTO> dimensionList;
    private List<DemandPrdRespDTO> prdList;
}
