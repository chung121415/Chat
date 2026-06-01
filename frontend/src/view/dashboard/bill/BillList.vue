<template>
   <div class="page-container">
    <el-card shadow="always" class="main-card">

        <div class="header-row">
      <h2 class="page-title">QUẢN LÝ ĐƠN HÀNG</h2>
     </div>

        <div class="filter-section">
      <el-row :gutter="10">
            <el-col :span="7">
        <span class="filter-label">Từ khóa tìm kiếm</span>
        <el-input
         v-model="searchQuery"
         placeholder="Mã , Tên KH, SĐT..."
         clearable
        >
         <template #prefix><el-icon><Search /></el-icon></template>
        </el-input>
       </el-col>

            <el-col :span="6">
        <span class="filter-label">Trạng thái</span>
         <el-select
          v-model="statusFilter"
          placeholder="Tất cả"
          style="width: 100%"
          popper-class="status-select-popper"
         >
          <el-option label="Tất cả" value="" />
          <el-option label="Chờ xác nhận" :value="1" />
          <el-option label="Đã xác nhận" :value="2" />
          <el-option label="Chờ vận chuyển" :value="3" />
          <el-option label="Đang giao" :value="4" />
          <el-option label="Giao hàng thành công" :value="9" />
          <el-option label="Đã hoàn thành" :value="5" />
          <el-option label="Yêu cầu trả hàng" :value="6" />
          <el-option label="Giao hàng thất bại" :value="7" />
          <el-option label="Trả hàng thành công" :value="8" />
          <el-option label="Đã hủy" :value="0" />
         </el-select>
       </el-col>

            <el-col :span="6">
        <span class="filter-label">Loại đơn</span>
        <el-select
         v-model="orderTypeFilter"
         placeholder="Tất cả"
         style="width: 100%"
        >
         <el-option label="Tất cả" value="" />
         <el-option label="Tại quầy" :value="0" />
         <el-option label="Online" :value="1" />
        </el-select>
       </el-col>

            <el-col :span="5" style="display: flex; align-items: flex-end;">
        <el-button
         @click="toggleSortOrder"
         style="width: 100%;"
        >
         <el-icon style="margin-right: 5px"><Sort /></el-icon>
         {{ sortOrder === 'desc' ? 'Mới nhất' : 'Cũ nhất' }}
        </el-button>
       </el-col>
      </el-row>
     </div>

        <el-table
      v-loading="isLoading"
      :data="paginatedBills"
      style="width: 100%; margin-top: 15px;"
      border
      stripe
      header-cell-class-name="table-header-custom"
      size="large"
      empty-text="Không tìm thấy đơn hàng nào"
      @row-click="handleRowClick"
     >
          <el-table-column label="STT" width="60" align="center">
       <template #default="{ $index }">
        {{ (pagination.currentPage - 1) * pagination.itemsPerPage + $index + 1 }}
       </template>
      </el-table-column>

          <el-table-column label="MÃ HĐ" width="110" align="center">
       <template #default="{ row }">
        <span class="code-text">{{ row.code }}</span>
       </template>
      </el-table-column>

          <el-table-column label="KHÁCH HÀNG" min-width="160" show-overflow-tooltip>
       <template #default="{ row }">
        <div class="customer-info">
         <span class="cust-name">{{ row.customer ? row.customer.name : (row.consigneeName || 'Khách lẻ') }}</span>
         <span class="cust-phone" v-if="row.phoneNumber">{{ row.phoneNumber }}</span>
        </div>
       </template>
      </el-table-column>

          <el-table-column label="NHÂN VIÊN" width="150" show-overflow-tooltip>
       <template #default="{ row }">
        {{ row.staff ? row.staff.name : '—' }}
       </template>
      </el-table-column>

          <el-table-column label="LOẠI" width="100" align="center">
       <template #default="{ row }">
        <el-tag
         :class="row.orderType === 0 ? 'tag-no-border' : ''"
         :type="row.orderType === 1 ? 'warning' : 'info'"
         size="small"
         :effect="row.orderType === 1 ? 'plain' : 'light'"
        >
         {{ getBillType(row.orderType) }}
        </el-tag>
       </template>
      </el-table-column>

          <el-table-column label="NGÀY TẠO" width="120" align="center">
       <template #default="{ row }">
        <div class="date-cell">
         <span class="date-part">{{ formatDate(row.createDate).split(' ')[0] }}</span>
         <span class="time-part">{{ formatDate(row.createDate).split(' ')[1] }}</span>
        </div>
       </template>
      </el-table-column>

          <el-table-column label="TỔNG TIỀN" width="130" align="right">
       <template #default="{ row }">
        <span class="price-text">{{ formatCurrency(row.grandTotal) }}</span>
       </template>
      </el-table-column>

          <el-table-column label="TRẠNG THÁI" width="150" align="center">
       <template #default="{ row }">
        <el-tag :type="getStatusType(row.status)" effect="light" round size="small" class="status-tag">
         {{ getStatusText(row.status) }}
        </el-tag>
       </template>
      </el-table-column>
      </el-table>

        <div class="pagination-row" v-if="totalElements > 0">
      <el-pagination
       v-model:current-page="pagination.currentPage"
       v-model:page-size="pagination.itemsPerPage"
       :page-sizes="[10, 20, 50]"
       layout="total, sizes, prev, pager, next, jumper"
       :total="totalElements"
       background
      />
     </div>
    </el-card>

      <AppModal ref="appModal" />
    <AppAlert ref="appAlert" />
   </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, onUnmounted, watch } from 'vue';
