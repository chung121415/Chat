<template>
  <div class="page-container">
    <el-card shadow="always" class="main-card">

      <div class="header-row">
        <h2 class="page-title">THÊM MÀU SẮC MỚI</h2>
        <div class="header-actions">
          <el-button @click="cancel" size="large">Hủy bỏ</el-button>
          <el-button type="primary" @click="submitForm(ruleFormRef)" size="large" :loading="isSaving">
            <el-icon style="margin-right: 5px"><Check /></el-icon> Lưu màu
          </el-button>
        </div>
      </div>

      <el-form
        ref="ruleFormRef"
        :model="color"
        :rules="rules"
        label-position="top"
        size="large"
        status-icon
      >
        <el-row :gutter="40">
          <el-col :span="14" class="col-left">
            <div class="section-header">Thông tin màu sắc</div>

            <el-form-item label="Tên màu" prop="name">
              <el-input
                v-model="color.name"
                placeholder="Ví dụ: Đen, Xanh Navy..."
                clearable
                maxlength="50"
                show-word-limit
                @keydown.enter.prevent="submitForm(ruleFormRef)"
              />
            </el-form-item>

            <el-form-item label="Mã màu (Hex)" prop="code">
              <div class="color-input-group">
                <el-color-picker
                  v-model="color.code"
                  @active-change="(val) => color.code = val"
                />
                <el-input
                  v-model="color.code"
                  placeholder="#000000"
                  style="flex: 1"
                  maxlength="7"
                  @input="val => color.code = val.toUpperCase()"
                  @keydown.enter.prevent="submitForm(ruleFormRef)"
                />
              </div>
            </el-form-item>
          </el-col>

          <el-col :span="10">
            <div class="section-header">Xem trước hiển thị</div>
            <div class="preview-box">
              <div class="preview-tag" :style="{ borderColor: color.code || '#dcdfe6' }">
                <span class="preview-dot" :style="{ backgroundColor: color.code || '#ccc' }"></span>
                <span class="preview-text">{{ color.name || 'Tên màu' }}</span>
              </div>
            </div>
            <div class="preview-hint">
              Đây là cách màu sắc sẽ hiển thị trên bộ lọc và chi tiết sản phẩm.
            </div>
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
import { useRouter } from 'vue-router';
import { Check } from '@element-plus/icons-vue';
import colorService from '@/services/ColorService.js';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();
const ruleFormRef = ref(null);
const confirmDialog = ref(null);
const alertDialog = ref(null);

const isSaving = ref(false);
const color = reactive({
  name: '',
  code: '#409EFF'
});


const existingColors = ref([]);


onMounted(async () => {
  try {
    
    
    const response = await colorService.getAllColors({ pageSize: 1000, limit: 1000 });

    
    if (response.data && Array.isArray(response.data.content)) {
      existingColors.value = response.data.content;
    } else if (Array.isArray(response.data)) {
      existingColors.value = response.data;
    } else {
      existingColors.value = [];
    }

    console.log("Danh sách check trùng:", existingColors.value);
  } catch (error) {
    console.error("Lỗi tải danh sách màu:", error);
  }
});


const validateColorName = (rule, value, callback) => {
  if (!value) return callback(new Error('Vui lòng nhập tên màu'));

  const cleanName = value.trim();
  if (cleanName.length === 0) return callback(new Error('Tên không được chỉ chứa khoảng trắng'));

  
  const isDuplicate = existingColors.value.some(c => c.name.toLowerCase() === cleanName.toLowerCase());

  if (isDuplicate) {
    return callback(new Error(`Tên màu "${cleanName}" đã tồn tại!`));
  }

  callback();
};

const validateColorCode = (rule, value, callback) => {
  if (!value) return callback(new Error('Vui lòng chọn mã màu'));

  
  const isDuplicate = existingColors.value.some(c => c.code.toLowerCase() === value.toLowerCase());

  if (isDuplicate) {
    const dup = existingColors.value.find(c => c.code.toLowerCase() === value.toLowerCase());
    return callback(new Error(`Mã màu này đang thuộc về màu "${dup.name}"`));
  }

  callback();
};

