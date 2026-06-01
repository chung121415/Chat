<template>
  <div class="page-container">
    <el-card shadow="always" class="main-card">

      <div class="header-row">
        <div class="header-left">
          <h2 class="page-title">CHI TIẾT BIẾN THỂ</h2>
          <div class="product-info" v-if="productInfo.name">
            <span class="label">Sản phẩm:</span>
            <span class="value highlight-name">{{ productInfo.name }}</span>
            <el-divider direction="vertical" />
            <span class="label">Mã gốc:</span>
            <span class="value">{{ productInfo.code }}</span>
          </div>
        </div>

        <div class="header-actions">
          <el-button @click="goBack" size="large">
            <el-icon style="margin-right: 5px"><Back /></el-icon> Quay lại
          </el-button>

          <router-link :to="{ name: 'AdminProductDetailAdd', params: { id: productId } }">
            <el-button type="primary" size="large">
              <el-icon style="margin-right: 5px"><Plus /></el-icon> Thêm biến thể
            </el-button>
          </router-link>
        </div>
      </div>

      <div class="filter-section">
        <el-row :gutter="15">
          <el-col :span="6">
            <span class="filter-label">Từ khóa tìm kiếm</span>
            <el-input
              v-model="filters.keyword"
              placeholder="Tìm SKU, Màu, Size, Giá..."
              clearable
              size="large"
            >
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
          </el-col>

          <el-col :span="5">
            <span class="filter-label">Màu sắc</span>
            <el-select
              v-model="filters.color"
              placeholder="Tất cả màu"
              clearable
              style="width: 100%"
              size="large"
            >
              <el-option label="Tất cả" value="" />
              <el-option v-for="color in colorOptions" :key="color" :label="color" :value="color" />
            </el-select>
          </el-col>

          <el-col :span="5">
            <span class="filter-label">Kích cỡ</span>
            <el-select
              v-model="filters.size"
              placeholder="Tất cả size"
              clearable
              style="width: 100%"
              size="large"
            >
              <el-option label="Tất cả" value="" />
              <el-option v-for="size in sizeOptions" :key="size" :label="size" :value="size" />
            </el-select>
          </el-col>

          <el-col :span="5">
            <span class="filter-label">Trạng thái</span>
            <el-select
              v-model="filters.status"
              placeholder="Tất cả"
              style="width: 100%"
              size="large"
            >
              <el-option label="Tất cả" value="all" />
              <el-option label="Còn hàng" :value="1" />
              <el-option label="Hết hàng" :value="2" />
              <el-option label="Ngừng bán" :value="0" />
            </el-select>
          </el-col>

          <el-col :span="3" style="display: flex; align-items: flex-end; justify-content: flex-end;">
            <el-button icon="RefreshRight" circle @click="resetFilters" title="Đặt lại bộ lọc" size="large" />
          </el-col>
        </el-row>
      </div>

      <el-table
        :data="paginatedVariants"
        style="width: 100%; margin-top: 15px;"
        border
        stripe
        header-cell-class-name="table-header-custom"
        size="large"
        empty-text="Không tìm thấy biến thể phù hợp"
      >
        <el-table-column label="STT" width="70" align="center">
          <template #default="{ $index }">
            {{ (pagination.currentPage - 1) * pagination.pageSize + $index + 1 }}
          </template>
        </el-table-column>

        <el-table-column label="Ảnh" width="100" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.imageUrl"
              class="product-img"
              :src="row.imageUrl"
              fit="cover"
              @click="openImageModal(row)"
            />
            <div v-else class="no-image">N/A</div>
          </template>
        </el-table-column>

        <el-table-column label="Mã SKU" width="140" show-overflow-tooltip prop="code">
          <template #default="{ row }">
            <span class="sku-text">{{ row.code }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Màu sắc" width="120" align="center">
          <template #default="{ row }">
            {{ row.color?.name || '—' }}
          </template>
        </el-table-column>

        <el-table-column label="Kích cỡ" width="100" align="center">
          <template #default="{ row }">
            <span class="size-text">{{ row.size?.name || '—' }}</span>
          </template>
        </el-table-column>

        <el-table-column label="Giá bán" min-width="140" align="right">
          <template #default="{ row }">
            <span class="price-text">{{ formatCurrency(row.price) }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="quantity" label="Tồn kho" width="120" align="right" header-align="center" sortable />

        <el-table-column label="Trạng thái" width="140" align="center">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" effect="light" round>
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <div class="action-group">
              <el-tooltip content="Xem ảnh" placement="top">
                <el-button circle plain type="info" :icon="Picture" @click="openImageModal(row)" />
              </el-tooltip>

              <el-tooltip content="Chỉnh sửa" placement="top">
                <router-link :to="{ name: 'AdminProductDetailEdit', params: { id: productId, detailId: row.id } }">
                  <el-button circle plain type="primary" :icon="Edit" />
                </router-link>
              </el-tooltip>

              <el-tooltip content="Xóa/Ẩn" placement="top">
                <el-button circle plain type="danger" :icon="Delete" @click="openDeleteConfirm(row)" />
              </el-tooltip>
            </div>
          </template>
        </el-table-column>
      </el-table>

      <div class="pagination-row" v-if="filteredVariants.length > 0">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[5, 10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredVariants.length"
          background
        />
      </div>
    </el-card>

    <ImageGalleryModal
      v-if="showImageModal"
      :images="currentVariantImages"
      @close="closeImageModal"
    />
    <AppModal ref="confirmDialog" />
    <AppAlert ref="alertDialog" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Back, Plus, Edit, Delete, Picture, Search, RefreshRight } from '@element-plus/icons-vue';

import ProductDetailService from '@/services/ProductDetailService.js';
import ImageService from '@/services/ImageService.js';
import ColorService from '@/services/ColorService.js';
import SizeService from '@/services/SizeService.js';

import ImageGalleryModal from '@/components/ImageGalleryModal.vue';
import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const route = useRoute();
const router = useRouter();
const productId = ref(route.params.id);

const confirmDialog = ref(null);
const alertDialog = ref(null);

const variants = ref([]);
const productInfo = ref({ name: '', code: '' });
const showImageModal = ref(false);
const currentVariantImages = ref([]);

const colorOptions = ref([]);
const sizeOptions = ref([]);

const filters = reactive({
  keyword: '',
  color: '',
  size: '',
  status: 'all'
});

const pagination = reactive({
  currentPage: 1,
  pageSize: 10
});


const filteredVariants = computed(() => {
  return variants.value.filter(variant => {
    const keyword = filters.keyword.toLowerCase().trim();

    
    const matchKeyword = !keyword ||
      variant.code.toLowerCase().includes(keyword) ||
      (variant.color?.name || '').toLowerCase().includes(keyword) ||
      (variant.size?.name || '').toLowerCase().includes(keyword) ||
      (variant.price?.toString() || '').includes(keyword);

    const matchColor = !filters.color || (variant.color && variant.color.name === filters.color);
    const matchSize = !filters.size || (variant.size && variant.size.name === filters.size);
    const matchStatus = filters.status === 'all' || variant.status === filters.status;

    return matchKeyword && matchColor && matchSize && matchStatus;
  });
});

const paginatedVariants = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.pageSize;
  const end = start + pagination.pageSize;
  return filteredVariants.value.slice(start, end);
});


