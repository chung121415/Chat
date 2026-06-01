<template>
  <div class="bill-detail-page">
    <el-container class="container-wrapper">

      <div class="bill-content-wrapper">

        <el-header class="header">
          <div class="header-left">
            <el-button @click="goBack" class="btn-back" text bg>
              <el-icon><Back /></el-icon>
              Quay lại
            </el-button>
            <h1 class="page-title">Chi tiết đơn hàng #{{ bill ? bill.code : '...' }}</h1>
            <el-button @click="printInvoice" type="primary" class="btn-print-invoice" plain style="margin-left: 15px;">
              <el-icon><Printer /></el-icon>
              Xuất hóa đơn
            </el-button>
          </div>

          <div class="header-right" v-if="bill">
            <div class="current-status-box">
              <span class="status-label">Trạng thái hiện tại:</span>
              <el-tag :type="getStatusTagType(bill.status)" size="large" effect="dark" round>
                {{ getStatusText(bill.status) }}
              </el-tag>
            </div>
          </div>
        </el-header>

        <el-main class="main-content-area">
          <el-row v-if="isLoading" justify="center">
            <el-col :span="24" class="loading-state">
              <el-icon class="is-loading" style="font-size: 32px;"><Loading /></el-icon>
              <p>Đang tải dữ liệu...</p>
            </el-col>
          </el-row>

          <el-row v-else-if="errorMessage" justify="center">
            <el-col :span="24" class="error-state">
              <el-icon style="font-size: 32px; color: #f56c6c;"><WarningFilled /></el-icon>
              <p>{{ errorMessage }}</p>
              <el-button @click="goBack" type="danger" plain>Quay lại danh sách</el-button>
            </el-col>
          </el-row>

          <el-row :gutter="20" v-if="bill">

            <el-col :span="16" class="left-column">

              <el-card class="info-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <el-icon><User /></el-icon>
                    <span>Thông tin khách hàng</span>
                  </div>
                </template>
                <div class="info-grid">
                  <div class="info-group">
                    <label>Họ và tên:</label>
                    <span>{{ bill.consigneeName }}</span>
                  </div>
                  <div class="info-group">
                    <label>Số điện thoại:</label>
                    <span>{{ bill.phoneNumber }}</span>
                  </div>
                  <div class="info-group">
                    <label>Email:</label>
                    <span>{{ bill.email || 'Không có' }}</span>
                  </div>
                  <div class="info-group full">
                    <label>Địa chỉ giao hàng:</label>
                    <span>{{ bill.shippingAddress }}</span>
                  </div>
                  <el-divider border-style="dashed" class="divider" />
                  <div class="info-group">
                    <label>Nhân viên tạo:</label>
                    <span>{{ bill.staff ? bill.staff.name : 'Hệ thống / Online' }}</span>
                  </div>
                  <div class="info-group">
                    <label>Ngày đặt hàng:</label>
                    <span>{{ formatDate(bill.createDate) }}</span>
                  </div>
                </div>
              </el-card>

              <el-card class="product-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <el-icon><ShoppingCart /></el-icon>
                    <span>Sản phẩm đã mua</span>
                  </div>
                </template>

                <el-table :data="bill.billDetails" style="width: 100%" class="table-products">
                  <el-table-column label="Sản phẩm" min-width="250">
                    <template #default="scope">
                      <div class="product-cell">
                        <div class="product-details">
                          <div class="product-name">{{ scope.row.productDetail?.productName || 'Sản phẩm lỗi' }}</div>
                          <div class="product-variant">
                            {{ scope.row.productDetail?.colorName }} / {{ scope.row.productDetail?.sizeName }}
                          </div>
                        </div>
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column prop="priceAtPurchase" label="Đơn giá" width="120" align="center">
                    <template #default="scope">
                      {{ formatCurrency(scope.row.priceAtPurchase) }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="quantity" label="SL" width="80" align="center">
                    <template #default="scope">
                      x{{ scope.row.quantity }}
                    </template>
                  </el-table-column>
                  <el-table-column label="Thành tiền" width="150" align="right">
                    <template #default="scope">
                      <span class="font-weight-bold">
                        {{ formatCurrency(scope.row.priceAtPurchase * scope.row.quantity) }}
                      </span>
                    </template>
                  </el-table-column>
                </el-table>

                <div class="summary-section">
                  <div class="summary-row">
                    <span>Tổng tiền hàng</span>
                    <span>{{ formatCurrency(bill.subTotal) }}</span>
                  </div>
                  <div class="summary-row">
                    <span>Phí vận chuyển</span>
                    <span>{{ formatCurrency(bill.shippingFee) }}</span>
                  </div>
                  <div class="summary-row discount" v-if="bill.discountValue > 0">
                    <span>Voucher / Giảm giá</span>
                    <span>- {{ formatCurrency(bill.discountValue) }}</span>
                  </div>
                  <div class="summary-row total">
                    <span>Khách phải trả</span>
                    <span class="total-amount">{{ formatCurrency(bill.grandTotal) }}</span>
                  </div>
                  <div class="summary-row payment-method">
                    <el-icon><CreditCard /></el-icon>
                    <span>Phương thức: {{ bill.paymentMethod?.name || 'N/A' }}</span>
                  </div>
                </div>
              </el-card>

            </el-col>

            <el-col :span="8" class="right-column">

              <el-card class="action-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <el-icon><EditPen /></el-icon>
                    <span>Xử lý đơn hàng</span>
                  </div>
                </template>

                <div v-if="bill.status !== 5 && bill.status !== 0 && bill.status !== 8 && bill.status !== 7">
                  <el-form label-position="top">
                    <el-form-item label="Chuyển sang trạng thái:">
                      <el-select v-model="selectedStatus" placeholder="Chọn trạng thái" style="width: 100%;">
                        <el-option
                          v-for="status in statusOptions"
                          :key="status.value"
                          :label="status.label"
                          :value="status.value"
                          :disabled="isStatusDisabled(status.value)"
                          :class="status.class"
                        />
                      </el-select>
                    </el-form-item>

                    <el-form-item label="Ghi chú xử lý (Bắt buộc khi Hủy/Trả hàng):">
                      <el-input
                        v-model="statusNote"
                        :rows="3"
                        type="textarea"
                        placeholder="Nhập ghi chú..."
                      />
                    </el-form-item>
                  </el-form>

                  <el-button
                    type="primary"
                    style="width: 100%; margin-top: 10px;"
                    @click="handleUpdateStatus"
                    :loading="isUpdating"
                    :disabled="isUpdating || selectedStatus === bill.status"
                  >
                    Cập nhật trạng thái
                  </el-button>
                </div>

                <div v-else class="order-locked">
                  <el-icon class="icon-locked"><Lock /></el-icon>
                  <p>Đơn hàng đã {{ getStatusText(bill.status).toLowerCase() }}.<br>Không thể thay đổi trạng thái.</p>
                </div>
              </el-card>

              <el-card class="timeline-card" shadow="hover">
                <template #header>
                  <div class="card-header">
                    <el-icon><Clock /></el-icon>
                    <span>Lịch sử cập nhật</span>
                  </div>
                </template>
                <el-timeline v-if="sortedHistory.length > 0">
                  <el-timeline-item
                    v-for="(history, index) in sortedHistory"
                    :key="history.id || index"
                    :timestamp="formatDate(history.updateDate)"
                    placement="top"
                    :type="getHistoryType(history.status)"
                  >
                    <el-card shadow="never" class="timeline-content-card">
                      <div class="timeline-title">{{ getStatusText(history.status) }}</div>
                      <div v-if="history.note" class="timeline-note">{{ history.note }}</div>
                    </el-card>
                  </el-timeline-item>
                </el-timeline>
                <div v-else class="empty-timeline">
                  Chưa có lịch sử.
                </div>
              </el-card>

            </el-col>
          </el-row>
        </el-main>
      </div>
    </el-container>

    
    <Teleport to="body">
      <div class="print-invoice-container" v-if="bill">
        <div class="invoice-header">
          <h2 class="shop-name">POLO SHOP</h2>
          <p class="shop-address">Đường Trịnh Văn Bô, Nam Từ Liêm, Hà Nội</p>
          <p class="shop-phone">Hotline: 0987.654.321</p>
          <h1 class="invoice-title">HÓA ĐƠN BÁN HÀNG</h1>
          <p class="invoice-code">Mã hóa đơn: #{{ bill.code }}</p>
          <p class="invoice-date">Ngày tạo: {{ formatDate(bill.createDate) }}</p>
        </div>

        <div class="invoice-divider"></div>

        <div class="invoice-details">
          <div class="detail-row">
            <span class="detail-label">Khách hàng:</span>
            <span class="detail-value">{{ bill.consigneeName }}</span>
          </div>
          <div class="detail-row" v-if="bill.phoneNumber">
            <span class="detail-label">Số điện thoại:</span>
            <span class="detail-value">{{ bill.phoneNumber }}</span>
          </div>
          <div class="detail-row" v-if="bill.shippingAddress">
            <span class="detail-label">Địa chỉ nhận:</span>
            <span class="detail-value">{{ bill.shippingAddress }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">Hình thức mua:</span>
            <span class="detail-value">{{ bill.orderType === 1 ? 'Online' : 'Tại quầy' }}</span>
          </div>
          <div class="detail-row">
            <span class="detail-label">Thanh toán:</span>
            <span class="detail-value">{{ bill.paymentMethod?.name || 'N/A' }}</span>
          </div>
        </div>

        <table class="invoice-table">
          <thead>
            <tr>
              <th>Sản phẩm</th>
              <th class="text-center" style="width: 50px;">SL</th>
              <th class="text-right" style="width: 100px;">Đơn giá</th>
              <th class="text-right" style="width: 120px;">Thành tiền</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="item in bill.billDetails" :key="item.id">
              <td>
                <div class="item-name">{{ item.productDetail?.productName || 'Sản phẩm lỗi' }}</div>
                <div class="item-variant">{{ item.productDetail?.colorName }} / {{ item.productDetail?.sizeName }}</div>
              </td>
              <td class="text-center">x{{ item.quantity }}</td>
              <td class="text-right">{{ formatCurrency(item.priceAtPurchase) }}</td>
              <td class="text-right">{{ formatCurrency(item.priceAtPurchase * item.quantity) }}</td>
            </tr>
          </tbody>
        </table>

        <div class="invoice-summary">
          <div class="summary-line">
            <span>Tiền hàng:</span>
            <span>{{ formatCurrency(bill.subTotal) }}</span>
          </div>
          <div class="summary-line" v-if="bill.shippingFee > 0">
            <span>Phí vận chuyển:</span>
            <span>{{ formatCurrency(bill.shippingFee) }}</span>
          </div>
          <div class="summary-line discount" v-if="bill.discountValue > 0">
            <span>Giảm giá:</span>
            <span>- {{ formatCurrency(bill.discountValue) }}</span>
          </div>
          <div class="summary-line grand-total">
            <span>Tổng cộng:</span>
            <span>{{ formatCurrency(bill.grandTotal) }}</span>
          </div>
        </div>

        <div class="invoice-footer">
          <p class="thank-you">Cảm ơn quý khách đã mua sắm tại Polo Shop!</p>
          <p class="note">Hẹn gặp lại quý khách!</p>
        </div>
      </div>
    </Teleport>

    <AppModal ref="appModal" />
    <AppAlert ref="appAlert" />
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Back, User, ShoppingCart, EditPen, Clock, Loading, Lock, WarningFilled, CreditCard, Printer } from '@element-plus/icons-vue';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';
import BillService from '@/services/BillService.js';
import { ElMessage } from 'element-plus';

const route = useRoute();
const router = useRouter();
const appModal = ref(null);
const appAlert = ref(null);

const bill = ref(null);
const isLoading = ref(true);
const isUpdating = ref(false);
const errorMessage = ref('');
const selectedStatus = ref(null);
const statusNote = ref('');

const STATUS_MAP = {
  0: 'Đã hủy',
  1: 'Chờ xác nhận',
  2: 'Đã xác nhận',
  3: 'Chờ vận chuyển',
  4: 'Đang giao',
  5: 'Đã hoàn thành',
  6: 'Yêu cầu trả hàng',
  7: 'Giao hàng thất bại',
  8: 'Trả hàng thành công',
  9: 'Giao hàng thành công'
};

const statusOptions = computed(() => [
  { value: 1, label: 'Chờ xác nhận', class: 'opt-pending' },
  { value: 2, label: 'Đã xác nhận', class: 'opt-confirmed' },
  { value: 3, label: 'Chờ vận chuyển', class: 'opt-shipping' },
  { value: 4, label: 'Đang giao', class: 'opt-delivering' },
  { value: 9, label: 'Giao hàng thành công', class: 'opt-delivered' },
  { value: 5, label: 'Đã hoàn thành', class: 'opt-completed' },
  { value: 6, label: 'Yêu cầu trả hàng', class: 'opt-returned-pending' },
  { value: 7, label: 'Giao hàng thất bại', class: 'opt-failed' },
  { value: 8, label: 'Trả hàng thành công', class: 'opt-returned' },
  { value: 0, label: 'Hủy đơn hàng', class: 'opt-cancelled' },
]);

const isStatusDisabled = (statusValue) => {
  if (!bill.value) return true;
  const currentStatus = bill.value.status;
  
  
  if (statusValue === currentStatus) return true;
  
  
  if (currentStatus === 0 || currentStatus === 5 || currentStatus === 8) {
    return statusValue !== currentStatus;
  }
  
  
  if (currentStatus === 1) {
    return statusValue !== 1 && statusValue !== 2 && statusValue !== 0;
  }

  
  if (currentStatus === 2) {
    return statusValue !== 2 && statusValue !== 3 && statusValue !== 0;
  }

  
  if (currentStatus === 3) {
    return statusValue !== 3 && statusValue !== 4 && statusValue !== 0;
  }

  
  if (currentStatus === 4) {
    return statusValue !== 9 && statusValue !== 7;
  }

  
  if (currentStatus === 7) {
    return statusValue !== 7 && statusValue !== 4 && statusValue !== 0;
  }

  
  if (currentStatus === 9) {
    return statusValue !== 9 && statusValue !== 5 && statusValue !== 6;
  }

  
  if (currentStatus === 6) {
    return statusValue !== 6 && statusValue !== 8 && statusValue !== 5;
  }
  
  return true;
};

const sortedHistory = computed(() => {
  if (!bill.value || !bill.value.billHistory) return [];
  return [...bill.value.billHistory].sort((a, b) => new Date(b.updateDate) - new Date(a.updateDate));
});

const fetchBillDetails = async (id) => {
  isLoading.value = true;
  errorMessage.value = '';
  try {
    const apiData = await BillService.getBillById(id);
    if (!apiData) throw new Error("Không tìm thấy dữ liệu hóa đơn");
    bill.value = apiData;
    const current = apiData.status;
    if (current === 1) selectedStatus.value = 2;
    else if (current === 2) selectedStatus.value = 3;
    else if (current === 3) selectedStatus.value = 4;
    else if (current === 4) selectedStatus.value = 9;
    else if (current === 9) selectedStatus.value = 5;
    else if (current === 6) selectedStatus.value = 8;
    else selectedStatus.value = current;
  } catch (err) {
    console.error(err);
    errorMessage.value = 'Lỗi tải dữ liệu: ' + (err.response?.data?.message || err.message);
  } finally {
    isLoading.value = false;
  }
};

onMounted(() => {
  if (route.params.id) {
    fetchBillDetails(route.params.id);
  }
});

const handleUpdateStatus = async () => {
  if (!appModal.value || !appAlert.value || !bill.value) return;

  if (selectedStatus.value === bill.value.status) {
    appAlert.value.warning('Vui lòng chọn trạng thái mới.');
    return;
  }
  if (isStatusDisabled(selectedStatus.value)) {
    appAlert.value.error('Trạng thái này không hợp lệ trong quy trình hiện tại.');
    return;
  }
  if ((selectedStatus.value === 0 || selectedStatus.value === 6 || selectedStatus.value === 8) && !statusNote.value.trim()) {
    appAlert.value.warning('Bắt buộc nhập ghi chú khi Hủy hoặc Trả hàng.');
    return;
  }

  const confirmed = await appModal.value.show({
    message: `Bạn có chắc muốn đổi trạng thái đơn hàng **#${bill.value.code}** thành **"${getStatusText(selectedStatus.value)}"** không?`,
    type: 'warning'
  });

  if (!confirmed) return;

  isUpdating.value = true;
  try {
    
    await BillService.updateBillStatus(bill.value.id, selectedStatus.value, statusNote.value);

    
    await fetchBillDetails(bill.value.id);

    appAlert.value.success('Cập nhật trạng thái thành công!');
    statusNote.value = '';
  } catch (err) {
    appAlert.value.error('Không thể cập nhật: ' + (err.response?.data?.message || err.message));
  } finally {
    isUpdating.value = false;
  }
};

const goBack = () => {
  ElMessage.info('Quay lại danh sách đơn hàng...');
  router.push({ name: 'AdminBillList' });
};

const printInvoice = () => {
  window.print();
};

const getStatusText = (status) => STATUS_MAP[status] || 'Không xác định';

const getStatusTagType = (status) => {
  switch(status) {
    case 0: return 'danger';
    case 1: return 'warning';
    case 2: return 'primary';
    case 3: return 'info';
    case 4: return 'success';
    case 5: return 'success';
    case 6: return 'warning';
    case 7: return 'danger';
    case 8: return 'success';
    case 9: return 'success';
    default: return 'info';
  }
};

const getHistoryType = (status) => {
  switch(status) {
    case 0: return 'danger';
    case 5: return 'success';
    case 7: return 'danger';
    case 8: return 'success';
    case 9: return 'success';
    default: return 'primary';
  }
};

const formatDate = (dateStr) => {
  if (!dateStr) return '';
  const date = new Date(dateStr);
  if (isNaN(date)) return '';
  return date.toLocaleString('vi-VN', {
    hour: '2-digit', minute: '2-digit', day: '2-digit', month: '2-digit', year: 'numeric'
  });
};

const formatCurrency = (value) => {
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value || 0);
};
</script>

