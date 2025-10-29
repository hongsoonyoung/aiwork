package com.eclat.petal.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serial;
import java.io.Serializable;
import java.math.BigDecimal;

/**
 * PG 결제 응답 DTO
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "PG 결제 응답")
public class PgPaymentResponse implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "PG사 코드", example = "TOSS")
    private String pgCd;

    @Schema(description = "PG사명", example = "토스페이먼츠")
    private String pgNm;

    @Schema(description = "결제 키 (토스: paymentKey)", example = "tgen_...")
    private String paymentKey;

    @Schema(description = "주문번호", example = "20251028O000001")
    private String ordNo;

    @Schema(description = "결제 금액", example = "50000")
    private BigDecimal amount;

    @Schema(description = "결제 상태", example = "READY")
    private String status;

    @Schema(description = "승인 번호", example = "123456")
    private String approvalNo;

    @Schema(description = "PG 거래 ID", example = "tviva...")
    private String pgTxId;

    @Schema(description = "결제 방법", example = "카드")
    private String method;
}
