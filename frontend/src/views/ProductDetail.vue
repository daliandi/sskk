<template>
  <div class="product-detail-page">
    <!-- Header -->
    <header class="page-header">
      <div class="header-inner">
        <router-link to="/" class="back-btn">← 返回首页</router-link>
        <h1 class="header-title">商品详情</h1>
        <div class="header-actions"></div>
      </div>
    </header>

    <!-- Loading -->
    <div v-if="loading" class="loading-container">
      <div class="spinner"></div>
      <p>加载商品信息...</p>
    </div>

    <!-- Product Not Found -->
    <div v-else-if="!product" class="not-found">
      <div class="nf-icon">🔍</div>
      <h2>商品未找到</h2>
      <p>请检查商品ID是否正确</p>
      <router-link to="/" class="btn btn-primary">返回首页</router-link>
    </div>

    <!-- Product Detail -->
    <div v-else class="product-container">
      <!-- Promo Section -->
      <div v-if="product.promotion" class="promo-section">
        <CountdownTimer 
          :end-time="product.promotion.endTime"
          :title="product.promotion.countdownTitle || '限时优惠倒计时'"
          @expired="onPromoExpired"
        />
      </div>

      <!-- Product Main Card -->
      <div class="detail-card">
        <div class="product-emoji">
          {{ product.emoji || '📦' }}
        </div>

        <div class="product-info">
          <!-- Promotion Tags (Parent → Child via props) -->
          <div class="tags-row" v-if="tags.length > 0">
            <PromotionTag
              v-for="(tag, idx) in tags"
              :key="idx"
              :type="tag.type"
              :text="tag.text"
              :discount="tag.discount"
            />
          </div>

          <h2 class="product-name">{{ product.name }}</h2>
          <p class="product-category">{{ product.category }}</p>
          <p class="product-desc">{{ product.description }}</p>

          <!-- Price Section -->
          <div class="price-section">
            <span class="current-price">¥{{ displayPrice }}</span>
            <span v-if="product.promotion?.originalPrice" class="original-price">
              ¥{{ product.promotion.originalPrice }}
            </span>
          </div>

          <!-- Stock & Sales Info -->
          <div class="meta-row">
            <span>库存：{{ product.promotion?.stock || 100 }} 件</span>
            <span>已售：{{ product.promotion?.sold || 328 }} 件</span>
          </div>

          <!-- Action Buttons -->
          <div class="action-row">
            <button class="btn-add-cart" @click="addToCart">
              🛒 加入购物车
            </button>
            <button class="btn-buy-now" @click="buyNow">
              ⚡ 立即购买
            </button>
          </div>
        </div>
      </div>

      <!-- Passed Props Info Card -->
      <div class="props-card">
        <h3>📋 父组件 → 子组件传值说明</h3>
        <div class="props-table">
          <div class="props-row">
            <span class="props-label">PromotionTag.type</span>
            <span class="props-value">{{ tags.map(t => t.type).join('、') }}</span>
          </div>
          <div class="props-row">
            <span class="props-label">PromotionTag.text</span>
            <span class="props-value">{{ tags.map(t => t.text).join('、') }}</span>
          </div>
          <div class="props-row">
            <span class="props-label">PromotionTag.discount</span>
            <span class="props-value">{{ tags.filter(t => t.discount).map(t => t.discount).join('、') || '无' }}</span>
          </div>
          <div class="props-row">
            <span class="props-label">CountdownTimer.endTime</span>
            <span class="props-value">{{ product.promotion?.endTime || '未设置' }}</span>
          </div>
          <div class="props-row">
            <span class="props-label">CountdownTimer.title</span>
            <span class="props-value">{{ product.promotion?.countdownTitle || '未设置' }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Toast -->
    <div v-if="toast.show" class="toast">{{ toast.message }}</div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useCartStore } from '../stores/cart'
import PromotionTag from '../components/PromotionTag.vue'
import CountdownTimer from '../components/CountdownTimer.vue'
import { getMockProductById } from '../api/mock'

const route = useRoute()
const router = useRouter()
const cartStore = useCartStore()

const product = ref(null)
const loading = ref(true)
const promoActive = ref(true)

const toast = ref({ show: false, message: '' })

// === Parent data computed for child components ===

// Build tags from promotion data (Parent → Child via props)
const tags = computed(() => {
  if (!product.value?.promotion?.tags) return []
  return product.value.promotion.tags.map(tag => ({
    type: tag.type || 'discount',
    text: tag.text || '促销',
    discount: tag.discount || ''
  }))
})

