<template>
  <div class="product-panel-container">
    <div class="panel-header-new">
      <div class="header-left">
        <span class="header-title">Sản phẩm</span>
      </div>

      <div class="header-controls">
        <el-input
          v-model="searchQuery"
          placeholder="Tìm tên, mã..."
          prefix-icon="Search"
          clearable
          size="default"
          class="search-input-modern"
        />

        <el-popover
          placement="bottom-end"
          :width="280"
          trigger="click"
          popper-class="filter-popover"
        >
          <template #reference>
            <div class="popover-trigger-wrapper">
              <el-badge :value="activeFiltersCount" :hidden="activeFiltersCount === 0" type="primary">
                <el-button size="default" class="control-btn" :class="{ 'active-filter': activeFiltersCount > 0 }">
                  <el-icon><Operation /></el-icon>
                  <span class="btn-text">Bộ lọc</span>
                </el-button>
              </el-badge>
            </div>
          </template>
          
          <div class="filter-popover-content">
            <h4 class="filter-popover-title">Bộ lọc nâng cao</h4>
            
            <div class="filter-group">
              <label>Màu sắc</label>
              <el-select v-model="filters.color" placeholder="Tất cả màu sắc" clearable class="w-full" size="default">
                <el-option v-for="c in allAttributes.colors" :key="c" :label="c" :value="c" />
              </el-select>
            </div>
            
            <div class="filter-group">
              <label>Kích cỡ</label>
              <el-select v-model="filters.size" placeholder="Tất cả kích cỡ" clearable class="w-full" size="default">
                <el-option v-for="s in allAttributes.sizes" :key="s" :label="s" :value="s" />
              </el-select>
            </div>
            
            <div class="filter-group">
              <label>Chất liệu</label>
              <el-select v-model="filters.material" placeholder="Tất cả chất liệu" clearable class="w-full" size="default">
                <el-option v-for="m in allAttributes.materials" :key="m" :label="m" :value="m" />
              </el-select>
            </div>
            
            <div class="filter-popover-footer">
              <el-button size="small" @click="clearFilters" :disabled="activeFiltersCount === 0">Đặt lại</el-button>
            </div>
          </div>
        </el-popover>

        <el-tooltip :content="sortOrder === 'desc' ? 'Mới nhất' : 'Cũ nhất'" placement="top">
          <el-button size="default" circle @click="toggleSort" class="control-btn circle">
            <el-icon :class="{ 'rotate-icon': sortOrder === 'asc' }"><Sort /></el-icon>
          </el-button>
        </el-tooltip>
        
        <el-tooltip :content="isCartOpen ? 'Thu nhỏ giỏ hàng' : 'Mở rộng giỏ hàng'" placement="top">
          <div class="cart-badge-wrapper">
            <el-button size="default" circle @click="$emit('toggle-cart')" class="control-btn circle cart-toggle-btn-modern">
              <el-icon>
                <ShoppingCart v-if="!isCartOpen" />
                <Close v-else />
              </el-icon>
            </el-button>
          </div>
        </el-tooltip>
      </div>
    </div>

    <div class="product-grid-wrapper custom-scrollbar">
      <div v-if="filteredProducts.length > 0" class="product-grid" :class="isCartOpen ? 'cols-3' : 'cols-5'">

        <div
          v-for="variant in filteredProducts"
          :key="variant.id"
          class="product-card"
          @click="$emit('product-clicked', variant)"
        >
          <div v-if="variant.salePrice !== null" class="badge-sale">
            -{{ calculateDiscountPercent(variant.originalPrice, variant.price) }}%
          </div>

          <div class="card-image">
            <el-image :src="variant.image" fit="cover" loading="lazy">
              <template #error>
                <div class="image-placeholder"><el-icon><Picture /></el-icon></div>
              </template>
            </el-image>
          </div>

          <div class="card-details">
            <div class="product-name" :title="variant.productName">{{ variant.productName }}</div>
            <div class="product-meta">
              <span class="code">#{{ variant.code }}</span>
            </div>
            <div class="tags">
              <span class="tag tag-color">{{ variant.colorName }}</span>
              <span class="tag tag-size">{{ variant.sizeName }}</span>
            </div>

            <div class="card-footer">
              <div class="stock">Kho: <b>{{ variant.stock }}</b></div>
              <div class="price-block">
                <div v-if="variant.salePrice" class="price-old">{{ formatCurrency(variant.originalPrice) }}</div>
                <div class="price-current" :class="{'text-red': variant.salePrice}">{{ formatCurrency(variant.price) }}</div>
              </div>
            </div>
          </div>
        </div>

      </div>
      <el-empty v-else description="Không tìm thấy sản phẩm" />
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue';
import { Search, SwitchButton, Picture, ShoppingCart, Sort, Operation, Close } from '@element-plus/icons-vue';

