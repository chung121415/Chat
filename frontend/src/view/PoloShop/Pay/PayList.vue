<template>
  <div class="checkout-page-container">
    <div class="container">
      <h1 class="page-title">THANH TOÁN ĐƠN HÀNG</h1>

      <div v-if="cartStore.items.length === 0" class="empty-cart-checkout">
        <i class="fas fa-shopping-cart"></i>
        <p>Giỏ hàng của bạn đang trống.</p>
        <router-link :to="{ name: 'ProductUser' }" class="shop-now-btn">QUAY LẠI CỬA HÀNG</router-link>
      </div>

      <div v-else class="checkout-layout">
        <div class="customer-info">
          <section class="info-section">
            <h2 class="section-subtitle"><i class="fas fa-user-circle"></i> Thông tin nhận hàng</h2>
            <div class="form-group">
              <input type="text" v-model="customerInfo.name" placeholder="Họ và tên người nhận" class="form-input">
            </div>
            <div class="form-group half">
              <input type="email" v-model="customerInfo.email" placeholder="Email liên hệ" class="form-input">
              <input type="tel" v-model="customerInfo.phone" placeholder="Số điện thoại" class="form-input">
            </div>

            <div class="form-group address-selection">
              <div class="address-grid">
                <div class="combobox-group">
                  <input list="province-list" v-model="provinceInput" @input="handleProvinceInput" placeholder="Chọn Tỉnh/Thành" class="form-input">
                  <datalist id="province-list">
                    <option v-for="p in provinces" :key="p.id" :value="p.name"></option>
                  </datalist>
                </div>
                <div class="combobox-group">
                  <input list="district-list" v-model="districtInput" @input="handleDistrictInput" :disabled="!selectedProvinceId" placeholder="Chọn Quận/Huyện" class="form-input">
                  <datalist id="district-list">
                    <option v-for="d in districts" :key="d.id" :value="d.name"></option>
                  </datalist>
                </div>
                <div class="combobox-group">
                  <input list="ward-list" v-model="wardInput" @input="handleWardInput" :disabled="!selectedDistrictId" placeholder="Chọn Xã/Phường" class="form-input">
                  <datalist id="ward-list">
                    <option v-for="w in wards" :key="w.id" :value="w.name"></option>
                  </datalist>
                </div>
              </div>
            </div>

            <div class="form-group">
              <input type="text" v-model="detailAddress" placeholder="Số nhà, tên đường cụ thể..." class="form-input">
            </div>

            <div class="form-group">
              <textarea v-model="customerInfo.notes" placeholder="Ghi chú thêm về đơn hàng (Ví dụ: Giao giờ hành chính)" class="form-textarea"></textarea>
            </div>
          </section>

          <section class="info-section">
            <h2 class="section-subtitle"><i class="fas fa-truck"></i> Đơn vị vận chuyển</h2>
            <div v-if="isShippingError" class="shipping-fallback-notice">
              Hệ thống tính phí đang bảo trì. Áp dụng phí đồng giá 30.000 ₫.
            </div>
            <div v-if="isLoadingShipping" class="loading-status">Đang tìm kiếm đơn vị vận chuyển tốt nhất...</div>
            <div v-if="shippingRates.length > 0" class="shipping-options-list">
              <label v-for="rate in shippingRates" :key="rate.id" class="shipping-option-item" :class="{ 'selected': selectedRate?.id === rate.id }">
                <input type="radio" name="shipping-carrier" :value="rate.id" :checked="selectedRate?.id === rate.id" @change="selectShippingCarrier(rate)">
                <img :src="rate.carrier_logo" class="carrier-logo-img" alt="Carrier">
                <div class="carrier-details">
                  <span class="carrier-name-text">{{ rate.carrier_name }}</span>
                  <span class="service-type-text">{{ rate.service_name }}</span>
                </div>
                <span class="carrier-price-text">{{ formatPrice(rate.total_fee || rate.amount || 30000) }}</span>
              </label>
            </div>
            <p v-else-if="selectedDistrictId && !isLoadingShipping" class="no-shipping-msg">Vui lòng chọn đủ địa chỉ để tính phí.</p>
          </section>

          <section class="info-section">
            <h2 class="section-subtitle"><i class="fas fa-credit-card"></i> Phương thức thanh toán</h2>
            <div class="payment-methods-grid">
              <label class="payment-method-card" :class="{ 'active': paymentMethod === 'cod' }">
                <input type="radio" v-model="paymentMethod" value="cod">
                <div class="method-content">
                  <i class="fas fa-hand-holding-usd"></i>
                  <span>Thanh toán COD</span>
                </div>
              </label>
              <label class="payment-method-card" :class="{ 'active': paymentMethod === 'vnpay' }">
                <input type="radio" v-model="paymentMethod" value="vnpay">
                <div class="method-content">
                  <img src="https://sandbox.vnpayment.vn/paymentv2/Images/brands/logo-vnpay.png" alt="VNPAY">
                  <span>Cổng VNPAY</span>
                </div>
              </label>
            </div>
            <div v-if="paymentMethod === 'vnpay'" class="vnpay-guidance">
              Bạn sẽ được chuyển hướng an toàn đến cổng VNPAY để hoàn tất thanh toán.
            </div>
          </section>
        </div>

        <div class="order-summary-sidebar">
          <h3>Danh sách sản phẩm ({{ cartStore.totalItems }})</h3>
          <div class="summary-items-table">
            <div class="summary-item-header">
              <span class="hdr-stt">STT</span>
              <span class="hdr-product">Sản phẩm</span>
              <span class="hdr-qty">SL</span>
              <span class="hdr-total">Thành tiền</span>
            </div>
            <div v-for="(item, index) in cartStore.items" :key="item.id" class="summary-item-row">
              <span class="cell-stt font-semibold">{{ index + 1 }}</span>
              <div class="cell-product">
                <img :src="item.image" :alt="item.productName || item.name" class="mini-product-img">
                <div class="mini-product-info">
                  <p class="mini-name">{{ item.productName || item.name }}</p>
                  <p class="mini-details">
                    <span>Màu: <strong>{{ item.color?.name || 'N/A' }}</strong></span>
                    <span class="mini-divider">|</span>
                    <span>Cỡ: <strong>{{ item.size?.name || 'N/A' }}</strong></span>
                  </p>
                </div>
              </div>
              <span class="cell-qty font-semibold">{{ item.quantity }}</span>
              <span class="cell-total font-bold text-red">{{ formatPrice(item.price * item.quantity) }}</span>
            </div>
          </div>

          <div class="voucher-box">
            
            <div class="voucher-row-layout">
              <div 
                class="voucher-selector-trigger" 
                @click="openVoucherModal" 
                :class="{ 'disabled-trigger': appliedVoucherCode !== '' }"
                style="flex: 1; margin-bottom: 0;"
              >
                <div class="trigger-left">
                  <i class="fas fa-tags tag-icon-glowing"></i>
                  <div class="trigger-text-wrapper">
                    <span class="trigger-main-text">Chọn mã giảm giá</span>
                    <span class="trigger-sub-text">
                      {{ appliedVoucherCode ? 'Đang áp dụng: ' + appliedVoucherCode : 'Xem danh sách voucher của bạn' }}
                    </span>
                  </div>
                </div>
                <div class="trigger-right">
                  <span v-if="eligibleVouchers.length > 0 && !appliedVoucherCode" class="voucher-count-badge">
                    {{ eligibleVouchers.length }} mã có sẵn
                  </span>
                  <i class="fas fa-chevron-right trigger-arrow" v-if="!appliedVoucherCode"></i>
                </div>
              </div>

              
              <button 
                v-if="appliedVoucherCode !== ''" 
                @click="removeVoucher" 
                class="voucher-remove-side-btn"
                title="Gỡ mã giảm giá"
              >
                <i class="fas fa-times"></i> Gỡ mã
              </button>
            </div>

            
            <div v-if="appliedVoucherCode === '' && eligibleVouchers.length > 0" class="auto-voucher-action">
              <button @click="applyBestVoucherManual" class="btn-best-voucher">
                <i class="fas fa-magic"></i> Chọn voucher tốt nhất cho bạn
              </button>
            </div>

            
            <p v-if="voucherMessage" class="voucher-msg-success">
              {{ voucherMessage }}
            </p>
          </div>

          <div class="bill-details">
            <div class="bill-row">
              <span>Tạm tính</span>
              <span>{{ formatPrice(cartStore.totalPrice) }}</span>
            </div>
            <div class="bill-row discount" v-if="discountAmount > 0">
              <span>
                Giảm giá
                <span v-if="appliedVoucher && isVoucherPercent(appliedVoucher)" class="discount-percent-label">
                  ({{ appliedVoucher.discountValue }}%)
                </span>
              </span>
              <span>-{{ formatPrice(discountAmount) }}</span>
            </div>
            <div class="bill-row">
              <span>Phí vận chuyển</span>
              <span>{{ formatPrice(shippingFee) }}</span>
            </div>
            <div class="bill-total">
              <span>Tổng cộng</span>
              <span class="total-val">{{ formatPrice(grandTotal) }}</span>
            </div>
          </div>

          <button @click="placeOrder" class="btn-checkout-final" :disabled="isPlacingOrder || (selectedDistrictId && !selectedRate)">
            {{ isPlacingOrder ? 'ĐANG XỬ LÝ...' : 'XÁC NHẬN ĐẶT HÀNG' }}
          </button>
        </div>
      </div>
    </div>

    <div v-if="showVoucherModal" class="voucher-modal-overlay" @click.self="showVoucherModal = false">
      <div class="voucher-modal-card">
        <div class="modal-head">
          <h3>Mã giảm giá đang có</h3>
          <button @click="showVoucherModal = false" class="close-btn">&times;</button>
        </div>
        <div class="voucher-scroll-area">
          
          <div class="voucher-section-title">VOUCHER KHẢ DỤNG</div>
          <div v-if="eligibleVouchers.length > 0" class="voucher-items-grid">
            <div 
              v-for="voucher in eligibleVouchers" 
              :key="voucher.id" 
              class="voucher-card-item" 
              @click="selectVoucher(voucher)"
            >
              <div class="card-left">
                <i class="fas fa-gift"></i>
              </div>
              <div class="card-right">
                <h4 class="v-code">{{ voucher.code }}</h4>
                <p class="v-desc">{{ getVoucherDescription(voucher) }}</p>
                <p class="v-expiry">HSD: {{ formatDate(voucher.endDate) }}</p>
              </div>
              <div class="card-select">Dùng ngay</div>
            </div>
          </div>
          <div v-else class="no-voucher">
            <p>Không có voucher khả dụng nào cho đơn hàng này.</p>
          </div>

          
          <div class="voucher-section-title mt-4">VOUCHER CHƯA ĐỦ ĐIỀU KIỆN</div>
          <div v-if="ineligibleVouchers.length > 0" class="voucher-items-grid ineligible">
            <div 
              v-for="voucher in ineligibleVouchers" 
              :key="voucher.id" 
              class="voucher-card-item disabled-voucher"
            >
              <div class="card-left gray-bg">
                <i class="fas fa-lock"></i>
              </div>
              <div class="card-right">
                <h4 class="v-code text-gray">{{ voucher.code }}</h4>
                <p class="v-desc">{{ getVoucherDescription(voucher) }}</p>
                <p class="v-requirement">Mua thêm: <strong class="text-red">{{ formatPrice(voucher.minOrderAmount - cartStore.totalPrice) }}</strong></p>
                <p class="v-expiry">HSD: {{ formatDate(voucher.endDate) }}</p>
              </div>
              <div class="card-select locked">Chưa đạt</div>
            </div>
          </div>
          <div v-else class="no-voucher">
            <p>Không có voucher bị khóa nào khác.</p>
          </div>
        </div>
      </div>
    </div>
    <AppModal ref="appModal" />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue';
