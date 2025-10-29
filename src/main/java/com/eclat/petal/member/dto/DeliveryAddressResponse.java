package com.eclat.petal.member.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 배송지 응답 DTO
 * @author Claude
 * @version 1.0
 * @since 2025-10-29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAddressResponse {
    private Long mbrNo;         // 회원번호
    private Integer addrSeq;    // 배송지순번
    private String addrNm;      // 배송지명
    private String rcvrNm;      // 수령자명
    private String rcvrTel;     // 수령자전화번호
    private String addrZip;     // 우편번호
    private String addrBase;    // 기본주소
    private String addrDtl;     // 상세주소
    private String dfltYn;      // 기본배송지여부
}
