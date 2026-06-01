<template>
  <div class="page-container">
    <el-card shadow="always" class="main-card">

      <div class="header-row">
        <h2 class="page-title">QUẢN LÝ THƯƠNG HIỆU</h2>

        <div class="header-actions">
          <el-input
            v-model="searchQuery"
            placeholder="Tìm kiếm thương hiệu..."
            class="search-box"
            clearable
            size="large"
          >
            <template #prefix><el-icon><Search /></el-icon></template>
          </el-input>

          <router-link :to="{ name: 'AdminBrandAdd' }">
            <el-button type="primary" size="large">
              <el-icon style="margin-right: 5px"><Plus /></el-icon> Thêm thương hiệu
            </el-button>
          </router-link>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="paginatedBrands"
        style="width: 100%; margin-top: 20px;"
        border
        stripe
        header-cell-class-name="table-header-custom"
        size="large"
        empty-text="Không tìm thấy thương hiệu nào"
      >
        <el-table-column label="STT" width="80" align="center">
          <template #default="{ $index }">
            {{ (pagination.currentPage - 1) * pagination.pageSize + $index + 1 }}
          </template>
        </el-table-column>

        <el-table-column label="Tên thương hiệu" prop="name" min-width="200">
          <template #default="{ row }">
            <span class="brand-name-text">{{ row.name }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <div class="action-group">
              <el-tooltip content="Chỉnh sửa" placement="top">
                <el-button
                  circle
                  plain
                  type="primary"
                  :icon="Edit"
                  @click="editBrand(row.id)"
                />
              </el-tooltip>

              <el-tooltip content="Xóa" placement="top">
                <el-button
                  circle
                  plain
                  type="danger"
                  :icon="Delete"
                  @click="deleteBrand(row)"
                />
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-row" v-if="filteredBrands.length > 0">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredBrands.length"
          background
        />
      </div>
    </el-card>

    <AppModal ref="confirmDialog" />
    <AppAlert ref="alertDialog" />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { Search, Plus, Edit, Delete } from '@element-plus/icons-vue'; 
import brandService from '@/services/BrandService.js';


import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();


const confirmDialog = ref(null);
const alertDialog = ref(null);


const brands = ref([]);
const loading = ref(false);
const searchQuery = ref('');
const pagination = reactive({
  currentPage: 1,
  pageSize: 10
});


onMounted(() => {
  fetchBrands();
});


const fetchBrands = async () => {
  loading.value = true;
  try {
    const response = await brandService.getAllBrands();
    brands.value = response.data;
  } catch (error) {
    console.error('Lỗi:', error);
    alertDialog.value.show('Không thể tải danh sách thương hiệu.', 'Lỗi kết nối', 'error');
  } finally {
    loading.value = false;
  }
};

const editBrand = (id) => {
  router.push({ name: 'AdminBrandEdit', params: { id: id } });
};

const deleteBrand = async (brand) => {
  
  const isConfirmed = await confirmDialog.value.show(
    `Bạn có chắc chắn muốn xóa thương hiệu "${brand.name}" không?`,
    'Xác nhận xóa'
  );

  if (isConfirmed) {
    try {
      
      await brandService.deleteBrand(brand.id);

      
      brands.value = brands.value.filter(b => b.id !== brand.id);

      
      alertDialog.value.show('Đã xóa thương hiệu thành công!', 'Thành công', 'success');
    } catch (error) {
      console.error(`Lỗi xóa ID ${brand.id}:`, error);
      
      if (error.response && error.response.status === 409) { 
        alertDialog.value.show('Thương hiệu này đang được sử dụng, không thể xóa!', 'Lỗi ràng buộc', 'error');
      } else {
        alertDialog.value.show('Đã xảy ra lỗi khi xóa thương hiệu.', 'Lỗi hệ thống', 'error');
      }
    }
  }
};


const filteredBrands = computed(() => {
  if (!searchQuery.value) return brands.value;
  return brands.value.filter(b => b.name.toLowerCase().includes(searchQuery.value.toLowerCase()));
});

const paginatedBrands = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.pageSize;
  const end = start + pagination.pageSize;
  return filteredBrands.value.slice(start, end);
});
</script>

<style scoped>

@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.page-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
  font-family: 'Roboto', sans-serif !important;
}


:deep(.el-table), :deep(.el-button), :deep(.el-input__inner) {
  font-family: 'Roboto', sans-serif !important;
  font-size: 15px;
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

.header-actions {
  display: flex;
  gap: 12px;
}

.search-box {
  width: 300px;
}


.main-card {
  border-radius: 8px;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}


.brand-name-text {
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
  font-size: 14px;
  text-align: center !important;
}


.pagination-row {
  margin-top: 25px;
  display: flex;
  justify-content: flex-end;
}
</style>
