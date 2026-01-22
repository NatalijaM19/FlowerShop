package org.example.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.entity.Product;
import org.example.repository.ProductRepository;
import org.example.service.ProductService;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.NoSuchElementException;
import org.springframework.data.domain.Pageable;

@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;

    @Override
    public List<Product> getAllProducts() {
        return repository.findAll();
    }

    @Override
    public Product getProductById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Proizvod sa ID " + id + " nije pronađen"));
    }

    @Override
    public Product createProduct(Product product) {
        product.setId(null);
        return repository.save(product);
    }

    @Override
    public Product updateProduct(Long id, Product updatedProduct) {
        Product existing = repository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Proizvod sa ID " + id + " nije pronađen"));
        existing.setName(updatedProduct.getName());
        existing.setDescription(updatedProduct.getDescription());
        existing.setPrice(updatedProduct.getPrice());
        existing.setStock(updatedProduct.getStock());
        existing.setCategory(updatedProduct.getCategory());
        existing.setImageUrl(updatedProduct.getImageUrl());
        return repository.save(existing);
    }

    @Override
    public void deleteProduct(Long id) {
        if (!repository.existsById(id)) {
            throw new NoSuchElementException("Proizvod sa ID " + id + " ne postoji");
        }
        repository.deleteById(id);
    }

    @Override
    public List<Product> getProductsByCategory(Long categoryId) {
        // koristi "bez ograničenja" paginaciju
        Pageable pageable = Pageable.unpaged();
        return repository.findByCategoryId(categoryId, pageable).getContent();
    }

}
