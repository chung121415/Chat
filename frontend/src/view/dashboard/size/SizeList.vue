<template>
  <div class="page-container">
    <el-card shadow="always" class="main-card">

      
      <div class="header-row">
        <h2 class="page-title">QUẢN LÝ KÍCH CỠ</h2>

        <div class="header-actions">
          
          <el-input
            v-model="searchQuery"
            placeholder="Tìm kiếm theo tên kích cỡ..."
            class="search-box"
            clearable
            size="large"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          
          <router-link :to="{ name: 'AdminSizeAdd' }">
            <el-button type="primary" size="large">
              <el-icon style="margin-right: 5px"><Plus /></el-icon> Thêm kích cỡ
            </el-button>
          </router-link>
        </div>
      </div>

      
      <el-table
        v-loading="loading"
        :data="paginatedSizes"
        style="width: 100%; margin-top: 20px;"
        border
        stripe
        header-cell-class-name="table-header-custom"
        size="large"
        empty-text="Không tìm thấy kích cỡ nào"
      >
        
        <el-table-column label="SỐ THỨ TỰ" width="120" align="center">
          <template #default="{ $index }">
            {{ (pagination.currentPage - 1) * pagination.pageSize + $index + 1 }}
          </template>
        </el-table-column>

        
        <el-table-column label="TÊN KÍCH CỠ" prop="name" min-width="150">
          <template #default="{ row }">
            <span class="size-name-text">{{ row.name }}</span>
          </template>
        </el-table-column>

        
        <el-table-column label="HÀNH ĐỘNG" width="150" align="center" fixed="right">
          <template #default="{ row }">
            <div class="action-group">
              <el-tooltip content="Chỉnh sửa" placement="top">
                <el-button
                  circle
                  plain
                  type="primary"
                  :icon="Edit"
                  @click="editSize(row.id)"
                />
              </el-tooltip>

              <el-tooltip content="Xóa" placement="top">
                <el-button
                  circle
                  plain
                  type="danger"
                  :icon="Delete"
                  @click="deleteSize(row)"
                />
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      
      <div class="pagination-row" v-if="filteredSizes.length > 0">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredSizes.length"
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
import sizeService from '@/services/SizeService.js';


import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();


const confirmDialog = ref(null);
const alertDialog = ref(null);


const sizes = ref([]);
const loading = ref(false);
const searchQuery = ref('');
const pagination = reactive({
  currentPage: 1,
  pageSize: 10 
});


onMounted(() => {
  fetchSizes();
});


const fetchSizes = async () => {
  loading.value = true;
  try {
    const response = await sizeService.getAllSizes();
    sizes.value = response.data;
  } catch (error) {
    console.error('Lỗi:', error);
    alertDialog.value.show('Không thể tải danh sách kích cỡ.', 'Lỗi kết nối', 'error');
  } finally {
    loading.value = false;
  }
};

const editSize = (id) => {
  router.push({ name: 'AdminSizeEdit', params: { id: id } });
};

const deleteSize = async (size) => {
  const isConfirmed = await confirmDialog.value.show(
    `Bạn có chắc chắn muốn xóa kích cỡ "${size.name}" không?`,
    'Xác nhận xóa'
  );

  if (isConfirmed) {
    try {
      await sizeService.deleteSize(size.id);
      
      sizes.value = sizes.value.filter(s => s.id !== size.id);
      alertDialog.value.show('Đã xóa kích cỡ thành công!', 'Thành công', 'success');
    } catch (error) {
      console.error(error);
      if (error.response && error.response.status === 409) {
        alertDialog.value.show('Kích cỡ này đang được sử dụng trong sản phẩm, không thể xóa!', 'Lỗi ràng buộc', 'error');
      } else {
        alertDialog.value.show('Đã xảy ra lỗi khi xóa kích cỡ.', 'Lỗi hệ thống', 'error');
      }
    }
  }
};


const filteredSizes = computed(() => {
  if (!searchQuery.value) return sizes.value;
  return sizes.value.filter(s =>
    s.name.toLowerCase().includes(searchQuery.value.toLowerCase())
  );
});

const paginatedSizes = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.pageSize;
  const end = start + pagination.pageSize;
  return filteredSizes.value.slice(start, end);
});

</script>

<style scoped>

@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.page-container {
  padding: 24px;
  background-color: #F5F7FA;
  min-height: 100vh;
  font-family: 'Roboto', sans-serif !important;
}


:deep(.el-table),
:deep(.el-button),
:deep(.el-input__inner),
:deep(.el-pagination) {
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
  background: #fff;
}


.size-name-text {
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
  font-size: 13px;
  text-transform: uppercase;
  text-align: center !important;
}


.pagination-row {
  margin-top: 25px;
  display: flex;
  justify-content: flex-end; 
}
</style>
