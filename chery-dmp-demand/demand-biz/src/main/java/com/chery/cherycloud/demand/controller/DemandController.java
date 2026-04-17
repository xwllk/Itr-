package com.chery.cherycloud.demand.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.chery.cherycloud.core.boot.ctrl.UShareController;
import com.chery.cherycloud.core.tool.api.R;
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
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/demand")
@Tag(name = "需求管理 - 需求管理", description = "需求管理功能")
public class DemandController extends UShareController {

    private final IDemandService demandService;

    @Operation(summary = "[PC 端]-保存需求")
    @PostMapping
    public R<Long> saveDemand(@Valid @RequestBody DemandSaveReq req) {
        return R.data(demandService.saveDemand(req));
    }

    @Operation(summary = "[PC 端]-更新需求")
    @PutMapping
    public R<Boolean> updateDemand(@Valid @RequestBody DemandUpdateReq req) {
        return R.data(demandService.updateDemand(req));
    }

    @Operation(summary = "[PC 端]-获取需求详情")
    @GetMapping("/{id}")
    public R<DemandVO> getDemandById(@PathVariable("id") Long id) {
        return R.data(demandService.getDemandById(id));
    }

    @Operation(summary = "[PC 端]-需求列表")
    @GetMapping
    public R<IPage<DemandVO>> listDemands(@Valid DemandPageReq req) {
        return R.data(demandService.listDemands(req));
    }

    @Operation(summary = "[PC 端]-需求确认")
    @PutMapping("/{id}/confirm")
    public R<Boolean> confirmDemand(@PathVariable("id") Long id, @Valid @RequestBody DemandConfirmReq req) {
        return R.data(demandService.confirmDemand(id, req));
    }

    @Operation(summary = "[PC 端]-保存指标")
    @PostMapping("/index")
    public R<Long> saveIndex(@Valid @RequestBody DemandIndexSaveReq req) {
        return R.data(demandService.saveIndex(req));
    }

    @Operation(summary = "[PC 端]-更新指标")
    @PutMapping("/index")
    public R<Boolean> updateIndex(@Valid @RequestBody DemandIndexUpdateReq req) {
        return R.data(demandService.updateIndex(req));
    }

    @Operation(summary = "[PC 端]-删除指标")
    @DeleteMapping("/index/{id}")
    public R<Boolean> deleteIndex(@PathVariable("id") Long id) {
        return R.data(demandService.deleteIndex(id));
    }

    @Operation(summary = "[PC 端]-指标列表")
    @GetMapping("/{demandId}/indexes")
    public R<IPage<DemandIndexVO>> listIndexes(@PathVariable("demandId") Long demandId, @Valid DemandIndexPageReq req) {
        return R.data(demandService.listIndexes(demandId, req));
    }

    @Operation(summary = "[PC 端]-保存维度")
    @PostMapping("/dimension")
    public R<Long> saveDimension(@Valid @RequestBody DemandDimensionSaveReq req) {
        return R.data(demandService.saveDimension(req));
    }

    @Operation(summary = "[PC 端]-更新维度")
    @PutMapping("/dimension")
    public R<Boolean> updateDimension(@Valid @RequestBody DemandDimensionUpdateReq req) {
        return R.data(demandService.updateDimension(req));
    }

    @Operation(summary = "[PC 端]-删除维度")
    @DeleteMapping("/dimension/{id}")
    public R<Boolean> deleteDimension(@PathVariable("id") Long id) {
        return R.data(demandService.deleteDimension(id));
    }

    @Operation(summary = "[PC 端]-维度列表")
    @GetMapping("/{demandId}/dimensions")
    public R<IPage<DemandDimensionVO>> listDimensions(@PathVariable("demandId") Long demandId, @Valid DemandDimensionPageReq req) {
        return R.data(demandService.listDimensions(demandId, req));
    }

    @Operation(summary = "[PC 端]-上传PRD")
    @PostMapping("/{demandId}/prd")
    public R<Long> uploadPrd(@PathVariable("demandId") Long demandId, @Valid @RequestBody DemandPrdUploadReq req) {
        return R.data(demandService.uploadPrd(demandId, req));
    }

    @Operation(summary = "[PC 端]-PRD列表")
    @GetMapping("/{demandId}/prds")
    public R<List<DemandPrdVO>> listPrds(@PathVariable("demandId") Long demandId, @Valid DemandPrdPageReq req) {
        return R.data(demandService.listPrds(demandId, req));
    }
}
