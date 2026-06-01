<template>
  <div id="admin-layout" :class="{ 'sidebar-closed': isClosed }">
    <nav id="sidebar" :class="{ close: isClosed }">
      <div class="sidebar-header">
        <div class="logo-container" v-show="!isClosed">
          <img src="@/assets/logo/Chatt.png" alt="Chatt Logo" class="logo-img" />
        </div>
        <div class="logo-mini" v-show="isClosed">
        </div>
      </div>

      <div class="sidebar-menu-body">
        <ul>
          <li>
            <router-link :to="{ name: 'AdminDashboard' }" class="nav-link">
              <el-icon class="menu-icon"><DataBoard /></el-icon>
              <span>Bảng điều khiển</span>
            </router-link>
          </li>

          <li>
            <router-link :to="{ name: 'AdminPosSystem' }" class="nav-link">
              <el-icon class="menu-icon"><Shop /></el-icon>
              <span>Bán hàng tại quầy</span>
            </router-link>
          </li>

          <li>
            <router-link :to="{ name: 'AdminBillList' }" class="nav-link">
              <el-icon class="menu-icon"><List /></el-icon>
              <span>Quản lý đơn hàng</span>
            </router-link>
          </li>

          <li v-for="(menu, index) in menus" :key="index">
            <template v-if="menu.items && menu.items.length > 0">
              <button @click="toggleSubMenu(index)" class="dropdown-btn" :class="{ rotate: menu.show }">
                <el-icon class="menu-icon">
                  <component :is="menu.iconComponent" />
                </el-icon>
                <span>{{ menu.title }}</span>
                <el-icon class="arrow-icon"><ArrowDown /></el-icon>
              </button>

              <div class="sub-menu" :class="{ show: menu.show }">
                <div class="sub-menu-inner">
                  <router-link
                    v-for="(item, i) in menu.items"
                    :key="i"
                    :to="{ name: item.routeName }"
                    class="sub-menu-link"
                  >
                    {{ item.name }}
                  </router-link>
                </div>
              </div>
            </template>

            <template v-else>
              <router-link :to="{ name: menu.routeName }" class="nav-link">
                <el-icon class="menu-icon">
                  <component :is="menu.iconComponent" />
                </el-icon>
                <span>{{ menu.title }}</span>
              </router-link>
            </template>
          </li>
        </ul>
      </div>

      <div class="sidebar-footer">
        <button @click="confirmLogout" class="nav-link logout-btn">
          <el-icon class="menu-icon"><SwitchButton /></el-icon>
          <span>Đăng xuất</span>
        </button>
      </div>
    </nav>

    <main>
      <header class="topbar">
        <div class="topbar-left">
          <button @click="toggleSidebar" class="toggle-btn-top">
            <el-icon size="24" color="#303133">
              <Expand v-if="isClosed" /><Fold v-else />
            </el-icon>
          </button>
        </div>

        <div class="topbar-right">
          <div class="notification-bell">
            <el-icon :size="24"><Bell /></el-icon>
            <span class="notification-dot"></span>
          </div>

          <div class="user-profile" @click="viewAdminProfile">
            <el-avatar :size="40" :src="computedAvatarUrl" />
            <div class="user-info">
              <span>{{ currentAdmin.name }}</span>
              <small>{{ getDisplayRole(currentAdmin.roleName) }}</small>
            </div>
          </div>
        </div>
      </header>

      <div class="content-wrapper">
        <router-view />
      </div>
    </main>

    <ProfileDialog
      v-model:profileVisible="profileVisible"
      :adminData="currentAdmin"
      :avatarUrl="computedAvatarUrl"
      @change-password="confirmChangePasswordAction"
      @edit-profile="confirmEditProfileAction"
    />

    <AppModal ref="appModal" />
    <AppAlert ref="appAlert" />
  </div>
</template>

