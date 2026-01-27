package com.shop.shopcommon.document;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Document(indexName = "products", createIndex = true)
@Setting(settingPath = "elasticsearch/settings.json")
@Getter
@Setter
public class ProductDocument {
    @Id
    private String id;

    @Field(type = FieldType.Text, analyzer = "vi_analyzer", searchAnalyzer = "vi_analyzer")
    private String name;

    @Field(type = FieldType.Keyword)
    private String slug;

    @Field(type = FieldType.Double)
    private BigDecimal price;

    @Field(type = FieldType.Keyword)
    private String brandName;

    @Field(type = FieldType.Keyword, index = false)
    private String thumbnail;

    @Field(type = FieldType.Keyword)
    private List<String> categories;

    @Field(type = FieldType.Long)
    private Long viewCount;

    @Field(type = FieldType.Integer)
    private Integer status;

    @Field(type = FieldType.Boolean)
    private boolean isDeleted = false;

    @Field(type = FieldType.Date, format = DateFormat.date_time)
    private Instant createdAt;
}
