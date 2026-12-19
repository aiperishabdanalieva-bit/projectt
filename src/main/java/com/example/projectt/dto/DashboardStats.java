package com.example.projectt.dto;

public record DashboardStats(int productCount, int inStockCount, int waitingDeliveries, int customerCount,
                             int orderCount, int waitingOrders, double revenue) {
}
