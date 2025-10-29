package com.eclat.petal.product.dto;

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
@Alias("ProductResponse")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductResponse implements Serializable {

    private static final long serialVersionUID = 1234567890123456789L;

    @Schema(description = "상품번호")
    private Long prodNo;

    @Schema(description = "상품명")
    private String prodNm;

    @Schema(description = "상품설명")
    private String prodDesc;

    @Schema(description = "상품이미지URL")
    private String prodImgUrl;

    @Schema(description = "상품카테고리코드")
    private String prodCtgrCd;

    @Schema(description = "판매상태코드", example = "10")
    private String saleStatCd;

    @Schema(description = "배송비")
    private BigDecimal dlvyFee;

    @Schema(description = "판매가격")
    private BigDecimal salePrc;

    @Schema(description = "원가격")
    private BigDecimal orgPrc;

    @Schema(description = "할인율")
    private BigDecimal dcRt;

    @Schema(description = "할인금액")
    private BigDecimal dcAmt;

    @Schema(description = "가용재고수량")
    private Integer availStkQty;
}
