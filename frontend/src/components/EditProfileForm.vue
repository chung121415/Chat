<template>
  <div class="edit-profile-container">
    <el-card class="box-card" header="Cập nhật Thông tin Cá nhân">
      <template #header>
        <div class="card-header">
          <span>📝 Cập nhật Thông tin Cá nhân</span>
          <el-button type="info" plain @click="router.push({ name: 'AdminDashboard' })">
            Quay lại
          </el-button>
        </div>
      </template>

      <el-form
        :model="form"
        :rules="rules"
        ref="profileFormRef"
        label-width="150px"
        @submit.prevent
        v-loading="isLoading"
      >
        <el-form-item label="Ảnh đại diện">
          <div class="avatar-uploader-wrapper">
            <el-avatar :size="80" :src="currentAvatarUrl" :icon="UserFilled" class="current-avatar" />
            <el-upload
              class="avatar-uploader"
              action="#"
              :show-file-list="false"
              :auto-upload="false"
              :on-change="handleAvatarChange"
              :accept="imageMimeTypes"
              :limit="1"
            >
              <el-button size="small" type="primary">Chọn ảnh mới</el-button>
              <template #tip>
                <div class="el-upload__tip">PNG/JPG/JPEG, < 500kb</div>
              </template>
            </el-upload>
          </div>
        </el-form-item>

        <el-form-item label="Họ và Tên" prop="name">
          <el-input v-model="form.name" placeholder="Nhập họ và tên đầy đủ" />
        </el-form-item>

        <el-form-item label="Mã Admin/NV">
          <el-input v-model="form.code" disabled />
        </el-form-item>

        <el-form-item label="Tên đăng nhập">
          <el-input v-model="form.userName" disabled />
        </el-form-item>

        <el-form-item label="Email" prop="email">
          <el-input v-model="form.email" placeholder="Nhập email" />
        </el-form-item>

        <el-form-item label="Số điện thoại" prop="phoneNumber">
          <el-input v-model="form.phoneNumber" placeholder="Nhập số điện thoại" />
        </el-form-item>

        <el-form-item label="Ngày sinh" prop="birthDate">
          <el-date-picker
            v-model="form.birthDate"
            type="date"
            placeholder="Chọn ngày sinh"
            style="width: 100%"
            format="DD/MM/YYYY"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>

        <el-form-item label="Giới tính" prop="gender">
          <el-radio-group v-model="form.gender">
            <el-radio :label="true">Nam</el-radio>
            <el-radio :label="false">Nữ</el-radio>
          </el-radio-group>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="submitForm" :loading="isSubmitting || isUploadingAvatar">
            Lưu Thay đổi
          </el-button>
        </el-form-item>
      </el-form>
    </el-card>
    <AppAlert ref="alertComponentRef" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import { useRouter } from 'vue-router';
import AccountService from '@/services/AccountService';
import AppAlert from '@/components/AppAlert.vue';
import { UserFilled } from '@element-plus/icons-vue';
import { useAdminAuthStore } from '@/stores/AdminAuthStore'; 

const router = useRouter();
const adminAuthStore = useAdminAuthStore(); 
const profileFormRef = ref(null);
const alertComponentRef = ref(null);

const isLoading = ref(true);
const isSubmitting = ref(false);
const isUploadingAvatar = ref(false);

const imageMimeTypes = 'image/jpeg,image/png,image/webp';

const selectedFile = ref(null);
const filePreviewUrl = ref(null);

const form = reactive({
  id: null,
  code: '',
  name: '',
  userName: '',
  email: '',
  phoneNumber: '',
  birthDate: null,
  gender: true,
  roleName: '',
  avatarUrl: null,
});

const currentAvatarUrl = computed(() => {
  return filePreviewUrl.value || form.avatarUrl || 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png';
});

const rules = reactive({
  name: [
    { required: true, message: 'Vui lòng nhập họ và tên', trigger: 'blur' },
    { min: 3, max: 100, message: 'Tên phải dài từ 3 đến 100 ký tự', trigger: 'blur' },
  ],
  email: [
    { required: true, message: 'Vui lòng nhập Email', trigger: 'blur' },
    { type: 'email', message: 'Địa chỉ Email không hợp lệ', trigger: ['blur', 'change'] },
  ],
  phoneNumber: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: 'blur' },
    {
      pattern: /^(0|\+84)\d{9,10}$/,
      message: 'Số điện thoại không hợp lệ (phải có 10 hoặc 11 số)',
      trigger: 'blur'
    },
  ],
  birthDate: [
    { required: true, message: 'Vui lòng chọn ngày sinh', trigger: 'change' },
  ],
});

