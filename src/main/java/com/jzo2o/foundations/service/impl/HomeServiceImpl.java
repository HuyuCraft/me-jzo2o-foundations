package com.jzo2o.foundations.service.impl;

import com.jzo2o.common.expcetions.CommonException;
import com.jzo2o.common.expcetions.ForbiddenOperationException;
import com.jzo2o.foundations.constants.RedisConstants;
import com.jzo2o.foundations.mapper.ServeMapper;
import com.jzo2o.foundations.model.dto.response.ServeCategoryResDTO;
import com.jzo2o.foundations.model.dto.response.ServeSimpleResDTO;
import com.jzo2o.foundations.service.HomeService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;

@Service
public class HomeServiceImpl implements HomeService {

    @Resource
    private ServeMapper serveMapper;

    @Override
    @Cacheable(value = RedisConstants.CacheName.SERVE_ICON, key ="#regionId" , cacheManager = RedisConstants.CacheManager.FOREVER)
    public List<ServeCategoryResDTO> queryServeIconCategoryByRegionIdCache(Long regionId) {
        //校验参数
        if (regionId == null){
            throw new ForbiddenOperationException("参数错误");
        }
        List<ServeCategoryResDTO> serveIconCategoryByRegionId = serveMapper.findServeIconCategoryByRegionId(regionId);
        //查询结果
        if (serveIconCategoryByRegionId == null){
            throw new CommonException("查询服务图标分类失败");
        }
        //取出前两个
        List<ServeCategoryResDTO> serveCategoryResDTOS = serveIconCategoryByRegionId.size() > 2 ?
                serveIconCategoryByRegionId.subList(0, 2):serveIconCategoryByRegionId;

        //遍历 每个元素取出前两项图标
        serveCategoryResDTOS.forEach(serveCategoryResDTO -> {
            List<ServeSimpleResDTO> serveSimpleResDTOS = serveCategoryResDTO.getServeResDTOList().size()>4?
                    serveCategoryResDTO.getServeResDTOList().subList(0, 4)
                    :serveCategoryResDTO.getServeResDTOList();
            serveCategoryResDTO.setServeResDTOList(serveSimpleResDTOS);
        });

        return new ArrayList<>(serveCategoryResDTOS);
    }
}
