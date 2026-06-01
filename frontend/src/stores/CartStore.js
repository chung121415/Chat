import { ref, computed, watch } from 'vue';
import { defineStore } from 'pinia';
import ShopService from '@/services/ShopService.js';

export const useCartStore = defineStore('cart', () => {
  const items = ref([]);
  const isSidebarOpen = ref(false);
  const isQuickViewOpen = ref(false);
  const quickViewProduct = ref(null);

  const savedCart = localStorage.getItem('userCart');
  if (savedCart) {
    items.value = JSON.parse(savedCart);
  }

  watch(items, (newCart) => {
    localStorage.setItem('userCart', JSON.stringify(newCart));
  }, { deep: true });

  const openQuickView = async (product) => {
    try {
      const response = await ShopService.getProductById(product.id);
      quickViewProduct.value = response.data;
      isQuickViewOpen.value = true;
      document.body.style.overflow = 'hidden';
    } catch (error) {
      console.error(error);
    }
  };

  const closeQuickView = () => {
    isQuickViewOpen.value = false;
    quickViewProduct.value = null;
    if (!isSidebarOpen.value) {
      document.body.style.overflow = '';
    }
  };

  const openSidebar = () => {
    isSidebarOpen.value = true;
    document.body.style.overflow = 'hidden';
  };

  const closeSidebar = () => {
    isSidebarOpen.value = false;
    if (!isQuickViewOpen.value) {
      document.body.style.overflow = '';
    }
  };

  const toggleSidebar = () => {
    isSidebarOpen.value = !isSidebarOpen.value;
    document.body.style.overflow = isSidebarOpen.value ? 'hidden' : '';
  };

  const addItem = (product) => {
    if (!product.variantId) return;

    const existingItem = items.value.find(i => i.variantId === product.variantId);

    if (existingItem) {
      const newQuantity = existingItem.quantity + product.quantity;
      const maxQty = Math.min(existingItem.maxQuantity || 99, 10);
      if (newQuantity > maxQty) {
        existingItem.quantity = maxQty;
        throw new Error(`Số lượng tối đa cho mỗi sản phẩm trong giỏ hàng là ${maxQty}.`);
      }
      existingItem.quantity = newQuantity;
    } else {
      if (items.value.length >= 5) {
        throw new Error('Giỏ hàng của bạn đã đạt giới hạn tối đa 5 sản phẩm.');
      }
      const maxQty = Math.min(product.maxQuantity || 99, 10);
      if (product.quantity > maxQty) {
        throw new Error(`Số lượng tối đa cho mỗi sản phẩm trong giỏ hàng là ${maxQty}.`);
      }
      items.value.push({
        id: product.variantId,
        ...product,
        quantity: product.quantity
      });
    }
  };

  const removeItem = (variantId) => {
    items.value = items.value.filter(i => i.variantId !== variantId);
  };

  const updateQuantity = (variantId, newQuantity) => {
    const item = items.value.find(i => i.variantId === variantId);
    if (item) {
      if (newQuantity <= 0) {
        removeItem(variantId);
      } else {
        const maxQty = Math.min(item.maxQuantity || 99, 10);
        item.quantity = Math.min(newQuantity, maxQty);
      }
    }
  };

  const clearCart = () => {
    items.value = [];
  };

  const totalItems = computed(() => {
    return items.value.reduce((total, item) => total + item.quantity, 0);
  });

  const totalPrice = computed(() => {
    return items.value.reduce((total, item) => total + (item.price * item.quantity), 0);
  });

  const formattedTotalPrice = computed(() => {
    return new Intl.NumberFormat('vi-VN', {
      style: 'currency',
      currency: 'VND',
    }).format(totalPrice.value);
  });

  return {
    items,
    addItem,
    updateQuantity,
    removeItem,
    clearCart,
    totalItems,
    totalPrice,
    formattedTotalPrice,
    isSidebarOpen,
    openSidebar,
    closeSidebar,
    toggleSidebar,
    isQuickViewOpen,
    quickViewProduct,
    openQuickView,
    closeQuickView
  };
});
