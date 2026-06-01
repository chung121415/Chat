<template>
  <div class="pos-container">
    <div class="product-panel-wrapper" :style="{ width: showCart ? '60%' : '100%' }">
      <ProductModal
        :products="productsWithPromotions"
        :format-currency="formatCurrency"
        :is-cart-open="showCart"
        :all-attributes="attributes"
        :cart-item-count="cartItemCount"
        @product-clicked="addToCart"
        @open-end-shift="openEndShiftModal"
        @toggle-cart="toggleCart"
      />
    </div>

    
    <div
      class="collapse-handle-boundary"
      :style="{ left: showCart ? '60%' : '100%' }"
      @click="showCart = !showCart"
    >
      
    </div>

    <div class="order-panel-wrapper" :class="{ 'hidden-panel': !showCart }">
      <div class="order-tabs-wrapper" v-if="showCart && pendingOrders.length > 0">
        <el-tabs
          v-model="activeTabName"
          type="card"
          class="pos-tabs"
          closable
          @tab-change="handleTabChange"
          @tab-remove="handleTabRemove"
        >
          <el-tab-pane
            v-for="(order, index) in pendingOrders"
            :key="order.id"
            :name="String(index)"
          >
            <template #label>
              <div class="tab-label-content">
                <span>Đơn {{ order.id }}</span>
                <el-badge
                  :value="order.cart?.length || 0"
                  class="custom-badge"
                  type="danger"
                  v-if="order.cart && order.cart.length > 0"
                />
              </div>
            </template>
          </el-tab-pane>
        </el-tabs>

        <div class="header-actions">
          <el-button v-if="pendingOrders.length < 5" circle size="small" @click="addNewOrder">
            <el-icon><Plus /></el-icon>
          </el-button>
        </div>
      </div>

      <div class="order-context" v-if="currentOrder && showCart">
        <div class="info-section-compact">
          <div class="info-pill staff-pill">
            <el-icon><User /></el-icon>
            <span class="pill-label">NV:</span>
            <span class="pill-value text-truncate">{{ currentStaff ? currentStaff.name : '---' }}</span>
          </div>
          <div class="info-pill customer-pill" @click="openCustomerModal">
            <div class="customer-info-content">
              <el-icon><Avatar /></el-icon>
              <span class="pill-label">Khách:</span>
              <span class="pill-value text-truncate">{{ currentOrder.customer?.name || 'Khách lẻ' }}</span>
            </div>
            <el-icon class="arrow-icon"><ArrowRight /></el-icon>
          </div>
        </div>

        <div class="cart-section">
          <div class="cart-header">
            <span class="font-bold">Giỏ hàng ({{ currentOrder.cart?.length || 0 }})</span>

            <el-tooltip :content="cartSortOrder === 'new-to-old' ? 'Mới nhất' : 'Cũ nhất'" placement="top">
              <div class="sort-btn pointer" @click="toggleCartSort">
                <el-icon :class="{ 'rotate-icon': cartSortOrder === 'old-to-new' }"><Sort /></el-icon>
              </div>
            </el-tooltip>
          </div>

          <el-table
            :data="sortedCart"
            height="100%"
            style="width: 100%"
            class="cart-table"
            :header-cell-style="{
              background: '#f9fafb',
              color: '#4b5563',
              fontWeight: '700',
              fontSize: '13px',
              padding: '8px 0'
            }"
            :cell-style="{ padding: '8px 0', verticalAlign: 'middle' }"
          >
            <el-table-column type="index" label="#" width="35" align="center" />

            <el-table-column label="Sản phẩm" min-width="120" align="left" header-align="left">
              <template #default="{ row }">
                <div class="font-bold text-gray-800 text-sm" style="line-height: 1.3;">{{ row.name }}</div>
                <div class="text-xs mt-0.5 text-gray-500 font-medium">
                  <span class="bg-gray-100 px-1 rounded text-gray-600">{{ row.color }}</span>
                  <span class="mx-0.5">/</span>
                  <span class="bg-gray-100 px-1 rounded text-gray-600">{{ row.size }}</span>
                </div>
              </template>
            </el-table-column>

            <el-table-column label="SL" width="95" align="center" header-align="center">
              <template #default="{ row }">
                <el-input-number
                  v-model="row.quantity"
                  :min="1"
                  :max="row.stock"
                  step-strictly
                  :precision="0"
                  size="small"
                  class="custom-quantity-input"
                  :controls-position="''"
                  @change="(val) => handleQuantityChange(row, val)"
                  @blur="handleQuantityBlur(row)"
                  @keydown="filterNumberInput"
                />
              </template>
            </el-table-column>

            <el-table-column label="Tiền" width="105" align="right" header-align="right">
              <template #default="{ row }">
                <span class="font-bold text-blue-600 text-sm" style="display: block; padding-right: 2px;">
                  {{ formatCurrency(row.price * (row.quantity || 0)) }}
                </span>
              </template>
            </el-table-column>

            <el-table-column width="40" align="center" fixed="right">
              <template #default="{ row }">
                <el-button
                  link
                  type="danger"
                  icon="Delete"
                  class="hover-scale"
                  @click="removeItem(row)"
                />
              </template>
            </el-table-column>

            <template #empty>
              <div class="flex flex-col items-center justify-center h-full py-10 text-gray-400">
                <el-icon size="40" class="mb-2"><ShoppingCart /></el-icon>
                <div class="text-sm">Giỏ hàng trống</div>
              </div>
            </template>
          </el-table>
        </div>

        <div class="summary-section">
          <div class="voucher-row-compact">
            <el-input
              v-model="currentOrder.appliedVoucherCode"
              placeholder="Nhập mã voucher..."
              class="custom-input voucher-input flex-1"
              :class="{ 'voucher-success-border': currentOrder.voucherStatus === 'success', 'voucher-error-border': currentOrder.voucherStatus === 'error' }"
              clearable
              @keyup.enter="applyVoucher(currentOrder.appliedVoucherCode)"
              @clear="applyVoucher('')"
            >
              <template #prefix><el-icon><Discount /></el-icon></template>
            </el-input>
            
            <el-tooltip content="Kho Voucher" placement="top">
              <el-button class="btn-tool-compact" @click="openVoucherListModal">
                <el-icon class="text-orange"><Ticket /></el-icon>
              </el-button>
            </el-tooltip>
            
            <el-tooltip content="Tự động áp dụng" placement="top">
              <el-button class="btn-tool-compact btn-auto-compact" @click="autoApplyVoucher">
                <el-icon class="text-purple"><MagicStick /></el-icon>
              </el-button>
            </el-tooltip>
          </div>
          <div v-if="currentOrder.voucherMessage" class="voucher-feedback-msg mb-2" :class="currentOrder.voucherStatus">
            {{ currentOrder.voucherMessage }}
          </div>

          <div class="calculations text-sm">
            <div class="flex justify-between mb-1">
              <span class="text-gray-600">Tổng tiền hàng:</span>
              <span class="font-medium">{{ formatCurrency(subtotal) }}</span>
            </div>

            <div v-if="billPromotionDiscount > 0" class="flex justify-between mb-1 text-success">
              <span>
                KM Hóa đơn
                <el-icon class="pointer" @click="toggleBillPromotion(true)"><CircleClose /></el-icon>:
              </span>
              <span>-{{ formatCurrency(billPromotionDiscount) }}</span>
            </div>
            <div v-if="currentOrder.billPromotionDisabled" class="mb-1 text-right">
              <el-button link type="primary" size="small" @click="toggleBillPromotion(false)">Áp dụng lại KM Hóa đơn</el-button>
            </div>

            <div v-if="customerPromotionDiscount > 0" class="flex justify-between mb-1 text-success">
              <span>
                KM Khách hàng
                <el-icon class="pointer" @click="toggleCustomerPromotion(true)"><CircleClose /></el-icon>:
              </span>
              <span>-{{ formatCurrency(customerPromotionDiscount) }}</span>
            </div>
            <div v-if="currentOrder.customerPromotionDisabled" class="mb-1 text-right">
              <el-button link type="primary" size="small" @click="toggleCustomerPromotion(false)">Áp dụng lại KM Khách</el-button>
            </div>

            <div v-if="voucherDiscount > 0" class="flex justify-between mb-1 text-success">
              <span>Voucher ({{ currentOrder.appliedVoucherCode }}):</span>
              <span>-{{ formatCurrency(voucherDiscount) }}</span>
            </div>

            <el-divider class="my-2" border-style="dashed" />

            <div class="flex justify-between items-center text-lg mb-3">
              <span class="font-bold text-gray-700">Khách phải trả:</span>
              <span class="font-bold text-blue-600 text-2xl">{{ formatCurrency(totalAmount) }}</span>
            </div>
          </div>

          <div class="footer-actions">
            <el-button
              class="btn-footer btn-cancel"
              @click="clearOrder(currentOrderIndex)"
            >
              Hủy
            </el-button>
            <el-button
              type="primary"
              class="btn-footer btn-payment"
              @click="openPaymentModal"
              :disabled="!isOrderValid"
            >
              THANH TOÁN
            </el-button>
          </div>
        </div>
      </div>

      <div v-else-if="showCart && pendingOrders.length === 0" class="h-full flex flex-col items-center justify-center bg-white">
        <el-empty description="Chưa có đơn hàng nào" />
        <el-button type="primary" icon="Plus" @click="addNewOrder">Tạo đơn mới</el-button>
      </div>
    </div>

    <CustomerModal
      :is-open="modals.showCustomer"
      @close="closeCustomerModal"
      @customer-selected="handleCustomerSelected"
      :customers="customers.filter(c => !(customerKhachLe && c.id === customerKhachLe.id))"
    />

    <el-dialog v-model="modals.showPayment" title="Thanh toán đơn hàng" width="450px" align-center destroy-on-close class="payment-dialog">
      <div class="bg-green-50 p-4 rounded text-center mb-4">
        <div class="text-gray-500 text-sm">Khách cần trả</div>
        <div class="text-2xl font-bold text-green-600">{{ formatCurrency(totalAmount) }}</div>
      </div>
      <div class="mb-4">
        <label class="block text-sm font-medium text-gray-700 mb-2">Phương thức thanh toán</label>
        <div class="grid grid-cols-2 gap-3">
          <div v-for="m in paymentMethods" :key="m.id" class="border rounded p-3 text-center cursor-pointer transition-all" :class="paymentModal.selectedMethodId === m.id ? 'border-blue-500 bg-blue-50 text-blue-600 font-bold' : 'border-gray-200 hover:border-gray-300'" @click="selectPaymentMethod(m)">
            {{ m.name }}
          </div>
        </div>
      </div>
      <el-form v-if="paymentModal.selectedMethodCode === 'PAYM0001'" ref="cashFormRef" :model="paymentModal" :rules="cashRules" label-position="top" @submit.prevent>
        <el-form-item label="Tiền khách đưa" prop="cashReceived">
          <el-input-number v-model="paymentModal.cashReceived" :min="0" :step="1000" class="w-full" size="large" :controls="false" @keydown="filterNumberInput"><template #suffix>₫</template></el-input-number>
        </el-form-item>
        <div class="flex gap-2 flex-wrap mb-4">
          <el-tag v-for="amt in quickCashOptions" :key="amt" effect="plain" class="cursor-pointer hover:bg-gray-100" size="large" @click="setCashReceived(amt)">{{ formatK(amt) }}</el-tag>
        </div>
        <div class="flex justify-between p-3 bg-gray-50 rounded">
          <span>Tiền thừa trả khách:</span>
          <span class="font-bold" :class="cashChange < 0 ? 'text-red-500' : 'text-blue-600'">{{ formatCurrency(Math.max(0, cashChange)) }}</span>
        </div>
      </el-form>
      <div v-if="paymentModal.selectedMethodCode === 'PAYM0002'" class="text-center p-4">
        <img :src="vietQRUrl" alt="QR Code" class="mx-auto small-qr object-contain border rounded" />
        <p class="mt-2 text-sm text-gray-500">Quét mã VietQR để thanh toán</p>
      </div>
      <template #footer>
        <div class="flex gap-3">
          <el-button @click="modals.showPayment = false" size="large">Đóng</el-button>
          <el-button type="primary" :loading="isSubmitting" @click="submitPayment" size="large" class="flex-1">Xác nhận</el-button>
        </div>
      </template>
    </el-dialog>

    <el-dialog v-model="modals.showVoucherList" title="Kho Voucher" width="700px" align-center class="voucher-dialog">
      <div class="dialog-body-custom">
        <el-scrollbar height="400px">
          <el-empty v-if="visibleVouchers.length === 0" description="Không có voucher nào khả dụng" :image-size="100" />
          <div v-for="v in visibleVouchers" :key="v.id" class="coupon-card voucher-style" :class="{ 'opacity-60': !isVoucherEligible(v).valid }">
            <div class="coupon-left" @click="isVoucherEligible(v).valid && handleVoucherSelected(v)">
              <div class="coupon-title">
                <el-tag :type="isVoucherEligible(v).valid ? 'warning' : 'info'" effect="dark" size="small" class="mr-2">{{ v.code }}</el-tag>
                <span class="font-bold" :class="isVoucherEligible(v).valid ? 'text-gray-700' : 'text-gray-400'">{{ v.name || 'Voucher giảm giá' }}</span>
              </div>
              <div class="coupon-meta">
                <div class="meta-item"><el-icon><Calendar /></el-icon><span>{{ formatDate(v.startDate) }} - {{ formatDate(v.endDate) }}</span></div>
                <div class="meta-item" v-if="v.minOrderAmount > 0"><el-icon><Warning /></el-icon><span>Đơn tối thiểu: {{ formatCurrency(v.minOrderAmount) }}</span></div>
                <div class="meta-item text-orange" v-if="v.quantity"><el-icon><Timer /></el-icon><span>Còn lại: {{ v.quantity - (v.usageCount || 0) }} lượt</span></div>
              </div>
            </div>
            <div class="coupon-right">
              <div class="discount-amount" :class="isVoucherEligible(v).valid ? '' : 'text-gray-400'">{{ getDiscountLabel(v) }}</div>
              <div v-if="!isVoucherEligible(v).valid" class="text-xs text-red-500 font-medium text-center">Thiếu {{ formatCurrency(isVoucherEligible(v).missing) }}</div>
              <el-button :type="isVoucherEligible(v).valid ? 'warning' : 'info'" :plain="isVoucherEligible(v).valid" :disabled="!isVoucherEligible(v).valid" size="small" round @click="handleVoucherSelected(v)">{{ isVoucherEligible(v).valid ? 'Áp dụng' : 'Chưa đủ ĐK' }}</el-button>
            </div>
          </div>
        </el-scrollbar>
      </div>
    </el-dialog>

    <AppModal ref="appModal" />
    <AppAlert ref="appAlert" />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted, watch, nextTick } from 'vue';
