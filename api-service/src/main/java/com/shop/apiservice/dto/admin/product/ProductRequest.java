package com.shop.apiservice.dto.admin.product;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.shop.shopcommon.constant.AppConstants;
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
    @NotBlank(groups = OnCreate.class, message = "Tên không được để trống")
    @Size(min = 5, max = 200)
    private String name;

    @NotBlank(groups = OnCreate.class)
    @Pattern(regexp = AppConstants.SKU_REG, message = "SKU chỉ được chứa chữ hoa, số, gạch ngang và gạch dưới")
    private String sku;

    @NotNull(groups = OnCreate.class)
    @DecimalMin(value = "0.0", inclusive = false)
    private BigDecimal price;

    @NotBlank(groups = OnCreate.class, message = "Ảnh đại diện không được để trống")
    private String thumbnail;


    private String description;

    private List<String> productImgs;


    @JsonProperty("product_stock")
    @Min(0)
    private Integer productStock;

    @NotEmpty(groups = OnCreate.class, message = "Danh mục không được để trống")
    private Set<Long> categoryIds;

    @NotNull(groups = OnCreate.class, message = "Thương hiệu không được để trống")
    private Long brandId;

    @Range(min = 0, max = 1, message = "Trạng thái chỉ có thể là 0 (Ngừng bán) hoặc 1 (Đang bán)")
    private Integer status;

    public interface OnCreate {
    }

    public interface OnUpdate {
    }
}
