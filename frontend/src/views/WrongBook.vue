<template>
  <div class="wrong">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <div>
            <span class="title">错题本</span>
            <span class="hint">按「最近一次作答为错误」筛选，答对后会自动移出</span>
          </div>
          <el-button :icon="Refresh" @click="load">刷新</el-button>
        </div>
      </template>

      <el-empty v-if="!loading && !list.length" description="还没有错题，继续保持" />

      <div v-else v-loading="loading" class="list">
        <div v-for="item in list" :key="item.id" class="item">
          <div class="item-head">
            <el-tag size="small" type="info">{{ item.categoryName }}</el-tag>
            <el-tag size="small" :type="difficultyType(item.difficulty)">
              {{ difficultyText(item.difficulty) }}
            </el-tag>
            <div class="spacer"></div>
            <span class="time">最近答错：{{ item.lastTime }}</span>
          </div>
          <div class="stem">{{ item.stem }}</div>
          <div class="options">
            <div v-for="opt in optionsOf(item)" :key="opt.key" :class="['opt', opt.key === item.answer ? 'right' : '']">
              <span class="key">{{ opt.key }}</span>{{ opt.text }}
            </div>
          </div>
          <el-collapse class="analysis">
            <el-collapse-item title="查看解析">
              <div class="analysis-text">{{ item.analysis }}</div>
            </el-collapse-item>
          </el-collapse>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { Refresh } from '@element-plus/icons-vue'
import { wrongList } from '../api/quiz'

const list = ref([])
const loading = ref(false)

const optionsOf = (item) => [
  { key: 'A', text: item.optionA },
  { key: 'B', text: item.optionB },
  { key: 'C', text: item.optionC },
  { key: 'D', text: item.optionD }
]

const difficultyText = (d) => ({ 1: '简单', 2: '中等', 3: '困难' }[d] || '未标注')
const difficultyType = (d) => ({ 1: 'success', 2: 'warning', 3: 'danger' }[d] || 'info')

const load = async () => {
  loading.value = true
  try {
    list.value = await wrongList(50)
  } finally {
    loading.value = false
  }
}

onMounted(load)
</script>

<style scoped>
.wrong {
  max-width: 900px;
  margin: 0 auto;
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

.list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.item {
  border: 1px solid #e4e3dd;
  border-radius: 8px;
  padding: 16px;
  background: #fff;
}

.item-head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.spacer {
  flex: 1;
}

.time {
  font-size: 12px;
  color: #9aa0a6;
}

.stem {
  font-size: 14px;
  line-height: 1.7;
  margin: 12px 0;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.opt {
  font-size: 13px;
  color: #5f6670;
  padding: 8px 12px;
  border-radius: 6px;
  background: #fafaf9;
}

.opt.right {
  background: #eef5f1;
  color: #35705a;
  font-weight: 600;
}

.key {
  display: inline-block;
  width: 20px;
  color: #9aa0a6;
}

.opt.right .key {
  color: #35705a;
}

.analysis {
  margin-top: 10px;
}

.analysis-text {
  font-size: 13px;
  line-height: 1.8;
  color: #3f4550;
}
</style>
