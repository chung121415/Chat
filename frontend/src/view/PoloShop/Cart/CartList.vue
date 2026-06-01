<template>
  <div class="cart-page-container">
    <div class="container">
      <h1 class="page-title">GIỎ HÀNG CỦA BẠN</h1>

      <div v-if="cartStore.items.length === 0" class="empty-cart-full">
        <i class="fas fa-shopping-bag empty-icon"></i>
        <p>Giỏ hàng của bạn đang trống.</p>
        <router-link :to="{ name: 'ProductUser' }" class="shop-now-btn">
          TIẾP TỤC MUA SẮM
        </router-link>
      </div>

      <div v-else class="cart-layout">
        <div class="cart-table-wrapper">
          <table class="cart-table">
            <thead>
              <tr>
                <th class="col-stt">STT</th>
                <th class="col-image">Hình ảnh</th>
                <th class="col-name">Tên sản phẩm</th>
                <th class="col-sku">Mã sản phẩm</th>
                <th class="col-color">Màu sắc</th>
                <th class="col-material">Chất liệu</th>
                <th class="col-size">Kích cỡ</th>
                <th class="col-price">Giá</th>
                <th class="col-quantity">Số lượng</th>
                <th class="col-total">Tổng</th>
                <th class="col-remove">Xóa</th>
              </tr>
            </thead>
            <tbody>
              <tr v-for="(item, index) in cartStore.items" :key="item.id" class="cart-item-row">
                <td class="col-stt text-center font-medium">{{ index + 1 }}</td>
                <td class="col-image">
                  <img :src="item.image" :alt="item.productName || item.name" class="item-image" />
                </td>
                <td class="col-name text-left font-medium">
                  {{ item.productName || item.name }}
                </td>
                <td class="col-sku text-center text-gray font-mono">{{ cleanSku(item.sku) }}</td>
                <td class="col-color text-center">{{ item.color?.name || 'N/A' }}</td>
                <td class="col-material text-center">{{ item.materialName || 'N/A' }}</td>
                <td class="col-size text-center font-semibold">{{ item.size?.name || 'N/A' }}</td>
                <td class="col-price text-center font-medium">{{ formatPrice(item.price) }}</td>
                <td class="col-quantity">
                  <div class="quantity-input-wrapper">
                    <div class="quantity-input">
                      <button @click="changeQuantity(item.id, -1)" :disabled="item.quantity <= 1">-</button>
                      <input 
                        type="number" 
                        :value="item.quantity" 
                        min="1" 
                        @input="onQuantityInput(item.id, $event)"
                        @blur="onQuantityBlur(item.id, $event)"
                      />
                      <button @click="changeQuantity(item.id, 1)">+</button>
                    </div>
                  </div>
                </td>
                <td class="col-total text-center font-bold text-red">{{ formatPrice(item.price * item.quantity) }}</td>
                <td class="col-remove text-center">
                  <button class="item-remove" @click="removeItem(item.id)">
                    <i class="fas fa-trash-alt"></i>
                  </button>
                </td>
              </tr>
            </tbody>
          </table>
        </div>

        <div class="cart-summary">
          <h3>Tổng cộng giỏ hàng</h3>
          <div class="summary-row">
            <span>Tạm tính</span>
            <span class="price-value">{{ formatPrice(cartStore.totalPrice) }}</span>
          </div>
          <div class="summary-row">
            <span>Vận chuyển</span>

          </div>
          <div class="summary-total">
            <span>Tổng tiền</span>
            <span class="total-price-value">{{ formatPrice(cartStore.totalPrice) }}</span>
          </div>
          <router-link :to="{ name: 'PayList' }" class="checkout-btn">
            TIẾN HÀNH THANH TOÁN
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { inject } from 'vue';
import { useCartStore } from '@/stores/CartStore.js';

const cartStore = useCartStore();
const alertRef = inject('alertRef', null);

