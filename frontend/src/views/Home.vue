<template>
  <div class="app-container">
    <!-- 头部 -->
    <header class="app-header">
      <div class="header-content">
        <h1>电商商城系统</h1>
        <p class="header-subtitle">Vue 3 · Pinia · Vue Router · REST API · 分页查询</p>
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
            <div class="stat-number">{{ pagination.total }}</div>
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

      <!-- 搜索和筛选栏 -->
      <div class="toolbar">
        <div class="search-box">
          <input
            v-model="searchKeyword"
            @keyup.enter="handleSearch"
            type="text"
            placeholder="搜索商品名称..."
            class="form-control"
          />
        </div>
        <div class="category-filter">
          <select v-model="selectedCategory" @change="handleCategoryChange" class="form-select">
            <option v-for="cat in categories" :key="cat" :value="cat">{{ cat }}</option>
          </select>
        </div>
        <button @click="handleSearch" class="btn btn-search">🔍 搜索</button>
      </div>

      <!-- 加载状态 -->
      <div v-if="loading" class="loading-state">
        <div class="loading-spinner-large"></div>
        <p>加载商品中...</p>
      </div>

      <!-- 商品列表 -->
      <div v-else class="products-grid">
        <div v-for="product in products" :key="product.id" class="product-card">
          <router-link :to="'/product/' + product.id" class="product-image-link">
            <div class="product-image">
              <span class="product-emoji">{{ product.emoji }}</span>
            </div>
          </router-link>
          <div class="product-info">
            <router-link :to="'/product/' + product.id" class="product-name-link">
              <div class="product-category">{{ product.category }}</div>
              <h3 class="product-name">{{ product.name }}</h3>
            </router-link>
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

      <!-- 空状态 -->
      <div v-if="!loading && products.length === 0" class="empty-state">
        <span style="font-size: 3rem;">📭</span>
        <p>暂无商品</p>
      </div>

      <!-- 分页控件 -->
      <div v-if="!loading && pagination.pages > 1" class="pagination">
        <button
          @click="goToPage(pagination.pageNum - 1)"
          :disabled="pagination.pageNum <= 1"
          class="page-btn"
        >
          上一页
        </button>
        <div class="page-numbers">
          <button
            v-for="page in visiblePages"
            :key="page"
            @click="goToPage(page)"
            :class="['page-number', { active: page === pagination.pageNum }]"
          >
            {{ page }}
          </button>
        </div>
        <button
          @click="goToPage(pagination.pageNum + 1)"
          :disabled="pagination.pageNum >= pagination.pages"
          class="page-btn"
        >
          下一页
        </button>
        <span class="page-info">第 {{ pagination.pageNum }} / {{ pagination.pages }} 页 (共 {{ pagination.total }} 条)</span>
      </div>
    </main>

    <!-- 消息提示 -->
    <div v-if="message" :class="['message', message.type]">
      {{ message.text }}
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import { useUserStore } from '../stores/user'
import { getProducts, getCategories } from '../api/products'
import { getMockProducts, getMockCategories } from '../api/mock'

const router = useRouter()
const cartStore = useCartStore()
const userStore = useUserStore()

const searchKeyword = ref('')
const selectedCategory = ref('全部')
const categories = ref(['全部'])
const products = ref([])
const loading = ref(false)
const message = ref(null)
const useMock = ref(false)

const pagination = ref({
  pageNum: 1,
  pageSize: 8,
  total: 0,
  pages: 0
})

// Compute visible page numbers
const visiblePages = computed(() => {
  const current = pagination.value.pageNum
  const total = pagination.value.pages
  const pages = []
  const maxVisible = 5

  let start = Math.max(1, current - Math.floor(maxVisible / 2))
  let end = Math.min(total, start + maxVisible - 1)

  if (end - start + 1 < maxVisible) {
    start = Math.max(1, end - maxVisible + 1)
  }

  for (let i = start; i <= end; i++) {
    pages.push(i)
  }
  return pages
})

// Fetch categories
const fetchCategories = async () => {
  try {
    const res = await getCategories()
    if (res.code === 200 && res.data) {
      categories.value = res.data
    }
  } catch (err) {
    // Fallback to mock categories
    const mockRes = await getMockCategories()
    if (mockRes.code === 200) {
      categories.value = mockRes.data
    }
  }
}

