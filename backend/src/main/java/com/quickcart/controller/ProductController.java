package com.quickcart.controller;

import com.quickcart.dto.*;
import com.quickcart.entity.Product;
import com.quickcart.security.AuthUser;
import com.quickcart.service.*;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class ProductController {
    private final ProductService products;
    private final ShopService shops;

    public ProductController(ProductService products, ShopService shops) {
        this.products = products;
        this.shops = shops;
    }

    @GetMapping("/shops/{shopId}/products")
    public List<ProductResponse> list(@PathVariable Long shopId, @RequestParam(defaultValue = "") String q) {
        shops.get(shopId);
        return products.list(shopId, q).stream().map(this::view).toList();
    }

    @GetMapping("/products/{id}")
    public ProductResponse get(@PathVariable Long id) {
        return view(products.get(id));
    }

    @PostMapping("/products")
    @ResponseStatus(HttpStatus.CREATED)
    public ProductResponse add(@AuthenticationPrincipal AuthUser user, @Valid @RequestBody ProductRequest r) {
        return view(products.add(user.id(), r.shopId(), r.name(), r.category(), r.price(), r.stock(),
                blankToNull(r.imageUrl()), blankToNull(r.modelUrl()), r.shape()));
    }

    @PutMapping("/products/{id}")
    public void update(@AuthenticationPrincipal AuthUser user, @PathVariable Long id, @Valid @RequestBody StockRequest r) {
        products.update(user.id(), id, r.price(), r.stock());
    }

    @DeleteMapping("/products/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@AuthenticationPrincipal AuthUser user, @PathVariable Long id) {
        products.delete(user.id(), id);
    }

    @GetMapping("/owners/shops")
    public List<IdResponse> myShops(@AuthenticationPrincipal AuthUser user) {
        return shops.ownedBy(user.id()).stream().map(s -> new IdResponse(s.getId(), s.getName())).toList();
    }

    private String blankToNull(String s) {
        return s == null || s.isBlank() ? null : s;
    }

    private ProductResponse view(Product p) {
        return new ProductResponse(p.getId(), p.getName(), p.getCategory(), p.getPrice(), products.stock(p.getId()),
                p.getImageUrl(), p.getModel3dUrl(), p.getFallbackShape().name());
    }
}
