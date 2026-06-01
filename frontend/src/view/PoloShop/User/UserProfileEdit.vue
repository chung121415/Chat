<template>
  <div class="profile-edit-container">
    <h2>Chỉnh sửa thông tin cá nhân</h2>
    <p class="description">Cập nhật hồ sơ và địa chỉ của bạn.</p>

    <div v-if="loading" class="loading-message">Đang tải dữ liệu...</div>
    <form v-else @submit.prevent="handleSubmit" class="edit-form">

      <div class="form-content-grid">

        <div class="column-left">
          <div class="form-group avatar-upload">
            <img
              :src="formData.avatarUrl || '/src/assets/default_avatar.png'"
              alt="Avatar"
              class="profile-avatar-large"
            />
            <input type="file" @change="handleFileUpload" ref="fileInput" style="display: none;" />
            <button type="button" @click="fileInput.click()" class="btn-upload">Chọn ảnh mới</button>
          </div>

          <hr class="separator-horizontal"/>

          <div class="form-group">
            <label for="name">Họ và tên <span class="required">*</span></label>
            <input type="text" id="name" v-model="formData.name" required @input="validate('name')" />
            <span v-if="errors.name" class="error-text">{{ errors.name }}</span>
          </div>

          <div class="form-group">
            <label for="phone">Số điện thoại</label>
            <input type="text" id="phone" v-model="formData.phone" @input="validate('phone')" />
            <span v-if="errors.phone" class="error-text">{{ errors.phone }}</span>
          </div>

          <div class="form-group gender-group">
            <label>Giới tính</label>
            <div class="radio-options">
              <label><input type="radio" v-model="formData.gender" :value="true" /> Nam</label>
              <label><input type="radio" v-model="formData.gender" :value="false" /> Nữ</label>
            </div>
          </div>

          <div class="form-group">
            <label for="birthDate">Ngày sinh</label>
            <input type="date" id="birthDate" v-model="formData.birthDate" />
          </div>
        </div>

        <div class="column-right">
          <h3>Địa chỉ mặc định</h3>

          <div class="form-group">
            <label for="province">Tỉnh/Thành phố</label>
            <select id="province" v-model="selectedProvinceId">
              <option :value="null">--- Chọn Tỉnh/Thành phố ---</option>
              <option v-for="p in provinces" :key="p.id" :value="p.id">{{ p.name }}</option>
            </select>
          </div>

          <div class="form-group">
            <label for="district">Quận/Huyện</label>
            <select id="district" v-model="selectedDistrictId" :disabled="!selectedProvinceId || districts.length === 0">
              <option :value="null">--- Chọn Quận/Huyện ---</option>
              <option v-for="d in districts" :key="d.id" :value="d.id">{{ d.name }}</option>
            </select>
          </div>

          <div class="form-group">
            <label for="ward">Phường/Xã</label>
            <select id="ward" v-model="selectedWardId" :disabled="!selectedDistrictId || wards.length === 0">
              <option :value="null">--- Chọn Phường/Xã ---</option>
              <option v-for="w in wards" :key="w.id" :value="w.id">{{ w.name }}</option>
            </select>
          </div>

          <div class="form-group">
            <label for="detailAddress">Địa chỉ cụ thể (Số nhà, tên đường)</label>
            <input type="text" id="detailAddress" v-model="addressData.detailAddress" />
          </div>
        </div>

      </div>
      <div class="form-actions">
        <button type="submit" class="btn-save" :disabled="isSubmitting || Object.keys(errors).length > 0">
          {{ isSubmitting ? 'Đang lưu...' : 'Lưu thay đổi' }}
        </button>
        <button type="button" @click="router.push({ name: 'UserProfile' })" class="btn-cancel">Hủy</button>
      </div>
      <p v-if="Object.keys(errors).length > 0" class="error-text error-summary">Vui lòng kiểm tra lại các trường bị lỗi.</p>
    </form>
  </div>
</template>

<script setup>
import { ref, onMounted, watch, inject } from 'vue';
import { useRouter } from 'vue-router';
import { useUserAuthStore } from '@/stores/UserAuthStore'; 
import CustomerService from '@/services/CustomerService';
import AccountService from '@/services/AccountService';
import LocationService from '@/services/LocationService';

const alertRef = inject('alertRef');
const modalRef = inject('modalRef');

const router = useRouter();
const userAuthStore = useUserAuthStore(); 
const fileInput = ref(null);

const loading = ref(true);
const isSubmitting = ref(false);
const errors = ref({});

const formData = ref({
  accountId: null,
  name: null,
  phone: null,
  email: null,
  gender: null,
  birthDate: null,
  avatarUrl: null,
});

