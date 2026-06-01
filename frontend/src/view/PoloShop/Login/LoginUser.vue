<template>
  <main class="login-main-content">
    <div class="login-form-wrapper">
      <h2>ĐĂNG NHẬP TÀI KHOẢN</h2>
      <p class="login-subtext">Nếu bạn đã có tài khoản, vui lòng đăng nhập.</p>

      <el-form
        ref="loginFormRef"
        :model="form"
        :rules="rules"
        label-position="top"
        size="large"
        @submit.prevent
      >
        <el-form-item label="Email" prop="email">
          <el-input
            v-model="form.email"
            placeholder="Nhập email"
            clearable
            class="rounded-input"
          />
        </el-form-item>

        <el-form-item label="Mật khẩu" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="Nhập mật khẩu"
            show-password
            class="rounded-input"
          />
        </el-form-item>

        <div class="form-actions">
          <router-link :to="{ name: 'ForgotPassword' }" class="forgot-password">
            Quên mật khẩu?
          </router-link>
          <el-button
            type="primary"
            size="large"
            :loading="isLoading"
            @click="handleLogin"
            class="submit-btn"
          >
            ĐĂNG NHẬP
          </el-button>
        </div>
      </el-form>

      <div class="register-section">
        <p>Bạn chưa có tài khoản?</p>
        <router-link :to="{ name: 'RegisterList' }" class="register-btn">ĐĂNG KÝ NGAY</router-link>
      </div>
    </div>
  </main>
</template>

<script setup>
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import axios from 'axios';
import { ElMessage } from 'element-plus';
import { useUserAuthStore } from '@/stores/UserAuthStore';
import { useAdminAuthStore } from '@/stores/AdminAuthStore'; 

const API_URL = "http://localhost:8080/api/account/login";

const router = useRouter();
const userAuthStore = useUserAuthStore(); 
const adminAuthStore = useAdminAuthStore(); 

const loginFormRef = ref(null);
const isLoading = ref(false);

const form = reactive({
  email: '',
  password: '',
});

const rules = reactive({
  email: [
    { required: true, message: 'Vui lòng nhập Email', trigger: 'blur' },
    { type: 'email', message: 'Email không đúng định dạng', trigger: ['blur', 'change'] },
  ],
  password: [
    { required: true, message: 'Vui lòng nhập Mật khẩu', trigger: 'blur' },
    { min: 6, message: 'Mật khẩu phải có ít nhất 6 ký tự', trigger: 'blur' },
  ],
});

const handleLogin = async () => {
  if (!loginFormRef.value) return;

  loginFormRef.value.validate(async (valid) => {
    if (!valid) return;

    isLoading.value = true;
    try {
      const response = await axios.post(API_URL, {
        email: form.email,
        password: form.password,
      });

      const token = response.data.token;
      const user = response.data;
      const roleId = user.role?.id || user.roleId || user.RoleId;

      
      if (roleId === 1 || roleId === 2) {
        ElMessage({
          message: 'Tài khoản này là Admin/Staff. Vui lòng đăng nhập tại cổng Quản trị (Admin).',
          type: 'warning',
        });
        return;
      }

      
      adminAuthStore.logout();

      
      userAuthStore.setToken(token);
      userAuthStore.setUser(user);

      const welcomeName = user.fullName || user.email || 'bạn';

      ElMessage({
        message: `Đăng nhập thành công! Chào mừng ${welcomeName}!`,
        type: 'success',
      });

      router.push({ name: 'HomePage' });

    } catch (error) {
      const errorMessage = error.response?.data?.message || 'Sai email hoặc mật khẩu!';
      ElMessage({
        message: errorMessage,
        type: 'error',
      });
    } finally {
      isLoading.value = false;
    }
  });
};
</script>

<style scoped>
.login-main-content {
  display: flex;
  justify-content: center;
  align-items: center;
  padding: 60px 20px;
  background-color: #f9f9f9;
  min-height: 70vh;
}

.login-form-wrapper {
  width: 100%;
  max-width: 450px;
  background: #fff;
  padding: 40px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  border-radius: 5px;
  text-align: center;
}

.login-form-wrapper h2 {
  font-size: 28px;
  font-weight: 700;
  margin-bottom: 10px;
  color: #000;
}

.login-subtext {
  font-size: 15px;
  color: #555;
  margin-bottom: 30px;
}

:deep(.el-input__wrapper) {
  border-radius: 8px !important;
  padding: 12px !important;
  font-size: 16px !important;
}

:deep(.el-form-item) {
  margin-bottom: 20px;
}

:deep(.el-form-item__label) {
  display: block;
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 5px;
  color: #333;
  padding: 0 !important;
}

.form-actions {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 30px;
  margin-bottom: 20px;
}

.forgot-password {
  font-size: 14px;
  color: #555;
  text-decoration: none;
  transition: color 0.3s;
}

.forgot-password:hover {
  color: #000;
}

.submit-btn {
  background-color: #33445A !important;
  color: #fff !important;
  border: none !important;
  padding: 10px 30px !important;
  font-size: 16px !important;
  font-weight: 700 !important;
  text-transform: uppercase !important;
  border-radius: 4px !important;
  height: auto !important;
}

.submit-btn:hover {
  background-color: #333 !important;
}

.register-section {
  border-top: 1px solid #eee;
  padding-top: 20px;
  text-align: center;
  margin-top: 30px;
}

.register-section p {
  font-size: 14px;
  color: #777;
  margin-bottom: 15px;
}

.register-btn {
  display: block;
  width: 100%;
  padding: 10px;
  border: 1px solid #000;
  color: #000;
  text-decoration: none;
  font-weight: 600;
  font-size: 16px;
  border-radius: 4px;
  transition: background-color 0.3s;
}

.register-btn:hover {
  background-color: #f0f0f0;
}
</style>
