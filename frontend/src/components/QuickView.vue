<template>
  <div v-if="cartStore.isQuickViewOpen" class="quick-view-overlay" @click.self="close">
    <div class="quick-view-drawer" :class="{ 'is-open': cartStore.isQuickViewOpen }">
      <div class="sidebar-header">
        <h3>TUỲ CHỌN SẢN PHẨM</h3>
        <button class="close-btn" @click="close">
          <i class="fas fa-times"></i>
        </button>
      </div>

      <div v-if="!product" class="loading-state">
        <p>Đang tải chi tiết...</p>
      </div>

      <div v-else class="quick-view-content">
        <div class="product-summary">
          <img :src="mainImage" :alt="product.name" class="product-image" />
          <div class="product-meta">
            <h4 class="product-name">{{ product.name }}</h4>
            <div class="price">
              <span class="current">{{ formatPrice(selectedVariant.price) }}</span>
              <span class="old" v-if="selectedVariant.originalPrice > selectedVariant.price">
                {{ formatPrice(selectedVariant.originalPrice) }}
              </span>
            </div>
            <p class="sku-line">SKU: <strong>{{ cleanSku(selectedVariant.sku) }}</strong></p>
          </div>
        </div>

        <div class="product-options">
          <div class="option-group">
            <label>Màu sắc: <strong>{{ selectedColorName }}</strong></label>
            <div class="option-buttons color-swatches">
              <button
                v-for="color in product.availableColors"
                :key="color.id"
                :class="{ selected: selectedColorId === color.id, 'out-of-stock-option': !isColorAvailableForSelectedSize(color.id) }"
                @click="selectColor(color.id)"
                :disabled="!isColorAvailableForSelectedSize(color.id)"
                :title="color.name"
                :style="{ backgroundColor: color.code || 'grey' }"
                class="swatch-square"
              >
                <span v-if="!isColorAvailableForSelectedSize(color.id)" class="slash-overlay"></span>
              </button>
            </div>
          </div>

          <div class="option-group">
            <label>Kích thước:</label>
            <div class="option-buttons size-options">
              <button
                v-for="size in product.availableSizes"
                :key="size.id"
                :class="{ selected: selectedSizeId === size.id, 'out-of-stock-option': !isSizeAvailableForSelectedColor(size.id) }"
                @click="selectSize(size.id)"
                :disabled="!isSizeAvailableForSelectedColor(size.id)"
              >
                {{ size.name }}
                <span v-if="!isSizeAvailableForSelectedColor(size.id)" class="slash-overlay"></span>
              </button>
            </div>
          </div>

          <div class="option-group quantity-selector-wrapper">
            <label>Số lượng</label>
            <div class="quantity-selector">
              <button @click="changeQty(-1)" :disabled="selectedVariant.isOutOfStock || quantity <= 1">-</button>
              <input type="number" v-model.number="quantity" min="1" :max="Math.min(selectedVariant.quantity, 10)" @change="checkQty" :disabled="selectedVariant.isOutOfStock" />
              <button @click="changeQty(1)" :disabled="selectedVariant.isOutOfStock || quantity >= Math.min(selectedVariant.quantity, 10)">+</button>
            </div>
            <p class="stock-status" v-if="selectedVariant.isOutOfStock">Sản phẩm hết hàng</p>
            <p class="stock-status in-stock" v-else-if="selectedVariant.quantity > 0">
              Còn hàng ({{ selectedVariant.quantity }} sản phẩm có sẵn)
            </p>
          </div>
        </div>
      </div>

      <div class="quick-view-footer">
        <button
          class="add-to-cart-btn"
          :class="{ 'out-of-stock-btn': selectedVariant.isOutOfStock }"
          @click="handleAddToCart"
          :disabled="selectedVariant.isOutOfStock"
        >
          {{ selectedVariant.isOutOfStock ? 'HẾT HÀNG' : 'THÊM VÀO GIỎ' }}
        </button>
      </div>
    </div>

    <AppModal ref="modal" />
  </div>
</template>

<script setup>
import { ref, computed, watch } from 'vue';
import { useCartStore } from '@/stores/cartStore.js';
import AppModal from '@/components/AppModal.vue';

const cartStore = useCartStore();
const product = computed(() => cartStore.quickViewProduct);

const modal = ref(null);
const selectedColorId = ref(null);
const selectedSizeId = ref(null);
const quantity = ref(1);

