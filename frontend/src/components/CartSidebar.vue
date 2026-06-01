<template>
  <div v-if="cartStore.isSidebarOpen" class="cart-sidebar-overlay" @click.self="close">
    <div class="cart-sidebar-drawer" :class="{ 'is-open': cartStore.isSidebarOpen }">
      <div class="sidebar-header">
        <h3>GIỎ HÀNG</h3>
        <button class="close-btn" @click="close">
          <i class="fas fa-times"></i>
        </button>
      </div>

      <div v-if="cartStore.items.length === 0" class="empty-cart">
        <i class="fas fa-shopping-bag empty-icon"></i>
        <p>Giỏ hàng của bạn đang trống.</p>
        <p class="suggestion">Hãy khám phá các sản phẩm tuyệt vời của Chatt!</p>
        <router-link :to="{ name: 'ProductUser' }" class="shop-now-btn" @click="close">
          MUA SẮM NGAY
        </router-link>
      </div>

      <div v-else class="cart-content">
        <div class="cart-items-list">
          <div v-for="item in cartStore.items" :key="item.variantId" class="cart-item">
            <img :src="item.image" :alt="item.productName || item.name" class="item-image">
            <div class="item-details">
              <p class="item-name">{{ item.name || item.productName || 'Sản phẩm' }}</p>
              
              <div class="item-specifications">
                <span class="spec-label">Mã SP:</span> <strong class="spec-value">{{ item.sku || '—' }}</strong>
              </div>

              <div class="item-specifications">
                <span class="spec-label">Màu:</span> <strong class="spec-value">{{ item.color?.name || '—' }}</strong>
                <span class="spec-divider">|</span>
                <span class="spec-label">Cỡ:</span> <strong class="spec-value">{{ item.size?.name || '—' }}</strong>
              </div>

              <div class="item-controls">
                <div class="quantity-input">
                  <button @click="changeQuantity(item.variantId, -1)">-</button>
                  <input 
                    type="number" 
                    :value="item.quantity" 
                    min="1"
                    @input="onQuantityInput(item.variantId, $event)"
                    @blur="onQuantityBlur(item.variantId, $event)"
                  >
                  <button @click="changeQuantity(item.variantId, 1)">+</button>
                </div>
                <span class="item-price">{{ formatPrice(item.price * item.quantity) }}</span>
              </div>
            </div>
            <button class="remove-btn" @click="removeItem(item.variantId)">
              <i class="fas fa-trash-alt"></i>
            </button>
          </div>
        </div>

        <div class="cart-footer">
          <div class="cart-summary">
            <p>Tổng tiền:</p>
            <p class="total-price">{{ formatPrice(cartStore.totalPrice) }}</p>
          </div>
          <router-link :to="{ name: 'CartList' }" class="checkout-btn" @click="close">
            XEM GIỎ HÀNG & THANH TOÁN
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useCartStore } from '@/stores/cartStore.js';
import { watch } from 'vue';
import { ElMessage } from 'element-plus';

const cartStore = useCartStore();

const formatPrice = (value) => {
  if (value === null || typeof value === 'undefined' || isNaN(value)) return '0₫';
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
  }).format(value);
};

const close = () => {
  cartStore.closeSidebar();
};

const changeQuantity = (variantId, delta) => {
  const item = cartStore.items.find(i => i.variantId === variantId);
  if (item) {
    const newQuantity = item.quantity + delta;
    const maxQty = Math.min(item.maxQuantity || 99, 10);
    if (newQuantity >= 1 && newQuantity <= maxQty) {
      cartStore.updateQuantity(variantId, newQuantity);
    } else if (newQuantity > maxQty) {
      ElMessage.warning(`Số lượng tối đa cho mỗi sản phẩm là ${maxQty}.`);
    }
  }
};

const onQuantityInput = (variantId, event) => {
  const rawValue = event.target.value.replace(/[^0-9]/g, '');
  if (!rawValue) return;
  const newQty = parseInt(rawValue, 10);
  const item = cartStore.items.find(i => i.variantId === variantId);
  if (item) {
    const maxQty = Math.min(item.maxQuantity || 99, 10);
    if (newQty > maxQty) {
      ElMessage.warning(`Số lượng tối đa cho mỗi sản phẩm là ${maxQty}.`);
    }
    const validatedQty = Math.min(Math.max(1, newQty), maxQty);
    cartStore.updateQuantity(variantId, validatedQty);
    event.target.value = validatedQty;
  }
};