import {
  Plus, Search, Sort, Delete, Ticket, MagicStick, CircleClose,
  DArrowRight, DArrowLeft, Present, Discount, ShoppingCart, Calendar, Timer, Warning, InfoFilled, Check, Money,
  User, Avatar, ArrowRight, Close
} from '@element-plus/icons-vue';

import productDetailService from '@/services/ProductDetailService';
import VoucherService from '@/services/VoucherService';
import StaffService from '@/services/StaffService';
import BillService from '@/services/BillService';
import CustomerService from '@/services/CustomerService';
import PaymentMethodService from '@/services/PaymentMethodService';

import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';
import CustomerModal from '@/components/CustomerModal.vue';
import ProductModal from '@/components/ProductModal.vue';


import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const showCart = ref(true);
const toggleCart = () => { showCart.value = !showCart.value; };

const appModal = ref(null);
const appAlert = ref(null);
const cashFormRef = ref(null);
const activeTabName = ref('0');
const isSubmitting = ref(false);

const productVariants = ref([]);
const defaultStaff = { id: 0, name: 'Nhân viên' };
const defaultCustomer = { id: 0, name: 'Khách lẻ', phone: '' };

const currentStaff = ref(defaultStaff);
const customers = ref([]);
const customerKhachLe = ref(defaultCustomer);
const vouchers = ref([]);
const promotions = ref([]);
const paymentMethods = ref([]);
const pendingOrders = ref([]);
const currentOrderIndex = ref(0);
const attributes = reactive({ colors: [], sizes: [], materials: [] });

