package com.api.app.dto.request.claim;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 주문취소 요청 DTO
 * PRD 2.5.3 주문취소 요구사항
 */
@Getter
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "주문취소 요청")
public class OrderCancelRequest {

    @NotBlank(message = "주문번호는 필수입니다")
    @Schema(description = "주문번호", example = "20251108O000001", required = true)
    private String ordNo;

    @NotEmpty(message = "취소할 상품을 선택해주세요")
    @Schema(description = "취소 상품 목록", required = true)
    private List<CancelProduct> cancelProducts;

    @Schema(description = "취소 사유", example = "단순변심")
    private String cancelReason;

    /**
     * 취소 상품 정보
     */
    @Getter
    @NoArgsConstructor
    @AllArgsConstructor
    @Schema(description = "취소 상품 정보")
    public static class CancelProduct {
        @NotNull(message = "주문상세순번은 필수입니다")
        @Schema(description = "주문상세순번", example = "1", required = true)
        private Integer ordDtlSeq;

        @NotNull(message = "주문상품순번은 필수입니다")
        @Schema(description = "주문상품순번", example = "1", required = true)
        private String ordGoodsSeq;

        @NotNull(message = "취소수량은 필수입니다")
        @Min(value = 1, message = "취소수량은 1개 이상이어야 합니다")
        @Schema(description = "취소수량", example = "2", required = true)
        private Integer cancelQty;
    }
}