import { useCartStore } from '@/stores/CartStore.js';
import { useUserAuthStore } from '@/stores/UserAuthStore.js';
import { useRouter } from 'vue-router';
import ShopService from '@/services/ShopService.js';
import VoucherService from '@/services/VoucherService.js';
import AppModal from '@/components/AppModal.vue';
import CustomerService from '@/services/CustomerService.js';
import { Client } from '@stomp/stompjs';
import SockJS from 'sockjs-client';

const cartStore = useCartStore();
const userAuthStore = useUserAuthStore();
const router = useRouter();
const appModal = ref(null);

const provinces = ref([]);
const districts = ref([]);
const wards = ref([]);
const provinceInput = ref("");
const districtInput = ref("");
const wardInput = ref("");
const detailAddress = ref("");
const selectedProvinceId = ref("");
const selectedDistrictId = ref("");
const selectedWardId = ref("");

const shippingRates = ref([]);
const selectedRate = ref(null);
const shippingFee = ref(0);
const isLoadingShipping = ref(false);
const isPlacingOrder = ref(false);
const isShippingError = ref(false);

const paymentMethod = ref('cod');
const voucherCode = ref('');
const appliedVoucherCode = ref('');
const discountAmount = ref(0);
const voucherMessage = ref('');
const vouchers = ref([]);
const showVoucherModal = ref(false);