const cartSortOrder = ref('new-to-old');
const sessionSales = reactive({ total: 0, orderCount: 0, cash: 0, transfer: 0 });

const modals = reactive({ showCustomer: false, showPayment: false, showVoucherList: false });
const paymentModal = reactive({ selectedMethodId: null, selectedMethodCode: null, cashReceived: 0 });
const today = new Date().toISOString().split('T')[0];

const stompClient = ref(null);

const cashRules = reactive({
  cashReceived: [
    { required: true, message: 'Vui lòng nhập số tiền', trigger: 'blur' },
    {
      validator: (rule, value, callback) => {
        if (value === null || value === undefined || isNaN(value)) {
          callback(new Error('Vui lòng nhập số tiền hợp lệ'));
        } else if (value < 0) {
          callback(new Error('Số tiền nhập vào không được âm'));
        } else if (value < totalAmount.value) {
          callback(new Error('Số tiền khách đưa chưa đủ'));
        } else {
          callback();
        }
      },
      trigger: ['change', 'blur']
    }
  ]
});

const createEmptyOrderObject = (id, staff, defaultCustomer) => ({
  id: id,
  customer: defaultCustomer,
  staff: staff || defaultStaff,
  cart: [],
  appliedVoucherCode: '',
  voucherDiscount: 0,
  appliedBillPromotion: null,
  billPromotionDiscount: 0,
  appliedCustomerPromotion: null,
  customerPromotionDiscount: 0,
  billPromotionDisabled: false,
  customerPromotionDisabled: false,
  voucherStatus: '',
  voucherMessage: '',
});

const allActivePromotions = computed(() => []);

const productsWithPromotions = computed(() => {
  const usedQuantities = {};
  pendingOrders.value.forEach(order => {
    order.cart.forEach(item => {
      if (!usedQuantities[item.productDetailId]) usedQuantities[item.productDetailId] = 0;
      usedQuantities[item.productDetailId] += item.quantity;
    });
  });

  return productVariants.value.map(p => {
    const used = usedQuantities[p.id] || 0;
    const displayStock = Math.max(0, p.stock - used);

    return {
      ...p,
      originalPrice: p.price,
      price: p.price,
      salePrice: null,
      stock: displayStock,
      realStock: p.realStock || p.stock
    };
  });
});

const currentOrder = computed(() => {
  if (pendingOrders.value.length === 0) return null;
  return pendingOrders.value[currentOrderIndex.value];
});
const sortedCart = computed(() => {
  if (!currentOrder.value || !currentOrder.value.cart) return [];
  const cart = [...currentOrder.value.cart];
  return cartSortOrder.value === 'new-to-old'
    ? cart.sort((a, b) => b.timestamp - a.timestamp)
    : cart.sort((a, b) => a.timestamp - b.timestamp);
});
const subtotal = computed(() => currentOrder.value && currentOrder.value.cart
  ? currentOrder.value.cart.reduce((t, i) => t + (Number(i.price) * (Number(i.quantity) || 0)), 0)
  : 0);

const availableBillPromotions = computed(() => {
  if (!currentOrder.value || currentOrder.value.cart.length === 0) return [];
  return allActivePromotions.value.filter(p => !p.promotionProductDetails?.length && !p.promotionCustomers?.length && subtotal.value >= (p.minOrderAmount||0));
});

const availableCustomerPromotions = computed(() => {
  if (!currentOrder.value || !currentOrder.value.customer?.accountId || currentOrder.value.cart.length === 0) return [];
  const base = totalAfterBillPromo.value;
  return allActivePromotions.value.filter(p => !p.promotionProductDetails?.length && p.promotionCustomers?.length > 0 && base >= (p.minOrderAmount||0));
});

const bestBillPromotion = computed(() => {
  if (!currentOrder.value || currentOrder.value.billPromotionDisabled) return null;
  const promos = availableBillPromotions.value;
  if(promos.length === 0) return null;
  let best = null, maxD = 0;
  for(const p of promos) {
    let d = 0, val = Number(p.discountValue)||0;
    if(p.discountType?.toLowerCase() === 'percent') d = subtotal.value * (val/100); else d = val;
    d = Math.min(d, subtotal.value);
    if(d > maxD) { maxD = d; best = { id: p.id, code: p.code, discountAmount: d }; }
  }
  return best;
});

const billPromotionDiscount = computed(() => currentOrder.value?.billPromotionDiscount || 0);
const totalAfterBillPromo = computed(() => subtotal.value - billPromotionDiscount.value);

const bestCustomerPromotion = computed(() => {
  if (!currentOrder.value || currentOrder.value.customerPromotionDisabled) return null;
  const promos = availableCustomerPromotions.value;
  if(promos.length === 0) return null;
  let best = null, maxD = 0, base = totalAfterBillPromo.value;
  for(const p of promos) {
    let d = 0, val = Number(p.discountValue)||0;
    if(p.discountType?.toLowerCase() === 'percent') d = base * (val/100); else d = val;
    d = Math.min(d, base);
    if(d > maxD) { maxD = d; best = { id: p.id, code: p.code, discountAmount: d }; }
  }
  return best;
});

const customerPromotionDiscount = computed(() => currentOrder.value?.customerPromotionDiscount || 0);
const totalAfterCustomerPromo = computed(() => totalAfterBillPromo.value - customerPromotionDiscount.value);

