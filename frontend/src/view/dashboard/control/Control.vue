<template>
  <div class="dashboard-page">
    <el-card class="full-dashboard-card" shadow="never">
      <header class="page-header">
        <div class="header-content">
          <h1>Bảng điều khiển</h1>
          <p>Tổng quan tình hình kinh doanh.</p>
        </div>
        <div class="filter-controls">
          <el-button
            v-for="period in filterPeriods"
            :key="period.value"
            size="default"
            @click="setActiveFilter(period.value)"
            :type="activeFilter === period.value ? 'primary' : 'default'"
            :plain="activeFilter !== period.value"
            class="filter-btn-ep"
          >
            {{ period.text }}
          </el-button>
          <el-date-picker
            v-model="customDateRange"
            type="daterange"
            size="default"
            range-separator="-"
            start-placeholder="Từ ngày"
            end-placeholder="Đến ngày"
            format="DD/MM/YYYY"
            value-format="YYYY-MM-DD"
            @change="handleCustomDateChange"
            class="custom-date-picker"
          />
        </div>
      </header>

      <div class="kpi-grid-ep mb-4">
        <el-card shadow="hover" class="kpi-card-ep kpi-bg">
          <div class="icon-wrapper bg-green"><i class="fas fa-money-bill-wave"></i></div>
          <div class="card-content">
            <p class="card-title">Doanh thu thực tế</p>
            <p class="card-value">{{ formatCurrency(kpiData.realizedRevenue) }}</p>
          </div>
        </el-card>
        <el-card shadow="hover" class="kpi-card-ep kpi-bg">
          <div class="icon-wrapper bg-orange"><i class="fas fa-wallet"></i></div>
          <div class="card-content">
            <p class="card-title">Doanh thu tạm tính</p>
            <p class="card-value">{{ formatCurrency(kpiData.pendingRevenue) }}</p>
          </div>
        </el-card>
        <el-card shadow="hover" class="kpi-card-ep kpi-bg">
          <div class="icon-wrapper bg-indigo"><i class="fas fa-truck"></i></div>
          <div class="card-content">
            <p class="card-title">Doanh thu vận chuyển</p>
            <p class="card-value">{{ formatCurrency(kpiData.shippingRevenue) }}</p>
          </div>
        </el-card>
        <el-card shadow="hover" class="kpi-card-ep interactive kpi-bg" @click="openDetailsModal('newOrders')">
          <div class="icon-wrapper bg-blue"><i class="fas fa-box-open"></i></div>
          <div class="card-content">
            <p class="card-title">Đơn hàng mới</p>
            <p class="card-value">{{ kpiData.newOrders }}</p>
          </div>
        </el-card>
        <el-card shadow="hover" class="kpi-card-ep interactive kpi-bg" @click="openDetailsModal('lowStock')">
          <div class="icon-wrapper bg-red"><i class="fas fa-exclamation-triangle"></i></div>
          <div class="card-content">
            <p class="card-title">Sản phẩm sắp hết</p>
            <p class="card-value">{{ kpiData.lowStockItems }}</p>
          </div>
        </el-card>
      </div>

      <el-row :gutter="20" class="main-grid-ep">
        <el-col :span="12" :xs="24" :sm="24" :md="12" class="mb-4">
          <el-card shadow="hover" class="card chart-card">
            <template #header>
              <div class="card-header"><h3>Xu hướng doanh thu</h3></div>
            </template>
            <div class="card-body chart-container">
              <v-chart class="chart" :option="revenueOptions" :key="revenueData.labels.join(',')" autoresize />
            </div>
          </el-card>
        </el-col>

        <el-col :span="12" :xs="24" :sm="24" :md="12" class="mb-4">
          <el-card shadow="hover" class="card chart-card">
            <template #header>
              <div class="card-header"><h3>Phân tích nguồn doanh thu</h3></div>
            </template>
            <div class="card-body chart-container">
              <v-chart class="chart" :option="revenueComparisonOptions" :key="kpiData.realizedRevenue + kpiData.pendingRevenue" autoresize />
            </div>
          </el-card>
        </el-col>

        <el-col :span="12" :xs="24" :sm="24" :md="12" class="mb-4">
          <el-card shadow="hover" class="card chart-card fill-height">
            <template #header>
              <div class="card-header"><h3>Doanh thu theo Loại Đơn hàng</h3></div>
            </template>
            <div class="card-body chart-container">
              <v-chart class="chart" :option="orderTypeOptions" :key="revenueStats.online + revenueStats.inStore" autoresize />
            </div>
          </el-card>
        </el-col>

        <el-col :span="12" :xs="24" :sm="24" :md="12" class="mb-4">
          <el-card shadow="hover" class="card chart-card fill-height">
            <template #header>
              <div class="card-header"><h3>Doanh thu theo Phương thức thanh toán</h3></div>
            </template>
            <div class="card-body chart-container">
              <v-chart class="chart" :option="paymentMethodOptions" :key="revenueStats.cash + revenueStats.transfer" autoresize />
            </div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" class="main-grid-ep">
        <el-col :span="12" :xs="24" :sm="24" :md="12" class="mb-4">
          <el-card shadow="hover" class="card chart-card">
            <template #header>
              <div class="card-header"><h3>Sản phẩm bán chạy</h3></div>
            </template>
            <div class="card-body chart-container best-sellers-container">
              <v-chart class="chart" :option="bestSellersOptions" :key="bestSellers.length" autoresize />
            </div>
          </el-card>
        </el-col>
      </el-row>
    </el-card>

    <el-dialog v-model="isDetailsModalVisible" :title="modalTitle" width="600px" align-center>
      <div class="dialog-body-content">
        
        <el-table v-if="modalType === 'newOrders'" :data="modalItems" max-height="400" border stripe size="small">
          <el-table-column prop="id" label="Mã đơn hàng" width="120" />
          <el-table-column prop="customerName" label="Khách hàng" min-width="150" />
          <el-table-column prop="total" label="Tổng tiền" width="130" align="right">
            <template #default="scope">
              <span>{{ formatCurrency(scope.row.total) }}</span>
            </template>
          </el-table-column>
        </el-table>

        
        <el-table v-if="modalType === 'lowStock'" :data="modalItems" max-height="400" border stripe size="small">
          <el-table-column prop="name" label="Tên sản phẩm chi tiết" min-width="180" />
          <el-table-column prop="quantity" label="Tồn kho" width="100" align="center">
            <template #default="scope">
              <span class="error-text font-bold">{{ scope.row.quantity }}</span>
            </template>
          </el-table-column>
        </el-table>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="isDetailsModalVisible = false">Đóng</el-button>
        </div>
      </template>
    </el-dialog>

    <AppModal ref="appModalRef" />
    <AppAlert ref="appAlertRef" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed, provide } from 'vue';
