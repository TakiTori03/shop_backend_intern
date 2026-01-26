package com.shop.searchservice.service.impl;

import co.elastic.clients.elasticsearch._types.query_dsl.*;
import com.shop.searchservice.document.ProductDocument;
import com.shop.searchservice.dto.ClientProductSearchResponse;
import com.shop.searchservice.service.ProductSearchService;
import com.shop.shopcommon.util.SortUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.client.elc.NativeQuery;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHit;
import org.springframework.data.elasticsearch.core.SearchHits;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;


@Service
@RequiredArgsConstructor
public class ProductSearchImpl implements ProductSearchService {

    private final ElasticsearchOperations elasticsearchOperations;

    @Override
    public Page<ClientProductSearchResponse> getAllProducts(int page, int size, String filter, String sort, String search, boolean saleable, boolean newable) {

        //toa dynamic query

        //filter cac san pham chua softDelete
        var boolQuery = new BoolQuery.Builder()
                .filter(f -> f.term(t -> t.field("isDeleted").value(false)));

        if (saleable) {
            boolQuery.filter(f -> f.term(t -> t.field("status").value(1)));
        }

        //filter theo brand hoac category name
        if (StringUtils.hasText(filter)) {
            // Ví dụ đơn giản: filter=brand:Sony
            String[] parts = filter.split(":");
            if (parts.length == 2) {
                boolQuery.filter(f -> f.term(t -> t.field(parts[0]).value(parts[1])));
            }
        }

        // Search: Tìm kiếm đa trường (Name, Brand, Category)
        if (StringUtils.hasText(search)) {
            boolQuery.must(m -> m.multiMatch(mm -> mm
                    .query(search)
                    .fields("name^3", "brandName^2", "categories") // Boosting: Tên quan trọng nhất
                    .fuzziness("AUTO")
                    .type(TextQueryType.BestFields)));
        }

        // Scoring: Lay san pham uu tien moi nhat va co viewCount cao nhat
        var functionScore = FunctionScoreQuery.of(f -> f
                .query(boolQuery.build()._toQuery())
                .functions(fn -> fn.fieldValueFactor(fv -> fv
                        .field("viewCount")
                        .factor(0.1d)
                        .modifier(FieldValueFactorModifier.Log1p)))
                .boostMode(FunctionBoostMode.Multiply));


        //  Build Native Query
        Pageable pageable = PageRequest.of(page, size);
        NativeQuery query = NativeQuery.builder()
                .withQuery(functionScore._toQuery())
                .withPageable(pageable)
                .withSort(SortUtil.parse(sort))
                .build();

        SearchHits<ProductDocument> hits = elasticsearchOperations.search(query, ProductDocument.class);

        return new PageImpl<>(
                hits.stream().map(this::mapToResponse).toList(),
                pageable,
                hits.getTotalHits()
        );
    }


    private ClientProductSearchResponse mapToResponse(SearchHit<ProductDocument> hit) {
        ProductDocument doc = hit.getContent();
        return ClientProductSearchResponse.builder()
                .id(doc.getId())
                .name(doc.getName())
                .slug(doc.getSlug())
                .price(doc.getPrice())
                .brandName(doc.getBrandName())
                .categories(doc.getCategories())
                .viewCount(doc.getViewCount())
                .build();
    }

}