const showAlert = (message, type = 'warning') => {
  if (alertRef && alertRef.value) {
    if (type === 'error') {
      alertRef.value.error(message);
    } else if (type === 'success') {
      alertRef.value.success(message);
    } else {
      alertRef.value.warning(message);
    }
  } else {
    console.warn('alertRef not found, using window.alert');
    window.alert(message);
  }
};

const formatPrice = (value) => {
  if (value === null || typeof value === 'undefined' || isNaN(value)) return '0₫';
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
  }).format(value);
};

const changeQuantity = (itemId, delta) => {
  const item = cartStore.items.find(i => i.id === itemId);
  if (item) {
    const newQuantity = item.quantity + delta;
    const maxQty = Math.min(item.maxQuantity || 99, 10);
    if (newQuantity >= 1 && newQuantity <= maxQty) {
      cartStore.updateQuantity(itemId, newQuantity);
    } else if (newQuantity > maxQty) {
      showAlert(`Số lượng tối đa cho mỗi sản phẩm là ${maxQty}.`, 'warning');
    }
  }
};

const onQuantityInput = (itemId, event) => {
  const rawValue = event.target.value.replace(/[^0-9]/g, '');
  if (!rawValue) return;
  const newQty = parseInt(rawValue, 10);
  const item = cartStore.items.find(i => i.id === itemId);
  if (item) {
    const maxQty = Math.min(item.maxQuantity || 99, 10);
    if (newQty > maxQty) {
      showAlert(`Số lượng tối đa cho sản phẩm này là ${maxQty}.`, 'warning');
    }
    const validatedQty = Math.min(Math.max(1, newQty), maxQty);
    cartStore.updateQuantity(itemId, validatedQty);
    event.target.value = validatedQty;
  }
};

const onQuantityBlur = (itemId, event) => {
  const rawValue = event.target.value;
  const item = cartStore.items.find(i => i.id === itemId);
  if (item) {
    if (!rawValue || parseInt(rawValue, 10) < 1) {
      cartStore.updateQuantity(itemId, 1);
      event.target.value = 1;
    } else {
      const newQty = parseInt(rawValue, 10);
      const maxQty = Math.min(item.maxQuantity || 99, 10);
      if (newQty > maxQty) {
        showAlert(`Số lượng tối đa cho sản phẩm này là ${maxQty}.`, 'warning');
      }
      const validatedQty = Math.min(newQty, maxQty);
      cartStore.updateQuantity(itemId, validatedQty);
      event.target.value = validatedQty;
    }
  }
};

const cleanSku = (sku) => {
  if (sku && sku.includes('-')) {
    const parts = sku.split('-');
    const lastPart = parts[parts.length - 1];
    if (!isNaN(lastPart) && parts.length > 1) {
      return parts.slice(0, parts.length - 1).join('-');
    }
  }
  return sku || 'N/A';
};

const removeItem = (itemId) => {
  cartStore.removeItem(itemId);
};
</script>

<style scoped>

@import url("https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css");
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.cart-page-container {
  font-family: 'Roboto', sans-serif;
  background-color: #fff;
  padding: 40px 0;
}
.container {
  width: 90%;
  max-width: 1200px;
  margin: auto;
}
.page-title {
  font-size: 2rem;
  font-weight: 700;
  text-align: center;
  margin-bottom: 30px;
  text-transform: uppercase;
}

.empty-cart-full {
  text-align: center;
  padding: 60px 0;
}
.empty-icon {
  font-size: 80px;
  color: #ccc;
  margin-bottom: 20px;
}
.empty-cart-full p {
  font-size: 1.2rem;
  color: #555;
  margin: 10px 0 30px 0;
}
.shop-now-btn {
  background: #333;
  color: #fff;
  border: none;
  padding: 14px 40px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  text-decoration: none;
  transition: background-color 0.2s;
  border-radius: 4px;
}

.cart-layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: 40px;
}
@media (min-width: 992px) {
  .cart-layout {
    grid-template-columns: 2.5fr 1fr;
  }
}