<script setup>
import { ref, markRaw, reactive, onMounted, computed, watch } from "vue";
import { useRouter } from "vue-router";
import AppModal from "@/components/AppModal.vue";
import AppAlert from "@/components/AppAlert.vue";
import ProfileDialog from "@/components/ProfileDialog.vue";
import AccountService from "@/services/AccountService";
import { useAdminAuthStore } from '@/stores/AdminAuthStore';
import {
  Expand, Fold, DataBoard, Shop, List, Box, User, Ticket, Histogram, SwitchButton, ArrowDown, Bell
} from '@element-plus/icons-vue';

const router = useRouter();
const adminAuthStore = useAdminAuthStore();
const appModal = ref(null);
const appAlert = ref(null);
const isClosed = ref(false);

const profileVisible = ref(false);

const DEFAULT_AVATAR = 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png';

const currentAdmin = reactive({
  id: null,
  code: '',
  name: 'Đang tải...',
  phoneNumber: '',
  email: '',
  gender: true,
  birthDate: '',
  userName: '',
  roleName: 'Administrator',
  avatarUrl: DEFAULT_AVATAR,
});

const computedAvatarUrl = computed(() => {
  return currentAdmin.avatarUrl || DEFAULT_AVATAR;
});

const getDisplayRole = (roleName) => {
  const name = (roleName || '').toUpperCase();
  if (name === 'ADMIN' || name === 'ADMINISTRATOR' || name === '1') {
    return 'Quản trị viên';
  }
  if (name === 'STAFF' || name === '2') {
    return 'Nhân viên';
  }
  return roleName;
};

const loadCurrentAdmin = async () => {
  const adminAccount = adminAuthStore.user?.account || adminAuthStore.user;
  const role = adminAuthStore.user?.role;
  let accountId = null;

  if (adminAccount) {
    accountId = adminAccount.id;

    Object.assign(currentAdmin, {
      id: adminAccount.id,
      code: adminAccount.code || ('ACC' + adminAccount.id),
      name: adminAccount.fullName || adminAccount.name || adminAccount.userName || 'Admin',
      phoneNumber: adminAccount.phoneNumber || '---',
      email: adminAccount.email || 'N/A',
      gender: adminAccount.gender !== undefined ? adminAccount.gender : true,
      birthDate: adminAccount.birthDate || '2000-01-01',
      userName: adminAccount.userName,
      roleName: adminAccount.roleName || role,
      avatarUrl: adminAccount.avatarUrl || DEFAULT_AVATAR,
    });
  }

  if (accountId) {
    try {
      const response = await AccountService.getProfileData(accountId);
      const profileData = response.data;

      Object.assign(currentAdmin, {
        id: profileData.id,
        code: profileData.code || ('ACC' + profileData.id),
        name: profileData.fullName || profileData.name || currentAdmin.name,
        phoneNumber: profileData.phoneNumber || '---',
        email: profileData.email || 'N/A',
        gender: profileData.gender !== undefined ? profileData.gender : true,
        birthDate: profileData.birthDate || '2000-01-01',
        userName: profileData.userName || currentAdmin.userName,
        roleName: profileData.roleName || currentAdmin.roleName,
        avatarUrl: profileData.avatarUrl || DEFAULT_AVATAR,
      });

      adminAuthStore.setUser(profileData);


    } catch (error) {
      console.error("Lỗi khi tải Profile Admin từ API:", error);
      if (appAlert.value) appAlert.value.error("Không tải được chi tiết hồ sơ cá nhân.");
    }
  }
};

onMounted(() => {
  loadCurrentAdmin();
});

watch(
  () => router.currentRoute.value.name,
  (newName) => {
    if (newName === 'AdminDashboard' && router.currentRoute.value.query.reload === 'true') {
      loadCurrentAdmin();
      router.replace({ query: { reload: undefined } });
    }
  }
);


const viewAdminProfile = async () => {
  if (!currentAdmin.id && adminAuthStore.isAuthenticated) {
    await loadCurrentAdmin();
  }

  if (!currentAdmin.id && appAlert.value) {
    appAlert.value.warning('Không thể tải thông tin hồ sơ cá nhân. Vui lòng thử đăng nhập lại.');
    return;
  }

  profileVisible.value = true;
};

