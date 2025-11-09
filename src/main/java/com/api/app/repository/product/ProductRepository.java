package com.api.app.repository.product;

import com.api.app.dto.response.product.ProductListResponse;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 상품 Repository (MyBatis Mapper)
 */
@Mapper
public interface ProductRepository {

    /**
     * 상품 목록 조회 (메인페이지용)
     */
    List<ProductListResponse> selectProductList();

    /**
     * 상품 상세 조회
     */
    ProductListResponse selectProductDetail(@Param("prodNo") Long prodNo);

    /**
     * 상품 가격 조회
     */
    BigDecimal selectProductPrice(@Param("prodNo") Long prodNo);

    /**
     * 상품 재고 조회
     */
    Integer selectProductStock(@Param("prodNo") Long prodNo);

    /**
     * 재고 차감
     */
    int decreaseStock(@Param("prodNo") Long prodNo, @Param("qty") Integer qty);

    /**
     * 재고 복원
     */
    int increaseStock(@Param("prodNo") Long prodNo, @Param("qty") Integer qty);
}
