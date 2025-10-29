package com.eclat.petal.product.service;

import com.eclat.petal.product.dto.ProductResponse;

import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
public interface ProductService {

    /**
     * 상품 목록 조회 (판매중인 상품만)
     * @return 상품 목록
     */
    List<ProductResponse> getProductList();

    /**
     * 상품 상세 조회
     * @param prodNo 상품번호
     * @return 상품 정보
     */
    ProductResponse getProductByProdNo(Long prodNo);
}
