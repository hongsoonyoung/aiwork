package com.eclat.petal.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Alias("CartResponse")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CartResponse implements Serializable {

    private static final long serialVersionUID = 1234567890123456791L;

    @Schema(description = "장바구니번호")
    private Long cartNo;

    @Schema(description = "회원번호")
    private Long mbrNo;

    @Schema(description = "상품번호")
    private Long prodNo;

    @Schema(description = "장바구니수량")
    private Integer cartQty;

    @Schema(description = "주문여부")
    private String ordYn;

    @Schema(description = "사용여부")
    private String useYn;

    // 상품 정보 (JOIN)
    @Schema(description = "상품명")
    private String prodNm;

    @Schema(description = "상품설명")
    private String prodDesc;

    @Schema(description = "상품이미지URL")
    private String prodImgUrl;

    @Schema(description = "판매가격")
    private BigDecimal salePrc;

    @Schema(description = "원가격")
    private BigDecimal orgPrc;

    @Schema(description = "할인율")
    private BigDecimal dcRt;

    @Schema(description = "할인금액")
    private BigDecimal dcAmt;

    @Schema(description = "배송비")
    private BigDecimal dlvyFee;

    @Schema(description = "가용재고수량")
    private Integer availStkQty;

    // 계산 필드
    @Schema(description = "상품 총 금액 (판매가격 * 수량)")
    private BigDecimal totalProdAmt;

    @Schema(description = "총 할인 금액 (할인금액 * 수량)")
    private BigDecimal totalDcAmt;
}
