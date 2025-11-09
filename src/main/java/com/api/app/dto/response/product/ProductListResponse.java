package com.api.app.dto.response.product;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * 상품 목록 조회 응답 DTO
 * PRD 2.2 메인페이지 요구사항
 */
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "상품 목록 응답")
public class ProductListResponse {

    @Schema(description = "상품번호", example = "1")
    private Long prodNo;

    @Schema(description = "상품명", example = "테스트 상품")
    private String prodNm;

    @Schema(description = "상품 이미지 URL", example = "https://unsplash.com/...")
    private String prodImgUrl;

    @Schema(description = "판매가", example = "25000")
    private BigDecimal salePrc;

    @Schema(description = "할인가", example = "20000")
    private BigDecimal dcPrc;

    @Schema(description = "재고수량", example = "50")
    private Integer stockQty;

    @Schema(description = "배송비", example = "3000")
    private BigDecimal dlvyFee;

    @Schema(description = "상품설명")
    private String prodDesc;

    @Schema(description = "재고부족여부 (10개 미만)", example = "false")
    private Boolean lowStock;

    @Schema(description = "품절여부", example = "false")
    private Boolean soldOut;
}
