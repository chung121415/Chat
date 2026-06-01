<template>
  <el-dialog
    :model-value="modelValue"
    @update:modelValue="updateVisible"
    :title="dialogTitle"
    width="650px"
    align-center
    destroy-on-close
    class="voucher-modal-dialog"
  >
    <div class="modal-body-scrollable">
      <el-form ref="voucherFormRef" :model="form" :rules="rules" label-position="top">

        <h3 class="section-header">THÔNG TIN CHUNG</h3>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Tên Voucher" prop="name">
              <el-input v-model="form.name" placeholder="Vd: Tri ân khách hàng" :disabled="isViewOnly" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Mã Voucher" prop="code">
              <el-input v-model="form.code" placeholder="Vd: KM2026" :disabled="isViewOnly || isEditMode" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="Mô tả" prop="description">
          <el-input v-model="form.description" type="textarea" :rows="2" :disabled="isViewOnly" />
        </el-form-item>

        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Ngày bắt đầu" prop="startDate">
              <el-date-picker v-model="form.startDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" :disabled="isViewOnly" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Ngày kết thúc" prop="endDate">
              <el-date-picker v-model="form.endDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" :disabled="isViewOnly" />
            </el-form-item>
          </el-col>
        </el-row>

        <h3 class="section-header">GIÁ TRỊ & ĐIỀU KIỆN</h3>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Loại giảm giá" prop="discountType">
              <el-select v-model="form.discountType" style="width: 100%" :disabled="isViewOnly" @change="clearDiscountValidate">
                <el-option label="Phần trăm (%)" value="percent" />
                <el-option label="Số tiền (VNĐ)" value="fixed" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Giá trị giảm" prop="discountValue">
              <el-input-number 
                v-model="form.discountValue" 
                :controls="false" 
                style="width: 100%" 
                :disabled="isViewOnly"
                :formatter="discountFormatter"
                :parser="discountParser"
                :min="0"
              />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="20">
          <el-col :span="12" v-if="form.discountType === 'percent'">
            <el-form-item label="Giảm tối đa (VNĐ)" prop="maxDiscountAmount">
              <el-input-number v-model="form.maxDiscountAmount" :min="0" :controls="false" style="width: 100%" :disabled="isViewOnly" />
            </el-form-item>
          </el-col>
          <el-col :span="form.discountType === 'percent' ? 12 : 24">
            <el-form-item label="Đơn hàng tối thiểu (VNĐ)" prop="minOrderAmount">
              <el-input-number v-model="form.minOrderAmount" :min="0" :controls="false" style="width: 100%" :disabled="isViewOnly" />
            </el-form-item>
          </el-col>
        </el-row>

        <h3 class="section-header">GIỚI HẠN SỬ DỤNG</h3>
        <el-row :gutter="20">
          <el-col :span="24">
            <el-form-item label="Tổng số lượng phát hành" prop="quantity">
              <el-input-number v-model="form.quantity" placeholder="Để trống = Không giới hạn" :min="1" :controls="false" style="width: 100%" :disabled="isViewOnly" />
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button v-if="isViewOnly" @click="closeModal" type="info">Đóng</el-button>
        <template v-else>
          <el-button @click="closeModal">Hủy</el-button>
          <el-button type="primary" @click="handleSave" :loading="isSaving">Lưu Voucher</el-button>
        </template>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue';
import axios from 'axios';
import { ElMessage } from 'element-plus';

const props = defineProps({
  modelValue: Boolean,
  voucherData: Object,
  isViewOnly: Boolean
});
const emit = defineEmits(['update:modelValue', 'close', 'save-success', 'save-error']);

const API_URL = "http://localhost:8080/api/voucher";
const isSaving = ref(false);
const voucherFormRef = ref(null);

const initialFormData = {
  code: '', name: '', description: '', discountType: 'percent', discountValue: 0,
  maxDiscountAmount: null, minOrderAmount: 0, startDate: '', endDate: '',
  quantity: null, limitPerCustomer: 1, status: 1
};

const form = ref({ ...initialFormData });
const isEditMode = computed(() => !!props.voucherData);
const dialogTitle = computed(() => props.isViewOnly ? 'Chi tiết' : (isEditMode.value ? 'Cập nhật' : 'Thêm mới'));


const discountFormatter = (value) => {
  if (value === null || value === undefined || value === '') return '';
  if (form.value.discountType === 'percent') {
    return `${value}%`;
  } else {
    return `${value}`.replace(/\B(?=(\d{3})+(?!\d))/g, ',') + ' ₫';
  }
};