onMounted(async () => {
  if (productId.value) {
    await Promise.all([
      fetchProductDetails(),
      fetchFilterOptions()
    ]);
  }
});


const fetchFilterOptions = async () => {
  try {
    const [colorRes, sizeRes] = await Promise.all([
      ColorService.getAllColors(),
      SizeService.getAllSizes()
    ]);
    colorOptions.value = colorRes.data;
    sizeOptions.value = sizeRes.data;
  } catch (error) {
    console.error("Lỗi tải bộ lọc:", error);
  }
};

const fetchProductDetails = async () => {
  try {
    const response = await ProductDetailService.getProductDetailsByProductId(productId.value);
    const fetchedVariants = response.data;

    if (fetchedVariants && fetchedVariants.length > 0) {
      const firstVariant = fetchedVariants[0];
      if (firstVariant?.product) {
        productInfo.value.name = firstVariant.product.name;
        productInfo.value.code = firstVariant.product.code;
      }

      await Promise.all(fetchedVariants.map(async (variant) => {
        try {
          const imgRes = await ImageService.getFirstImageByDetailId(variant.id);
          variant.imageUrl = imgRes.data.name;
        } catch {
          variant.imageUrl = null;
        }
      }));

      variants.value = fetchedVariants;
    } else {
      variants.value = [];
    }
  } catch (error) {
    console.error("Lỗi tải dữ liệu:", error);
    alertDialog.value.show('Không thể tải danh sách biến thể.', 'Lỗi', 'error');
  }
};

