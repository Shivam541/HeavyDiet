// live.HeavyDiet.service.UserService.java
package live.HeavyDiet.service;

import live.HeavyDiet.dto.OrderRequest;
import live.HeavyDiet.entity.*;
import live.HeavyDiet.exception.ResourceNotFoundException;
import live.HeavyDiet.repository.DishRepository;
import live.HeavyDiet.repository.OrderRepository;
import live.HeavyDiet.repository.OrderItemRepository;
import live.HeavyDiet.repository.UserRepository;
import live.HeavyDiet.repository.StoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class UserService {

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private OrderItemRepository orderItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private StoreRepository storeRepository;

    // Fetch all available dishes
    public List<Dish> getAllAvailableDishes(DishCategory category) {
        if (category != null) {
            return dishRepository.findByIsAvailableTrueAndCategory(category);
        }
        return dishRepository.findByIsAvailableTrue();
    }

    // Get details of a single dish
    public Dish getDishDetails(UUID dishId) {
        return dishRepository.findById(dishId)
                .orElseThrow(() -> new ResourceNotFoundException("Dish not found with ID: " + dishId));
    }

    @Transactional
    public Order createOrder(UUID userId, OrderRequest orderRequest) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        Store store = storeRepository.findById(orderRequest.getStoreId())
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with ID: " + orderRequest.getStoreId()));

        Order order = new Order();
        order.setUser(user);
        order.setStore(store);
        order.setOrderStatus(OrderStatus.PENDING); // Initial status
        order.setOrderType(orderRequest.getOrderType());
        order.setPickupTime(orderRequest.getPickupTime());
        order.setCreatedAt(LocalDateTime.now());

        BigDecimal totalOrderPrice = BigDecimal.ZERO;
        for (live.HeavyDiet.dto.OrderItemDto itemDto : orderRequest.getItems()) {
            Dish dish = dishRepository.findById(itemDto.getDishId())
                    .orElseThrow(() -> new ResourceNotFoundException("Dish not found with ID: " + itemDto.getDishId()));

            if (!dish.getIsAvailable()) {
                throw new IllegalArgumentException("Dish " + dish.getName() + " is not available.");
            }

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setDish(dish);
            orderItem.setQuantity(itemDto.getQuantity());
            orderItem.setPriceAtPurchase(dish.getPrice()); // Price at the time of order
            totalOrderPrice = totalOrderPrice.add(dish.getPrice().multiply(BigDecimal.valueOf(itemDto.getQuantity())));
            order.getItems().add(orderItem); // Add to the order's item list
        }

        order.setTotalPrice(totalOrderPrice);

        // Simulate payment gateway interaction
        // In a real application, you would call a payment gateway service here
        // If payment fails, throw an exception and rollback the transaction
        boolean paymentSuccessful = processPayment(orderRequest.getPaymentToken(), totalOrderPrice);
        if (!paymentSuccessful) {
            throw new RuntimeException("Payment failed for the order.");
        }

        Order savedOrder = orderRepository.save(order);
        // Note: cascade save will save OrderItems as well if set up correctly on Order entity

        return savedOrder;
    }

    // Dummy payment processing method
    private boolean processPayment(String paymentToken, BigDecimal amount) {
        // Integrate with Paytm or other payment gateway here
        // For now, just simulate success
        System.out.println("Processing payment for amount: " + amount + " with token: " + paymentToken);
        return true; // Assume payment is always successful for now
    }


    // Get a user's order history
    public List<Order> getUserOrderHistory(UUID userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with ID: " + userId));
        return orderRepository.findByUser(user);
    }
}