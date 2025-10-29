package com.eclat.petal.payment.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * PG 가중치 정보
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Alias("PgWeightResponse")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PgWeightResponse implements Serializable {

    private static final long serialVersionUID = 1234567890123456795L;

    @Schema(description = "PG코드", example = "PG001")
    private String pgCd;

    @Schema(description = "PG명", example = "토스페이먼츠")
    private String pgNm;

    @Schema(description = "가중치", example = "50")
    private BigDecimal wghtVal;

    @Schema(description = "PG 가맹점 ID")
    private String pgMrchId;

    @Schema(description = "PG API 키")
    private String pgApiKey;

    @Schema(description = "PG API URL")
    private String pgApiUrl;
}
