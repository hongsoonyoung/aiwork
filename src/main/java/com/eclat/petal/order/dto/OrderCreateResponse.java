package com.eclat.petal.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 주문 생성 응답
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Alias("OrderCreateResponse")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderCreateResponse implements Serializable {

    private static final long serialVersionUID = 1234567890123456797L;

    @Schema(description = "주문번호")
    private String ordNo;

    @Schema(description = "최종 결제 금액")
    private BigDecimal finalPayAmt;

    @Schema(description = "주문 상태 코드")
    private String ordStatCd;

    @Schema(description = "주문 상태명")
    private String ordStatNm;
}
