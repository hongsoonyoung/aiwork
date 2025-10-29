package com.eclat.petal.order.dto;

import com.eclat.petal.cart.dto.CartResponse;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 주문서 정보 (배송지, 상품, 적립금, 결제금액)
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Alias("OrderSheetResponse")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderSheetResponse implements Serializable {

    private static final long serialVersionUID = 1234567890123456793L;

    // 배송지 정보
    @Schema(description = "회원번호")
    private Long mbrNo;

    @Schema(description = "회원명")
    private String mbrNm;

    @Schema(description = "배송지 주소")
    private String dlvyAddr;

    @Schema(description = "배송지 상세주소")
    private String dlvyAddrDtl;

    @Schema(description = "배송지 우편번호")
    private String dlvyZipCd;

    @Schema(description = "전화번호")
    private String telNo;

    // 상품 정보
    @Schema(description = "주문 상품 목록")
    private List<CartResponse> products;

    // 적립금 정보
    @Schema(description = "보유 적립금")
    private BigDecimal availPointAmt;

    // 결제 금액 정보
    @Schema(description = "상품 총 금액")
    private BigDecimal totalProdAmt;

    @Schema(description = "총 할인 금액")
    private BigDecimal totalDcAmt;

    @Schema(description = "총 배송비")
    private BigDecimal totalDlvyFee;

    @Schema(description = "최종 결제 금액")
    private BigDecimal finalPayAmt;
}
