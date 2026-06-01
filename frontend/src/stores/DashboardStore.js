import { defineStore } from 'pinia';
import { fetchDashboardData, confirmOrderApi, fetchNewOrdersDetail, fetchLowStockDetail } from '@/services/DashboardService';

export const useDashboardStore = defineStore('dashboard', {
  state: () => ({
    kpiData: {
      dailyRevenue: 0,
      realizedRevenue: 0,
      pendingRevenue: 0,
      shippingRevenue: 0,
      freeShipOrdersCount: 0,
      newOrders: 0,
      lowStockItems: 0
    },
    revenueData: { labels: [], data: [] },
    bestSellers: [],
    ordersToConfirm: [],
    isLoading: false,
    lastFetchedPeriod: 'today',
    modalDetails: { newOrders: [], lowStock: [] },
    revenueStats: { online: 0, inStore: 0, cash: 0, transfer: 0 },
  }),
  actions: {
    async fetchDashboardData(period, customStart = null, customEnd = null) {
      this.isLoading = true;
      try {
        const data = await fetchDashboardData(period, customStart, customEnd);
        this.kpiData = data.kpiData;
        this.revenueData = data.revenueData;
        this.bestSellers = data.bestSellers;
        this.ordersToConfirm = data.ordersToConfirm;
        this.lastFetchedPeriod = period;
        this.revenueStats = data.revenueStats;
      } catch (error) {
        console.error('Lỗi khi lấy dữ liệu dashboard:', error);
      } finally {
        this.isLoading = false;
      }
    },
    async confirmOrder(order) {
      try {
        await confirmOrderApi(order.id);
        this.ordersToConfirm = this.ordersToConfirm.filter(o => o.id !== order.id);
        this.kpiData.dailyRevenue += order.total;
        return true;
      } catch (error) {
        console.error('Lỗi khi xác nhận đơn hàng:', error);
        return false;
      }
    },
    async fetchNewOrdersDetail() {
      try {
        this.modalDetails.newOrders = await fetchNewOrdersDetail(this.lastFetchedPeriod);
      } catch (error) {
        console.error('Failed to fetch new orders detail', error);
      }
    },
    async fetchLowStockDetail() {
      try {
        this.modalDetails.lowStock = await fetchLowStockDetail();
      } catch (error) {
        console.error('Failed to fetch low stock detail', error);
      }
    },
  },
});