const confirmChangePasswordAction = async () => {
  if (!appModal.value) return;
  profileVisible.value = false;

  const confirmed = await appModal.value.show({
    message: "Bạn có muốn chuyển đến trang **Đổi mật khẩu** không?",
    title: "Xác nhận Đổi mật khẩu",
    confirmText: "Chuyển hướng",
    type: "warning"
  });

  if (confirmed) {
    router.push({ name: 'ChangePassword' });
    if (appAlert.value) appAlert.value.info("Chuyển hướng đến trang Đổi mật khẩu.");
  }
};

const confirmEditProfileAction = () => {
  profileVisible.value = false;
  router.push({ name: 'AdminEditProfile' });
  if (appAlert.value) appAlert.value.info("Đang chuyển đến trang Chỉnh sửa Profile.");
};

const menus = ref([
  {
    title: "Quản lý sản phẩm",
    show: false,
    iconComponent: markRaw(Box),
    items: [
      { name: "Danh sách sản phẩm", routeName: 'AdminProductList' },
      { name: "Thương hiệu", routeName: 'AdminBrandList' },
      { name: "Màu sắc", routeName: 'AdminColorList' },
      { name: "Chất liệu", routeName: 'AdminMaterialList' },
      { name: "Kích cỡ", routeName: 'AdminSizeList' },
      { name: "Loại", routeName: 'AdminCategoryList' },
    ],
  },
  {
    title: "Quản lý người dùng",
    show: false,
    iconComponent: markRaw(User),
    items: [
      { name: "Danh sách khách hàng", routeName: 'AdminCustomerList'},
      { name: "Danh sách nhân viên", routeName: 'AdminStaffList'},
    ],
  },
  {
    title: "Quản lý mã giảm giá",
    show: false,
    iconComponent: markRaw(Ticket),
    routeName: 'AdminVoucherList',
    items: []
  }
]);

const toggleSidebar = () => {
  isClosed.value = !isClosed.value;
  closeAllSubMenus();
};

const toggleSubMenu = (index) => {
  const wasOpen = menus.value[index].show;
  menus.value.forEach((menu, i) => {
    if (i !== index) menu.show = false;
  });
  menus.value[index].show = !wasOpen;
  if (isClosed.value) isClosed.value = false;
};

const closeAllSubMenus = () => {
  menus.value.forEach((m) => (m.show = false));
};

const confirmLogout = async () => {
  if (!appModal.value) return;
  const confirmed = await appModal.value.show({
    message: 'Bạn có chắc chắn muốn đăng xuất khỏi hệ thống?',
    title: 'Xác nhận Đăng xuất',
    confirmText: 'Đăng xuất',
    type: 'danger'
  });

  if (confirmed) {
    adminAuthStore.logout();
    router.replace({ name: 'AdminLogin' });
    if (appAlert.value) appAlert.value.success('Bạn đã đăng xuất thành công.');
  }
};
</script>

<style>
:root {
  --base-clr: #000000;
  --line-clr: #42434a;
  --hover-clr: #222533;
  --text-clr: #e6e6ef;
  --accent-clr: #4A70A9;
  --secondary-text-clr: #b0b3c1;
}
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: "Roboto", sans-serif;
  line-height: 1.5;
  font-size: 14px;
}
body { background-color: #f5f7fa; }
</style>

<style scoped>
#admin-layout {
  display: grid;
  grid-template-columns: 260px 1fr;
  transition: grid-template-columns 300ms ease-in-out;
  min-height: 100vh;
}
#admin-layout.sidebar-closed {
  grid-template-columns: 0px 1fr;
}
@media (min-width: 768px) {
  #admin-layout.sidebar-closed {
    grid-template-columns: 70px 1fr;
  }
}

#sidebar {
  height: 100vh;
  background-color: var(--base-clr);
  border-right: 1px solid var(--line-clr);
  position: sticky;
  top: 0;
  display: flex;
  flex-direction: column;
  z-index: 100;
  overflow: hidden;
  transition: width 300ms;
}

.sidebar-header {
  height: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;
  border-bottom: 1px solid rgba(255,255,255,0.05);
  flex-shrink: 0;
}

.logo-container {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  overflow: hidden;
}

.logo-img {
  max-height: 100px;
  width: auto;
  object-fit: contain;
  transition: all 0.3s;
}