import { useRouter } from 'vue-router';
import { useDebounceFn } from '@vueuse/core';
import { Search, Sort } from '@element-plus/icons-vue';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

import BillService from '@/services/BillService.js';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();
const appModal = ref(null);
const appAlert = ref(null);


const bills = ref([]);
const searchQuery = ref('');
const statusFilter = ref("");
const orderTypeFilter = ref("");
const sortOrder = ref('asc');
const isLoading = ref(false);

const pagination = reactive({
  currentPage: 1,
  itemsPerPage: 10,
});
const totalPages = ref(1);
const totalElements = ref(0);



const fetchBills = async () => {
  isLoading.value = true;
  try {
    const page = pagination.currentPage - 1;
    const size = pagination.itemsPerPage;

    const response = await BillService.getAllBills(
      page,
      size,
      'createDate',
      sortOrder.value,
      (statusFilter.value === "" || statusFilter.value === null) ? 'all' : statusFilter.value,
      orderTypeFilter.value === "" ? null : orderTypeFilter.value,
      searchQuery.value
    );

    console.log("API Response:", response);

    
    let data = [];
    let total = 0;
    let pages = 0;

    if (response?.data?.content) {
      
      data = response.data.content;
      total = response.data.totalElements;
      pages = response.data.totalPages;
    } else if (response?.content) {
      
      data = response.content;
      total = response.totalElements;
      pages = response.totalPages;
    } else if (Array.isArray(response?.data)) {
      
      data = response.data;
      total = response.data.length;
    } else if (Array.isArray(response)) {
      
      data = response;
      total = response.length;
    }

    bills.value = data || [];
    totalElements.value = total || 0;
    totalPages.value = pages || 0;

  } catch (err) {
    console.error("Lỗi tải đơn hàng:", err);
    if(appAlert.value) appAlert.value.show('Không thể tải danh sách đơn hàng.', 'Lỗi kết nối', 'error');
  } finally {
    isLoading.value = false;
  }
};

const stompClient = ref(null);

const connectWebSocket = () => {
  const client = new Client();
  client.webSocketFactory = () => {
    return new SockJS('http://localhost:8080/ws-connect');
  };

  client.onConnect = (frame) => {
    client.subscribe('/topic/new-order', (message) => {
      console.log("WebSocket event: new-order received!");
      fetchBills();
    });
  };

  client.onStompError = (frame) => {
    console.error('STOMP error in BillList.vue:', frame);
  };

  stompClient.value = client;
  client.activate();
};

onMounted(() => {
  fetchBills();
  connectWebSocket();
});

onUnmounted(() => {
  if (stompClient.value) {
    stompClient.value.deactivate();
  }
});


watch(() => pagination.currentPage, fetchBills);
watch(() => pagination.itemsPerPage, () => {
  pagination.currentPage = 1;
  fetchBills();
});

const debouncedFetch = useDebounceFn(() => {
  pagination.currentPage = 1;
  fetchBills();
}, 500);

watch(searchQuery, debouncedFetch);
watch([statusFilter, orderTypeFilter, sortOrder], () => {
  pagination.currentPage = 1;
  fetchBills();
});

const resetFilters = () => {
  searchQuery.value = '';
  statusFilter.value = null;
  orderTypeFilter.value = null;
  sortOrder.value = 'asc';
  pagination.currentPage = 1;
  fetchBills();
};

