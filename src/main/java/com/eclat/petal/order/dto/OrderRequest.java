package com.eclat.petal.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Alias("OrderRequest")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OrderRequest implements Serializable {

    private static final long serialVersionUID = 1234567890123456792L;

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

    @Schema(description = "결제 방법 코드", example = "10")
    @NotNull(message = "결제 방법은 필수입니다")
    private String payMthdCd;

    @Schema(description = "카드 결제 금액")
    @Min(value = 0, message = "카드 결제 금액은 0 이상이어야 합니다")
    private BigDecimal cardPayAmt;
}