const voucherDiscount = computed(() => {
  if(!currentOrder.value?.appliedVoucherCode) return 0;
  const v = vouchers.value.find(vc => vc.code === currentOrder.value.appliedVoucherCode);
  if(!v) return 0;
  const base = totalAfterCustomerPromo.value;
  if(base < (v.minOrderAmount||0)) return 0;
  let d = 0, val = Number(v.discountValue)||0;
  if(v.discountType?.includes('percent')) d = base * (val/100); else d = val;
  d = Math.min(d, Number(v.maxDiscountAmount) || Infinity);
  return Math.min(d, base);
});

const totalAmount = computed(() => Math.max(0, totalAfterCustomerPromo.value - voucherDiscount.value));
const isOrderValid = computed(() => currentOrder.value && currentOrder.value.staff && currentOrder.value.customer && currentOrder.value.cart.length > 0);

const cartItemCount = computed(() => {
  if (!currentOrder.value || !currentOrder.value.cart) return 0;
  return currentOrder.value.cart.reduce((sum, item) => sum + (item.quantity || 0), 0);
});

function filterNumberInput(e) {
  const allowedKeys = ['Backspace', 'Delete', 'Tab', 'Escape', 'Enter', 'ArrowLeft', 'ArrowRight', 'Home', 'End'];
  if (allowedKeys.includes(e.key)) {
    return;
  }
  if ((e.ctrlKey || e.metaKey) && ['a', 'c', 'v', 'x'].includes(e.key.toLowerCase())) {
    return;
  }
  if (!/^[0-9]$/.test(e.key)) {
    e.preventDefault();
  }
}

const visibleVouchers = computed(() => {
  return vouchers.value.filter(v => {
    const isDateValid = v.startDate <= today && v.endDate >= today;
    const isStatusActive = v.status === 1;
    const isQuantityValid = !v.quantity || (v.quantity - (v.usageCount || 0) > 0);
    return isDateValid && isStatusActive && isQuantityValid;
  });
});

const isVoucherEligible = (v) => {
  if (!currentOrder.value) return { valid: false, missing: 0 };
  const baseAmount = totalAfterCustomerPromo.value;
  const minRequired = v.minOrderAmount || 0;
  if (baseAmount >= minRequired) {
    return { valid: true, missing: 0 };
  }
  return { valid: false, missing: minRequired - baseAmount };
};

const cashChange = computed(() => (paymentModal.selectedMethodCode === 'PAYM0001' && paymentModal.cashReceived >= 0) ? Math.max(0, paymentModal.cashReceived - totalAmount.value) : 0);
const quickCashOptions = computed(() => {
  const total = totalAmount.value;
  const standard = [100000, 200000, 500000, 1000000];
  const amounts = [total, ...standard.filter(amount => amount > total)];

  return [...new Set(amounts)].sort((a,b)=>a-b);
});

const vietQRUrl = computed(() => {
  if (!currentOrder.value || totalAmount.value <= 0) return '';
  const bin = '970423';
  const stk = '31524032004';
  const amount = totalAmount.value;
  const content = encodeURIComponent(`BILL_${currentOrder.value.id}_${Date.now()}`);
  return `https://api.vietqr.io/image/${bin}-${stk}-compact.png?amount=${amount}&addInfo=${content}`;
});

watch(bestBillPromotion, (newPromo) => { if(currentOrder.value && !currentOrder.value.billPromotionDisabled) { currentOrder.value.appliedBillPromotion = newPromo; currentOrder.value.billPromotionDiscount = newPromo?.discountAmount || 0; } });
watch(bestCustomerPromotion, (newPromo) => { if(currentOrder.value && !currentOrder.value.customerPromotionDisabled) { currentOrder.value.appliedCustomerPromotion = newPromo; currentOrder.value.customerPromotionDiscount = newPromo?.discountAmount || 0; } });
watch(totalAfterCustomerPromo, (newBase) => {
  if(currentOrder.value?.appliedVoucherCode) {
    const v = vouchers.value.find(vc => vc.code === currentOrder.value.appliedVoucherCode);
    if(v && newBase < (v.minOrderAmount||0)) {
      currentOrder.value.appliedVoucherCode = '';
      appAlert.value.show('Cảnh báo', `Voucher ${v.code} bị hủy do không đủ điều kiện`, 'warning');
    }
  }
  if(currentOrder.value) currentOrder.value.voucherDiscount = voucherDiscount.value;
});

watch(() => currentOrder.value?.customer, (newCustomer) => {
  if (newCustomer) {
    const customerId = newCustomer.id || customerKhachLe.value.id;
    loadVouchers(customerId);
  }
}, { deep: true });

async function loadVouchers(customerId) {
  try {
    const data = await VoucherService.getAvailableVouchers(customerId);
    vouchers.value = data;
  } catch (e) {
    console.error("Lỗi tải voucher khả dụng:", e);
  }
}

async function loadProductVariantsAndAttributes() {
  try {
    const productResponse = await productDetailService.getAllProductDetail();
    productVariants.value = productResponse.data.map(p => ({
      id: p.id,
      price: p.price,
      stock: p.quantity,
      productName: p.product.name,
      colorName: p.color.name,
      sizeName: p.size.name,
      code: p.code,
      image: p.primaryImageUrl,
      materialName: p.product?.material?.name || p.material?.name || 'N/A'
    }));

    attributes.colors = [...new Set(productVariants.value.map(p => p.colorName))].filter(Boolean);
    attributes.sizes = [...new Set(productVariants.value.map(p => p.sizeName))].filter(Boolean);
    attributes.materials = [...new Set(productVariants.value.map(p => p.materialName))].filter(Boolean);

    return true;
  } catch (e) {
    console.error("Lỗi tải dữ liệu sản phẩm:", e);
    return false;
  }
}

function connectWebSocket() {
  const client = new Client();

  client.webSocketFactory = () => {
    return new SockJS('http://localhost:8080/ws-connect');
  };

  client.onConnect = (frame) => {
    client.subscribe('/topic/stock', (message) => {
      loadProductVariantsAndAttributes();
      appAlert.value.show('Cảnh báo', 'Tồn kho đã thay đổi', 'warning');
    });

    client.subscribe('/topic/vouchers', async (message) => {
      const currentCustomerId = currentOrder.value?.customer?.id || customerKhachLe.value.id;
      await loadVouchers(currentCustomerId);

      if (currentOrder.value?.appliedVoucherCode) {
        const v = vouchers.value.find(vc => vc.code === currentOrder.value.appliedVoucherCode);
        if (!v || v.status !== 1) {
          currentOrder.value.appliedVoucherCode = '';
          appAlert.value.show('Thông báo', 'Voucher bạn đang dùng đã bị gỡ bỏ hoặc hết hạn', 'warning');
        } else {
          appAlert.value.show('Thông báo', 'Dữ liệu Voucher đã được cập nhật', 'info');
        }
      }
    });
  };

  client.onStompError = (frame) => {
    console.error('Broker error', frame);
  };

  stompClient.value = client;
  client.activate();
}

function formatCurrency(val) { return Number(val).toLocaleString('vi-VN') + ' đ'; }
function formatK(val) {
  if (val >= 1000000) return (val/1000000).toLocaleString('vi-VN') + ' tr';
  if (val >= 1000) return (val/1000).toLocaleString('vi-VN') + 'k';
  return val.toLocaleString('vi-VN');
}

function formatDate(dateString) {
  if (!dateString) return '';
  const date = new Date(dateString);
  return date.toLocaleDateString('vi-VN', { day: '2-digit', month: '2-digit', year: 'numeric' });
}

