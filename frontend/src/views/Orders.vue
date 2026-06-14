<template>
  <div class="app-container">
    <!-- 头部 -->
    <header class="app-header">
      <div class="header-content">
        <h1>电商商城系统</h1>
        <p class="header-subtitle">Vue 3 · Pinia · Vue Router · REST API</p>
      </div>
      <nav class="header-nav">
        <router-link to="/" class="nav-link">首页</router-link>
        <router-link to="/cart" class="nav-link">
          购物车
          <span v-if="cartStore.totalCount > 0" class="cart-badge">{{ cartStore.totalCount }}</span>
        </router-link>
        <router-link to="/orders" class="nav-link">我的订单</router-link>
        <a @click.prevent="handleLogout" class="nav-link" href="#">退出登录</a>
      </nav>
    </header>

    <main class="main-content">
      <h2 class="page-title">我的订单</h2>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner-large"></div>
        <p>加载订单中...</p>
      </div>

      <!-- 空订单状态 -->
      <div v-else-if="orders.length === 0" class="empty-state">
        <span style="font-size: 4rem;">📋</span>
        <h3>暂无订单</h3>
        <p>您还没有任何订单，快去选购商品吧！</p>
        <router-link to="/" class="btn btn-back">返回首页</router-link>
      </div>

      <!-- 订单列表 -->
      <div v-else class="orders-list">
        <div v-for="order in orders" :key="order.id" class="order-card">
          <div class="order-header">
            <div class="order-no">
              <span class="order-label">订单号：</span>
              <span class="order-value">{{ order.orderNo || order.id }}</span>
            </div>
            <span :class="['order-status', getStatusClass(order.status)]">
              {{ getStatusText(order.status) }}
            </span>
          </div>
          <div class="order-body">
            <div class="order-info-row">
              <span class="order-label">创建时间：</span>
              <span class="order-value">{{ formatTime(order.createTime || order.createdAt) }}</span>
            </div>
            <div class="order-info-row">
              <span class="order-label">订单总额：</span>
              <span class="order-total">¥{{ (order.totalPrice || order.totalAmount || 0).toFixed(2) }}</span>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- 消息提示 -->
    <div v-if="message" :class="['message', message.type]">
      {{ message.text }}
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import { getOrders } from '../api/orders'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const orders = ref([])
const loading = ref(false)
const message = ref(null)

const fetchOrders = async () => {
  loading.value = true
  try {
    const res = await getOrders()
    if (res.code === 200) {
      orders.value = res.data || []
    } else {
      showMessage(res.msg || '获取订单失败', 'error')
    }
  } catch (err) {
    showMessage('获取订单失败，请稍后重试', 'error')
  } finally {
    loading.value = false
  }
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const getStatusText = (status) => {
  const map = {
    0: '待支付',
    1: '已支付',
    2: '已发货',
    3: '已完成',
    4: '已取消',
    'PENDING': '待支付',
    'PAID': '已支付',
    'SHIPPED': '已发货',
    'COMPLETED': '已完成',
    'CANCELLED': '已取消'
  }
  return map[status] || '未知状态'
}

const getStatusClass = (status) => {
  const map = {
    0: 'status-pending',
    1: 'status-paid',
    2: 'status-shipped',
    3: 'status-completed',
    4: 'status-cancelled',
    'PENDING': 'status-pending',
    'PAID': 'status-paid',
    'SHIPPED': 'status-shipped',
    'COMPLETED': 'status-completed',
    'CANCELLED': 'status-cancelled'
  }
  return map[status] || ''
}

const formatTime = (time) => {
  if (!time) return '-'
  if (typeof time === 'number') {
    return new Date(time).toLocaleString('zh-CN')
  }
  return time
}

const showMessage = (text, type) => {
  message.value = { text, type }
  setTimeout(() => {
    message.value = null
  }, 3000)
}

onMounted(() => {
  fetchOrders()
})
</script>

<style scoped>
.app-container {
  min-height: 100vh;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  padding-bottom: 50px;
}

.app-header {
  background: rgba(0, 0, 0, 0.2);
  padding: 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-content h1 {
  color: white;
  font-size: 1.8rem;
  margin: 0;
}

.header-subtitle {
  color: rgba(255, 255, 255, 0.8);
  margin: 5px 0 0 0;
  font-size: 0.9rem;
}

.header-nav {
  display: flex;
  gap: 20px;
}

.nav-link {
  color: white;
  text-decoration: none;
  padding: 8px 16px;
  border-radius: 20px;
  transition: all 0.3s;
  position: relative;
  cursor: pointer;
}

.nav-link:hover,
.nav-link.router-link-active {
  background: rgba(255, 255, 255, 0.2);
}

.cart-badge {
  position: absolute;
  top: -5px;
  right: -5px;
  background: #ff4757;
  color: white;
  font-size: 0.7rem;
  padding: 2px 6px;
  border-radius: 10px;
}

.main-content {
  max-width: 900px;
  margin: 30px auto;
  padding: 0 20px;
}

.page-title {
  color: white;
  font-size: 1.8rem;
  margin-bottom: 20px;
}

.loading-state {
  text-align: center;
  padding: 80px 20px;
  color: white;
}

.loading-state p {
  margin-top: 15px;
  font-size: 1.1rem;
}

.loading-spinner-large {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
  margin: 0 auto;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: white;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 15px;
}

.empty-state h3 {
  margin: 15px 0 10px;
  font-size: 1.5rem;
}

.empty-state p {
  margin-bottom: 20px;
  opacity: 0.8;
}

.btn-back {
  display: inline-block;
  padding: 12px 30px;
  background: white;
  color: #667eea;
  text-decoration: none;
  border-radius: 25px;
  font-weight: 600;
  transition: all 0.3s;
}

.btn-back:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.3);
}

.orders-list {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.order-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.order-card:hover {
  transform: translateY(-2px);
}

.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px 20px;
  background: #f8f9ff;
  border-bottom: 1px solid #eee;
}

.order-no {
  display: flex;
  align-items: center;
  gap: 4px;
}

.order-label {
  color: #999;
  font-size: 0.9rem;
}

.order-value {
  color: #333;
  font-weight: 600;
  font-size: 0.95rem;
}

.order-status {
  padding: 4px 12px;
  border-radius: 15px;
  font-size: 0.85rem;
  font-weight: 600;
}

.status-pending {
  background: #fff3cd;
  color: #856404;
}

.status-paid {
  background: #d4edda;
  color: #155724;
}

.status-shipped {
  background: #cce5ff;
  color: #004085;
}

.status-completed {
  background: #d1ecf1;
  color: #0c5460;
}

.status-cancelled {
  background: #f8d7da;
  color: #721c24;
}

.order-body {
  padding: 15px 20px;
}

.order-info-row {
  display: flex;
  align-items: center;
  gap: 4px;
  margin-bottom: 8px;
}

.order-info-row:last-child {
  margin-bottom: 0;
}

.order-total {
  font-size: 1.2rem;
  font-weight: 700;
  color: #667eea;
}

.message {
  position: fixed;
  top: 20px;
  right: 20px;
  padding: 15px 25px;
  border-radius: 10px;
  color: white;
  font-weight: 600;
  z-index: 2000;
  animation: slideIn 0.3s ease;
}

.message.success {
  background: #28a745;
}

.message.error {
  background: #dc3545;
}

@keyframes slideIn {
  from {
    transform: translateX(100%);
    opacity: 0;
  }
  to {
    transform: translateX(0);
    opacity: 1;
  }
}
</style>
