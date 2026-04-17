package com.chery.cherycloud.demand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.chery.cherycloud.core.log.exception.ServiceException;
import com.chery.cherycloud.core.mp.service.impl.UShareServiceImpl;
import com.chery.cherycloud.core.secure.utils.AuthUtil;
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
import com.chery.cherycloud.demand.service.IDemandService;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DemandServiceImpl extends UShareServiceImpl<DemandMapper, DemandEntity> implements IDemandService {

    private final DemandIndexMapper demandIndexMapper;
    private final DemandDimensionMapper demandDimensionMapper;
    private final DemandPrdMapper demandPrdMapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveDemand(DemandSaveReq req) {
        DemandEntity entity = new DemandEntity();
        BeanUtils.copyProperties(req, entity);
        String demandCode = req.getDemandCode();
        if (StringUtils.isBlank(demandCode)) {
            demandCode = generateDemandCode(req.getBusDomain());
        }
        entity.setDemandCode(demandCode);
        entity.setPmName(resolveCurrentUsername());
        entity.setCurrStatus(DemandConstant.DEMAND_STATUS_DRAFT);
        entity.setStatus(DemandConstant.RECORD_ENABLED);
        entity.setIsDeleted(DemandConstant.NOT_DELETED);
        entity.setIsFill(Objects.requireNonNullElse(req.getIsFill(), DemandConstant.NO_FILL));
        save(entity);

        if (req.getIndexList() != null) {
            for (DemandIndexSaveReq indexReq : req.getIndexList()) {
                indexReq.setDemandId(entity.getId());
                saveIndex(indexReq);
            }
        }
        if (req.getDimensionList() != null) {
            for (DemandDimensionSaveReq dimensionReq : req.getDimensionList()) {
                dimensionReq.setDemandId(entity.getId());
                saveDimension(dimensionReq);
            }
        }
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateDemand(DemandUpdateReq req) {
        DemandEntity entity = getDemandOrThrow(req.getId());
        if (!Objects.equals(entity.getCurrStatus(), DemandConstant.DEMAND_STATUS_DRAFT)
            && !Objects.equals(entity.getCurrStatus(), DemandConstant.DEMAND_STATUS_REJECTED)) {
            throw new ServiceException("当前状态不允许编辑需求");
        }
        if (StringUtils.isNotBlank(req.getDemandTitle())) {
            entity.setDemandTitle(req.getDemandTitle());
        }
        if (req.getDemandType() != null) {
            entity.setDemandType(req.getDemandType());
        }
        if (StringUtils.isNotBlank(req.getBusDomain())) {
            entity.setBusDomain(req.getBusDomain());
        }
        if (StringUtils.isNotBlank(req.getProdBear())) {
            entity.setProdBear(req.getProdBear());
        }
        if (req.getPmId() != null) {
            entity.setPmId(req.getPmId());
            entity.setPmName(resolveCurrentUsername());
        }
        if (StringUtils.isNotBlank(req.getDemandParty())) {
            entity.setDemandParty(req.getDemandParty());
        }
        if (req.getPriority() != null) {
            entity.setPriority(req.getPriority());
        }
        if (req.getDemandDesc() != null) {
            entity.setDemandDesc(req.getDemandDesc());
        }
        if (req.getValueDesc() != null) {
            entity.setValueDesc(req.getValueDesc());
        }
        if (req.getValueRecovery() != null) {
            entity.setValueRecovery(req.getValueRecovery());
        }
        if (req.getFillDesc() != null) {
            entity.setFillDesc(req.getFillDesc());
        }
        if (req.getIsFill() != null) {
            entity.setIsFill(req.getIsFill());
        }
        return updateById(entity);
    }

    @Override
    public DemandVO getDemandById(Long id) {
        DemandEntity entity = getDemandOrThrow(id);
        DemandVO vo = toDemandVO(entity);
        vo.setIndexList(listIndexByDemandId(id));
        vo.setDimensionList(listDimensionByDemandId(id));
        vo.setPrdList(listPrdByDemandId(id));
        return vo;
    }

    @Override
    public IPage<DemandVO> listDemands(DemandPageReq req) {
        LambdaQueryWrapper<DemandEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DemandEntity::getIsDeleted, DemandConstant.NOT_DELETED)
            .like(StringUtils.isNotBlank(req.getDemandTitle()), DemandEntity::getDemandTitle, req.getDemandTitle())
            .eq(req.getDemandType() != null, DemandEntity::getDemandType, req.getDemandType())
            .eq(StringUtils.isNotBlank(req.getBusDomain()), DemandEntity::getBusDomain, req.getBusDomain())
            .eq(req.getCurrStatus() != null, DemandEntity::getCurrStatus, req.getCurrStatus())
            .ge(req.getStartTime() != null, DemandEntity::getCreateTime, req.getStartTime())
            .le(req.getEndTime() != null, DemandEntity::getCreateTime, req.getEndTime())
            .orderByDesc(DemandEntity::getCreateTime);
        return page(new Page<>(req.getCurrent(), req.getSize()), wrapper).convert(this::toDemandVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean confirmDemand(Long id, DemandConfirmReq req) {
        if (req != null && req.getId() != null && !Objects.equals(id, req.getId())) {
            throw new ServiceException("路径需求ID与请求体不一致");
        }
        DemandEntity entity = getDemandOrThrow(id);
        if (!Objects.equals(entity.getCurrStatus(), DemandConstant.DEMAND_STATUS_DRAFT)
            && !Objects.equals(entity.getCurrStatus(), DemandConstant.DEMAND_STATUS_REJECTED)) {
            throw new ServiceException("当前状态不允许确认需求");
        }
        if (StringUtils.isAnyBlank(entity.getDemandTitle(), entity.getBusDomain(), entity.getProdBear(), entity.getDemandParty(), entity.getDemandDesc())
            || entity.getDemandType() == null || entity.getPmId() == null || entity.getPriority() == null) {
            throw new ServiceException("需求基本信息未完善，请检查必填项");
        }
        if (listIndexByDemandId(id).isEmpty() || listDimensionByDemandId(id).isEmpty()) {
            throw new ServiceException("请先添加指标和维度");
        }
        entity.setCurrStatus(DemandConstant.DEMAND_STATUS_REVIEWING);
        return updateById(entity);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveIndex(DemandIndexSaveReq req) {
        getDemandOrThrow(req.getDemandId());
        DemandIndexEntity entity = new DemandIndexEntity();
        BeanUtils.copyProperties(req, entity);
        entity.setIsDeleted(DemandConstant.NOT_DELETED);
        demandIndexMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateIndex(DemandIndexUpdateReq req) {
        getDemandOrThrow(req.getDemandId());
        DemandIndexEntity entity = getDemandIndexOrThrow(req.getId());
        if (!Objects.equals(entity.getDemandId(), req.getDemandId())) {
            throw new ServiceException("指标与需求关联关系不匹配");
        }
        if (StringUtils.isNotBlank(req.getIndexName())) {
            entity.setIndexName(req.getIndexName());
        }
        if (req.getIndexDesc() != null) {
            entity.setIndexDesc(req.getIndexDesc());
        }
        if (req.getIndexDef() != null) {
            entity.setIndexDef(req.getIndexDef());
        }
        if (req.getCalcFormula() != null) {
            entity.setCalcFormula(req.getCalcFormula());
        }
        if (req.getDimensions() != null) {
            entity.setDimensions(req.getDimensions());
        }
        if (req.getCaliber() != null) {
            entity.setCaliber(req.getCaliber());
        }
        if (req.getProvenanceStatus() != null) {
            entity.setProvenanceStatus(req.getProvenanceStatus());
        }
        if (req.getProvenanceContent() != null) {
            entity.setProvenanceContent(req.getProvenanceContent());
        }
        return demandIndexMapper.updateById(entity) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteIndex(Long id) {
        DemandIndexEntity entity = getDemandIndexOrThrow(id);
        entity.setIsDeleted(DemandConstant.DELETED);
        return demandIndexMapper.updateById(entity) > 0;
    }

    @Override
    public IPage<DemandIndexVO> listIndexes(Long demandId, DemandIndexPageReq req) {
        getDemandOrThrow(demandId);
        LambdaQueryWrapper<DemandIndexEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DemandIndexEntity::getIsDeleted, DemandConstant.NOT_DELETED)
            .eq(DemandIndexEntity::getDemandId, demandId)
            .eq(req.getProvenanceStatus() != null, DemandIndexEntity::getProvenanceStatus, req.getProvenanceStatus())
            .orderByDesc(DemandIndexEntity::getCreateTime);
        return demandIndexMapper.selectPage(new Page<>(req.getCurrent(), req.getSize()), wrapper).convert(this::toDemandIndexVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveDimension(DemandDimensionSaveReq req) {
        getDemandOrThrow(req.getDemandId());
        DemandDimensionEntity entity = new DemandDimensionEntity();
        BeanUtils.copyProperties(req, entity);
        entity.setIsDeleted(DemandConstant.NOT_DELETED);
        demandDimensionMapper.insert(entity);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateDimension(DemandDimensionUpdateReq req) {
        getDemandOrThrow(req.getDemandId());
        DemandDimensionEntity entity = getDemandDimensionOrThrow(req.getId());
        if (!Objects.equals(entity.getDemandId(), req.getDemandId())) {
            throw new ServiceException("维度与需求关联关系不匹配");
        }
        if (StringUtils.isNotBlank(req.getDimName())) {
            entity.setDimName(req.getDimName());
        }
        if (req.getDimDesc() != null) {
            entity.setDimDesc(req.getDimDesc());
        }
        if (req.getProvenanceStatus() != null) {
            entity.setProvenanceStatus(req.getProvenanceStatus());
        }
        if (req.getProvenanceContent() != null) {
            entity.setProvenanceContent(req.getProvenanceContent());
        }
        return demandDimensionMapper.updateById(entity) > 0;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteDimension(Long id) {
        DemandDimensionEntity entity = getDemandDimensionOrThrow(id);
        entity.setIsDeleted(DemandConstant.DELETED);
        return demandDimensionMapper.updateById(entity) > 0;
    }

    @Override
    public IPage<DemandDimensionVO> listDimensions(Long demandId, DemandDimensionPageReq req) {
        getDemandOrThrow(demandId);
        LambdaQueryWrapper<DemandDimensionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DemandDimensionEntity::getIsDeleted, DemandConstant.NOT_DELETED)
            .eq(DemandDimensionEntity::getDemandId, demandId)
            .eq(req.getProvenanceStatus() != null, DemandDimensionEntity::getProvenanceStatus, req.getProvenanceStatus())
            .orderByDesc(DemandDimensionEntity::getCreateTime);
        return demandDimensionMapper.selectPage(new Page<>(req.getCurrent(), req.getSize()), wrapper).convert(this::toDemandDimensionVO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long uploadPrd(Long demandId, DemandPrdUploadReq req) {
        getDemandOrThrow(demandId);
        DemandPrdEntity entity = new DemandPrdEntity();
        BeanUtils.copyProperties(req, entity);
        entity.setDemandId(demandId);
        entity.setUploadUserId(resolveCurrentUserId());
        entity.setUploadUserName(resolveCurrentUsername());
        entity.setUploadTime(LocalDateTime.now());
        entity.setVersionNo(DemandConstant.DEFAULT_PRD_VERSION);
        entity.setIsDeleted(DemandConstant.NOT_DELETED);
        demandPrdMapper.insert(entity);
        return entity.getId();
    }

    @Override
    public List<DemandPrdVO> listPrds(Long demandId, DemandPrdPageReq req) {
        if (req != null && req.getDemandId() != null && !Objects.equals(demandId, req.getDemandId())) {
            throw new ServiceException("路径需求ID与查询参数不一致");
        }
        getDemandOrThrow(demandId);
        return listPrdByDemandId(demandId);
    }

    private DemandEntity getDemandOrThrow(Long id) {
        DemandEntity entity = getById(id);
        if (entity == null || Objects.equals(entity.getIsDeleted(), DemandConstant.DELETED)) {
            throw new ServiceException("需求不存在");
        }
        return entity;
    }

    private DemandIndexEntity getDemandIndexOrThrow(Long id) {
        DemandIndexEntity entity = demandIndexMapper.selectById(id);
        if (entity == null || Objects.equals(entity.getIsDeleted(), DemandConstant.DELETED)) {
            throw new ServiceException("指标不存在");
        }
        return entity;
    }

    private DemandDimensionEntity getDemandDimensionOrThrow(Long id) {
        DemandDimensionEntity entity = demandDimensionMapper.selectById(id);
        if (entity == null || Objects.equals(entity.getIsDeleted(), DemandConstant.DELETED)) {
            throw new ServiceException("维度不存在");
        }
        return entity;
    }

    private DemandVO toDemandVO(DemandEntity entity) {
        DemandVO vo = new DemandVO();
        BeanUtils.copyProperties(entity, vo);
        vo.setIndexList(Collections.emptyList());
        vo.setDimensionList(Collections.emptyList());
        vo.setPrdList(Collections.emptyList());
        return vo;
    }

    private DemandIndexVO toDemandIndexVO(DemandIndexEntity entity) {
        DemandIndexVO vo = new DemandIndexVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private DemandDimensionVO toDemandDimensionVO(DemandDimensionEntity entity) {
        DemandDimensionVO vo = new DemandDimensionVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private DemandPrdVO toDemandPrdVO(DemandPrdEntity entity) {
        DemandPrdVO vo = new DemandPrdVO();
        BeanUtils.copyProperties(entity, vo);
        return vo;
    }

    private List<DemandIndexVO> listIndexByDemandId(Long demandId) {
        LambdaQueryWrapper<DemandIndexEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DemandIndexEntity::getIsDeleted, DemandConstant.NOT_DELETED)
            .eq(DemandIndexEntity::getDemandId, demandId)
            .orderByAsc(DemandIndexEntity::getId);
        return demandIndexMapper.selectList(wrapper).stream().map(this::toDemandIndexVO).collect(Collectors.toList());
    }

    private List<DemandDimensionVO> listDimensionByDemandId(Long demandId) {
        LambdaQueryWrapper<DemandDimensionEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DemandDimensionEntity::getIsDeleted, DemandConstant.NOT_DELETED)
            .eq(DemandDimensionEntity::getDemandId, demandId)
            .orderByAsc(DemandDimensionEntity::getId);
        return demandDimensionMapper.selectList(wrapper).stream().map(this::toDemandDimensionVO).collect(Collectors.toList());
    }

    private List<DemandPrdVO> listPrdByDemandId(Long demandId) {
        LambdaQueryWrapper<DemandPrdEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DemandPrdEntity::getIsDeleted, DemandConstant.NOT_DELETED)
            .eq(DemandPrdEntity::getDemandId, demandId)
            .orderByDesc(DemandPrdEntity::getUploadTime);
        return demandPrdMapper.selectList(wrapper).stream().map(this::toDemandPrdVO).collect(Collectors.toList());
    }

    private String generateDemandCode(String busDomain) {
        String datePart = LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE);
        String prefix = DemandConstant.DEMAND_CODE_PREFIX + "-" + StringUtils.defaultIfBlank(busDomain, "GEN") + "-" + datePart + "-";
        LambdaQueryWrapper<DemandEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(DemandEntity::getIsDeleted, DemandConstant.NOT_DELETED)
            .likeRight(DemandEntity::getDemandCode, prefix)
            .orderByDesc(DemandEntity::getDemandCode);
        Page<DemandEntity> pageResult = baseMapper.selectPage(new Page<>(1, 1, false), wrapper);
        List<DemandEntity> records = pageResult == null ? Collections.emptyList() : pageResult.getRecords();
        int nextSeq = 1;
        if (records != null && !records.isEmpty()) {
            String latest = records.get(0).getDemandCode();
            nextSeq = Integer.parseInt(StringUtils.defaultIfBlank(StringUtils.substringAfterLast(latest, "-"), "0")) + 1;
        }
        return prefix + String.format("%03d", nextSeq);
    }

    private Long resolveCurrentUserId() {
        try {
            return AuthUtil.getUserId();
        } catch (Exception ex) {
            return 0L;
        }
    }

    private String resolveCurrentUsername() {
        try {
            return StringUtils.defaultIfBlank(AuthUtil.getUserName(), "system");
        } catch (Exception ex) {
            return "system";
        }
    }
}
