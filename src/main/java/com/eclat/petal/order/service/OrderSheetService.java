package com.eclat.petal.order.service;

import com.eclat.petal.order.dto.OrderSheetResponse;
import com.eclat.petal.order.dto.PgSelectionResponse;

import java.math.BigDecimal;
import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
public interface OrderSheetService {

    /**
     * 주문서 정보 조회
     * @param mbrNo 회원번호
     * @param cartNos 장바구니번호 목록
     * @return 주문서 정보
     */
    OrderSheetResponse getOrderSheet(Long mbrNo, List<Long> cartNos);

    /**
     * PG 선택 (가중치 기반 랜덤 선택)
     * @param payAmt 결제 금액
     * @return 선택된 PG 정보
     */
    PgSelectionResponse selectPg(BigDecimal payAmt);
}