<style>

.print-invoice-container {
  display: none;
}

@media print {
  body {
    background: white !important;
    color: black !important;
    font-size: 11pt;
    margin: 0;
    padding: 0;
  }
  
  
  body > * {
    display: none !important;
  }
  
  
  body > .print-invoice-container {
    display: block !important;
    width: 100% !important;
    padding: 0 !important;
    box-sizing: border-box;
  }
  
  @page {
    size: auto;
    margin: 15mm 10mm;
  }
}

.print-invoice-container {
  font-family: 'Inter', 'Roboto', 'Arial', sans-serif;
  color: #333;
}
.invoice-header {
  text-align: center;
  margin-bottom: 25px;
}
.shop-name {
  font-size: 22pt;
  font-weight: 800;
  margin: 0 0 5px 0;
  letter-spacing: 1px;
  color: #0f172a;
}
.shop-address, .shop-phone {
  font-size: 10pt;
  color: #475569;
  margin: 3px 0;
}
.invoice-title {
  font-size: 18pt;
  font-weight: 800;
  margin: 20px 0 6px 0;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  color: #000;
}
.invoice-code, .invoice-date {
  font-size: 10.5pt;
  margin: 3px 0;
  color: #334155;
}
.invoice-divider {
  border-top: 1.5px dashed #94a3b8;
  margin: 20px 0;
}
.invoice-details {
  margin-bottom: 25px;
  font-size: 10.5pt;
}
.detail-row {
  display: flex;
  margin-bottom: 7px;
}
.detail-label {
  width: 130px;
  font-weight: 600;
  color: #475569;
}
.detail-value {
  flex: 1;
  color: #0f172a;
}
.invoice-table {
  width: 100%;
  border-collapse: collapse;
  margin-bottom: 25px;
  font-size: 10.5pt;
}
.invoice-table th {
  border-bottom: 2px solid #0f172a;
  padding: 10px 5px;
  font-weight: 700;
  color: #0f172a;
  text-align: left;
}
.invoice-table td {
  border-bottom: 1px solid #e2e8f0;
  padding: 12px 5px;
  vertical-align: middle;
}
.item-name {
  font-weight: 600;
  color: #0f172a;
}
.item-variant {
  font-size: 8.5pt;
  color: #64748b;
  margin-top: 3px;
}
.invoice-summary {
  width: 280px;
  margin-left: auto;
  margin-bottom: 35px;
  font-size: 10.5pt;
}
.summary-line {
  display: flex;
  justify-content: space-between;
  margin-bottom: 8px;
  color: #334155;
}
.summary-line.discount {
  color: #ef4444;
}
.summary-line.grand-total {
  border-top: 2px solid #0f172a;
  padding-top: 10px;
  font-weight: 700;
  font-size: 13pt;
  color: #0f172a;
}
.invoice-footer {
  text-align: center;
  margin-top: 40px;
  font-size: 9.5pt;
  color: #64748b;
}
.thank-you {
  font-weight: 600;
  margin-bottom: 6px;
  color: #0f172a;
  font-size: 10.5pt;
}
.note {
  font-style: italic;
}
</style>