function getDiscountLabel(item) {
  if (item.discountType?.toLowerCase().includes('percent')) {
    return `Giảm ${item.discountValue}%`;
  }
  return `Giảm ${formatCurrency(item.discountValue)}`;
}

function handleTabChange(name) { currentOrderIndex.value = Number(name); }

function toggleCartSort() {
  cartSortOrder.value = cartSortOrder.value === 'new-to-old' ? 'old-to-new' : 'new-to-old';
}

function addNewOrder() {
  if(pendingOrders.value.length >= 5) { appAlert.value.show('Cảnh báo','Tối đa 5 đơn','warning'); return; }
  const maxId = pendingOrders.value.reduce((m,o)=>Math.max(m,o.id),0);
  pendingOrders.value.push(createEmptyOrderObject(maxId+1, currentStaff.value, customerKhachLe.value));
  activeTabName.value = String(pendingOrders.value.length-1);
  currentOrderIndex.value = pendingOrders.value.length-1;
}

function clearOrder(idx) { pendingOrders.value[idx] = createEmptyOrderObject(pendingOrders.value[idx].id, currentStaff.value, customerKhachLe.value); }

function addToCart(p) {
  if(!currentOrder.value) { appAlert.value.show('Lỗi','Vui lòng tạo đơn hàng mới','error'); return; }

  const maxStock = p.realStock || p.stock;

  const exist = currentOrder.value.cart.find(i=>i.productDetailId === p.id);
  if(exist) {
    if(exist.quantity < maxStock) exist.quantity++;
    else appAlert.value.show('Lỗi','Hết hàng','error');
  }
  else {
    if (maxStock <= 0) {
      appAlert.value.show('Lỗi','Sản phẩm đã hết hàng','error');
      return;
    }
    currentOrder.value.cart.push({
      cartItemId:Date.now(),
      productDetailId:p.id,
      name:p.productName,
      color:p.colorName,
      size:p.sizeName,
      price:p.price,
      quantity:1,
      stock: maxStock,
      timestamp:Date.now()
    });
  }
}

function handleQuantityChange(row, val) {
  if (!val || val < 1) {
    nextTick(() => { row.quantity = 1; });
    return;
  }
  if (val > row.stock) {
    nextTick(() => { row.quantity = row.stock; });
    appAlert.value.show('Lỗi', `Kho chỉ còn ${row.stock}`, 'warning');
  }
}

function handleQuantityBlur(row) {
  if (!row.quantity || row.quantity < 1) {
    row.quantity = 1;
  }
}

function removeItem(item) {
  if(!currentOrder.value) return;
  const idx = currentOrder.value.cart.findIndex(i=>i.cartItemId===item.cartItemId);
  if(idx!==-1) currentOrder.value.cart.splice(idx,1);
}

function applyVoucher(code) {
  if(!currentOrder.value) return;
  if(!code) {
    currentOrder.value.appliedVoucherCode = '';
    currentOrder.value.voucherStatus = '';
    currentOrder.value.voucherMessage = '';
    return;
  }
  const v = vouchers.value.find(vc => vc.code.toUpperCase() === code.toUpperCase());
  if (v) {
    const base = totalAfterCustomerPromo.value;
    if (base >= (v.minOrderAmount || 0)) {
      currentOrder.value.appliedVoucherCode = v.code;
      currentOrder.value.voucherStatus = 'success';
      let d = 0, val = Number(v.discountValue) || 0;
      if (v.discountType?.toLowerCase().includes('percent')) d = base * (val / 100); else d = val;
      d = Math.min(d, Number(v.maxDiscountAmount) || Infinity);
      d = Math.min(d, base);
      currentOrder.value.voucherMessage = `Đã áp dụng Voucher thành công! Giảm -${formatCurrency(d)}`;
      appAlert.value.show('Thành công', 'Áp dụng Voucher thành công', 'success');
    } else {
      currentOrder.value.voucherStatus = 'error';
      currentOrder.value.voucherMessage = `Đơn hàng chưa đạt mức tối thiểu ${formatCurrency(v.minOrderAmount)}`;
      appAlert.value.show('Lỗi', currentOrder.value.voucherMessage, 'error');
      currentOrder.value.appliedVoucherCode = '';
    }
  } else {
    currentOrder.value.voucherStatus = 'error';
    currentOrder.value.voucherMessage = 'Mã voucher không tồn tại hoặc đã hết hạn';
    appAlert.value.show('Lỗi', currentOrder.value.voucherMessage, 'error');
    currentOrder.value.appliedVoucherCode = '';
  }
}

function autoApplyVoucher() {
  if (!currentOrder.value || currentOrder.value.cart.length === 0) return;
  let best = null, maxD = 0, base = totalAfterCustomerPromo.value;
  for(const v of visibleVouchers.value) {
    if(base < (v.minOrderAmount||0)) continue;
    let d = 0, val = Number(v.discountValue)||0;
    if(v.discountType?.toLowerCase().includes('percent')) d = base * (val/100); else d = val;
    d = Math.min(d, Number(v.maxDiscountAmount)||Infinity);
    d = Math.min(d, base);
    if(d > maxD) { maxD = d; best = v; }
  }
  if(best) {
    currentOrder.value.appliedVoucherCode = best.code;
    currentOrder.value.voucherStatus = 'success';
    currentOrder.value.voucherMessage = `Đã tự động áp dụng: Giảm -${formatCurrency(maxD)}`;
    appAlert.value.show('Thành công', `Đã áp dụng mã ${best.code}`, 'success');
  } else {
    currentOrder.value.voucherStatus = 'error';
    currentOrder.value.voucherMessage = 'Không tìm thấy mã giảm giá phù hợp';
    appAlert.value.show('Thông báo', 'Không có mã phù hợp', 'info');
  }
}

function openCustomerModal() { modals.showCustomer = true; }
function closeCustomerModal() { modals.showCustomer = false; }
function handleCustomerSelected(c) { if(currentOrder.value) currentOrder.value.customer = c; modals.showCustomer = false; }
function openVoucherListModal() { modals.showVoucherList = true; }
function handleVoucherSelected(v) { applyVoucher(v.code); modals.showVoucherList = false; }
function openEndShiftModal() { appModal.value.show('Kết ca?','Xác nhận').then(ok=>{ if(ok) appAlert.value.show('OK','Đã kết ca','success'); }); }
function toggleBillPromotion(val) { if(currentOrder.value) currentOrder.value.billPromotionDisabled = val; }
function toggleCustomerPromotion(val) { if(currentOrder.value) currentOrder.value.customerPromotionDisabled = val; }

function openPaymentModal() {
  if(isOrderValid.value) {
    if (paymentMethods.value.length > 0 && !paymentModal.selectedMethodId) {
      const defaultMethod = paymentMethods.value.find(m => m.code === 'PAYM0001') || paymentMethods.value[0];
      selectPaymentMethod(defaultMethod);
    } else if (paymentModal.selectedMethodId) {
      const currentMethod = paymentMethods.value.find(m => m.id === paymentModal.selectedMethodId);
      if (currentMethod?.code === 'PAYM0001') {
        paymentModal.cashReceived = totalAmount.value;
      }
    }

    modals.showPayment = true;
  }
}