import VChart, { THEME_KEY } from 'vue-echarts';
import * as echarts from 'echarts/core';
import { CanvasRenderer } from 'echarts/renderers';
import { BarChart, LineChart, PieChart } from 'echarts/charts';
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components';
import { useDashboardStore } from '@/stores/DashboardStore';
import { useRouter } from 'vue-router';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

echarts.use([CanvasRenderer, BarChart, LineChart, PieChart, GridComponent, TooltipComponent, LegendComponent, TitleComponent]);
provide(THEME_KEY, 'light');

const router = useRouter();
const dashboardStore = useDashboardStore();
const appModalRef = ref(null);
const appAlertRef = ref(null);

const kpiData = computed(() => dashboardStore.kpiData);
const ordersToConfirm = computed(() => dashboardStore.ordersToConfirm);
const revenueStats = computed(() => dashboardStore.revenueStats);
const revenueData = computed(() => dashboardStore.revenueData);
const bestSellers = computed(() => dashboardStore.bestSellers);

const currentPage = ref(1);
const pageSize = 5;
const customDateRange = ref([]);

const paginatedOrders = computed(() => {
  const start = (currentPage.value - 1) * pageSize;
  const end = start + pageSize;
  return ordersToConfirm.value.slice().sort((a, b) => b.id - a.id).slice(start, end);
});

const isDetailsModalVisible = ref(false);
const modalTitle = ref('');
const modalItems = ref([]);
const modalType = ref('');
const activeFilter = ref('today');

const filterPeriods = [
  { text: 'Hôm nay', value: 'today'},
  { text: '7 ngày qua', value: '7d'},
  { text: '30 ngày qua', value: '30d'},
];

const formatCurrency = (v) => {
  if (v === undefined || v === null) return '0 đ';
  return new Intl.NumberFormat('vi-VN').format(v) + ' đ';
};

const revenueOptions = computed(() => {
  if (!revenueData.value?.labels?.length) return { title: { text: 'Chưa có dữ liệu doanh thu', left: 'center', top: 'middle' } };
  const isSingleDay = revenueData.value.labels.length <= 1;
  return {
    tooltip: {
      trigger: 'axis',
      formatter: (params) => `${params[0].name}<br/>Doanh thu: ${formatCurrency(params[0].value)}`
    },
    xAxis: { type: 'category', data: revenueData.value.labels, boundaryGap: isSingleDay },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: (v) => new Intl.NumberFormat('vi-VN').format(v / 1000000) + ' Tr' }
    },
    series: [{
      name: 'Doanh thu',
      type: isSingleDay ? 'bar' : 'line',
      smooth: true,
      data: revenueData.value.data,
      areaStyle: isSingleDay ? null : { color: 'rgba(59, 130, 246, 0.1)' },
      itemStyle: { color: '#3b82f6' },
      barWidth: isSingleDay ? '20%' : null
    }]
  };
});

