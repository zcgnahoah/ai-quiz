<template>
  <div class="stats" v-loading="loading">
    <el-row :gutter="16">
      <el-col :xs="12" :sm="6" v-for="card in cards" :key="card.label">
        <el-card shadow="never" class="stat-card">
          <div class="stat-label">{{ card.label }}</div>
          <div class="stat-value" :style="{ color: card.color }">{{ card.value }}</div>
        </el-card>
      </el-col>
    </el-row>

    <el-card shadow="never" class="chart-card">
      <template #header>
        <div class="head">
          <div>
            <span class="title">各分类正确率</span>
            <span class="hint">样本 ≥ 3 题的分类才会给出强弱提示</span>
          </div>
          <el-button :icon="Refresh" @click="load">刷新</el-button>
        </div>
      </template>

      <el-empty v-if="!stats.categories || !stats.categories.length" description="还没有答题记录，先去刷几题" />

      <div v-else class="bars">
        <div v-for="item in stats.categories" :key="item.categoryId" class="bar-row">
          <div class="bar-name">
            {{ item.categoryName }}
            <span v-if="isWeak(item)" class="weak">需加强</span>
            <span v-else-if="isStrong(item)" class="strong">已掌握</span>
          </div>
          <div class="bar-track">
            <div class="bar-fill" :style="{ width: (item.accuracy || 0) + '%', background: barColor(item) }"></div>
          </div>
          <div class="bar-value">
            {{ item.accuracy }}%
            <span class="sub">{{ item.correctCount }}/{{ item.totalCount }}</span>
          </div>
        </div>
      </div>
    </el-card>

    <el-card shadow="never" class="chart-card">
      <template #header>
        <span class="title">下一步建议</span>
      </template>
      <ul class="advice">
        <li v-if="!stats.totalCount">还没有答题记录，先到「刷题」里练 5 道看看手感。</li>
        <li v-if="stats.wrongCount > 0">
          错题本里有 {{ stats.wrongCount }} 道题，建议先复盘错题再刷新题。
        </li>
        <li v-if="weakest">当前最薄弱的是「{{ weakest.categoryName }}」（正确率 {{ weakest.accuracy }}%），可以限定该分类针对性练习。</li>
        <li v-if="stats.totalCount && stats.accuracy >= 80">整体正确率 {{ stats.accuracy }}%，可以去「AI 问答」让模型帮你把高频题讲深一层。</li>
      </ul>
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { myStats } from '../api/quiz'

const loading = ref(false)
const stats = ref({
  totalCount: 0,
  correctCount: 0,
  wrongCount: 0,
  accuracy: 0,
  questionCount: 0,
  todayCount: 0,
  categories: []
})

const cards = computed(() => [
  { label: '累计答题', value: stats.value.totalCount, color: '#1a1b1c' },
  { label: '总正确率', value: (stats.value.accuracy ?? 0) + '%', color: '#35705a' },
  { label: '今日答题', value: stats.value.todayCount, color: '#4f6b9a' },
  { label: '覆盖题目', value: stats.value.questionCount, color: '#9a6a2f' }
])

const weakest = computed(() => {
  const list = (stats.value.categories || []).filter((item) => item.totalCount >= 3)
  if (!list.length) return null
  return list.reduce((min, item) => (item.accuracy < min.accuracy ? item : min), list[0])
})

const isWeak = (item) => item.totalCount >= 3 && item.accuracy < 60
const isStrong = (item) => item.totalCount >= 3 && item.accuracy >= 85

const barColor = (item) => {
  if (item.totalCount < 3) return '#c8ccd2'
  if (item.accuracy < 60) return '#a14e50'
  if (item.accuracy < 85) return '#9a6a2f'
  return '#35705a'
}

const load = async () => {
  loading.value = true
  try {
    stats.value = await myStats()
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.stats {
  max-width: 900px;
  margin: 0 auto;
}

.stat-card {
  margin-bottom: 16px;
}

.stat-label {
  font-size: 13px;
  color: #5f6670;
}

.stat-value {
  font-size: 28px;
  font-weight: 600;
  margin-top: 6px;
}

.chart-card {
  margin-bottom: 16px;
}

.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 16px;
  font-weight: 600;
}

.hint {
  font-size: 12px;
  color: #9aa0a6;
  margin-left: 8px;
}

.bars {
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.bar-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.bar-name {
  width: 150px;
  font-size: 13px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  gap: 6px;
}

.weak {
  font-size: 11px;
  color: #a14e50;
  background: #fbf0f0;
  border-radius: 4px;
  padding: 1px 5px;
}

.strong {
  font-size: 11px;
  color: #35705a;
  background: #eef5f1;
  border-radius: 4px;
  padding: 1px 5px;
}

.bar-track {
  flex: 1;
  height: 20px;
  background: #f7f7f5;
  border-radius: 4px;
  overflow: hidden;
}

.bar-fill {
  height: 100%;
  border-radius: 4px;
  transition: width 0.4s ease;
}

.bar-value {
  width: 120px;
  text-align: right;
  font-size: 13px;
  flex-shrink: 0;
}

.sub {
  color: #9aa0a6;
  font-size: 12px;
  margin-left: 4px;
}

.advice {
  margin: 0;
  padding-left: 18px;
  font-size: 13px;
  line-height: 2;
  color: #3f4550;
}
</style>
