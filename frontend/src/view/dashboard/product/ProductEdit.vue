<template>
  <div class="page-container" v-loading.fullscreen.lock="isLoading">
    <div class="header-row">
      <h2 class="page-title">CẬP NHẬT SẢN PHẨM</h2>
      <div class="header-actions">
        <el-button @click="cancel" size="large">Hủy bỏ</el-button>
        <el-button type="primary" @click="submitForm(ruleFormRef)" size="large" :loading="isSaving">
          <el-icon style="margin-right: 5px"><Check /></el-icon> Lưu thay đổi
        </el-button>
      </div>
    </div>

    <el-form
      ref="ruleFormRef"
      :model="product"
      :rules="rules"
      label-position="top"
      size="large"
      status-icon
      require-asterisk-position="right"
    >
      <el-row :gutter="20">
        <el-col :span="16">
          <el-card shadow="always" class="form-card">
            <template #header>
              <div class="card-header"><span>Thông tin chung</span></div>
            </template>

            <el-form-item label="Tên sản phẩm" prop="name">
              <el-input
                v-model.trim="product.name"
                placeholder="Ví dụ: Áo Polo Nam Classic..."
                clearable
                maxlength="150"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="Mô tả sản phẩm" prop="description">
              <el-input
                v-model.trim="product.description"
                type="textarea"
                :rows="5"
                placeholder="Nhập mô tả chi tiết sản phẩm..."
                maxlength="1000"
                show-word-limit
              />
            </el-form-item>

            <el-form-item label="Trạng thái hoạt động">
              <el-radio-group v-model="product.status">
                <el-radio :label="1" border>Đang bán</el-radio>
                <el-radio :label="0" border>Ngừng bán</el-radio>
              </el-radio-group>
            </el-form-item>
          </el-card>

          <el-card shadow="always" class="form-card" style="margin-top: 20px;">
            <template #header>
              <div class="card-header"><span>Hình ảnh sản phẩm</span></div>
            </template>

            <el-upload
              class="upload-demo"
              drag
              action="#"
              :auto-upload="false"
              :show-file-list="false"
              :on-change="handleImageChange"
              accept="image/*"
            >
              <div v-if="imagePreviewUrl || product.imageUrl" class="image-preview-container">
                <img :src="imagePreviewUrl || product.imageUrl" class="preview-img" />
                <div class="preview-overlay">
                  <p>Nhấp hoặc kéo ảnh khác vào đây để thay đổi</p>
                </div>
              </div>

              <div v-else class="upload-placeholder">
                <el-icon class="el-icon--upload"><upload-filled /></el-icon>
                <div class="el-upload__text">
                  Kéo thả ảnh vào đây hoặc <em>nhấp để tải lên</em>
                </div>
                <div class="el-upload__tip">Hỗ trợ JPG/PNG dung lượng < 10MB</div>
              </div>
            </el-upload>

            <div v-if="imagePreviewUrl" style="text-align: center; margin-top: 10px;">
              <el-button type="warning" link @click="resetImage">Khôi phục ảnh cũ</el-button>
            </div>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card shadow="always" class="form-card">
            <template #header>
              <div class="card-header"><span>Phân loại</span></div>
            </template>

            <el-form-item label="Danh mục" prop="category">
              <el-select v-model="product.category" placeholder="Chọn danh mục" style="width: 100%">
                <el-option
                  v-for="item in availableCategories"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="Thương hiệu" prop="brand">
              <el-select v-model="product.brand" placeholder="Chọn thương hiệu" style="width: 100%">
                <el-option
                  v-for="item in availableBrands"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>

            <el-form-item label="Chất liệu" prop="material">
              <el-select v-model="product.material" placeholder="Chọn chất liệu" style="width: 100%">
                <el-option
                  v-for="item in availableMaterials"
                  :key="item.id"
                  :label="item.name"
                  :value="item.id"
                />
              </el-select>
            </el-form-item>
          </el-card>
        </el-col>
      </el-row>
    </el-form>

    <AppModal ref="confirmDialog" />
    <AppAlert ref="alertDialog" />
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { Check, UploadFilled } from '@element-plus/icons-vue';


