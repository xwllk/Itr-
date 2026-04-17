package com.chery.cherycloud.demand.wrapper;

import com.chery.cherycloud.demand.dto.response.DemandDimensionRespDTO;
import com.chery.cherycloud.demand.dto.response.DemandIndexRespDTO;
import com.chery.cherycloud.demand.dto.response.DemandPrdRespDTO;
import com.chery.cherycloud.demand.dto.response.DemandRespDTO;
import com.chery.cherycloud.demand.model.vo.DemandDimensionVO;
import com.chery.cherycloud.demand.model.vo.DemandIndexVO;
import com.chery.cherycloud.demand.model.vo.DemandPrdVO;
import com.chery.cherycloud.demand.model.vo.DemandVO;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Component
public class DemandWrapper {

    public DemandRespDTO toRespDTO(DemandVO vo) {
        if (vo == null) {
            return null;
        }
        DemandRespDTO dto = new DemandRespDTO();
        BeanUtils.copyProperties(vo, dto);
        dto.setIndexList(toIndexList(vo.getIndexList()));
        dto.setDimensionList(toDimensionList(vo.getDimensionList()));
        dto.setPrdList(toPrdList(vo.getPrdList()));
        return dto;
    }

    private List<DemandIndexRespDTO> toIndexList(List<DemandIndexVO> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(item -> {
            DemandIndexRespDTO dto = new DemandIndexRespDTO();
            BeanUtils.copyProperties(item, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    private List<DemandDimensionRespDTO> toDimensionList(List<DemandDimensionVO> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(item -> {
            DemandDimensionRespDTO dto = new DemandDimensionRespDTO();
            BeanUtils.copyProperties(item, dto);
            return dto;
        }).collect(Collectors.toList());
    }

    private List<DemandPrdRespDTO> toPrdList(List<DemandPrdVO> list) {
        if (list == null || list.isEmpty()) {
            return Collections.emptyList();
        }
        return list.stream().map(item -> {
            DemandPrdRespDTO dto = new DemandPrdRespDTO();
            BeanUtils.copyProperties(item, dto);
            return dto;
        }).collect(Collectors.toList());
    }
}
