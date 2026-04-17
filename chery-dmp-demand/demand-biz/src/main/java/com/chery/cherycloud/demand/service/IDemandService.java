package com.chery.cherycloud.demand.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chery.cherycloud.core.mp.service.UShareService;
import com.chery.cherycloud.demand.model.entity.DemandEntity;
import com.chery.cherycloud.demand.model.request.DemandConfirmReq;
import com.chery.cherycloud.demand.model.request.DemandDimensionPageReq;
import com.chery.cherycloud.demand.model.request.DemandDimensionSaveReq;
import com.chery.cherycloud.demand.model.request.DemandDimensionUpdateReq;
import com.chery.cherycloud.demand.model.request.DemandIndexPageReq;
import com.chery.cherycloud.demand.model.request.DemandIndexSaveReq;
import com.chery.cherycloud.demand.model.request.DemandIndexUpdateReq;
import com.chery.cherycloud.demand.model.request.DemandPageReq;
import com.chery.cherycloud.demand.model.request.DemandPrdPageReq;
import com.chery.cherycloud.demand.model.request.DemandPrdUploadReq;
import com.chery.cherycloud.demand.model.request.DemandSaveReq;
import com.chery.cherycloud.demand.model.request.DemandUpdateReq;
import com.chery.cherycloud.demand.model.vo.DemandDimensionVO;
import com.chery.cherycloud.demand.model.vo.DemandIndexVO;
import com.chery.cherycloud.demand.model.vo.DemandPrdVO;
import com.chery.cherycloud.demand.model.vo.DemandVO;

import java.util.List;

public interface IDemandService extends UShareService<DemandEntity> {

    Long saveDemand(DemandSaveReq req);

    Boolean updateDemand(DemandUpdateReq req);

    DemandVO getDemandById(Long id);

    IPage<DemandVO> listDemands(DemandPageReq req);

    Boolean confirmDemand(Long id, DemandConfirmReq req);

    Long saveIndex(DemandIndexSaveReq req);

    Boolean updateIndex(DemandIndexUpdateReq req);

    Boolean deleteIndex(Long id);

    IPage<DemandIndexVO> listIndexes(Long demandId, DemandIndexPageReq req);

    Long saveDimension(DemandDimensionSaveReq req);

    Boolean updateDimension(DemandDimensionUpdateReq req);

    Boolean deleteDimension(Long id);

    IPage<DemandDimensionVO> listDimensions(Long demandId, DemandDimensionPageReq req);

    Long uploadPrd(Long demandId, DemandPrdUploadReq req);

    List<DemandPrdVO> listPrds(Long demandId, DemandPrdPageReq req);
}
