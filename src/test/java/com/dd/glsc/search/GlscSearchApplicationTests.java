package com.dd.glsc.search;

import cn.hutool.json.JSONUtil;
import com.dd.glsc.search.config.ESConfig;
import lombok.Data;
import lombok.ToString;
import org.elasticsearch.action.get.GetRequest;
import org.elasticsearch.action.get.GetResponse;
import org.elasticsearch.action.index.IndexRequest;
import org.elasticsearch.action.index.IndexResponse;
import org.elasticsearch.action.search.SearchRequest;
import org.elasticsearch.action.search.SearchResponse;
import org.elasticsearch.client.RestHighLevelClient;
import org.elasticsearch.common.xcontent.XContentType;
import org.elasticsearch.index.query.QueryBuilders;
import org.elasticsearch.search.SearchHit;
import org.elasticsearch.search.SearchHits;
import org.elasticsearch.search.aggregations.AggregationBuilders;
import org.elasticsearch.search.aggregations.Aggregations;
import org.elasticsearch.search.aggregations.bucket.terms.Terms;
import org.elasticsearch.search.aggregations.bucket.terms.TermsAggregationBuilder;
import org.elasticsearch.search.aggregations.metrics.Avg;
import org.elasticsearch.search.aggregations.metrics.AvgAggregationBuilder;
import org.elasticsearch.search.builder.SearchSourceBuilder;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.io.IOException;

@SpringBootTest
class GlscSearchApplicationTests {
    @Autowired
    private RestHighLevelClient restHighLevelClient;
    @Test
    void contextLoads() {
        System.out.println(restHighLevelClient);
    }
    @Data
    class User{
        private String username;
        private Integer age;
        private String gender;
    }
    @Test
    void esIndex() throws IOException {
        IndexRequest request = new IndexRequest("users");
        request.id("1");
        //request.source("username",");zhangsan","age",18,"gender","male");
        User user = new User();
        user.setUsername("zhangsan");
        user.setAge(18);
        user.setGender("male");
        String jsonStr = JSONUtil.toJsonStr(user);
        request.source(jsonStr, XContentType.JSON);

        // 同步执行保存操作
        IndexResponse indexResponse = restHighLevelClient.index(request, ESConfig.COMMON_OPTIONS);
        // 提取响应数据
        System.out.println(indexResponse);
    }

    @Test
    void esGet() throws IOException {
        GetRequest getRequest = new GetRequest(
                "users",
                "1");
        GetResponse getResponse = restHighLevelClient.get(getRequest, ESConfig.COMMON_OPTIONS);
        System.out.println(getResponse);
    }

    @Data
    @ToString
    class Account {
        private Integer account_number;
        private Integer balance;
        private String firstname;
        private String lastname;
        private Integer age;
        private String gender;
        private String address;
        private String employer;
        private String email;
        private String city;
        private String state;
    }

    @Test
    void esSearch() throws IOException{
        // 构造检索条件
        SearchSourceBuilder searchSourceBuilder = new SearchSourceBuilder();
        //searchSourceBuilder.query(QueryBuilders.matchAllQuery())
        searchSourceBuilder.query(QueryBuilders.matchQuery("address","mill"));

        // 按年龄的值分部进行聚合
        TermsAggregationBuilder ageAgg = AggregationBuilders.terms("ageAgg").field("age").size(10);
        searchSourceBuilder.aggregation(ageAgg);
        // 计算平均薪资
        AvgAggregationBuilder balanceAvg = AggregationBuilders.avg("balanceAvg").field("balance");
        searchSourceBuilder.aggregation(balanceAvg);

        System.out.println(searchSourceBuilder.toString());
        // 构造检索请求
        SearchRequest searchRequest = new SearchRequest();
        searchRequest.indices("bank");
        searchRequest.source(searchSourceBuilder);

        // 执行检索
        SearchResponse searchResponse = restHighLevelClient.search(searchRequest, ESConfig.COMMON_OPTIONS);
        // 结果转化为map
        // Map map = JSONUtil.toBean(searchResponse.toString(), Map.class);
        // 分析结果
        SearchHits hits = searchResponse.getHits();
        SearchHit[] searchHits = hits.getHits();
        for (SearchHit hit : searchHits) {
            // 转化为实体
            Account bean = JSONUtil.toBean(hit.getSourceAsString(), Account.class);
            System.out.println(bean);
            hit.getSourceAsMap();
        }
        // 获得分析数据
        Aggregations aggregations = searchResponse.getAggregations();
        Terms a1 = aggregations.get("ageAgg");
        for (Terms.Bucket bucket : a1.getBuckets()) {
            System.out.println("年龄："+bucket.getKeyAsString()+"，人数："+bucket.getDocCount());
        }
        Avg a2 = aggregations.get("balanceAvg");
        double value = a2.getValue();
        System.out.println("平均薪资："+value);
    }
}