const customerInfo = ref({ name: '', phone: '', email: '', address: '', notes: '' });
const isUserLoggedIn = computed(() => userAuthStore.isAuthenticated);
const grandTotal = computed(() => Math.max(0, cartStore.totalPrice + shippingFee.value - discountAmount.value));

const isVoucherPercent = (v) => {
  if (!v) return false;
  const type = String(v.discountType || '').toUpperCase();
  return type === 'PERCENT' || type === 'PERCENTAGE' || type === '%';
};

const appliedVoucher = computed(() => {
  if (!appliedVoucherCode.value) return null;
  return vouchers.value.find(v => v.code === appliedVoucherCode.value) || null;
});

const normalizeName = (name) => {
  if (!name) return "";
  return name.toLowerCase()
    .replace(/^(tỉnh|thành phố|tp\.|tp|quận|huyện|thị xã|thị trấn|phường|xã)\s+/gi, '')
    .trim();
};

const loadUserDefaultAddress = async (accountId) => {
  try {
    const response = await CustomerService.getCustomerAddressDetail(accountId);
    const addressDataApi = response.data;
    if (addressDataApi) {
      detailAddress.value = addressDataApi.detailAddress || "";
      if (addressDataApi.provinceName) {
        if (provinces.value.length === 0) {
          await fetchProvinces();
        }
        const normProvinceDb = normalizeName(addressDataApi.provinceName);
        const province = provinces.value.find(p => normalizeName(p.name) === normProvinceDb);
        if (province) {
          selectedProvinceId.value = province.id;
          provinceInput.value = province.name;
          const distResponse = await ShopService.getGoshipDistricts(province.id);
          districts.value = distResponse.data.data || [];
          if (addressDataApi.districtName) {
            const normDistrictDb = normalizeName(addressDataApi.districtName);
            const district = districts.value.find(d => normalizeName(d.name) === normDistrictDb);
            if (district) {
              selectedDistrictId.value = district.id;
              districtInput.value = district.name;
              const wardResponse = await ShopService.getGoshipWards(district.id);
              wards.value = wardResponse.data.data || [];
              if (addressDataApi.wardName) {
                const normWardDb = normalizeName(addressDataApi.wardName);
                const ward = wards.value.find(w => normalizeName(w.name) === normWardDb);
                if (ward) {
                  selectedWardId.value = ward.id;
                  wardInput.value = ward.name;
                }
              }
              calculateShippingRates();
            }
          }
        }
      }
    }
  } catch (error) {
    console.error("Lỗi khi tải địa chỉ mặc định của người dùng:", error);
  }
};

const fetchProvinces = async () => {
  try {
    const response = await ShopService.getGoshipProvinces();
    provinces.value = response.data.data;
  } catch (error) {
    console.error(error);
  }
};

const handleProvinceInput = async () => {
  const province = provinces.value.find(p => p.name === provinceInput.value);
  if (province) {
    selectedProvinceId.value = province.id;
    districts.value = [];
    districtInput.value = "";
    selectedDistrictId.value = "";
    wards.value = [];
    wardInput.value = "";
    selectedWardId.value = "";
    shippingRates.value = [];
    shippingFee.value = 0;
    try {
      const response = await ShopService.getGoshipDistricts(province.id);
      districts.value = response.data.data;
    } catch (error) {
      console.error(error);
    }
  }
};