<style scoped>
@import 'element-plus/dist/index.css';
@import url('https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap');

body {
  overflow-x: hidden;
}

.bill-detail-page {
  background-color: #f8f9fa;
  min-height: 100vh;
  padding: 30px;
  font-family: 'Inter', sans-serif;
  color: #334155;
}

.container-wrapper {
  max-width: 1200px;
  margin: 0 auto;
  padding: 0;
  overflow-x: hidden;
}

.bill-content-wrapper {
  background: white;
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1), 0 10px 15px rgba(0,0,0,0.05);
  border: 1px solid #e2e8f0;
  width: 100%;
}

.el-header.header {
  height: auto;
  padding: 25px 30px 20px 30px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 15px;
}
.page-title {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1e293b;
  margin: 0;
}
.el-button.btn-back {
  background: white;
  border: 1px solid #e2e8f0;
  color: #64748b;
  font-weight: 500;
  padding: 8px 16px;
  border-radius: 8px;
  height: auto;
}
.el-button.btn-back:hover {
  background: #f1f5f9;
  color: #0f172a;
}
.current-status-box {
  display: flex;
  align-items: center;
  gap: 10px;
  background: #f8fafc;
  padding: 8px 16px;
  border-radius: 30px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.05);
}
.status-label {
  font-weight: 500;
  color: #64748b;
}

