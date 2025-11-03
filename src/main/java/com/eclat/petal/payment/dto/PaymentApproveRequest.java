package com.eclat.petal.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 결제 승인 및 주문 생성 요청 DTO
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "결제 승인 및 주문 생성 요청")
public class PaymentApproveRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "PG 코드", example = "10")
    @NotNull(message = "PG 코드는 필수입니다.")
    private String pgCd;

    @Schema(description = "결제 키 (토스: paymentKey)", example = "tgen_...")
    @NotNull(message = "결제 키는 필수입니다.")
    private String paymentKey;

    @Schema(description = "주문번호", example = "20251028O000001")
    @NotNull(message = "주문번호는 필수입니다.")
    private String ordNo;

    @Schema(description = "결제 금액", example = "50000")
    @NotNull(message = "결제 금액은 필수입니다.")
    private String amount;

    // 주문 생성에 필요한 정보
    @Schema(description = "장바구니 번호 목록")
    @NotNull
    private List<Long> cartNos;

    @Schema(description = "수령인명")
    @NotNull
    private String rcvrNm;

    @Schema(description = "수령인 전화번호")
    @NotNull
    private String rcvrTelNo;

    @Schema(description = "배송지 주소")
    @NotNull
    private String dlvyAddr;

    @Schema(description = "배송지 상세주소")
    private String dlvyAddrDtl;

    @Schema(description = "배송지 우편번호")
    @NotNull
    private String dlvyZipCd;

    @Schema(description = "사용 적립금", example = "0")
    private BigDecimal usePointAmt;

    private String authToken;
    private String signature;
    private String txTid;
}
