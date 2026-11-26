package techkart.service;

import org.springframework.stereotype.Service;
import techkart.entity.OrderItem;
import techkart.repository.OrderItemRepository;

import java.util.List;

@Service
public class OrderItemService {

    private final OrderItemRepository orderItemRepository;

    public OrderItemService(OrderItemRepository orderItemRepository) {
        this.orderItemRepository = orderItemRepository;
    }

    // Create Order Item
    public OrderItem createOrderItem(OrderItem orderItem) {
        return orderItemRepository.save(orderItem);
    }

    // Get All Order Items
    public List<OrderItem> getAllOrderItems() {
        return orderItemRepository.findAll();
    }

    // Get Order Item By ID
    public OrderItem getOrderItemById(Long id) {
        return orderItemRepository.findById(id)
                .orElse(null);
    }
}