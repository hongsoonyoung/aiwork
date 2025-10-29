package com.eclat.petal.product.mapper;

import com.eclat.petal.product.dto.ProductResponse;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * @author Claude
 * @version 1.0
 * @since 2025-10-28
 */
@Mapper
public interface ProductMapper {

    /**
     * 상품 목록 조회 (판매중인 상품만)
     * @return 상품 목록
     */
    List<ProductResponse> selectProductList();

    /**
     * 상품 상세 조회
     * @param prodNo 상품번호
     * @return 상품 정보
     */
    ProductResponse selectProductByProdNo(Long prodNo);

    /**
     * 상품 재고 조회
     * @param prodNo 상품번호
     * @return 가용 재고 수량
     */
    Integer selectProductStock(Long prodNo);
}
