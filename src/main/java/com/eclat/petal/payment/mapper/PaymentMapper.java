package com.eclat.petal.payment.mapper;

import com.eclat.petal.payment.dto.PgWeightResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Mapper
public interface PaymentMapper {

    /**
     * PG 가중치 조회 (현재 유효한 가중치)
     * @return PG 가중치 목록
     */
    List<PgWeightResponse> selectPgWeightList();

    /**
     * PG 가중치 조회 (Map 형식)
     * @return PG 가중치 목록
     */
    List<Map<String, Object>> selectPgWeights();

    /**
     * PG 정보 조회
     * @param pgCd PG 코드
     * @return PG 정보
     */
    Map<String, Object> selectPgInfo(@Param("pgCd") String pgCd);
}
