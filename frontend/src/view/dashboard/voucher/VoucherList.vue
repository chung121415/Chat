<template>
  <div class="voucher-container">
    <el-card class="box-card" shadow="hover">
      <h1>Quản lý Voucher</h1>

      <div class="top-bar">
        <div class="filter-area">
          <el-input
            v-model="searchTerm"
            placeholder="Tìm kiếm tên/mã voucher..."
            clearable
            class="search-input-el"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select v-model="statusFilter" placeholder="Lọc theo trạng thái" clearable style="width: 180px;">
            <el-option label="Đang diễn ra" value="active" />
            <el-option label="Sắp diễn ra" value="upcoming" />
            <el-option label="Hết hạn" value="expired" />
            <el-option label="Hết lượt" value="out_of_quantity" />
            <el-option label="Đã hủy" value="cancelled" />
          </el-select>

          <el-select v-model="typeFilter" placeholder="Lọc theo loại" clearable style="width: 150px;">
            <el-option label="Phần trăm (%)" value="percent" />
            <el-option label="Tiền mặt (VNĐ)" value="fixed" />
          </el-select>
        </div>

        <el-button type="primary" @click="openModal(null, false)" class="btn-add-el">
          <el-icon><Plus /></el-icon> Thêm mới
        </el-button>
      </div>

      <div class="table-wrapper">
        <el-table :data="filteredVouchers" stripe style="width: 100%" class="voucher-table-el">
          <el-table-column type="index" label="#" width="50" align="center" />

          <el-table-column prop="code" label="Mã" width="120">
            <template #default="scope">
              <span class="code-text">{{ scope.row.code }}</span>
            </template>
          </el-table-column>

          <el-table-column prop="name" label="Tên Voucher" min-width="180" show-overflow-tooltip />

          <el-table-column label="Giá trị" width="130" align="right">
            <template #default="scope">
              <span class="font-weight-bold text-price">
                {{ scope.row.discountType === 'percent' ? scope.row.discountValue + '%' : formatCurrency(scope.row.discountValue) }}
              </span>
            </template>
          </el-table-column>

          <el-table-column label="Bắt đầu" width="120" align="center">
            <template #default="scope">
              <span>{{ formatDate(scope.row.startDate) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="Kết thúc" width="120" align="center">
            <template #default="scope">
              <span>{{ formatDate(scope.row.endDate) }}</span>
            </template>
          </el-table-column>

          <el-table-column label="Đã dùng/Tổng" width="120" align="center">
            <template #default="scope">
              {{ scope.row.quantity === null ? '∞' : `${scope.row.usageCount} / ${scope.row.quantity}` }}
            </template>
          </el-table-column>

          <el-table-column label="Trạng thái" width="130" align="center">
            <template #default="scope">
              <el-tag :type="getStatusType(scope.row)" effect="dark" size="small">
                {{ getStatusText(scope.row) }}
              </el-tag>
            </template>
          </el-table-column>

          <el-table-column label="Hành động" width="150" align="center" fixed="right">
            <template #default="scope">
              <el-button
                type="info"
                :icon="View"
                size="small"
                circle
                @click="openModal(scope.row, true)"
                title="Xem chi tiết"
              />
              <el-button
                type="primary"
                :icon="Edit"
                size="small"
                circle
                @click="openModal(scope.row, false)"
                title="Chỉnh sửa"
              />
              <el-button
                type="danger"
                :icon="Delete"
                size="small"
                circle
                @click="deleteVoucher(scope.row.id)"
                title="Xóa"
              />
            </template>
          </el-table-column>
        </el-table>
      </div>
    </el-card>

    <VoucherModal
      v-model="showModal"
      :voucherData="selectedVoucher"
      :isViewOnly="isViewOnly"
      @close="closeModal"
      @save-success="onSaveSuccess"
      @save-error="onSaveError"
    />

    <AppModal ref="appModal" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { ElMessage } from 'element-plus';
import { Search, Plus, Edit, Delete, View } from '@element-plus/icons-vue';
import VoucherService from "@/services/VoucherService.js";
import VoucherModal from "@/components/VoucherModal.vue";
import AppModal from "@/components/AppModal.vue";
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const vouchers = ref([]);
const searchTerm = ref("");
const showModal = ref(false);
const selectedVoucher = ref(null);
const isViewOnly = ref(false);
const appModal = ref(null);
const statusFilter = ref(null);
const typeFilter = ref(null);

const filteredVouchers = computed(() => {
  let result = vouchers.value;
  if (searchTerm.value) {
    const term = searchTerm.value.toLowerCase();
    result = result.filter((v) =>
      (v.name && v.name.toLowerCase().includes(term)) ||
      (v.code && v.code.toLowerCase().includes(term))
    );
  }
  if (statusFilter.value) {
    result = result.filter(v => getStatusFilterKey(v) === statusFilter.value);
  }
  if (typeFilter.value) {
    result = result.filter(v => v.discountType === typeFilter.value);
  }
  return result;
});

const loadVouchers = async () => {
  try {
    const data = await VoucherService.getAllVouchers();
    vouchers.value = data;
  } catch (err) {
    appModal.value.show({
      title: 'Lỗi',
      message: 'Không thể tải danh sách voucher.'
    });
  }
};

const deleteVoucher = async (id) => {
  const confirmed = await appModal.value.show({
    title: 'Xác nhận xóa',
    message: 'Bạn có chắc muốn xóa voucher này không?',
    isConfirm: true,
    confirmText: 'Xác nhận',
    cancelText: 'Hủy'
  });
  if (!confirmed) return;
  try {
    await VoucherService.deleteVoucher(id);
    ElMessage.success('Đã xóa voucher thành công.');
    loadVouchers();
  } catch (err) {
    ElMessage.error('Đã có lỗi xảy ra khi xóa voucher.');
  }
};

const openModal = (voucher, viewOnly = false) => {
  if (voucher) {
    selectedVoucher.value = { ...voucher };
  } else {
    selectedVoucher.value = null;
  }
  isViewOnly.value = viewOnly;
  showModal.value = true;
};

const closeModal = () => {
  showModal.value = false;
  selectedVoucher.value = null;
  isViewOnly.value = false;
};

const onSaveSuccess = () => {
  closeModal();
  loadVouchers();
  ElMessage.success('Đã lưu thông tin voucher thành công!');
};

const onSaveError = (errorMessage) => {
  ElMessage.error(errorMessage);
};

const getStatusFilterKey = (v) => {
  if (v.status !== 1) return "cancelled";
  const now = new Date(); now.setHours(0, 0, 0, 0);
  const start = new Date(v.startDate); start.setHours(0, 0, 0, 0);
  const end = new Date(v.endDate); end.setHours(0, 0, 0, 0);
  if (v.quantity !== null && v.usageCount >= v.quantity) return "out_of_quantity";
  if (now > end) return "expired";
  if (now < start) return "upcoming";
  return "active";
};

const getStatusType = (v) => {
  const statusKey = getStatusFilterKey(v);
  if (statusKey === 'cancelled' || statusKey === 'expired' || statusKey === 'out_of_quantity') return "info";
  if (statusKey === 'upcoming') return "warning";
  if (statusKey === 'active') return "success";
  return "info";
};

const getStatusText = (v) => {
  const statusKey = getStatusFilterKey(v);
  if (statusKey === 'cancelled') return "Đã hủy";
  if (statusKey === 'out_of_quantity') return "Hết lượt";
  if (statusKey === 'expired') return "Hết hạn";
  if (statusKey === 'upcoming') return "Sắp diễn ra";
  if (statusKey === 'active') return "Đang diễn ra";
  return "Không rõ";
};

const formatCurrency = (value) => {
  if (value === null || value === undefined) return "0 ₫";
  return Number(value).toLocaleString("vi-VN") + " ₫";
};

const formatDate = (dateString) => {
  if (!dateString) return "";
  const date = new Date(dateString);
  const d = date.getDate().toString().padStart(2, '0');
  const m = (date.getMonth() + 1).toString().padStart(2, '0');
  const y = date.getFullYear();
  return `${d}/${m}/${y}`;
};

const stompClient = ref(null);

const connectWebSocket = () => {
  const client = new Client();
  client.webSocketFactory = () => {
    return new SockJS('http://localhost:8080/ws-connect');
  };

  client.onConnect = (frame) => {
    client.subscribe('/topic/vouchers', (message) => {
      loadVouchers();
    });
  };

  client.onStompError = (frame) => {
    console.error('STOMP error in VoucherList.vue:', frame);
  };

  stompClient.value = client;
  client.activate();
};

onMounted(() => {
  loadVouchers();
  connectWebSocket();
});

onUnmounted(() => {
  if (stompClient.value) {
    stompClient.value.deactivate();
  }
});
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

.voucher-container {
  padding: 2rem;
  background-color: #f3f4f6;
  min-height: 100vh;
  font-family: 'Roboto', sans-serif;
}

.box-card {
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
}

h1 {
  font-size: 1.8rem;
  font-weight: 700;
  margin-bottom: 1.5rem;
  color: #111827;
  display: flex;
  align-items: center;
  gap: 10px;
}

.top-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 1.5rem;
  padding-bottom: 15px;
  border-bottom: 1px solid #ebeef5;
}

.filter-area {
  display: flex;
  gap: 15px;
  align-items: center;
}

.search-input-el {
  width: 300px;
}

.btn-add-el {
  height: 40px;
  font-weight: 500;
}

.table-wrapper {
  overflow-x: auto;
}

.font-weight-bold {
  font-weight: 600;
  color: #303133;
}

.text-price {
  color: #e6a23c;
}

.code-text {
  font-family: monospace;
  font-weight: 600;
  color: #4f46e5;
}

:deep(.el-table th) {
  background-color: #f5f7fa !important;
}
</style>
