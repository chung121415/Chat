<template>
  <el-dialog
    :model-value="profileVisible"
    @update:model-value="closeDialog"
    title="Thông tin Quản trị viên"
    width="500px"
    align-center
    destroy-on-close
    custom-class="profile-dialog"
  >
    <div class="profile-view" v-if="adminData.id">
      <el-row :gutter="20" class="profile-header">
        <el-col :span="6" class="avatar-col">
          <el-avatar :size="80" :icon="UserFilled" :src="avatarUrl" style="background-color: #409EFF;" />
        </el-col>
        <el-col :span="18" class="info-col">
          <h3 class="admin-name">{{ adminData.name }}</h3>
          <el-tag type="danger" effect="dark" size="large">
            {{ getDisplayRole(adminData.roleName) }}
          </el-tag>
        </el-col>
      </el-row>

      <el-divider />

      <div class="detail-row">
        <span class="detail-label">Mã Admin/Nhân viên:</span>
        <span class="detail-value code-text">{{ adminData.code || 'AD001' }}</span>
      </div>
      <div class="detail-row">
        <span class="detail-label">Tên đăng nhập:</span>
        <span class="detail-value">{{ adminData.userName }}</span>
      </div>
      <div class="detail-row">
        <span class="detail-label">Email:</span>
        <span class="detail-value">{{ adminData.email }}</span>
      </div>

      <el-divider border-style="dashed" />

      <div class="detail-row">
        <span class="detail-label">Số điện thoại:</span>
        <span class="detail-value">{{ adminData.phoneNumber || '---' }}</span>
      </div>
      <div class="detail-row">
        <span class="detail-label">Ngày sinh:</span>
        <span class="detail-value">{{ formatDate(adminData.birthDate) }}</span>
      </div>
      <div class="detail-row">
        <span class="detail-label">Giới tính:</span>
        <span class="detail-value">
          <el-icon style="vertical-align: middle; margin-right: 5px">
            <component :is="adminData.gender ? Male : Female" />
          </el-icon>
          {{ adminData.gender ? 'Nam' : 'Nữ' }}
        </span>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button type="warning" @click="emit('change-password')">
          Đổi mật khẩu
        </el-button>
        <el-button type="primary" @click="emit('edit-profile')">
          Chỉnh sửa thông tin
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { defineProps, defineEmits } from 'vue';
import { Male, Female, UserFilled } from '@element-plus/icons-vue';




const props = defineProps({
  profileVisible: { type: Boolean, default: false },
  adminData: {
    type: Object,
    required: true,
    default: () => ({ id: null, name: '', roleName: '', code: '', userName: '', email: '', phoneNumber: '', birthDate: '', gender: true })
  },
  avatarUrl: { type: String, required: true },
});

const emit = defineEmits(['update:profileVisible', 'change-password', 'edit-profile']);

const closeDialog = (value) => {
  emit('update:profileVisible', value);
};




const getDisplayRole = (roleName) => {
  const name = (roleName || '').toUpperCase();
  if (name === 'ADMIN' || name === 'ADMINISTRATOR') {
    return 'Quản trị viên';
  }
  if (name === 'STAFF') {
    return 'Nhân viên';
  }
  return roleName;
};

const formatDate = (dateStr) => {
  if (!dateStr) return "";
  try {
    const date = new Date(dateStr);
    if (isNaN(date)) return "---";
    return date.toLocaleDateString("vi-VN");
  } catch (error) {
    return "---";
  }
};
</script>

<style scoped>



.profile-view {
  padding: 10px;
}
.profile-header {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}
.avatar-col {
  display: flex;
  justify-content: center;
  align-items: center;
}
.info-col {
  padding-left: 15px;
}
.admin-name {
  margin: 0 0 8px 0;
  font-size: 24px;
  font-weight: 700;
  color: #303133;
}
.detail-row {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12px;
  font-size: 15px;
}
.detail-label {
  color: #606266;
  font-weight: 500;
}
.detail-value {
  font-weight: 600;
  color: #303133;
}
.code-text {
  font-family: monospace;
  font-weight: 600;
  color: #f56c6c;
  background-color: #fef0f0;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 13px;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
