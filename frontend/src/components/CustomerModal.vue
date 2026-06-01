<template>
  <el-dialog
    v-model="dialogVisible"
    title="Quản lý Khách hàng"
    width="650px"
    :before-close="handleClose"
    align-center
    destroy-on-close
    class="customer-dialog"
  >
    <el-tabs v-model="currentTab" type="border-card" class="customer-tabs">
      <el-tab-pane label="Tìm Khách" name="search">
        <div class="tab-container">
          <div class="search-section">
            <el-input
              v-model="searchQuery"
              placeholder="Nhập SĐT hoặc Tên khách hàng..."
              clearable
              size="large"
              class="search-input mb-3"
              @input="debouncedSearch"
              @keyup.enter="handleSearch"
            >
              <template #prefix>
                <el-icon><Search /></el-icon>
              </template>
              <template #append>
                <el-button :loading="isLoading" @click="handleSearch">Tìm</el-button>
              </template>
            </el-input>

            <el-scrollbar height="340px" v-loading="isLoading" class="custom-scrollbar">
              <div v-if="searchResults.length > 0" class="results-list">
                <div
                  v-for="customer in searchResults"
                  :key="customer.id"
                  class="result-item"
                  @click="selectCustomer(customer)"
                >
                  <div class="info">
                    <div class="name">{{ customer.name }}</div>
                    <div class="sub-info">
                      <span class="phone"><el-icon><Iphone /></el-icon> {{ customer.phone }}</span>
                      <span class="address" v-if="customer.address">
                        <el-icon><Location /></el-icon> {{ customer.address }}
                      </span>
                    </div>
                  </div>
                  <el-button type="primary" size="small" round class="btn-select">Chọn</el-button>
                </div>
              </div>

              <div v-else class="empty-state">
                <el-empty
                  v-if="searchQuery && !isLoading"
                  description="Không tìm thấy khách hàng nào"
                  :image-size="120"
                />
                <el-empty
                  v-else
                  description="Nhập từ khóa để tìm kiếm"
                  :image-size="120"
                />
              </div>
            </el-scrollbar>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane label="Thêm Khách Mới" name="add">
        <div class="tab-container flex-center">
          <div class="add-section">
            <el-form
              ref="formRef"
              :model="newCustomer"
              :rules="rules"
              label-position="top"
              status-icon
              size="large"
            >
              <el-form-item label="Tên khách hàng" prop="name">
                <el-input v-model="newCustomer.name" placeholder="Ví dụ: Nguyễn Văn A" />
              </el-form-item>

              <el-form-item label="Số điện thoại" prop="phone">
                <el-input
                  v-model="newCustomer.phone"
                  placeholder="Ví dụ: 0912345678"
                  maxlength="10"
                  @input="newCustomer.phone = newCustomer.phone.replace(/\D/g, '')"
                />
              </el-form-item>

              <el-form-item label="Địa chỉ" prop="address">
                <el-input
                  v-model="newCustomer.address"
                  placeholder="Nhập địa chỉ (Không bắt buộc)"
                  type="textarea"
                  :rows="3"
                />
              </el-form-item>

              <div class="form-actions mt-4">
                <el-button @click="resetForm" size="large" round>Làm mới</el-button>
                <el-button type="primary" :loading="isSaving" @click="submitForm(formRef)" size="large" round class="btn-save">
                  Lưu & Chọn
                </el-button>
              </div>
            </el-form>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <AppModal ref="appModalRef" />
    <AppAlert ref="appAlertRef" />
  </el-dialog>
</template>

<script setup>
import { ref, reactive, computed } from 'vue';
import { Search, Iphone, Location } from '@element-plus/icons-vue';
import customerService from '@/services/CustomerService';
import AppModal from './AppModal.vue';
import AppAlert from './AppAlert.vue';
import _ from 'lodash';


const props = defineProps({
  isOpen: Boolean
});
const emit = defineEmits(['close', 'customer-selected']);


const currentTab = ref('search');
const searchQuery = ref('');
const searchResults = ref([]);
const isLoading = ref(false);
const isSaving = ref(false);

const appModalRef = ref(null);
const appAlertRef = ref(null);
const formRef = ref(null);

const newCustomer = reactive({
  name: '',
  phone: '',
  address: ''
});


const dialogVisible = computed({
  get: () => props.isOpen,
  set: (val) => {
    if (!val) emit('close');
  }
});