function selectPaymentMethod(m) {
  paymentModal.selectedMethodId = m.id;
  paymentModal.selectedMethodCode = m.code;
  if(cashFormRef.value) cashFormRef.value.clearValidate();
  if(m.code === 'PAYM0001') {
    paymentModal.cashReceived = totalAmount.value;
  } else {
    paymentModal.cashReceived = 0;
  }
}

function setCashReceived(v) { paymentModal.cashReceived = v; }

async function submitPayment() {
  if (!currentOrder.value) { appAlert.value.show('Lỗi', 'Không tìm thấy đơn hàng', 'error'); return; }
  if (paymentModal.selectedMethodCode === 'PAYM0001') {
    if (!cashFormRef.value) return;
    await cashFormRef.value.validate((valid) => {
      if (valid) processPaymentTransaction();
    });
  } else {
    processPaymentTransaction();
  }
}

async function processPaymentTransaction() {
  if (!paymentModal.selectedMethodId) { appAlert.value.show('Lỗi', 'Chọn PTTT', 'error'); return; }
  isSubmitting.value = true;
  try {
    const usedVoucher = vouchers.value.find(v => v.code === currentOrder.value.appliedVoucherCode);
    const productPromotionIds = currentOrder.value.cart.map(item => {
      return null;
    }).filter(id => id !== null);

    const billPromotionId = currentOrder.value.billPromotionDisabled ? null : currentOrder.value.appliedBillPromotion?.id;
    const customerPromotionId = currentOrder.value.customerPromotionDisabled ? null : currentOrder.value.appliedCustomerPromotion?.id;

    const allPromotionIds = [...productPromotionIds];
    if (billPromotionId) allPromotionIds.push(billPromotionId);
    if (customerPromotionId) allPromotionIds.push(customerPromotionId);
    const uniquePromotionIds = [...new Set(allPromotionIds)].filter(id => id !== null);

    const billPayload = {
      staff: { id: currentStaff.value.id },
      customer: { id: currentOrder.value.customer.id },
      paymentMethod: { id: paymentModal.selectedMethodId },
      voucherId: usedVoucher ? usedVoucher.id : null,
      orderType: 0,
      promotionIds: uniquePromotionIds,
      billDetails: currentOrder.value.cart.map(item => ({
        productDetail: { id: item.productDetailId },
        quantity: item.quantity,
        priceAtPurchase: item.price
      })),
      grandTotal: totalAmount.value,
      subTotal: subtotal.value,
      discountValue: (currentOrder.value.billPromotionDiscount || 0) + (currentOrder.value.customerPromotionDiscount || 0) + (currentOrder.value.voucherDiscount || 0),
      shippingFee: 0,
      consigneeName: currentOrder.value.customer.name,
      email: currentOrder.value.customer.email || null,
      phoneNumber: currentOrder.value.customer.phone,
      shippingAddress: currentOrder.value.customer.address || 'Bán tại quầy'
    };

    await BillService.createBill(billPayload);

    sessionSales.total += totalAmount.value;
    sessionSales.orderCount++;
    if (paymentModal.selectedMethodCode === 'PAYM0001') sessionSales.cash += totalAmount.value;
    else sessionSales.transfer += totalAmount.value;

    loadProductVariantsAndAttributes();

    appAlert.value.show('Thành công', 'Thanh toán đơn hàng thành công', 'success');
    modals.showPayment = false;

    const completedIndex = currentOrderIndex.value;
    pendingOrders.value.splice(completedIndex, 1);

    if (pendingOrders.value.length > 0) {
      currentOrderIndex.value = Math.min(completedIndex, pendingOrders.value.length - 1);
      activeTabName.value = String(currentOrderIndex.value);
    } else {
      addNewOrder();
    }
  } catch (e) {
    console.error("Lỗi thanh toán:", e);
    appAlert.value.show('Lỗi', 'Thất bại: ' + (e.response?.data?.message || e.message || 'Lỗi không xác định'), 'error');
  } finally {
    isSubmitting.value = false;
  }
}


watch(pendingOrders, (newVal) => {
  localStorage.setItem('pos_pending_orders', JSON.stringify(newVal));
}, { deep: true });


watch(currentOrderIndex, (newVal) => {
  localStorage.setItem('pos_current_order_index', String(newVal));
});

function handleTabRemove(targetName) {
  const index = Number(targetName);
  if (isNaN(index) || index < 0 || index >= pendingOrders.value.length) return;
  
  pendingOrders.value.splice(index, 1);
  
  if (pendingOrders.value.length === 0) {
    addNewOrder();
  } else {
    let newIndex = currentOrderIndex.value;
    if (index < currentOrderIndex.value) {
      newIndex--;
    } else if (newIndex >= pendingOrders.value.length) {
      newIndex = pendingOrders.value.length - 1;
    }
    currentOrderIndex.value = newIndex;
    activeTabName.value = String(newIndex);
  }
}

onMounted(async () => {
  try {
    const [staffRes, customerRes, paymentRes] = await Promise.all([
      StaffService.getById(1), CustomerService.getAllCustomers(), PaymentMethodService.getActivePaymentMethods()
    ]);

    currentStaff.value = staffRes.data || defaultStaff;
    customers.value = customerRes.data || [];
    customerKhachLe.value = customers.value.find(c=>c.id===1) || defaultCustomer;

    const paymentData = paymentRes.data || [];
    paymentMethods.value = paymentData.map(m=>({...m, code: m.code || `M${m.id}`})) || [];

    await loadProductVariantsAndAttributes();

    
    const savedOrders = localStorage.getItem('pos_pending_orders');
    const savedIndex = localStorage.getItem('pos_current_order_index');

    if (savedOrders) {
      try {
        const parsed = JSON.parse(savedOrders);
        if (Array.isArray(parsed) && parsed.length > 0) {
          pendingOrders.value = parsed;
          if (savedIndex !== null) {
            const idx = Number(savedIndex);
            if (idx >= 0 && idx < parsed.length) {
              currentOrderIndex.value = idx;
              activeTabName.value = String(idx);
            } else {
              currentOrderIndex.value = 0;
              activeTabName.value = '0';
            }
          } else {
            currentOrderIndex.value = 0;
            activeTabName.value = '0';
          }
        }
      } catch (err) {
        console.error("Failed to parse saved POS orders from localStorage:", err);
      }
    }

    if (pendingOrders.value.length === 0) {
      pendingOrders.value.push(createEmptyOrderObject(1, currentStaff.value, customerKhachLe.value));
      activeTabName.value = '0';
      currentOrderIndex.value = 0;
    }

    const initialCustomerId = currentOrder.value?.customer?.id || customerKhachLe.value.id || 1;
    await loadVouchers(initialCustomerId);

    connectWebSocket();

  } catch (e) {
    console.error("Lỗi tải dữ liệu khởi tạo:", e);
    
    const savedOrders = localStorage.getItem('pos_pending_orders');
    if (savedOrders) {
      try {
        const parsed = JSON.parse(savedOrders);
        if (Array.isArray(parsed) && parsed.length > 0) {
          pendingOrders.value = parsed;
        }
      } catch (err) {}
    }
    if (pendingOrders.value.length === 0) {
      pendingOrders.value.push(createEmptyOrderObject(1, currentStaff.value, customerKhachLe.value));
    }
  }
});
</script>

