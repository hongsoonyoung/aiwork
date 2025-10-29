package com.eclat.petal.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 주문 생성 요청
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Alias("OrderCreateRequest")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderCreateRequest implements Serializable {

    private static final long serialVersionUID = 1234567890123456796L;

    @Schema(description = "장바구니번호 목록", required = true)
    @NotNull(message = "장바구니번호 목록은 필수입니다")
    private List<Long> cartNos;

    @Schema(description = "배송지 주소")
    private String dlvyAddr;

    @Schema(description = "배송지 상세주소")
    private String dlvyAddrDtl;

    @Schema(description = "배송지 우편번호")
    private String dlvyZipCd;

    @Schema(description = "수령인명")
    private String rcvrNm;

    @Schema(description = "수령인 전화번호")
    private String rcvrTelNo;

    @Schema(description = "사용 적립금", example = "0")
    @Min(value = 0, message = "적립금은 0 이상이어야 합니다")
    private BigDecimal usePointAmt;

    @Schema(description = "카드 결제 금액")
    @Min(value = 0, message = "카드 결제 금액은 0 이상이어야 합니다")
    private BigDecimal cardPayAmt;

    @Schema(description = "PG 코드 (선택된 PG)")
    private String pgCd;

    @Schema(description = "PG 거래 ID (PG 인증 완료 후)")
    private String pgTrxId;
}
