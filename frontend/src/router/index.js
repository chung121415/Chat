import { createRouter, createWebHistory } from 'vue-router'
import { useAdminAuthStore } from '@/stores/AdminAuthStore';
import { useUserAuthStore } from '@/stores/UserAuthStore';

import AdminLayout from '@/view/layout/AdminLayout.vue'
import Control from '@/view/dashboard/control/Control.vue'
import PosSystem from '@/view/dashboard/possystem/PosSystem.vue'

import ProductList from '@/view/dashboard/product/ProductList.vue'
import ProductAdd from '@/view/dashboard/product/ProductAdd.vue'
import ProductEdit from '@/view/dashboard/product/ProductEdit.vue'
import ProductDetailList from '@/view/dashboard/product-detail/ProductDetailList.vue'
import ProductDetailAdd from '@/view/dashboard/product-detail/ProductDetailAdd.vue'
import ProductDetailEdit from '@/view/dashboard/product-detail/ProductDetailEdit.vue'

import CategoryList from '@/view/dashboard/category/CategoryList.vue'
import CategoryAdd from '@/view/dashboard/category/CategoryAdd.vue'
import CategoryEdit from '@/view/dashboard/category/CategoryEdit.vue'

import BrandList from '@/view/dashboard/brand/BrandList.vue'
import BrandAdd from '@/view/dashboard/brand/BrandAdd.vue'
import BrandEdit from '@/view/dashboard/brand/BrandEdit.vue'

import ColorList from '@/view/dashboard/color/ColorList.vue'
import ColorAdd from '@/view/dashboard/color/ColorAdd.vue'
import ColorEdit from '@/view/dashboard/color/ColorEdit.vue'

import SizeList from '@/view/dashboard/size/SizeList.vue'
import SizeAdd from '@/view/dashboard/size/SizeAdd.vue'
import SizeEdit from '@/view/dashboard/size/SizeEdit.vue'

import MaterialList from '@/view/dashboard/material/MaterialList.vue'
import MaterialAdd from '@/view/dashboard/material/MaterialAdd.vue'
import MaterialEdit from '@/view/dashboard/material/MaterialEdit.vue'

import BillList from '@/view/dashboard/bill/BillList.vue'
import BillDetail from '@/view/dashboard/bill/BillDetail.vue'
import VoucherList from '@/view/dashboard/voucher/VoucherList.vue'
import StaffList from '@/view/dashboard/staff/StaffList.vue'
import CustomerList from '@/view/dashboard/customer/CustomerList.vue'

import AdminLogin from '@/view/dashboard/login/Login.vue'
import ForgotPassword from '@/view/dashboard/login/ForgotPassword.vue'
import ChangePassword from '@/view/dashboard/login/ChangePassword.vue'
import EditProfileForm from '@/components/EditProfileForm.vue'

