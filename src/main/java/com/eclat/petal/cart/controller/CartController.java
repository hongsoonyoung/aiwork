package com.eclat.petal.cart.controller;

import com.eclat.petal.cart.dto.CartAddRequest;
import com.eclat.petal.cart.dto.CartAddResponse;
import com.eclat.petal.cart.dto.CartResponse;
import com.eclat.petal.cart.dto.CartUpdateRequest;
import com.eclat.petal.cart.service.CartService;
import com.eclat.petal.common.dto.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@RestController
@RequestMapping("/cart")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "장바구니 관리", description = "장바구니 API")
public class CartController {

    private final CartService cartService;

    @Operation(summary = "장바구니 담기", description = "상품을 장바구니에 담습니다 (로그인 필요)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "담기 성공",
                    content = @Content(schema = @Schema(implementation = CartAddResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @PostMapping
    public ApiResponse<CartAddResponse> addCart(
            @RequestBody @Valid CartAddRequest request,
            Authentication authentication
    ) {
        Long mbrNo = Long.parseLong(authentication.getName());
        log.info("장바구니 담기 API 호출: mbrNo={}, prodNo={}", mbrNo, request.getProdNo());

        Long cartNo = cartService.addCart(mbrNo, request);
        CartAddResponse response = new CartAddResponse(cartNo);
        return ApiResponse.success(response);
    }

    @Operation(summary = "장바구니 목록 조회", description = "회원의 장바구니 목록을 조회합니다 (로그인 필요)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = CartResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @GetMapping
    public ApiResponse<List<CartResponse>> getCartList(Authentication authentication) {
        Long mbrNo = Long.parseLong(authentication.getName());
        log.info("장바구니 목록 조회 API 호출: mbrNo={}", mbrNo);

        List<CartResponse> cartList = cartService.getCartList(mbrNo);
        return ApiResponse.success(cartList);
    }

    @Operation(summary = "장바구니 수량 변경", description = "장바구니 상품의 수량을 변경합니다 (로그인 필요)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "수정 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @PutMapping
    public ApiResponse<Void> updateCartQty(
            @RequestBody @Valid CartUpdateRequest request,
            Authentication authentication
    ) {
        Long mbrNo = Long.parseLong(authentication.getName());
        log.info("장바구니 수량 변경 API 호출: mbrNo={}, cartNo={}", mbrNo, request.getCartNo());

        cartService.updateCartQty(mbrNo, request);
        return ApiResponse.success(null);
    }

    @Operation(summary = "장바구니 삭제", description = "장바구니 항목을 삭제합니다 (로그인 필요)")
    @Parameter(name = "cartNo", description = "장바구니번호", required = true, example = "1")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "삭제 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @DeleteMapping("/{cartNo}")
    public ApiResponse<Void> deleteCart(
            @PathVariable Long cartNo,
            Authentication authentication
    ) {
        Long mbrNo = Long.parseLong(authentication.getName());
        log.info("장바구니 삭제 API 호출: mbrNo={}, cartNo={}", mbrNo, cartNo);

        cartService.deleteCart(mbrNo, cartNo);
        return ApiResponse.success(null);
    }

    @Operation(summary = "장바구니 여러 건 삭제", description = "선택한 장바구니 항목들을 삭제합니다 (로그인 필요)")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "삭제 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @DeleteMapping
    public ApiResponse<Void> deleteCartList(
            @RequestParam List<Long> cartNos,
            Authentication authentication
    ) {
        Long mbrNo = Long.parseLong(authentication.getName());
        log.info("장바구니 여러 건 삭제 API 호출: mbrNo={}, count={}", mbrNo, cartNos.size());

        cartService.deleteCartList(mbrNo, cartNos);
        return ApiResponse.success(null);
    }
}
