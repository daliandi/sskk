<template>
  <div class="countdown-timer" :class="{ 'countdown-ending': isEnding }">
    <div class="countdown-header">
      <span class="countdown-icon">⏰</span>
      <span class="countdown-title">{{ title }}</span>
    </div>
    <div class="countdown-display">
      <div class="time-block">
        <span class="time-value">{{ padZero(days) }}</span>
        <span class="time-label">天</span>
      </div>
      <span class="time-separator">:</span>
      <div class="time-block">
        <span class="time-value">{{ padZero(hours) }}</span>
        <span class="time-label">时</span>
      </div>
      <span class="time-separator">:</span>
      <div class="time-block">
        <span class="time-value">{{ padZero(minutes) }}</span>
        <span class="time-label">分</span>
      </div>
      <span class="time-separator">:</span>
      <div class="time-block">
        <span class="time-value">{{ padZero(seconds) }}</span>
        <span class="time-label">秒</span>
      </div>
    </div>
    <div v-if="isExpired" class="countdown-expired">
      活动已结束
    </div>
  </div>
</template>

<script setup>
import { ref, computed, watch, onMounted, onUnmounted } from 'vue'

const props = defineProps({
  endTime: {
    type: [String, Number, Date],
    required: true
  },
  title: {
    type: String,
    default: '限时优惠倒计时'
  }
})

const emit = defineEmits(['expired'])

const remaining = ref(0)
const isExpired = ref(false)
let timer = null

// Parse end time to timestamp
function parseEndTime() {
  if (props.endTime instanceof Date) return props.endTime.getTime()
  if (typeof props.endTime === 'number') return props.endTime
  // String format: "2026-06-15 23:59:59" or ISO
  return new Date(props.endTime).getTime()
}

const days = computed(() => Math.floor(remaining.value / (1000 * 60 * 60 * 24)))
const hours = computed(() => Math.floor((remaining.value % (1000 * 60 * 60 * 24)) / (1000 * 60 * 60)))
const minutes = computed(() => Math.floor((remaining.value % (1000 * 60 * 60)) / (1000 * 60)))
const seconds = computed(() => Math.floor((remaining.value % (1000 * 60)) / 1000))
const isEnding = computed(() => remaining.value > 0 && remaining.value < 3600000) // < 1 hour

function padZero(num) {
  return String(num).padStart(2, '0')
}

function updateCountdown() {
  const end = parseEndTime()
  const now = Date.now()
  remaining.value = Math.max(0, end - now)

  if (remaining.value <= 0) {
    isExpired.value = true
    clearInterval(timer)
    timer = null
    emit('expired')
  }
}

onMounted(() => {
  updateCountdown()
  timer = setInterval(updateCountdown, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.countdown-timer {
  background: linear-gradient(135deg, #1a1a2e, #16213e);
  border-radius: 12px;
  padding: 16px 20px;
  color: white;
  margin: 12px 0;
  border: 1px solid rgba(255, 255, 255, 0.1);
}

.countdown-ending {
  animation: countdownWarn 0.5s ease-in-out infinite alternate;
  border-color: #ff4757;
}

.countdown-header {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 10px;
  font-size: 0.9rem;
  opacity: 0.9;
}

.countdown-icon {
  font-size: 1.1rem;
}

.countdown-display {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
}

.time-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  min-width: 52px;
}

.time-value {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 6px;
  padding: 6px 10px;
  font-size: 1.5rem;
  font-weight: 700;
  font-family: 'Consolas', 'Courier New', monospace;
  min-width: 48px;
  text-align: center;
}

.time-label {
  font-size: 0.7rem;
  opacity: 0.7;
  margin-top: 2px;
}

.time-separator {
  font-size: 1.3rem;
  font-weight: 700;
  opacity: 0.5;
  margin-bottom: 12px;
}

.countdown-expired {
  text-align: center;
  color: #ff4757;
  font-weight: 600;
  margin-top: 8px;
  font-size: 0.9rem;
}

@keyframes countdownWarn {
  0% { box-shadow: 0 0 8px rgba(255, 71, 87, 0.3); }
  100% { box-shadow: 0 0 20px rgba(255, 71, 87, 0.7); }
}
</style>