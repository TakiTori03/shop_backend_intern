package com.shop.searchservice.grpc;

import com.shop.searchservice.service.ProductSearchService;
import com.shop.shopcommon.dto.search.ProductSearchDTO;
import com.shop.shopcommon.grpc.ProductGrpcDTO;
import com.shop.shopcommon.grpc.ProductSearchRequest;
import com.shop.shopcommon.grpc.ProductSearchResponse;
import com.shop.shopcommon.grpc.ProductSearchServiceGrpc;
import io.grpc.stub.StreamObserver;
import lombok.RequiredArgsConstructor;
import org.lognet.springboot.grpc.GRpcService;
import org.springframework.data.domain.Page;

import java.util.List;

@GRpcService
@RequiredArgsConstructor
public class ProductGrpcServerService extends ProductSearchServiceGrpc.ProductSearchServiceImplBase {

    private final ProductSearchService productSearchService;

    public void searchProducts(ProductSearchRequest request, StreamObserver<ProductSearchResponse> responseObserver) {
        Page<ProductSearchDTO> pageResult = productSearchService.getAllProducts(request.getPage(), request.getSize(), request.getFilter(),
                request.getSort(), request.getQ(), request.getSaleable(), request.getNewable());
        ProductSearchResponse response = ProductSearchResponse.newBuilder()
                .addAllProducts(pageResult.getContent().stream().map(this::toGrpcDto).toList())
                .setPageNumber(pageResult.getNumber() + 1)
                .setPageSize(pageResult.getSize())
                .setTotalElements(pageResult.getTotalElements())
                .setTotalPages(pageResult.getTotalPages())
                .setIsLast(pageResult.isLast())
                .build();

        responseObserver.onNext(response);
        responseObserver.onCompleted();
    }


    private ProductGrpcDTO toGrpcDto(ProductSearchDTO dto) {
        return ProductGrpcDTO.newBuilder()
                .setId(dto.getId())
                .setName(dto.getName())
                .setSlug(dto.getSlug())
                .setPrice(dto.getPrice().doubleValue())
                .setBrand(dto.getBrand())
                .addAllCategories(dto.getCategories() != null ? dto.getCategories() : List.of())
                .setThumbnail(dto.getThumbnail())
                .setViewCount(dto.getViewCount())
                .setStatus(dto.getStatus())
                .setCreatedAt(dto.getCreatedAt().toString())
                .build();
    }
}
