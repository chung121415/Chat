<template>
  <div class="page-container">
    <el-card shadow="always" class="main-card">

      
      <div class="header-row">
        <h2 class="page-title">QUẢN LÝ NHÂN VIÊN</h2>
        <div class="header-actions">
          <el-button
            type="primary"
            size="large"
            @click="openCreateForm"
          >
            <el-icon style="margin-right: 5px"><Plus /></el-icon> Thêm nhân viên
          </el-button>
        </div>
      </div>

      
      <div class="filter-section">
        <el-row :gutter="15">
          <el-col :span="6">
            <span class="filter-label">Từ khóa</span>
            <el-input
              v-model="searchKeyword"
              placeholder="Tìm tên, mã nhân viên..."
              clearable
              size="large"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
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
              <el-option label="Tất cả" value="" />
              <el-option label="Nam" :value="true" />
              <el-option label="Nữ" :value="false" />
            </el-select>
          </el-col>

          <el-col :span="8" style="display: flex; align-items: flex-end; gap: 8px;">
            <el-button
              @click="toggleSortOrder"
              style="flex: 1;"
              size="large"
            >
              <el-icon style="margin-right: 5px"><Sort /></el-icon>
              {{ sortOrder === 'desc' ? 'Mới nhất' : 'Cũ nhất' }}
            </el-button>

            <el-button icon="RefreshRight" circle @click="resetFilters" title="Đặt lại bộ lọc" size="large" />
          </el-col>
        </el-row>
      </div>

      
      <el-table
        :data="paginatedStaffs"
        style="width: 100%; margin-top: 15px;"
        v-loading="isLoading"
        border
        stripe
        header-cell-class-name="table-header-custom"
        size="large"
        empty-text="Không tìm thấy nhân viên nào"
      >
        <el-table-column label="STT" width="80" align="center">
          <template #default="{ $index }">
            {{ (currentPage - 1) * pageSize + $index + 1 }}
          </template>
        </el-table-column>

        <el-table-column label="MÃ NV" width="150" align="center">
          <template #default="{ row }">
            <span class="code-text">{{ row.code }}</span>
          </template>
        </el-table-column>

        <el-table-column label="HỌ TÊN" min-width="250" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="name-text">{{ row.name }}</span>
          </template>
        </el-table-column>

        <el-table-column label="VAI TRÒ" width="150" align="center">
          <template #default="{ row }">
            <el-tag :type="getRoleType(row.accountId)" effect="light" round>
              {{ getRoleName(row.accountId) }}
            </el-tag>
          </template>
        </el-table-column>

        
        <el-table-column label="THAO TÁC" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <div class="action-group">
              
              <el-tooltip content="Xem chi tiết" placement="top">
                <el-button circle plain type="info" :icon="View" @click="viewStaffDetail(row)" />
              </el-tooltip>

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

      
      <div class="pagination-row" v-if="filteredStaffs.length > 0">
        <el-pagination
          v-model:current-page="currentPage"
          v-model:page-size="pageSize"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredStaffs.length"
          background
        />
      </div>
    </el-card>

    
    <el-dialog
      v-model="detailVisible"
      title="Thông tin chi tiết nhân viên"
      width="500px"
      align-center
      destroy-on-close
    >
      <div class="detail-view" v-if="selectedStaff">
        <div class="detail-row">
          <span class="detail-label">Mã nhân viên:</span>
          <span class="detail-value code-text">{{ selectedStaff.code }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">Họ và tên:</span>
          <span class="detail-value name-text">{{ selectedStaff.name }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">Tài khoản liên kết:</span>
          <span class="detail-value">{{ getAccountName(selectedStaff.accountId) }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">Vai trò:</span>
          <span class="detail-value">
            <el-tag :type="getRoleType(selectedStaff.accountId)" size="small">{{ getRoleName(selectedStaff.accountId) }}</el-tag>
          </span>
        </div>
        <el-divider border-style="dashed" />
        <div class="detail-row">
          <span class="detail-label">Số điện thoại:</span>
          <span class="detail-value">{{ selectedStaff.phoneNumber || '---' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">Email:</span>
          <span class="detail-value">{{ selectedStaff.email || '---' }}</span>
        </div>
        <div class="detail-row">
          <span class="detail-label">Giới tính:</span>
          <span class="detail-value">
            <el-icon style="vertical-align: middle; margin-right: 5px">
              <component :is="selectedStaff.gender ? Male : Female" />
            </el-icon>
            {{ selectedStaff.gender ? 'Nam' : 'Nữ' }}
          </span>
        </div>
        <div class="detail-row">
          <span class="detail-label">Ngày sinh:</span>
          <span class="detail-value">{{ formatDate(selectedStaff.birthDate) }}</span>
        </div>
      </div>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="detailVisible = false">Đóng</el-button>
          <el-button type="primary" @click="openEditForm(selectedStaff); detailVisible = false">
            Chỉnh sửa
          </el-button>
        </div>
      </template>
    </el-dialog>

    
    <el-dialog
      v-model="dialogVisible"
      :title="editingId ? 'Cập nhật nhân viên' : 'Thêm nhân viên mới'"
      width="700px"
      align-center
      destroy-on-close
      :close-on-click-modal="false"
    >
      <el-form
        ref="staffFormRef"
        :model="form"
        :rules="rules"
        label-position="top"
        size="large"
        status-icon
      >
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="Mã nhân viên" prop="code">
              <el-input v-model="form.code" placeholder="VD: NV001" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Tài khoản liên kết" prop="accountId">
              <el-select v-model="form.accountId" placeholder="Chọn tài khoản" style="width: 100%" filterable>
                <el-option
                  v-for="acc in accounts"
                  :key="acc.id"
                  :label="`${acc.fullName} (${acc.userName})`"
                  :value="acc.id"
                />
              </el-select>
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="Họ và tên" prop="name">
              <el-input v-model="form.name" placeholder="Nhập họ tên" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Số điện thoại" prop="phoneNumber">
              <el-input v-model="form.phoneNumber" placeholder="09xxxxxxxx" clearable maxlength="11" />
            </el-form-item>
          </el-col>

          <el-col :span="12">
            <el-form-item label="Email" prop="email">
              <el-input v-model="form.email" placeholder="example@gmail.com" clearable />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="Ngày sinh" prop="birthDate">
              <el-date-picker
                v-model="form.birthDate"
                type="date"
                placeholder="Chọn ngày sinh"
                format="DD/MM/YYYY"
                value-format="YYYY-MM-DD"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>

          <el-col :span="24">
            <el-form-item label="Giới tính">
              <el-radio-group v-model="form.gender">
                <el-radio :label="true" border>Nam</el-radio>
                <el-radio :label="false" border>Nữ</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-col>
        </el-row>
      </el-form>

      <template #footer>
        <span class="dialog-footer">
          <el-button @click="dialogVisible = false">Hủy bỏ</el-button>
          <el-button type="primary" :loading="isSaving" @click="submitForm">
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
import { Plus, Search, EditPen, Delete, Male, Female, Check, RefreshRight, Sort, View } from '@element-plus/icons-vue';

const API_URL = "http://localhost:8080/api";
const appModal = ref(null);
const appAlert = ref(null);
const staffFormRef = ref(null);


const staffs = ref([]);
const accounts = ref([]);
const roles = ref([]);
const isLoading = ref(false);
const isSaving = ref(false);


const dialogVisible = ref(false); 
const detailVisible = ref(false); 
const editingId = ref(null);
const selectedStaff = ref(null); 


const searchKeyword = ref("");
const filterGender = ref("");
const sortOrder = ref("desc");

const currentPage = ref(1);
const pageSize = ref(10);


const form = reactive({
  id: null,
  code: "",
  accountId: null,
  name: "",
  phoneNumber: "",
  email: "",
  gender: true,
  birthDate: ""
});


const validateCode = (rule, value, callback) => {
  if (!value) return callback(new Error('Vui lòng nhập mã nhân viên'));
  if (/\s/.test(value)) return callback(new Error('Mã không được chứa khoảng trắng'));
  callback();
};

const rules = reactive({
  code: [{ required: true, validator: validateCode, trigger: 'blur' }],
  accountId: [{ required: true, message: 'Vui lòng chọn tài khoản liên kết', trigger: 'change' }],
  name: [
    { required: true, message: 'Vui lòng nhập họ tên', trigger: 'blur' },
    { min: 2, message: 'Tên quá ngắn (tối thiểu 2 ký tự)', trigger: 'blur' }
  ],
  phoneNumber: [
    { required: true, message: 'Vui lòng nhập số điện thoại', trigger: 'blur' },
    { pattern: /^[0-9]+$/, message: 'SĐT chỉ chứa số', trigger: 'blur' },
    { min: 10, max: 11, message: 'SĐT phải 10-11 số', trigger: 'blur' }
  ],
  email: [
    { required: true, message: 'Vui lòng nhập email', trigger: 'blur' },
    { type: 'email', message: 'Email không đúng định dạng', trigger: ['blur', 'change'] }
  ],
  birthDate: [{ required: true, message: 'Vui lòng chọn ngày sinh', trigger: 'change' }]
});


const filteredStaffs = computed(() => {
  let result = [...staffs.value];

  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase().trim();
    result = result.filter(s =>
      (s.code || "").toLowerCase().includes(kw) ||
      (s.name || "").toLowerCase().includes(kw) ||
      (s.phoneNumber || "").includes(kw) ||
      (s.email || "").toLowerCase().includes(kw)
    );
  }

  if (typeof filterGender.value === 'boolean') {
    result = result.filter(s => s.gender === filterGender.value);
  }

  result.sort((a, b) => {
    if (sortOrder.value === 'desc') return b.id - a.id;
    return a.id - b.id;
  });

  return result;
});

const paginatedStaffs = computed(() => {
  const start = (currentPage.value - 1) * pageSize.value;
  return filteredStaffs.value.slice(start, start + pageSize.value);
});


const loadData = async () => {
  isLoading.value = true;
  try {
    const [staffRes, accRes, roleRes] = await Promise.all([
      axios.get(`${API_URL}/staff`),
      axios.get(`${API_URL}/account`),
      axios.get(`${API_URL}/role`)
    ]);
    staffs.value = staffRes.data;
    accounts.value = accRes.data;
    roles.value = roleRes.data;
  } catch (error) {
    console.error(error);
    appAlert.value.show("Lỗi khi tải dữ liệu", "Lỗi", "error");
  } finally {
    isLoading.value = false;
  }
};

const resetFilters = () => {
  searchKeyword.value = "";
  filterGender.value = null;
  sortOrder.value = "desc";
  currentPage.value = 1;
};

const toggleSortOrder = () => {
  sortOrder.value = sortOrder.value === 'desc' ? 'asc' : 'desc';
};

const getAccountName = (accId) => {
  const acc = accounts.value.find(a => a.id === accId);
  return acc ? acc.userName : '---';
};

const getRoleName = (accId) => {
  const acc = accounts.value.find(a => a.id === accId);
  if (!acc) return '---';
  const role = roles.value.find(r => r.id === acc.roleId);
  return role ? role.name : 'N/A';
};

const getRoleType = (accId) => {
  const roleName = getRoleName(accId);
  if (roleName === 'ADMIN' || roleName === 'Admin') return 'danger';
  if (roleName === 'STAFF' || roleName === 'Staff') return 'primary';
  return 'info';
};

const formatDate = (dateStr) => {
  if (!dateStr) return "";
  const date = new Date(dateStr);
  return date.toLocaleDateString("vi-VN");
};


const viewStaffDetail = (row) => {
  selectedStaff.value = row;
  detailVisible.value = true;
};

const openCreateForm = () => {
  resetForm();
  dialogVisible.value = true;
};

const openEditForm = (row) => {
  editingId.value = row.id;
  Object.assign(form, row);
  if (row.birthDate) form.birthDate = row.birthDate.split('T')[0];
  dialogVisible.value = true;
};

const submitForm = async () => {
  if (!staffFormRef.value) return;
  await staffFormRef.value.validate(async (valid) => {
    if (valid) {
      isSaving.value = true;
      try {
        const payload = { ...form };
        if (!editingId.value) delete payload.id;

        if (editingId.value) {
          await axios.put(`${API_URL}/staff/${editingId.value}`, payload);
          appAlert.value.show("Cập nhật nhân viên thành công!", "Thành công", "success");
        } else {
          await axios.post(`${API_URL}/staff`, payload);
          appAlert.value.show("Thêm nhân viên mới thành công!", "Thành công", "success");
        }
        loadData();
        dialogVisible.value = false;
        resetForm();
      } catch (error) {
        console.error(error);
        const msg = error.response?.data?.message || "Có lỗi xảy ra khi lưu dữ liệu";
        appAlert.value.show(msg, "Lỗi", "error");
      } finally {
        isSaving.value = false;
      }
    }
  });
};

const confirmDelete = async (row) => {
  const confirmed = await appModal.value.show(
    `Bạn có chắc chắn muốn xóa nhân viên "${row.name}" không?`,
    "Xác nhận xóa"
  );
  if (confirmed) {
    try {
      await axios.delete(`${API_URL}/staff/${row.id}`);
      appAlert.value.show("Đã xóa nhân viên thành công", "Thành công", "success");
      staffs.value = staffs.value.filter(s => s.id !== row.id);
    } catch {
      appAlert.value.show("Không thể xóa nhân viên này", "Lỗi", "error");
    }
  }
};

const resetForm = () => {
  editingId.value = null;
  Object.assign(form, { id: null, code: "", accountId: null, name: "", phoneNumber: "", email: "", gender: true, birthDate: "" });
  if(staffFormRef.value) staffFormRef.value.resetFields();
};

onMounted(loadData);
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

.header-actions { display: flex; gap: 12px; }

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

.name-text { font-weight: 600; color: #303133; }
.action-group { display: flex; justify-content: center; gap: 8px; }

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


.detail-view {
  padding: 10px;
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
</style>
