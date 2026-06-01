<template>
  <div class="page-container">
    <el-card shadow="always" class="main-card">

      <div class="header-row">
        <h2 class="page-title">QUẢN LÝ MÀU SẮC</h2>

        <div class="header-actions">
          <el-input
            v-model="searchQuery"
            placeholder="Tìm kiếm theo tên màu..."
            class="search-box"
            clearable
            size="large"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <router-link :to="{ name: 'AdminColorAdd' }">
            <el-button type="primary" size="large">
              <el-icon style="margin-right: 5px"><Plus /></el-icon> Thêm màu sắc
            </el-button>
          </router-link>
        </div>
      </div>

      <el-table
        v-loading="loading"
        :data="paginatedColors"
        style="width: 100%; margin-top: 20px;"
        border
        stripe
        header-cell-class-name="table-header-custom"
        size="large"
        empty-text="Không tìm thấy màu sắc nào"
      >
        <el-table-column label="STT" width="80" align="center">
          <template #default="{ $index }">
            {{ (pagination.currentPage - 1) * pagination.pageSize + $index + 1 }}
          </template>
        </el-table-column>

        <el-table-column label="TÊN MÀU" prop="name" min-width="150">
          <template #default="{ row }">
            <span class="color-name-text">{{ row.name }}</span>
          </template>
        </el-table-column>

        <el-table-column label="MÃ MÀU" prop="code" width="150" align="center">
          <template #default="{ row }">
            <span class="code-text">{{ row.code }}</span>
          </template>
        </el-table-column>

        <el-table-column label="XEM TRƯỚC" width="150" align="center">
          <template #default="{ row }">
            <div class="color-preview-wrapper">
              <span
                class="color-dot"
                :style="{ backgroundColor: row.code }"
                :title="row.code"
              ></span>
            </div>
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
                  @click="editColor(row.id)"
                />
              </el-tooltip>

              <el-tooltip content="Xóa" placement="top">
                <el-button
                  circle
                  plain
                  type="danger"
                  :icon="Delete"
                  @click="deleteColor(row)"
                />
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-row" v-if="filteredColors.length > 0">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredColors.length"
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
import colorService from '@/services/ColorService.js';


import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();


const confirmDialog = ref(null);
const alertDialog = ref(null);


const colors = ref([]);
const loading = ref(false);
const searchQuery = ref('');
const pagination = reactive({
  currentPage: 1,
  pageSize: 10 
});


onMounted(() => {
  fetchColors();
});


const fetchColors = async () => {
  loading.value = true;
  try {
    const response = await colorService.getAllColors();
    colors.value = response.data;
  } catch (error) {
    console.error('Lỗi:', error);
    alertDialog.value.show('Không thể tải danh sách màu sắc.', 'Lỗi kết nối', 'error');
  } finally {
    loading.value = false;
  }
};

const editColor = (id) => {
  router.push({ name: 'AdminColorEdit', params: { id: id } });
};

const deleteColor = async (color) => {
  const isConfirmed = await confirmDialog.value.show(
    `Bạn có chắc chắn muốn xóa màu "${color.name}" không?`,
    'Xác nhận xóa'
  );

  if (isConfirmed) {
    try {
      await colorService.deleteColor(color.id);
      
      colors.value = colors.value.filter(c => c.id !== color.id);
      alertDialog.value.show('Đã xóa màu sắc thành công!', 'Thành công', 'success');
    } catch (error) {
      console.error(error);
      if (error.response && error.response.status === 409) {
        alertDialog.value.show('Màu này đang được sử dụng trong sản phẩm, không thể xóa!', 'Lỗi ràng buộc', 'error');
      } else {
        alertDialog.value.show('Đã xảy ra lỗi khi xóa màu.', 'Lỗi hệ thống', 'error');
      }
    }
  }
};


const filteredColors = computed(() => {
  if (!searchQuery.value) return colors.value;
  return colors.value.filter(c =>
    c.name.toLowerCase().includes(searchQuery.value.toLowerCase()) ||
    c.code.toLowerCase().includes(searchQuery.value.toLowerCase())
  );
});

const paginatedColors = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.pageSize;
  const end = start + pagination.pageSize;
  return filteredColors.value.slice(start, end);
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


.color-name-text {
  font-weight: 600;
  color: #303133;
}

.code-text {
  font-family: monospace;
  color: #606266;
}


.color-preview-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
}

.color-dot {
  display: block;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  border: 1px solid #dcdfe6; 
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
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
