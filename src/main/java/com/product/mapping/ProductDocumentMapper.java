package com.product.mapping;

import org.springframework.stereotype.Component;

import com.product.entity.Product;
import com.product.entity.ProductDocument;

@Component
public class ProductDocumentMapper {
	public ProductDocument toDocument(Product product) {
        if (product == null) {
            return null;
        }

        return ProductDocument.builder()
                .id(product.getPid() != null ? product.getPid().toString() : null)
                .name(product.getName())
                .description(product.getDescription())
                .brand(product.getBrand())
                .category(product.getCatagory()) // make sure spelling is correct
                .price(product.getPrice())
                .createdAt(product.getCreatedAt())
                .build();
    }
}
