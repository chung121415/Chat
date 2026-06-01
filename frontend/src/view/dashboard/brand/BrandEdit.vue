<template>
  <div class="page-container" v-loading.fullscreen.lock="isLoading">
    <el-card shadow="always" class="main-card">

      <div class="header-row">
        <h2 class="page-title">CHỈNH SỬA THƯƠNG HIỆU</h2>
        <div class="header-actions">
          <el-button @click="cancel" size="large">Hủy bỏ</el-button>
          <el-button type="primary" @click="submitForm(ruleFormRef)" size="large" :loading="isSaving">
            <el-icon style="margin-right: 5px"><Check /></el-icon> Lưu thay đổi
          </el-button>
        </div>
      </div>

      <el-form
        ref="ruleFormRef"
        :model="brand"
        :rules="rules"
        label-position="top"
        size="large"
        status-icon
        @submit.prevent
        style="margin-top: 20px;"
      >
        <el-row>
          <el-col :span="12">
            <el-form-item label="Tên thương hiệu" prop="name">
              <el-input
                v-model="brand.name"
                placeholder="Ví dụ: Nike, Adidas..."
                clearable
                maxlength="100"
                show-word-limit
              />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <AppModal ref="confirmDialog" />
    <AppAlert ref="alertDialog" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { Check } from '@element-plus/icons-vue';
import brandService from '@/services/BrandService.js';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();
const route = useRoute();
const brandId = route.params.id;

const ruleFormRef = ref(null);
const confirmDialog = ref(null);
const alertDialog = ref(null);


const isLoading = ref(true);
const isSaving = ref(false);
const brand = reactive({
  id: null,
  name: ''
});


const validateName = (rule, value, callback) => {
  if (!value) {
    return callback(new Error('Tên thương hiệu không được để trống'));
  }
  if (value.trim().length === 0) {
    return callback(new Error('Tên thương hiệu không được chỉ chứa khoảng trắng'));
  }
  if (value.trim().length < 2) {
    return callback(new Error('Tên thương hiệu phải có ít nhất 2 ký tự'));
  }
  callback();
};

const rules = reactive({
  name: [
    { validator: validateName, trigger: 'blur' }
  ]
});


onMounted(() => {
  fetchBrandData();
});



const fetchBrandData = async () => {
  try {
    const response = await brandService.getBrandById(brandId);
    brand.id = response.data.id;
    brand.name = response.data.name;
  } catch (error) {
    console.error("Lỗi tải dữ liệu:", error);
    alertDialog.value.show('Không tìm thấy thương hiệu hoặc lỗi kết nối.', 'Lỗi', 'error');
    router.push({ name: 'AdminBrandList' });
  } finally {
    isLoading.value = false;
  }
};

const submitForm = async (formEl) => {
  if (!formEl) return;

  await formEl.validate(async (valid) => {
    if (valid) {
      const isConfirmed = await confirmDialog.value.show(
        'Bạn có chắc chắn muốn lưu thay đổi này không?',
        'Xác nhận cập nhật'
      );

      if (isConfirmed) {
        await updateBrand();
      }
    } else {
      alertDialog.value.show('Vui lòng kiểm tra lại tên thương hiệu.', 'Lỗi Validate', 'error');
    }
  });
};

const updateBrand = async () => {
  isSaving.value = true;
  try {
    
    await brandService.updateBrand(brandId, { name: brand.name.trim() });

    await alertDialog.value.show('Cập nhật thương hiệu thành công!', 'Thành công', 'success');
    router.push({ name: 'AdminBrandList' });

  } catch (error) {
    console.error('Lỗi:', error);

    
    if (error.response && error.response.status === 409) {
      alertDialog.value.show('Tên thương hiệu này đã tồn tại!', 'Lỗi trùng lặp', 'error');
    } else {
      alertDialog.value.show('Đã xảy ra lỗi khi cập nhật.', 'Lỗi hệ thống', 'error');
    }
  } finally {
    isSaving.value = false;
  }
};

const cancel = async () => {
  const confirmExit = await confirmDialog.value.show('Hủy bỏ thay đổi và quay lại?', 'Cảnh báo');
  if (confirmExit) router.push({ name: 'AdminBrandList' });
};
</script>

<style scoped>

@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.page-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
  font-family: 'Roboto', sans-serif !important;
}


:deep(.el-input__inner),
:deep(.el-button),
:deep(.el-form-item__label),
:deep(.el-form-item__error) {
  font-family: 'Roboto', sans-serif !important;
  font-size: 15px !important;
}


.main-card {
  border-radius: 8px;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  background: #fff;
  padding: 10px;
}


.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5;
}

.page-title {
  font-size: 34px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
  text-transform: uppercase;
  letter-spacing: -0.5px;
}

.header-actions {
  display: flex;
  gap: 12px;
}

:deep(.el-form-item__label) {
  font-weight: 600 !important;
  color: #303133 !important;
  margin-bottom: 6px !important;
}


:deep(.el-form-item.is-success .el-input__validateIcon) {
  color: #67c23a !important;
  font-weight: bold;
}
:deep(.el-form-item.is-success .el-input__wrapper) {
  box-shadow: 0 0 0 1px #67c23a inset !important;
}
</style>
