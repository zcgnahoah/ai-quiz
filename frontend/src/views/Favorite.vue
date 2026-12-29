<template>
  <div class="fav">
    <el-card shadow="never">
      <template #header>
        <div class="head">
          <div>
            <span class="title">我的收藏</span>
            <span class="hint">共 {{ total }} 道</span>
          </div>
        </div>
      </template>

      <el-empty v-if="!loading && !list.length" description="还没有收藏，刷题时点右上角星标即可收藏" />

      <div v-else v-loading="loading" class="grid">
        <div v-for="item in list" :key="item.id" class="card">
          <div class="card-head">
            <el-tag size="small" type="info">{{ item.categoryName }}</el-tag>
            <el-tag size="small" :type="difficultyType(item.difficulty)">
              {{ difficultyText(item.difficulty) }}
            </el-tag>
            <div class="spacer"></div>
            <el-button link type="warning" :icon="StarFilled" @click="unfavorite(item)">取消收藏</el-button>
          </div>
          <div class="stem">{{ item.stem }}</div>
          <div class="options">
            <div v-for="opt in optionsOf(item)" :key="opt.key" class="opt">
              <span class="key">{{ opt.key }}</span>{{ opt.text }}
            </div>
          </div>
          <div class="card-foot">
            <el-button link type="primary" @click="askAi(item)">让 AI 讲讲</el-button>
          </div>
        </div>
      </div>

      <el-pagination
        v-if="total > pageSize"
        v-model:current-page="pageNum"
        :page-size="pageSize"
        :total="total"
        layout="total, prev, pager, next"
        class="pager"
        @current-change="load"
      />
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { StarFilled } from '@element-plus/icons-vue'
import { favoriteList, removeFavorite } from '../api/quiz'

const router = useRouter()
const list = ref([])
const total = ref(0)
const pageNum = ref(1)
const pageSize = ref(6)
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
    const data = await favoriteList({ pageNum: pageNum.value, pageSize: pageSize.value })
    list.value = data.list
    total.value = data.total
  } finally {
    loading.value = false
  }
}

const unfavorite = async (item) => {
  await removeFavorite(item.id)
  ElMessage.success('已取消收藏')
  if (list.value.length === 1 && pageNum.value > 1) {
    pageNum.value -= 1
  }
  load()
}

const askAi = (item) => {
  router.push({ path: '/ai', query: { qid: item.id } })
}

onMounted(load)
</script>

<style scoped>
.fav {
  max-width: 1040px;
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

.grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(420px, 1fr));
  gap: 16px;
}

.card {
  border: 1px solid #e4e3dd;
  border-radius: 8px;
  padding: 16px;
  background: #fff;
  display: flex;
  flex-direction: column;
}

.card-head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.spacer {
  flex: 1;
}

.stem {
  font-size: 14px;
  line-height: 1.7;
  margin: 12px 0;
  font-weight: 500;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 6px;
  flex: 1;
}

.opt {
  font-size: 13px;
  color: #5f6670;
  padding: 8px 12px;
  border-radius: 6px;
  background: #fafaf9;
}

.key {
  display: inline-block;
  width: 20px;
  color: #9aa0a6;
}

.card-foot {
  margin-top: 10px;
  text-align: right;
}

.pager {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
