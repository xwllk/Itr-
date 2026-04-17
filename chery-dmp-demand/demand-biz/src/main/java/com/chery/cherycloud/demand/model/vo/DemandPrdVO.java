package com.chery.cherycloud.demand.model.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Schema(description = "需求PRD视图对象")
public class DemandPrdVO implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long id;
    private Long demandId;
    private String fileName;
    private Long fileSize;
    private String fileType;
    private String fileUrl;
    private Long uploadUserId;
    private String uploadUserName;
    private LocalDateTime uploadTime;
    private String versionNo;
}
