package com.eclat.petal.member.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 배송지 요청 DTO
 * @author Claude
 * @version 1.0
 * @since 2025-10-29
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DeliveryAddressRequest {
    @NotBlank(message = "배송지명은 필수입니다")
    private String addrNm;      // 배송지명

    @NotBlank(message = "수령자명은 필수입니다")
    private String rcvrNm;      // 수령자명

    @NotBlank(message = "수령자 전화번호는 필수입니다")
    private String rcvrTel;     // 수령자전화번호

    @NotBlank(message = "우편번호는 필수입니다")
    private String addrZip;     // 우편번호

    @NotBlank(message = "기본주소는 필수입니다")
    private String addrBase;    // 기본주소

    private String addrDtl;     // 상세주소

    @NotNull(message = "기본배송지 여부는 필수입니다")
    private Boolean dfltYn;     // 기본배송지여부
}
