package com.eclat.petal.cart.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.apache.ibatis.type.Alias;

import java.io.Serializable;

/**
 * 장바구니 담기 응답 DTO
 *
 * @author Claude
 * @version 1.0
 * @since 2025-11-02
 */
@Alias("CartAddResponse")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class CartAddResponse implements Serializable {

    private static final long serialVersionUID = 1234567890123456790L;

    @Schema(description = "장바구니번호", example = "1")
    private Long cartNo;
}
