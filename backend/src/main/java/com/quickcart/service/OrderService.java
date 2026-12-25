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
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final InventoryRepository inventoryRepository;
    private final EmployeeRepository employeeRepository;
    private final PickupTokenRepository pickupTokenRepository;
    private final NotificationRepository notificationRepository;

    public OrderService(OrderRepository orderRepository, OrderItemRepository orderItemRepository, CartRepository cartRepository, CartItemRepository cartItemRepository, InventoryRepository inventoryRepository, EmployeeRepository employeeRepository, PickupTokenRepository pickupTokenRepository, NotificationRepository notificationRepository) {
        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.inventoryRepository = inventoryRepository;
        this.employeeRepository = employeeRepository;
        this.pickupTokenRepository = pickupTokenRepository;
        this.notificationRepository = notificationRepository;
    }

    @org.springframework.beans.factory.annotation.Autowired
    private org.springframework.context.ApplicationEventPublisher events;

    private final SecureRandom random = new SecureRandom();

    public Order place(Long customerId) {
        Cart cart = cartRepository.findWithLockByCustomerId(customerId)
                .orElseThrow(() -> new BusinessException("Cart is empty"));
        List<CartItem> items = new ArrayList<>(cartItemRepository.findByCartId(cart.getId()));
        if (items.isEmpty()) throw new BusinessException("Cart is empty");
        items.sort(Comparator.comparing((CartItem i) -> i.getProduct().getId()));

        Order order = new Order();
        order.setOrderNumber("QC-" + UUID.randomUUID().toString().substring(0, 13).toUpperCase());
        order.setCustomer(cart.getCustomer());
        order.setCustomerPhone(cart.getCustomer().getPhone());
        order.setShop(cart.getShop());
        order.setTotalAmount(BigDecimal.ZERO);
        orderRepository.save(order);

        for (CartItem ci : items) {
            Product p = ci.getProduct();
            Inventory stock = inventoryRepository.findWithLockByProductId(p.getId())
                    .orElseThrow(() -> new NotFoundException("Stock not found"));
            if (!p.isActive() || stock.getQuantity() < ci.getQuantity())
                throw new BusinessException("Not enough stock: " + p.getName());
            stock.setQuantity(stock.getQuantity() - ci.getQuantity());
            OrderItem oi = new OrderItem();
            oi.setOrder(order);
            oi.setProduct(p);
            oi.setProductName(p.getName());
            oi.setUnitPrice(p.getPrice());
            oi.setQuantity(ci.getQuantity());
            orderItemRepository.save(oi);
            order.setTotalAmount(order.getTotalAmount().add(lineTotal(oi)));
        }

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        PickupToken token = new PickupToken();
        token.setOrder(order);
        token.setToken(Base64.getUrlEncoder().withoutPadding().encodeToString(bytes));
        token.setExpiresAt(Instant.now().plus(Duration.ofDays(7)));
        pickupTokenRepository.save(token);

        cartItemRepository.deleteAll(items);
        cart.setShop(null);
        Notification n = new Notification();
        n.setShopOwner(order.getShop().getOwner());
        n.setOrder(order);
        n.setMessage("New order " + order.getOrderNumber());
        notificationRepository.save(n);
        changed(order);
        return order;
    }

    public void accept(Long ownerId, Long orderId) {
        Order o = ownerOrder(ownerId, orderId);
        require(o, OrderStatus.ORDER_PLACED);
        o.setStatus(OrderStatus.ORDER_ACCEPTED);
        changed(o);
    }

    public void reject(Long ownerId, Long orderId) {
        Order o = ownerOrder(ownerId, orderId);
        require(o, OrderStatus.ORDER_PLACED, OrderStatus.ORDER_ACCEPTED, OrderStatus.PREPARING);
        for (OrderItem i : orderItemRepository.findByOrderId(orderId)) {
            if (i.isUnavailable()) continue;
            Inventory stock = inventoryRepository.findWithLockByProductId(i.getProduct().getId())
                    .orElseThrow(() -> new NotFoundException("Stock not found"));
            stock.setQuantity(stock.getQuantity() + i.getQuantity());
        }
        o.setStatus(OrderStatus.CANCELLED);
        changed(o);
        notifyCustomer(o, "Your order was cancelled by the shop.");
    }

    public void assign(Long ownerId, Long orderId, Long employeeId) {
        Order o = ownerOrder(ownerId, orderId);
        require(o, OrderStatus.ORDER_ACCEPTED);
        Employee e = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee not found"));
        if (!e.isActive() || !e.getShop().getId().equals(o.getShop().getId()))
            throw new BusinessException("Employee does not work at this shop");
        o.setEmployee(e);
        changed(o);
    }

    public void markItem(Long employeeId, Long orderId, Long itemId, boolean available) {
        Order o = assignedOrder(employeeId, orderId);
        require(o, OrderStatus.ORDER_ACCEPTED, OrderStatus.PREPARING);
        OrderItem item = orderItemRepository.findById(itemId)
                .filter(i -> i.getOrder().getId().equals(orderId))
                .orElseThrow(() -> new NotFoundException("Item not found"));
        item.setCollected(available);
        item.setUnavailable(!available);
        o.setStatus(OrderStatus.PREPARING);
        changed(o);
        o.setTotalAmount(orderItemRepository.findByOrderId(orderId).stream()
                .filter(i -> !i.isUnavailable()).map(this::lineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add));
    }

    public void startPacking(Long employeeId, Long orderId) {
        Order o = assignedOrder(employeeId, orderId);
        require(o, OrderStatus.PREPARING);
        List<OrderItem> items = orderItemRepository.findByOrderId(orderId);
        if (items.stream().anyMatch(i -> !i.isCollected() && !i.isUnavailable())
                || items.stream().noneMatch(OrderItem::isCollected))
            throw new BusinessException("Check every item and collect at least one");
        o.setStatus(OrderStatus.PACKING);
        changed(o);
    }

    public void ready(Long employeeId, Long orderId) {
        Order o = assignedOrder(employeeId, orderId);
        require(o, OrderStatus.PACKING);
        o.setStatus(OrderStatus.READY_FOR_PICKUP);
        Notification ownerNote = new Notification();
        ownerNote.setShopOwner(o.getShop().getOwner());
        ownerNote.setOrder(o);
        ownerNote.setMessage("Order " + o.getOrderNumber() + " is ready for pickup");
        notificationRepository.save(ownerNote);
        changed(o);
        notifyCustomer(o, "Your QuickCart order is ready for pickup. Please visit the shop and show your QR code or token number.");
    }

    /** Single-use handover: the token and order rows stay locked until commit. */
    public void complete(Long employeeId, Long orderId, String tokenValue) {
        PickupToken token = pickupTokenRepository.findWithLockByToken(tokenValue)
                .orElseThrow(() -> new NotFoundException("Invalid token"));
        Order o = lock(token.getOrder().getId());
        if (!o.getId().equals(orderId)) throw new BusinessException("Token does not match this order");
        Employee e = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee not found"));
        if (!e.isActive() || !e.getShop().getId().equals(o.getShop().getId()))
            throw new BusinessException("Order belongs to another shop");
        if (token.getUsedAt() != null || token.getExpiresAt().isBefore(Instant.now()))
            throw new BusinessException("Token already used or expired");
        require(o, OrderStatus.READY_FOR_PICKUP);
        token.setUsedAt(Instant.now());
        o.setStatus(OrderStatus.COMPLETED);
        o.setCompletedAt(Instant.now());
        changed(o);
        notifyCustomer(o, "Thank you for choosing QuickCart! Your order has been successfully collected. We hope to serve you again.");
    }

    private Order lock(Long id) {
        return orderRepository.findWithLockById(id).orElseThrow(() -> new NotFoundException("Order not found"));
    }

    private Order ownerOrder(Long ownerId, Long orderId) {
        Order o = lock(orderId);
        if (!o.getShop().getOwner().getId().equals(ownerId)) throw new BusinessException("Not your order");
        return o;
    }

    private Order assignedOrder(Long employeeId, Long orderId) {
        Order o = lock(orderId);
        if (o.getEmployee() == null || !o.getEmployee().getId().equals(employeeId) || !o.getEmployee().isActive())
            throw new BusinessException("Order is not assigned to you");
        return o;
    }

    private void require(Order o, OrderStatus... allowed) {
        if (!Arrays.asList(allowed).contains(o.getStatus()))
            throw new BusinessException("Not allowed while order is " + o.getStatus());
    }

    private BigDecimal lineTotal(OrderItem i) {
        return i.getUnitPrice().multiply(BigDecimal.valueOf(i.getQuantity()));
    }

    private void notifyCustomer(Order o, String message) {
        Notification n = new Notification();
        n.setCustomer(o.getCustomer());
        n.setOrder(o);
        n.setMessage(message);
        notificationRepository.save(n);
    }

    @Transactional(readOnly = true)
    public List<com.quickcart.dto.OrderResponse> history(Long customerId) {
        return orderRepository.findByCustomerIdOrderByCreatedAtDesc(customerId).stream().map(this::view).toList();
    }

    /** Customers can open only their own orders, because the response holds the pickup token. */
    @Transactional(readOnly = true)
    public com.quickcart.dto.OrderResponse details(Long customerId, Long orderId) {
        return orderRepository.findById(orderId)
                .filter(o -> o.getCustomer().getId().equals(customerId))
                .map(this::view)
                .orElseThrow(() -> new NotFoundException("Order not found"));
    }

    private com.quickcart.dto.OrderResponse view(Order o) {
        var lines = orderItemRepository.findByOrderId(o.getId()).stream()
                .map(i -> new com.quickcart.dto.OrderResponse.Line(i.getProductName(), i.getUnitPrice(), i.getQuantity()))
                .toList();
        String token = pickupTokenRepository.findByOrderId(o.getId()).map(PickupToken::getToken).orElse(null);
        return new com.quickcart.dto.OrderResponse(o.getId(), o.getOrderNumber(), o.getShop().getName(),
                o.getStatus().name(), o.getTotalAmount(), o.getCreatedAt(), token, lines);
    }

    /** Checks a scanned token without using it up. */
    @Transactional(readOnly = true)
    public com.quickcart.dto.OrderResponse verify(Long employeeId, String tokenValue) {
        PickupToken token = pickupTokenRepository.findByToken(tokenValue)
                .orElseThrow(() -> new NotFoundException("Invalid token"));
        Order o = token.getOrder();
        Employee e = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new NotFoundException("Employee not found"));
        if (!e.isActive() || !e.getShop().getId().equals(o.getShop().getId()))
            throw new BusinessException("Order belongs to another shop");
        if (token.getUsedAt() != null || token.getExpiresAt().isBefore(Instant.now()))
            throw new BusinessException("Token already used or expired");
        require(o, OrderStatus.READY_FOR_PICKUP);
        var v = view(o);
        return new com.quickcart.dto.OrderResponse(v.id(), v.orderNumber(), v.shopName(), v.status(), v.total(),
                v.createdAt(), null, v.items());
    }

    @Transactional(readOnly = true)
    public List<com.quickcart.dto.StaffOrder> forOwner(Long ownerId) {
        return orderRepository.findByShopOwnerIdOrderByCreatedAtDesc(ownerId).stream().map(this::staffView).toList();
    }

    @Transactional(readOnly = true)
    public List<com.quickcart.dto.StaffOrder> forEmployee(Long employeeId) {
        if (employeeRepository.findById(employeeId).filter(Employee::isActive).isEmpty())
            throw new BusinessException("Employee account is inactive");
        return orderRepository.findByEmployeeIdOrderByCreatedAtDesc(employeeId).stream().map(this::staffView).toList();
    }

    private com.quickcart.dto.StaffOrder staffView(Order o) {
        var items = orderItemRepository.findByOrderId(o.getId()).stream()
                .map(i -> new com.quickcart.dto.StaffOrder.Item(i.getId(), i.getProductName(), i.getQuantity(),
                        i.isCollected(), i.isUnavailable()))
                .toList();
        return new com.quickcart.dto.StaffOrder(o.getId(), o.getOrderNumber(), o.getStatus().name(), o.getTotalAmount(),
                o.getCreatedAt(), o.getCompletedAt(), o.getCustomer().getName(), o.getCustomerPhone(),
                o.getEmployee() == null ? null : o.getEmployee().getName(), items);
    }

    private void changed(Order o) {
        String text = "Order " + o.getOrderNumber() + ": " + o.getStatus().name().replace('_', ' ');
        events.publishEvent(new com.quickcart.dto.LiveEvent("CUSTOMER", o.getCustomer().getId(), text));
        events.publishEvent(new com.quickcart.dto.LiveEvent("OWNER", o.getShop().getOwner().getId(), text));
        if (o.getEmployee() != null)
            events.publishEvent(new com.quickcart.dto.LiveEvent("EMPLOYEE", o.getEmployee().getId(), text));
    }
}
