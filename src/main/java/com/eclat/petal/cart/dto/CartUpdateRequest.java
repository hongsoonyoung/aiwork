package com.eclat.petal.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Alias("CartUpdateRequest")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartUpdateRequest implements Serializable {

    private static final long serialVersionUID = 1234567890123456790L;

    @Schema(description = "장바구니번호", example = "1", required = true)
    @NotNull(message = "장바구니번호는 필수입니다")
    private Long cartNo;

    @Schema(description = "장바구니수량", example = "2", required = true)
    @NotNull(message = "수량은 필수입니다")
    @Min(value = 1, message = "수량은 1 이상이어야 합니다")
    private Integer cartQty;
}
