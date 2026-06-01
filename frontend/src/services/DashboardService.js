import axios from 'axios';
import { format } from 'date-fns';

const API_URL = 'http://localhost:8080/api';

const getPeriodDates = (period) => {
  let startDate = new Date();
  let endDate = new Date();
  if (period === 'today') {
    startDate.setHours(0, 0, 0, 0);
  } else if (period === '7d') {
    startDate = new Date(endDate.getTime() - 7 * 24 * 60 * 60 * 1000);
    startDate.setHours(0, 0, 0, 0);
  } else if (period === '30d') {
    startDate = new Date(endDate.getTime() - 30 * 24 * 60 * 60 * 1000);
    startDate.setHours(0, 0, 0, 0);
  }
  return {
    isoStartDate: format(startDate, "yyyy-MM-dd'T'HH:mm:ss"),
    isoEndDate: format(endDate, "yyyy-MM-dd'T'HH:mm:ss")
  };
}

export async function fetchDashboardData(period, customStart = null, customEnd = null) {
  let isoStartDate, isoEndDate;
  if (period === 'custom' && customStart && customEnd) {
    isoStartDate = `${customStart}T00:00:00`;
    isoEndDate = `${customEnd}T23:59:59`;
  } else {
    const dates = getPeriodDates(period);
    isoStartDate = dates.isoStartDate;
    isoEndDate = dates.isoEndDate;
  }
  try {
    const response = await axios.get(`${API_URL}/dashboard/stats`, {
      params: { startDate: isoStartDate, endDate: isoEndDate }
    });
    const data = response.data;
    return {
      kpiData: {
        dailyRevenue: data.totalRevenue || 0,
        realizedRevenue: data.realizedRevenue || 0,
        pendingRevenue: data.pendingRevenue || 0,
        shippingRevenue: data.shippingRevenue || 0,
        freeShipOrdersCount: data.freeShipOrdersCount || 0,
        newOrders: data.newOrdersCount || 0,
        lowStockItems: data.lowStockItemsCount || 0,
      },
      revenueData: {
        labels: (data.revenueByDay || []).map(item => item.date),
        data: (data.revenueByDay || []).map(item => parseFloat(item.revenue) || 0),
      },
      bestSellers: (data.topSellingProducts || []).map(p => ({
        name: p.productName,
        sold: p.totalSold || 0,
      })),
      ordersToConfirm: (data.pendingOrders || []).map(o => ({
        id: o.code,
        customerName: o.consigneeName,
        total: o.grandTotal || 0
      })),
      revenueStats: {
        online: parseFloat(data.revenueOnline) || 0,
        inStore: parseFloat(data.revenueInStore) || 0,
        cash: parseFloat(data.revenueCash) || 0,
        transfer: parseFloat(data.revenueTransfer) || 0,
      },
    };
  } catch (error) {
    console.error('Error fetching dashboard data:', error);
    throw error;
  }
}

export async function confirmOrderApi(orderId) {
  try {
    await axios.patch(`${API_URL}/bills/${orderId}/status`, {
      status: 2,
      note: 'Xác nhận đơn hàng qua Dashboard'
    });
    return true;
  } catch (error) {
    console.error(`Error confirming order #${orderId}:`, error);
    throw error;
  }
}

export async function fetchNewOrdersDetail(period) {
  const { isoStartDate, isoEndDate } = getPeriodDates(period);
  try {
    const response = await axios.get(`${API_URL}/dashboard/new-orders-detail`, {
      params: { startDate: isoStartDate, endDate: isoEndDate }
    });
    return response.data.map(o => ({
      id: o.code,
      customerName: o.consigneeName,
      total: o.grandTotal || 0,
    }));
  } catch (error) {
    console.error('Error fetching new orders detail:', error);
    throw error;
  }
}

export async function fetchLowStockDetail() {
  try {
    const response = await axios.get(`${API_URL}/dashboard/low-stock-detail`, {
      params: { threshold: 10 }
    });
    return response.data.map(p => ({
      id: p.id,
      name: p.name,
      quantity: p.quantity || 0,
    }));
  } catch (error) {
    console.error('Error fetching low stock detail:', error);
    throw error;
  }
}
