package com.api.app.dto.request.cart;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

/**
 * 장바구니 담기 요청 DTO
 * PRD 2.3.1 장바구니 담기 요구사항
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "장바구니 담기 요청")
public class CartAddRequest {

    @NotNull(message = "상품번호는 필수입니다")
    @Schema(description = "상품번호", example = "1", required = true)
    private Long prodNo;

    @NotNull(message = "수량은 필수입니다")
    @Min(value = 1, message = "수량은 1개 이상이어야 합니다")
    @Schema(description = "수량", example = "2", required = true)
    private Integer qty;
}
