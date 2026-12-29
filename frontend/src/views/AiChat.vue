<template>
  <div class="chat-page">
    <el-card shadow="never" class="chat-card">
      <template #header>
        <div class="head">
          <div class="head-left">
            <span class="title">AI 面试助教</span>
            <el-tag v-if="mode === 'AI'" type="success" size="small">真实大模型</el-tag>
            <el-tag v-else type="warning" size="small">本地题库兜底</el-tag>
          </div>
          <span class="hint">回答仅供学习参考，重要结论请以官方文档为准</span>
        </div>
      </template>

      <div v-if="contextQuestion" class="context">
        <div class="context-head">
          <el-tag size="small" type="info">{{ contextQuestion.categoryName }}</el-tag>
          <span class="context-label">当前围绕这道题提问</span>
        </div>
        <div class="context-stem">{{ contextQuestion.stem }}</div>
        <div class="quick">
          <el-button
            v-for="q in quickQuestions"
            :key="q"
            size="small"
            round
            @click="send(q)"
          >
            {{ q }}
          </el-button>
        </div>
      </div>

      <div ref="scrollRef" v-loading="loadingHistory" class="messages">
        <el-empty v-if="!messages.length && !loadingHistory" description="问点什么吧，比如「HashMap 为什么线程不安全」" />
        <div v-for="(msg, index) in messages" :key="index" :class="['msg', msg.role === 'USER' ? 'me' : 'ai']">
          <div class="avatar">
            {{ msg.role === 'USER' ? '我' : 'AI' }}
          </div>
          <div class="bubble">{{ msg.content }}</div>
        </div>
        <div v-if="sending" class="msg ai">
          <div class="avatar">AI</div>
          <div class="bubble typing">正在思考…</div>
        </div>
      </div>

      <div class="input-area">
        <el-input
          v-model="draft"
          type="textarea"
          :rows="2"
          resize="none"
          :placeholder="contextQuestion ? '围绕这道题继续追问…' : '输入你的问题，Enter 发送，Shift+Enter 换行'"
          @keydown.enter.exact.prevent="send()"
        />
        <div class="send-row">
          <span class="counter">{{ draft.length }}/1000</span>
          <el-button type="primary" :loading="sending" :disabled="!draft.trim()" @click="send()">
            发送
          </el-button>
        </div>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { computed, nextTick, onMounted, ref } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { askAi, aiStatus, chatHistory } from '../api/ai'
import { questionDetail } from '../api/quiz'

const route = useRoute()

const messages = ref([])
const draft = ref('')
const sending = ref(false)
const loadingHistory = ref(false)
const mode = ref('FALLBACK')
const scrollRef = ref()
const contextQuestion = ref(null)

const questionId = computed(() => route.query.qid || null)

const quickQuestions = [
  '这道题的正确答案为什么是它？',
  '面试时这道题该怎么答？',
  '这道题背后的原理是什么？'
]

const scrollToBottom = async () => {
  await nextTick()
  if (scrollRef.value) {
    scrollRef.value.scrollTop = scrollRef.value.scrollHeight
  }
}

const send = async (preset) => {
  const text = (preset || draft.value).trim()
  if (!text || sending.value) return
  if (text.length > 1000) {
    ElMessage.warning('问题请控制在 1000 字以内')
    return
  }

  messages.value.push({ role: 'USER', content: text })
  draft.value = ''
  sending.value = true
  scrollToBottom()

  try {
    const data = await askAi({
      question: text,
      questionId: questionId.value ? Number(questionId.value) : null
    })
    mode.value = data.mode
    messages.value.push({ role: 'ASSISTANT', content: data.answer })
  } catch (e) {
    messages.value.push({
      role: 'ASSISTANT',
      content: '这次没能拿到回答，可以稍后再试一次。'
    })
  } finally {
    sending.value = false
    scrollToBottom()
  }
}

onMounted(async () => {
  loadingHistory.value = true
  try {
    const [status, history] = await Promise.all([aiStatus(), chatHistory(30)])
    mode.value = status
    messages.value = history.map((item) => ({ role: item.role, content: item.content }))
    if (questionId.value) {
      contextQuestion.value = await questionDetail(questionId.value)
    }
    scrollToBottom()
  } finally {
    loadingHistory.value = false
  }
})
</script>

<style scoped>
.chat-page {
  max-width: 900px;
  margin: 0 auto;
  height: calc(100vh - 140px);
}

.chat-card {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.chat-card :deep(.el-card__body) {
  display: flex;
  flex-direction: column;
  height: 100%;
  padding: 0;
}

.head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 6px;
}

.head-left {
  display: flex;
  align-items: center;
  gap: 8px;
}

.title {
  font-size: 16px;
  font-weight: 600;
}

.hint {
  font-size: 12px;
  color: #9aa0a6;
}

.context {
  padding: 12px 16px;
  background: #f7f9fc;
  border-bottom: 1px solid #ececea;
}

.context-head {
  display: flex;
  align-items: center;
  gap: 8px;
}

.context-label {
  font-size: 12px;
  color: #5f6670;
}

.context-stem {
  font-size: 13px;
  line-height: 1.6;
  margin: 8px 0;
  color: #1a1b1c;
}

.quick {
  display: flex;
  gap: 8px;
  flex-wrap: wrap;
}

.messages {
  flex: 1;
  overflow-y: auto;
  padding: 16px;
  display: flex;
  flex-direction: column;
  gap: 14px;
}

.msg {
  display: flex;
  gap: 10px;
  align-items: flex-start;
}

.msg.me {
  flex-direction: row-reverse;
}

.avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 12px;
  flex-shrink: 0;
  background: #eef1f6;
  color: #4f6b9a;
}

.msg.me .avatar {
  background: #4f6b9a;
  color: #fff;
}

.bubble {
  max-width: 72%;
  padding: 10px 14px;
  border-radius: 10px;
  font-size: 13px;
  line-height: 1.75;
  white-space: pre-wrap;
  background: #f7f7f5;
  color: #1a1b1c;
}

.msg.me .bubble {
  background: #4f6b9a;
  color: #fff;
}

.bubble.typing {
  color: #9aa0a6;
}

.input-area {
  border-top: 1px solid #ececea;
  padding: 12px 16px;
}

.send-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-top: 8px;
}

.counter {
  font-size: 12px;
  color: #9aa0a6;
}
</style>
