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
public class CartService {
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final CustomerRepository customerRepository;
    private final ProductRepository productRepository;

    public CartService(CartRepository cartRepository, CartItemRepository cartItemRepository, CustomerRepository customerRepository, ProductRepository productRepository) {
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.customerRepository = customerRepository;
        this.productRepository = productRepository;
    }

    /** Sets the quantity of a product; zero removes it. A cart holds one shop only. */
    public void setItem(Long customerId, Long productId, int quantity) {
        if (quantity < 0) throw new BusinessException("Quantity cannot be negative");
        Cart cart = cartRepository.findWithLockByCustomerId(customerId).orElseGet(() -> {
            Cart c = new Cart();
            c.setCustomer(customerRepository.findById(customerId)
                    .orElseThrow(() -> new NotFoundException("Customer not found")));
            return cartRepository.save(c);
        });
        Product p = productRepository.findById(productId).orElseThrow(() -> new NotFoundException("Product not found"));
        Optional<CartItem> existing = cartItemRepository.findByCartIdAndProductId(cart.getId(), productId);
        if (quantity == 0) {
            existing.ifPresent(cartItemRepository::delete);
            return;
        }
        if (!p.isActive()) throw new BusinessException("Product is not available");
        if (cart.getShop() != null && !cart.getShop().getId().equals(p.getShop().getId())
                && !cartItemRepository.findByCartId(cart.getId()).isEmpty()) {
            throw new BusinessException("Empty your cart before buying from another shop");
        }
        cart.setShop(p.getShop());
        CartItem item = existing.orElseGet(CartItem::new);
        item.setCart(cart);
        item.setProduct(p);
        item.setQuantity(quantity);
        cartItemRepository.save(item);
    }

    public void add(Long customerId, Long productId, int quantity) {
        int current = cartRepository.findWithLockByCustomerId(customerId)
                .flatMap(c -> cartItemRepository.findByCartIdAndProductId(c.getId(), productId))
                .map(CartItem::getQuantity).orElse(0);
        setItem(customerId, productId, current + quantity);
    }

    public void change(Long customerId, Long itemId, int quantity) {
        CartItem item = cartItemRepository.findById(itemId)
                .filter(i -> i.getCart().getCustomer().getId().equals(customerId))
                .orElseThrow(() -> new NotFoundException("Cart item not found"));
        setItem(customerId, item.getProduct().getId(), quantity);
    }

    @Transactional(readOnly = true)
    public com.quickcart.dto.CartResponse view(Long customerId) {
        var lines = cartRepository.findByCustomerId(customerId)
                .map(c -> cartItemRepository.findByCartId(c.getId())).orElse(List.of()).stream()
                .map(i -> new com.quickcart.dto.CartResponse.Line(i.getId(), i.getProduct().getName(),
                        i.getProduct().getPrice(), i.getQuantity()))
                .toList();
        BigDecimal total = lines.stream().map(l -> l.price().multiply(BigDecimal.valueOf(l.quantity())))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new com.quickcart.dto.CartResponse(lines, total);
    }
}
