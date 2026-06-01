<template>
  <div class="page-container">
    <el-card shadow="always" class="main-card">

      <div class="header-row">
        <div class="header-left">
          <h2 class="page-title">THÊM BIẾN THỂ SẢN PHẨM</h2>
          <p class="sub-title">Chọn các thuộc tính bên dưới để tạo hàng loạt biến thể.</p>
        </div>
        <div class="header-actions">
          <el-button @click="goBack" size="large">
            <el-icon style="margin-right: 5px"><Back /></el-icon> Quay lại
          </el-button>

          <el-button type="primary" @click="saveAllVariants" size="large" :loading="isSaving">
            <el-icon style="margin-right: 5px"><Check /></el-icon> Lưu tất cả
          </el-button>
        </div>
      </div>

      <div class="generator-section">
        <div class="option-group">
          <div class="option-header">
            <label class="option-label">Màu sắc:</label>
            <router-link :to="{ name: 'AdminColorList' }" target="_blank">
              <el-button type="primary" link size="small">
                <el-icon style="margin-right: 4px"><Setting /></el-icon> Quản lý màu
              </el-button>
            </router-link>
          </div>

          <div class="tags-wrapper">
            <div
              v-for="color in availableColors"
              :key="color.id"
              @click="toggleSelection('color', color)"
              class="tag-item"
              :class="{ selected: isSelected('color', color) }"
            >
              <span class="color-dot" :style="{ backgroundColor: color.code || '#eee' }"></span>
              {{ color.name }}
              <el-icon v-if="isSelected('color', color)" class="check-icon"><Select /></el-icon>
            </div>
          </div>
        </div>

        <div class="option-group">
          <div class="option-header">
            <label class="option-label">Kích cỡ:</label>
            <router-link :to="{ name: 'AdminSizeList' }" target="_blank">
              <el-button type="primary" link size="small">
                <el-icon style="margin-right: 4px"><Setting /></el-icon> Quản lý size
              </el-button>
            </router-link>
          </div>

          <div class="tags-wrapper">
            <div
              v-for="size in availableSizes"
              :key="size.id"
              @click="toggleSelection('size', size)"
              class="tag-item"
              :class="{ selected: isSelected('size', size) }"
            >
              {{ size.name }}
              <el-icon v-if="isSelected('size', size)" class="check-icon"><Select /></el-icon>
            </div>
          </div>
        </div>

        <div class="generate-action">
          <el-button type="primary" plain @click="generateVariants" size="large" class="btn-gen">
            <el-icon style="margin-right: 5px"><MagicStick /></el-icon> Tạo danh sách biến thể
          </el-button>
        </div>
      </div>

      <el-divider content-position="left">Danh sách biến thể dự kiến ({{ generatedVariants.length }})</el-divider>

      <div class="variant-list">
        <el-empty v-if="generatedVariants.length === 0" description="Vui lòng chọn thuộc tính và nhấn 'Tạo biến thể'" />

        <div v-for="(variant, index) in generatedVariants" :key="index" class="variant-card">
          <div class="variant-header">
            <div class="variant-title">
              <span class="v-color">{{ variant.color.name }}</span>
              <span class="v-divider">/</span>
              <span class="v-size">{{ variant.size.name }}</span>
            </div>
            <el-button type="danger" link :icon="Delete" @click="removeVariant(index)">Xóa</el-button>
          </div>

          <div class="variant-body">
            <el-row :gutter="20">
              <el-col :span="10" class="col-image">
                <div class="upload-grid">
                  <div v-for="(image, imgIndex) in variant.images" :key="imgIndex" class="img-preview-box">
                    <img :src="image.preview" />
                    <div class="img-overlay">
                      <el-icon @click="removeImage(variant, imgIndex)"><Delete /></el-icon>
                    </div>
                  </div>

                  <label v-if="variant.images.length < 10" class="upload-box">
                    <input type="file" @change="handleImageUpload($event, variant)" multiple hidden accept="image/*">
                    <el-icon><Plus /></el-icon>
                    <span>{{ variant.images.length }}/10</span>
                  </label>
                </div>
                <div class="upload-hint">Tối đa 10 ảnh</div>
              </el-col>

              <el-col :span="14">
                <el-row :gutter="15">
                  <el-col :span="12">
                    <div class="form-item">
                      <label class="sub-label required">Giá bán (VNĐ)</label>
                      <el-input-number
                        v-model="variant.price"
                        :min="0"
                        :step="1000"
                        controls-position="right"
                        style="width: 100%"
                        placeholder="0"
                      />
                    </div>
                  </el-col>
                  <el-col :span="12">
                    <div class="form-item">
                      <label class="sub-label required">Số lượng kho</label>
                      <el-input-number
                        v-model="variant.quantity"
                        :min="0"
                        controls-position="right"
                        style="width: 100%"
                        placeholder="0"
                      />
                    </div>
                  </el-col>
                </el-row>

              </el-col>
            </el-row>
          </div>
        </div>
      </div>

    </el-card>

    <AppModal ref="confirmDialog" />
    <AppAlert ref="alertDialog" />
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Back, Check, Plus, Delete, MagicStick, Select, Setting } from '@element-plus/icons-vue';


