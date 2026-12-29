<template>
  <div class="practice">
    <el-card shadow="never" class="filter-card">
      <div class="filters">
        <el-select v-model="categoryId" placeholder="全部分类" clearable style="width: 180px" @change="load">
          <el-option v-for="c in categoryList" :key="c.id" :label="c.name" :value="c.id" />
        </el-select>
        <el-select v-model="difficulty" placeholder="全部难度" clearable style="width: 140px" @change="load">
          <el-option label="简单" :value="1" />
          <el-option label="中等" :value="2" />
          <el-option label="困难" :value="3" />
        </el-select>
        <el-button type="primary" :icon="Refresh" @click="load">换一题</el-button>
        <div class="spacer"></div>
        <span class="counter">本次已练 {{ answeredCount }} 题 · 答对 {{ correctCount }} 题</span>
      </div>
    </el-card>

    <el-card v-loading="loading" shadow="never" class="question-card">
      <template v-if="question">
        <div class="q-head">
          <el-tag size="small" type="info">{{ question.categoryName }}</el-tag>
          <el-tag size="small" :type="difficultyType">{{ difficultyText }}</el-tag>
          <div class="spacer"></div>
          <el-button
            link
            :type="question.favorite ? 'warning' : 'info'"
            :icon="question.favorite ? StarFilled : Star"
            @click="toggleFavorite"
          >
            {{ question.favorite ? '已收藏' : '收藏' }}
          </el-button>
        </div>

        <div class="stem">{{ question.stem }}</div>

        <div class="options">
          <div
            v-for="opt in options"
            :key="opt.key"
            :class="['option', optionClass(opt.key)]"
            @click="pick(opt.key)"
          >
            <span class="key">{{ opt.key }}</span>
            <span class="text">{{ opt.text }}</span>
          </div>
        </div>

        <div v-if="result" class="result" :class="result.correct ? 'right' : 'wrong'">
          <div class="result-head">
            <el-icon><component :is="result.correct ? 'CircleCheck' : 'CircleClose'" /></el-icon>
            <strong>{{ result.correct ? '回答正确' : '回答错误' }}</strong>
            <span class="answer">正确答案：{{ result.answer }}</span>
          </div>
          <div class="analysis">{{ result.analysis }}</div>
        </div>

        <div class="actions">
          <el-button v-if="!result" type="primary" size="large" :disabled="!chosen" @click="submit">
            提交答案
          </el-button>
          <template v-else>
            <el-button type="primary" size="large" :icon="Refresh" @click="load">下一题</el-button>
            <el-button size="large" :icon="ChatDotRound" @click="askAi">让 AI 讲讲这道题</el-button>
          </template>
        </div>
      </template>

      <el-empty v-else-if="!loading" description="这个筛选条件下暂时没有题目，换个条件试试" />
    </el-card>
  </div>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ChatDotRound, Refresh, Star, StarFilled } from '@element-plus/icons-vue'
import { addFavorite, categories, randomQuestion, removeFavorite, submitAnswer } from '../api/quiz'

const router = useRouter()

const categoryList = ref([])
const categoryId = ref(null)
const difficulty = ref(null)
const question = ref(null)
const chosen = ref('')
const result = ref(null)
const loading = ref(false)
const startedAt = ref(0)
const answeredCount = ref(0)
const correctCount = ref(0)

const options = computed(() => {
  const q = question.value
  if (!q) return []
  return [
    { key: 'A', text: q.optionA },
    { key: 'B', text: q.optionB },
    { key: 'C', text: q.optionC },
    { key: 'D', text: q.optionD }
  ]
})

const difficultyText = computed(
  () => ({ 1: '简单', 2: '中等', 3: '困难' }[question.value?.difficulty] || '未标注')
)

const difficultyType = computed(
  () => ({ 1: 'success', 2: 'warning', 3: 'danger' }[question.value?.difficulty] || 'info')
)

const optionClass = (key) => {
  if (!result.value) {
    return chosen.value === key ? 'picked' : ''
  }
  if (key === result.value.answer) return 'correct'
  if (key === chosen.value && key !== result.value.answer) return 'incorrect'
  return 'dim'
}

const load = async () => {
  loading.value = true
  chosen.value = ''
  result.value = null
  try {
    question.value = await randomQuestion({
      categoryId: categoryId.value || undefined,
      difficulty: difficulty.value || undefined
    })
    startedAt.value = Date.now()
  } catch (e) {
    question.value = null
  } finally {
    loading.value = false
  }
}

const pick = (key) => {
  if (result.value) return
  chosen.value = key
}

const submit = async () => {
  result.value = await submitAnswer({
    questionId: question.value.id,
    chosen: chosen.value,
    costSeconds: Math.min(3600, Math.round((Date.now() - startedAt.value) / 1000))
  })
  answeredCount.value += 1
  if (result.value.correct) correctCount.value += 1
}

const toggleFavorite = async () => {
  const favorite = question.value.favorite
    ? await removeFavorite(question.value.id)
    : await addFavorite(question.value.id)
  question.value.favorite = favorite
  ElMessage.success(favorite ? '已收藏' : '已取消收藏')
}

const askAi = () => {
  router.push({ path: '/ai', query: { qid: question.value.id } })
}

onMounted(async () => {
  categoryList.value = await categories()
  load()
})
</script>

<style scoped>
.practice {
  max-width: 900px;
  margin: 0 auto;
}

.filter-card {
  margin-bottom: 16px;
}

.filters {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.spacer {
  flex: 1;
}

.counter {
  font-size: 12px;
  color: #9aa0a6;
}

.question-card {
  min-height: 320px;
}

.q-head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.stem {
  font-size: 16px;
  line-height: 1.7;
  margin: 16px 0 20px;
  color: #1a1b1c;
}

.options {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.option {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border: 1px solid #e4e3dd;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.15s;
  background: #fff;
}

.option:hover {
  border-color: #4f6b9a;
  background: #f7f9fc;
}

.option.picked {
  border-color: #4f6b9a;
  background: #eff3f9;
}

.option.correct {
  border-color: #35705a;
  background: #eef5f1;
}

.option.incorrect {
  border-color: #a14e50;
  background: #fbf0f0;
}

.option.dim {
  opacity: 0.6;
}

.key {
  width: 26px;
  height: 26px;
  border-radius: 50%;
  border: 1px solid #d8d7d1;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  color: #5f6670;
  flex-shrink: 0;
}

.option.picked .key,
.option.correct .key {
  border-color: #4f6b9a;
  color: #4f6b9a;
}

.text {
  font-size: 14px;
  line-height: 1.6;
}

.result {
  margin-top: 20px;
  padding: 16px;
  border-radius: 8px;
}

.result.right {
  background: #eef5f1;
  border: 1px solid #cfe3d9;
}

.result.wrong {
  background: #fbf0f0;
  border: 1px solid #ecd3d3;
}

.result-head {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 8px;
  font-size: 14px;
}

.result-head .answer {
  color: #5f6670;
  font-size: 13px;
}

.analysis {
  font-size: 13px;
  line-height: 1.8;
  color: #3f4550;
  white-space: pre-wrap;
}

.actions {
  margin-top: 22px;
  display: flex;
  gap: 10px;
}
</style>