const resetFilters = () => {
  filters.keyword = '';
  filters.color = '';
  filters.size = '';
  filters.status = 'all';
  pagination.currentPage = 1;
};

const openDeleteConfirm = async (variant) => {
  const isConfirmed = await confirmDialog.value.show(
    `Bạn có chắc muốn ẩn biến thể "${variant.code}" không?`,
    'Xác nhận xóa'
  );

  if (isConfirmed) {
    try {
      await ProductDetailService.softDeleteProductDetail(variant.id);
      variants.value = variants.value.filter(v => v.id !== variant.id);
      alertDialog.value.show('Đã ẩn biến thể thành công.', 'Thành công', 'success');
    } catch (error) {
      console.error(error);
      alertDialog.value.show('Có lỗi xảy ra khi xóa.', 'Lỗi', 'error');
    }
  }
};

const openImageModal = async (variant) => {
  try {
    const response = await ImageService.getImagesByDetailId(variant.id);
    currentVariantImages.value = response.data;
    showImageModal.value = true;
  } catch (error) {
    console.error(error);
    alertDialog.value.show('Không thể tải thư viện ảnh.', 'Lỗi', 'error');
  }
};

const closeImageModal = () => {
  showImageModal.value = false;
  currentVariantImages.value = [];
};

const goBack = () => router.back();

const formatCurrency = (value) => {
  if (!value && value !== 0) return '0 ₫';
  return new Intl.NumberFormat('vi-VN', { style: 'currency', currency: 'VND' }).format(value);
};

const getStatusText = (status) => {
  switch (status) {
    case 1: return 'Còn hàng';
    case 2: return 'Hết hàng';
    case 3: return 'Đã ẩn';
    default: return 'Ngừng bán';
  }
};

const getStatusType = (status) => {
  switch (status) {
    case 1: return 'success';
    case 2: return 'warning';
    case 3: return 'info';
    default: return 'danger';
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

:deep(.el-table), :deep(.el-button), :deep(.el-input__inner), :deep(.el-select) {
  font-family: 'Roboto', sans-serif !important;
  font-size: 15px;
}


.header-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 24px;
}

.page-title {
  font-size: 34px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 8px 0;
  text-transform: uppercase;
  letter-spacing: -0.5px;
}

.product-info {
  font-size: 15px;
  color: #606266;
  display: flex;
  align-items: center;
}

.highlight-name { color: #409eff; font-weight: 600; }
.label { color: #909399; margin-right: 5px; }
.value { font-weight: 500; color: #303133; }

.header-actions { display: flex; gap: 12px; }
.header-actions a { text-decoration: none; }

.main-card {
  border-radius: 8px;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
}


.filter-section {
  margin-bottom: 10px;
  background-color: #f9fafb;
  padding: 15px;
  border-radius: 6px;
  border: 1px solid #ebeef5;
}

.filter-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}


.product-img {
  width: 60px;
  height: 60px;
  border-radius: 6px;
  border: 2px solid #ebeef5;
  cursor: pointer;
  transition: all 0.3s ease;
  box-sizing: border-box;
}

.product-img:hover {
  border-color: #a0cfff;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.1);
  transform: none;
}

.no-image {
  width: 60px;
  height: 60px;
  border-radius: 6px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 11px;
  color: #909399;
}


.sku-text { font-weight: 600; color: #606266; font-family: 'Roboto', monospace; font-size: 14px; }
.size-text { font-weight: 500; background-color: #f0f2f5; padding: 2px 8px; border-radius: 4px; font-size: 13px; }
.price-text { font-weight: 700; color: #f56c6c; font-size: 15px; }
.action-group { display: flex; justify-content: center; gap: 8px; }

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
