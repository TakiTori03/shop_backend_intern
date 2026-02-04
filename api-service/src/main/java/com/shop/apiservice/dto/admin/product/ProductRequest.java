package com.shop.apiservice.dto.admin.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shop.shopcommon.constant.AppConstants;
import com.shop.shopcommon.constant.MessageKeys;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.validator.constraints.Range;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductRequest {
    @NotBlank(groups = OnCreate.class, message = MessageKeys.NAME_REQUIRED)
    @Size(min = 5, max = 200)
    private String name;

    @NotBlank(groups = OnCreate.class, message = MessageKeys.SKU_REQUIRED)
    @Pattern(regexp = AppConstants.SKU_REG, message = MessageKeys.SKU_INVALID)
    private String sku;

    @NotNull(groups = OnCreate.class)
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;

    @NotBlank(groups = OnCreate.class)
    private String thumbnail;


    private String description;

    private List<String> productImgs;


    @JsonProperty("product_stock")
    @Min(0)
    private Integer productStock;

    @NotEmpty(groups = OnCreate.class, message = MessageKeys.CATEGORY_REQUIRED)
    private Set<Long> categoryIds;

    @NotNull(groups = OnCreate.class, message = MessageKeys.BRAND_REQUIRED)
    private Long brandId;

    @Range(min = 0, max = 1, message = MessageKeys.STATUS_INVALID)
    private Integer status;

    public interface OnCreate {
    }

    public interface OnUpdate {
    }
}