<style scoped>
.h-full { height: 100%; }
.w-full { width: 100%; }
.flex { display: flex; }
.flex-1 { flex: 1; }
.flex-col { flex-direction: column; }
.items-center { align-items: center; }
.justify-between { justify-content: space-between; }
.justify-center { justify-content: center; }
.gap-2 { gap: 8px; }
.gap-3 { gap: 12px; }
.mb-1 { margin-bottom: 4px; }
.mb-2 { margin-bottom: 8px; }
.mb-3 { margin-bottom: 12px; }
.mb-4 { margin-bottom: 16px; }
.mt-1 { margin-top: 4px; }
.mt-2 { margin-top: 8px; }
.mt-0\.5 { margin-top: 2px; }
.ml-1 { margin-left: 4px; }
.ml-2 { margin-left: 8px; }
.mr-1 { margin-right: 4px; }
.mx-auto { margin-left: auto; margin-right: auto; }
.p-3 { padding: 12px; }
.p-4 { padding: 16px; }
.px-1 { padding-left: 4px; padding-right: 4px; }
.py-8 { padding-top: 32px; padding-bottom: 32px; }
.my-2 { margin-top: 8px; margin-bottom: 8px; }
.my-3 { margin-top: 12px; margin-bottom: 12px; }
.text-xs { font-size: 12px; }
.text-sm { font-size: 14px; }
.text-lg { font-size: 18px; }
.text-xl { font-size: 20px; }
.text-2xl { font-size: 24px; }
.text-3xl { font-size: 28px; }
.font-bold { font-weight: 700; }
.font-medium { font-weight: 500; }
.text-center { text-align: center; }
.text-right { text-align: right; }
.text-gray { color: #909399; }
.text-gray-600 { color: #4b5563; }
.text-gray-700 { color: #374151; }
.text-primary { color: #409EFF; }
.text-success { color: #67C23A; }
.text-danger { color: #F56C6C; }
.text-orange { color: #E6A23C; }
.text-purple { color: #a855f7; }
.text-blue-600 { color: #2563eb; }
.text-green-600 { color: #059669; }
.text-dark { color: #1f2937; }
.bg-white { background-color: #fff; }
.bg-gray-50 { background-color: #f9fafb; }
.bg-gray-100 { background-color: #f3f4f6; }
.bg-green-50 { background-color: #ecfdf5; }
.bg-blue-50 { background-color: #eff6ff; }
.border { border: 1px solid #e5e7eb; }
.rounded { border-radius: 4px; }
.cursor-pointer { cursor: pointer; }
.pointer { cursor: pointer; }
.transition-all { transition: all 0.2s; }
.line-clamp-1 { display: -webkit-box; -webkit-line-clamp: 1; -webkit-box-orient: vertical; overflow: hidden; }
.text-truncate { white-space: nowrap; overflow: hidden; text-overflow: ellipsis; display: block; }
.overflow-hidden { overflow: hidden; }
.rotate-icon { transform: rotate(180deg); transition: transform 0.3s; }
.hover-scale:hover { transform: scale(1.2); }

.text-variant { font-weight: 800; color: #4b5563; display: flex; gap: 4px; }
.separator { color: #9ca3af; font-weight: 400; }

.pos-container {
  background: #fff;
  height: 100vh;
  overflow: hidden;
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
  display: flex;
  padding: 0;
  box-sizing: border-box;
  position: relative;
}

.product-panel-wrapper {
  height: 100%;
  transition: width 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  background: #fff;
  border-right: 1px solid #e4e7ed;
  overflow: hidden;
}

.order-panel-wrapper {
  height: 100%;
  background: #fff;
  display: flex;
  flex-direction: column;
  flex: 1;
  overflow: hidden;
  transition: all 0.4s ease;
}

.hidden-panel {
  width: 0 !important;
  opacity: 0;
  padding: 0;
  flex: 0;
  overflow: hidden;
}

.order-tabs-wrapper {
  background: #f9fafb;
  display: flex;
  height: 38px;
  align-items: flex-end;
  border-bottom: 1px solid #e4e7ed;
  padding: 0 4px;
}

.pos-tabs {
  flex: 1;
  overflow: hidden;
  margin-bottom: -1px;
}

:deep(.el-tabs__header) {
  margin: 0;
  border-bottom: none !important;
}
:deep(.el-tabs__nav-wrap.is-scrollable) {
  padding: 0 !important;
}
:deep(.el-tabs__nav-prev),
:deep(.el-tabs__nav-next) {
  display: none !important;
}

:deep(.el-tabs__nav) {
  border: none !important;
}

:deep(.el-tabs__item) {
  height: 32px !important;
  line-height: 32px !important;
  border: 1px solid transparent !important;
  margin-right: 2px;
  border-radius: 6px 6px 0 0;
  color: #6b7280;
  transition: all 0.2s;
  font-size: 13px !important;
}

:deep(.el-tabs__item:hover:not(.is-active)) {
  background: #e5e7eb;
}

:deep(.el-tabs__item.is-active) {
  color: #2563eb;
  font-weight: 700;
  background: #fff;
  border-color: #e4e7ed !important;
  border-bottom-color: #fff !important;
  position: relative;
  z-index: 1;
}

.header-actions {
  display: flex;
  gap: 6px;
  align-items: center;
  padding: 0 8px;
  height: 38px;
  background: transparent;
}

.header-actions .el-button.is-circle {
  width: 28px;
  height: 28px;
  min-height: 28px;
  padding: 0;
  border: none;
  background: transparent;
  color: #6b7280;
}
.header-actions .el-button.is-circle:hover {
  background: #e5e7eb;
  color: #2563eb;
}

.tab-label-content { display: flex; align-items: center; justify-content: center; gap: 4px; }
.custom-badge { margin-top: 6px; }

.order-context { display: flex; flex-direction: column; height: calc(100% - 38px); }
.info-section-compact {
  display: flex;
  gap: 8px;
  padding: 8px 12px;
  background: #f9fafb;
  border-bottom: 1px solid #ebeef5;
}
.info-pill {
  flex: 1;
  display: flex;
  align-items: center;
  padding: 6px 10px;
  border-radius: 8px;
  font-size: 13px;
  min-width: 0;
}
.staff-pill {
  background-color: #f3f4f6;
  color: #374151;
  border: 1px solid #e5e7eb;
}
.customer-pill {
  background-color: #ecfdf5;
  color: #047857;
  border: 1px solid #a7f3d0;
  cursor: pointer;
  justify-content: space-between;
  transition: all 0.2s ease;
}
.customer-pill:hover {
  background-color: #d1fae5;
  border-color: #34d399;
}
.customer-info-content {
  display: flex;
  align-items: center;
  min-width: 0;
  flex: 1;
}
.pill-label {
  font-weight: 500;
  margin-right: 4px;
  flex-shrink: 0;
  font-size: 11px;
  text-transform: uppercase;
  letter-spacing: 0.5px;
  opacity: 0.8;
}
.pill-value {
  font-weight: 700;
  min-width: 0;
}
.arrow-icon {
  margin-left: 4px;
  flex-shrink: 0;
}
.d-flex { display: flex; }
.align-center { align-items: center; }

.cart-section { flex: 1; display: flex; flex-direction: column; overflow: hidden; }
.cart-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 8px 12px;
  background: #fafafa;
  border-bottom: 1px solid #ebeef5;
  font-size: 13px;
  color: #606266;
}
.sort-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  border-radius: 4px;
  transition: background-color 0.2s;
}
.sort-btn:hover { background-color: #e5e7eb; }

.cart-section :deep(.el-table) { --el-table-header-bg-color: #fff; --el-table-row-hover-bg-color: #f0f9ff; }
.cart-section :deep(.el-table th.el-table__cell) { border-bottom: 1px solid #f3f4f6; }
.cart-section :deep(.el-table td.el-table__cell) { border-bottom: 1px dashed #f3f4f6; vertical-align: middle; }

.custom-quantity-input { width: 80px !important; }
.custom-quantity-input :deep(.el-input__wrapper) {
  padding-left: 2px;
  padding-right: 2px;
  box-shadow: none;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
}
.custom-quantity-input :deep(.el-input-number__decrease),
.custom-quantity-input :deep(.el-input-number__increase) {
  border: none;
  background: transparent;
  width: 20px;
}
.custom-quantity-input :deep(.el-input__wrapper:hover) { border-color: #c0c4cc; }
.custom-quantity-input :deep(.el-input__wrapper.is-focus) { border-color: #409eff; box-shadow: 0 0 0 1px #409eff inset; }

.voucher-row-compact {
  display: flex;
  gap: 6px;
  margin-bottom: 8px;
  align-items: center;
}
.btn-tool-compact {
  width: 36px;
  height: 36px;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
}
.btn-auto-compact {
  background-color: #f3e8ff;
  color: #7e22ce;
  border-color: #d8b4fe;
}
.btn-auto-compact:hover {
  background-color: #e9d5ff;
}
.voucher-input :deep(.el-input__wrapper) {
  height: 36px;
  box-sizing: border-box;
}

.summary-section {
  padding: 16px;
  background: #fff;
  border-top: 1px solid #ebeef5;
  box-shadow: 0 -4px 16px rgba(0,0,0,0.06);
  z-index: 5;
  display: flex;
  flex-direction: column;
}
.promo-actions { display: flex; gap: 8px; }
.btn-tool { height: 36px; display: flex; align-items: center; justify-content: center; }
.btn-auto { background-color: #f3e8ff; color: #7e22ce; border-color: #d8b4fe; }
.btn-auto:hover { background-color: #e9d5ff; }

.footer-actions { display: flex; gap: 12px; margin-top: auto; }
.btn-footer { height: 50px; font-size: 16px; font-weight: 600; display: flex; align-items: center; justify-content: center; }
.btn-cancel { width: 100px; border-color: #e5e7eb; color: #6b7280; }
.btn-cancel:hover { background-color: #fef2f2; border-color: #fecaca; color: #dc2626; }
.btn-payment { flex: 1; background: linear-gradient(135deg, #2563eb 0%, #1d4ed8 100%); border: none; font-size: 18px; letter-spacing: 1px; box-shadow: 0 4px 12px rgba(37, 99, 235, 0.3); transition: all 0.2s; }
.btn-payment:hover { transform: translateY(-1px); box-shadow: 0 6px 16px rgba(37, 99, 235, 0.4); }
.btn-payment:disabled { background: #d1d5db; box-shadow: none; transform: none; }
.payment-dialog :deep(.el-dialog__body) { padding-top: 10px; padding-bottom: 10px; }

.promo-tabs {
  box-shadow: none;
  border: none;
}
.promo-tabs :deep(.el-tabs__content) {
  padding: 15px 5px;
  background-color: #f9fafb;
}

.coupon-card {
  display: flex;
  background: #fff;
  border-radius: 8px;
  margin-bottom: 12px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.05);
  border: 1px solid #e5e7eb;
  transition: all 0.2s ease;
  position: relative;
  overflow: hidden;
  cursor: pointer;
  height: auto;
  min-height: 90px;
}

.coupon-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0,0,0,0.1);
  border-color: #409eff;
}

.voucher-style {
  border-left: 4px solid #f97316;
}
.voucher-style:hover .discount-amount { color: #ea580c; }

.promo-style {
  border-left: 4px solid #2563eb;
  cursor: default;
}
.promo-style:hover { transform: none; border-color: #e5e7eb; border-left-color: #2563eb; }

.coupon-left {
  flex: 1;
  padding: 12px 16px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 4px;
}

.coupon-title {
  display: block;
  font-size: 14px;
  font-weight: 700;
  line-height: 1.4;
  color: #374151;
  margin-bottom: 4px;
  white-space: normal;
  word-break: break-word;
}

.coupon-meta {
  font-size: 12px;
  color: #6b7280;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
}

.coupon-right {
  width: 130px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 10px;
  border-left: 2px dashed #e5e7eb;
  background-color: #fdfdfd;
  gap: 6px;
  flex-shrink: 0;
}

.discount-amount {
  font-size: 18px;
  font-weight: 800;
  color: #374151;
  text-align: center;
}

.small-qr {
  width: 240px !important;
  height: 240px !important;
}

.voucher-style .discount-amount { color: #f97316; }
.promo-style .discount-amount { color: #2563eb; }
.opacity-60 { opacity: 0.6; }

.voucher-feedback-msg {
  font-size: 12px;
  font-weight: 600;
  text-align: left;
  padding-left: 4px;
}
.voucher-feedback-msg.success {
  color: #27ae60;
}
.voucher-feedback-msg.error {
  color: #e74c3c;
}
.voucher-input.voucher-success-border :deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #27ae60 inset, 0 0 8px rgba(39, 174, 96, 0.15) !important;
}
.voucher-input.voucher-error-border :deep(.el-input__wrapper) {
  box-shadow: 0 0 0 1px #e74c3c inset, 0 0 8px rgba(231, 76, 60, 0.15) !important;
}


:deep(::-webkit-scrollbar) {
  width: 5px !important;
  height: 5px !important;
}
:deep(::-webkit-scrollbar-thumb) {
  background: rgba(0, 0, 0, 0.15) !important;
  border-radius: 10px !important;
}
:deep(::-webkit-scrollbar-track) {
  background: transparent !important;
}
:deep(.el-table__body-wrapper) {
  overflow-x: hidden !important;
}
.cart-section :deep(.el-scrollbar__bar.is-horizontal) {
  display: none !important;
}


.collapse-handle-boundary {
  position: absolute;
  top: 0;
  bottom: 0;
  width: 12px;
  cursor: pointer;
  z-index: 1000;
  transition: left 0.4s cubic-bezier(0.4, 0, 0.2, 1);
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
}

.collapse-handle-btn {
  width: 20px;
  height: 48px;
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
  color: #4b5563;
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  transition: all 0.3s ease;
  border: 1px solid #e4e7ed;
}

.collapse-handle-boundary:hover .collapse-handle-btn {
  background: #2563eb;
  color: #fff;
  border-color: #2563eb;
  box-shadow: 0 4px 16px rgba(37, 99, 235, 0.2);
  transform: scale(1.1);
}

.collapse-handle-btn.collapsed {
  background: rgba(255, 255, 255, 0.9);
  backdrop-filter: blur(4px);
  color: #059669;
  border-color: #a7f3d0;
  border-radius: 20px;
}

.collapse-handle-boundary:hover .collapse-handle-btn.collapsed {
  background: #059669;
  color: #fff;
  border-color: #059669;
  box-shadow: 0 4px 16px rgba(5, 150, 105, 0.2);
  transform: scale(1.1);
}
</style>
