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

/**
 * PG 결제 요청 DTO
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "PG 결제 요청")
public class PgPaymentRequest implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "주문번호", example = "20251028O000001")
    @NotNull(message = "주문번호는 필수입니다.")
    private String ordNo;

    @Schema(description = "결제금액", example = "50000")
    @NotNull(message = "결제금액은 필수입니다.")
    private BigDecimal amount;

    @Schema(description = "주문명", example = "화장품 외 2건")
    @NotNull(message = "주문명은 필수입니다.")
    private String orderName;

    @Schema(description = "고객명", example = "홍길동")
    private String customerName;

    @Schema(description = "고객 이메일", example = "test@example.com")
    private String customerEmail;

    @Schema(description = "고객 전화번호", example = "01012345678")
    private String customerPhone;

    @Schema(description = "성공 URL", example = "http://localhost:3000/order/success")
    private String successUrl;

    @Schema(description = "실패 URL", example = "http://localhost:3000/order/fail")
    private String failUrl;
}
