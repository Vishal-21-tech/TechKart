package techkart.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class DashboardResponse {

    private long totalUsers;
    private long totalProducts;
    private long totalOrders;

    private long pendingOrders;
    private long confirmedOrders;
    private long shippedOrders;
    private long deliveredOrders;
    private long cancelledOrders;

    private BigDecimal totalRevenue;
}