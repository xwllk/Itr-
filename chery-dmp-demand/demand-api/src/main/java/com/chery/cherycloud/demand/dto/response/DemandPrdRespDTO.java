package com.chery.cherycloud.demand.dto.response;

import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
public class DemandPrdRespDTO implements Serializable {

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