const discountParser = (value) => {
  if (value === null || value === undefined || value === '') return '';
  if (form.value.discountType === 'percent') {
    return value.toString().replace('%', '');
  } else {
    return value.toString().replace(/\s?₫/g, '').replace(/,/g, '');
  }
};


const validateDiscountValue = (rule, value, callback) => {
  if (value === null || value === undefined || value === '') {
    return callback(new Error('Giá trị giảm không được để trống'));
  }

  if (form.value.discountType === 'percent') {
    if (value < 0 || value > 50) {
      callback(new Error('Giảm theo % phải từ 0% đến 50%'));
    } else {
      callback();
    }
  } else if (form.value.discountType === 'fixed') {
    if (value < 0 || value > 500000) {
      callback(new Error('Giảm tiền mặt phải từ 0đ đến 500,000đ'));
    } else {
      callback();
    }
  } else {
    callback();
  }
};

const validateEndDate = (rule, value, callback) => {
  if (!value) {
    return callback(new Error('Chọn ngày kết thúc'));
  }
  if (form.value.startDate && new Date(value) < new Date(form.value.startDate)) {
    callback(new Error('Ngày kết thúc phải sau hoặc bằng ngày bắt đầu'));
  } else {
    callback();
  }
};

const validateMaxDiscountAmount = (rule, value, callback) => {
  if (form.value.discountType === 'percent') {
    if (value === null || value === undefined || value === '') {
      return callback(new Error('Vui lòng nhập giảm tối đa'));
    }
    if (value <= 0) {
      return callback(new Error('Giảm tối đa phải lớn hơn 0'));
    }
  }
  callback();
};

const validateMinOrderAmount = (rule, value, callback) => {
  if (value === null || value === undefined || value === '') {
    return callback(new Error('Vui lòng nhập đơn hàng tối thiểu'));
  }
  if (value < 0) {
    return callback(new Error('Đơn hàng tối thiểu không được âm'));
  }
  callback();
};

const validateQuantity = (rule, value, callback) => {
  if (value !== null && value !== undefined && value !== '') {
    if (value < 1) {
      return callback(new Error('Số lượng phát hành phải từ 1 trở lên'));
    }
  }
  callback();
};

const rules = {
  name: [{ required: true, message: 'Tên voucher không được để trống', trigger: 'blur' }],
  code: [{ required: true, message: 'Mã voucher không được để trống', trigger: 'blur' }],
  discountValue: [{ validator: validateDiscountValue, trigger: ['blur', 'change'] }],
  startDate: [{ required: true, message: 'Chọn ngày bắt đầu', trigger: 'change' }],
  endDate: [{ required: true, validator: validateEndDate, trigger: 'change' }],
  maxDiscountAmount: [{ validator: validateMaxDiscountAmount, trigger: ['blur', 'change'] }],
  minOrderAmount: [{ validator: validateMinOrderAmount, trigger: ['blur', 'change'] }],
  quantity: [{ validator: validateQuantity, trigger: ['blur', 'change'] }]
};


const clearDiscountValidate = () => {
  if (voucherFormRef.value) {
    voucherFormRef.value.validateField('discountValue');
  }
};

watch(() => props.voucherData, (newVal) => {
  if (newVal) {
    form.value = { ...newVal,
      startDate: newVal.startDate?.split('T')[0],
      endDate: newVal.endDate?.split('T')[0]
    };
  } else {
    form.value = { ...initialFormData, startDate: new Date().toISOString().split('T')[0] };
  }
}, { immediate: true });

const updateVisible = (val) => emit('update:modelValue', val);
const closeModal = () => emit('update:modelValue', false);

const handleSave = async () => {
  if (!voucherFormRef.value) return;

  await voucherFormRef.value.validate(async (valid) => {
    if (!valid) return;
    isSaving.value = true;
    try {
      const payload = {
        ...form.value,
        limitPerCustomer: 1,
        voucherCustomers: []
      };
      if (isEditMode.value) await axios.put(`${API_URL}/${props.voucherData.id}`, payload);
      else await axios.post(API_URL, payload);
      emit('save-success');
    } catch (error) {
      emit('save-error', error.response?.data?.message || 'Lỗi lưu dữ liệu');
    } finally { isSaving.value = false; }
  });
};
</script>

<style scoped>
.modal-body-scrollable { max-height: 70vh; overflow-y: auto; padding: 0 20px; }
.section-header { font-size: 14px; color: #4f46e5; font-weight: 700; margin: 15px 0 10px; border-bottom: 2px solid #eef2ff; }
.text-muted { font-size: 12px; color: #909399; }
</style>
