package com.coffeeshop.pos.service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import com.coffeeshop.pos.entity.Product;
import com.coffeeshop.pos.repository.ProductRepository;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Value("${app.upload.dir}")
    private String uploadDir;

    public List<Product> search(String keyword, Long categoryId) {
        String normalizedKeyword = keyword == null || keyword.isBlank() ? null : keyword.trim();
        return productRepository.searchActive(normalizedKeyword, categoryId);
    }

    public Product get(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Product not found"));
    }

    public Product save(Product product, MultipartFile imageFile, boolean removeImage) {
        if (imageFile != null && !imageFile.isEmpty()) {
            if (product.getId() != null) {
                Product existingProduct = get(product.getId());
                deleteOldImageIfExists(existingProduct.getImageUrl());
            }
            product.setImageUrl(storeImage(imageFile));
        } else if (removeImage) {
            if (product.getId() != null) {
                Product existingProduct = get(product.getId());
                deleteOldImageIfExists(existingProduct.getImageUrl());
            }
            product.setImageUrl("/uploads/default-coffee.svg");
        } else if (product.getId() != null) {
            Product existingProduct = get(product.getId());
            product.setImageUrl(existingProduct.getImageUrl());
        } else if (product.getImageUrl() == null || product.getImageUrl().isBlank()) {
            product.setImageUrl("/uploads/default-coffee.svg");
        }
        return productRepository.save(product);
    }

    public void delete(Long id) {
        Product product = get(id);
        deleteOldImageIfExists(product.getImageUrl());
        product.setActive(false);
        productRepository.save(product);
    }

    private void deleteOldImageIfExists(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank() || imageUrl.contains("default-coffee.svg") || !imageUrl.startsWith("/uploads/")) {
            return;
        }
        try {
            Path directory = Paths.get(uploadDir).toAbsolutePath().normalize();
            Path oldImagePath = directory.resolve(imageUrl.substring("/uploads/".length()));
            Files.deleteIfExists(oldImagePath);
        } catch (IOException ignored) {
            // ignore failure; keep existing image file if delete fails
        }
    }

    private String storeImage(MultipartFile imageFile) {
        try {
            String contentType = imageFile.getContentType();
            if (contentType == null || !contentType.startsWith("image/")) {
                throw new IllegalStateException("Please upload a valid image file.");
            }

            Path directory = Paths.get(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(directory);
            String originalName = imageFile.getOriginalFilename() == null ? "product" : imageFile.getOriginalFilename();
            String extension = "";
            int dotIndex = originalName.lastIndexOf('.');
            if (dotIndex >= 0) {
                extension = originalName.substring(dotIndex).toLowerCase();
            }
            String filename = UUID.randomUUID() + extension;
            Path destination = directory.resolve(filename);
            imageFile.transferTo(destination.toFile());
            return "/uploads/" + filename;
        } catch (IOException ex) {
            throw new IllegalStateException("Could not store uploaded image", ex);
        }
    }
}