const handleDistrictInput = async () => {
  const district = districts.value.find(d => d.name === districtInput.value);
  if (district) {
    selectedDistrictId.value = district.id;
    wards.value = [];
    wardInput.value = "";
    selectedWardId.value = "";
    try {
      const response = await ShopService.getGoshipWards(district.id);
      wards.value = response.data.data;
      calculateShippingRates();
    } catch (error) {
      console.error(error);
    }
  }
};

const handleWardInput = () => {
  const ward = wards.value.find(w => w.name === wardInput.value);
  if (ward) {
    selectedWardId.value = ward.id;
  }
};

const calculateShippingRates = async () => {
  if (!selectedProvinceId.value || !selectedDistrictId.value) return;
  isLoadingShipping.value = true;
  isShippingError.value = false;

  
  if (cartStore.totalPrice >= 1000000) {
    const freeRate = {
      id: 'free-carrier',
      carrier_name: 'Miễn phí vận chuyển',
      service_name: 'Ưu đãi đơn hàng từ 1.000.000 ₫',
      carrier_logo: 'https://cdn-icons-png.flaticon.com/512/709/709790.png',
      total_fee: 0
    };
    shippingRates.value = [freeRate];
    selectShippingCarrier(freeRate);
    isLoadingShipping.value = false;
    return;
  }

  
  if (cartStore.totalPrice >= 500000) {
    const promoRate = {
      id: 'promo-carrier',
      carrier_name: 'Đồng giá vận chuyển',
      service_name: 'Ưu đãi đơn hàng từ 500.000 ₫',
      carrier_logo: 'https://cdn-icons-png.flaticon.com/512/709/709790.png',
      total_fee: 15000
    };
    shippingRates.value = [promoRate];
    selectShippingCarrier(promoRate);
    isLoadingShipping.value = false;
    return;
  }

  
  const totalWeight = cartStore.items.reduce((sum, item) => sum + (item.quantity * 300), 0);
  const shippingData = {
    shipment: {
      address_from: { city: "100000", district: "100100" },
      address_to: { city: selectedProvinceId.value, district: selectedDistrictId.value },
      parcel: {
        cod: paymentMethod.value === 'cod' ? cartStore.totalPrice : 0,
        weight: Math.max(500, totalWeight),
        width: 10,
        height: 10,
        length: 10
      }
    }
  };
  try {
    const response = await ShopService.calculateShippingFee(shippingData);
    if (response.data && response.data.code === 200 && response.data.data.length > 0) {
      shippingRates.value = response.data.data;
      selectShippingCarrier(shippingRates.value[0]);
    } else {
      handleShippingFallback();
    }
  } catch (error) {
    handleShippingFallback();
  } finally {
    isLoadingShipping.value = false;
  }
};

const handleShippingFallback = () => {
  isShippingError.value = true;
  const fallbackRate = {
    id: 'fallback-carrier',
    carrier_name: 'Vận chuyển tiêu chuẩn',
    service_name: 'Giao hàng đồng giá',
    carrier_logo: 'https://cdn-icons-png.flaticon.com/512/709/709790.png',
    total_fee: 30000
  };
  shippingRates.value = [fallbackRate];
  selectShippingCarrier(fallbackRate);
};

const selectShippingCarrier = (rate) => {
  selectedRate.value = rate;
  shippingFee.value = Number(rate.total_fee || rate.amount || rate.total || 0);
};

const applyVoucher = async () => {
  if (!voucherCode.value) return;
  try {
    const customerId = userAuthStore.user?.customerId || null;
    const response = await ShopService.applyVoucher({ 
      code: voucherCode.value, 
      cartTotal: cartStore.totalPrice,
      customerId: customerId
    });
    discountAmount.value = response.data.discountAmount;
    appliedVoucherCode.value = voucherCode.value;
    
    const v = vouchers.value.find(item => item.code === voucherCode.value) || response.data;
    const percentText = isVoucherPercent(v) ? ` (${v.discountValue}%)` : '';
    voucherMessage.value = `Áp dụng mã thành công! Giảm${percentText} ${formatPrice(response.data.discountAmount)}`;
  } catch (error) {
    discountAmount.value = 0;
    voucherMessage.value = error.response?.data?.message || 'Mã không hợp lệ hoặc đã hết hạn.';
  }
};

const removeVoucher = () => {
  voucherCode.value = '';
  appliedVoucherCode.value = '';
  discountAmount.value = 0;
  voucherMessage.value = '';
};