const revenueComparisonOptions = computed(() => {
  const realized = kpiData.value.realizedRevenue || 0;
  const pending = kpiData.value.pendingRevenue || 0;
  const shipping = kpiData.value.shippingRevenue || 0;

  if (realized === 0 && pending === 0 && shipping === 0) {
    return { title: { text: 'Chưa có dữ liệu so sánh', left: 'center', top: 'middle' } };
  }

  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' },
      formatter: (params) => `${params[0].name}: ${formatCurrency(params[0].value)}`
    },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: {
      type: 'category',
      data: ['Thực tế', 'Tạm tính', 'Vận chuyển'],
    },
    yAxis: {
      type: 'value',
      axisLabel: { formatter: (v) => new Intl.NumberFormat('vi-VN').format(v / 1000) + ' K' }
    },
    series: [{
      name: 'Doanh thu',
      type: 'bar',
      data: [
        { value: realized, itemStyle: { color: '#10b981' } },
        { value: pending, itemStyle: { color: '#f59e0b' } },
        { value: shipping, itemStyle: { color: '#6366f1' } }
      ],
      barWidth: '40%',
      label: {
        show: true,
        position: 'top',
        formatter: (params) => formatCurrency(params.value)
      }
    }]
  };
});

const orderTypeOptions = computed(() => {
  const stats = revenueStats.value;
  if (!stats || (stats.online === 0 && stats.inStore === 0)) return { title: { text: 'Không có dữ liệu loại đơn', left: 'center', top: 'middle' } };
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ₫ ({d}%)' },
    legend: { orient: 'horizontal', bottom: '0%' },
    color: ['#10b981', '#3b82f6'],
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: stats.online || 0, name: 'Online' },
        { value: stats.inStore || 0, name: 'Tại Quầy' }
      ],
      label: {
        show: true,
        formatter: (params) => `${params.name}\n${formatCurrency(params.value)}`
      }
    }]
  };
});

const paymentMethodOptions = computed(() => {
  const stats = revenueStats.value;
  if (!stats || (stats.cash === 0 && stats.transfer === 0)) return { title: { text: 'Không có dữ liệu thanh toán', left: 'center', top: 'middle' } };
  return {
    tooltip: { trigger: 'item', formatter: '{b}: {c} ₫ ({d}%)' },
    legend: { orient: 'horizontal', bottom: '0%' },
    color: ['#7c3aed', '#f59e0b'],
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      data: [
        { value: stats.cash || 0, name: 'Tiền Mặt' },
        { value: stats.transfer || 0, name: 'Chuyển Khoản' }
      ],
      label: {
        show: true,
        formatter: (params) => `${params.name}\n${formatCurrency(params.value)}`
      }
    }]
  };
});

const bestSellersOptions = computed(() => {
  const products = bestSellers.value;
  if (!products?.length) return { title: { text: 'Chưa có sản phẩm bán chạy', left: 'center', top: 'middle' } };
  const sorted = [...products].slice(0, 5);
  return {
    tooltip: {
      trigger: 'axis',
      axisPointer: { type: 'shadow' }
    },
    grid: { left: '3%', right: '4%', bottom: '15%', top: '10%', containLabel: true },
    xAxis: {
      type: 'category',
      data: sorted.map(p => p.name),
      axisLabel: { interval: 0, rotate: 15 }
    },
    yAxis: {
      type: 'value',
      minInterval: 1
    },
    series: [{
      name: 'Đã bán',
      type: 'bar',
      data: sorted.map(p => p.sold),
      barWidth: 35,
      itemStyle: { color: '#10b981' }
    }]
  };
});

onMounted(async () => {
  await dashboardStore.fetchDashboardData(activeFilter.value);
  if (kpiData.value.lowStockItems > 0) {
    setTimeout(() => appAlertRef.value?.warning('Có sản phẩm sắp hết hàng!', 'Cảnh báo kho'), 1000);
  }
});

const handleCustomDateChange = async (val) => {
  if (val?.length === 2) {
    activeFilter.value = 'custom';
    await dashboardStore.fetchDashboardData('custom', val[0], val[1]);
  } else {
    setActiveFilter('today');
  }
  currentPage.value = 1;
};

const setActiveFilter = async (period) => {
  activeFilter.value = period;
  customDateRange.value = [];
  await dashboardStore.fetchDashboardData(period);
  currentPage.value = 1;
};

const handlePageChange = (page) => currentPage.value = page;
const goToOrderManagement = (id) => router.push({ name: 'AdminBillDetail', params: { id } });