const displayPrice = computed(() => {
  if (!product.value) return '0.00'
  const p = product.value.promotion
  if (p && p.currentPrice) return p.currentPrice
  return product.value.price.toFixed(2)
})

// === Toast helper ===
function showToast(msg) {
  toast.value = { show: true, message: msg }
  setTimeout(() => { toast.value.show = false }, 2000)
}

// === Event handlers ===
function onPromoExpired() {
  promoActive.value = false
}

function addToCart() {
  if (!product.value) return
  cartStore.addToCart(product.value)
  showToast(`"${product.value.name}" 已加入购物车`)
}

function buyNow() {
  showToast('跳转结算页面...（演示）')
}

// === Load product ===
async function loadProduct() {
  loading.value = true
  try {
    const id = Number(route.params.id) || 1

    // Build a rich mock product with promotion data
    const baseProduct = await getMockProductById(id)
    const p = baseProduct?.data
    if (!p) {
      product.value = null
      return
    }

    // Add mock promotion data (simulating API response with promotion info)
    const promoData = buildPromotion(id, p)

    product.value = {
      ...p,
      promotion: promoData
    }
  } finally {
    loading.value = false
  }
}

function buildPromotion(id, base) {
  // Different products get different promotion scenarios
  const promos = {
    1: { // 智能手机 - 多标签 + 折扣
      tags: [
        { type: 'discount', text: '限时特惠', discount: '-200' },
        { type: 'flash', text: '秒杀', discount: '' },
        { type: 'limited', text: '最后50件', discount: '' }
      ],
      originalPrice: base.price + 500,
      currentPrice: base.price - 200,
      endTime: new Date(Date.now() + 2 * 60 * 60 * 1000 + 30 * 60 * 1000).toISOString(), // 2h30m
      countdownTitle: '限时特惠倒计时',
      stock: 50,
      sold: 1523
    },
    2: { // 笔记本电脑 - 新品
      tags: [
        { type: 'new', text: '新品首发', discount: '' },
        { type: 'discount', text: '预约立减', discount: '-300' }
      ],
      currentPrice: base.price - 300,
      endTime: new Date(Date.now() + 3 * 24 * 60 * 60 * 1000).toISOString(), // 3 days
      countdownTitle: '新品预售倒计时',
      stock: 200,
      sold: 856
    },
    3: { // 无线耳机 - flash sale
      tags: [
        { type: 'flash', text: '限时秒杀', discount: '' },
        { type: 'discount', text: '5折狂欢', discount: '-450' }
      ],
      originalPrice: base.price,
      currentPrice: (base.price * 0.5).toFixed(2),
      endTime: new Date(Date.now() + 45 * 60 * 1000).toISOString(), // 45 min
      countdownTitle: '秒杀倒计时',
      stock: 20,
      sold: 2891
    },
    6: { // 游戏手柄 - 限量
      tags: [
        { type: 'limited', text: '限量抢购', discount: '' },
        { type: 'discount', text: '粉丝回馈', discount: '-50' }
      ],
      originalPrice: base.price,
      currentPrice: base.price - 50,
      endTime: new Date(Date.now() + 6 * 60 * 60 * 1000).toISOString(), // 6 hours
      countdownTitle: '限量抢购倒计时',
      stock: 8,
      sold: 566
    }
  }

  if (promos[id]) return promos[id]

  // Default promotion for other products
  return {
    tags: [
      { type: 'discount', text: '平台补贴', discount: '-10' }
    ],
    currentPrice: (base.price * 0.95).toFixed(2),
    endTime: new Date(Date.now() + 24 * 60 * 60 * 1000).toISOString(),
    countdownTitle: '优惠倒计时',
    stock: 120,
    sold: 432
  }
}

onMounted(loadProduct)
watch(() => route.params.id, loadProduct)
</script>

