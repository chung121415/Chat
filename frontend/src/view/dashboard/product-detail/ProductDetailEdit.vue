<template>
  <div class="page-container" v-loading.fullscreen.lock="isLoading">

    <el-card shadow="always" class="main-card">

      <div class="header-row">
        <div>
          <h2 class="page-title">CHỈNH SỬA BIẾN THỂ</h2>
          <div class="product-info" v-if="variant.product">
            <span class="label">Sản phẩm gốc:</span>
            <span class="value highlight-name">{{ variant.product.name }}</span>
            <el-divider direction="vertical" />
            <span class="label">Mã SKU:</span>
            <span class="value">{{ variant.code }}</span>
          </div>
        </div>

        <div class="header-actions">
          <el-button @click="cancel" size="large">Hủy bỏ</el-button>
          <el-button type="primary" @click="submitForm(ruleFormRef)" size="large" :loading="isSaving">
            <el-icon style="margin-right: 5px"><Check /></el-icon> Lưu thay đổi
          </el-button>
        </div>
      </div>

      <el-form
        ref="ruleFormRef"
        :model="variant"
        :rules="rules"
        label-position="top"
        size="large"
        status-icon
        style="margin-top: 20px;"
      >
        <el-row :gutter="40">

          <el-col :span="10" class="image-col">
            <h3 class="section-title">Thư viện ảnh</h3>
            <div class="upload-wrapper">
              <el-upload
                v-model:file-list="fileList"
                action="#"
                list-type="picture-card"
                :auto-upload="false"
                :on-change="handleFileChange"
                :on-remove="handleRemove"
                :on-preview="handlePictureCardPreview"
                multiple
                :limit="10"
                :on-exceed="handleExceed"
                class="custom-upload"
              >
                <el-icon><Plus /></el-icon>
              </el-upload>
              <div class="upload-tip">
                <el-icon><InfoFilled /></el-icon>
                Tối đa 10 ảnh. Định dạng JPG/PNG.
              </div>
            </div>
          </el-col>

          <el-col :span="14">
            <h3 class="section-title">Thông tin chi tiết</h3>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="Màu sắc" prop="colorId">
                  <el-select
                    v-model="variant.colorId"
                    placeholder="Chọn màu sắc"
                    style="width: 100%"
                    filterable
                  >
                    <el-option
                      v-for="item in availableColors"
                      :key="item.id"
                      :label="item.name"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="Kích cỡ" prop="sizeId">
                  <el-select
                    v-model="variant.sizeId"
                    placeholder="Chọn kích cỡ"
                    style="width: 100%"
                    filterable
                  >
                    <el-option
                      v-for="item in availableSizes"
                      :key="item.id"
                      :label="item.name"
                      :value="item.id"
                    />
                  </el-select>
                </el-form-item>
              </el-col>
            </el-row>

            <el-row :gutter="20">
              <el-col :span="12">
                <el-form-item label="Giá bán (VNĐ)" prop="price">
                  <el-input-number
                    v-model="variant.price"
                    :min="0"
                    :step="1000"
                    style="width: 100%"
                    controls-position="right"
                  />
                </el-form-item>
              </el-col>
              <el-col :span="12">
                <el-form-item label="Số lượng tồn kho" prop="quantity">
                  <el-input-number
                    v-model="variant.quantity"
                    :min="0"
                    style="width: 100%"
                    controls-position="right"
                  />
                </el-form-item>
              </el-col>
            </el-row>

            <el-form-item label="Trạng thái kinh doanh">
              <el-radio-group v-model="variant.status">
                <el-radio :label="1" border>Đang bán</el-radio>
                <el-radio :label="2" border>Hết hàng</el-radio>
                <el-radio :label="0" border>Ngừng bán</el-radio>
              </el-radio-group>
            </el-form-item>

          </el-col>
        </el-row>
      </el-form>
    </el-card>

    <el-dialog v-model="dialogVisible" width="500px" align-center>
      <img w-full :src="dialogImageUrl" alt="Preview Image" style="width: 100%; border-radius: 8px;" />
    </el-dialog>

    <AppModal ref="confirmDialog" />
    <AppAlert ref="alertDialog" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import { Check, Plus, InfoFilled } from '@element-plus/icons-vue';


import ProductDetailService from '@/services/ProductDetailService.js';
import ImageService from '@/services/ImageService.js';
import ColorService from '@/services/ColorService.js';
import SizeService from '@/services/SizeService.js';


import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const route = useRoute();
const router = useRouter();
const detailId = route.params.detailId;

const ruleFormRef = ref(null);
const confirmDialog = ref(null);
const alertDialog = ref(null);

const isLoading = ref(true);
const isSaving = ref(false);

const variant = reactive({
  id: null,
  code: '',
  price: 0,
  quantity: 0,
  status: 1,
  colorId: null,
  sizeId: null,
  product: {}
});

const availableColors = ref([]);
const availableSizes = ref([]);
const fileList = ref([]);
const imagesToDelete = ref([]);
const dialogImageUrl = ref('');
const dialogVisible = ref(false);

const rules = reactive({
  colorId: [{ required: true, message: 'Vui lòng chọn màu sắc', trigger: 'change' }],
  sizeId: [{ required: true, message: 'Vui lòng chọn kích cỡ', trigger: 'change' }],
  price: [
    { required: true, message: 'Vui lòng nhập giá bán', trigger: 'blur' },
    { type: 'number', min: 0, message: 'Giá bán phải >= 0', trigger: 'blur' }
  ],
  quantity: [
    { required: true, message: 'Vui lòng nhập số lượng', trigger: 'blur' },
    { type: 'number', min: 0, message: 'Số lượng phải >= 0', trigger: 'blur' }
  ]
});

