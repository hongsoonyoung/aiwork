package com.eclat.petal.member.mapper;

import com.eclat.petal.member.dto.DeliveryAddressResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;
import java.util.Map;

/**
 * 배송지 Mapper
 * @author Claude
 * @version 1.0
 * @since 2025-10-29
 */
@Mapper
public interface DeliveryAddressMapper {

    /**
     * 회원 배송지 목록 조회
     */
    List<DeliveryAddressResponse> selectAddressList(@Param("mbrNo") Long mbrNo);

    /**
     * 기본 배송지 조회
     */
    DeliveryAddressResponse selectDefaultAddress(@Param("mbrNo") Long mbrNo);

    /**
     * 배송지 상세 조회
     */
    DeliveryAddressResponse selectAddress(@Param("mbrNo") Long mbrNo, @Param("addrSeq") Integer addrSeq);

    /**
     * 배송지 추가
     */
    void insertAddress(Map<String, Object> params);

    /**
     * 배송지 수정
     */
    void updateAddress(Map<String, Object> params);

    /**
     * 배송지 삭제
     */
    void deleteAddress(@Param("mbrNo") Long mbrNo, @Param("addrSeq") Integer addrSeq);

    /**
     * 기본 배송지 해제 (다른 배송지들의 DFLT_YN을 N으로 변경)
     */
    void clearDefaultAddress(@Param("mbrNo") Long mbrNo);

    /**
     * 기본 배송지로 설정
     */
    void setDefaultAddress(@Param("mbrNo") Long mbrNo, @Param("addrSeq") Integer addrSeq);

    /**
     * 다음 배송지 순번 조회
     */
    Integer selectNextAddrSeq(@Param("mbrNo") Long mbrNo);
}