const handleAvatarChange = (uploadFile) => {
  const file = uploadFile.raw;
  const isJpgOrPng = file.type === 'image/jpeg' || file.type === 'image/png' || file.type === 'image/webp';
  const isLt500kb = file.size / 1024 < 500;

  if (!isJpgOrPng) {
    if (alertComponentRef.value) alertComponentRef.value.error('Ảnh đại diện phải là định dạng JPG/PNG/WEBP!');
    selectedFile.value = null;
    filePreviewUrl.value = null;
    return false;
  }
  if (!isLt500kb) {
    if (alertComponentRef.value) alertComponentRef.value.error('Ảnh đại diện không được lớn hơn 500KB!');
    selectedFile.value = null;
    filePreviewUrl.value = null;
    return false;
  }

  selectedFile.value = file;
  filePreviewUrl.value = URL.createObjectURL(file);
};

const uploadAvatar = async () => {
  if (!selectedFile.value) return;

  isUploadingAvatar.value = true;
  try {
    const newUrl = await AccountService.updateAvatar(selectedFile.value);

    form.avatarUrl = newUrl;

    
    if (adminAuthStore.user) {
      const updatedUser = { ...adminAuthStore.user.account, avatarUrl: form.avatarUrl };
      adminAuthStore.setUser(updatedUser);
    }

    selectedFile.value = null;
    filePreviewUrl.value = null;
    if (alertComponentRef.value) alertComponentRef.value.success('Cập nhật ảnh đại diện thành công!');

  } catch (error) {
    console.error("Lỗi upload avatar:", error);
    const errorMessage = error.response?.data?.error || error.response?.data?.message || "Cập nhật ảnh đại diện thất bại.";
    if (alertComponentRef.value) alertComponentRef.value.error(errorMessage);
    throw error;
  } finally {
    isUploadingAvatar.value = false;
  }
};

const loadCurrentProfile = async () => {
  isLoading.value = true;
  const adminAccount = adminAuthStore.user?.account || adminAuthStore.user;
  let accountId = adminAccount?.id || null;

  if (accountId) {
    try {
      const response = await AccountService.getProfileData(accountId);
      const profileData = response.data;

      Object.assign(form, {
        id: profileData.id,
        code: profileData.code || ('ACC' + profileData.id),
        name: profileData.fullName || profileData.name || '',
        userName: profileData.userName || '',
        email: profileData.email || '',
        phoneNumber: profileData.phoneNumber || '',
        gender: profileData.gender !== undefined ? profileData.gender : true,
        birthDate: profileData.birthDate ? profileData.birthDate.split('T')[0] : null,
        roleName: profileData.roleName || '',
        avatarUrl: profileData.avatarUrl || null,
      });

    } catch (error) {
      console.error("Lỗi khi tải Profile Admin từ API:", error);
      if (alertComponentRef.value) alertComponentRef.value.error("Không tải được thông tin hồ sơ cá nhân hiện tại. Vui lòng kiểm tra ID và API.");
    }
  } else {
    if (alertComponentRef.value) alertComponentRef.value.error("Không tìm thấy ID người dùng để tải hồ sơ.");
  }
  isLoading.value = false;
};

const submitForm = async () => {
  if (!profileFormRef.value || !alertComponentRef.value) return;

  profileFormRef.value.validate(async (valid) => {
    if (valid) {
      isSubmitting.value = true;
      try {
        if (selectedFile.value) {
          await uploadAvatar();
        }

        const payload = {
          id: form.id,
          name: form.name,
          email: form.email,
          phoneNumber: form.phoneNumber,
          birthDate: form.birthDate,
          gender: form.gender,
          avatarUrl: form.avatarUrl,
        };

        await AccountService.updateProfileData(payload);

        
        if (adminAuthStore.user) {
          const updatedUser = { ...adminAuthStore.user, name: form.name, fullName: form.name };
          adminAuthStore.setUser(updatedUser);
        }

        if (alertComponentRef.value) alertComponentRef.value.success("Cập nhật thông tin cá nhân thành công!");

        router.push({ name: 'AdminDashboard' });

      } catch (error) {
        console.error("Lỗi khi cập nhật profile:", error);
        const errorMessage = error.response?.data?.message || "Cập nhật thất bại. Vui lòng kiểm tra lại thông tin.";
        if (alertComponentRef.value) alertComponentRef.value.error(errorMessage);
      } finally {
        isSubmitting.value = false;
      }
    } else {
      if (alertComponentRef.value) alertComponentRef.value.warning("Vui lòng điền đầy đủ và chính xác các trường bắt buộc.");
      return false;
    }
  });
};

onMounted(() => {
  loadCurrentProfile();
});
</script>

<style scoped>
.edit-profile-container {
  padding: 20px;
}
.box-card {
  max-width: 800px;
  margin: 0 auto;
}
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 16px;
  font-weight: 600;
}
.el-form-item {
  margin-bottom: 20px;
}
.avatar-uploader-wrapper {
  display: flex;
  align-items: center;
  gap: 20px;
}
.current-avatar {
  border: 1px solid #dcdfe6;
}
.avatar-uploader .el-upload__tip {
  margin-top: 5px;
  font-size: 12px;
  color: #909399;
}
</style>
