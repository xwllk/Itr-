package com.chery.cherycloud.demand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.chery.cherycloud.core.log.exception.ServiceException;
import com.chery.cherycloud.demand.constant.DemandConstant;
import com.chery.cherycloud.demand.mapper.DemandDimensionMapper;
import com.chery.cherycloud.demand.mapper.DemandIndexMapper;
import com.chery.cherycloud.demand.mapper.DemandMapper;
import com.chery.cherycloud.demand.mapper.DemandPrdMapper;
import com.chery.cherycloud.demand.model.entity.DemandDimensionEntity;
import com.chery.cherycloud.demand.model.entity.DemandEntity;
import com.chery.cherycloud.demand.model.entity.DemandIndexEntity;
import com.chery.cherycloud.demand.model.entity.DemandPrdEntity;
import com.chery.cherycloud.demand.model.request.DemandConfirmReq;
import com.chery.cherycloud.demand.model.request.DemandPrdUploadReq;
import com.chery.cherycloud.demand.model.request.DemandSaveReq;
import com.chery.cherycloud.demand.model.request.DemandUpdateReq;
import com.chery.cherycloud.demand.model.vo.DemandVO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DemandServiceImplTest {

    @Mock
    private DemandMapper demandMapper;

    @Mock
    private DemandIndexMapper demandIndexMapper;

    @Mock
    private DemandDimensionMapper demandDimensionMapper;

    @Mock
    private DemandPrdMapper demandPrdMapper;

    @Spy
    @InjectMocks
    private DemandServiceImpl demandService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(demandService, "baseMapper", demandMapper);
    }

    @Test
    void saveDemand_shouldPopulateDefaultsAndReturnId() {
        DemandSaveReq req = buildSaveReq();
        req.setDemandCode("REQ-OA-20260417-001");
        doAnswer(invocation -> {
            DemandEntity entity = invocation.getArgument(0);
            entity.setId(100L);
            return true;
        }).when(demandService).save(any(DemandEntity.class));

        Long result = demandService.saveDemand(req);

        assertEquals(100L, result);
        ArgumentCaptor<DemandEntity> captor = ArgumentCaptor.forClass(DemandEntity.class);
        verify(demandService).save(captor.capture());
        DemandEntity saved = captor.getValue();
        assertEquals("REQ-OA-20260417-001", saved.getDemandCode());
        assertEquals(DemandConstant.DEMAND_STATUS_DRAFT, saved.getCurrStatus());
        assertEquals(DemandConstant.RECORD_ENABLED, saved.getStatus());
        assertEquals(DemandConstant.NOT_DELETED, saved.getIsDeleted());
        assertEquals(DemandConstant.NO_FILL, saved.getIsFill());
    }

    @Test
    void updateDemand_shouldThrowWhenStatusNotEditable() {
        DemandEntity entity = buildDemandEntity();
        entity.setCurrStatus(DemandConstant.DEMAND_STATUS_REVIEWING);
        when(demandMapper.selectById(1L)).thenReturn(entity);

        DemandUpdateReq req = new DemandUpdateReq();
        req.setId(1L);
        req.setDemandTitle("new title");

        ServiceException exception = assertThrows(ServiceException.class, () -> demandService.updateDemand(req));
        assertEquals("当前状态不允许编辑需求", exception.getMessage());
    }

    @Test
    void confirmDemand_shouldThrowWhenIndexesOrDimensionsMissing() {
        DemandEntity entity = buildDemandEntity();
        when(demandMapper.selectById(1L)).thenReturn(entity);
        when(demandIndexMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(Collections.emptyList());

        DemandConfirmReq req = new DemandConfirmReq();
        req.setId(1L);

        ServiceException exception = assertThrows(ServiceException.class, () -> demandService.confirmDemand(1L, req));
        assertEquals("请先添加指标和维度", exception.getMessage());
    }

    @Test
    void confirmDemand_shouldUpdateStatusWhenDataComplete() {
        DemandEntity entity = buildDemandEntity();
        when(demandMapper.selectById(1L)).thenReturn(entity);
        when(demandIndexMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(new DemandIndexEntity()));
        when(demandDimensionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(new DemandDimensionEntity()));
        doReturn(true).when(demandService).updateById(any(DemandEntity.class));

        DemandConfirmReq req = new DemandConfirmReq();
        req.setId(1L);

        Boolean result = demandService.confirmDemand(1L, req);

        assertTrue(result);
        assertEquals(DemandConstant.DEMAND_STATUS_REVIEWING, entity.getCurrStatus());
        verify(demandService).updateById(eq(entity));
    }

    @Test
    void getDemandById_shouldAssembleIndexesDimensionsAndPrds() {
        DemandEntity entity = buildDemandEntity();
        entity.setId(1L);
        when(demandMapper.selectById(1L)).thenReturn(entity);

        DemandIndexEntity index = new DemandIndexEntity();
        index.setId(11L);
        index.setDemandId(1L);
        index.setIndexName("销售额");
        when(demandIndexMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(index));

        DemandDimensionEntity dimension = new DemandDimensionEntity();
        dimension.setId(21L);
        dimension.setDemandId(1L);
        dimension.setDimName("区域");
        when(demandDimensionMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(dimension));

        DemandPrdEntity prd = new DemandPrdEntity();
        prd.setId(31L);
        prd.setDemandId(1L);
        prd.setFileName("prd.pdf");
        when(demandPrdMapper.selectList(any(LambdaQueryWrapper.class))).thenReturn(List.of(prd));

        DemandVO vo = demandService.getDemandById(1L);

        assertNotNull(vo);
        assertEquals(1, vo.getIndexList().size());
        assertEquals(1, vo.getDimensionList().size());
        assertEquals(1, vo.getPrdList().size());
        assertEquals("销售额", vo.getIndexList().get(0).getIndexName());
        assertEquals("区域", vo.getDimensionList().get(0).getDimName());
        assertEquals("prd.pdf", vo.getPrdList().get(0).getFileName());
    }

    @Test
    void uploadPrd_shouldFillDefaultFieldsBeforeInsert() {
        DemandEntity entity = buildDemandEntity();
        entity.setId(1L);
        when(demandMapper.selectById(1L)).thenReturn(entity);
        doAnswer(invocation -> {
            DemandPrdEntity prdEntity = invocation.getArgument(0);
            prdEntity.setId(88L);
            return 1;
        }).when(demandPrdMapper).insert(any(DemandPrdEntity.class));

        DemandPrdUploadReq req = new DemandPrdUploadReq();
        req.setFileName("prd.pdf");
        req.setFileSize(1024L);
        req.setFileType("application/pdf");
        req.setFileUrl("/files/prd.pdf");

        Long result = demandService.uploadPrd(1L, req);

        assertEquals(88L, result);
        ArgumentCaptor<DemandPrdEntity> captor = ArgumentCaptor.forClass(DemandPrdEntity.class);
        verify(demandPrdMapper).insert(captor.capture());
        DemandPrdEntity saved = captor.getValue();
        assertEquals(1L, saved.getDemandId());
        assertEquals(DemandConstant.DEFAULT_PRD_VERSION, saved.getVersionNo());
        assertEquals(DemandConstant.NOT_DELETED, saved.getIsDeleted());
        assertFalse(saved.getUploadTime() == null);
    }

    private DemandSaveReq buildSaveReq() {
        DemandSaveReq req = new DemandSaveReq();
        req.setDemandTitle("报表需求");
        req.setDemandType(1);
        req.setBusDomain("OA");
        req.setProdBear("数据中台");
        req.setPmId(1001L);
        req.setDemandParty("业务部");
        req.setPriority(1);
        req.setDemandDesc("开发数据报表");
        req.setIsFill(0);
        return req;
    }

    private DemandEntity buildDemandEntity() {
        DemandEntity entity = new DemandEntity();
        entity.setId(1L);
        entity.setDemandTitle("报表需求");
        entity.setDemandType(1);
        entity.setBusDomain("OA");
        entity.setProdBear("数据中台");
        entity.setPmId(1001L);
        entity.setDemandParty("业务部");
        entity.setPriority(1);
        entity.setDemandDesc("开发数据报表");
        entity.setCurrStatus(DemandConstant.DEMAND_STATUS_DRAFT);
        entity.setIsDeleted(DemandConstant.NOT_DELETED);
        return entity;
    }
}
