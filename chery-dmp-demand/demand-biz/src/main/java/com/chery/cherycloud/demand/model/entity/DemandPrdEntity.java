package com.chery.cherycloud.demand.model.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.chery.cherycloud.core.mp.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serial;
import java.time.LocalDateTime;

/**
 * PRD 文件实体。
 */
@Data
@TableName("demand_prd")
@EqualsAndHashCode(callSuper = true)
@Schema(description = "需求PRD实体")
public class DemandPrdEntity extends BaseEntity {

    @Serial
    private static final long serialVersionUID = 1L;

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
