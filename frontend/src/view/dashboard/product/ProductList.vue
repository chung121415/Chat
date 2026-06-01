<template>
  <div class="page-container">
    <el-card shadow="always" class="main-card">
      <div class="header-row">
        <h2 class="page-title">QUẢN LÝ SẢN PHẨM</h2>
        <router-link :to="{ name: 'AdminProductAdd' }">
          <el-button type="primary" size="large">
            <el-icon style="margin-right: 5px"><Plus /></el-icon> Thêm mới
          </el-button>
        </router-link>
      </div>

      <div class="filter-section">
        <el-row :gutter="15">
          <el-col :span="6">
            <span class="filter-label">Thông tin sản phẩm</span>
            <el-input v-model="filters.keyword" placeholder="Nhập tên hoặc mã SP..." clearable size="large">
              <template #prefix><el-icon><Search /></el-icon></template>
            </el-input>
          </el-col>

          <el-col :span="5">
            <span class="filter-label">Thương hiệu</span>
            <el-select v-model="filters.brandId" placeholder="Chọn thương hiệu" clearable style="width: 100%" size="large">
              <el-option label="Tất cả" value="" />
              <el-option
                v-for="brand in brands"
                :key="brand.id"
                :label="brand.name"
                :value="brand.id"
              />
            </el-select>
          </el-col>

          <el-col :span="5">
            <span class="filter-label">Danh mục</span>
            <el-select v-model="filters.categoryId" placeholder="Chọn danh mục" clearable style="width: 100%" size="large">
              <el-option label="Tất cả" value="" />
              <el-option
                v-for="cate in categories"
                :key="cate.id"
                :label="cate.name"
                :value="cate.id"
              />
            </el-select>
          </el-col>

          <el-col :span="4">
            <span class="filter-label">Trạng thái</span>
            <el-select v-model="filters.status" placeholder="Trạng thái" style="width: 100%" size="large">
              <el-option label="Tất cả" value="all" />
              <el-option label="Đang bán" value="active" />
              <el-option label="Ngừng bán" value="inactive" />
            </el-select>
          </el-col>

          <el-col :span="4">
            <span class="filter-label">Tồn kho ít hơn</span>
            <el-input-number
              v-model="filters.maxStock"
              :min="0"
              placeholder="VD: 10"
              controls-position="right"
              style="width: 100%"
              size="large"
            />
          </el-col>
        </el-row>
      </div>

      <el-table
        v-loading="loading"
        :data="paginatedProducts"
        style="width: 100%; margin-top: 25px"
        border
        stripe
        header-cell-class-name="table-header-custom"
        size="large"
      >
        <el-table-column label="STT" width="60" align="center">
          <template #default="{ $index }">
            {{ (pagination.currentPage - 1) * pagination.pageSize + $index + 1 }}
          </template>
        </el-table-column>

        <el-table-column label="Ảnh" width="80" align="center">
          <template #default="{ row }">
            <el-image
              v-if="row.imageUrl"
              class="product-img"
              :src="row.imageUrl"
              :preview-src-list="[row.imageUrl]"
              preview-teleported
              fit="cover"
            />
            <div v-else class="no-image">N/A</div>
          </template>
        </el-table-column>

        <el-table-column prop="code" label="Mã SP" width="100" align="center" show-overflow-tooltip />

        <el-table-column prop="name" label="Tên sản phẩm" min-width="150" align="center" show-overflow-tooltip>
          <template #default="{ row }">
            <span class="product-name-text">{{ row.name }}</span>
          </template>
        </el-table-column>

        <el-table-column prop="brandName" label="Thương hiệu" width="120" align="center" show-overflow-tooltip />

        <el-table-column prop="categoryName" label="Danh mục" width="120" align="center" show-overflow-tooltip />

        <el-table-column prop="quantity" label="Tồn kho" width="90" align="center" sortable />

        <el-table-column label="Trạng thái" width="120" align="center">
          <template #default="{ row }">
            <el-tag
              :type="row.status === 'active' ? 'success' : 'danger'"
              effect="dark"
              round
              size="default"
            >
              {{ row.status === 'active' ? 'ĐANG BÁN' : 'NGỪNG' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="Thao tác" width="110" align="center">
          <template #default="{ row }">
            <div class="action-buttons">
              <router-link :to="{ name: 'AdminProductDetailList', params: { id: row.id } }">
                <el-button circle type="primary" plain :icon="View" />
              </router-link>
              <router-link :to="{ name: 'AdminProductEdit', params: { id: row.id } }" style="margin-left: 8px">
                <el-button circle type="warning" plain :icon="Edit" />
              </router-link>
            </div>
          </template>
        </el-table-column>

        <template #empty>
          <el-empty description="Không tìm thấy sản phẩm phù hợp" :image-size="100" />
        </template>
      </el-table>

      <div class="pagination-row">
        <el-pagination
          v-model:current-page="pagination.currentPage"
          v-model:page-size="pagination.pageSize"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next, jumper"
          :total="filteredProducts.length"
          background
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue';
import { Search, Plus, View, Edit } from '@element-plus/icons-vue';
import productService from '@/services/ProductService.js';
import brandService from '@/services/BrandService.js';
import categoryService from '@/services/CategoryService.js';


const loading = ref(false);
const products = ref([]);
const brands = ref([]);
const categories = ref([]);

const filters = reactive({
  keyword: '',
  brandId: '',
  categoryId: '',
  status: 'all',
  maxStock: null
});

const pagination = reactive({
  currentPage: 1,
  pageSize: 10,
});


onMounted(async () => {
  await fetchProducts();
  await fetchFilterData();
});


const fetchProducts = async () => {
  loading.value = true;
  try {
    const response = await productService.getAllProducts();
    products.value = response.data.map(product => ({
      id: product.id,
      code: product.code,
      name: product.name,
      brandName: product.brand?.name || '—',
      brandId: product.brand?.id,
      categoryName: product.category?.name || '—',
      categoryId: product.category?.id,
      quantity: product.quantity || 0,
      status: product.status === 1 ? 'active' : 'inactive',
      imageUrl: product.imageUrl,
    }));
  } catch (error) {
    console.error("Lỗi tải sản phẩm:", error);
  } finally {
    loading.value = false;
  }
};

const fetchFilterData = async () => {
  try {
    const [brandRes, categoryRes] = await Promise.all([
      brandService.getAllBrands(),
      categoryService.getAllCategories()
    ]);
    brands.value = brandRes.data;
    categories.value = categoryRes.data;
  } catch (error) {
    console.error("Lỗi không tải được danh sách bộ lọc:", error);
  }
};


const filteredProducts = computed(() => {
  if (!Array.isArray(products.value)) return [];
  return products.value.filter(product => {
    const keyword = filters.keyword.toLowerCase();
    const matchesKeyword = product.name.toLowerCase().includes(keyword) ||
      product.code.toLowerCase().includes(keyword);
    const matchesBrand = !filters.brandId || product.brandId === filters.brandId;
    const matchesCategory = !filters.categoryId || product.categoryId === filters.categoryId;
    const matchesStatus = filters.status === 'all' || product.status === filters.status;
    const matchesStock = filters.maxStock === null || filters.maxStock === undefined || product.quantity <= filters.maxStock;
    return matchesKeyword && matchesBrand && matchesCategory && matchesStatus && matchesStock;
  });
});

const paginatedProducts = computed(() => {
  const start = (pagination.currentPage - 1) * pagination.pageSize;
  const end = start + pagination.pageSize;
  return filteredProducts.value.slice(start, end);
});
</script>

<style scoped>

@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');


.page-container {
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
  font-family: 'Roboto', sans-serif !important;
}


:deep(.el-table),
:deep(.el-input__inner),
:deep(.el-button),
:deep(.el-select),
:deep(.el-form-item__label) {
  font-family: 'Roboto', sans-serif !important;
}

.main-card {
  border-radius: 8px;
  border: none;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.08);
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  border-bottom: 2px solid #f0f2f5;
  padding-bottom: 15px;
}


.page-title {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
  letter-spacing: -0.5px;
  text-transform: uppercase;
}


.filter-section {
  background-color: #ffffff;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 15px;
  border: 1px solid #ebeef5;
}

.filter-label {
  display: block;
  font-size: 14px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 8px;
}


:deep(.el-table) {
  font-size: 15px !important;
}

:deep(.el-table .cell) {
  line-height: 1.6;
  padding: 8px 0;
}


:deep(.table-header-custom) {
  background-color: #f8f9fa !important;
  color: #606266;
  font-weight: 700;
  font-size: 14px;
  text-transform: uppercase;
  text-align: center !important; 
}


.product-img {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  border: 1px solid #ebeef5;
  box-shadow: 0 2px 4px rgba(0,0,0,0.05);
}

.no-image {
  width: 50px;
  height: 50px;
  border-radius: 6px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
}

.product-name-text {
  font-weight: 600;
  color: #2c3e50;
  font-size: 15px;
}

.action-buttons {
  display: flex;
  justify-content: center;
}

.pagination-row {
  margin-top: 30px;
  display: flex;
  justify-content: flex-end;
}
</style>