.el-main.main-content-area {
  padding: 0 30px 30px 30px;
}

.el-card {
  border-radius: 12px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
  border: 1px solid #e2e8f0;
  margin-bottom: 20px;
}
.el-card :deep(.el-card__header) {
  padding: 15px 20px;
  background: #fff;
}
.card-header {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 1.1rem;
  font-weight: 600;
  color: #334155;
}
.el-card :deep(.el-card__body) {
  padding: 20px;
}
.product-card :deep(.el-card__body) {
  padding: 0;
}

.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 15px 30px;
}
.info-group {
  display: flex;
  flex-direction: column;
}
.info-group.full { grid-column: 1 / -1; }
.info-group label {
  font-size: 0.85rem;
  color: #94a3b8;
  margin-bottom: 4px;
}
.info-group span {
  font-weight: 500;
  color: #0f172a;
  font-size: 1rem;
}
.el-divider.divider {
  grid-column: 1 / -1;
  margin: 5px 0;
}

.el-table.table-products {
  font-family: 'Inter', sans-serif;
  border-radius: 0;
}
.el-table :deep(th) {
  background: #f8fafc !important;
  color: #64748b;
  font-weight: 600;
  font-size: 0.9rem;
  text-transform: uppercase;
}
.el-table :deep(td) {
  padding: 15px 20px;
}
.product-cell { display: flex; gap: 12px; align-items: center; }
.product-name { font-weight: 600; color: #334155; }
.product-variant { font-size: 0.85rem; color: #94a3b8; }
.font-weight-bold { font-weight: 600; }

.summary-section {
  padding: 20px;
  background: #f8fafc;
  border-top: 1px solid #e2e8f0;
}
.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 10px;
  font-size: 0.95rem;
}
.summary-row.discount { color: #ef4444; }
.summary-row.total {
  font-size: 1.2rem;
  font-weight: 700;
  color: #0f172a;
  margin-top: 15px;
  padding-top: 15px;
  border-top: 1px dashed #cbd5e1;
}
.summary-row.payment-method {
  margin-top: 15px;
  font-size: 0.9rem;
  color: #64748b;
  justify-content: flex-end;
  align-items: center;
  gap: 5px;
}

.el-form-item :deep(.el-form-item__label) {
  line-height: normal;
  padding-bottom: 8px;
  font-weight: 500;
  color: #334155;
}
.order-locked {
  text-align: center;
  padding: 20px;
  color: #64748b;
  background: #f1f5f9;
  border-radius: 8px;
}
.icon-locked { font-size: 2rem; color: #94a3b8; margin-bottom: 10px; }
.empty-timeline { text-align: center; color: #94a3b8; font-style: italic; padding: 10px 0; }
.timeline-content-card {
  margin-top: 5px;
  border-radius: 6px;
  border: 1px solid #f1f5f9;
  background: #f8fafc;
}
.timeline-content-card :deep(.el-card__body) {
  padding: 10px 15px;
}
.timeline-title {
  font-weight: 600;
  color: #334155;
  font-size: 0.95rem;
}
.timeline-note {
  margin-top: 5px;
  font-size: 0.85rem;
  color: #475569;
}
</style>