const onQuantityBlur = (variantId, event) => {
  const rawValue = event.target.value;
  const item = cartStore.items.find(i => i.variantId === variantId);
  if (item) {
    if (!rawValue || parseInt(rawValue, 10) < 1) {
      cartStore.updateQuantity(variantId, 1);
      event.target.value = 1;
    } else {
      const newQty = parseInt(rawValue, 10);
      const maxQty = Math.min(item.maxQuantity || 99, 10);
      if (newQty > maxQty) {
        ElMessage.warning(`Số lượng tối đa cho mỗi sản phẩm là ${maxQty}.`);
      }
      const validatedQty = Math.min(newQty, maxQty);
      cartStore.updateQuantity(variantId, validatedQty);
      event.target.value = validatedQty;
    }
  }
};

const removeItem = (variantId) => {
  cartStore.removeItem(variantId);
};

watch(() => cartStore.isSidebarOpen, (newVal) => {
  if (newVal) {
    document.body.style.overflow = 'hidden';
  } else {
    if (cartStore.isQuickViewOpen === undefined || !cartStore.isQuickViewOpen) {
      document.body.style.overflow = '';
    }
  }
});
</script>

<style scoped>
@import url("https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css");
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.cart-sidebar-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 2000;
  transition: opacity 0.3s ease;
  font-family: 'Roboto', sans-serif;
}
.cart-sidebar-drawer {
  position: fixed;
  top: 0;
  right: 0;
  width: 100%;
  max-width: 450px;
  height: 100%;
  background-color: #fff;
  box-shadow: -5px 0 15px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  transition: transform 0.4s ease-out;
  transform: translateX(100%);
}
.cart-sidebar-drawer.is-open {
  transform: translateX(0);
}
.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}
.sidebar-header h3 {
  margin: 0;
  font-size: 1.2rem;
  font-weight: 700;
  text-transform: uppercase;
}
.close-btn {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #333;
}
.empty-cart {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 20px;
  text-align: center;
}
.empty-icon {
  font-size: 60px;
  color: #ccc;
  margin-bottom: 20px;
}
.empty-cart p {
  font-size: 1.1rem;
  color: #555;
  margin: 5px 0;
}
.suggestion {
  font-size: 0.9rem;
  color: #888;
  margin-bottom: 25px;
}
.shop-now-btn {
  background: #333;
  color: #fff;
  border: none;
  padding: 12px 30px;
  font-size: 0.9rem;
  font-weight: 600;
  cursor: pointer;
  text-decoration: none;
  transition: background-color 0.2s;
  border-radius: 4px;
}
.shop-now-btn:hover {
  background: #000;
}
.cart-content {
  flex-grow: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
}
.cart-items-list {
  padding: 20px;
  flex-grow: 1;
  overflow-y: auto;
}
.cart-item {
  display: flex;
  gap: 15px;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}
.cart-item:last-child {
  border-bottom: none;
  margin-bottom: 0;
}
.item-image {
  width: 90px;
  height: 112px;
  object-fit: cover;
  border: 1px solid #eee;
  border-radius: 4px;
}
.item-details {
  flex-grow: 1;
  text-align: left;
  display: flex;
  flex-direction: column;
}
.item-name {
  font-weight: 500;
  font-size: 1rem;
  margin-bottom: 5px;
  color: #333;
}
.item-specifications {
  font-size: 0.85rem;
  color: #666;
  margin-bottom: 5px;
  display: flex;
  align-items: center;
  gap: 4px;
}
.spec-label {
  color: #888;
}
.spec-value {
  color: #333;
  font-weight: 600;
}
.spec-divider {
  margin: 0 6px;
  color: #ddd;
}
.item-controls {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
}
.quantity-input {
  display: flex;
  border: 1px solid #ddd;
  border-radius: 4px;
  overflow: hidden;
}
.quantity-input button {
  background-color: #f7f7f7;
  border: none;
  width: 30px;
  height: 30px;
  cursor: pointer;
  font-size: 1rem;
  color: #555;
}
.quantity-input input {
  width: 40px;
  text-align: center;
  border: none;
  border-left: 1px solid #ddd;
  border-right: 1px solid #ddd;
  font-weight: 500;
  -moz-appearance: textfield;
}
.quantity-input input::-webkit-outer-spin-button,
.quantity-input input::-webkit-inner-spin-button {
  -webkit-appearance: none;
  margin: 0;
}
.item-price {
  font-weight: 700;
  font-size: 1rem;
  color: #000;
}
.remove-btn {
  background: none;
  border: none;
  color: #999;
  cursor: pointer;
  font-size: 1rem;
  align-self: flex-start;
  padding: 0 5px;
}
.remove-btn:hover {
  color: #e63946;
}
.cart-footer {
  padding: 20px;
  border-top: 1px solid #eee;
  background: #fcfcfc;
}
.cart-summary {
  display: flex;
  justify-content: space-between;
  font-size: 1.1rem;
  font-weight: 600;
  margin-bottom: 15px;
}
.total-price {
  font-size: 1.2rem;
  font-weight: 700;
  color: #e63946;
}
.checkout-btn {
  width: 100%;
  padding: 15px;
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