const addressData = ref({
  addressId: null,
  customerId: null,
  detailAddress: null,
  ward: null,
  district: null,
  province: null,
});

const provinces = ref([]);
const districts = ref([]);
const wards = ref([]);

const selectedProvinceId = ref(null);
const selectedDistrictId = ref(null);
const selectedWardId = ref(null);

const validate = (field) => {
  delete errors.value[field];
  const phoneRegex = /^\d{10,11}$/;

  if (field === 'name' && !formData.value.name) {
    errors.value.name = 'Họ và tên không được để trống.';
  } else if (field === 'phone' && formData.value.phone && !phoneRegex.test(formData.value.phone)) {
    errors.value.phone = 'Số điện thoại không hợp lệ (10-11 chữ số).';
  }

  if (formData.value.name && formData.value.name.length < 2) {
    errors.value.name = 'Họ và tên phải có ít nhất 2 ký tự.';
  }

  return true;
};

const loadProvinces = async () => {
  try {
    const response = await LocationService.getAllProvinces();
    provinces.value = response.data;
  } catch (error) {
    console.error("Lỗi khi tải danh sách Tỉnh/Thành phố:", error);
    alertRef.value.error('Không tải được danh sách Tỉnh/Thành phố (Lỗi Backend).');
  }
}

const loadDistricts = async (provinceId) => {
  districts.value = [];
  wards.value = [];
  selectedDistrictId.value = null;
  selectedWardId.value = null;

  if (provinceId) {
    try {
      const response = await LocationService.getDistrictsByProvinceId(provinceId);
      districts.value = response.data;
    } catch (error) {
      console.error("Lỗi khi tải danh sách Quận/Huyện:", error);
    }
  }
}

const loadWards = async (districtId) => {
  wards.value = [];
  selectedWardId.value = null;

  if (districtId) {
    try {
      const response = await LocationService.getWardsByDistrictId(districtId);
      wards.value = response.data;
    } catch (error) {
      console.error("Lỗi khi tải danh sách Phường/Xã:", error);
    }
  }
}

watch(selectedProvinceId, (newId) => {
  if (newId) {
    loadDistricts(newId);
  } else {
    districts.value = [];
    wards.value = [];
    selectedDistrictId.value = null;
    selectedWardId.value = null;
  }
});
watch(selectedDistrictId, (newId) => {
  if (newId) {
    loadWards(newId);
  } else {
    wards.value = [];
    selectedWardId.value = null;
  }
});

const fetchProfileData = async (accountId) => {
  try {
    const [profileResponse, addressResponse] = await Promise.all([
      CustomerService.getProfileByAccountId(accountId),
      CustomerService.getCustomerAddressDetail(accountId)
    ]);

    const profileDataApi = profileResponse.data;
    const addressDataApi = addressResponse.data;

    let birthDateStr = null;
    if (profileDataApi.birthDate) {
      const date = new Date(profileDataApi.birthDate);
      birthDateStr = date.toISOString().split('T')[0];
    }

    formData.value = {
      accountId: accountId,
      name: profileDataApi.name,
      phone: profileDataApi.phone,
      email: profileDataApi.email,
      gender: profileDataApi.gender,
      birthDate: birthDateStr,
      avatarUrl: profileDataApi.avatarUrl,
    };

    if (addressDataApi.provinceId) {
      selectedProvinceId.value = addressDataApi.provinceId;

      const districtsResponse = await LocationService.getDistrictsByProvinceId(addressDataApi.provinceId);
      districts.value = districtsResponse.data;

      if (addressDataApi.districtId) {
        selectedDistrictId.value = addressDataApi.districtId;
        const wardsResponse = await LocationService.getWardsByDistrictId(addressDataApi.districtId);
        wards.value = wardsResponse.data;

        if (addressDataApi.wardId) {
          selectedWardId.value = addressDataApi.wardId;
        }
      }
    }

    addressData.value = {
      addressId: addressDataApi.addressId,
      customerId: addressDataApi.customerId,
      detailAddress: addressDataApi.detailAddress,
    };

  } catch (error) {
    console.error("Lỗi khi tải dữ liệu profile:", error);
    alertRef.value.error('Không thể tải dữ liệu hồ sơ (Lỗi Backend).');
  } finally {
    loading.value = false;
  }
};

const handleFileUpload = async (event) => {
  const file = event.target.files[0];
  if (!file) return;

  isSubmitting.value = true;
  alertRef.value.info('Đang tải ảnh lên...');

  try {
    const newAvatarUrl = await AccountService.updateAvatar(file);
    formData.value.avatarUrl = newAvatarUrl;

    await submitUpdate();

    alertRef.value.success('Cập nhật ảnh đại diện thành công!');
  } catch (error) {
    console.error("Lỗi upload hoặc cập nhật avatar:", error);
    alertRef.value.error('Lỗi khi cập nhật ảnh đại diện.');
  } finally {
    isSubmitting.value = false;
  }
};

