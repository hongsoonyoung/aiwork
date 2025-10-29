package com.eclat.petal.payment.mapper;

import org.apache.ibatis.annotations.Mapper;

import java.util.Map;

/**
 * 결제 등록 Mapper
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Mapper
public interface PaymentTrxMapper {

    /**
     * 결제 기본 정보 등록
     * @param params 결제 정보
     * @return 등록 건수
     */
    int insertPaymentBase(Map<String, Object> params);

    /**
     * PG 정보 등록
     * @param params PG 정보
     * @return 등록 건수
     */
    int insertPgTransaction(Map<String, Object> params);
}
