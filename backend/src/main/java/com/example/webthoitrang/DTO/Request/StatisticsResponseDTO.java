package com.example.webthoitrang.DTO.Request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StatisticsResponseDTO {
    private DashboardStatsDTO dashboardStats;
    private RevenueChartDTO revenueChart;
}