const handleSubmit = async () => {
  validate('name');
  validate('phone');

  if (Object.keys(errors.value).length > 0) {
    alertRef.value.warning('Vui lòng kiểm tra lại thông tin nhập liệu.');
    return;
  }

  isSubmitting.value = true;
  alertRef.value.info('Đang lưu thông tin...');

  try {
    await submitUpdate();

    alertRef.value.success('Lưu hồ sơ thành công!');

    setTimeout(() => {
      router.push({ name: 'UserProfile' });
    }, 1500);

  } catch (error) {
    console.error("Lỗi khi lưu hồ sơ:", error);
    alertRef.value.error(error.response?.data?.message || 'Lỗi khi lưu hồ sơ.');
  } finally {
    isSubmitting.value = false;
  }
};

const submitUpdate = async () => {
  const addressPayload = {
    addressId: addressData.value.addressId,
    customerId: addressData.value.customerId,
    detailAddress: addressData.value.detailAddress,
    provinceId: selectedProvinceId.value,
    districtId: selectedDistrictId.value,
    wardId: selectedWardId.value,
  };

  const payload = {
    accountId: formData.value.accountId,
    name: formData.value.name,
    phone: formData.value.phone,
    gender: formData.value.gender,
    birthDate: formData.value.birthDate,
    avatarUrl: formData.value.avatarUrl,
    addressPayload: addressPayload,
  };

  await CustomerService.updateCustomerProfile(payload);
};

onMounted(async () => {
  const accountId = userAuthStore.user?.account?.id || userAuthStore.user?.id; 
  if (accountId) {
    await loadProvinces();
    await fetchProfileData(accountId);
  } else {
    router.push({ name: 'LoginUser' });
  }
});
</script>

<style scoped>
.profile-edit-container {
  max-width: 800px;
  margin: 40px auto;
  padding: 30px;
  border-radius: 8px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
  background-color: #ffffff;
}

h2 {
  text-align: center;
  color: #3498db;
  margin-bottom: 5px;
}
.description {
  text-align: center;
  color: #7f8c8d;
  margin-bottom: 25px;
}
h3 {
  font-size: 1.1em;
  color: #2c3e50;
  border-bottom: 1px solid #eee;
  padding-bottom: 5px;
  margin-bottom: 15px;
}

.form-content-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 30px;
  padding-top: 20px;
  border-top: 1px solid #eee;
  margin-bottom: 30px;
}

.column-left {
  padding-right: 25px;
  border-right: 1px solid #f1f1f1;
  display: flex;
  flex-direction: column;
}
.column-right {
  padding-left: 25px;
  display: flex;
  flex-direction: column;
}

.separator-horizontal {
  border: none;
  height: 1px;
  background-color: #f1f1f1;
  margin: 20px 0;
  display: none;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  font-weight: bold;
  margin-bottom: 5px;
  color: #2c3e50;
}

.form-group input[type="text"],
.form-group input[type="date"],
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px;
  border: 1px solid #ccc;
  border-radius: 4px;
  box-sizing: border-box;
  height: 40px;
}
.form-group select {
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 24 24' fill='%23333'%3E%3Cpath d='M7 10l5 5 5-5z'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 10px center;
  background-size: 1em;
}


.gender-group .radio-options {
  display: flex;
  gap: 20px;
  padding: 5px 0;
}
.gender-group label {
  font-weight: normal;
}

.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 20px;
  padding-top: 0px;
}
.profile-avatar-large {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 10px;
  border: 3px solid #3498db;
}
.btn-upload {
  padding: 8px 15px;
  background-color: #f1c40f;
  color: #333;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-size: 14px;
}
.btn-upload:hover {
  background-color: #e6b300;
}

.error-text {
  display: block;
  color: #e74c3c;
  font-size: 0.85em;
  margin-top: 4px;
}
.error-summary {
  text-align: center;
  font-weight: bold;
  margin-top: 15px;
}

.form-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.btn-save, .btn-cancel {
  padding: 10px 20px;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  font-weight: bold;
  transition: opacity 0.3s;
}

.btn-save {
  background-color: #2ecc71;
  color: white;
}
.btn-save:hover {
  opacity: 0.9;
}
.btn-save:disabled {
  background-color: #95a5a6;
  cursor: not-allowed;
}

.btn-cancel {
  background-color: #ecf0f1;
  color: #34495e;
}
.btn-cancel:hover {
  background-color: #d4d8d9;
}

.required {
  color: #e74c3c;
}
</style>