import ProductDetailService from '@/services/ProductDetailService.js';
import ColorService from '@/services/ColorService.js';
import SizeService from '@/services/SizeService.js';
import ImageService from '@/services/ImageService.js';


import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const route = useRoute();
const router = useRouter();
const productId = route.params.id;

const confirmDialog = ref(null);
const alertDialog = ref(null);


const availableColors = ref([]);
const availableSizes = ref([]);
const selectedColors = ref([]);
const selectedSizes = ref([]);
const generatedVariants = ref([]);
const isSaving = ref(false);


onMounted(async () => {
  try {
    const [colorRes, sizeRes] = await Promise.all([
      ColorService.getAllColors(),
      SizeService.getAllSizes()
    ]);
    availableColors.value = colorRes.data;
    availableSizes.value = sizeRes.data;
  } catch (error) {
    console.error(error);
    alertDialog.value.show('Lỗi tải dữ liệu màu/size.', 'Lỗi', 'error');
  }
});



const toggleSelection = (type, item) => {
  const list = type === 'color' ? selectedColors.value : selectedSizes.value;
  const index = list.findIndex(i => i.id === item.id);
  if (index > -1) list.splice(index, 1);
  else list.push(item);
};

const isSelected = (type, item) => {
  const list = type === 'color' ? selectedColors.value : selectedSizes.value;
  return list.some(i => i.id === item.id);
};

const generateVariants = () => {
  if (selectedColors.value.length === 0 || selectedSizes.value.length === 0) {
    alertDialog.value.show('Vui lòng chọn ít nhất 1 màu và 1 size!', 'Chưa chọn thuộc tính', 'warning');
    return;
  }

  let count = 0;
  selectedColors.value.forEach(color => {
    selectedSizes.value.forEach(size => {
      const exists = generatedVariants.value.some(v => v.color.id === color.id && v.size.id === size.id);
      if (!exists) {
        generatedVariants.value.push({
          color: color,
          size: size,
          price: 0,
          quantity: 0,
          images: [],
          status: 1 
        });
        count++;
      }
    });
  });

  if (count > 0) {
    alertDialog.value.show(`Đã thêm ${count} dòng biến thể mới.`, 'Thành công', 'success');
  } else {
    alertDialog.value.show('Các biến thể này đã tồn tại trong danh sách.', 'Thông báo', 'info');
  }
};

const removeVariant = (index) => {
  generatedVariants.value.splice(index, 1);
};

const handleImageUpload = (event, variant) => {
  const files = event.target.files;
  if (!files) return;

  if (variant.images.length + files.length > 10) {
    alertDialog.value.show('Tối đa 10 ảnh mỗi biến thể!', 'Giới hạn', 'warning');
    return;
  }

  for (let i = 0; i < files.length; i++) {
    const file = files[i];
    const reader = new FileReader();
    reader.onload = (e) => {
      variant.images.push({ file: file, preview: e.target.result });
    };
    reader.readAsDataURL(file);
  }
  event.target.value = '';
};

const removeImage = (variant, index) => {
  variant.images.splice(index, 1);
};


const saveAllVariants = async () => {
  if (generatedVariants.value.length === 0) {
    alertDialog.value.show('Chưa có biến thể nào để lưu.', 'Cảnh báo', 'warning');
    return;
  }

  
  for (const [index, v] of generatedVariants.value.entries()) {
    if (v.price <= 0) {
      alertDialog.value.show(`Dòng ${index + 1} (${v.color.name}/${v.size.name}): Giá bán phải lớn hơn 0!`, 'Lỗi dữ liệu', 'error');
      return;
    }
    if (v.quantity < 0) {
      alertDialog.value.show(`Dòng ${index + 1}: Số lượng không hợp lệ!`, 'Lỗi dữ liệu', 'error');
      return;
    }
  }

  const isConfirmed = await confirmDialog.value.show('Bạn có chắc muốn lưu tất cả biến thể này không?', 'Xác nhận');
  if (!isConfirmed) return;

  isSaving.value = true;
  try {
    
    for (const v of generatedVariants.value) {
      
      const payload = {
        product: { id: productId },
        color: { id: v.color.id },
        size: { id: v.size.id },
        price: v.price,
        quantity: v.quantity,
        status: 1 
      };

      const resDetail = await ProductDetailService.createProductDetail(payload);
      const savedId = resDetail.data.id;

      
      if (v.images.length > 0) {
        for (const imgObj of v.images) {
          const formData = new FormData();
          formData.append('file', imgObj.file);
          const resUp = await ProductDetailService.uploadImage(formData);

          await ImageService.createImage({
            name: resUp.data.url,
            productDetail: { id: savedId }
          });
        }
      }
    }

    alertDialog.value.show('Lưu tất cả thành công!', 'Thành công', 'success');
    router.push({ name: 'AdminProductDetailList', params: { id: productId } });

  } catch (error) {
    console.error(error);
    if (error.response && error.response.status === 409) {
      alertDialog.value.show('Một số biến thể đã tồn tại trong hệ thống!', 'Lỗi trùng lặp', 'error');
    } else {
      alertDialog.value.show('Có lỗi xảy ra khi lưu. Vui lòng thử lại.', 'Lỗi hệ thống', 'error');
    }
  } finally {
    isSaving.value = false;
  }
};

