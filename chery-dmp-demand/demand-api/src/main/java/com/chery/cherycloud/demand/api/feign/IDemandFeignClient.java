package com.chery.cherycloud.demand.api.feign;

import com.chery.cherycloud.demand.dto.response.DemandRespDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "chery-dmp-demand", contextId = "demandFeignClient")
public interface IDemandFeignClient {

    @GetMapping("/feign/client/demand/{id}")
    DemandRespDTO getById(@PathVariable("id") Long id);
}
