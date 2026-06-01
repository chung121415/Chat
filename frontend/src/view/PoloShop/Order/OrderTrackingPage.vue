<template>
  <div class="tracking-page-container">
    <h1 class="page-title" v-if="!ordersList.length && !selectedOrder">Tra Cứu Đơn Hàng</h1>
    <div :class="['tracking-layout-wrapper', { 'has-results': ordersList.length || selectedOrder }]">
      
      
      <div class="search-sidebar">
        <div class="tracking-form-card">
          <h2 class="card-title-main">Nhập Thông Tin</h2>
          <form @submit.prevent="handleNewSearch">
            <div class="form-group">
              <label class="label-left">Số Điện Thoại (*)</label>
              <input v-model="phoneNumber" type="text" placeholder="Ví dụ: 0348267110" maxlength="10" @input="phoneNumber = phoneNumber.replace(/\D/g, '')" />
              <p v-if="searchError" class="validate-error-text">{{ searchError }}</p>
            </div>
            <button type="submit" :disabled="loading" class="search-btn">{{ loading ? 'Đang tra cứu...' : 'Tìm kiếm đơn hàng' }}</button>
          </form>
        </div>
      </div>

      
      <div class="content-main" v-if="ordersList.length || selectedOrder">
        
        
        <div v-if="ordersList.length > 0 && !selectedOrder" class="order-list-section">
          <div class="list-header-white-card">
            <h3 class="section-title">Đơn hàng của bạn ({{ totalElements }})</h3>
          </div>
          <div class="orders-stack">
            <div v-for="item in ordersList" :key="item.id" class="order-item-card-pro" @click="viewDetail(item.code)">
              <div class="card-left-info">
                <span class="order-code-tag">#{{ item.code }}</span>
                <span class="order-date-text">Ngày đặt: <strong>{{ formatDate(item.createDate) }}</strong></span>
              </div>
              <div class="card-right-status">
                <span :class="['status-pill', getStatusClass(item.status)]">{{ getStatusText(item.status) }}</span>
                <span class="total-price-tag">{{ formatCurrency(item.grandTotal) }}</span>
                <span class="view-more">Xem ➔</span>
              </div>
            </div>
          </div>
          <div class="pagination-wrapper" v-if="totalPages > 1">
            <button class="pag-btn" :disabled="currentPage === 0" @click="changePage(currentPage - 1)">
              <span class="material-symbols-outlined">chevron_left</span>
            </button>
            <div class="pag-numbers">
              <template v-for="(page, idx) in visiblePages" :key="idx">
                <span v-if="page === '...'" class="pag-ellipsis">...</span>
                <button 
                  v-else 
                  :class="['num-btn', { active: currentPage === page - 1 }]" 
                  @click="changePage(page - 1)"
                >
                  {{ page }}
                </button>
              </template>
            </div>
            <button class="pag-btn" :disabled="currentPage === totalPages - 1" @click="changePage(currentPage + 1)">
              <span class="material-symbols-outlined">chevron_right</span>
            </button>
          </div>
        </div>

        
        <div v-if="selectedOrder" class="detail-section">
          
          
          <div class="tracking-result-card shadow-sm">
            <div class="detail-header-flex" style="align-items: center;">
              <div class="header-left-box" style="display: flex; align-items: center; gap: 15px; flex-direction: row;">
                <button class="inline-back-btn" @click="selectedOrder = null" title="Quay lại danh sách">
                  <span class="material-symbols-outlined" style="font-weight: bold; font-size: 1.3rem; margin-top: 1px;">arrow_back</span>
                </button>
                <h3 style="margin: 0; font-size: 1.4rem; font-weight: 800; color: #0f172a;">Mã Đơn: {{ selectedOrder.code }}</h3>
              </div>
              <span :class="['status-pill', getStatusClass(selectedOrder.status)]">{{ getStatusText(selectedOrder.status) }}</span>
            </div>
            <div class="tracking-history-wrapper">
              <ul class="tracking-history-list">
                <li v-for="(step, index) in shippingHistory" :key="index" class="history-step">
                  <div class="step-dot"><span class="material-symbols-outlined">done</span></div>
                  <div class="step-content">
                    <p class="step-status">{{ step.status }}</p>
                    <span class="step-date">{{ formatDate(step.date) }}</span>
                  </div>
                </li>
              </ul>
            </div>
          </div>

          
          <div class="order-full-details-section shadow-sm">
            <h3 class="items-title" style="text-align: center; font-weight: 700; margin-bottom: 20px;">Chi Tiết Sản Phẩm</h3>
            <div style="overflow-x: auto; width: 100%;">
              <table class="styled-table" style="width: 100%; border-collapse: collapse; margin-bottom: 25px; min-width: 750px;">
                <thead>
                  <tr style="background: #f8f9fa;">
                    <th class="text-center" style="width: 60px; padding: 12px; border-bottom: 2px solid #eee;">STT</th>
                    <th style="padding: 12px; border-bottom: 2px solid #eee;">Mã SP</th>
                    <th style="padding: 12px; border-bottom: 2px solid #eee;">Sản phẩm</th>
                    <th style="padding: 12px; border-bottom: 2px solid #eee;">Màu sắc</th>
                    <th style="padding: 12px; border-bottom: 2px solid #eee;">Kích cỡ</th>
                    <th style="padding: 12px; border-bottom: 2px solid #eee;">Chất liệu</th>
                    <th class="text-center" style="padding: 12px; border-bottom: 2px solid #eee;">Số lượng</th>
                    <th class="text-right" style="padding: 12px; border-bottom: 2px solid #eee;">Đơn giá</th>
                    <th class="text-right" style="padding: 12px; border-bottom: 2px solid #eee;">Thành tiền</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="(item, index) in selectedOrder.billDetails" :key="item.id" style="border-bottom: 1px solid #eee;">
                    <td class="text-center" style="padding: 12px;">{{ index + 1 }}</td>
                    <td style="padding: 12px;"><span class="code-text" style="font-size: 0.9rem; font-weight: 600; color: #4b5563;">{{ item.productDetail?.code || '—' }}</span></td>
                    <td style="padding: 12px;">
                      <span class="p-name" style="font-weight: 600; color: #1a1a1a;">{{ item.productDetail?.productName || 'Sản phẩm' }}</span>
                    </td>
                    <td style="padding: 12px;">{{ item.productDetail?.colorName || '—' }}</td>
                    <td style="padding: 12px;">{{ item.productDetail?.sizeName || '—' }}</td>
                    <td style="padding: 12px;">{{ item.productDetail?.materialName || 'N/A' }}</td>
                    <td class="text-center" style="padding: 12px;">{{ item.quantity }}</td>
                    <td class="text-right" style="padding: 12px;">{{ formatCurrency(item.priceAtPurchase) }}</td>
                    <td class="text-right" style="padding: 12px;"><strong>{{ formatCurrency(item.quantity * item.priceAtPurchase) }}</strong></td>
                  </tr>
                </tbody>
              </table>
            </div>
            <div class="order-footer-grid" style="display: grid; grid-template-columns: 1fr 350px; gap: 30px; margin-top: 30px;">
              <div class="customer-info-box" style="text-align: left;">
                <h4 style="font-weight: 700; margin-bottom: 15px; font-size: 1.1rem; border-bottom: 2px solid #f1f5f9; padding-bottom: 8px;">Giao hàng đến</h4>
                <div class="info-content-left" style="line-height: 1.8;">
                  <p><strong>Người nhận:</strong> {{ selectedOrder.consigneeName }}</p>
                  <p><strong>Điện thoại:</strong> {{ selectedOrder.phoneNumber }}</p>
                  <p><strong>Địa chỉ:</strong> {{ selectedOrder.shippingAddress }}</p>
                </div>
              </div>
              <div class="payment-summary-box" style="background: #fafafa; padding: 20px; border-radius: 12px; border: 1px solid #f0f0f0;">
                <div class="pay-row" style="display: flex; justify-content: space-between; margin-bottom: 10px;"><span>Tiền hàng:</span><span>{{ formatCurrency(selectedOrder.subTotal) }}</span></div>
                <div class="pay-row" style="display: flex; justify-content: space-between; margin-bottom: 10px;"><span>Phí vận chuyển:</span><span>{{ formatCurrency(selectedOrder.shippingFee) }}</span></div>
                
                
                <template v-if="selectedOrder.discountValue > 0">
                  <div class="pay-row" style="display: flex; justify-content: space-between; margin-bottom: 10px; color: #ef4444; font-weight: 500;">
                    <span>Giảm giá (Voucher):</span>
                    <span>- {{ formatCurrency(selectedOrder.discountValue) }}</span>
                  </div>
                </template>
                <template v-if="selectedOrder.voucherCode">
                  <div class="pay-row" style="display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 0.9rem; color: #475569; align-items: center;">
                    <span>Mã Voucher:</span>
                    <span class="voucher-code-badge" style="background: #f0fdf4; color: #166534; border: 1px dashed #bbf7d0; padding: 2px 8px; border-radius: 6px; font-weight: 700; font-size: 0.85rem;">{{ selectedOrder.voucherCode }}</span>
                  </div>
                  <div class="pay-row" style="display: flex; justify-content: space-between; margin-bottom: 10px; font-size: 0.9rem; color: #475569;">
                    <span>Ưu đãi Voucher:</span>
                    <span style="font-weight: 600;">
                      {{ ['PERCENT', 'PERCENTAGE', '%'].includes(String(selectedOrder.voucherDiscountType || '').toUpperCase()) ? selectedOrder.voucherDiscountValue + '%' : formatCurrency(selectedOrder.voucherDiscountValue) }}
                    </span>
                  </div>
                </template>

                <div class="pay-row total-final" style="display: flex; justify-content: space-between; font-weight: 800; border-top: 1px dashed #cbd5e1; padding-top: 12px; margin-top: 12px;">
                  <span>Tổng cộng:</span>
                  <span class="final-amt" style="font-size: 1.4rem; color: #d32f2f;">{{ formatCurrency(selectedOrder.grandTotal) }}</span>
                </div>
                                
                
                <button v-if="selectedOrder.status === 1 || selectedOrder.status === 2 || selectedOrder.status === 3" @click="openCancelModal(selectedOrder.id)" class="cancel-order-btn-block" :disabled="loading">Hủy đơn hàng</button>
                
                
                <button v-if="selectedOrder.status === 9" @click="handleReturnOrder(selectedOrder.id)" class="return-order-btn-block" :disabled="loading || !isEligibleForReturn">
                  {{ isEligibleForReturn ? 'Yêu cầu Trả hàng / Hoàn tiền' : 'Đã quá hạn trả hàng (Hạn 7 ngày)' }}
                </button>
              </div>
            </div>
          </div>

        </div>
      </div>
    </div>

    
    <div v-if="showCancelModal" class="custom-modal-overlay" @click.self="closeCancelModal">
      <div class="custom-modal-content">
        <h3 class="modal-title">Lý Do Hủy Đơn Hàng</h3>
        <p class="modal-subtitle">Vui lòng chọn lý do hủy đơn hàng để giúp shop cải thiện dịch vụ:</p>
        
        <div class="reasons-list">
          <label v-for="(reason, index) in predefinedReasons" :key="index" class="reason-option">
            <input type="radio" :value="reason" v-model="selectedReason" />
            <span class="reason-text">{{ reason }}</span>
          </label>
          <label class="reason-option">
            <input type="radio" value="OTHER" v-model="selectedReason" />
            <span class="reason-text">Lý do khác...</span>
          </label>
        </div>

        <div v-if="selectedReason === 'OTHER'" class="other-reason-input-wrapper">
          <textarea 
            v-model="customReason" 
            placeholder="Vui lòng nhập lý do hủy đơn hàng của bạn tại đây..." 
            rows="3"
            class="custom-textarea"
          ></textarea>
          <p v-if="validationError" class="error-msg">{{ validationError }}</p>
        </div>

        <div class="modal-actions">
          <button class="btn-secondary" @click="closeCancelModal">Quay lại</button>
          <button class="btn-danger" :disabled="loading" @click="confirmCancelOrder">
            {{ loading ? 'Đang xử lý...' : 'Xác nhận Hủy' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onUnmounted, watch, computed } from 'vue';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';
import BillService from '@/services/BillService';
import { ElMessageBox, ElMessage } from 'element-plus';

const phoneNumber = ref('');
const ordersList = ref([]);
const selectedOrder = ref(null);
const shippingHistory = ref([]);
const loading = ref(false);

const isEligibleForReturn = computed(() => {
  if (!selectedOrder.value || selectedOrder.value.status !== 9) return false;
  
  const historyList = selectedOrder.value.billHistory || selectedOrder.value.billHistories || [];
  const deliveredStep = historyList.find(h => h.status === 9);
  if (!deliveredStep) return true;
  
  const deliveredDate = new Date(deliveredStep.updateDate || deliveredStep.date);
  const now = new Date();
  const diffTime = now - deliveredDate;
  const diffDays = diffTime / (1000 * 60 * 60 * 24);
  return diffDays <= 7;
});

const visiblePages = computed(() => {
  const total = totalPages.value;
  const current = currentPage.value + 1;
  const pages = [];

  if (total <= 7) {
    for (let i = 1; i <= total; i++) {
      pages.push(i);
    }
  } else {
    pages.push(1);

    if (current > 4) {
      pages.push('...');
    }

    let start = Math.max(2, current - 2);
    let end = Math.min(total - 1, current + 2);

    if (current <= 4) {
      end = 5;
    } else if (current >= total - 3) {
      start = total - 4;
    }

    for (let i = start; i <= end; i++) {
      pages.push(i);
    }

    if (current < total - 3) {
      pages.push('...');
    }

    pages.push(total);
  }

  return pages;
});

const searchError = ref(null);
const currentPage = ref(0);
const pageSize = ref(5);
const totalPages = ref(0);
const totalElements = ref(0);
let stompClient = null;

const showCancelModal = ref(false);
const cancelOrderId = ref(null);
const selectedReason = ref('');
const customReason = ref('');
const validationError = ref('');

const predefinedReasons = [
  'Muốn thay đổi thông tin đơn hàng (địa chỉ, số điện thoại, size, màu sắc...)',
  'Tìm thấy cửa hàng khác bán sản phẩm tương tự với giá tốt hơn',
  'Thời gian giao hàng quá lâu / Không có nhu cầu nhận hàng nữa',
  'Đặt trùng đơn hàng / Đặt nhầm sản phẩm',
  'Lý do tài chính cá nhân không thể nhận hàng vào lúc này'
];

watch(phoneNumber, (newVal) => {
  if (!newVal || newVal.trim() === '') {
    ordersList.value = [];
    selectedOrder.value = null;
    searchError.value = null;
    totalPages.value = 0;
    currentPage.value = 0;
    if (stompClient) stompClient.deactivate();
  }
});

const connectWebSocket = (bills) => {
  if (stompClient) stompClient.deactivate();
  stompClient = new Client({
    webSocketFactory: () => new SockJS('http://localhost:8080/ws-connect'),
    onConnect: () => {
      bills.forEach(bill => {
        stompClient.subscribe(`/topic/order/${bill.id}`, (msg) => {
          const updated = JSON.parse(msg.body);
          const idx = ordersList.value.findIndex(o => o.id === updated.id);
          if (idx !== -1) ordersList.value[idx].status = updated.status;
          if (selectedOrder.value && selectedOrder.value.id === updated.id) {
            selectedOrder.value.status = updated.status;
            const historyData = updated.billHistory || updated.billHistories || [];
            shippingHistory.value = generateSystemHistory(updated.status, updated.createDate, historyData);
          }
        });
      });
    }
  });
  stompClient.activate();
};

const handleNewSearch = () => {
  currentPage.value = 0;
  searchOrders();
};

const searchOrders = async () => {
  if (!/^0\d{9}$/.test(phoneNumber.value)) {
    searchError.value = "Số điện thoại không hợp lệ.";
    return;
  }
  loading.value = true;
  searchError.value = null;
  try {
    const result = await BillService.getBillsByPhoneNumber(phoneNumber.value, currentPage.value, pageSize.value);
    if (result) {
      ordersList.value = result.content || [];
      totalPages.value = result.totalPages || 0;
      totalElements.value = result.totalElements || 0;
      if (ordersList.value.length > 0) connectWebSocket(ordersList.value);
      else searchError.value = "Không tìm thấy đơn hàng.";
    }
  } catch (err) {
    searchError.value = "Lỗi kết nối máy chủ.";
  } finally {
    loading.value = false;
  }
};

const openCancelModal = (id) => {
  cancelOrderId.value = id;
  selectedReason.value = predefinedReasons[0];
  customReason.value = '';
  validationError.value = '';
  showCancelModal.value = true;
};

const closeCancelModal = () => {
  showCancelModal.value = false;
  cancelOrderId.value = null;
  selectedReason.value = '';
  customReason.value = '';
  validationError.value = '';
};

const confirmCancelOrder = async () => {
  let finalReason = '';
  if (selectedReason.value === 'OTHER') {
    if (!customReason.value.trim()) {
      validationError.value = 'Vui lòng nhập lý do hủy đơn hàng của bạn.';
      return;
    }
    finalReason = 'Lý do khác: ' + customReason.value.trim();
  } else {
    finalReason = selectedReason.value;
  }



  loading.value = true;
  validationError.value = '';
  try {
    const updatedOrder = await BillService.cancelBill(cancelOrderId.value, finalReason);
    if (selectedOrder.value && selectedOrder.value.id === cancelOrderId.value) {
      selectedOrder.value.status = 0;
      const hData = updatedOrder.billHistory || updatedOrder.billHistories || [];
      shippingHistory.value = generateSystemHistory(0, updatedOrder.createDate, hData);
    }
    const idx = ordersList.value.findIndex(o => o.id === cancelOrderId.value);
    if (idx !== -1) ordersList.value[idx].status = 0;
    ElMessage.success("Đã hủy đơn hàng thành công. Hy vọng được phục vụ bạn vào lần tới!");
    closeCancelModal();
  } catch (err) {
    ElMessage.error(err.response?.data || "Không thể hủy đơn hàng lúc này.");
  } finally {
    loading.value = false;
  }
};

const handleReturnOrder = async (id) => {
  if (!isEligibleForReturn.value) {
    ElMessage.warning("Đơn hàng đã quá hạn 7 ngày kể từ lúc giao thành công.");
    return;
  }
  try {
    const { value: note } = await ElMessageBox.prompt(
      'Vui lòng nhập lý do trả hàng / hoàn tiền:',
      'Xác nhận Trả hàng / Hoàn tiền',
      {
        confirmButtonText: 'Xác nhận',
        cancelButtonText: 'Hủy bỏ',
        inputPattern: /.+/,
        inputErrorMessage: 'Lý do trả hàng không được để trống.',
        center: true,
        showClose: false,
        customClass: 'pixel-perfect-modal',
      }
    );
    loading.value = true;
    await BillService.updateBillStatus(id, 6, note);
    if (selectedOrder.value && selectedOrder.value.id === id) {
      selectedOrder.value.status = 6;
      const bill = await BillService.getBillWithDetailsByCode(selectedOrder.value.code);
      const hData = bill.billHistory || bill.billHistories || [];
      shippingHistory.value = generateSystemHistory(6, bill.createDate, hData);
    }
    const idx = ordersList.value.findIndex(o => o.id === id);
    if (idx !== -1) ordersList.value[idx].status = 6;
    ElMessage.success("Gửi yêu cầu trả hàng / hoàn tiền thành công!");
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error("Không thể gửi yêu cầu trả hàng lúc này.");
    }
  } finally {
    loading.value = false;
  }
};

