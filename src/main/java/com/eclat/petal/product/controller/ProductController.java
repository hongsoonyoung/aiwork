package com.eclat.petal.product.controller;

import com.eclat.petal.common.dto.ApiResponse;
import com.eclat.petal.product.dto.ProductResponse;
import com.eclat.petal.product.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@RestController
@RequestMapping("/products")
@Slf4j
@RequiredArgsConstructor
@Tag(name = "상품 관리", description = "상품 조회 API")
public class ProductController {

    private final ProductService productService;

    @Operation(summary = "상품 목록 조회", description = "판매중인 상품 목록을 조회합니다")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = ProductResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "조회 실패"
            )
    })
    @GetMapping
    public ApiResponse<List<ProductResponse>> getProductList() {
        log.info("상품 목록 조회 API 호출");
        List<ProductResponse> products = productService.getProductList();
        return ApiResponse.success(products);
    }

    @Operation(summary = "상품 상세 조회", description = "상품 번호로 상품 정보를 조회합니다")
    @Parameter(name = "prodNo", description = "상품번호", required = true, example = "1")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(schema = @Schema(implementation = ProductResponse.class))
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "조회 실패"
            )
    })
    @GetMapping("/{prodNo}")
    public ApiResponse<ProductResponse> getProduct(@PathVariable Long prodNo) {
        log.info("상품 상세 조회 API 호출: prodNo={}", prodNo);
        ProductResponse product = productService.getProductByProdNo(prodNo);
        return ApiResponse.success(product);
    }
}
