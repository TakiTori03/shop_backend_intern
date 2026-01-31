package com.shop.searchservice.service.impl;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import com.shop.searchservice.service.ProductSearchService;
import com.shop.shopcommon.document.ProductDocument;
import com.shop.shopcommon.dto.search.ProductSearchDTO;
import com.shop.shopcommon.util.SortUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


@Service
@RequiredArgsConstructor
@Slf4j
public class ProductSearchImpl implements ProductSearchService {


    private final ElasticsearchOperations elasticsearchOperations;

    @Override
    public Page<ProductSearchDTO> getAllProducts(int page, int size, String filter, String sort, String q, boolean saleable, boolean newable) {

        //toa dynamic query

        //filter cac san pham chua softDelete
        var boolQuery = new BoolQuery.Builder()
                .filter(f -> f.term(t -> t.field("isDeleted").value(false)));

        if (saleable) {
            log.debug("saleable:{}", saleable);
            boolQuery.filter(f -> f.term(t -> t.field("status").value(1)));

        }

//        if (newable) {
//            Instant limitTime = Instant.now().minus(7, ChronoUnit.DAYS);
//
//            boolQuery.filter(f -> f.range(r -> r.field("createdAt").gte(JsonData.of(limitTime.toString()))));
//        }

        //filter
        if (StringUtils.hasText(filter)) {
            for (String p : filter.split(",")) {
                String[] kv = p.split(":");
                if (kv.length == 2) {
                    boolQuery.filter(f -> f.term(t -> t.field(kv[0].trim()).value(kv[1].trim())));
                }
            }
        }

        // query: Tìm kiếm đa trường (Name, Brand, Category)
        Query mainQuery;
        if (StringUtils.hasText(q)) {
            mainQuery = new MultiMatchQuery.Builder()
                    .query(q)
                    .fields("name^3", "brand^2", "categories")
                    .fuzziness("AUTO")
                    .type(TextQueryType.BestFields)
                    .build()._toQuery();
        } else {
            mainQuery = new MatchAllQuery.Builder().build()._toQuery();
        }
        boolQuery.must(mainQuery);

        // Scoring: Lay san pham uu tien moi nhat va co viewCount cao nhat
        var functionScore = FunctionScoreQuery.of(f -> f
                .query(boolQuery.build()._toQuery())
                .functions(fn -> fn.fieldValueFactor(fv -> fv
                        .field("viewCount")
                        .factor(0.1d)
                        .modifier(FieldValueFactorModifier.Log1p)
                        .missing(1.0d)))
                .boostMode(FunctionBoostMode.Multiply));


        //  Build Native Query
        Pageable pageable = PageRequest.of(page - 1, size);
        NativeQuery query = NativeQuery.builder()
                .withQuery(functionScore._toQuery())
                .withPageable(pageable)
                .withSort(StringUtils.hasText(sort)
                        ? SortUtil.parse(sort)
                        : Sort.by(Sort.Direction.DESC, "_score"))
                .build();

        SearchHits<ProductDocument> hits = elasticsearchOperations.search(query, ProductDocument.class);

        return new PageImpl<>(
                hits.stream().map(this::mapToResponse).toList(),
                pageable,
                hits.getTotalHits()
        );
    }


    private com.shop.shopcommon.dto.search.ProductSearchDTO mapToResponse(SearchHit<ProductDocument> hit) {
        ProductDocument doc = hit.getContent();
        return com.shop.shopcommon.dto.search.ProductSearchDTO.builder()
                .id(doc.getId())
                .name(doc.getName())
                .slug(doc.getSlug())
                .price(doc.getPrice())
                .brand(doc.getBrand())
                .categories(doc.getCategories())
                .viewCount(doc.getViewCount())
                .createdAt(doc.getCreatedAt())
                .status(doc.getStatus())
                .thumbnail(doc.getThumbnail())
                .build();
    }

}