import productService from '@/services/ProductService.js';
import categoryService from '@/services/CategoryService.js';
import brandService from '@/services/BrandService.js';
import materialService from '@/services/MaterialService.js';


import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();
const route = useRoute();
const ruleFormRef = ref(null);
const confirmDialog = ref(null);
const alertDialog = ref(null);


const isLoading = ref(true); 
const isSaving = ref(false); 
const productId = route.params.id; 

const product = reactive({
  name: '',
  description: '',
  brand: null,
  category: null,
  material: null,
  status: 1,
  imageUrl: '' 
});

const selectedImageFile = ref(null); 
const imagePreviewUrl = ref(null); 

const availableCategories = ref([]);
const availableBrands = ref([]);
const availableMaterials = ref([]);


const validateProductName = (rule, value, callback) => {
  if (!value) return callback(new Error('Tên sản phẩm không được để trống'));
  const cleanValue = value.trim();
  if (cleanValue.length < 3) return callback(new Error('Tên sản phẩm phải có ít nhất 3 ký tự'));

  const regex = /^[a-zA-Z0-9\sàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ_\-()/,.]+$/;
  if (!regex.test(cleanValue)) return callback(new Error('Tên chứa ký tự đặc biệt không hợp lệ'));

  callback();
};

const rules = reactive({
  name: [
    { required: true, message: 'Vui lòng nhập tên sản phẩm', trigger: 'blur' },
    { validator: validateProductName, trigger: ['blur', 'change'] }
  ],
  category: [{ required: true, message: 'Vui lòng chọn danh mục', trigger: 'change' }],
  brand: [{ required: true, message: 'Vui lòng chọn thương hiệu', trigger: 'change' }],
  material: [{ required: true, message: 'Vui lòng chọn chất liệu', trigger: 'change' }],
  description: [{ max: 1000, message: 'Mô tả quá dài', trigger: 'change' }]
});


onMounted(async () => {
  await fetchDropdownData();
  await fetchProductDetail();
});




const fetchDropdownData = async () => {
  try {
    const [categoryRes, brandRes, materialRes] = await Promise.all([
      categoryService.getAllCategories(),
      brandService.getAllBrands(),
      materialService.getAllMaterials(),
    ]);
    availableCategories.value = categoryRes.data;
    availableBrands.value = brandRes.data;
    availableMaterials.value = materialRes.data;
  } catch (error) {
    console.error(error);
    alertDialog.value.show('Lỗi tải dữ liệu phân loại.', 'Lỗi', 'error');
  }
};


const fetchProductDetail = async () => {
  try {
    const response = await productService.getProductById(productId);
    const data = response.data;

    
    product.name = data.name;
    product.description = data.description;
    product.status = data.status;
    product.imageUrl = data.imageUrl;

    
    product.brand = data.brand?.id || data.brand;
    product.category = data.category?.id || data.category;
    product.material = data.material?.id || data.material;

  } catch (error) {
    console.error("Lỗi tải sản phẩm:", error);
    alertDialog.value.show('Không tìm thấy sản phẩm hoặc lỗi kết nối.', 'Lỗi', 'error');
    router.push({ name: 'AdminProductList' });
  } finally {
    isLoading.value = false; 
  }
};


const handleImageChange = (uploadFile) => {
  const rawFile = uploadFile.raw;
  if (rawFile.size / 1024 / 1024 > 10) {
    alertDialog.value.show('Ảnh không được quá 10MB!', 'Lỗi', 'error');
    return;
  }
  selectedImageFile.value = rawFile;
  imagePreviewUrl.value = URL.createObjectURL(rawFile);
};

