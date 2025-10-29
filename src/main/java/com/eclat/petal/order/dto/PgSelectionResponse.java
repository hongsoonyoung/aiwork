package com.eclat.petal.order.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;

/**
 * PG 선택 결과
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Alias("PgSelectionResponse")
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PgSelectionResponse implements Serializable {

    private static final long serialVersionUID = 1234567890123456794L;

    @Schema(description = "선택된 PG 코드", example = "PG001")
    private String pgCd;

    @Schema(description = "PG명", example = "토스페이먼츠")
    private String pgNm;

    @Schema(description = "PG 가맹점 ID")
    private String pgMrchId;

    @Schema(description = "PG API 키")
    private String pgApiKey;
}
