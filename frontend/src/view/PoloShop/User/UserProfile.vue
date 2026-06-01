<template>
  <div class="user-profile-container">

    <a @click="handleLogout" class="logout-icon-btn" title="Đăng Xuất">
      <i class="fas fa-sign-out-alt"></i>
    </a>

    <h2>Chào mừng, {{ profileData.name || profileData.email }}</h2>
    <p class="description">Đây là trang thông tin cá nhân của bạn.</p>

    <div v-if="loading" class="loading-message">
      Đang tải dữ liệu...
    </div>

    <div v-else class="profile-content">
      <div class="avatar-section">
        <img
          :src="profileData.avatarUrl || '/src/assets/default_avatar.png'"
          alt="Avatar"
          class="profile-avatar"
        />
        <router-link :to="{ name: 'UserProfileEdit' }" class="upload-btn">Đổi ảnh / Sửa hồ sơ</router-link>
      </div>

      <div class="profile-details">
        <div class="detail-item">
          <label>Họ và tên:</label>
          <p class="detail-value">{{ profileData.name || 'Đang cập nhật' }}</p>
        </div>

        <div class="detail-item">
          <label>Email:</label>
          <p class="detail-value">{{ profileData.email || 'N/A' }}</p>
        </div>

        <div class="detail-item">
          <label>Số điện thoại:</label>
          <p class="detail-value">{{ profileData.phone || 'Đang cập nhật' }}</p>
        </div>

        <div class="detail-item">
          <label>Giới tính:</label>
          <p class="detail-value">{{ getGenderText(profileData.gender) }}</p>
        </div>

        <div class="detail-item">
          <label>Ngày sinh:</label>
          <p class="detail-value">{{ profileData.birthDate || 'Đang cập nhật' }}</p>
        </div>

        <div class="detail-item full-address">
          <label>Địa chỉ:</label>
          <p class="detail-value">{{ profileData.address || 'Đang cập nhật' }}</p>
        </div>
      </div>
    </div>

    <AppModal ref="confirmDialog" />
    <AppAlert ref="alertDialog" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useUserAuthStore } from '@/stores/UserAuthStore'; 
import CustomerService from '@/services/CustomerService';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();
const userAuthStore = useUserAuthStore(); 
const confirmDialog = ref(null);
const alertDialog = ref(null);

const profileData = ref({
  id: null,
  name: null,
  email: null,
  phone: null,
  gender: null,
  birthDate: null,
  address: null,
  avatarUrl: null,
});
const loading = ref(true);

const getProfile = async (accountId) => {
  try {
    const response = await CustomerService.getProfileByAccountId(accountId);
    const data = response.data;

    profileData.value = {
      id: data.id,
      name: data.name,
      email: data.email,
      phone: data.phone,
      gender: data.gender,
      birthDate: data.birthDate,
      address: data.address,
      avatarUrl: data.avatarUrl,
    };
  } catch (error) {
    console.error("Lỗi khi tải dữ liệu profile:", error);
    if (alertDialog.value) {
      alertDialog.value.error('Không tải được hồ sơ người dùng.');
    }

    const user = userAuthStore.user?.account || userAuthStore.user; 
    if (user) {
      profileData.value.email = user.email;
      profileData.value.name = user.fullName;
    }
  } finally {
    loading.value = false;
  }
};

const handleLogout = async () => {
  if (!confirmDialog.value) return;

  const confirmed = await confirmDialog.value.show({
    title: 'Xác nhận Đăng Xuất',
    message: 'Bạn có chắc chắn muốn đăng xuất khỏi hệ thống không?',
    confirmText: 'Đăng Xuất',
    type: 'warning'
  });

  if (confirmed) {
    userAuthStore.logout(); 
    router.push({ name: 'LoginUser' });

    if (alertDialog.value) {
      alertDialog.value.success('Bạn đã đăng xuất thành công!');
    }
  }
};

const getGenderText = (gender) => {
  if (gender === true || gender === 1) return 'Nam';
  if (gender === false || gender === 0) return 'Nữ';
  return 'Chưa xác định';
}

onMounted(() => {
  const user = userAuthStore.user; 
  const accountId = user?.account?.id || user?.id;

  if (accountId) {
    getProfile(accountId);
  } else {
    loading.value = false;
    router.push({ name: 'LoginUser' });
  }
});
</script>

<style scoped>
.user-profile-container {
  max-width: 600px;
  margin: 50px auto;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  background-color: #ffffff;
  text-align: center;
  position: relative;
}

.logout-icon-btn {
  position: absolute;
  top: 15px;
  right: 15px;
  color: #e74c3c;
  font-size: 24px;
  cursor: pointer;
  transition: color 0.2s;
  padding: 5px;
}
.logout-icon-btn:hover {
  color: #c0392b;
}

h2 {
  color: #3498db;
  margin-bottom: 10px;
  padding-right: 40px;
}

.description {
  color: #7f8c8d;
  margin-bottom: 30px;
}

.profile-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  padding-top: 20px;
  border-top: 1px solid #ecf0f1;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.profile-avatar {
  width: 90px;
  height: 90px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 8px;
  border: 3px solid #3498db;
}

.upload-btn {
  display: block;
  padding: 3px 12px;
  background-color: #f1c40f;
  color: #333;
  text-decoration: none;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 13px;
  transition: background-color 0.3s;
}
.upload-btn:hover {
  background-color: #e6b300;
}

.profile-details {
  width: 100%;
  text-align: left;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  padding: 10px 0;
  border-bottom: 1px solid #ecf0f1;
}

.detail-item label {
  font-weight: bold;
  color: #2c3e50;
  min-width: 100px;
}

.detail-item .detail-value {
  color: #34495e;
  font-weight: normal;
  text-align: right;
  max-width: 65%;
  overflow-wrap: break-word;
}

.logout-button {
  display: none;
}

.loading-message {
  color: #3498db;
  font-style: italic;
  margin-bottom: 20px;
}
</style>
