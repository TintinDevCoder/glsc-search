package com.dd.glsc.search.service.Impl;

import cn.hutool.json.JSONUtil;
import com.dd.common.to.es.SkuEsModel;
import com.dd.glsc.search.config.ESConfig;
import com.dd.glsc.search.constant.EsConstant;
import com.dd.glsc.search.service.ProductSaveService;
import lombok.extern.slf4j.Slf4j;
import org.elasticsearch.action.bulk.BulkRequest;
import org.elasticsearch.action.bulk.BulkResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
@Service
@Slf4j
public class ProductSaveServiceImpl implements ProductSaveService {
    @Autowired
    RestHighLevelClient restHighLevelClient;
    /**
     * 商品上架
     * @param skuEsModels
     */
    @Override
    public boolean productStatusUp(List<SkuEsModel> skuEsModels) throws IOException {
        // 保存到es
        // 1.给es中建立索引。product，建立好映射关系
        // 2.保存数据到es
        BulkRequest bulkRequest = new BulkRequest();
        for (SkuEsModel skuEsModel : skuEsModels) {
            // 构建保存请求
            IndexRequest indexRequest = new IndexRequest(EsConstant.PRODUCT_INDEX);
            indexRequest.id(skuEsModel.getSkuId().toString());
            String jsonStr = JSONUtil.toJsonStr(skuEsModel);
            indexRequest.source(jsonStr, XContentType.JSON);
            bulkRequest.add(indexRequest);
        }
        // 执行批量保存
        BulkResponse bulk = restHighLevelClient.bulk(bulkRequest, ESConfig.COMMON_OPTIONS);
        // 如果批量错误
        boolean b = bulk.hasFailures();
        List<String> collects = Arrays.stream(bulk.getItems()).map(item -> item.getId()).collect(Collectors.toList());
        if (b) {
            log.error("商品上架错误：{}",collects);
        }
        log.debug("商品上架完成，返回数据：{}",collects);
        return b;
    }
}
