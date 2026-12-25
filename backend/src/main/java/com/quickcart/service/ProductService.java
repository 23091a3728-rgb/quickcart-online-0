package com.quickcart.service;

import com.quickcart.entity.*;
import com.quickcart.enums.*;
import com.quickcart.exception.*;
import com.quickcart.repository.*;
import java.math.BigDecimal;
import java.security.SecureRandom;
import java.time.*;
import java.util.*;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ProductService {
    private final ProductRepository productRepository;
    private final InventoryRepository inventoryRepository;
    private final ShopRepository shopRepository;

    public ProductService(ProductRepository productRepository, InventoryRepository inventoryRepository, ShopRepository shopRepository) {
        this.productRepository = productRepository;
        this.inventoryRepository = inventoryRepository;
        this.shopRepository = shopRepository;
    }

    public Product add(Long ownerId, Long shopId, String name, String category, BigDecimal price, int stock,
            String imageUrl, String modelUrl, ProductShape shape) {
        Shop shop = shopRepository.findById(shopId).orElseThrow(() -> new NotFoundException("Shop not found"));
        if (!shop.getOwner().getId().equals(ownerId)) throw new BusinessException("Not your shop");
        if (price.signum() < 0 || stock < 0) throw new BusinessException("Price and stock cannot be negative");
        Product p = new Product();
        p.setShop(shop);
        p.setName(name);
        p.setCategory(category);
        p.setPrice(price);
        p.setImageUrl(imageUrl);
        p.setModel3dUrl(modelUrl);
        p.setFallbackShape(shape);
        productRepository.save(p);
        Inventory i = new Inventory();
        i.setProduct(p);
        i.setQuantity(stock);
        inventoryRepository.save(i);
        return p;
    }

    public void update(Long ownerId, Long productId, BigDecimal price, int stock) {
        if (price.signum() < 0 || stock < 0) throw new BusinessException("Price and stock cannot be negative");
        owned(ownerId, productId).setPrice(price);
        inventoryRepository.findWithLockByProductId(productId)
                .orElseThrow(() -> new NotFoundException("Stock not found")).setQuantity(stock);
    }

    public void delete(Long ownerId, Long productId) {
        owned(ownerId, productId).setActive(false);
    }

    @Transactional(readOnly = true)
    public List<Product> list(Long shopId, String search) {
        return productRepository.findByShopIdAndActiveTrueAndNameContainingIgnoreCase(shopId, search);
    }

    private Product owned(Long ownerId, Long productId) {
        Product p = productRepository.findById(productId).orElseThrow(() -> new NotFoundException("Product not found"));
        if (!p.getShop().getOwner().getId().equals(ownerId)) throw new BusinessException("Not your product");
        return p;
    }

    @Transactional(readOnly = true)
    public Product get(Long id) {
        return productRepository.findById(id).filter(Product::isActive)
                .orElseThrow(() -> new NotFoundException("Product not found"));
    }

    @Transactional(readOnly = true)
    public int stock(Long productId) {
        return inventoryRepository.findByProductId(productId).map(Inventory::getQuantity).orElse(0);
    }
}
