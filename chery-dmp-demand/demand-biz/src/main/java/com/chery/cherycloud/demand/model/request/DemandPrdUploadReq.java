package com.chery.cherycloud.demand.model.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

@Data
@Schema(description = "上传PRD请求")
public class DemandPrdUploadReq implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    private Long demandId;

    @NotBlank(message = "文件名不能为空")
    private String fileName;

    @NotNull(message = "文件大小不能为空")
    private Long fileSize;

    @NotBlank(message = "文件类型不能为空")
    private String fileType;

    @NotBlank(message = "文件URL不能为空")
    private String fileUrl;
}
