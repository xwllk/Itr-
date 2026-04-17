package com.chery.cherycloud.demand.feign;

import com.chery.cherycloud.demand.api.feign.IDemandFeignClient;
import com.chery.cherycloud.demand.dto.response.DemandRespDTO;
import com.chery.cherycloud.demand.service.IDemandService;
import com.chery.cherycloud.demand.wrapper.DemandWrapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
public class DemandFeignClientImpl implements IDemandFeignClient {

    private final IDemandService demandService;
    private final DemandWrapper demandWrapper;

    @Override
    @GetMapping("/feign/client/demand/{id}")
    public DemandRespDTO getById(@PathVariable("id") Long id) {
        return demandWrapper.toRespDTO(demandService.getDemandById(id));
    }
}
