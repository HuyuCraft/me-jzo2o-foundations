package com.jzo2o.foundations.model.dto.response;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
@ApiModel("服务类型列表响应值元素")
public class ServeTypeListArrayDTO {

    @ApiModelProperty("服务类型id")
    private Long serveTypeId;

    @ApiModelProperty("服务类型名称")
    private String serveTypeName;

    @ApiModelProperty("服务类型图片")
    private String serveTypeImg;

    @ApiModelProperty("服务类型排序字段")
    private Integer serveTypeSortNum;
}
