<template>
  <div class="page-container">
    <div class="header-row">
      <h2 class="page-title">THÊM SẢN PHẨM MỚI</h2>
      <div class="header-actions">
        <el-button @click="cancel" size="large">Hủy bỏ</el-button>
        <el-button type="primary" @click="submitForm(ruleFormRef)" size="large" :loading="isSaving">
          <el-icon style="margin-right: 5px"><Check /></el-icon> Lưu sản phẩm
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
                :rows="6"
                placeholder="Nhập mô tả chi tiết sản phẩm..."
                maxlength="1000"
                show-word-limit
              />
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
              <div v-if="imagePreviewUrl" class="image-preview-container">
                <img :src="imagePreviewUrl" class="preview-img" />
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
              <el-button type="danger" link @click.stop="removeImage">Xóa ảnh</el-button>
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
import { useRouter } from 'vue-router';
import { Check, UploadFilled } from '@element-plus/icons-vue';


import productService from '@/services/ProductService.js';
import categoryService from '@/services/CategoryService.js';
import brandService from '@/services/BrandService.js';
import materialService from '@/services/MaterialService.js';


import AppModal from '@/components/AppModal.vue';
import AppAlert from '@/components/AppAlert.vue';

const router = useRouter();
const ruleFormRef = ref(null);
const confirmDialog = ref(null);
const alertDialog = ref(null);


const isSaving = ref(false);
const product = reactive({
  name: '',
  description: '',
  brand: null,
  category: null,
  material: null,
});

const selectedImageFile = ref(null);
const imagePreviewUrl = ref(null);
const availableCategories = ref([]);
const availableBrands = ref([]);
const availableMaterials = ref([]);



const validateProductName = (rule, value, callback) => {
  if (!value) {
    return callback(new Error('Tên sản phẩm không được để trống'));
  }

  
  const cleanValue = value.trim();

  if (cleanValue.length < 3) {
    return callback(new Error('Tên sản phẩm phải có ít nhất 3 ký tự (không tính khoảng trắng)'));
  }

  
  const regex = /^[a-zA-Z0-9\sàáạảãâầấậẩẫăằắặẳẵèéẹẻẽêềếệểễìíịỉĩòóọỏõôồốộổỗơờớợởỡùúụủũưừứựửữỳýỵỷỹđÀÁẠẢÃÂẦẤẬẨẪĂẰẮẶẲẴÈÉẸẺẼÊỀẾỆỂỄÌÍỊỈĨÒÓỌỎÕÔỒỐỘỔỖƠỜỚỢỞỠÙÚỤỦŨƯỪỨỰỬỮỲÝỴỶỸĐ_\-()/,.]+$/;

  if (!regex.test(cleanValue)) {
    return callback(new Error('Tên chứa ký tự đặc biệt không hợp lệ (@, #, $, %,...)'));
  }
  callback();
};


const rules = reactive({
  name: [
    { required: true, message: 'Vui lòng nhập tên sản phẩm', trigger: 'blur' },
    
    { validator: validateProductName, trigger: ['blur', 'change'] }
  ],
  category: [
    { required: true, message: 'Vui lòng chọn danh mục', trigger: 'change' }
  ],
  brand: [
    { required: true, message: 'Vui lòng chọn thương hiệu', trigger: 'change' }
  ],
  material: [
    { required: true, message: 'Vui lòng chọn chất liệu', trigger: 'change' }
  ],
  description: [
    { max: 1000, message: 'Mô tả không được vượt quá 1000 ký tự', trigger: 'change' }
  ]
});


onMounted(() => {
  fetchDropdownData();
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
    console.error("Lỗi tải dữ liệu:", error);
    alertDialog.value.show('Không thể tải dữ liệu danh mục/thương hiệu.', 'Lỗi kết nối', 'error');
  }
};

const handleImageChange = (uploadFile) => {
  const rawFile = uploadFile.raw;
  if (rawFile.size / 1024 / 1024 > 10) {
    alertDialog.value.show('Ảnh không được vượt quá 10MB!', 'File quá lớn', 'error');
    return;
  }
  selectedImageFile.value = rawFile;
  imagePreviewUrl.value = URL.createObjectURL(rawFile);
};

const removeImage = () => {
  imagePreviewUrl.value = null;
  selectedImageFile.value = null;
};


const submitForm = async (formEl) => {
  if (!formEl) return;

  
  await formEl.validate(async (valid, fields) => {
    if (valid) {
      
      const isConfirmed = await confirmDialog.value.show(
        'Bạn có chắc chắn muốn thêm sản phẩm này không?',
        'Xác nhận thêm mới'
      );

      if (isConfirmed) {
        await saveProductToDatabase();
      }
    } else {
      
      alertDialog.value.show('Vui lòng kiểm tra lại các trường nhập liệu màu đỏ!', 'Dữ liệu chưa hợp lệ', 'error');
      console.log('Validation errors:', fields);
    }
  });
};

const saveProductToDatabase = async () => {
  isSaving.value = true;
  try {
    let uploadedImageUrl = null;

    
    if (selectedImageFile.value) {
      const formData = new FormData();
      formData.append('file', selectedImageFile.value);
      const uploadResponse = await productService.uploadImage(formData);
      uploadedImageUrl = uploadResponse.data.url;
    }

    const payload = {
      name: product.name, 
      description: product.description,
      imageUrl: uploadedImageUrl,
      brand: { id: product.brand },
      category: { id: product.category },
      material: { id: product.material },
      status: 1
    };

    await productService.createProduct(payload);

    
    alertDialog.value.show('Đã thêm sản phẩm thành công!', 'Thành công', 'success');
    router.push({ name: 'AdminProductList' });

  } catch (error) {
    console.error("Lỗi lưu sản phẩm:", error);

    
    if (error.response && (error.response.status === 409 || error.response.data?.message?.includes('exist'))) {
      alertDialog.value.show('Tên sản phẩm này đã tồn tại trong hệ thống!', 'Lỗi trùng lặp', 'error');
    } else {
      alertDialog.value.show('Đã xảy ra lỗi khi lưu sản phẩm.', 'Lỗi hệ thống', 'error');
    }
  } finally {
    isSaving.value = false;
  }
};

const cancel = async () => {
  
  if(product.name || product.description) {
    const confirmExit = await confirmDialog.value.show(
      'Dữ liệu bạn nhập sẽ bị mất. Bạn có chắc chắn muốn hủy?',
      'Cảnh báo'
    );
    if(confirmExit) {
      router.push({ name: 'AdminProductList' });
    }
  } else {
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
}

.image-preview-container {
  position: relative;
  overflow: hidden;
  border-radius: 6px;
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
