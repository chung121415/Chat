<template>
  <div class="change-pass-page">
    <div class="form-card">
      <h2>
        <i class="fas fa-key brand-icon"></i>
        Đổi Mật Khẩu
      </h2>

      <form @submit.prevent="handleSubmit">
        <div class="form-group">
          <label for="oldPassword">Mật khẩu hiện tại</label>
          <div class="input-wrapper">
            <i class="fas fa-lock input-icon-left"></i>
            <input
              id="oldPassword"
              :type="showOldPass ? 'text' : 'password'"
              v-model="oldPassword"
              placeholder="Nhập mật khẩu cũ"
              required
            />
            <i
              class="fas input-icon-right"
              :class="showOldPass ? 'fa-eye' : 'fa-eye-slash'"
              @click="showOldPass = !showOldPass"
              title="Ẩn/Hiện mật khẩu"
            ></i>
          </div>
        </div>

        <div class="form-group">
          <label for="newPassword">Mật khẩu mới</label>
          <div class="input-wrapper">
            <i class="fas fa-shield-alt input-icon-left"></i>
            <input
              id="newPassword"
              :type="showNewPass ? 'text' : 'password'"
              v-model="newPassword"
              placeholder="Nhập mật khẩu mới"
              required
            />
            <i
              class="fas input-icon-right"
              :class="showNewPass ? 'fa-eye' : 'fa-eye-slash'"
              @click="showNewPass = !showNewPass"
              title="Ẩn/Hiện mật khẩu"
            ></i>
          </div>
        </div>

        <div class="form-group">
          <label for="confirmPassword">Xác nhận mật khẩu mới</label>
          <div class="input-wrapper">
            <i class="fas fa-check-circle input-icon-left"></i>
            <input
              id="confirmPassword"
              :type="showConfirmPass ? 'text' : 'password'"
              v-model="confirmPassword"
              placeholder="Nhập lại mật khẩu mới"
              required
            />
            <i
              class="fas input-icon-right"
              :class="showConfirmPass ? 'fa-eye' : 'fa-eye-slash'"
              @click="showConfirmPass = !showConfirmPass"
              title="Ẩn/Hiện mật khẩu"
            ></i>
          </div>
        </div>

        <div v-if="message" :class="['alert-box', isError ? 'alert-error' : 'alert-success']">
          <i class="fas" :class="isError ? 'fa-exclamation-circle' : 'fa-check-circle'"></i>
          {{ message }}
        </div>

        <div class="action-buttons">
          <button type="button" class="btn-cancel" @click="goBack">
            Hủy bỏ
          </button>
          <button type="submit" class="btn-submit" :disabled="isLoading">
            <span v-if="isLoading">
              <i class="fas fa-spinner fa-spin"></i> Đang xử lý...
            </span>
            <span v-else>
              Lưu thay đổi
            </span>
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';

const router = useRouter();
const API_URL = 'http://localhost:8080/api/account/change-password';

const oldPassword = ref('');
const newPassword = ref('');
const confirmPassword = ref('');

const showOldPass = ref(false);
const showNewPass = ref(false);
const showConfirmPass = ref(false);

const message = ref('');
const isError = ref(false);
const isLoading = ref(false);

const goBack = () => {
  router.back();
};

const handleSubmit = async () => {
  message.value = '';
  isError.value = false;

  if (newPassword.value !== confirmPassword.value) {
    isError.value = true;
    message.value = 'Mật khẩu mới và xác nhận mật khẩu không khớp.';
    return;
  }

  if (newPassword.value.length < 6) {
    isError.value = true;
    message.value = 'Mật khẩu mới phải có ít nhất 6 ký tự.';
    return;
  }

  if (oldPassword.value === newPassword.value) {
    isError.value = true;
    message.value = 'Mật khẩu mới không được trùng với mật khẩu cũ.';
    return;
  }

  isLoading.value = true;
  try {
    const token = localStorage.getItem('authToken');
    const userStr = localStorage.getItem('user');
    const user = userStr ? JSON.parse(userStr) : null;

    if (!user || !user.id) {
      isError.value = true;
      message.value = 'Không tìm thấy thông tin tài khoản. Vui lòng đăng nhập lại.';
      isLoading.value = false;
      return;
    }

    const config = {
      headers: {
        Authorization: `Bearer ${token}`
      }
    };

    const payload = {
      accountId: user.id,
      oldPassword: oldPassword.value,
      newPassword: newPassword.value,
      confirmPassword: confirmPassword.value
    };

    await axios.post(API_URL, payload, config);

    isError.value = false;
    message.value = 'Đổi mật khẩu thành công! Đang đăng xuất...';

    oldPassword.value = '';
    newPassword.value = '';
    confirmPassword.value = '';

    setTimeout(() => {
      localStorage.removeItem('authToken');
      localStorage.removeItem('user');
      router.push({ name: 'AdminLogin' });
    }, 2000);

  } catch (error) {
    isError.value = true;
    if (error.response && error.response.data && error.response.data.message) {
      message.value = error.response.data.message;
    } else if (error.response && error.response.status === 401) {
      message.value = 'Phiên đăng nhập hết hạn. Vui lòng đăng nhập lại.';
    } else {
      message.value = 'Đã có lỗi xảy ra. Vui lòng thử lại sau.';
    }
  } finally {
    isLoading.value = false;
  }
};
</script>

<style scoped>
@import url('https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.2/css/all.min.css');

.change-pass-page {
  display: flex;
  align-items: center;
  justify-content: center;
  min-height: 100vh;
  background-color: #f3f4f6;
  font-family: 'Roboto', sans-serif;
  padding: 20px;
}

.form-card {
  width: 100%;
  max-width: 500px;
  padding: 2.5rem;
  background-color: #ffffff;
  border-radius: 12px;
  box-shadow: 0 10px 25px rgba(0, 0, 0, 0.1);
  position: relative;
  z-index: 1000;
}

.form-card h2 {
  text-align: center;
  font-size: 1.75rem;
  font-weight: 700;
  color: #1f2937;
  margin-bottom: 2rem;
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
  padding: 5px;
  z-index: 2;
}
.input-icon-right:hover { color: #11121A; }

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

.alert-box {
  padding: 0.75rem 1rem;
  border-radius: 8px;
  margin-bottom: 1.25rem;
  font-size: 0.9rem;
  font-weight: 500;
  display: flex;
  align-items: center;
  gap: 0.5rem;
}
.alert-error {
  background-color: #fee2e2;
  color: #b91c1c;
  border: 1px solid #fca5a5;
}
.alert-success {
  background-color: #d1fae5;
  color: #065f46;
  border: 1px solid #6ee7b7;
}

.action-buttons {
  display: flex;
  gap: 10px;
  margin-top: 1rem;
}

.btn-submit, .btn-cancel {
  padding: 0.85rem 1.5rem;
  border: none;
  border-radius: 8px;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 0.5rem;
  transition: opacity 0.2s;
}

.btn-submit {
  flex: 2;
  background-color: #11121A;
  color: white;
}
.btn-submit:hover:not(:disabled) {
  background-color: #2c2b30;
}
.btn-submit:disabled {
  opacity: 0.7;
  cursor: not-allowed;
}

.btn-cancel {
  flex: 1;
  background-color: #e5e7eb;
  color: #374151;
}
.btn-cancel:hover {
  background-color: #d1d5db;
}
</style>