const resetImage = () => {
  selectedImageFile.value = null;
  imagePreviewUrl.value = null;
};


const submitForm = async (formEl) => {
  if (!formEl) return;

  await formEl.validate(async (valid) => {
    if (valid) {
      const isConfirmed = await confirmDialog.value.show(
        'Bạn có chắc chắn muốn lưu thay đổi không?',
        'Xác nhận cập nhật'
      );

      if (isConfirmed) {
        await updateProductToDatabase();
      }
    } else {
      alertDialog.value.show('Vui lòng kiểm tra lại thông tin nhập liệu.', 'Dữ liệu không hợp lệ', 'error');
    }
  });
};

const updateProductToDatabase = async () => {
  isSaving.value = true;
  try {
    let newImageUrl = product.imageUrl; 

    
    if (selectedImageFile.value) {
      const formData = new FormData();
      formData.append('file', selectedImageFile.value);
      const uploadResponse = await productService.uploadImage(formData);
      newImageUrl = uploadResponse.data.url;
    }

    const payload = {
      name: product.name,
      description: product.description,
      imageUrl: newImageUrl,
      brand: { id: product.brand },
      category: { id: product.category },
      material: { id: product.material },
      status: product.status
    };

    
    await productService.updateProduct(productId, payload);

    alertDialog.value.show('Cập nhật sản phẩm thành công!', 'Thành công', 'success');
    router.push({ name: 'AdminProductList' });

  } catch (error) {
    console.error("Lỗi update:", error);
    if (error.response && error.response.status === 409) {
      alertDialog.value.show('Tên sản phẩm bị trùng!', 'Lỗi', 'error');
    } else {
      alertDialog.value.show('Có lỗi xảy ra khi cập nhật.', 'Lỗi hệ thống', 'error');
    }
  } finally {
    isSaving.value = false;
  }
};

const cancel = async () => {
  const confirmExit = await confirmDialog.value.show(
    'Mọi thay đổi chưa lưu sẽ bị mất. Bạn có chắc muốn thoát?',
    'Cảnh báo'
  );
  if(confirmExit) {
    router.push({ name: 'AdminProductList' });
  }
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

:deep(.el-input__inner),
:deep(.el-textarea__inner),
:deep(.el-button),
:deep(.el-select),
:deep(.el-form-item__label),
:deep(.el-upload__text),
:deep(.el-radio__label),
:deep(.el-form-item__error) {
  font-family: 'Roboto', sans-serif !important;
  font-size: 15px !important;
}

.header-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.page-title {
  font-size: 34px;
  font-weight: 700;
  color: #1a1a1a;
  margin: 0;
  text-transform: uppercase;
  letter-spacing: -0.5px;
}

.form-card {
  border-radius: 8px;
  border: none;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.05);
  background: #fff;
}

.card-header {
  font-weight: 700;
  font-size: 16px;
  color: #303133;
}

:deep(.el-form-item__label) {
  font-weight: 600 !important;
  color: #303133 !important;
  margin-bottom: 4px !important;
}


.preview-img {
  max-width: 100%;
  max-height: 300px;
  border-radius: 6px;
  display: block;
  margin: 0 auto;
  object-fit: contain;
}

.image-preview-container {
  position: relative;
  overflow: hidden;
  border-radius: 6px;
  border: 1px solid #e4e7ed;
  padding: 5px;
}

.image-preview-container:hover .preview-overlay {
  opacity: 1;
}

.preview-overlay {
  position: absolute;
  top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(0,0,0,0.5);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: opacity 0.3s;
  pointer-events: none;
}

:deep(.el-icon--upload) {
  font-size: 48px;
  color: #409eff;
}


:deep(.el-form-item.is-success .el-input__validateIcon) {
  color: #67c23a !important;
  font-weight: bold;
}
:deep(.el-form-item.is-success .el-input__wrapper) {
  box-shadow: 0 0 0 1px #67c23a inset !important;
}
</style>