// Fetch products with pagination
const fetchProducts = async () => {
  loading.value = true
  try {
    const params = {
      pageNum: pagination.value.pageNum,
      pageSize: pagination.value.pageSize,
      category: selectedCategory.value === '全部' ? '' : selectedCategory.value,
      keyword: searchKeyword.value
    }

    let res
    if (useMock.value) {
      res = await getMockProducts(params)
    } else {
      try {
        res = await getProducts(params)
        if (res.code !== 200 || !res.data) {
          throw new Error('API返回数据异常')
        }
      } catch (apiErr) {
        // API failed, switch to mock mode
        useMock.value = true
        res = await getMockProducts(params)
      }
    }

    if (res.code === 200) {
      const data = res.data
      if (Array.isArray(data)) {
        // Backend returns array directly (non-paginated)
        products.value = data
        pagination.value.total = data.length
        pagination.value.pages = 1
      } else if (data.list) {
        // Backend returns paginated data
        products.value = data.list
        pagination.value.total = data.total || 0
        pagination.value.pages = data.pages || 1
      } else {
        products.value = []
        pagination.value.total = 0
        pagination.value.pages = 0
      }
    } else {
      products.value = []
      pagination.value.total = 0
      pagination.value.pages = 0
    }
  } catch (err) {
    console.error('获取商品失败:', err)
    products.value = []
    pagination.value.total = 0
    pagination.value.pages = 0
  } finally {
    loading.value = false
  }
}

// Go to specific page
const goToPage = (page) => {
  if (page < 1 || page > pagination.value.pages) return
  pagination.value.pageNum = page
  fetchProducts()
}

// Handle search
const handleSearch = () => {
  pagination.value.pageNum = 1
  fetchProducts()
}

// Handle category change
const handleCategoryChange = () => {
  pagination.value.pageNum = 1
  fetchProducts()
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
  fetchCategories()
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
  gap: 15px;
  align-items: center;
  background: white;
  padding: 20px;
  border-radius: 12px;
  margin-bottom: 20px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  flex-wrap: wrap;
}

.search-box {
  flex: 1;
  min-width: 200px;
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

.category-filter {
  min-width: 120px;
}

.category-filter select {
  padding: 10px 15px;
  border: 2px solid #667eea;
  border-radius: 25px;
  font-size: 1rem;
  background: white;
  cursor: pointer;
  outline: none;
}

.btn-search {
  padding: 10px 24px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  border: none;
  border-radius: 25px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-search:hover {
  transform: translateY(-2px);
  box-shadow: 0 5px 15px rgba(102, 126, 234, 0.4);
}

.loading-state {
  text-align: center;
  padding: 80px 20px;
  color: white;
}

.loading-spinner-large {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(255, 255, 255, 0.3);
  border-top-color: white;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
  margin: 0 auto 15px;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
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

.product-category {
  display: inline-block;
  padding: 4px 12px;
  background: #f0f0f0;
  color: #667eea;
  font-size: 0.8rem;
  border-radius: 15px;
  margin-bottom: 8px;
  font-weight: 600;
}

.product-name {
  font-size: 1.1rem;
  font-weight: 600;
  margin: 0 0 8px 0;
  color: #333;
}

.product-image-link {
  text-decoration: none;
}
.product-name-link {
  text-decoration: none;
}
.product-name-link:hover .product-name {
  color: #667eea;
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

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 10px;
  margin-top: 30px;
  padding: 20px;
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 15px rgba(0, 0, 0, 0.1);
  flex-wrap: wrap;
}

.page-btn {
  padding: 8px 16px;
  background: #f0f0f0;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s;
}

.page-btn:hover:not(:disabled) {
  background: #667eea;
  color: white;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-numbers {
  display: flex;
  gap: 5px;
}

.page-number {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f0f0;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  font-weight: 600;
  transition: all 0.3s;
}

.page-number:hover {
  background: #667eea;
  color: white;
}

.page-number.active {
  background: #667eea;
  color: white;
}

.page-info {
  color: #666;
  font-size: 0.9rem;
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