const formatPrice = (value) => {
  if (value === null || typeof value === 'undefined' || isNaN(value)) return '0₫';
  return new Intl.NumberFormat('vi-VN', {
    style: 'currency',
    currency: 'VND',
  }).format(value);
};

const close = () => {
  cartStore.closeQuickView();
};

const mainImage = computed(() => {
  if (!product.value) return 'default-placeholder.jpg';
  const variantsForColor = product.value.variants.filter(
    v => v.colorId === selectedColorId.value
  );
  const images = variantsForColor.flatMap(v => v.images || []);
  if (images.length > 0) return images[0];
  return product.value.imageUrl || 'default-placeholder.jpg';
});

const selectedVariant = computed(() => {
  if (!product.value) {
    return { id: null, price: 0, originalPrice: 0, quantity: 0, sku: '', isOutOfStock: true };
  }
  const variant = product.value.variants.find(
    (v) => v.colorId === selectedColorId.value && v.sizeId === selectedSizeId.value
  );
  if (variant) {
    return {
      id: variant.id,
      price: variant.price,
      originalPrice: variant.originalPrice,
      quantity: variant.quantity,
      sku: variant.sku || (product.value.sku ? product.value.sku : `PROD-${product.value.id}`),
      isOutOfStock: variant.quantity <= 0,
    };
  }
  return { id: null, price: 0, originalPrice: 0, quantity: 0, sku: 'N/A', isOutOfStock: true };
});

const selectedColorName = computed(() => {
  if (!product.value || selectedColorId.value == null) return '';
  const color = product.value.availableColors.find(c => c.id === selectedColorId.value);
  return color ? color.name : '';
});

const selectColor = (colorId) => {
  selectedColorId.value = colorId;
  syncSelections('color');
};

const selectSize = (sizeId) => {
  selectedSizeId.value = sizeId;
  syncSelections('size');
};

const isSizeAvailable = (sizeId) => {
  if (!product.value) return false;
  return product.value.variants.some(v => v.sizeId === sizeId && v.quantity > 0);
};

const isColorAvailable = (colorId) => {
  if (!product.value) return false;
  return product.value.variants.some(v => v.colorId === colorId && v.quantity > 0);
};

const isSizeAvailableForSelectedColor = (sizeId) => {
  if (!product.value) return true;
  if (selectedColorId.value === null) return isSizeAvailable(sizeId);
  return product.value.variants.some(v => v.sizeId === sizeId && v.colorId === selectedColorId.value && v.quantity > 0);
};

const isColorAvailableForSelectedSize = (colorId) => {
  if (!product.value) return true;
  if (selectedSizeId.value === null) return isColorAvailable(colorId);
  return product.value.variants.some(v => v.colorId === colorId && v.sizeId === selectedSizeId.value && v.quantity > 0);
};

const changeQty = (amount) => {
  const newQty = quantity.value + amount;
  checkQty(newQty);
};

const checkQty = (newQty = quantity.value) => {
  if (selectedVariant.value.isOutOfStock) {
    quantity.value = 0;
    return;
  }
  const maxAllowed = Math.min(selectedVariant.value.quantity, 10);
  if (newQty < 1) {
    quantity.value = 1;
  } else if (newQty > maxAllowed) {
    quantity.value = maxAllowed;
    if (maxAllowed === 10 && newQty > 10) {
      modal.value.show({
        title: 'Thông báo',
        message: 'Số lượng tối đa cho mỗi sản phẩm là 10.',
        isConfirm: false
      });
    }
  } else {
    quantity.value = newQty;
  }
};

const syncSelections = (changed) => {
  if (!product.value || product.value.variants.length === 0) return;
  let currentSelectedVariant = product.value.variants.find(
    v => v.colorId === selectedColorId.value && v.sizeId === selectedSizeId.value
  );

  if (!currentSelectedVariant || currentSelectedVariant.quantity <= 0) {
    if (changed === 'color') {
      const firstAvailableSize = product.value.variants.find(
        v => v.colorId === selectedColorId.value && v.quantity > 0
      );
      if (firstAvailableSize) {
        selectedSizeId.value = firstAvailableSize.sizeId;
      }
    } else if (changed === 'size') {
      const firstAvailableColor = product.value.variants.find(
        v => v.sizeId === selectedSizeId.value && v.quantity > 0
      );
      if (firstAvailableColor) {
        selectedColorId.value = firstAvailableColor.colorId;
      }
    }
  }
  checkQty();
};

