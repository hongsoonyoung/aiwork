package com.api.app.service.order;

import com.api.app.enums.PAY005;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * PG 선택 Service
 * 프론트엔드가 결제 전에 사용할 PG를 선택하기 위해 호출합니다.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class PgSelectionService {

    /**
     * 가중치 기반 PG 선택
     * 프론트엔드가 결제하기 전에 어떤 PG를 사용할지 결정합니다.
     */
    public PgSelectionResponse selectPg() {
        PAY005 selectedPg = PAY005.selectByWeight();
        log.info("PG 선택: {}, weight={}", selectedPg.getDescription(), selectedPg.getWeight());

        return PgSelectionResponse.builder()
                .pgCd(selectedPg.getCode())
                .pgNm(selectedPg.getDescription())
                .weight(selectedPg.getWeight())
                .build();
    }

    /**
     * PG 선택 응답 DTO
     */
    @lombok.Getter
    @lombok.Builder
    @lombok.NoArgsConstructor
    @lombok.AllArgsConstructor
    public static class PgSelectionResponse {
        private String pgCd;      // PG사 코드
        private String pgNm;      // PG사 명
        private Integer weight;   // 가중치
    }
}
