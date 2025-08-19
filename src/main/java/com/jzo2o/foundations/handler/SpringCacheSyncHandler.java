package com.jzo2o.foundations.handler;

import com.jzo2o.api.foundations.dto.response.RegionSimpleResDTO;
import com.jzo2o.foundations.constants.RedisConstants;
import com.jzo2o.foundations.model.dto.response.ServeAggregationSimpleResDTO;
import com.jzo2o.foundations.service.HomeService;
import com.jzo2o.foundations.service.IRegionService;
import com.jzo2o.foundations.service.IServeTypeService;
import com.xxl.job.core.handler.annotation.XxlJob;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import javax.annotation.Resource;
import java.util.List;

/**
 * springCache缓存同步任务
 *
 * @author itcast
 * @create 2023/8/15 18:14
 **/
@Slf4j
@Component
public class SpringCacheSyncHandler {
    @Resource
    private IRegionService regionService;

    @Resource
    private RedisTemplate redisTemplate;

    @Resource
    private HomeService homeService;

    @Resource
    private IServeTypeService serveTypeService;
    /**
     * 已启用区域缓存更新
     * 每日凌晨1点执行
     */
    @XxlJob(value = "activeRegionCacheSync")
    public void activeRegionCacheSync() {
        log.info(">>>>>>>>开始进行缓存同步，更新已启用区域");
        //1.清理缓存
        String key = RedisConstants.CacheName.JZ_CACHE + "::ACTIVE_REGIONS";
        redisTemplate.delete(key);

        //2.刷新缓存
        regionService.queryActiveRegionListCache();
        log.info(">>>>>>>>更新已启用区域完成");

        //查询已开通服务区域列表
        List<RegionSimpleResDTO> regionSimpleResDTOS = regionService.queryActiveRegionList();
        //遍历
        for (RegionSimpleResDTO regionSimpleResDTO : regionSimpleResDTOS) {
            //获取id
            Long id = regionSimpleResDTO.getId();
            //删除缓存
            redisTemplate.delete(RedisConstants.CacheName.SERVE_ICON + "::" + id);
            //更新区域下的服务图标缓存
            homeService.queryServeIconCategoryByRegionIdCache(id);
        }
        //更新区域下的服务类型缓存
        for (RegionSimpleResDTO regionSimpleResDTO : regionSimpleResDTOS) {
            //获取id
            Long id = regionSimpleResDTO.getId();
            //删除缓存
            redisTemplate.delete(RedisConstants.CacheName.SERVE_TYPE + "::" + id);
            //更新区域下的服务图标缓存
            serveTypeService.queryServeTypeListByRegionId(id);
        }

        //更新区域下热门服务缓存
        for (RegionSimpleResDTO regionSimpleResDTO : regionSimpleResDTOS) {
            //获取id
            Long id = regionSimpleResDTO.getId();
            //删除缓存
            redisTemplate.delete(RedisConstants.CacheName.HOT_SERVE + "::" + id);
            //更新区域下热门服务缓存
            homeService.queryhotServeListByRegionIdCache(id);
        }

        //更新热门服务的服务项信息和服务信息
        for (RegionSimpleResDTO regionSimpleResDTO : regionSimpleResDTOS){
            Long id = regionSimpleResDTO.getId();
            List<ServeAggregationSimpleResDTO> serveAggregationSimpleResDTOS = homeService.queryhotServeListByRegionIdCache(id);
            for (ServeAggregationSimpleResDTO serveAggregationSimpleResDTO : serveAggregationSimpleResDTOS) {
                Long serveItemId = serveAggregationSimpleResDTO.getServeItemId();
                Long serveId = serveAggregationSimpleResDTO.getId();
                redisTemplate.delete(RedisConstants.CacheName.SERVE + "::" + serveId);
                redisTemplate.delete(RedisConstants.CacheName.SERVE_ITEM + "::" + serveItemId);
                homeService.serveDetail(serveId);
            }

        }





    }


}