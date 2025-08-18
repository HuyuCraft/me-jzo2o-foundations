package com.jzo2o.foundations.controller.consumer;


import com.jzo2o.foundations.model.dto.response.ServeTypeListArrayDTO;
import com.jzo2o.foundations.service.IServeTypeService;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.List;

/**
 * <p>
 * 区域表 前端控制器
 * </p>
 *
 * @author itcast
 * @since 2023-07-03
 */
@RestController("consumerServeController")
@RequestMapping("/customer/serve")
@ApiOperation("用户端 -服务缓存 ")
public class ServeController {
    @Resource
    private IServeTypeService serveTypeService;

    @GetMapping("/serveTypeList")
    @ApiOperation("服务类型列表")
    @ApiImplicitParam(name = "regionId", value = "区域id", required = true, dataTypeClass = Long.class)
    public List<ServeTypeListArrayDTO> serveTypeList(@RequestParam("regionId") Long regionId) {
        List<ServeTypeListArrayDTO> serveTypeList = serveTypeService.queryServeTypeListByRegionId(regionId);
        return serveTypeList;
    }

}