const rules = reactive({
  name: [
    { required: true, validator: validateColorName, trigger: 'blur' },
    { min: 2, message: 'Tên màu phải có ít nhất 2 ký tự', trigger: 'blur' }
  ],
  code: [
    { required: true, validator: validateColorCode, trigger: 'change' }
  ]
});


const submitForm = async (formEl) => {
  if (!formEl) return;

  await formEl.validate(async (valid) => {
    if (valid) {
      
      const nameExists = existingColors.value.some(c => c.name.toLowerCase() === color.name.trim().toLowerCase());
      if (nameExists) {
        alertDialog.value.show('Tên màu này đã tồn tại!', 'Lỗi trùng lặp', 'error');
        return;
      }

      const isConfirmed = await confirmDialog.value.show('Bạn có chắc chắn muốn thêm màu này không?', 'Xác nhận');
      if (isConfirmed) await saveColor();
    } else {
      alertDialog.value.show('Dữ liệu không hợp lệ (Tên hoặc Mã bị trùng).', 'Lỗi Validate', 'error');
    }
  });
};

const saveColor = async () => {
  isSaving.value = true;
  try {
    await colorService.createColor({
      name: color.name.trim(),
      code: color.code
    });

    await alertDialog.value.show(`Đã thêm màu "${color.name}" thành công!`, 'Thành công', 'success');
    router.push({ name: 'AdminColorList' });

  } catch (error) {
    console.error('Lỗi:', error);
    
    if (error.response && (error.response.status === 409 || error.response.status === 500)) {
      alertDialog.value.show('Màu này đã tồn tại trong hệ thống!', 'Lỗi trùng lặp', 'error');
    } else {
      alertDialog.value.show('Lỗi hệ thống khi lưu.', 'Lỗi', 'error');
    }
  } finally {
    isSaving.value = false;
  }
};

const cancel = async () => {
  if (color.name) {
    const confirmExit = await confirmDialog.value.show('Dữ liệu chưa lưu sẽ bị mất. Thoát?', 'Cảnh báo');
    if (confirmExit) router.push({ name: 'AdminColorList' });
  } else {
    router.push({ name: 'AdminColorList' });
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

:deep(.el-input__inner), :deep(.el-button), :deep(.el-form-item__label) {
  font-family: 'Roboto', sans-serif !important;
  font-size: 15px !important;
}

.main-card {
  border-radius: 8px; border: none; box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05); background: #fff; padding: 20px;
}

.header-row {
  display: flex; justify-content: space-between; align-items: center; margin-bottom: 30px; padding-bottom: 20px; border-bottom: 1px solid #ebeef5;
}

.page-title {
  font-size: 34px; font-weight: 700; color: #1a1a1a; margin: 0; text-transform: uppercase; letter-spacing: -0.5px;
}

.header-actions { display: flex; gap: 12px; }

.section-header {
  font-size: 18px; font-weight: 600; color: #303133; margin-bottom: 20px;
}

.col-left {
  border-right: 1px solid #ebeef5; padding-right: 40px !important;
}

.color-input-group { display: flex; gap: 12px; align-items: center; }

:deep(.el-color-picker__trigger) {
  width: 42px; height: 42px; border-radius: 4px; border: 1px solid #dcdfe6;
}

:deep(.el-form-item__label) {
  font-weight: 600 !important; color: #303133 !important; margin-bottom: 8px !important;
}

.preview-box {
  background-color: #f9fafb; border-radius: 8px; height: 140px; display: flex; align-items: center; justify-content: center; border: 1px dashed #dcdfe6;
}

.preview-tag {
  display: flex; align-items: center; padding: 8px 20px; border: 1px solid; border-radius: 24px; background-color: #fff; gap: 10px; box-shadow: 0 4px 6px rgba(0,0,0,0.05);
}

.preview-dot { width: 20px; height: 20px; border-radius: 50%; border: 1px solid rgba(0,0,0,0.1); }
.preview-text { font-weight: 600; color: #303133; font-size: 15px; }
.preview-hint { margin-top: 12px; font-size: 13px; color: #909399; font-style: italic; }

:deep(.el-form-item.is-success .el-input__validateIcon) { color: #67c23a !important; font-weight: bold; }
:deep(.el-form-item.is-success .el-input__wrapper) { box-shadow: 0 0 0 1px #67c23a inset !important; }
</style>