.cart-table-wrapper {
  overflow: hidden;
  border: 1px solid #eee;
  border-radius: 8px;
  background-color: #fff;
}
.cart-table {
  width: 100%;
  border-collapse: collapse;
  text-align: left;
}
.cart-table th {
  background-color: #f9f9f9;
  color: #555;
  font-weight: 600;
  font-size: 0.8rem;
  text-transform: uppercase;
  padding: 12px 8px;
  border-bottom: 1px solid #eee;
  white-space: nowrap;
}
.cart-table td {
  padding: 12px 8px;
  border-bottom: 1px solid #f0f0f0;
  vertical-align: middle;
  font-size: 0.85rem;
  color: #333;
}
.cart-table tr:last-child td {
  border-bottom: none;
}
.text-center {
  text-align: center;
}
.text-left {
  text-align: left;
}
.font-medium {
  font-weight: 500;
}
.font-semibold {
  font-weight: 600;
}
.font-bold {
  font-weight: 700;
}
.text-gray {
  color: #757575;
}
.text-red {
  color: #e63946;
}
.font-mono {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
}
.item-image {
  width: 50px;
  height: 62px;
  object-fit: cover;
  border: 1px solid #eee;
  border-radius: 4px;
  display: block;
  margin: 0 auto;
}
.col-stt { width: 40px; }
.col-image { width: 70px; }
.col-name { min-width: 120px; }
.col-sku { width: 85px; }
.col-color { width: 80px; }
.col-material { width: 90px; }
.col-size { width: 60px; }
.col-price { width: 90px; }
.col-quantity { width: 110px; }
.col-total { width: 100px; }
.col-remove { width: 50px; }

.quantity-input-wrapper {
  display: flex;
  justify-content: center;
}
.quantity-input {
  display: flex;
  border: 1px solid #ddd;
  border-radius: 4px;
  overflow: hidden;
  width: fit-content;
}
.quantity-input button {
  background-color: #f7f7f7;
  border: none;
  width: 26px;
  height: 26px;
  cursor: pointer;
  font-size: 0.9rem;
  color: #555;
  transition: background-color 0.2s;
  padding: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}
.quantity-input button:hover:not(:disabled) {
  background-color: #eee;
}
.quantity-input button:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.quantity-input input {
  width: 35px;
  text-align: center;
  border: none;
  border-left: 1px solid #ddd;
  border-right: 1px solid #ddd;
  font-weight: 500;
  height: 26px;
  font-size: 0.85rem;
  outline: none;
  -moz-appearance: textfield;
}
.quantity-input input::-webkit-outer-spin-button,
.quantity-input input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}
.item-remove {
  background: none;
  border: none;
  color: #999;
  cursor: pointer;
  font-size: 0.95rem;
  padding: 5px;
  transition: color 0.2s;
}
.item-remove:hover {
  color: #e63946;
}

@media (max-width: 1024px) {
  .col-stt, .col-sku, .col-material {
    display: none;
  }
}

.cart-summary {
  background-color: #fcfcfc;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 25px;
  height: fit-content;
  position: sticky;
  top: 100px;
}
.cart-summary h3 {
  font-size: 1.3rem;
  font-weight: 700;
  margin: 0 0 20px 0;
  padding-bottom: 15px;
  border-bottom: 1px solid #eee;
  text-align: left;
}
.summary-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 15px;
  font-size: 1rem;
}
.summary-row span:first-child {
  font-weight: 500;
  color: #555;
}
.price-value {
  font-weight: 500;
}
.shipping-note {
  font-size: 0.9rem;
  color: #757575;
  text-align: right;
}
.summary-total {
  display: flex;
  justify-content: space-between;
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #eee;
  font-size: 1.2rem;
  font-weight: 700;
}
.total-price-value {
  color: #e63946;
  font-size: 1.3rem;
}
.checkout-btn {
  width: 100%;
  padding: 15px;
  margin-top: 20px;
  background-color: #333;
  color: #fff;
  border: none;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  text-decoration: none;
  display: block;
  text-align: center;
  border-radius: 4px;
  text-transform: uppercase;
}
.checkout-btn:hover {
  background-color: #000;
}
</style>