const goBack = () => router.back();
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Roboto:wght@400;500;700&display=swap');

.page-container {
  padding: 24px;
  background-color: #f5f7fa;
  min-height: 100vh;
  font-family: 'Roboto', sans-serif !important;
}

:deep(.el-button), :deep(.el-input__inner) {
  font-family: 'Roboto', sans-serif !important;
}


.header-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 30px;
  border-bottom: 1px solid #ebeef5;
  padding-bottom: 15px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0 0 5px 0;
}
.sub-title { color: #606266; font-size: 14px; margin: 0; }
.header-actions { display: flex; gap: 12px; }


.main-card {
  border-radius: 8px; border: none; box-shadow: 0 4px 12px rgba(0,0,0,0.05);
}


.generator-section {
  background-color: #f9fafb;
  padding: 20px;
  border-radius: 8px;
  border: 1px solid #e4e7ed;
  margin-bottom: 30px;
}

.option-group { margin-bottom: 20px; }


.option-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 10px;
}

.option-label { font-weight: 600; display: block; color: #303133; }

.tags-wrapper { display: flex; flex-wrap: wrap; gap: 10px; }

.tag-item {
  padding: 8px 16px;
  border: 1px solid #dcdfe6;
  background-color: #fff;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex; align-items: center; gap: 8px;
  font-size: 14px; color: #606266; user-select: none;
}

.tag-item:hover { border-color: #409eff; color: #409eff; }

.tag-item.selected {
  background-color: #ecf5ff; border-color: #409eff; color: #409eff; font-weight: 600;
}

.color-dot { width: 14px; height: 14px; border-radius: 50%; border: 1px solid #ddd; }
.btn-gen { width: 100%; margin-top: 10px; font-weight: 600; }


.variant-list { display: flex; flex-direction: column; gap: 20px; margin-top: 20px; }

.variant-card {
  border: 1px solid #e4e7ed; border-radius: 8px; overflow: hidden;
  transition: box-shadow 0.3s;
}
.variant-card:hover { box-shadow: 0 4px 12px rgba(0,0,0,0.08); }

.variant-header {
  background-color: #f5f7fa; padding: 12px 20px; display: flex; justify-content: space-between; align-items: center;
  border-bottom: 1px solid #e4e7ed;
}
.variant-title { font-size: 16px; font-weight: 600; color: #303133; }
.v-divider { margin: 0 5px; color: #ccc; }

.variant-body { padding: 20px; }


.upload-grid {
  display: grid; grid-template-columns: repeat(auto-fill, minmax(70px, 1fr)); gap: 10px;
}
.img-preview-box {
  position: relative; aspect-ratio: 1/1; border-radius: 6px; overflow: hidden; border: 1px solid #dcdfe6;
}
.img-preview-box img { width: 100%; height: 100%; object-fit: cover; }
.img-overlay {
  position: absolute; top: 0; left: 0; width: 100%; height: 100%;
  background: rgba(0,0,0,0.5); display: flex; justify-content: center; align-items: center;
  opacity: 0; transition: opacity 0.2s; cursor: pointer; color: white; font-size: 18px;
}
.img-preview-box:hover .img-overlay { opacity: 1; }

.upload-box {
  aspect-ratio: 1/1; border: 1px dashed #dcdfe6; border-radius: 6px;
  display: flex; flex-direction: column; justify-content: center; align-items: center;
  cursor: pointer; color: #909399; font-size: 12px; transition: border-color 0.2s;
}
.upload-box:hover { border-color: #409eff; color: #409eff; }
.upload-hint { font-size: 12px; color: #909399; margin-top: 5px; }


.sub-label { font-size: 13px; color: #606266; margin-bottom: 5px; display: block; }
.sub-label.required::after { content: '*'; color: #f56c6c; margin-left: 4px; }
.col-image { border-right: 1px solid #f0f0f0; padding-right: 20px !important; }
</style>
