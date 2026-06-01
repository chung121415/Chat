<template>
  <div class="page-container">
    <aside class="filter-sidebar">
      <h2 class="filter-title">Bộ lọc</h2>

      <div class="filter-section">
        <h3 class="section-title" @click="toggleSection('category')">
          Danh mục sản phẩm
          <span class="toggle-icon">{{ expandedSections.category ? '−' : '+' }}</span>
        </h3>
        <div v-if="expandedSections.category" class="section-content">
          <label class="filter-option">
            <input type="radio" v-model="filters.categoryId" :value="null" @change="applyFilters" />
            <span>Sản phẩm mới</span>
          </label>
          <label v-for="category in categories" :key="category.id" class="filter-option">
            <input type="radio" v-model="filters.categoryId" :value="category.id" @change="applyFilters" />
            <span>{{ category.name }}</span>
          </label>
        </div>
      </div>

      <div class="filter-section">
        <h3 class="section-title" @click="toggleSection('brand')">
          Thương hiệu
          <span class="controls">
            <span
              v-if="filters.brandIds.length > 0"
              class="clear-section"
              @click.stop="clearBrandFilter"
            >
              <span class="material-symbols-outlined">close</span>
            </span>
            <span class="toggle-icon">{{ expandedSections.brand ? '−' : '+' }}</span>
          </span>
        </h3>
        <div v-if="expandedSections.brand" class="section-content">
          <label v-for="brand in brands" :key="brand.id" class="filter-option">
            <input
              type="checkbox"
              :value="brand.id"
              v-model="filters.brandIds"
              @change="applyFilters"
            />
            <span>{{ brand.name }}</span>
          </label>
        </div>
      </div>
      <div class="filter-section">
        <h3 class="section-title" @click="toggleSection('price')">
          Khoảng giá
          <span class="toggle-icon">{{ expandedSections.price ? '−' : '+' }}</span>
        </h3>
        <div v-if="expandedSections.price" class="section-content">
          <div class="price-range">
            <div class="price-inputs">
              <input
                type="number"
                v-model.number="filters.minPrice"
                :min="priceRange.min"
                :max="priceRange.max"
                @change="applyFilters"
                placeholder="0đ"
              />
              <span>-</span>
              <input
                type="number"
                v-model.number="filters.maxPrice"
                :min="priceRange.min"
                :max="priceRange.max"
                @change="applyFilters"
                :placeholder="`${formatPrice(priceRange.max)}đ`"
              />
            </div>
            <div class="price-labels">
              <span>{{ formatPrice(filters.minPrice) }}đ</span>
              <span>{{ formatPrice(filters.maxPrice) }}đ</span>
            </div>
          </div>
        </div>
      </div>

      <div class="filter-section">
        <h3 class="section-title" @click="toggleSection('color')">
          Màu sắc
          <span class="controls">
            <span
              v-if="filters.colorIds.length > 0"
              class="clear-section"
              @click.stop="clearColorFilter"
            >
              <span class="material-symbols-outlined">close</span>
            </span>
            <span class="toggle-icon">{{ expandedSections.color ? '−' : '+' }}</span>
          </span>
        </h3>
        <div v-if="expandedSections.color" class="section-content color-swatch-list">
          <label v-for="color in colors" :key="color.id" class="swatch-label">
            <input
              type="checkbox"
              :value="color.id"
              v-model="filters.colorIds"
              @change="applyFilters"
              class="swatch-input"
            />
            <span class="swatch-box-circle" :style="{ backgroundColor: color.code || 'grey' }" :title="color.name"></span>
          </label>
        </div>
      </div>

      <div class="filter-section">
        <h3 class="section-title" @click="toggleSection('size')">
          Size
          <span class="controls">
            <span
              v-if="filters.sizeIds.length > 0"
              class="clear-section"
              @click.stop="clearSizeFilter"
            >
              <span class="material-symbols-outlined">close</span>
            </span>
            <span class="toggle-icon">{{ expandedSections.size ? '−' : '+' }}</span>
          </span>
        </h3>
        <div v-if="expandedSections.size" class="section-content size-options">
          <label v-for="size in sizes" :key="size.id" class="size-btn">
            <input
              type="checkbox"
              :value="size.id"
              v-model="filters.sizeIds"
              @change="applyFilters"
            />
            <span>{{ size.name }}</span>
          </label>
        </div>
      </div>

      <button @click="clearFilters" class="clear-filters-btn">Xóa bộ lọc</button>
    </aside>

    <main class="main-content">
      <div class="content-header">
        <h1 class="page-title">
          {{ getCurrentCategoryName() }}
          <span class="product-count">{{ totalProducts }} sản phẩm</span> </h1>
        <div class="sort-controls">
          <label>Sắp xếp theo</label>
          <select v-model="filters.sortBy" @change="applyFilters" class="sort-select">
            <option value="newest">Sản phẩm nổi bật</option>
            <option value="price-asc">Giá: Thấp đến cao</option>
            <option value="price-desc">Giá: Cao đến thấp</option>
            <option value="name">Tên: A-Z</option>
          </select>
        </div>
      </div>
      <div class="main-product-area">
        <div v-if="loading" class="loading-spinner">Đang tải sản phẩm...</div>

        <div v-else-if="products.length > 0" class="product-grid">
          <ProductCard
            v-for="product in products" :key="product.id"
            :product="product"
          />
        </div>

        <div v-else class="empty-state">Không tìm thấy sản phẩm nào phù hợp với bộ lọc.</div>
      </div>
      <div v-if="totalPages > 1" class="pagination-controls">
        <button
          @click="goToPage(currentPage - 1)"
          :disabled="currentPage === 1"
          class="page-btn"
        >
          &lt; Trước
        </button>

        <button
          v-for="page in totalPages"
          :key="page"
          @click="goToPage(page)"
          :class="['page-btn', { active: currentPage === page }]"
        >
          {{ page }}
        </button>

        <button
          @click="goToPage(currentPage + 1)"
          :disabled="currentPage === totalPages"
          class="page-btn"
        >
          Sau &gt;
        </button>
      </div>
    </main>
  </div>
