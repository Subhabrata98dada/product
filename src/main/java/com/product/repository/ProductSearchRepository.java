package com.product.repository;

import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

import com.product.entity.ProductDocument;

public interface ProductSearchRepository extends ElasticsearchRepository<ProductDocument, String>{

}
