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
      <!-- 统计卡片 -->
      <div class="stats-row">
        <div class="stat-card">
          <span class="stat-icon">📦</span>
          <div class="stat-info">
            <div class="stat-number">{{ products.length }}</div>
            <div class="stat-label">商品总数</div>
          </div>
        </div>
        <div class="stat-card">
          <span class="stat-icon">🛒</span>
          <div class="stat-info">
            <div class="stat-number">{{ cartStore.totalCount }}</div>
            <div class="stat-label">购物车商品</div>
          </div>
        </div>
        <div class="stat-card">
          <span class="stat-icon">💰</span>
          <div class="stat-info">
            <div class="stat-number">¥{{ cartStore.totalPrice.toFixed(2) }}</div>
            <div class="stat-label">购物车总价</div>
          </div>
        </div>
      </div>

      <!-- 搜索和操作栏 -->
      <div class="toolbar">
        <div class="search-box">
          <input
            v-model="searchKeyword"
            type="text"
            placeholder="搜索商品名称..."
            class="form-control"
          />
        </div>
      </div>

      <!-- 商品列表 -->
      <div class="products-grid">
        <div v-for="product in filteredProducts" :key="product.id" class="product-card">
          <div class="product-image">
            <span class="product-emoji">{{ product.emoji }}</span>
          </div>
          <div class="product-info">
            <h3 class="product-name">{{ product.name }}</h3>
            <p class="product-desc">{{ product.description }}</p>
            <div class="product-footer">
              <span class="product-price">¥{{ product.price.toFixed(2) }}</span>
              <button @click="addToCart(product)" class="btn btn-add-cart">
                加入购物车
              </button>
            </div>
          </div>
        </div>
      </div>

      <div v-if="filteredProducts.length === 0" class="empty-state">
        <span style="font-size: 3rem;">📭</span>
        <p>暂无商品</p>
      </div>
    </main>

    <!-- 消息提示 -->
    <div v-if="message" :class="['message', message.type]">
      {{ message.text }}
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import { getProducts } from '../api/products'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()
const searchKeyword = ref('')
const message = ref(null)

// Fallback mock data
const fallbackProducts = [
  { id: 1, name: '智能手机', description: '高性能旗舰手机，搭载最新处理器', price: 3999.00, emoji: '📱' },
  { id: 2, name: '笔记本电脑', description: '轻薄便携，办公娱乐两不误', price: 5999.00, emoji: '💻' },
  { id: 3, name: '无线耳机', description: '降噪功能，音质出众', price: 899.00, emoji: '🎧' },
  { id: 4, name: '智能手表', description: '健康监测，运动追踪', price: 1299.00, emoji: '⌚' },
  { id: 5, name: '平板电脑', description: '大屏体验，创作利器', price: 3299.00, emoji: '📲' },
  { id: 6, name: '游戏手柄', description: '人体工学设计，精准操控', price: 399.00, emoji: '🎮' },
  { id: 7, name: '蓝牙音箱', description: '高保真音质，便携设计', price: 299.00, emoji: '🔊' },
  { id: 8, name: '移动电源', description: '大容量，快充支持', price: 149.00, emoji: '🔋' }
]

const products = ref([])

const filteredProducts = computed(() => {
  if (!searchKeyword.value) return products.value
  const keyword = searchKeyword.value.toLowerCase()
  return products.value.filter(
    p => p.name.toLowerCase().includes(keyword) ||
         p.description.toLowerCase().includes(keyword)
  )
})

const fetchProducts = async () => {
  try {
    const res = await getProducts()
    if (res.code === 200 && res.data && res.data.length > 0) {
      products.value = res.data
    } else {
      products.value = fallbackProducts
    }
  } catch (err) {
    // API failed, use fallback mock data
    products.value = fallbackProducts
  }
}

const addToCart = (product) => {
  cartStore.addToCart(product)
  showMessage(`已将 "${product.name}" 加入购物车`, 'success')
}

const handleLogout = () => {
  userStore.logout()
  router.push('/login')
}

const showMessage = (text, type) => {
  message.value = { text, type }
  setTimeout(() => {
    message.value = null
  }, 3000)
}

onMounted(() => {
  fetchProducts()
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
  max-width: 1200px;
  margin: 30px auto;
  padding: 0 20px;
}

.stats-row {
  display: flex;
  gap: 20px;
  margin-bottom: 20px;
}

.stat-card {
  flex: 1;
  background: white;
  border-radius: 12px;
  padding: 20px;
  display: flex;
  align-items: center;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.stat-icon {
  font-size: 2rem;
  margin-right: 15px;
}

.stat-info {
  flex: 1;
}

.stat-number {
  font-size: 1.8rem;
  font-weight: 700;
  color: #667eea;
}

.stat-label {
  font-size: 0.85rem;
  color: #666;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: white;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
}

.search-box {
  flex: 1;
  max-width: 400px;
}

.search-box input {
  width: 100%;
  padding: 10px 20px;
  border: 2px solid #667eea;
  border-radius: 25px;
  font-size: 1rem;
  transition: all 0.3s;
}

.search-box input:focus {
  outline: none;
  box-shadow: 0 0 15px rgba(102, 126, 234, 0.3);
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.product-card {
  background: white;
  border-radius: 12px;
  overflow: hidden;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.product-card:hover {
  transform: translateY(-5px);
}

.product-image {
  height: 150px;
  background: linear-gradient(135deg, #f8f9ff 0%, #e8e5f5 100%);
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-emoji {
  font-size: 4rem;
}

.product-info {
  padding: 20px;
}

.product-name {
  font-size: 1.1rem;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #333;
}

.product-desc {
  font-size: 0.9rem;
  color: #666;
  margin: 0 0 15px 0;
  line-height: 1.4;
}

.product-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.product-price {
  font-size: 1.3rem;
  font-weight: 700;
  color: #667eea;
}

.btn-add-cart {
  padding: 8px 16px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 20px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-add-cart:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.empty-state {
  text-align: center;
  padding: 60px;
  color: white;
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