<style scoped>
.product-detail-page {
  min-height: 100vh;
  background: var(--bg, #f8f9fc);
}

/* Header */
.page-header {
  background: linear-gradient(135deg, #667eea, #764ba2);
  padding: 1rem 1.5rem;
}
.header-inner {
  max-width: 960px;
  margin: 0 auto;
  display: flex;
  align-items: center;
  gap: 1rem;
}
.back-btn {
  color: rgba(255, 255, 255, 0.85);
  text-decoration: none;
  font-size: 0.9rem;
}
.back-btn:hover { color: white; }
.header-title {
  flex: 1;
  text-align: center;
  color: white;
  font-size: 1.1rem;
  margin: 0;
}

/* Loading */
.loading-container {
  text-align: center;
  padding: 4rem 1rem;
  color: var(--muted, #6c757d);
}
.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid var(--rule, #e0e4e8);
  border-top-color: var(--accent, #667eea);
  border-radius: 50%;
  margin: 0 auto 1rem;
  animation: spin 0.8s linear infinite;
}
@keyframes spin { to { transform: rotate(360deg); } }

/* Not Found */
.not-found {
  text-align: center;
  padding: 4rem 1rem;
}
.nf-icon { font-size: 3rem; margin-bottom: 1rem; }
.not-found h2 { margin-bottom: 0.5rem; }

/* Product Container */
.product-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 1.2rem;
}

/* Promo Section */
.promo-section {
  margin-bottom: 1rem;
}

/* Detail Card */
.detail-card {
  background: white;
  border-radius: 12px;
  padding: 2rem;
  display: flex;
  gap: 2rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
  margin-bottom: 1rem;
}

.product-emoji {
  font-size: 6rem;
  min-width: 140px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #f0f0ff, #faf0ff);
  border-radius: 12px;
}

.product-info {
  flex: 1;
}

.tags-row {
  margin-bottom: 0.8rem;
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.product-name {
  font-size: 1.5rem;
  font-weight: 700;
  color: #1a1a2e;
  margin: 0 0 4px;
}

.product-category {
  font-size: 0.8rem;
  color: #667eea;
  background: rgba(102, 126, 234, 0.1);
  display: inline-block;
  padding: 2px 10px;
  border-radius: 12px;
  margin-bottom: 8px;
}

.product-desc {
  color: #6c757d;
  font-size: 0.9rem;
  margin-bottom: 12px;
}

.price-section {
  margin-bottom: 10px;
}
.current-price {
  font-size: 1.8rem;
  font-weight: 700;
  color: #ff4757;
}
.original-price {
  font-size: 1rem;
  color: #aaa;
  text-decoration: line-through;
  margin-left: 10px;
}

.meta-row {
  display: flex;
  gap: 1.5rem;
  font-size: 0.85rem;
  color: #888;
  margin-bottom: 16px;
}

.action-row {
  display: flex;
  gap: 10px;
}
.btn-add-cart {
  flex: 1;
  padding: 10px;
  border: 2px solid #667eea;
  background: white;
  color: #667eea;
  border-radius: 8px;
  font-size: 0.95rem;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
}
.btn-add-cart:hover {
  background: #667eea;
  color: white;
}
.btn-buy-now {
  flex: 1;
  padding: 10px;
  border: none;
  background: linear-gradient(135deg, #ff4757, #ff6b81);
  color: white;
  border-radius: 8px;
  font-size: 0.95rem;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.2s;
}
.btn-buy-now:hover { opacity: 0.9; }

/* Props Card */
.props-card {
  background: white;
  border-radius: 12px;
  padding: 1.5rem;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}
.props-card h3 {
  margin: 0 0 1rem;
  font-size: 1.05rem;
  color: #1a1a2e;
}
.props-table {
  display: flex;
  flex-direction: column;
  gap: 8px;
}
.props-row {
  display: flex;
  gap: 1rem;
  padding: 8px 12px;
  background: #f8f9fc;
  border-radius: 6px;
  font-size: 0.85rem;
}
.props-label {
  font-weight: 600;
  color: #667eea;
  min-width: 200px;
  font-family: 'Consolas', monospace;
}
.props-value {
  color: #333;
  word-break: break-all;
}

/* Toast */
.toast {
  position: fixed;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  background: #1a1a2e;
  color: white;
  padding: 10px 24px;
  border-radius: 8px;
  z-index: 1000;
  animation: toastIn 0.3s ease;
}
@keyframes toastIn {
  from { opacity: 0; transform: translateX(-50%) translateY(-20px); }
  to { opacity: 1; transform: translateX(-50%) translateY(0); }
}

/* Responsive */
@media (max-width: 640px) {
  .detail-card {
    flex-direction: column;
    padding: 1.2rem;
    gap: 1rem;
  }
  .product-emoji {
    font-size: 4rem;
    min-width: unset;
    padding: 1.5rem;
  }
  .product-name { font-size: 1.2rem; }
  .props-label { min-width: 140px; }
}
</style>