const props = defineProps({
  products: { type: Array, default: () => [] },
  formatCurrency: { type: Function, required: true },
  isCartOpen: { type: Boolean, default: true },
  allAttributes: { type: Object, default: () => ({ colors: [], sizes: [], materials: [] }) },
  cartItemCount: { type: Number, default: 0 }
});

const emit = defineEmits(['product-clicked', 'open-end-shift', 'toggle-cart']);
const searchQuery = ref('');
const sortOrder = ref('desc');
const filters = reactive({ color: '', size: '', material: '' });

const activeFiltersCount = computed(() => {
  let count = 0;
  if (filters.color) count++;
  if (filters.size) count++;
  if (filters.material) count++;
  return count;
});

const clearFilters = () => {
  filters.color = '';
  filters.size = '';
  filters.material = '';
};


const toggleSort = () => {
  sortOrder.value = sortOrder.value === 'desc' ? 'asc' : 'desc';
};

const filteredProducts = computed(() => {
  let result = [...props.products].filter(p => p.stock > 0);

  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase().trim();
    result = result.filter(v =>
      (v.productName?.toLowerCase().includes(q)) ||
      (v.code?.toLowerCase().includes(q))
    );
  }

  if (filters.color) result = result.filter(p => p.colorName === filters.color);
  if (filters.size) result = result.filter(p => p.sizeName === filters.size);
  if (filters.material) result = result.filter(p => p.materialName === filters.material);

  result.sort((a, b) => {
    const idA = a.id || 0;
    const idB = b.id || 0;
    if (sortOrder.value === 'desc') return idB - idA;
    return idA - idB;
  });

  return result;
});

const calculateDiscountPercent = (original, current) => {
  if (!original || original <= current) return 0;
  return Math.round(((original - current) / original) * 100);
};
</script>

