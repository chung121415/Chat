<template>
  <div class="forgot-password-page">
    <div class="forgot-card">
      <h2>
        <i class="fas fa-key brand-icon"></i>
        Quên mật khẩu
      </h2>
      <form @submit.prevent="handleSendLink">
        <div v-if="successMessage" class="success-message">
          <i class="fas fa-check-circle"></i>
          {{ successMessage }}
        </div>

        <div v-else>
          <div class="form-group">
            <label for="email">Email đăng ký</label>
            <div class="input-wrapper">
              <i class="fas fa-envelope"></i>
              <input
                id="email"
                type="email"
                v-model="email"
                placeholder="Nhập email của bạn"
                required
                autocomplete="email"
              />
            </div>
          </div>

          <div v-if="errorMessage" class="error-message">
            <i class="fas fa-exclamation-circle"></i>
            {{ errorMessage }}
          </div>

          <button type="submit" class="btn-send" :disabled="isLoading">
            <span v-if="isLoading">
              <i class="fas fa-spinner fa-spin"></i> Đang gửi...
            </span>
            <span v-else>
              <i class="fas fa-paper-plane"></i> Gửi link đặt lại
            </span>
          </button>
        </div>
      </form>

      <div class="back-to-login">
        <router-link :to="{ name: 'AdminLogin' }" class="back-link">
          <i class="fas fa-arrow-left"></i> Quay lại Đăng nhập
        </router-link>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import axios from 'axios';


const API_URL = 'http://localhost:8080/api/account/forgot-password';

const email = ref('');
const errorMessage = ref('');
const successMessage = ref('');
const isLoading = ref(false);

const handleSendLink = async () => {
  if (isLoading.value) return;

  isLoading.value = true;
  errorMessage.value = '';
  successMessage.value = '';

  try {
    
    
    
    await axios.post(API_URL, { email: email.value });

    
    successMessage.value = 'Thành công! Vui lòng kiểm tra email của bạn để nhận link đặt lại mật khẩu.';

  } catch (error) {
    
    console.error("Lỗi khi gửi link:", error);
    if (error.response && error.response.status === 404) {
      errorMessage.value = 'Email này không tồn tại trong hệ thống.';
    } else {
      errorMessage.value = 'Đã có lỗi xảy ra. Vui lòng thử lại sau.';
    }
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

.forgot-password-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background-color: #f3f4f6;
  font-family: 'Roboto', sans-serif;
}
.forgot-card {
  width: 100%;
  max-width: 420px;
  padding: 2.5rem;
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
}
.forgot-card h2 {
  text-align: center;
  font-size: 1.75rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 3.75rem;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.75rem;
}
.brand-icon { color: #4f46e5; }
.subtitle {
  text-align: center;
  color: #6b7280;
  margin-bottom: 2rem;
  line-height: 1.5;
}
.form-group { margin-bottom: 1.25rem; }
.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: #374151;
}
.input-wrapper { position: relative; }
.input-wrapper .fas {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #9ca3af;
  font-size: 0.9rem;
}
.input-wrapper input {
  width: 100%;
  padding: 0.75rem 1rem 0.75rem 2.5rem;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 1rem;
  box-sizing: border-box;
  transition: border-color 0.2s, box-shadow 0.2s;
}
.input-wrapper input:focus {
  outline: none;
  border-color: #11121A;
  box-shadow: 0 0 0 3px rgba(27, 26, 32, 0.2);
}
.error-message {
  background-color: #fee2e2;
  color: #b91c1c;
  border: 1px solid #fca5a5;
  border-radius: 8px;
  padding: 0.75rem 1rem;
  margin-bottom: 1.25rem;
  font-size: 0.9rem;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}
.success-message {
  background-color: #d1fae5;
  color: #065f46;
  border: 1px solid #a7f3d0;
  border-radius: 8px;
  padding: 1rem;
  font-size: 0.9rem;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 0.5rem;
  line-height: 1.5;
}
.btn-send {
  width: 100%;
  padding: 0.85rem 1.5rem;
  border: none;
  border-radius: 8px;
  background-color: #11121A;
  color: white;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}
.btn-send:hover:not(:disabled) {
  background-color: #6b7280;
}
.btn-send:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
.back-to-login {
  text-align: center;
  margin-top: 2rem;
}
.back-link {
  font-size: 0.9rem;
  color: #11121A;
  text-decoration: none;
  font-weight: 500;
  display: inline-flex;
  align-items: center;
  gap: 0.35rem;
}
.back-link:hover {
  text-decoration: underline;
}
</style>
