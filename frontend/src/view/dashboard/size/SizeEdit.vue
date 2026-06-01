<template>
  <div class="page-container" v-loading.fullscreen.lock="isLoading">
    
    <el-card shadow="always" class="main-card">

      
      <div class="header-row">
        <h2 class="page-title">CHỈNH SỬA KÍCH CỠ</h2>
        <div class="header-actions">
          <el-button @click="cancel" size="large">Hủy bỏ</el-button>
          <el-button type="primary" @click="submitForm(ruleFormRef)" size="large" :loading="isSaving">
            <el-icon style="margin-right: 5px"><Check /></el-icon> Lưu thay đổi
          </el-button>
        </div>
      </div>

      
      <el-form
        ref="ruleFormRef"
        :model="size"
        :rules="rules"
        label-position="top"
        size="large"
        status-icon
        @submit.prevent
        style="margin-top: 20px;"
      >
        <el-row>
          <el-col :span="12">
            <el-form-item label="Tên kích cỡ" prop="name">
              <el-input
                v-model="size.name"
                placeholder="Ví dụ: S, M, L, XL, 29, 30..."
                clearable
                maxlength="5"
                show-word-limit
                @keydown.enter.prevent="submitForm(ruleFormRef)"
              />
              <div class="form-hint">Tên kích cỡ tối đa 5 ký tự, không chứa ký tự đặc biệt.</div>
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
import sizeService from '@/services/SizeService.js';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();
const route = useRoute();
const sizeId = Number(route.params.id); 

const ruleFormRef = ref(null);
const confirmDialog = ref(null);
const alertDialog = ref(null);


const isLoading = ref(true);
const isSaving = ref(false);
const size = reactive({
  id: null,
  name: ''
});
const existingSizes = ref([]); 


onMounted(async () => {
  if (sizeId) {
    await fetchData();
  } else {
    alertDialog.value.show('Không tìm thấy ID kích cỡ.', 'Lỗi', 'error');
    router.push({ name: 'AdminSizeList' });
  }
});



const fetchData = async () => {
  try {
    
    const [detailRes, listRes] = await Promise.all([
      sizeService.getSizeById(sizeId),
      sizeService.getAllSizes()
    ]);

    
    size.id = detailRes.data.id;
    size.name = detailRes.data.name;

    
    
    if (listRes.data && Array.isArray(listRes.data.content)) {
      existingSizes.value = listRes.data.content;
    } else if (Array.isArray(listRes.data)) {
      existingSizes.value = listRes.data;
    } else {
      existingSizes.value = [];
    }

  } catch (error) {
    console.error("Lỗi tải dữ liệu:", error);
    alertDialog.value.show('Không tìm thấy kích cỡ hoặc lỗi kết nối.', 'Lỗi', 'error');
    router.push({ name: 'AdminSizeList' });
  } finally {
    isLoading.value = false;
  }
};


const validateName = (rule, value, callback) => {
  if (!value) {
    return callback(new Error('Vui lòng nhập tên kích cỡ'));
  }

  const cleanName = value.trim();

  
  if (cleanName.length === 0) {
    return callback(new Error('Tên không được chỉ chứa khoảng trắng'));
  }

  
  const regex = /^[a-zA-Z0-9]+$/;
  if (!regex.test(cleanName)) {
    return callback(new Error('Chỉ cho phép chữ cái và số (Không khoảng trắng, không ký tự đặc biệt)'));
  }

  
  if (cleanName.length > 5) {
    return callback(new Error('Tên kích cỡ tối đa 5 ký tự'));
  }

  
  
  const isDuplicate = existingSizes.value.some(s =>
    s.id !== sizeId && 
    s.name.toLowerCase() === cleanName.toLowerCase()
  );

  if (isDuplicate) {
    return callback(new Error(`Kích cỡ "${cleanName.toUpperCase()}" đã tồn tại!`));
  }

  callback();
};

const rules = reactive({
  name: [
    { required: true, validator: validateName, trigger: 'blur' }
  ]
});



const submitForm = async (formEl) => {
  if (!formEl) return;

  await formEl.validate(async (valid) => {
    if (valid) {
      const isConfirmed = await confirmDialog.value.show(
        'Bạn có chắc chắn muốn lưu thay đổi này không?',
        'Xác nhận cập nhật'
      );

      if (isConfirmed) {
        await updateSize();
      }
    } else {
      alertDialog.value.show('Vui lòng kiểm tra lại thông tin nhập liệu.', 'Lỗi Validate', 'error');
    }
  });
};

const updateSize = async () => {
  isSaving.value = true;
  try {
    
    await sizeService.updateSize(sizeId, { name: size.name.trim().toUpperCase() });

    await alertDialog.value.show('Cập nhật kích cỡ thành công!', 'Thành công', 'success');
    router.push({ name: 'AdminSizeList' });

  } catch (error) {
    console.error('Lỗi:', error);

    
    if (error.response && error.response.status === 409) {
      alertDialog.value.show('Tên kích cỡ này đã tồn tại!', 'Lỗi trùng lặp', 'error');
    } else {
      alertDialog.value.show('Đã xảy ra lỗi khi cập nhật.', 'Lỗi hệ thống', 'error');
    }
  } finally {
    isSaving.value = false;
  }
};

const cancel = async () => {
  const confirmExit = await confirmDialog.value.show('Hủy bỏ thay đổi và quay lại?', 'Cảnh báo');
  if (confirmExit) router.push({ name: 'AdminSizeList' });
};
</script>

<style scoped>

@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.page-container {
  padding: 24px;
  background-color: #EFECE3;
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

.form-hint {
  font-size: 13px;
  color: #909399;
  margin-top: 5px;
  font-style: italic;
}


:deep(.el-form-item.is-success .el-input__validateIcon) {
  color: #67c23a !important;
  font-weight: bold;
}
:deep(.el-form-item.is-success .el-input__wrapper) {
  box-shadow: 0 0 0 1px #67c23a inset !important;
}
</style>