</template>

<script setup>
import { ref, onMounted, watch } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import ProductCard from '@/components/ProductCard.vue';
import ShopService from '@/services/ShopService.js';

const route = useRoute();
const router = useRouter();
const currentPage = ref(1);
const itemsPerPage = 9;
const totalPages = ref(1);
const totalProducts = ref(0);

const products = ref([]);
const loading = ref(true);

const categories = ref([]);
const colors = ref([]);
const sizes = ref([]);
const brands = ref([]); 
const priceRange = ref({ min: 0, max: 3000000 });

const filters = ref({
  categoryId: null,
  minPrice: 0,
  maxPrice: 3000000,
  colorIds: [],
  sizeIds: [],
  brandIds: [], 
  sortBy: 'newest',
  keyword: ''
});

const expandedSections = ref({
  category: true,
  price: false,
  color: false,
  size: false,
  brand: false 
});

const loadFilterOptions = async () => {
  try {
    const [categoriesRes, colorsRes, sizesRes, priceRangeRes, brandsRes] = await Promise.all([ 
      ShopService.getCategories(),
      ShopService.getColors(),
      ShopService.getSizes(),
      ShopService.getPriceRange(),
      ShopService.getBrands() 
    ]);

    categories.value = categoriesRes.data;
    colors.value = colorsRes.data;
    sizes.value = sizesRes.data;
    priceRange.value = priceRangeRes.data;
    brands.value = brandsRes.data; 

    filters.value.minPrice = priceRange.value.min;
    filters.value.maxPrice = priceRange.value.max;
  } catch (error) {
    console.error('Lỗi khi tải filter options:', error);
  }
};

const fetchProducts = async () => {
  loading.value = true;
  try {
    const response = await ShopService.getPublicProducts(
      filters.value,
      currentPage.value,
      itemsPerPage
    );
    const pageData = response.data;
    products.value = pageData.content;
    totalPages.value = pageData.totalPages;
    totalProducts.value = pageData.totalElements;
  } catch (error) {
    console.error('Lỗi khi tải sản phẩm:', error);
    products.value = [];
    totalPages.value = 1;
    totalProducts.value = 0;
  } finally {
    loading.value = false;
  }
};

const applyFilters = () => {
  currentPage.value = 1;
  fetchProducts();
};

const clearColorFilter = () => {
  filters.value.colorIds = [];
  applyFilters();
};

const clearSizeFilter = () => {
  filters.value.sizeIds = [];
  applyFilters();
};


const clearBrandFilter = () => {
  filters.value.brandIds = [];
  applyFilters();
};

const clearFilters = () => {
  filters.value = {
    categoryId: null,
    minPrice: priceRange.value.min,
    maxPrice: priceRange.value.max,
    colorIds: [],
    sizeIds: [],
    brandIds: [], 
    sortBy: 'newest',
    keyword: ''
  };
  currentPage.value = 1;
  router.push({ name: 'ProductUser' });
  fetchProducts();
};