const cleanSku = (sku) => {
  if (sku && sku.includes('-')) {
    const parts = sku.split('-');
    const lastPart = parts[parts.length - 1];
    if (!isNaN(lastPart) && parts.length > 1) {
      return parts.slice(0, parts.length - 1).join('-');
    }
  }
  return sku;
};

const handleAddToCart = async () => {
  if (selectedVariant.value.isOutOfStock) {
    await modal.value.show({
      title: 'Hết hàng',
      message: 'Rất tiếc, sản phẩm này hiện đã hết hàng.',
      isConfirm: false
    });
    return;
  }
  if (quantity.value <= 0) {
    await modal.value.show({
      title: 'Số lượng không hợp lệ',
      message: 'Vui lòng chọn ít nhất 1 sản phẩm.',
      isConfirm: false
    });
    return;
  }

  const selectedColorObject = product.value.availableColors.find(
    c => c.id === selectedColorId.value
  );
  const selectedSizeObject = product.value.availableSizes.find(
    s => s.id === selectedSizeId.value
  );

  if (!selectedColorObject || !selectedSizeObject) {
    await modal.value.show({
      title: 'Lỗi',
      message: 'Không thể thêm sản phẩm, vui lòng thử lại.',
      isConfirm: false
    });
    return;
  }

  const item = {
    id: selectedVariant.value.id,
    variantId: selectedVariant.value.id,
    productId: product.value.id,
    name: product.value.name,
    brandName: product.value.brandName,
    image: mainImage.value,
    price: selectedVariant.value.price,
    originalPrice: selectedVariant.value.originalPrice,
    quantity: quantity.value,
    color: selectedColorObject,
    size: selectedSizeObject,
    sku: selectedVariant.value.sku,
    materialName: product.value.materialName || 'N/A',
    maxQuantity: selectedVariant.value.quantity
  };

  try {
    cartStore.addItem(item);
    await modal.value.show({
      title: 'Thành công!',
      message: 'Đã thêm sản phẩm vào giỏ hàng.',
      isConfirm: false
    });
    cartStore.closeQuickView();
    cartStore.openSidebar();
  } catch (error) {
    await modal.value.show({
      title: 'Lỗi',
      message: error.message || 'Có lỗi xảy ra, không thể thêm vào giỏ hàng.',
      isConfirm: false
    });
  }
};

watch(() => product.value, (newProduct) => {
  if (newProduct && newProduct.variants) {
    let defaultVariant = newProduct.variants.find(v => v.quantity > 0);
    if (!defaultVariant && newProduct.variants.length > 0) {
      defaultVariant = newProduct.variants[0];
    }
    if (defaultVariant) {
      selectedColorId.value = defaultVariant.colorId;
      selectedSizeId.value = defaultVariant.sizeId;
    } else {
      selectedColorId.value = newProduct.availableColors[0]?.id || null;
      selectedSizeId.value = newProduct.availableSizes[0]?.id || null;
    }
    syncSelections();
  }
}, { immediate: true, deep: true });
</script>

