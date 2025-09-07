// live.HeavyDiet.service.AdminService.java
package live.HeavyDiet.service;

import live.HeavyDiet.dto.DishCreateRequest;
import live.HeavyDiet.dto.DishUpdateRequest;
import live.HeavyDiet.entity.*;
import live.HeavyDiet.exception.ResourceNotFoundException;
import live.HeavyDiet.repository.DishRepository;
import live.HeavyDiet.repository.OrderRepository;
import live.HeavyDiet.repository.StoreRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class AdminService {

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private StoreRepository storeRepository;

    // Get all dishes for the logged-in admin's store
    public List<Dish> getAllDishesForStore(UUID storeId) {
        return dishRepository.findByStoreId(storeId);
    }

    @Transactional
    public Dish createDish(UUID storeId, DishCreateRequest request) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with ID: " + storeId));

        Dish dish = new Dish();
        dish.setStore(store);
        dish.setName(request.getName());
        dish.setDescription(request.getDescription());
        dish.setPrice(request.getPrice());
        dish.setImagePath(request.getImagePath()); // Handle file upload separately
        dish.setProtein(request.getProtein());
        dish.setCarbs(request.getCarbs());
        dish.setFats(request.getFats());
        dish.setIngredients(request.getIngredients());
        dish.setCategory(request.getCategory());
        dish.setIsAvailable(request.getIsAvailable());

        return dishRepository.save(dish);
    }

    @Transactional
    public Dish updateDish(UUID dishId, UUID storeId, DishUpdateRequest request) {
        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new ResourceNotFoundException("Dish not found with ID: " + dishId));

        // Ensure the dish belongs to the admin's store
        if (!dish.getStore().getId().equals(storeId)) {
            throw new SecurityException("Dish does not belong to this store.");
        }

        Optional.ofNullable(request.getName()).ifPresent(dish::setName);
        Optional.ofNullable(request.getDescription()).ifPresent(dish::setDescription);
        Optional.ofNullable(request.getPrice()).ifPresent(dish::setPrice);
        Optional.ofNullable(request.getImagePath()).ifPresent(dish::setImagePath);
        Optional.ofNullable(request.getProtein()).ifPresent(dish::setProtein);
        Optional.ofNullable(request.getCarbs()).ifPresent(dish::setCarbs);
        Optional.ofNullable(request.getFats()).ifPresent(dish::setFats);
        Optional.ofNullable(request.getIngredients()).ifPresent(dish::setIngredients);
        Optional.ofNullable(request.getCategory()).ifPresent(dish::setCategory);
        Optional.ofNullable(request.getIsAvailable()).ifPresent(dish::setIsAvailable);

        return dishRepository.save(dish);
    }

    @Transactional
    public void deleteDish(UUID dishId, UUID storeId) {
        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new ResourceNotFoundException("Dish not found with ID: " + dishId));

        // Ensure the dish belongs to the admin's store
        if (!dish.getStore().getId().equals(storeId)) {
            throw new SecurityException("Dish does not belong to this store.");
        }

        dishRepository.delete(dish);
    }

    // Get all orders for the admin's store
    public List<Order> getAllOrdersForStore(UUID storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with ID: " + storeId));
        return orderRepository.findByStore(store);
    }

    @Transactional
    public Order updateOrderStatus(UUID orderId, UUID storeId, OrderStatus newStatus) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResourceNotFoundException("Order not found with ID: " + orderId));

        // Ensure the order belongs to the admin's store
        if (!order.getStore().getId().equals(storeId)) {
            throw new SecurityException("Order does not belong to this store.");
        }

        order.setOrderStatus(newStatus);
        return orderRepository.save(order);
    }

    // Dashboard Stats: Total Revenue, Monthly Revenue
    public BigDecimal getTotalRevenue(UUID storeId) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with ID: " + storeId));
        return orderRepository.findByStore(store).stream()
                .filter(order -> order.getOrderStatus() == OrderStatus.COMPLETED)
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal getMonthlyRevenue(UUID storeId, int year, int month) {
        Store store = storeRepository.findById(storeId)
                .orElseThrow(() -> new ResourceNotFoundException("Store not found with ID: " + storeId));
        return orderRepository.findByStore(store).stream()
                .filter(order -> order.getOrderStatus() == OrderStatus.COMPLETED &&
                        order.getCreatedAt().getYear() == year &&
                        order.getCreatedAt().getMonthValue() == month)
                .map(Order::getTotalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}