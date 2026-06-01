<template>
  <div class="page-container">
    <el-card shadow="always" class="main-card">

      
      <div class="header-row">
        <h2 class="page-title">QUẢN LÝ KHÁCH HÀNG</h2>
        <div class="header-actions">
          <el-button
            type="primary"
            size="large"
            @click="openCreateForm"
          >
            <el-icon style="margin-right: 5px"><Plus /></el-icon> Thêm khách hàng
          </el-button>
        </div>
      </div>

      
      <div class="filter-section">
        <el-row :gutter="15">
          
          <el-col :span="6">
            <span class="filter-label">Từ khóa</span>
            <el-input
              v-model="searchQuery"
              placeholder="Tìm tên, mã, email..."
              clearable
              size="large"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
          </el-col>

          
          <el-col :span="4">
            <span class="filter-label">Số điện thoại</span>
            <el-input
              v-model="filterPhone"
              placeholder="Nhập SĐT..."
              clearable
              size="large"
            >
              <template #prefix><el-icon><Phone /></el-icon></template>
            </el-input>
          </el-col>

          
          <el-col :span="4">
            <span class="filter-label">Giới tính</span>
            <el-select
              v-model="filterGender"
              placeholder="Tất cả"
              style="width: 100%"
              size="large"
              clearable
            >
              
              <el-option label="Tất cả" :value="''" />
              <el-option label="Nam" :value="1" />
              <el-option label="Nữ" :value="0" />
            </el-select>
          </el-col>

          
          <el-col :span="4">
            <span class="filter-label">Trạng thái</span>
            <el-select
              v-model="filterStatus"
              placeholder="Tất cả"
              style="width: 100%"
              size="large"
              clearable
            >
              <el-option label="Tất cả" :value="''" />
              <el-option label="Đang hoạt động" :value="1" />
              <el-option label="Ngừng hoạt động" :value="0" />
            </el-select>
          </el-col>

          
          <el-col :span="6" style="display: flex; align-items: flex-end;">
            <el-button icon="RefreshRight" circle @click="resetFilters" title="Đặt lại bộ lọc" size="large" />
          </el-col>
        </el-row>
      </div>

      
      <el-table
        :data="paginatedCustomers"
        style="width: 100%; margin-top: 15px;"
        v-loading="loadingData"
        border
        stripe
        header-cell-class-name="table-header-custom"
        size="large"
        empty-text="Không tìm thấy khách hàng nào"
      >
        <el-table-column label="STT" width="70" align="center">
          <template #default="{ $index }">
            {{ (currentPage - 1) * pageSize + $index + 1 }}
          </template>
        </el-table-column>

        <el-table-column label="MÃ KH" width="120" align="center" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="code-text">{{ row.code || '---' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="TÊN KHÁCH HÀNG" min-width="180" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="name-text">{{ row.name }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="phone" label="SỐ ĐIỆN THOẠI" width="140" align="center" />

        <el-table-column prop="email" label="EMAIL" min-width="200" show-overflow-tooltip />

        
        <el-table-column label="GIỚI TÍNH" width="110" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.gender === 1 ? 'primary' : 'danger'"
              effect="plain"
              round
              size="small"
            >
              <el-icon style="margin-right: 3px; vertical-align: middle;">
                <component :is="row.gender === 1 ? Male : Female" />
              </el-icon>
              {{ row.gender === 1 ? 'Nam' : 'Nữ' }}
            </el-tag>
          </template>
        </el-table-column>

        
        <el-table-column label="TRẠNG THÁI" width="160" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 1 ? 'success' : 'info'"
              effect="light"
              round
            >
              {{ row.status === 1 ? 'HOẠT ĐỘNG' : 'NGỪNG' }}
            </el-tag>
          </template>
        </el-table-column>

        
        <el-table-column label="THAO TÁC" width="120" align="center" fixed="right">
          <template #default="{ row }">
            <div class="action-group">
              <el-tooltip content="Chỉnh sửa" placement="top">
                <el-button circle plain type="primary" :icon="EditPen" @click="openEditForm(row)" />
              </el-tooltip>

              <el-tooltip content="Xóa" placement="top">
                <el-button circle plain type="danger" :icon="Delete" @click="confirmDelete(row)" />
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      
      <div class="pagination-row" v-if="filteredCustomers.length > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredCustomers.length"
          background
        />
      </div>
    </el-card>

    
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? 'Cập nhật thông tin khách hàng' : 'Thêm khách hàng mới'"
      width="600px"
      align-center
      destroy-on-close
      :close-on-click-modal="false"
    >
      <el-form
        ref="customerFormRef"
        :model="form"
        :rules="rules"
        label-position="top"
        size="large"
        status-icon
      >
        <el-row :gutter="20">
          <el-col :span="12" v-if="editingId">
            <el-form-item label="Mã khách hàng">
              <el-input v-model="form.code" disabled />
            </el-form-item>
          </el-col>

          <el-col :span="editingId ? 12 : 24">
            <el-form-item label="Họ và tên" prop="name">
              <el-input v-model="form.name" placeholder="Nhập tên khách hàng" clearable />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="Số điện thoại" prop="phone">
              <el-input v-model="form.phone" placeholder="Nhập số điện thoại" clearable maxlength="11" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="Email" prop="email">
              <el-input v-model="form.email" placeholder="example@gmail.com" clearable />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="Giới tính">
              <el-radio-group v-model="form.gender">
                <el-radio :label="1" border>Nam</el-radio>
                <el-radio :label="0" border>Nữ</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="Trạng thái">
              <el-radio-group v-model="form.status">
                <el-radio :label="1">Hoạt động</el-radio>
                <el-radio :label="0">Ngừng</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">Hủy bỏ</el-button>
          <el-button type="primary" :loading="isLoading" @click="submitForm">
            {{ editingId ? 'Lưu thay đổi' : 'Thêm mới' }}
          </el-button>
        </span>
      </template>
    </el-dialog>

    <AppModal ref="appModal" />
    <AppAlert ref="appAlert" />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import axios from 'axios';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';
import { Plus, Search, EditPen, Delete, Male, Female, RefreshRight, Phone } from '@element-plus/icons-vue';

const API_URL = "http://localhost:8080/api/customers";
const appModal = ref(null);
const appAlert = ref(null);
const customerFormRef = ref(null);

const customers = ref([]);
const loadingData = ref(false);
const isLoading = ref(false);
const dialogVisible = ref(false);
const editingId = ref(null);


const searchQuery = ref("");
const filterPhone = ref("");
const filterStatus = ref("");    
const filterGender = ref("");    

const currentPage = ref(1);
const pageSize = ref(10);

const form = reactive({
  id: null,
  code: "",
  name: "",
  phone: "",
  email: "",
  gender: 1,
  birthDate: "",
  status: 1
});

const rules = reactive({
  name: [
    { required: true, message: 'Vui lòng nhập tên khách hàng', trigger: 'blur' },
    { min: 2, message: 'Tên quá ngắn', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: 'blur' },
    { pattern: /^[0-9]+$/, message: 'SĐT chỉ chứa số', trigger: 'blur' },
    { min: 10, max: 11, message: 'SĐT phải 10-11 số', trigger: 'blur' }
  ],
  email: [
    { type: 'email', message: 'Email không đúng định dạng', trigger: ['blur', 'change'] }
  ]
});

const filteredCustomers = computed(() => {
  let result = customers.value;

  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase().trim();
    result = result.filter(c =>
      (c.code || "").toLowerCase().includes(q) ||
      (c.name || "").toLowerCase().includes(q) ||
      (c.email || "").toLowerCase().includes(q)
    );
  }

  if (filterPhone.value) {
    result = result.filter(c => (c.phone || "").includes(filterPhone.value.trim()));
  }

  
  if (filterStatus.value !== "") {
    result = result.filter(c => c.status === Number(filterStatus.value));
  }

  if (filterGender.value !== "") {
    result = result.filter(c => c.gender === Number(filterGender.value));
  }

  return result;
});

const paginatedCustomers = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return filteredCustomers.value.slice(start, start + pageSize.value);
});