const placeOrder = async () => {
  if (!customerInfo.value.name || !customerInfo.value.phone || !selectedDistrictId.value || !detailAddress.value) {
    return appModal.value.show({
      message: 'Vui lòng cung cấp đầy đủ địa chỉ giao hàng.',
      showCancelButton: false
    });
  }
  isPlacingOrder.value = true;
  customerInfo.value.address = `${detailAddress.value}, ${wardInput.value}, ${districtInput.value}, ${provinceInput.value}`;
  const orderData = {
    customerId: userAuthStore.user?.customerId || null,
    customer: customerInfo.value,
    items: cartStore.items.map(item => ({ variantId: item.variantId, quantity: item.quantity, price: item.price })),
    paymentMethod: paymentMethod.value,
    shippingFee: shippingFee.value,
    subtotal: cartStore.totalPrice,
    discount: discountAmount.value,
    total: grandTotal.value,
    voucherCode: appliedVoucherCode.value
  };
  try {
    const response = await ShopService.placeOrder(orderData);
    const orderId = response.data.billCode || response.data.id;
    if (paymentMethod.value === 'vnpay') {
      const vnpayResponse = await ShopService.createVnpayPayment({ amount: Math.round(grandTotal.value), orderId: orderId });
      if (vnpayResponse.data?.url) {
        window.location.href = vnpayResponse.data.url;
      }
    } else {
      await appModal.value.show({
        title: 'Thành công',
        message: 'Bạn đã đặt hàng thành công! Chúng tôi sẽ sớm liên hệ.',
        showCancelButton: false
      });
      cartStore.clearCart();
      router.push({ name: 'HomePage' });
    }
  } catch (error) {
    console.error("Order placement error:", error);
    const serverMsg = error.response?.data?.message || error.response?.data || error.message || '';
    const isCodLimit = serverMsg.includes("COD") || serverMsg.includes("giới hạn") || serverMsg.includes("3 đơn hàng");

    if (isCodLimit) {
      await appModal.value.show({
        title: 'Lưu ý đặt hàng',
        message: 'Tài khoản của bạn đã đạt giới hạn tối đa 3 đơn hàng COD chưa hoàn thành. Vui lòng thanh toán trực tuyến hoặc chờ đơn hàng cũ hoàn tất để tiếp tục.',
        confirmText: 'Chuyển sang thanh toán VNPAY',
        showCancelButton: false,
        type: 'warning'
      });
      
      
      paymentMethod.value = 'vnpay';
      
      setTimeout(() => {
        placeOrder();
      }, 300);
    } else {
      const errMsg = serverMsg || 'Rất tiếc, đã có lỗi xảy ra khi tạo đơn hàng.';
      appModal.value.show({
        title: 'Lưu ý đặt hàng',
        message: errMsg,
        confirmText: 'Xác nhận',
        showCancelButton: false,
        type: 'error'
      });
    }
  } finally {
    isPlacingOrder.value = false;
  }
};

const fetchVouchers = async () => {
  try {
    const customerId = userAuthStore.user?.customerId || null;
    let data;
    if (customerId) {
      data = await VoucherService.getAvailableVouchers(customerId);
    } else {
      data = await VoucherService.getAllVouchers();
    }
    if (Array.isArray(data)) {
      const now = new Date(); now.setHours(0, 0, 0, 0);
      vouchers.value = data.filter(v => {
        if (v.status !== 1) return false;
        const start = v.startDate ? new Date(v.startDate) : null;
        if (start) start.setHours(0, 0, 0, 0);
        const end = v.endDate ? new Date(v.endDate) : null;
        if (end) end.setHours(0, 0, 0, 0);
        if (start && now < start) return false;
        if (end && now > end) return false;
        if (v.quantity !== null && v.usageCount >= v.quantity) return false;
        return true;
      });
    }
  } catch (error) {
    console.error("Lỗi tải danh sách voucher:", error);
  }
};

const eligibleVouchers = computed(() => vouchers.value.filter(v => cartStore.totalPrice >= v.minOrderAmount));
const ineligibleVouchers = computed(() => vouchers.value.filter(v => cartStore.totalPrice < v.minOrderAmount));

const calculateDiscountForVoucher = (v) => {
  let amount = 0;
  const subtotal = cartStore.totalPrice;
  if (isVoucherPercent(v)) {
    amount = (subtotal * Number(v.discountValue)) / 100;
    if (v.maxDiscountAmount && amount > Number(v.maxDiscountAmount)) {
      amount = Number(v.maxDiscountAmount);
    }
  } else {
    amount = Number(v.discountValue);
  }
  return Math.min(amount, subtotal);
};

const autoApplyBestVoucher = () => {
  if (appliedVoucherCode.value || discountAmount.value > 0) return;
  if (eligibleVouchers.value.length === 0) return;

  let bestVoucher = null;
  let maxDiscount = 0;

  eligibleVouchers.value.forEach(v => {
    const discount = calculateDiscountForVoucher(v);
    if (discount > maxDiscount) {
      maxDiscount = discount;
      bestVoucher = v;
    }
  });

  if (bestVoucher && maxDiscount > 0) {
    voucherCode.value = bestVoucher.code;
    appliedVoucherCode.value = bestVoucher.code;
    discountAmount.value = maxDiscount;
    const percentText = isVoucherPercent(bestVoucher) ? ` (${bestVoucher.discountValue}%)` : '';
    voucherMessage.value = `Tự động áp dụng voucher tốt nhất: Giảm${percentText} ${formatPrice(maxDiscount)} (Mã: ${bestVoucher.code})`;
  }
};

const applyBestVoucherManual = () => {
  if (appliedVoucherCode.value || discountAmount.value > 0) return;
  if (eligibleVouchers.value.length === 0) {
    voucherMessage.value = 'Không có voucher khả dụng nào cho đơn hàng này.';
    return;
  }

  let bestVoucher = null;
  let maxDiscount = 0;

  eligibleVouchers.value.forEach(v => {
    const discount = calculateDiscountForVoucher(v);
    if (discount > maxDiscount) {
      maxDiscount = discount;
      bestVoucher = v;
    }
  });

  if (bestVoucher && maxDiscount > 0) {
    voucherCode.value = bestVoucher.code;
    appliedVoucherCode.value = bestVoucher.code;
    discountAmount.value = maxDiscount;
    const percentText = isVoucherPercent(bestVoucher) ? ` (${bestVoucher.discountValue}%)` : '';
    voucherMessage.value = `Đã áp dụng voucher tốt nhất thành công! Giảm${percentText} ${formatPrice(maxDiscount)} (Mã: ${bestVoucher.code})`;
  }
};