const changePage = (page) => {
  currentPage.value = page;
  searchOrders();
  window.scrollTo({ top: 0, behavior: 'smooth' });
};

const viewDetail = async (code) => {
  loading.value = true;
  try {
    const bill = await BillService.getBillWithDetailsByCode(code);
    if (bill) {
      selectedOrder.value = bill;
      const historyData = bill.billHistory || bill.billHistories || [];
      shippingHistory.value = generateSystemHistory(bill.status, bill.createDate, historyData);
      window.scrollTo({ top: 0, behavior: 'smooth' });
    }
  } catch (err) {
    console.error(err);
  } finally {
    loading.value = false;
  }
};

const generateSystemHistory = (currentStatus, createDate, historyList = []) => {
  const labels = { 1: 'Chờ xác nhận', 2: 'Đã xác nhận', 3: 'Chờ vận chuyển', 4: 'Đang giao hàng', 5: 'Đã hoàn thành', 0: 'Đã hủy', 6: 'Yêu cầu trả hàng', 7: 'Giao hàng thất bại', 8: 'Trả hàng thành công', 9: 'Giao hàng thành công' };
  if (historyList && historyList.length > 0) {
    return historyList.map(h => ({
      status: labels[h.status] || 'Khác',
      date: h.updateDate || h.createDate
    })).sort((a, b) => new Date(b.date) - new Date(a.date));
  }
  return [{ status: labels[currentStatus] || 'Đã tạo đơn', date: createDate }];
};