const fetchCustomers = async () => {
  loadingData.value = true;
  try {
    const res = await axios.get(API_URL);
    customers.value = Array.isArray(res.data) ? res.data : res.data.content || [];
  } catch {
    appAlert.value.show("Không tải được danh sách khách hàng", "Lỗi", "error");
  }
  loadingData.value = false;
};

const resetFilters = () => {
  searchQuery.value = "";
  filterPhone.value = "";
  filterStatus.value = ""; 
  filterGender.value = ""; 
  currentPage.value = 1;
};

const openCreateForm = () => {
  resetForm();
  dialogVisible.value = true;
};

const openEditForm = (row) => {
  editingId.value = row.id;
  Object.assign(form, row);
  dialogVisible.value = true;
};

const submitForm = async () => {
  if (!customerFormRef.value) return;

  customerFormRef.value.validate(async (valid) => {
    if (!valid) return;

    isLoading.value = true;
    try {
      const payload = { ...form };
      if (!editingId.value) delete payload.id;

      if (editingId.value) {
        await axios.put(`${API_URL}/${editingId.value}`, payload);
        appAlert.value.show("Cập nhật khách hàng thành công!", "Thành công", "success");
      } else {
        await axios.post(API_URL, payload);
        appAlert.value.show("Thêm khách hàng mới thành công!", "Thành công", "success");
      }

      dialogVisible.value = false;
      resetForm();
      fetchCustomers();
    } catch (error) {
      if (error.response?.status === 409) {
        appAlert.value.show("Số điện thoại hoặc Email đã tồn tại!", "Lỗi trùng lặp", "error");
      } else {
        appAlert.value.show("Có lỗi xảy ra khi lưu dữ liệu", "Lỗi", "error");
      }
    }
    isLoading.value = false;
  });
};