import ShopLayout from '@/view/PoloShop/HomePage/ShopLayout.vue'
import HomePage from '@/view/PoloShop/HomePage/HomePage.vue'
import ProductUser from '@/view/PoloShop/Product/ProductUser.vue'
import CartList from '@/view/PoloShop/Cart/CartList.vue'
import PayList from '@/view/PoloShop/Pay/PayList.vue'
import PaymentCallBack from '@/view/PoloShop/Pay/PaymentCallBack.vue'
import ContactList from '@/view/PoloShop/Contact/ContactList.vue'
import RegisterList from '@/view/PoloShop/Register/RegisterList.vue'
import LoginUser from '@/view/PoloShop/Login/LoginUser.vue'
import ProductUserDetail from '@/view/PoloShop/Product/ProductUserDetail.vue'
import GuaranteePolicy from '@/view/PoloShop/Guarantee/GuaranteePolicy.vue'
import IntroductionList from '@/view/PoloShop/Introduction/IntroductionList.vue'
import SaleOff from '@/view/PoloShop/Product/SaleOff.vue'
import UserProfile from '@/view/PoloShop/User/UserProfile.vue'
import UserProfileEdit from '@/view/PoloShop/User/UserProfileEdit.vue'
import OrderTracking from '@/view/PoloShop/Order/OrderTrackingPage.vue'
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/shop',
      component: ShopLayout,
      children: [
        {
          path: '',
          name: 'HomePage',
          component: HomePage
        },
        {
          path: 'products',
          name: 'ProductUser',
          component: ProductUser
        },
        { path: 'product/:id', name: 'ProductUserDetail', component: ProductUserDetail, props: true },
        { path: 'cart', name: 'CartList', component: CartList, meta: { requiresAuth: true, authType: 'user' } },
        { path: 'pay', name: 'PayList', component: PayList, meta: { requiresAuth: true, authType: 'user' } },
        { path: '/payment-callback', name: 'PaymentCallback', component: PaymentCallBack},
        { path: 'contact', name: 'ContactList', component: ContactList },
        { path: 'profile', name: 'UserProfile', component: UserProfile, meta: { requiresAuth: true, authType: 'user' }},
        { path: 'profile/edit', name: 'UserProfileEdit', component: UserProfileEdit, meta: { requiresAuth: true, authType: 'user' }},
        { path: 'login-user', name: 'LoginUser', component: LoginUser, meta: { requiresGuest: true, authType: 'user' } },
        { path: 'register', name: 'RegisterList', component: RegisterList, meta: { requiresGuest: true, authType: 'user' } },
        { path: 'order-tracking', name: 'OrderTracking', component: OrderTracking },
        { path: 'guaranteePolicy', name: 'GuaranteePolicy', component: GuaranteePolicy },
        { path: 'introduction', name: 'IntroductionList', component: IntroductionList },
        { path: 'sale-off', name: 'SaleOff', component: SaleOff },
      ]
    },

    {
      path: '/auth',
      children: [
        { path: 'login', name: 'AdminLogin', component: AdminLogin, meta: { requiresGuest: true, authType: 'admin' } },
        { path: 'forgot-password', name: 'ForgotPassword', component: ForgotPassword, meta: { requiresGuest: true, authType: 'admin' } },
        { path: 'change-password', name: 'ChangePassword', component: ChangePassword, meta: { requiresGuest: true, authType: 'admin' } },
      ]
    },

    {
      path: '/admin',
      component: AdminLayout,
      meta: { requiresAuth: true, authType: 'admin' },
      children: [
        { path: '', redirect: '/admin/dashboard' },
        { path: 'dashboard', name: 'AdminDashboard', component: Control },
        { path: 'pos-system', name: 'AdminPosSystem', component: PosSystem },

        { path: 'products', name: 'AdminProductList', component: ProductList },
        { path: 'products/add', name: 'AdminProductAdd', component: ProductAdd },
        { path: 'products/edit/:id', name: 'AdminProductEdit', component: ProductEdit, props: true },

        { path: 'products/:id/details', name: 'AdminProductDetailList', component: ProductDetailList, props: true },
        { path: 'products/:id/details/add', name: 'AdminProductDetailAdd', component: ProductDetailAdd, props: true },
        { path: 'products/:id/details/edit/:detailId', name: 'AdminProductDetailEdit', component: ProductDetailEdit, props: true },

        { path: 'categories', name: 'AdminCategoryList', component: CategoryList },
        { path: 'categories/add', name: 'AdminCategoryAdd', component: CategoryAdd },
        { path: 'categories/edit/:id', name: 'AdminCategoryEdit', component: CategoryEdit, props: true },

        { path: 'brands', name: 'AdminBrandList', component: BrandList },
        { path: 'brands/add', name: 'AdminBrandAdd', component: BrandAdd },
        { path: 'brands/edit/:id', name: 'AdminBrandEdit', component: BrandEdit, props: true },

        { path: 'colors', name: 'AdminColorList', component: ColorList },
        { path: 'colors/add', name: 'AdminColorAdd', component: ColorAdd },
        { path: 'colors/edit/:id', name: 'AdminColorEdit', component: ColorEdit, props: true },

        { path: 'sizes', name: 'AdminSizeList', component: SizeList },
        { path: 'sizes/add', name: 'AdminSizeAdd', component: SizeAdd },
        { path: 'sizes/edit/:id', name: 'AdminSizeEdit', component: SizeEdit, props: true },

        { path: 'materials', name: 'AdminMaterialList', component: MaterialList },
        { path: 'materials/add', name: 'AdminMaterialAdd', component: MaterialAdd },
        { path: 'materials/edit/:id', name: 'AdminMaterialEdit', component: MaterialEdit, props: true },

        { path: 'bills', name: 'AdminBillList', component: BillList },
        { path: 'bills/:id', name: 'AdminBillDetail', component: BillDetail, props: true },

        { path: 'customers', name: 'AdminCustomerList', component: CustomerList },

        { path: 'vouchers', name: 'AdminVoucherList', component: VoucherList },

        { path: 'staffs', name: 'AdminStaffList', component: StaffList },
        { path: 'my-profile', name: 'AdminEditProfile', component: EditProfileForm },
      ]
    },

    { path: '/', redirect: { name: 'HomePage' } },
  ],
})

router.beforeEach((to, from, next) => {
  const adminAuthStore = useAdminAuthStore();
  const userAuthStore = useUserAuthStore();
  const requiredType = to.meta.authType;

  const isAdminAuthenticated = adminAuthStore.isAuthenticated;
  const isUserAuthenticated = userAuthStore.isAuthenticated;

  if (to.meta.requiresAuth) {
    if (requiredType === 'admin') {
      if (isAdminAuthenticated) {
        next();
      } else {
        next({ name: 'AdminLogin' });
      }
    } else if (requiredType === 'user') {
      if (isUserAuthenticated) {
        next();
      } else {
        next({ name: 'LoginUser' });
      }
    } else {
      next({ name: 'HomePage' });
    }
  } else if (to.meta.requiresGuest) {
    if (requiredType === 'admin') {
      if (isAdminAuthenticated) {
        next({ name: 'AdminDashboard' });
      } else {
        next();
      }
    } else if (requiredType === 'user') {
      if (isUserAuthenticated) {
        next({ name: 'HomePage' });
      } else {
        next();
      }
    } else {
      next();
    }
  } else {
    next();
  }
});

export default router