const formatCurrency = (v) => v?.toLocaleString('vi-VN', { style: 'currency', currency: 'VND' });
const formatDate = (s) => s ? new Date(s).toLocaleString('vi-VN') : '—';
const getStatusText = (s) => ({ 1:'Chờ xác nhận', 2:'Đã xác nhận', 3:'Chờ vận chuyển', 4:'Đang giao hàng', 5:'Đã hoàn thành', 0:'Đã hủy', 6:'Yêu cầu trả hàng', 7:'Giao thất bại', 8:'Trả hàng thành công', 9:'Giao hàng thành công' }[s] || 'Khác');
const getStatusClass = (s) => s === 1 ? 'pending' : (s === 5 || s === 8 || s === 9) ? 'delivered' : (s === 0 || s === 7 || s === 6) ? 'cancelled' : 'shipping';

onUnmounted(() => { if (stompClient) stompClient.deactivate(); });
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Material+Symbols+Outlined');
.tracking-page-container { max-width: 1300px; margin: 50px auto; padding: 0 25px; min-height: 80vh; }
.page-title { text-align: center; font-size: 2.2rem; margin-bottom: 40px; font-weight: 800; }
.tracking-layout-wrapper { display: flex; justify-content: center; gap: 40px; align-items: flex-start; transition: all 0.5s ease; }
.tracking-layout-wrapper.has-results { justify-content: flex-start; }
.search-sidebar { width: 100%; max-width: 420px; flex-shrink: 0; position: sticky; top: 100px; z-index: 10; }
.content-main { flex-grow: 1; max-width: 850px; animation: fadeIn 0.5s ease; }
.tracking-form-card { background: #fff; padding: 35px; border-radius: 20px; box-shadow: 0 15px 35px rgba(0,0,0,0.1); border: 1px solid #f0f0f0; }
.card-title-main { font-size: 1.6rem; text-align: center; margin-bottom: 25px; font-weight: 800; }
.label-left { display: block; text-align: left; margin-bottom: 8px; font-weight: 600; color: #444; }
.form-group input { width: 100%; padding: 15px; border: 2px solid #eee; border-radius: 12px; font-size: 1.1rem; }
.validate-error-text { color: #d32f2f; font-size: 0.85rem; margin-top: 8px; text-align: left; font-weight: 500; }
.search-btn { width: 100%; padding: 16px; background: #000; color: #fff; border: none; border-radius: 12px; margin-top: 20px; cursor: pointer; font-weight: 700; font-size: 1rem; transition: 0.3s; }
.list-header-white-card { background: #fff; padding: 10px 20px; border-radius: 8px; margin-bottom: 15px; border: 1px solid #ddd; text-align: left; }
.section-title { margin: 0; font-size: 1.1rem; font-weight: 700; color: #333; }
.order-item-card-pro { background: #fff; border: 1px solid #eee; padding: 25px; border-radius: 15px; display: flex; justify-content: space-between; align-items: center; margin-bottom: 15px; cursor: pointer; transition: 0.3s; }
.card-left-info { display: flex; flex-direction: column; gap: 8px; text-align: left; }
.order-code-tag { font-size: 1.2rem; font-weight: 800; color: #000; }
.order-date-text { color: #666; }
.card-right-status { text-align: right; display: flex; flex-direction: column; gap: 8px; }
.total-price-tag { font-weight: 800; color: #d32f2f; font-size: 1.1rem; }
.view-more { font-size: 0.85rem; color: #666; font-weight: 600; text-transform: uppercase; }
.pagination-wrapper { display: flex; justify-content: center; align-items: center; gap: 12px; margin: 30px 0; padding: 20px 0; border-top: 1px solid #eee; }
.pag-numbers { display: flex; align-items: center; gap: 8px; flex-wrap: nowrap; }
.pag-btn { background: #fff; border: 1px solid #ddd; width: 40px; height: 40px; border-radius: 8px; display: flex; align-items: center; justify-content: center; cursor: pointer; transition: all 0.2s ease; }
.pag-btn:hover:not(:disabled) { background: #f8fafc; border-color: #cbd5e1; color: #000; }
.pag-btn:disabled { opacity: 0.5; cursor: not-allowed; }
.num-btn { background: #fff; border: 1px solid #ddd; width: 40px; height: 40px; border-radius: 8px; cursor: pointer; font-weight: 700; transition: all 0.2s ease; }
.num-btn:hover { background: #f8fafc; border-color: #cbd5e1; }
.num-btn.active { background: #000; color: #fff; border-color: #000; }
.pag-ellipsis { display: inline-block; width: 30px; text-align: center; font-weight: 700; color: #94a3b8; font-size: 1.1rem; user-select: none; }
.inline-back-btn {
  background: #f1f5f9;
  border: none;
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s ease;
  color: #475569;
}
.inline-back-btn:hover {
  background: #e2e8f0;
  color: #0f172a;
  transform: translateX(-2px);
}
.tracking-result-card, .order-full-details-section { background: #fff; padding: 30px; border-radius: 20px; margin-bottom: 25px; }
.shadow-sm { box-shadow: 0 10px 30px rgba(0,0,0,0.05); border: 1px solid #f5f5f5; }
.detail-header-flex { display: flex; justify-content: space-between; align-items: flex-start; padding-bottom: 20px; border-bottom: 1px solid #f0f0f0; margin-bottom: 25px; }
.header-left-box { display: flex; flex-direction: column; gap: 10px; align-items: flex-start; }
.cancel-order-btn { padding: 8px 20px; background: transparent; color: #d32f2f; border: 1.5px solid #d32f2f; border-radius: 8px; font-weight: 700; cursor: pointer; }
.tracking-history-list { list-style: none; padding: 0; position: relative; }
.history-step { position: relative; padding: 0 0 30px 50px; text-align: left; }
.history-step::before { content: ''; position: absolute; left: 19px; top: 25px; width: 2px; height: 100%; background: #eee; }
.history-step:last-child::before { display: none; }
.step-dot { position: absolute; left: 0; top: 0; width: 40px; height: 40px; border-radius: 50%; background: #2e7d32; color: #fff; display: flex; align-items: center; justify-content: center; z-index: 1; }
.step-date { font-size: 0.85rem; color: #888; }
.styled-table { width: 100%; border-collapse: collapse; margin-top: 20px; text-align: left; }
.styled-table th { background: #f8f9fa; padding: 15px; border-bottom: 2px solid #eee; font-size: 0.9rem; color: #666; }
.styled-table td { padding: 18px 15px; border-bottom: 1px solid #eee; vertical-align: middle; }
.order-footer-grid { display: flex; gap: 40px; margin-top: 35px; border-top: 2px solid #f9f9f9; padding-top: 30px; }
.customer-info-box { text-align: left; flex: 1; }
.info-content-left p { margin-bottom: 10px; color: #555; }
.payment-summary-box { min-width: 320px; background: #fafafa; padding: 25px; border-radius: 15px; }
.pay-row { display: flex; justify-content: space-between; margin-bottom: 12px; }
.total-final { border-top: 1px dashed #ccc; padding-top: 15px; margin-top: 15px; font-weight: 800; }
.final-amt { font-size: 1.5rem; color: #d32f2f; }
.status-pill { padding: 6px 16px; border-radius: 30px; font-size: 0.8rem; font-weight: 700; text-transform: uppercase; }
.pending { background: #fff8e1; color: #f57f17; }
.shipping { background: #e3f2fd; color: #1976d2; }
.delivered { background: #e8f5e9; color: #2e7d32; }
.cancelled { background: #ffebee; color: #c62828; }
.cancel-order-btn-block {
  width: 100%;
  padding: 12px;
  background: transparent;
  color: #d32f2f;
  border: 1.5px solid #d32f2f;
  border-radius: 8px;
  font-weight: 700;
  cursor: pointer;
  margin-top: 15px;
  transition: 0.3s;
}
.cancel-order-btn-block:hover {
  background: #ffebee;
}
.return-order-btn-block {
  width: 100%;
  padding: 12px;
  background: #d32f2f;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-weight: 700;
  cursor: pointer;
  margin-top: 15px;
  transition: 0.3s;
}
.return-order-btn-block:hover {
  background: #c62828;
}
.text-center { text-align: center !important; }
.text-right { text-align: right !important; }
@keyframes fadeIn { from { opacity: 0; transform: translateY(15px); } to { opacity: 1; transform: translateY(0); } }


.custom-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  background: rgba(15, 23, 42, 0.6);
  backdrop-filter: blur(8px);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 9999;
  animation: fadeInOverlay 0.3s ease;
}

.custom-modal-content {
  background: #ffffff;
  width: 100%;
  max-width: 760px; 
  padding: 24px 30px; 
  border-radius: 24px;
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.25);
  border: 1px solid #f1f5f9;
  text-align: left;
  animation: slideUpModal 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}

.modal-title {
  font-size: 1.5rem;
  font-weight: 800;
  color: #0f172a;
  margin: 0 0 8px 0;
  text-align: center;
}

.modal-subtitle {
  font-size: 0.92rem;
  color: #64748b;
  margin-bottom: 20px;
  line-height: 1.4;
  text-align: center;
}

.reasons-list {
  display: grid; 
  grid-template-columns: 1fr 1fr; 
  gap: 12px;
  margin-bottom: 18px;
}

.reason-option {
  display: flex;
  align-items: flex-start;
  gap: 10px;
  padding: 10px 14px; 
  border: 1.5px solid #e2e8f0;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.2s ease;
  background: #f8fafc;
  height: 100%; 
}

.reason-option:hover {
  border-color: #cbd5e1;
  background: #f1f5f9;
}

.reason-option input[type="radio"] {
  margin-top: 4px;
  accent-color: #4f46e5;
  width: 16px;
  height: 16px;
}

.reason-option input[type="radio"]:checked + .reason-text {
  color: #0f172a;
  font-weight: 600;
}

.reason-option:has(input[type="radio"]:checked) {
  border-color: #4f46e5;
  background: #f5f3ff;
}

.reason-text {
  font-size: 0.92rem;
  color: #475569;
  line-height: 1.4;
  user-select: none;
}

.other-reason-input-wrapper {
  margin-top: 10px;
  margin-bottom: 12px;
  animation: fadeIn 0.2s ease;
}

.custom-textarea {
  width: 100%;
  padding: 10px 14px;
  border: 1.5px solid #e2e8f0;
  border-radius: 12px;
  font-size: 0.92rem;
  resize: none;
  font-family: inherit;
  transition: all 0.2s ease;
  outline: none;
}

.custom-textarea:focus {
  border-color: #4f46e5;
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.15);
}

.error-msg {
  color: #ef4444;
  font-size: 0.82rem;
  margin-top: 4px;
  font-weight: 500;
}

.modal-actions {
  display: flex;
  gap: 16px;
  margin-top: 16px;
}

.modal-actions button {
  flex: 1;
  padding: 14px;
  border-radius: 12px;
  font-size: 0.95rem;
  font-weight: 700;
  cursor: pointer;
  transition: all 0.2s ease;
}

.btn-secondary {
  background: #ffffff;
  border: 1.5px solid #cbd5e1;
  color: #475569;
}

.btn-secondary:hover {
  background: #f8fafc;
  border-color: #94a3b8;
  color: #0f172a;
}

.btn-danger {
  background: #ef4444;
  border: none;
  color: #ffffff;
}

.btn-danger:hover {
  background: #dc2626;
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.2);
}

.btn-danger:disabled {
  background: #fca5a5;
  cursor: not-allowed;
}

@keyframes fadeInOverlay {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUpModal {
  from { transform: translateY(30px); opacity: 0; }
  to { transform: translateY(0); opacity: 1; }
}
</style>

<style>

.pixel-perfect-modal {
  padding: 32px 24px !important;
  border-radius: 20px !important;
  border: none !important;
  box-shadow: 0 20px 25px -5px rgba(0, 0, 0, 0.1), 0 10px 10px -5px rgba(0, 0, 0, 0.04) !important;
  font-family: 'Inter', 'Roboto', sans-serif !important;
  max-width: 440px !important;
  background: #ffffff !important;
}


.pixel-perfect-modal .el-message-box__header {
  padding: 0 0 16px 0 !important;
  border-bottom: none !important;
  text-align: center !important;
}
.pixel-perfect-modal .el-message-box__title {
  justify-content: center !important;
  font-size: 22px !important;
  font-weight: 700 !important;
  color: #111827 !important;
}
.pixel-perfect-modal .el-message-box__headerbtn {
  display: none !important;
}


.pixel-perfect-modal .el-message-box__content {
  padding: 0 16px 24px 16px !important;
  text-align: center !important;
}
.pixel-perfect-modal .el-message-box__container {
  justify-content: center !important;
  display: flex !important;
  align-items: center !important;
}
.pixel-perfect-modal .el-message-box__status,
.pixel-perfect-modal .el-message-box__status.el-icon {
  display: none !important;
}
.pixel-perfect-modal .el-message-box__message {
  padding-left: 0 !important;
  text-align: center !important;
  width: 100% !important;
}
.pixel-perfect-modal .el-message-box__message p {
  font-size: 16px !important;
  color: #4b5563 !important;
  line-height: 1.6 !important;
  font-weight: 500 !important;
}


.pixel-perfect-modal .el-message-box__input {
  padding-top: 16px !important;
  padding-bottom: 0 !important;
  margin-bottom: 0 !important;
}
.pixel-perfect-modal .el-message-box__input .el-input__wrapper {
  border-radius: 12px !important;
  border: 1.5px solid #e2e8f0 !important;
  box-shadow: none !important;
  padding: 10px 14px !important;
  transition: all 0.2s ease !important;
  background-color: #f8fafc !important;
}
.pixel-perfect-modal .el-message-box__input .el-input__wrapper:hover {
  border-color: #cbd5e1 !important;
  background-color: #ffffff !important;
}
.pixel-perfect-modal .el-message-box__input .el-input__wrapper.is-focus {
  border-color: #4f46e5 !important;
  background-color: #ffffff !important;
  box-shadow: 0 0 0 3px rgba(79, 70, 229, 0.15) !important;
}
.pixel-perfect-modal .el-message-box__input .el-input {
  --el-input-focus-border-color: #4f46e5 !important;
}
.pixel-perfect-modal .el-message-box__errmsg {
  font-size: 13px !important;
  color: #ef4444 !important;
  margin-top: 6px !important;
  font-weight: 500 !important;
  text-align: left !important;
  padding-left: 4px !important;
}


.pixel-perfect-modal .el-message-box__btns {
  padding: 12px 0 0 0 !important;
  display: flex !important;
  justify-content: center !important;
  align-items: center !important;
  gap: 16px !important;
}
.pixel-perfect-modal .el-button {
  height: 46px !important;
  min-width: 140px !important;
  border-radius: 12px !important;
  font-size: 15px !important;
  font-weight: 600 !important;
  display: inline-flex !important;
  align-items: center !important;
  justify-content: center !important;
  margin: 0 !important;
  box-sizing: border-box !important;
  transition: all 0.2s ease-in-out !important;
}


.pixel-perfect-modal .el-button--primary {
  background-color: #4f46e5 !important;
  border: 1px solid transparent !important;
  color: #ffffff !important;
}
.pixel-perfect-modal .el-button--primary:hover {
  background-color: #4338ca !important;
  transform: translateY(-1px) !important;
  box-shadow: 0 4px 12px rgba(79, 70, 229, 0.25) !important;
}
.pixel-perfect-modal .el-button--primary:active {
  transform: translateY(0) !important;
}


.pixel-perfect-modal .el-button--default {
  background-color: #ffffff !important;
  border: 1.5px solid #d1d5db !important;
  color: #4b5563 !important;
}
.pixel-perfect-modal .el-button--default:hover {
  background-color: #f9fafb !important;
  border-color: #9ca3af !important;
  color: #1f2937 !important;
  transform: translateY(-1px) !important;
}
.pixel-perfect-modal .el-button--default:active {
  transform: translateY(0) !important;
}

</style>