const toggleSection = (section) => {
  expandedSections.value[section] = !expandedSections.value[section];
};

const formatPrice = (price) => {
  return new Intl.NumberFormat('vi-VN').format(price);
};

const getCurrentCategoryName = () => {
  if (filters.value.keyword) {
    return `Kết quả tìm kiếm cho "${filters.value.keyword}"`;
  }
  if (!filters.value.categoryId) {
    return 'Sản phẩm mới';
  }
  const category = categories.value.find(c => c.id === filters.value.categoryId);
  return category ? category.name : 'Sản phẩm mới';
};

const goToPage = (page) => {
  if (page >= 1 && page <= totalPages.value && page !== currentPage.value) {
    currentPage.value = page;
    fetchProducts();
    window.scrollTo({ top: 0, behavior: 'smooth' });
  }
};

watch(() => route.query.keyword, (newKeyword) => {
  filters.value.keyword = newKeyword || '';
  currentPage.value = 1;
  fetchProducts();
});

onMounted(async () => {
  if (route.query.keyword) {
    filters.value.keyword = route.query.keyword;
  }
  await loadFilterOptions();
  await fetchProducts();
});
</script>


<style scoped>
.page-container {
  display: flex;
  max-width: 1400px;
  margin: 0 auto;
  padding: 30px 15px;
  gap: 30px;
  font-family: 'Roboto', sans-serif;
}

.filter-sidebar {
  flex: 0 0 240px;
  background: #fff;
  border: 1px solid #eee;
  border-radius: 8px;
  padding: 20px;
  height: fit-content;
  position: sticky;
  top: 20px;
}

.filter-title {
  font-size: 1.25rem;
  font-weight: 600;
  margin: 0 0 20px 0;
  color: #222;
}

.filter-section {
  border-bottom: 1px solid #f0f0f0;
  padding: 15px 0;
}
.filter-section:last-of-type {
  border-bottom: none;
}

.section-title {
  font-size: 1rem;
  font-weight: 600;
  margin: 0 0 12px 0;
  color: #222;
  cursor: pointer;
  display: flex;
  justify-content: space-between;
  align-items: center;
  user-select: none;
}

.toggle-icon {
  font-size: 1.25rem;
  font-weight: 400;
  color: #666;
}

