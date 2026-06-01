<template>
  <div class="product-card">
    <div class="card-image-container" :class="{ dimmed: selectedColorOutOfStock }">
      <router-link :to="productUrl">
        <img
          :src="currentImageUrl || 'default-placeholder.jpg'"
          :alt="`Hình ảnh ${product.name}`"
          class="product-image"
          loading="lazy"
        />
      </router-link>
      <div v-if="product.isOutOfStock" class="out-of-stock-label">HẾT HÀNG</div>
      <div v-if="discountPercent > 0" class="discount-badge">-{{ discountPercent }}%</div>

      <div v-if="selectedColorOutOfStock" class="oos-panel">
        <span>Hết hàng</span>
      </div>
    </div>

    <div class="card-details">
      <router-link :to="productUrl" class="product-name-link">
        <h3 class="product-name">{{ product.name }}</h3>
      </router-link>

      <div class="product-price-wrapper">
        <span class="current-price">{{ formatPrice(product.price) }}</span>
        <span v-if="product.originalPrice && product.originalPrice > product.price" class="original-price">
          {{ formatPrice(product.originalPrice) }}
        </span>
      </div>

      <div class="color-swatches-wrapper">
        <div v-if="product.colors && product.colors.length > 0" class="color-swatches">
          <span
            v-for="color in product.colors"
            :key="color.id"
            class="swatch"
            :class="{ 'out-of-stock': color.isOutOfStock }"
            :style="{ backgroundColor: color.code || 'grey' }"
            :title="color.name"
            @click.prevent="changeImage(color)"
          >
            <span v-if="color.isOutOfStock" class="slash-overlay"></span>
          </span>
        </div>
        <div v-else class="swatch-placeholder"></div>
        <button
          class="btn-add-to-bag"
          title="Thêm vào giỏ"
          @click.stop="openQuickViewModal"
          :disabled="product.isOutOfStock"
        >
          <i class="fa-solid fa-bag-shopping"></i>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, ref } from 'vue';
import { useCartStore } from '@/stores/CartStore.js';

const { product } = defineProps({
  product: {
    type: Object,
    required: true,
  },
});

const cartStore = useCartStore();
const currentImageUrl = ref(product.imageUrl);
const selectedColorOutOfStock = ref(product.isOutOfStock);

const discountPercent = computed(() => {
  if (product.originalPrice && product.originalPrice > product.price) {
    return Math.round((product.originalPrice - product.price) * 100 / product.originalPrice);
  }
  return 0;
});

const changeImage = (color) => {
  if (color.imageUrl) {
    currentImageUrl.value = color.imageUrl;
  }
  selectedColorOutOfStock.value = color.isOutOfStock;
};

const formatPrice = (value) => {
  if (typeof value !== 'number') return '';
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
  }).format(value);
};

const productUrl = computed(() => {
  return `/shop/product/${product.id}`;
});

const openQuickViewModal = () => {
  if (product.isOutOfStock) {
    alert("Sản phẩm này hiện đã hết hàng!");
    return;
  }
  cartStore.openQuickView(product);
};
</script>

<style scoped>
.product-card {
  font-family: 'Roboto', sans-serif;
  background: #fff;
  border: 1px solid #f0f0f0;
  border-radius: 12px;
  overflow: hidden;
  transition: transform 0.25s ease, box-shadow 0.25s ease, border-color 0.25s ease;
  cursor: pointer;
  display: flex;
  flex-direction: column;
}

.product-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 10px 25px rgba(0,0,0,0.06);
  border-color: #cbd5e1;
}

.card-image-container {
  position: relative;
  overflow: hidden;
  aspect-ratio: 4 / 5;
  background-color: #f8f8f8;
}

.product-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  transition: transform 0.3s ease, filter 0.3s ease;
}

.product-card:hover .product-image {
  transform: scale(1.05);
}

.out-of-stock-label {
  position: absolute;
  top: 10px;
  left: 10px;
  background-color: #333;
  color: #fff;
  padding: 4px 8px;
  font-size: 11px;
  font-weight: 500;
  z-index: 10;
  border-radius: 2px;
}

.discount-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: #ef4444; 
  color: #fff;
  padding: 4px 8px;
  font-size: 11px;
  font-weight: 700;
  z-index: 10;
  border-radius: 6px;
  box-shadow: 0 2px 8px rgba(239, 68, 68, 0.3);
}

.card-image-container.dimmed .product-image {
  filter: brightness(0.7);
}

.oos-panel {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background-color: rgba(0, 0, 0, 0.6);
  color: white;
  padding: 8px 16px;
  border-radius: 4px;
  font-weight: 600;
  font-size: 0.9rem;
  z-index: 5;
}

.card-details {
  padding: 10px 12px 12px 12px;
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex-grow: 1;
  text-align: left;
}

.product-name-link {
  text-decoration: none;
  color: inherit;
  margin-bottom: 4px;
}

.product-name {
  font-size: 14px;
  font-weight: 600;
  color: #111827;
  margin: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-name-link:hover .product-name {
  text-decoration: underline;
}

.product-price-wrapper {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin-bottom: 8px;
}

.current-price {
  font-size: 15px;
  font-weight: 700;
  color: #b91c1c;
}

.original-price {
  font-size: 12px;
  color: #888;
  text-decoration: line-through;
  white-space: nowrap;
}

.color-swatches-wrapper {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: auto;
  min-height: 36px;
}

.color-swatches {
  display: flex;
  gap: 4px;
}

.swatch-placeholder {
  min-height: 12px;
  min-width: 1px;
}

.swatch {
  width: 16px;
  height: 16px;
  border-radius: 4px;
  border: 1px solid #ccc;
  cursor: pointer;
  transition: transform 0.2s, border-color 0.2s;
  position: relative;
}

.swatch:hover {
  transform: scale(1.1);
  border-color: #333;
}

.swatch.out-of-stock {
  opacity: 0.7;
  background: #f8f8f8 !important;
  cursor: not-allowed;
}

.swatch.out-of-stock .slash-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%) rotate(-45deg);
  width: 120%;
  height: 2px;
  background-color: #555;
  z-index: 1;
}

.btn-add-to-bag {
  background: none;
  border: 1px solid #ccc;
  border-radius: 50%;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  flex-shrink: 0;
  opacity: 0;
  visibility: hidden;
  transform: translateY(10px) scale(0.9);
  transition: all 0.35s cubic-bezier(0.4, 0, 0.2, 1);
}
.product-card:hover .btn-add-to-bag {
  opacity: 1;
  visibility: visible;
  transform: translateY(0) scale(1);
}
.btn-add-to-bag i {
  font-size: 18px;
  color: #333;
}
.btn-add-to-bag:hover {
  background: #f1f1f1;
  border-color: #888;
}
.btn-add-to-bag:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