#sidebar.close .sidebar-header {
  height: 64px;
  padding: 0;
}
#sidebar.close .logo-container { display: none; }

.sidebar-menu-body {
  flex-grow: 1;
  overflow-y: auto;
  overflow-x: hidden;
  padding: 16px 10px;
}
.sidebar-menu-body::-webkit-scrollbar { width: 4px; }
.sidebar-menu-body::-webkit-scrollbar-thumb { background: #42434a; border-radius: 4px; }

#sidebar ul {
  list-style: none;
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.sidebar-footer {
  flex-shrink: 0;
  padding: 10px;
  border-top: 1px solid var(--line-clr);
  background-color: var(--base-clr);
}

.nav-link, .dropdown-btn {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border-radius: 8px;
  color: var(--text-clr);
  text-decoration: none;
  transition: all 0.2s ease;
  width: 100%;
  background: transparent;
  border: none;
  cursor: pointer;
  font-size: 14px;
  white-space: nowrap;
}

.nav-link:hover, .dropdown-btn:hover {
  background-color: var(--hover-clr);
  color: #fff;
}

.nav-link.router-link-active,
.sub-menu-link.router-link-active {
  background-color: var(--accent-clr);
  color: #fff;
  font-weight: 500;
  box-shadow: 0 4px 12px rgba(0,0,0,0.2);
  border-radius: 8px;
}

.menu-icon { font-size: 20px; margin-right: 12px; min-width: 20px; text-align: center; }

#sidebar.close .nav-link, #sidebar.close .dropdown-btn { padding: 12px; justify-content: center; }
#sidebar.close .nav-link span, #sidebar.close .dropdown-btn span, #sidebar.close .arrow-icon { display: none; }
#sidebar.close .menu-icon { margin-right: 0; }

.sub-menu { display: grid; grid-template-rows: 0fr; transition: grid-template-rows 0.25s cubic-bezier(0.4, 0, 0.2, 1); }
.sub-menu.show { grid-template-rows: 1fr; }
.sub-menu-inner { overflow: hidden; min-height: 0; }
.sub-menu-link {
  display: block; padding: 10px 12px 10px 48px; color: var(--secondary-text-clr);
  text-decoration: none; border-radius: 8px; font-size: 13px; margin-top: 2px;
  transition: background-color 0.2s, color 0.2s;
}
.sub-menu-link:hover { color: #fff; background-color: rgba(255,255,255,0.05); }
.arrow-icon { margin-left: auto; transition: transform 0.3s; font-size: 12px; }
.rotate .arrow-icon { transform: rotate(180deg); }

main {
  display: flex;
  flex-direction: column;
  min-width: 0;
  min-height: calc(100vh);
}
.topbar {
  height: 64px; background-color: #fff; border-bottom: 1px solid #e6e6e6;
  display: flex; align-items: center; justify-content: space-between;
  padding: 0 24px;
  position: sticky; top: 0; z-index: 99;
}

.toggle-btn-top {
  background: transparent;
  border: none;
  cursor: pointer;
  padding: 8px;
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: background-color 0.2s;
}
.toggle-btn-top:hover {
  background-color: #f3f4f6;
}

.topbar-right { display: flex; align-items: center; gap: 24px; }
.notification-bell { position: relative; cursor: pointer; color: #606266; }
.notification-dot { position: absolute; top: 0; right: 0; width: 8px; height: 8px; background-color: #f56c6c; border-radius: 50%; }
.user-profile { display: flex; align-items: center; gap: 10px; cursor: pointer; transition: opacity 0.2s; }
.user-profile:hover { opacity: 0.85; }
.user-info { display: flex; flex-direction: column; line-height: 1.2; }
.user-info span { font-weight: 600; color: #303133; }
.user-info small { font-size: 12px; color: #909399; }

.logout-btn { color: #ff6b6b; }
.logout-btn:hover { background-color: rgba(255, 107, 107, 0.1); color: #ff4757; }

@media (max-width: 768px) {
  #admin-layout { grid-template-columns: 1fr; }
  #sidebar { display: none; }
}
</style>