const validatePhone = (rule, value, callback) => {
  const phoneRegex = /^(0[3|5|7|8|9])+([0-9]{8})$/;
  if (value === '') {
    callback(new Error('Vui lòng nhập số điện thoại'));
  } else if (!phoneRegex.test(value)) {
    callback(new Error('Số điện thoại không hợp lệ (VN)'));
  } else {
    callback();
  }
};

const rules = reactive({
  name: [
    { required: true, message: 'Vui lòng nhập tên khách hàng', trigger: 'blur' },
    { min: 2, message: 'Tên phải có ít nhất 2 ký tự', trigger: 'blur' }
  ],
  phone: [
    { required: true, validator: validatePhone, trigger: 'blur' }
  ]
});


function handleClose() {
  emit('close');
}


const handleSearch = async () => {
  if (!searchQuery.value.trim()) {
    searchResults.value = [];
    return;
  }
  isLoading.value = true;
  try {
    const response = await customerService.searchCustomers(searchQuery.value);
    searchResults.value = response.data;
  } catch (error) {
    console.error("Search Error:", error);
    appAlertRef.value?.show('Lỗi', 'Không thể tìm kiếm khách hàng.', 'error');
  } finally {
    isLoading.value = false;
  }
};

const debouncedSearch = _.debounce(handleSearch, 400);


async function selectCustomer(customer) {
  const confirmed = await appModalRef.value.show(
    'Xác nhận',
    `Bạn muốn chọn khách hàng: ${customer.name}?`,
    true
  );

  if (confirmed) {
    emit('customer-selected', customer);
    appAlertRef.value?.show('Thành công', `Đã chọn: ${customer.name}`, 'success');
    handleClose();
  }
}


const submitForm = async (formEl) => {
  if (!formEl) return;

  await formEl.validate(async (valid) => {
    if (valid) {
      isSaving.value = true;
      try {
        const response = await customerService.addCustomer({ ...newCustomer });
        const addedCustomer = response.data;

        formEl.resetFields();
        
        currentTab.value = 'search';
        searchQuery.value = addedCustomer.phone;
        searchResults.value = [addedCustomer]; 

        appAlertRef.value?.show('Thành công', 'Thêm khách hàng thành công', 'success');

        
        emit('customer-selected', addedCustomer);
        handleClose();

      } catch (error) {
        console.error("Add Error:", error);
        appAlertRef.value?.show('Lỗi', 'Thêm thất bại. SĐT có thể đã tồn tại.', 'error');
      } finally {
        isSaving.value = false;
      }
    }
  });
};

const resetForm = () => {
  if (formRef.value) formRef.value.resetFields();
};
</script>

<style scoped>

.customer-dialog :deep(.el-dialog) {
  border-radius: 12px; 
  overflow: hidden;
}
.customer-dialog :deep(.el-dialog__header) {
  margin-right: 0;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}
.customer-dialog :deep(.el-dialog__body) {
  padding: 0 !important; 
}


.customer-tabs {
  border: none;
  box-shadow: none;
}
.customer-tabs :deep(.el-tabs__content) {
  padding: 20px;
  height: 420px; 
  box-sizing: border-box;
}
.tab-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}
.flex-center {
  justify-content: center; 
}


:deep(.el-input__wrapper) {
  border-radius: 12px; 
  box-shadow: 0 0 0 1px #dcdfe6 inset;
}
:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 1px #409eff inset;
}
:deep(.el-button) {
  border-radius: 12px; 
}
:deep(.el-button.is-round) {
  border-radius: 12px;
}


.results-list {
  padding-right: 8px;
}
.result-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 16px;
  margin-bottom: 8px;
  border: 1px solid #f0f2f5;
  border-radius: 12px; 
  background-color: #fff;
  cursor: pointer;
  transition: all 0.2s;
}
.result-item:hover {
  background-color: #ecf5ff;
  border-color: #c6e2ff;
  transform: translateY(-1px);
}

.info .name {
  font-weight: 700;
  color: #303133;
  font-size: 15px;
  margin-bottom: 4px;
}
.sub-info {
  display: flex;
  gap: 12px;
  font-size: 13px;
  color: #606266;
}
.sub-info span {
  display: flex;
  align-items: center;
  gap: 4px;
}


.add-section {
  width: 100%;
  max-width: 400px; 
  margin: 0 auto;
}
.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}
.btn-save {
  min-width: 120px;
}


.custom-scrollbar :deep(.el-scrollbar__bar.is-vertical) {
  width: 6px;
}
.mb-3 { margin-bottom: 12px; }
.mt-4 { margin-top: 16px; }
.empty-state {
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
}
</style>