.section-content {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.filter-option {
  display: flex;
  align-items: center;
  gap: 10px;
  cursor: pointer;
  font-size: 0.9rem;
  color: #555;
}
.filter-option:hover {
  color: #000;
}
.filter-option input[type="radio"],
.filter-option input[type="checkbox"] {
  cursor: pointer;
  width: 16px;
  height: 16px;
}

.price-range {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.price-inputs {
  display: flex;
  align-items: center;
  gap: 8px;
}
.price-inputs input {
  flex: 1;
  padding: 10px;
  border: 1px solid #ddd;
  border-radius: 4px;
  font-size: 0.9rem;
  font-family: 'Roboto', sans-serif;
}
.price-labels {
  display: flex;
  justify-content: space-between;
  font-size: 0.85rem;
  color: #666;
}

.color-swatch-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
  padding: 5px 0;
}
.swatch-label {
  position: relative;
  cursor: pointer;
  display: block;
  margin: 0;
}
.swatch-input {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
  overflow: hidden;
}
.swatch-box-circle {
  display: block;
  width: 28px;
  height: 28px;
  border-radius: 50%;
  border: 1px solid rgba(0, 0, 0, 0.15);
  box-shadow: inset 0 1px 3px rgba(0,0,0,0.1);
  transition: all 0.25s cubic-bezier(0.4, 0, 0.2, 1);
}
.swatch-label:hover .swatch-box-circle {
  transform: scale(1.15);
  border-color: rgba(0,0,0,0.3);
}
.swatch-input:checked + .swatch-box-circle {
  transform: scale(1.1);
  box-shadow: 0 0 0 2px #fff, 0 0 0 4px #1f2937;
  border-color: #1f2937;
}

.size-options {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 5px 0;
}
.size-btn {
  position: relative;
  cursor: pointer;
}
.size-btn input {
  position: absolute;
  opacity: 0;
  width: 0;
  height: 0;
  overflow: hidden;
}
.size-btn span {
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 40px;
  height: 40px;
  padding: 0 8px;
  border: 1px solid #e2e8f0;
  border-radius: 6px;
  font-size: 0.85rem;
  font-weight: 600;
  color: #1f2937;
  background-color: #fff;
  transition: all 0.2s ease;
}
.size-btn:hover span {
  border-color: #1f2937;
  background-color: #f9fafb;
}
.size-btn input:checked + span {
  background-color: #1f2937;
  color: #fff;
  border-color: #1f2937;
}

.clear-filters-btn {
  width: 100%;
  padding: 12px;
  margin-top: 20px;
  background: #fff;
  border: 1px solid #333;
  border-radius: 4px;
  font-size: 0.9rem;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  font-family: 'Roboto', sans-serif;
  text-transform: uppercase;
}
.clear-filters-btn:hover {
  background: #333;
  color: #fff;
}

.main-content {
  flex: 1;
  min-width: 0;
  background-color: transparent;
  padding: 0;
}

.content-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 25px;
  flex-wrap: wrap;
  gap: 15px;
  background: #ffffff;
  border: 1px solid #eaeaea;
  border-radius: 12px;
  padding: 16px 24px;
  box-shadow: 0 2px 8px rgba(0,0,0,0.02);
}
.page-title {
  font-size: 1.35rem;
  font-weight: 700;
  margin: 0;
  color: #111827;
  display: flex;
  align-items: center;
  gap: 10px;
  letter-spacing: -0.5px;
}
.product-count {
  font-size: 0.82rem;
  font-weight: 600;
  color: #4b5563;
  background-color: #f3f4f6;
  padding: 4px 12px;
  border-radius: 30px;
  display: inline-flex;
  align-items: center;
}
.sort-controls {
  display: flex;
  align-items: center;
  gap: 12px;
}
.sort-controls label {
  font-size: 0.9rem;
  color: #4b5563;
  font-weight: 500;
}
.sort-select {
  padding: 10px 36px 10px 16px;
  border: 1.5px solid #e2e8f0;
  border-radius: 8px;
  font-size: 0.9rem;
  font-family: 'Roboto', sans-serif;
  font-weight: 500;
  color: #1f2937;
  cursor: pointer;
  background-color: #fff;
  transition: all 0.2s ease-in-out;
  -webkit-appearance: none;
  -moz-appearance: none;
  appearance: none;
  background-image: url("data:image/svg+xml;charset=utf-8,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='none' stroke='%234b5563' stroke-width='2' stroke-linecap='round' stroke-linejoin='round'%3E%3Cpolyline points='6 9 12 15 18 9'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 12px center;
  background-size: 16px;
}
.sort-select:hover {
  border-color: #94a3b8;
  background-color: #f8fafc;
}
.sort-select:focus {
  border-color: #1f2937;
  outline: none;
  box-shadow: 0 0 0 3px rgba(31,41,55,0.08);
}

.product-grid {
  display: grid;
  
  grid-template-columns: repeat(3, 1fr);
  gap: 28px;
}

.loading-spinner,
.empty-state {
  text-align: center;
  padding: 50px;
  font-size: 1.1rem;
  color: #888;
}

.pagination-controls {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  margin-top: 40px;
}
.page-btn {
  padding: 10px 16px;
  border: 1px solid #ddd;
  background: #fff;
  cursor: pointer;
  font-family: 'Roboto', sans-serif;
  font-size: 0.9rem;
  font-weight: 500;
  border-radius: 4px;
  transition: background 0.2s, color 0.2s;
}
.page-btn:hover:not(:disabled) {
  background: #f0f0f0;
}
.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
.page-btn.active {
  background: #333;
  color: #fff;
  border-color: #333;
}

@media (max-width: 1024px) {
  .page-container {
    flex-direction: column;
  }
  .filter-sidebar {
    flex: none;
    position: static;
    width: 100%;
  }
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .content-header {
    flex-direction: column;
    align-items: flex-start;
  }
  .product-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 15px;
  }
  .size-options {
    gap: 6px;
  }
  .color-swatch-list {
    gap: 8px;
  }
}

.controls {
  display: flex;
  align-items: center;
  gap: 8px;
}
.clear-section {
  font-size: 16px;
  color: #888;
  cursor: pointer;
  border-radius: 50%;
  padding: 2px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s, color 0.2s;
}
.clear-section:hover {
  background-color: #f1f1f1;
  color: #E53935;
}
.clear-section .material-symbols-outlined {
  font-size: 18px;
}
.main-product-area {
  min-height: 600px;
}
</style>