const selectVoucher = (voucher) => {
  voucherCode.value = voucher.code;
  applyVoucher();
  showVoucherModal.value = false;
};

const formatPrice = (value) => {
  const price = Number(value);
  if (isNaN(price)) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(price);
};

const formatDate = (dateString) => {
  if (!dateString) return "";
  const date = new Date(dateString);
  if (isNaN(date)) return dateString;
  const d = date.getDate().toString().padStart(2, '0');
  const m = (date.getMonth() + 1).toString().padStart(2, '0');
  const y = date.getFullYear();
  return `${d}/${m}/${y}`;
};

const getVoucherDescription = (v) => {
  const val = Number(v.discountValue);
  const isPercent = isVoucherPercent(v);
  return isPercent ? `Giảm giá ${val}%` : `Giảm giá ${formatPrice(val)}`;
};

const openVoucherModal = () => { showVoucherModal.value = true; };

const stompClient = ref(null);

const connectWebSocket = () => {
  const client = new Client();
  client.webSocketFactory = () => {
    return new SockJS('http://localhost:8080/ws-connect');
  };

  client.onConnect = (frame) => {
    client.subscribe('/topic/vouchers', async (message) => {
      await fetchVouchers();
      
      if (appliedVoucherCode.value) {
        const v = vouchers.value.find(item => item.code === appliedVoucherCode.value);
        if (!v || v.status !== 1) {
          removeVoucher();
        } else {
          
          applyVoucher();
        }
      }
    });
  };

  client.onStompError = (frame) => {
    console.error('STOMP Broker error in PayList.vue:', frame);
  };

  stompClient.value = client;
  client.activate();
};

onMounted(async () => {
  
  connectWebSocket();

  
  try {
    await fetchProvinces();
  } catch (e) {
    console.error("Lỗi khi tải danh sách tỉnh thành:", e);
  }

  
  if (isUserLoggedIn.value) {
    const accountId = userAuthStore.user?.account?.id || userAuthStore.user?.id;
    if (accountId) {
      try {
        const profileResponse = await CustomerService.getProfileByAccountId(accountId);
        const profileData = profileResponse.data;
        if (profileData) {
          customerInfo.value.name = profileData.name || userAuthStore.user.fullName || "";
          customerInfo.value.email = profileData.email || userAuthStore.user.email || "";
          customerInfo.value.phone = profileData.phone || userAuthStore.user.phone || "";
          
          
          if (userAuthStore.user) {
            userAuthStore.user.customerId = profileData.id;
          }
        }
      } catch (e) {
        console.error("Lỗi khi tải thông tin cá nhân:", e);
        customerInfo.value.name = userAuthStore.user?.fullName || "";
        customerInfo.value.email = userAuthStore.user?.email || "";
        customerInfo.value.phone = userAuthStore.user?.phone || "";
      }
      
      try {
        await loadUserDefaultAddress(accountId);
      } catch (e) {
        console.error("Lỗi khi tải địa chỉ mặc định:", e);
      }
    }
  }

  
  try {
    await fetchVouchers();
  } catch (e) {
    console.error("Lỗi khi tải danh sách voucher:", e);
  }
});

onUnmounted(() => {
  if (stompClient.value) {
    stompClient.value.deactivate();
  }
});
</script>

