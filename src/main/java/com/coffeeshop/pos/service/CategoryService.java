package com.coffeeshop.pos.service;

import com.coffeeshop.pos.entity.Category;
import com.coffeeshop.pos.repository.CategoryRepository;
import com.coffeeshop.pos.repository.ProductRepository;
import java.util.List;
import org.springframework.stereotype.Service;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final ProductRepository productRepository;

    public CategoryService(CategoryRepository categoryRepository, ProductRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.productRepository = productRepository;
    }

    public List<Category> all() {
        return categoryRepository.findAll();
    }

    public Category get(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Category not found"));
    }

    public Category save(Category category) {
        return categoryRepository.save(category);
    }

    public void delete(Long id) {
        if (productRepository.existsByCategoryIdAndActiveTrue(id)) {
            throw new IllegalStateException("Move or delete products in this category first.");
        }
        categoryRepository.deleteById(id);
    }
}
