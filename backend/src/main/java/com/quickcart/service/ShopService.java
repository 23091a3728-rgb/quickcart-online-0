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
public class ShopService {
    private final ShopRepository shopRepository;
    private final ShopOwnerRepository shopOwnerRepository;

    public ShopService(ShopRepository shopRepository, ShopOwnerRepository shopOwnerRepository) {
        this.shopRepository = shopRepository;
        this.shopOwnerRepository = shopOwnerRepository;
    }

    public Shop register(Long ownerId, String name, String address, double latitude, double longitude) {
        Shop s = new Shop();
        s.setOwner(shopOwnerRepository.findById(ownerId).orElseThrow(() -> new NotFoundException("Owner not found")));
        s.setName(name);
        s.setAddress(address);
        s.setLatitude(latitude);
        s.setLongitude(longitude);
        return shopRepository.save(s);
    }

    @Transactional(readOnly = true)
    public List<Shop> search(String name) {
        return shopRepository.findByNameContainingIgnoreCaseAndActiveTrue(name);
    }

    @Transactional(readOnly = true)
    public List<Shop> nearby(double lat, double lng, double radiusKm) {
        return shopRepository.findByActiveTrue().stream()
                .filter(s -> distanceKm(lat, lng, s) <= radiusKm)
                .sorted(Comparator.comparingDouble((Shop s) -> distanceKm(lat, lng, s)))
                .toList();
    }

    private double distanceKm(double lat, double lng, Shop s) {
        double dLat = Math.toRadians(s.getLatitude() - lat);
        double dLng = Math.toRadians(s.getLongitude() - lng);
        double a = Math.pow(Math.sin(dLat / 2), 2) + Math.cos(Math.toRadians(lat))
                * Math.cos(Math.toRadians(s.getLatitude())) * Math.pow(Math.sin(dLng / 2), 2);
        return 12742 * Math.asin(Math.sqrt(a));
    }

    @Transactional(readOnly = true)
    public Shop get(Long id) {
        return shopRepository.findById(id).filter(Shop::isActive)
                .orElseThrow(() -> new com.quickcart.exception.NotFoundException("Shop not found"));
    }

    @Transactional(readOnly = true)
    public List<Shop> ownedBy(Long ownerId) {
        return shopRepository.findByOwnerId(ownerId);
    }
}
