<template>
  <div class="login-page">
    <div class="login-card">
      <h2>
        <i class="fas fa-store-alt brand-icon"></i>
        Đăng nhập Chatt
      </h2>
      <form @submit.prevent="handleLogin">
        <div class="form-group">
          <label for="username">Email</label>
          <div class="input-wrapper">
            <i class="fas fa-user input-icon-left"></i>
            <input
              id="username"
              type="text"
              v-model="username"
              placeholder="Nhập Email"
              required
              autocomplete="username"
            />
          </div>
        </div>

        <div class="form-group">
          <label for="password">Mật khẩu</label>
          <div class="input-wrapper">
            <i class="fas fa-lock input-icon-left"></i>
            <input
              id="password"
              :type="showPassword ? 'text' : 'password'"
              v-model="password"
              placeholder="Nhập mật khẩu"
              required
              autocomplete="current-password"
            />
            <i
              class="fas input-icon-right"
              :class="showPassword ? 'fa-eye' : 'fa-eye-slash'"
              @click="togglePassword"
              title="Ẩn/Hiện mật khẩu"
            ></i>
          </div>
        </div>

        <div class="extra-options">
          <router-link :to="{ name: 'ForgotPassword' }" class="forgot-password-link">
            Quên mật khẩu?
          </router-link>
        </div>
        <div v-if="errorMessage" class="error-message">
          <i class="fas fa-exclamation-circle"></i>
          {{ errorMessage }}
        </div>

        <button type="submit" class="btn-login" :disabled="isLoading">
          <span v-if="isLoading">
            <i class="fas fa-spinner fa-spin"></i> Đang xử lý...
          </span>
          <span v-else>
            <i class="fas fa-sign-in-alt"></i> Đăng nhập
          </span>
        </button>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import { useAdminAuthStore } from '@/stores/AdminAuthStore';
import { useUserAuthStore } from '@/stores/UserAuthStore';

const router = useRouter();
const adminAuthStore = useAdminAuthStore();
const userAuthStore = useUserAuthStore();
const API_URL = 'http://localhost:8080/api/account/login';

const username = ref('');
const password = ref('');
const showPassword = ref(false);
const errorMessage = ref('');
const isLoading = ref(false);

const togglePassword = () => {
  showPassword.value = !showPassword.value;
};

const handleLogin = async () => {
  if (isLoading.value) return;

  isLoading.value = true;
  errorMessage.value = '';

  try {
    const loginPayload = {
      email: username.value,
      password: password.value
    };

    const response = await axios.post(API_URL, loginPayload);

    const responseData = response.data;
    const user = responseData.user || responseData.account || responseData;
    const token = responseData.token;

    const roleId = user.role?.id || user.roleId || user.RoleId;

    if (!token) {
      errorMessage.value = 'Lỗi hệ thống: Không nhận được token xác thực.';
      return;
    }

    if (roleId !== 1 && roleId !== 2) {
      errorMessage.value = 'Tài khoản này không có quyền truy cập trang quản trị.';
      return;
    }

    
    userAuthStore.logout();

    
    adminAuthStore.setToken(token);
    adminAuthStore.setUser(user);

    router.push({ name: 'AdminDashboard' });

  } catch (error) {
    console.error("Lỗi đăng nhập:", error);
    if (error.response && (error.response.status === 401 || error.response.status === 403)) {
      errorMessage.value = error.response.data.message || error.response.data || 'Sai email hoặc mật khẩu.';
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
.login-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background-color: #f3f4f6;
  font-family: 'Roboto', sans-serif;
  position: relative;
  z-index: 999;
}

.login-card {
  width: 100%;
  max-width: 420px;
  padding: 2.5rem;
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 1000;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(-10px); }
  to { opacity: 1; transform: translateY(0); }
}
.login-card h2 {
  text-align: center;
  font-size: 1.75rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 2.5rem;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 0.75rem;
}
.brand-icon { color: #11121A; }

.form-group { margin-bottom: 1.25rem; }
.form-group label {
  display: block;
  margin-bottom: 0.5rem;
  font-weight: 600;
  color: #374151;
}

.input-wrapper { position: relative; }

.input-icon-left {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #9ca3af;
  font-size: 0.9rem;
  z-index: 2;
}

.input-icon-right {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  color: #6b7280;
  font-size: 0.9rem;
  cursor: pointer;
  z-index: 2;
  padding: 5px;
}
.input-icon-right:hover {
  color: #11121A;
}

.input-wrapper input {
  width: 100%;
  padding: 0.75rem 2.5rem 0.75rem 2.5rem;
  border: 1px solid #d1d5db;
  border-radius: 8px;
  font-size: 1rem;
  box-sizing: border-box;
  transition: border-color 0.2s, box-shadow 0.2s;
}
.input-wrapper input:focus {
  outline: none;
  border-color: #11121A;
  box-shadow: 0 0 0 3px rgba(135, 131, 131, 0.2);
}

.extra-options {
  display: flex;
  justify-content: flex-end;
  margin-top: -0.75rem;
  margin-bottom: 1.25rem;
}
.forgot-password-link {
  font-size: 0.875rem;
  color: #11121A;
  text-decoration: none;
  font-weight: 500;
}
.forgot-password-link:hover {
  text-decoration: underline;
  color: #11121A;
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
.btn-login {
  width: 100%;
  padding: 0.85rem 1.5rem;
  border: none;
  border-radius: 8px;
  background-color: #11121A;
  color: white;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  transition: background-color 0.2s, box-shadow 0.2s;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
}
.btn-login:hover:not(:disabled) {
  background-color: #2c2b30;
}
.btn-login:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
