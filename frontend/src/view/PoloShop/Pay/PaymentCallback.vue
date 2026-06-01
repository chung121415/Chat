<template>
  <div class="callback-container">
    <div class="status-card">
      <div v-if="paymentStatus === 'success'" class="result-state success">
        <i class="fas fa-check-circle"></i>
        <h1>THANH TOÁN THÀNH CÔNG</h1>
        <div class="info-box">
          <p>Mã hóa đơn: <strong>{{ displayBillCode }}</strong></p>
          <p>Số tiền: <strong>{{ formatPrice(amount) }}</strong></p>
        </div>
        <router-link to="/" class="btn-home">TIẾP TỤC MUA SẮM</router-link>
      </div>
      <div v-else class="result-state error">
        <i class="fas fa-times-circle"></i>
        <h1>THANH TOÁN THẤT BẠI</h1>
        <p>Giao dịch đã bị hủy hoặc gặp lỗi hệ thống.</p>
        <router-link to="/checkout" class="btn-retry">THỬ LẠI</router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute } from 'vue-router';
import { useCartStore } from '@/stores/CartStore.js';

const route = useRoute();
const cartStore = useCartStore();
const paymentStatus = ref(null);
const displayBillCode = ref('');
const amount = ref(0);

const formatPrice = (v) => {
  if (!v) return '0₫';
  const numericValue = Number(v); 
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(numericValue / 100);
};


const formatBillCode = (id) => {
  if (!id) return '';
  const idStr = id.toString().split('_')[0]; 

  
  return idStr.startsWith('BILL')
    ? idStr
    : `BILL${idStr.padStart(4, '0')}`;
};

onMounted(() => {
  const responseCode = route.query.vnp_ResponseCode;
  const txnRef = route.query.vnp_TxnRef; 

  amount.value = route.query.vnp_Amount;

  if (txnRef) {
    
    displayBillCode.value = formatBillCode(txnRef);
  }

  if (responseCode === '00') {
    paymentStatus.value = 'success';
    cartStore.clearCart();
  } else {
    paymentStatus.value = 'error';
  }
});
</script>

<style scoped>
.callback-container {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 80vh;
  background: #f9f9f9;
  font-family: sans-serif;
}
.status-card {
  background: #fff;
  padding: 40px;
  border-radius: 12px;
  box-shadow: 0 4px 20px rgba(0,0,0,0.1);
  text-align: center;
  max-width: 450px;
  width: 90%;
}
.result-state i {
  font-size: 4rem;
  margin-bottom: 20px;
}
.success i { color: #28a745; }
.error i { color: #dc3545; }
.info-box {
  background: #f8f9fa;
  padding: 15px;
  border-radius: 8px;
  margin: 20px 0;
  text-align: left;
}
.btn-home, .btn-retry {
  display: block;
  margin-top: 20px;
  padding: 12px;
  background: #333;
  color: #fff;
  text-decoration: none;
  border-radius: 4px;
  font-weight: bold;
}
</style>
