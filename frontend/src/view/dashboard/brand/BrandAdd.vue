<template>
  <div class="page-container">
    <el-card shadow="always" class="main-card">

      <div class="header-row">
        <h2 class="page-title">THÊM THƯƠNG HIỆU MỚI</h2>
        <div class="header-actions">
          <el-button @click="cancel" size="large">Hủy bỏ</el-button>
          <el-button type="primary" @click="submitForm(ruleFormRef)" size="large" :loading="isSaving">
            <el-icon style="margin-right: 5px"><Check /></el-icon> Lưu thương hiệu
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
                v-model.trim="brand.name"
                placeholder="Ví dụ: Nike, Adidas, Gucci..."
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
import { ref, reactive } from 'vue';
import { useRouter } from 'vue-router';
import { Check } from '@element-plus/icons-vue';
import brandService from '@/services/BrandService.js';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();
const ruleFormRef = ref(null);
const confirmDialog = ref(null);
const alertDialog = ref(null);


const isSaving = ref(false);
const brand = reactive({
  name: ''
});


const rules = reactive({
  name: [
    { required: true, message: 'Vui lòng nhập tên thương hiệu', trigger: 'blur' },
    { min: 2, message: 'Tên thương hiệu phải có ít nhất 2 ký tự', trigger: 'blur' }
  ]
});



const submitForm = async (formEl) => {
  if (!formEl) return;

  await formEl.validate(async (valid) => {
    if (valid) {
      const isConfirmed = await confirmDialog.value.show(
        'Bạn có chắc chắn muốn thêm thương hiệu này không?',
        'Xác nhận thêm mới'
      );

      if (isConfirmed) {
        await saveBrand();
      }
    } else {
      alertDialog.value.show('Vui lòng kiểm tra lại thông tin nhập liệu.', 'Lỗi Validate', 'error');
    }
  });
};

const saveBrand = async () => {
  isSaving.value = true;
  try {
    await brandService.createBrand({ name: brand.name.trim() });

    await alertDialog.value.show(`Đã thêm thương hiệu "${brand.name}" thành công!`, 'Thành công', 'success');
    router.push({ name: 'AdminBrandList' });

  } catch (error) {
    console.error('Lỗi:', error);

    if (error.response && error.response.status === 409) {
      alertDialog.value.show('Tên thương hiệu này đã tồn tại!', 'Lỗi trùng lặp', 'error');
    } else {
      alertDialog.value.show('Đã xảy ra lỗi khi thêm thương hiệu.', 'Lỗi hệ thống', 'error');
    }
  } finally {
    isSaving.value = false;
  }
};

const cancel = async () => {
  if (brand.name) {
    const confirmExit = await confirmDialog.value.show('Dữ liệu chưa lưu sẽ bị mất. Bạn có muốn thoát?', 'Cảnh báo');
    if (confirmExit) router.push({ name: 'AdminBrandList' });
  } else {
    router.push({ name: 'AdminBrandList' });
  }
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