<style scoped>
.product-panel-container { display: flex; flex-direction: column; height: 100%; background-color: #fff; }

.panel-header-new {
  height: 50px;
  padding: 0 12px;
  border-bottom: 1px solid #e5e7eb;
  display: flex;
  justify-content: space-between;
  align-items: center;
  background-color: #fff;
  flex-shrink: 0;
}
.header-title { font-size: 15px; font-weight: 700; color: #1f2937; }

.header-controls {
  display: flex;
  gap: 8px;
  align-items: center;
  min-width: 0;
}

.search-input-modern {
  width: 140px;
  transition: width 0.3s cubic-bezier(0.4, 0, 0.2, 1);
}
.search-input-modern:focus-within {
  width: 200px;
}
.search-input-modern :deep(.el-input__wrapper) {
  border-radius: 8px;
}

.control-btn {
  height: 32px;
  border-radius: 8px !important;
  transition: all 0.2s;
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 0 8px;
  border: 1px solid #dcdfe6;
  color: #4b5563;
  background: #fff;
}
.control-btn:hover {
  background: #f9fafb;
  color: #2563eb;
  border-color: #bfdbfe;
}
.control-btn.circle {
  width: 32px;
  height: 32px;
  padding: 0;
  justify-content: center;
  border-radius: 50% !important;
}
.active-filter {
  background: #eff6ff !important;
  color: #2563eb !important;
  border-color: #bfdbfe !important;
  font-weight: 600;
}
.btn-text {
  font-size: 13px;
  font-weight: 500;
}

.popover-trigger-wrapper, .cart-badge-wrapper {
  display: inline-block;
  height: 32px;
}

:global(.filter-popover) {
  padding: 16px !important;
  border-radius: 12px !important;
  box-shadow: 0 10px 25px -5px rgba(0, 0, 0, 0.1), 0 8px 10px -6px rgba(0, 0, 0, 0.1) !important;
  border: 1px solid #e5e7eb !important;
}
:global(.filter-popover-content) {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
:global(.filter-popover-title) {
  margin: 0 0 4px 0;
  font-size: 14px;
  font-weight: 700;
  color: #1f2937;
}
:global(.filter-group) {
  display: flex;
  flex-direction: column;
  gap: 6px;
}
:global(.filter-group label) {
  font-size: 12px;
  font-weight: 600;
  color: #4b5563;
}
:global(.filter-popover-footer) {
  margin-top: 4px;
  display: flex;
  justify-content: flex-end;
  border-top: 1px solid #f3f4f6;
  padding-top: 10px;
}
:global(.w-full) {
  width: 100%;
}

.product-grid-wrapper { flex: 1; overflow-y: auto; overflow-x: hidden; padding: 16px; background-color: #f3f4f6; }
.product-grid { display: grid; gap: 12px; }
.cols-3 { grid-template-columns: repeat(3, 1fr); }
.cols-5 { grid-template-columns: repeat(5, 1fr); }

@media (max-width: 1200px) {
  .cols-3 { grid-template-columns: repeat(2, 1fr); }
  .cols-5 { grid-template-columns: repeat(4, 1fr); }
}

.product-card {
  background: #fff;
  border-radius: 12px;
  overflow: hidden;
  cursor: pointer;
  border: none;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  transition: all 0.3s cubic-bezier(0.25, 0.8, 0.25, 1);
  position: relative;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 12px 24px rgba(0, 0, 0, 0.1);
}

.badge-sale {
  position: absolute;
  top: 10px;
  right: 10px;
  background: linear-gradient(135deg, #ff4d4f 0%, #f5222d 100%);
  color: #fff;
  font-size: 11px;
  font-weight: 800;
  padding: 4px 8px;
  border-radius: 6px;
  box-shadow: 0 2px 6px rgba(245, 34, 45, 0.3);
  z-index: 2;
}

.card-image { height: 180px; background: #fff; display: flex; align-items: center; justify-content: center; overflow: hidden; position: relative; }
.card-image :deep(.el-image) { width: 100%; height: 100%; }
.image-placeholder { font-size: 24px; color: #c0c4cc; }

.card-details { padding: 10px; flex: 1; display: flex; flex-direction: column; }
.product-name {
  font-size: 14px;
  font-weight: 600;
  color: #1f2937;
  margin-bottom: 6px;
  line-height: 1.4;
  height: 40px;
  overflow: hidden;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}
.product-meta { display: flex; justify-content: space-between; margin-bottom: 6px; font-size: 12px; color: #9ca3af; }

.tags { display: flex; gap: 4px; margin-bottom: 8px; }
.tag { font-size: 10px; padding: 2px 8px; border-radius: 20px; font-weight: 500; }
.tag-color { background: #f3f4f6; color: #4b5563; border: none; }
.tag-size { background: #eff6ff; color: #3b82f6; border: none; }

.card-footer { margin-top: auto; display: flex; justify-content: space-between; align-items: flex-end; border-top: 1px dashed #f3f4f6; padding-top: 8px; }
.stock { font-size: 12px; color: #6b7280; }
.price-block { text-align: right; }
.price-old { font-size: 11px; text-decoration: line-through; color: #9ca3af; }
.price-current { font-size: 16px; font-weight: 700; color: #111827; }
.text-red { color: #dc2626; }

.rotate-icon { transform: rotate(180deg); transition: transform 0.3s; }

.custom-scrollbar::-webkit-scrollbar { width: 5px; }
.custom-scrollbar::-webkit-scrollbar-thumb { background: rgba(0, 0, 0, 0.15); border-radius: 10px; }
.custom-scrollbar::-webkit-scrollbar-track { background: transparent; }
</style>
