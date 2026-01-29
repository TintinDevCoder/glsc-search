package com.dd.glsc.search.controller;

import com.dd.common.common.BaseResponse;
import com.dd.common.common.ErrorCode;
import com.dd.common.common.ResultUtils;
import com.dd.common.to.es.SkuEsModel;
import com.dd.common.utils.R;
import com.dd.glsc.search.service.ProductSaveService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/search/save")
public class ElasticSaveContoller {
    @Autowired
    ProductSaveService productSaveService;

    /**
     * 商品上架es
     * @param skuEsModels
     * @return
     */
    @PostMapping("/product")
    //@RequiresPermissions("product:spuinfo:list")
    public BaseResponse productStatusUp(@RequestBody List<SkuEsModel> skuEsModels){
        boolean b = false;
        try {
            b = productSaveService.productStatusUp(skuEsModels);
        } catch (IOException e) {
            log.error("es商品上架失败,es异常：{}", e);
            return ResultUtils.error(ErrorCode.ES_ERROR, "es商品上架失败,es异常");
        }
        if (b) {
            log.error("es商品上架部分失败,数据异常");
            return ResultUtils.error(ErrorCode.ES_ERROR, "es商品上架部分失败,数据异常");
        }
        return ResultUtils.success();
    }
}