<style scoped>
@import url("https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css");
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.quick-view-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 2000;
  transition: opacity 0.3s ease;
  font-family: 'Roboto', sans-serif;
}
.quick-view-drawer {
  position: fixed;
  top: 0;
  right: 0;
  width: 100%;
  max-width: 450px;
  height: 100%;
  background-color: #fff;
  box-shadow: -5px 0 15px rgba(0, 0, 0, 0.1);
  display: flex;
  flex-direction: column;
  transition: transform 0.4s ease-out;
  transform: translateX(100%);
}
.quick-view-drawer.is-open {
  transform: translateX(0);
}
.sidebar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #eee;
}
.sidebar-header h3 {
  margin: 0;
  font-size: 1.2rem;
  font-weight: 700;
  text-transform: uppercase;
}
.close-btn {
  background: none;
  border: none;
  font-size: 20px;
  cursor: pointer;
  color: #333;
}
.loading-state {
  padding: 50px;
  text-align: center;
  color: #888;
}
.quick-view-content {
  flex-grow: 1;
  overflow-y: auto;
  padding: 20px;
}
.product-summary {
  display: flex;
  gap: 15px;
  padding-bottom: 20px;
  border-bottom: 1px solid #f0f0f0;
}
.product-image {
  width: 100px;
  height: 125px;
  object-fit: cover;
  border: 1px solid #eee;
  border-radius: 4px;
  flex-shrink: 0;
}
.product-meta {
  text-align: left;
}
.product-name {
  font-size: 1.1rem;
  font-weight: 600;
  margin: 0 0 5px 0;
  color: #333;
}
.price {
  display: flex;
  align-items: baseline;
  gap: 8px;
  margin: 10px 0;
}
.price .current {
  color: #e63946;
  font-weight: 700;
  font-size: 1.2rem;
}
.price .old {
  text-decoration: line-through;
  color: #888;
  font-size: 0.9rem;
}
.sku-line {
  font-size: 0.85rem;
  color: #757575;
}
.sku-line strong {
  font-weight: 500;
  color: #333;
}
.product-options {
  padding-top: 10px;
  text-align: left;
}
.option-group {
  margin: 24px 0;
}
.option-group label {
  font-size: 1rem;
  font-weight: 600;
  margin-bottom: 12px;
  display: block;
  color: #333;
}
.option-group label strong {
  font-weight: 500;
  color: #555;
}
.option-buttons {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}
.size-options button {
  border: 1px solid #ccc;
  background: #fff;
  padding: 8px 18px;
  border-radius: 4px;
  cursor: pointer;
  transition: all 0.2s;
  font-weight: 500;
  min-width: 50px;
  text-align: center;
  font-size: 0.9rem;
  position: relative;
  overflow: hidden;
}
.size-options button.selected {
  border-color: #333;
  color: #333;
  background: #fff;
  font-weight: 700;
}
.size-options button.out-of-stock-option {
  opacity: 0.7;
  cursor: not-allowed;
  background: #f8f8f8;
  color: #aaa;
}
.size-options button:disabled {
  pointer-events: none;
}
.size-options .slash-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%) rotate(-45deg);
  width: 120%;
  height: 2px;
  background-color: #555;
  z-index: 1;
  opacity: 0.5;
}
.color-swatches {
  gap: 8px;
}
.swatch-square {
  width: 38px;
  height: 38px;
  border-radius: 4px;
  border: 1px solid #ddd;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  display: block;
  padding: 0;
  background-clip: padding-box;
}
.swatch-square.selected {
  border-color: #333;
  box-shadow: 0 0 0 2px #fff, 0 0 0 3px #333;
}
.swatch-square.out-of-stock-option {
  opacity: 0.7;
  cursor: not-allowed;
  position: relative;
  background: #f8f8f8 !important;
}
.swatch-square.out-of-stock-option .slash-overlay {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%) rotate(-45deg);
  width: 120%;
  height: 2px;
  background-color: #555;
  z-index: 1;
}
.swatch-square:disabled {
  pointer-events: none;
}
.quantity-selector {
  display: flex;
  align-items: center;
  border: 1px solid #ccc;
  width: fit-content;
  border-radius: 4px;
  overflow: hidden;
}
.quantity-selector button {
  width: 35px;
  height: 35px;
  border: none;
  background: #f9f9f9;
  cursor: pointer;
  font-size: 1.1rem;
  color: #555;
  transition: background 0.2s;
}
.quantity-selector input {
  width: 50px;
  text-align: center;
  border: none;
  border-left: 1px solid #eee;
  border-right: 1px solid #eee;
  height: 35px;
  font-size: 0.95rem;
  font-weight: 500;
  color: #333;
  -moz-appearance: textfield;
}
.quantity-selector button:disabled,
.quantity-selector input:disabled {
  background: #f8f8f8;
  color: #aaa;
  cursor: not-allowed;
}
.stock-status {
  font-size: 0.8rem;
  color: #999;
  margin-top: 10px;
}
.stock-status.in-stock {
  color: #28a745;
}
.quick-view-footer {
  padding: 20px;
  border-top: 1px solid #eee;
  background: #fcfcfc;
}
.add-to-cart-btn {
  width: 100%;
  padding: 15px;
  background-color: #333;
  color: #fff;
  border: none;
  font-size: 1rem;
  font-weight: 600;
  cursor: pointer;
  text-decoration: none;
  display: block;
  text-align: center;
  border-radius: 4px;
  text-transform: uppercase;
}
.add-to-cart-btn:hover:not(:disabled) {
  background-color: #000;
}
.add-to-cart-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
}
.add-to-cart-btn.out-of-stock-btn {
  background-color: #999;
  color: #fff;
  cursor: not-allowed;
}
</style>