const toggleSortOrder = () => {
  sortOrder.value = sortOrder.value === 'desc' ? 'asc' : 'desc';
};

const paginatedBills = computed(() => Array.isArray(bills.value) ? bills.value : []);

const handleRowClick = (row) => {
  router.push({ name: 'AdminBillDetail', params: { id: row.code } });
};



const formatDate = (dateStr) => {
  if (!dateStr) return '—';
  const date = new Date(dateStr);
  const d = String(date.getDate()).padStart(2, '0');
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const y = date.getFullYear();
  const h = String(date.getHours()).padStart(2, '0');
  const min = String(date.getMinutes()).padStart(2, '0');
  return `${d}/${m}/${y} ${h}:${min}`;
};

const formatCurrency = (value) => {
  if (value == null || isNaN(value)) return '0 ₫';
  return Number(value).toLocaleString('vi-VN', { style: 'currency', currency: 'VND' });
};

const getBillType = (type) => {
  return type === 1 ? 'Online' : 'Tại quầy';
};

const getStatusText = (status) => {
  switch (status) {
    case 1: return 'Chờ xác nhận';
    case 2: return 'Đã xác nhận';
    case 3: return 'Chờ vận chuyển';
    case 4: return 'Đang giao';
    case 9: return 'Giao hàng thành công';
    case 5: return 'Hoàn thành';
    case 6: return 'Yêu cầu trả hàng';
    case 7: return 'Giao hàng thất bại';
    case 8: return 'Trả hàng thành công';
    case 0: return 'Đã hủy';
    default: return '—';
  }
};

const getStatusType = (status) => {
  switch (status) {
    case 1: return 'warning';
    case 2: return 'info';
    case 3: return 'primary';
    case 4: return 'primary';
    case 9: return 'success';
    case 5: return 'success';
    case 6: return 'warning';
    case 7: return 'danger';
    case 8: return 'success';
    case 0: return 'danger';
    default: return 'info';
  }
};
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.page-container {
   padding: 24px;
   background-color: #f5f7fa;
   min-height: 100vh;
   font-family: 'Roboto', sans-serif !important;
}

:deep(.el-table), :deep(.el-button), :deep(.el-input__inner), :deep(.el-select) {
   font-family: 'Roboto', sans-serif !important;
   font-size: 14px;
}

.header-row {
   display: flex;
   justify-content: space-between;
   align-items: center;
   margin-bottom: 20px;
}

.page-title {
   font-size: 34px;
   font-weight: 700;
   color: #1a1a1a;
   margin: 0;
   text-transform: uppercase;
   letter-spacing: -0.5px;
}

.main-card {
   border-radius: 8px;
   border: none;
   box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
   background: #fff;
}

.filter-section {
   margin-bottom: 10px;
   background-color: #f9fafb;
   padding: 15px;
   border-radius: 6px;
   border: 1px solid #ebeef5;
}

.filter-label {
   display: block;
   font-size: 13px;
   font-weight: 600;
   color: #606266;
   margin-bottom: 6px;
}


.code-text {
   font-family: monospace;
   font-weight: 600;
   color: #409eff;
   background-color: #ecf5ff;
   padding: 2px 6px;
   border-radius: 4px;
   font-size: 13px;
}

.customer-info {
   display: flex;
   flex-direction: column;
   line-height: 1.4;
}
.cust-name { font-weight: 600; color: #303133; font-size: 14px; display: block; }
.cust-phone { font-size: 12px; color: #909399; margin-top: 2px; }


.date-cell {
   display: flex;
   flex-direction: column;
   align-items: center;
   line-height: 1.3;
}
.time-part {
   font-size: 12px;
   color: #909399;
}

.price-text {
   font-weight: 700;
   color: #f56c6c;
}


.tag-no-border {
   border: none !important;
   background-color: #f4f4f5 !important;
   color: #909399 !important;
}

.status-tag {
   width: 100%;
   white-space: nowrap;
   padding: 4px 0;
}

.action-group { display: flex; justify-content: center; gap: 8px; }

:deep(.table-header-custom) {
   background-color: #f8f9fa !important;
   color: #606266;
   font-weight: 700;
   text-transform: uppercase;
   font-size: 13px;
   text-align: center !important;
}

:deep(.el-table__row) {
   cursor: pointer;
}

.pagination-row {
   margin-top: 20px;
   display: flex;
   justify-content: flex-end;
}

:global(.status-select-popper .el-select-dropdown__wrap) {
   max-height: 450px !important;
}
</style>
