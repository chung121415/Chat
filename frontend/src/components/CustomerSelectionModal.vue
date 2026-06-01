<template>
  <div class="modal-overlay" @click.self="$emit('close')">
    <div class="modal-content modal-lg">
      <h3>Chọn khách hàng áp dụng</h3>

      <div class="modal-body">
        <input
          type="text"
          v-model="searchQuery"
          class="search-bar-modal"
          placeholder="Tìm theo tên hoặc SĐT khách hàng..."
        />

        <div class="select-all-container">
          <label>
            <input
              type="checkbox"
              ref="selectAllCheckbox"
              :checked="isAllSelected"
              @change="toggleSelectAll"
            />
            Chọn tất cả ({{ filteredList.length }} khách hàng)
          </label>
        </div>
        <div class="selection-list-container">
          <div
            v-for="customer in filteredList"
            :key="customer.id"
            class="list-item"
            :class="{ selected: localSelectedIds.has(customer.id) }"
            @click="toggleCustomer(customer.id)"
          >
            <input
              type="checkbox"
              :checked="localSelectedIds.has(customer.id)"
              @click.stop
              @change="toggleCustomer(customer.id)"
            />

            <div class="item-info">
              <span class="item-name">{{ customer.name }}</span>
              <span class="item-subtext">SĐT: {{ customer.phone || 'N/A' }}</span>
              <span class="item-subtext">Email: {{ customer.email || 'N/A' }}</span>
            </div>
          </div>
          <div v-if="filteredList.length === 0" class="no-results">
            Không tìm thấy khách hàng.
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
  allCustomers: {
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
    return props.allCustomers;
  }
  const query = searchQuery.value.toLowerCase();
  return props.allCustomers.filter(c =>
    c.name.toLowerCase().includes(query) ||
    (c.phone && c.phone.includes(query))
  );
});


const isSomeSelected = computed(() => {
  if (filteredList.value.length === 0) return false;
  return filteredList.value.some(customer => localSelectedIds.value.has(customer.id));
});


const isAllSelected = computed(() => {
  if (filteredList.value.length === 0) return false;
  return filteredList.value.every(customer => localSelectedIds.value.has(customer.id));
});


const isIndeterminate = computed(() => {
  return isSomeSelected.value && !isAllSelected.value;
});


watchEffect(() => {
  if (selectAllCheckbox.value) {
    selectAllCheckbox.value.indeterminate = isIndeterminate.value;
  }
});

const toggleCustomer = (id) => {
  if (localSelectedIds.value.has(id)) {
    localSelectedIds.value.delete(id);
  } else {
    localSelectedIds.value.add(id);
  }
};


const toggleSelectAll = (event) => {
  const isChecked = event.target.checked;
  if (isChecked) {
    
    filteredList.value.forEach(customer => {
      localSelectedIds.value.add(customer.id);
    });
  } else {
    
    filteredList.value.forEach(customer => {
      localSelectedIds.value.delete(customer.id);
    });
  }
};

const handleSave = () => {
  const selectedObjects = props.allCustomers.filter(c =>
    localSelectedIds.value.has(c.id)
  );
  emit('save', selectedObjects);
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
