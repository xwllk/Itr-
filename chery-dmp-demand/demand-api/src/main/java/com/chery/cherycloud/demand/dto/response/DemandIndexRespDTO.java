package com.chery.cherycloud.demand.dto.response;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class DemandIndexRespDTO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long demandId;
    private String indexName;
    private String indexDesc;
    private String indexDef;
    private String calcFormula;
    private String dimensions;
    private String caliber;
    private Integer provenanceStatus;
    private String provenanceContent;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
