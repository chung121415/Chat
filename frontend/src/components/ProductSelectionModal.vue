<template>
  <div class="modal-overlay" @click.self="$emit('close')">
    <div class="modal-content modal-lg">
      <h3>Chọn sản phẩm áp dụng</h3>

      <div class="modal-body">
        <input
          type="text"
          v-model="searchQuery"
          class="search-bar-modal"
          placeholder="Tìm theo tên hoặc mã sản phẩm..."
        />

        <div class="select-all-container">
          <label>
            <input
              type="checkbox"
              ref="selectAllCheckbox"
              :checked="isAllSelected"
              @change="toggleSelectAll"
            />
            Chọn tất cả ({{ filteredList.length }} sản phẩm)
          </label>
        </div>
        <div class="selection-list-container">
          <div
            v-for="product in filteredList"
            :key="product.id"
            class="list-item"
            :class="{ selected: localSelectedIds.has(product.id) }"
            @click="toggleProduct(product.id)"
          >
            <input
              type="checkbox"
              :checked="localSelectedIds.has(product.id)"
              @click.stop
              @change="toggleProduct(product.id)"
            />
            <img :src="product.image" :alt="product.name" class="item-image" />

            <div class="item-info">
              <span class="item-name">{{ product.name }}</span>
              <span class="item-subtext">Mã: {{ product.code }}</span>
              <span class="item-subtext">Giá: {{ formatCurrency(product.price) }}</span>
            </div>
          </div>
          <div v-if="filteredList.length === 0" class="no-results">
            Không tìm thấy sản phẩm.
          </div>
        </div>
      </div>

      <div class="modal-actions">
        <span class="selection-count">Đã chọn: {{ localSelectedIds.size }}</span>
        <button @click="$emit('close')" class="btn-cancel">Hủy</button>
        <button @click="handleSave" class="btn-confirm">Lưu lựa chọn</button>
      </div>
    </div>
  </div>
</template>

<script setup>

import { ref, computed, watchEffect } from 'vue';

const props = defineProps({
  allProducts: {
    type: Array,
    default: () => []
  },
  selectedIds: {
    type: Array,
    default: () => []
  }
});

const emit = defineEmits(['close', 'save']);

const searchQuery = ref('');
const localSelectedIds = ref(new Set(props.selectedIds));


const selectAllCheckbox = ref(null);

const filteredList = computed(() => {
  if (!searchQuery.value) {
    return props.allProducts;
  }
  const query = searchQuery.value.toLowerCase();
  return props.allProducts.filter(p =>
    p.name.toLowerCase().includes(query) ||
    p.code.toLowerCase().includes(query)
  );
});


const isSomeSelected = computed(() => {
  if (filteredList.value.length === 0) return false;
  return filteredList.value.some(product => localSelectedIds.value.has(product.id));
});


const isAllSelected = computed(() => {
  if (filteredList.value.length === 0) return false;
  return filteredList.value.every(product => localSelectedIds.value.has(product.id));
});


const isIndeterminate = computed(() => {
  return isSomeSelected.value && !isAllSelected.value;
});


watchEffect(() => {
  if (selectAllCheckbox.value) {
    selectAllCheckbox.value.indeterminate = isIndeterminate.value;
  }
});


const toggleProduct = (id) => {
  if (localSelectedIds.value.has(id)) {
    localSelectedIds.value.delete(id);
  } else {
    localSelectedIds.value.add(id);
  }
};


const toggleSelectAll = (event) => {
  const isChecked = event.target.checked;
  if (isChecked) {
    
    filteredList.value.forEach(product => {
      localSelectedIds.value.add(product.id);
    });
  } else {
    
    filteredList.value.forEach(product => {
      localSelectedIds.value.delete(product.id);
    });
  }
};

const handleSave = () => {
  const selectedObjects = props.allProducts.filter(p =>
    localSelectedIds.value.has(p.id)
  );
  emit('save', selectedObjects);
};

const formatCurrency = (value) => {
  if (value == null || isNaN(value)) return '0 ₫';
  return Number(value).toLocaleString('vi-VN', { style: 'currency', currency: 'VND' });
};
</script>

<style scoped>

.modal-overlay {
  position: fixed; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center; justify-content: center; z-index: 1001;
  backdrop-filter: blur(2px);
}
.modal-content {
  background: white;
  border-radius: 12px;
  box-shadow: 0 10px 30px rgba(0,0,0,0.1);
  width: 90%;
  max-width: 500px;
  max-height: 90vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}
.modal-content.modal-lg { max-width: 700px; }

.modal-content h3 {
  margin: 0;
  padding: 20px 30px;
  font-size: 1.3em;
  font-weight: 600;
  border-bottom: 1px solid #dee2e6;
}
.modal-body {
  padding: 24px 30px;
  overflow-y: auto;
  flex-grow: 1;
}
.modal-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
  align-items: center;
  flex-shrink: 0;
  background-color: #f8f9fa;
  padding: 20px 30px;
  border-top: 1px solid #dee2e6;
}
.modal-actions button {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  font-size: 0.95em;
  font-weight: 600;
  transition: all 0.2s;
}
.btn-confirm {
  background-color: #007bff;
  color: white;
}
.btn-confirm:hover {
  background-color: #0056b3;
}
.btn-cancel {
  background-color: #e9ecef;
  color: #333;
  border: 1px solid #ccc;
}
.btn-cancel:hover {
  background-color: #d6d8db;
}
.selection-count {
  margin-right: auto;
  font-size: 0.9em;
  color: #666;
}


.search-bar-modal {
  width: 100%;
  padding: 12px 14px;
  border-radius: 6px;
  border: 1px solid #ccc;
  font-size: 1em;
  box-sizing: border-box;
  margin-bottom: 16px;
}
.search-bar-modal:focus {
  outline: none;
  border-color: #007bff;
  box-shadow: 0 0 0 3px rgba(0, 123, 255, 0.2);
}


.select-all-container {
  margin-bottom: 8px;
}
.select-all-container label {
  display: inline-flex;
  align-items: center;
  gap: 12px;
  font-weight: 500;
  font-size: 0.95em;
  cursor: pointer;
  color: #333;
}
.select-all-container input[type="checkbox"] {
  width: 18px;
  height: 18px;
}


.selection-list-container {
  max-height: 400px;
  overflow-y: auto;
  border: 1px solid #dee2e6;
  border-radius: 6px;
}

.list-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  border-bottom: 1px solid #e9ecef;
  cursor: pointer;
  transition: background-color 0.2s;
}
.list-item:last-child {
  border-bottom: none;
}
.list-item:hover {
  background-color: #f8f9fa;
}
.list-item.selected {
  background-color: #e9f2ff;
}

.list-item input[type="checkbox"] {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
  accent-color: #007bff; 
}

.item-image {
  width: 48px;
  height: 48px;
  object-fit: cover;
  border-radius: 4px;
  border: 1px solid #dee2e6;
}


.item-info {
  display: flex;
  flex-direction: column;
  gap: 2px; 
}
.item-name {
  font-weight: 600; 
  font-size: 1em; 
  color: #212529;
}
.item-subtext {
  font-size: 0.9em; 
  color: #6c757d;
  line-height: 1.4;
}


.no-results {
  text-align: center;
  padding: 24px;
  color: #888;
}
</style>