onMounted(() => {
  fetchData();
});

const fetchData = async () => {
  try {
    const [variantRes, imagesRes, colorsRes, sizesRes] = await Promise.all([
      ProductDetailService.getProductDetailId(detailId),
      ImageService.getImagesByDetailId(detailId),
      ColorService.getAllColors(),
      SizeService.getAllSizes()
    ]);

    availableColors.value = colorsRes.data;
    availableSizes.value = sizesRes.data;

    const data = variantRes.data;
    Object.assign(variant, {
      id: data.id,
      code: data.code,
      price: data.price,
      quantity: data.quantity,
      status: data.status,
      product: data.product,
      colorId: data.color?.id,
      sizeId: data.size?.id
    });

    fileList.value = imagesRes.data.map(img => ({
      id: img.id,
      name: img.name,
      url: img.name,
      status: 'success'
    }));

  } catch (error) {
    console.error("Lỗi tải dữ liệu:", error);
    alertDialog.value.show('Không thể tải thông tin biến thể.', 'Lỗi', 'error');
    router.back();
  } finally {
    isLoading.value = false;
  }
};

const handleFileChange = (uploadFile, uploadFiles) => {
  if (uploadFile.raw.size / 1024 / 1024 > 5) {
    alertDialog.value.show('Ảnh không được quá 5MB!', 'Cảnh báo', 'warning');
    const index = uploadFiles.indexOf(uploadFile);
    if (index !== -1) uploadFiles.splice(index, 1);
  }
};

const handleRemove = (uploadFile) => {
  if (uploadFile.id) {
    imagesToDelete.value.push(uploadFile.id);
  }
};

const handlePictureCardPreview = (uploadFile) => {
  dialogImageUrl.value = uploadFile.url;
  dialogVisible.value = true;
};

const handleExceed = () => {
  alertDialog.value.show('Chỉ được tối đa 10 ảnh!', 'Giới hạn', 'warning');
};

const submitForm = async (formEl) => {
  if (!formEl) return;
  await formEl.validate(async (valid) => {
    if (valid) {
      const isConfirmed = await confirmDialog.value.show('Lưu các thay đổi này?', 'Xác nhận cập nhật');
      if (isConfirmed) await saveChanges();
    } else {
      alertDialog.value.show('Vui lòng kiểm tra lại dữ liệu.', 'Lỗi Validate', 'error');
    }
  });
};

const saveChanges = async () => {
  isSaving.value = true;
  try {
    if (imagesToDelete.value.length > 0) {
      await Promise.all(imagesToDelete.value.map(id => ImageService.deleteImage(id)));
    }

    const newFiles = fileList.value.filter(f => f.status === 'ready');
    if (newFiles.length > 0) {
      const uploadPromises = newFiles.map(async (file) => {
        const formData = new FormData();
        formData.append('file', file.raw);
        const upRes = await ProductDetailService.uploadImage(formData);
        return ImageService.createImage({
          name: upRes.data.url,
          productDetail: { id: variant.id }
        });
      });
      await Promise.all(uploadPromises);
    }

    await ProductDetailService.updateProductDetail(variant.id, {
      price: variant.price,
      quantity: variant.quantity,
      status: variant.status,
      color: { id: variant.colorId },
      size: { id: variant.sizeId }
    });

    alertDialog.value.show('Cập nhật thành công!', 'Thành công', 'success');
    router.back();

  } catch (error) {
    console.error("Lỗi lưu:", error);
    if (error.response && error.response.status === 409) {
      alertDialog.value.show('Biến thể này đã tồn tại!', 'Lỗi trùng lặp', 'error');
    } else {
      alertDialog.value.show('Có lỗi xảy ra khi lưu.', 'Lỗi hệ thống', 'error');
    }
  } finally {
    isSaving.value = false;
  }
};

const cancel = async () => {
  const confirmExit = await confirmDialog.value.show('Hủy bỏ thay đổi và quay lại?', 'Xác nhận');
  if(confirmExit) router.back();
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

:deep(.el-input__inner), :deep(.el-button), :deep(.el-select), :deep(.el-form-item__label), :deep(.el-radio__label) {
  font-family: 'Roboto', sans-serif !important;
  font-size: 15px !important;
}


.main-card {
  border-radius: 8px;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  background: #fff;
  padding: 10px;
}


.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 20px;
  border-bottom: 1px solid #ebeef5; 
}

.page-title {
  font-size: 32px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
  text-transform: uppercase;
  letter-spacing: -0.5px;
}

.product-info {
  font-size: 15px;
  color: #606266;
  margin-top: 5px;
}
.highlight-name { color: #409eff; font-weight: 600; }
.label { color: #909399; margin-right: 5px; }
.value { font-weight: 500; color: #303133; }

.header-actions { display: flex; gap: 10px; }

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 1px solid #ebeef5;
}


.image-col {
  border-right: 1px solid #ebeef5;
  padding-right: 20px !important;
}

.upload-tip {
  margin-top: 10px;
  font-size: 13px;
  color: #909399;
  display: flex;
  align-items: center;
  gap: 5px;
}

:deep(.el-form-item__label) {
  font-weight: 600 !important;
  color: #303133 !important;
  margin-bottom: 4px !important;
}


:deep(.el-upload--picture-card) {
  width: 100px;
  height: 100px;
  line-height: 100px;
}
:deep(.el-upload-list--picture-card .el-upload-list__item) {
  width: 100px;
  height: 100px;
}
</style>