<style scoped>
.checkout-page-container { background-color: #f8f9fa; padding: 50px 0; min-height: 100vh; font-family: 'Inter', sans-serif; }
.container { width: 95%; max-width: 1300px; margin: auto; }
.page-title { text-align: left; margin-bottom: 30px; font-weight: 800; color: #2d3436; font-size: 2rem; }

.checkout-layout { display: grid; grid-template-columns: 1.6fr 1fr; gap: 40px; align-items: start; }
@media (max-width: 1024px) { .checkout-layout { grid-template-columns: 1fr; } }


.customer-info { display: flex; flex-direction: column; gap: 25px; }
.info-section { background: #fff; padding: 30px; border-radius: 12px; box-shadow: 0 4px 15px rgba(0,0,0,0.05); }
.section-subtitle { font-size: 1.25rem; font-weight: 700; margin-bottom: 20px; display: flex; align-items: center; gap: 10px; color: #2d3436; border-bottom: 2px solid #f1f1f1; padding-bottom: 10px; }
.section-subtitle i { color: #3498db; }

.form-group { margin-bottom: 20px; }
.form-group.half { display: grid; grid-template-columns: 1fr 1fr; gap: 20px; }
.form-input, .form-textarea { width: 100%; padding: 14px; border: 1.5px solid #e0e0e0; border-radius: 8px; font-size: 0.95rem; transition: 0.3s; }
.form-input:focus { border-color: #3498db; outline: none; box-shadow: 0 0 0 4px rgba(52, 152, 219, 0.1); }
.address-grid { display: grid; grid-template-columns: 1fr 1fr 1fr; gap: 15px; }


.shipping-options-list { display: flex; flex-direction: column; gap: 12px; }
.shipping-option-item { display: flex; align-items: center; padding: 18px; border: 2px solid #f1f1f1; border-radius: 10px; cursor: pointer; transition: 0.2s; }
.shipping-option-item:hover { border-color: #3498db; }
.shipping-option-item.selected { border-color: #3498db; background: #ebf5fb; }
.carrier-logo-img { width: 50px; height: auto; margin-right: 20px; }
.carrier-details { flex: 1; }
.carrier-name-text { font-weight: 700; display: block; }
.service-type-text { font-size: 0.85rem; color: #7f8c8d; }
.carrier-price-text { font-weight: 800; color: #2c3e50; }


.payment-methods-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 15px; }
.payment-method-card { border: 2px solid #f1f1f1; border-radius: 10px; padding: 20px; cursor: pointer; text-align: center; transition: 0.2s; position: relative; }
.payment-method-card.active { border-color: #3498db; background: #ebf5fb; }
.payment-method-card input { position: absolute; opacity: 0; }
.method-content { display: flex; flex-direction: column; align-items: center; gap: 10px; }
.method-content i { font-size: 1.5rem; color: #27ae60; }
.method-content img { height: 25px; }


.order-summary-sidebar { background: #fff; padding: 30px; border-radius: 12px; box-shadow: 0 10px 30px rgba(0,0,0,0.08); position: sticky; top: 20px; }
.summary-items-table { max-height: 400px; overflow-y: auto; margin-bottom: 25px; padding-right: 5px; }
.summary-item-header { display: grid; grid-template-columns: 40px 1fr 50px 90px; gap: 10px; padding-bottom: 12px; border-bottom: 2px solid #f1f1f1; font-weight: 700; font-size: 0.8rem; color: #7f8c8d; text-transform: uppercase; margin-bottom: 12px; }
.hdr-stt, .cell-stt { display: flex; justify-content: center; align-items: center; text-align: center; }
.hdr-product { display: flex; justify-content: flex-start; align-items: center; }
.hdr-qty, .cell-qty { display: flex; justify-content: center; align-items: center; text-align: center; }
.hdr-total, .cell-total { display: flex; justify-content: flex-end; align-items: center; text-align: right; }
.summary-item-row { display: grid; grid-template-columns: 40px 1fr 50px 90px; gap: 10px; align-items: center; padding: 12px 0; border-bottom: 1px solid #f9f9f9; }
.summary-item-row:last-child { border-bottom: none; }
.cell-stt { font-size: 0.85rem; color: #7f8c8d; }
.cell-product { display: flex; align-items: center; gap: 10px; justify-content: flex-start; }
.mini-product-img { width: 45px; height: 56px; object-fit: cover; border-radius: 6px; border: 1px solid #eee; flex-shrink: 0; }
.mini-product-info { flex: 1; min-width: 0; text-align: left; }
.mini-name { font-weight: 600; font-size: 0.85rem; color: #2d3436; margin: 0 0 2px 0; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }
.mini-details { font-size: 0.75rem; color: #95a5a6; margin: 0; text-align: left; }
.mini-details strong { color: #555; }
.mini-divider { margin: 0 6px; color: #ddd; }
.cell-qty { font-size: 0.9rem; color: #2d3436; }
.cell-total { font-size: 0.9rem; color: #2d3436; }


.voucher-box { margin-bottom: 25px; }


.voucher-selector-trigger {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: #f8fafc;
  border: 1.5px dashed #3498db;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  margin-bottom: 15px;
  box-shadow: 0 2px 6px rgba(52, 152, 219, 0.04);
}

.voucher-selector-trigger:hover:not(.disabled-trigger) {
  border-color: #2980b9;
  background: #ebf5fb;
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(52, 152, 219, 0.1);
}

.voucher-selector-trigger.disabled-trigger {
  opacity: 0.7;
  cursor: not-allowed;
  border-color: #cbd5e1;
  background: #f1f5f9;
}

.trigger-left {
  display: flex;
  align-items: center;
  gap: 12px;
}

.tag-icon-glowing {
  font-size: 1.4rem;
  color: #3498db;
  animation: pulse-glow 2s infinite;
}

@keyframes pulse-glow {
  0% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.1);
    opacity: 0.8;
  }
  100% {
    transform: scale(1);
    opacity: 1;
  }
}

.trigger-text-wrapper {
  display: flex;
  flex-direction: column;
  text-align: left;
}

.trigger-main-text {
  font-weight: 700;
  font-size: 0.95rem;
  color: #2c3e50;
}

.trigger-sub-text {
  font-size: 0.8rem;
  color: #7f8c8d;
  margin-top: 2px;
}

.trigger-right {
  display: flex;
  align-items: center;
  gap: 8px;
}

.voucher-count-badge {
  background: #e74c3c;
  color: #fff;
  font-size: 0.75rem;
  font-weight: 700;
  padding: 4px 10px;
  border-radius: 20px;
  box-shadow: 0 2px 5px rgba(231, 76, 60, 0.2);
}

.trigger-arrow {
  font-size: 0.9rem;
  color: #95a5a6;
  transition: transform 0.2s;
}

.voucher-selector-trigger:hover:not(.disabled-trigger) .trigger-arrow {
  color: #3498db;
  transform: translateX(3px);
}


.voucher-row-layout {
  display: flex;
  gap: 12px;
  align-items: stretch;
  width: 100%;
}

.voucher-remove-side-btn {
  background: #fdf2f2;
  border: 1.5px solid #f8b4b4;
  color: #e74c3c;
  padding: 0 16px;
  border-radius: 12px;
  font-weight: 700;
  font-size: 0.9rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 6px;
  transition: all 0.2s ease;
  white-space: nowrap;
}

.voucher-remove-side-btn:hover {
  background: #e74c3c;
  border-color: #e74c3c;
  color: #fff;
  box-shadow: 0 4px 10px rgba(231, 76, 60, 0.15);
}


.auto-voucher-action {
  margin-top: 12px;
}

.btn-best-voucher {
  width: 100%;
  padding: 12px;
  background: #ebf5fb;
  border: 1.5px solid #3498db;
  color: #3498db;
  font-weight: 700;
  font-size: 0.88rem;
  border-radius: 8px;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: all 0.25s ease;
}

.btn-best-voucher:hover {
  background: #3498db;
  color: #fff;
  box-shadow: 0 4px 10px rgba(52, 152, 219, 0.2);
}

.btn-best-voucher i {
  font-size: 0.95rem;
}

.voucher-msg-success { color: #27ae60; font-size: 0.85rem; margin-top: 8px; font-weight: 600; background: #eafaf1; padding: 8px 12px; border-radius: 6px; border-left: 3px solid #27ae60; text-align: left; }


.bill-details { border-top: 2px dashed #f1f1f1; padding-top: 20px; margin-bottom: 25px; }
.bill-row { display: flex; justify-content: space-between; margin-bottom: 12px; color: #7f8c8d; font-size: 0.95rem; }
.bill-row.discount { color: #27ae60; font-weight: 600; }
.bill-total { display: flex; justify-content: space-between; margin-top: 15px; border-top: 1px solid #eee; padding-top: 15px; }
.bill-total span:first-child { font-size: 1.1rem; font-weight: 700; color: #2d3436; }
.total-val { font-size: 1.5rem; font-weight: 900; color: #e74c3c; }

.btn-checkout-final { width: 100%; padding: 18px; background: #3498db; color: #fff; border: none; border-radius: 8px; font-weight: 800; font-size: 1.1rem; cursor: pointer; transition: 0.3s; letter-spacing: 0.5px; }
.btn-checkout-final:hover { background: #2980b9; transform: translateY(-2px); box-shadow: 0 5px 15px rgba(52, 152, 219, 0.3); }


.voucher-modal-overlay { position: fixed; inset: 0; background: rgba(0,0,0,0.6); backdrop-filter: blur(5px); display: flex; align-items: center; justify-content: center; z-index: 9999; }
.voucher-modal-card { background: #fff; width: 520px; border-radius: 16px; overflow: hidden; box-shadow: 0 25px 50px rgba(0,0,0,0.2); max-height: 90vh; display: flex; flex-direction: column; }
.modal-head { display: flex; justify-content: space-between; padding: 20px; background: #f8f9fa; border-bottom: 1px solid #eee; }
.modal-head h3 { margin: 0; font-weight: 800; color: #2d3436; font-size: 1.2rem; }
.close-btn { background: transparent; border: none; font-size: 1.8rem; cursor: pointer; color: #95a5a6; }
.voucher-scroll-area { overflow-y: auto; padding: 20px; flex: 1; text-align: left; }
.voucher-section-title { font-size: 0.75rem; font-weight: 800; color: #7f8c8d; letter-spacing: 1px; margin-bottom: 12px; border-left: 3px solid #3498db; padding-left: 8px; text-align: left; }
.voucher-section-title.mt-4 { margin-top: 24px; border-left-color: #95a5a6; }
.voucher-items-grid { display: flex; flex-direction: column; gap: 12px; width: 100%; }
.voucher-card-item { display: flex; align-items: center; border: 1px solid #eee; border-radius: 12px; cursor: pointer; transition: all 0.25s ease; overflow: hidden; background: #fff; width: 100%; box-sizing: border-box; }
.voucher-card-item:hover { border-color: #3498db; transform: translateY(-2px); box-shadow: 0 4px 12px rgba(52,152,219,0.1); }
.card-left { background: #3498db; color: #fff; width: 70px; height: 90px; display: flex; align-items: center; justify-content: center; font-size: 1.5rem; flex-shrink: 0; }
.card-right { flex: 1; padding: 12px 15px; min-width: 0; text-align: left; }
.v-code { margin: 0 0 4px 0; font-size: 1rem; font-weight: 800; color: #2d3436; font-family: monospace; letter-spacing: 0.5px; }
.v-desc { margin: 0 0 4px 0; font-size: 0.85rem; color: #555; font-weight: 500; }
.v-expiry { margin: 0; font-size: 0.75rem; color: #95a5a6; }
.v-requirement { margin: 0 0 4px 0; font-size: 0.78rem; color: #7f8c8d; }
.card-select { width: 50px; height: 90px; writing-mode: vertical-lr; background: #f8f9fa; display: flex; align-items: center; justify-content: center; font-size: 0.75rem; font-weight: bold; color: #3498db; border-left: 1px dashed #eee; text-transform: uppercase; flex-shrink: 0; letter-spacing: 1px; }


.disabled-voucher { opacity: 0.7; cursor: not-allowed; border-color: #e0e0e0; background: #fafafa; }
.disabled-voucher:hover { transform: none; box-shadow: none; border-color: #e0e0e0; }
.gray-bg { background: #95a5a6; }
.locked { color: #95a5a6; background: #f0f0f0; }

.empty-cart-checkout { text-align: center; padding: 100px 0; background: #fff; border-radius: 12px; }
.empty-cart-checkout i { font-size: 4rem; color: #dfe6e9; margin-bottom: 20px; }
</style>