const openDetailsModal = async (type) => {
  modalType.value = type;
  if (type === 'newOrders') {
    modalTitle.value = 'Đơn hàng mới';
    await dashboardStore.fetchNewOrdersDetail();
    modalItems.value = dashboardStore.modalDetails.newOrders;
  } else {
    modalTitle.value = 'Sản phẩm sắp hết hàng';
    await dashboardStore.fetchLowStockDetail();
    modalItems.value = dashboardStore.modalDetails.lowStock;
  }
  isDetailsModalVisible.value = true;
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');
.dashboard-page { padding: 20px; background-color: #f3f4f6; min-height: 100vh; }
.full-dashboard-card { background-color: #ffffff; border-radius: 12px; padding: 20px; margin-bottom: 20px; }
.full-dashboard-card :deep(.el-card__body) { padding: 0 !important; }
.page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; flex-wrap: wrap; gap: 16px; padding: 0 10px; }
.page-header h1 { font-size: 24px; font-weight: 700; color: #1f2937; margin: 0; }
.page-header p { color: #6b7280; font-size: 14px; margin: 0; }


.filter-controls {
  display: flex;
  gap: 10px;
  align-items: center;
}

.filter-btn-ep {
  margin: 0 !important;
}

.custom-date-picker {
  width: 320px !important;
}

.best-sellers-container {
  height: 260px !important;
}

.kpi-grid-ep {
  display: grid;
  grid-template-columns: repeat(5, minmax(0, 1fr));
  gap: 15px;
  margin-bottom: 24px;
  padding: 0 10px;
}
@media (max-width: 1200px) {
  .kpi-grid-ep {
    grid-template-columns: repeat(3, minmax(0, 1fr));
  }
}
@media (max-width: 768px) {
  .kpi-grid-ep {
    grid-template-columns: repeat(2, minmax(0, 1fr));
  }
}
@media (max-width: 480px) {
  .kpi-grid-ep {
    grid-template-columns: 1fr;
  }
}
.kpi-card-ep { display: flex; align-items: center; background-color: #f8f8f8; border: 1px solid #ebebeb; }
:deep(.kpi-card-ep .el-card__body) { padding: 20px !important; display: flex; align-items: center; width: 100%; }
.kpi-card-ep.interactive { cursor: pointer; transition: all 0.2s; }
.kpi-card-ep.interactive:hover { transform: translateY(-2px); box-shadow: 0 4px 8px rgba(0, 0, 0, 0.05) !important; }
.icon-wrapper { width: 48px; height: 48px; border-radius: 50%; display: flex; align-items: center; justify-content: center; color: white; flex-shrink: 0; }
.bg-blue { background-color: #3b82f6; } .bg-green { background-color: #10b981; } .bg-red { background-color: #ef4444; } .bg-orange { background-color: #f59e0b; } .bg-indigo { background-color: #6366f1; } .bg-teal { background-color: #14b8a6; }
.card-content { margin-left: 15px; }
.card-content .card-title { color: #6b7280; font-size: 14px; margin: 0; font-weight: 500; }
.card-content .card-value { font-size: 20px; font-weight: 700; color: #1f2937; margin: 4px 0 0 0; }
.main-grid-ep { padding: 0 10px; }
.equal-height-row { display: flex; flex-wrap: wrap; align-items: stretch; }
.fill-height { height: 100%; display: flex; flex-direction: column; }
.fill-height :deep(.el-card__body) { flex-grow: 1; }
.mb-4 { margin-bottom: 20px; }
.card { border-radius: 8px; border: 2px solid #e0e0e0; background-color: #ffffff; }
.card :deep(.el-card__header) { padding: 16px 20px !important; border-bottom: 1px solid #f3f4f6 !important; }
.chart-container { height: 400px; position: relative; }
.chart { height: 100%; }
.order-list-card :deep(.el-card__body) { padding: 20px !important; }
.activity-list { list-style: none; padding: 0; margin: 0; }
.activity-item { display: flex; justify-content: space-between; align-items: center; padding: 12px 0; border-bottom: 1px solid #f3f4f6; }
.activity-item:last-child { border-bottom: none; }
.item-info .item-title { font-weight: 600; font-size: 14px; color: #374151; margin: 0; }
.item-info .item-subtitle { color: #9ca3af; font-size: 13px; margin: 0; }
.item-details { text-align: right; }
.item-details .item-value { font-weight: 600; color: #111827; font-size: 14px; margin-bottom: 4px; }
.card-footer { padding: 10px 20px; border-top: 1px solid #f3f4f6; display: flex; justify-content: flex-end; }
.modal-list { list-style: none; padding: 0; }
.modal-list-item { display: flex; justify-content: space-between; padding: 12px 0; border-bottom: 1px solid #f3f4f6; }
.error-text { color: #ef4444 !important; }
.empty-state { text-align: center; padding: 20px 0; }
</style>
