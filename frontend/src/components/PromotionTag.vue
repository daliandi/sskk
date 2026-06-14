<template>
  <div class="promotion-tag" :class="tagClass">
    <span class="tag-icon">{{ tagIcon }}</span>
    <span class="tag-text">{{ text }}</span>
    <span v-if="discount" class="tag-discount">{{ discount }}</span>
  </div>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  type: {
    type: String,
    default: 'discount', // discount | flash | new | limited
    validator: (v) => ['discount', 'flash', 'new', 'limited'].includes(v)
  },
  text: {
    type: String,
    default: '促销'
  },
  discount: {
    type: String,
    default: ''
  }
})

const tagClass = computed(() => {
  const map = {
    discount: 'tag-discount-style',
    flash: 'tag-flash',
    new: 'tag-new',
    limited: 'tag-limited'
  }
  return map[props.type] || 'tag-discount-style'
})

const tagIcon = computed(() => {
  const map = {
    discount: '🏷️',
    flash: '⚡',
    new: '🆕',
    limited: '🔥'
  }
  return map[props.type] || '🏷️'
})
</script>

<style scoped>
.promotion-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  border-radius: 4px;
  font-size: 0.85rem;
  font-weight: 600;
  margin-right: 8px;
  margin-bottom: 6px;
  animation: tagBounce 0.5s ease;
}

.tag-icon {
  font-size: 1rem;
}

.tag-discount {
  background: rgba(255, 255, 255, 0.3);
  padding: 1px 6px;
  border-radius: 3px;
  font-size: 0.75rem;
}

.tag-discount-style {
  background: linear-gradient(135deg, #ff4757, #ff6b81);
  color: white;
}

.tag-flash {
  background: linear-gradient(135deg, #ffa502, #ff6348);
  color: white;
  animation: flashPulse 0.8s ease-in-out infinite alternate;
}

.tag-new {
  background: linear-gradient(135deg, #2ed573, #7bed9f);
  color: white;
}

.tag-limited {
  background: linear-gradient(135deg, #a55eea, #8854d0);
  color: white;
  animation: tagBounce 0.5s ease;
}

@keyframes tagBounce {
  0% { transform: scale(0); opacity: 0; }
  50% { transform: scale(1.15); }
  100% { transform: scale(1); opacity: 1; }
}

@keyframes flashPulse {
  0% { box-shadow: 0 0 5px rgba(255, 165, 2, 0.4); }
  100% { box-shadow: 0 0 15px rgba(255, 165, 2, 0.8); }
}
</style>