const confirmDelete = async (row) => {
  const confirmed = await appModal.value.show(
    `Bạn có chắc chắn muốn xóa khách hàng "${row.name}" không?`,
    "Xác nhận xóa"
  );

  if (!confirmed) return;

  try {
    await axios.delete(`${API_URL}/${row.id}`);
    customers.value = customers.value.filter(c => c.id !== row.id);
    appAlert.value.show("Đã xóa khách hàng thành công", "Thành công", "success");
  } catch {
    appAlert.value.show("Không thể xóa khách hàng này (có thể đang có đơn hàng)", "Lỗi", "error");
  }
};

const resetForm = () => {
  editingId.value = null;
  Object.assign(form, { id: null, code: "", name: "", phone: "", email: "", gender: 1, birthDate: "", status: 1 });
  if (customerFormRef.value) customerFormRef.value.resetFields();
};

onMounted(fetchCustomers);
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.page-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
  font-family: 'Roboto', sans-serif !important;
}

:deep(.el-table), :deep(.el-button), :deep(.el-input__inner), :deep(.el-select), :deep(.el-form-item__label) {
  font-family: 'Roboto', sans-serif !important;
  font-size: 15px !important;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 34px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
  text-transform: uppercase;
  letter-spacing: -0.5px;
}

.main-card {
  border-radius: 8px;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  background: #fff;
}

.filter-section {
  margin-bottom: 15px;
  background-color: #f9fafb;
  padding: 15px;
  border-radius: 6px;
  border: 1px solid #ebeef5;
}

.filter-label {
  display: block;
  font-size: 13px;
  font-weight: 600;
  color: #606266;
  margin-bottom: 6px;
}

.code-text {
  font-family: monospace;
  font-weight: 600;
  color: #409eff;
  background-color: #ecf5ff;
  padding: 2px 6px;
  border-radius: 4px;
  font-size: 13px;
}

.name-text {
  font-weight: 600;
  color: #303133;
}

.action-group {
  display: flex;
  justify-content: center;
  gap: 8px;
}

:deep(.table-header-custom) {
  background-color: #f8f9fa !important;
  color: #606266;
  font-weight: 700;
  text-transform: uppercase;
  font-size: 13px;
  text-align: center !important;
}

.pagination-row {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
