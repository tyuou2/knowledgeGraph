<!-- vfronter/src/views/smartQuery.vue -->
<template>
  <div class="chat-page">
    <img src="../../public/Robot3.png" alt="小机器人" class="robot-float">
    <header class="chat-header">
      <div class="header-inner">
        <h1 class="title">智能问答</h1>
        <p class="subtitle">输入你的问题，石油小助手 将实时给出答案</p>
      </div>
    </header>

    <main class="chat-main">
      <div class="chat-container">
        <div class="conversation-scroll" ref="scrollRef">
          <section class="conversation">
            <template v-for="m in messages" :key="m.id">
              <div v-if="m.role === 'ai'" class="bubble ai">
                <div class="bubble-header">
                  <span class="badge">石油小助手</span>
                  <div class="tools">
                    <button
                        class="tool"
                        :disabled="!m.content && !(streaming && currentAiId === m.id)"
                        @click="copyText(m.content)"
                        title="复制回答"
                    >⧉</button>
                    <button class="tool" :disabled="!messages.length" @click="clear" title="清空">✕</button>
                  </div>
                </div>
                <div v-if="streaming && currentAiId === m.id && !m.content" class="skeleton">
                  <span class="dot"></span><span class="dot"></span><span class="dot"></span>
                </div>
                <div v-else class="bubble-content md-content" v-html="renderMarkdown(m.content)"></div>
              </div>

              <div v-else class="bubble user">
                <div class="bubble-content md-content" v-html="renderMarkdown(m.content)"></div>
              </div>
            </template>
          </section>
        </div>

        <footer class="composer-wrap">
          <div class="composer">
            <!-- 左侧：深度思考切换 -->
            <div class="left-tools">
              <label class="toggle pretty" :class="{ active: deepThink }"
                     :title="deepThink ? '开启深度思考（GraphRAG）' : '关闭深度思考（QueryBot）'">
                <span class="switch">
                  <input type="checkbox" v-model="deepThink" />
                  <span class="track"></span>
                  <span class="knob"></span>
                </span>
                <span class="text">深度思考</span>
              </label>
            </div>

            <!-- 文本输入 -->
            <textarea
                ref="inputRef"
                v-model="query"
                class="composer-input"
                :placeholder="placeholder"
                rows="1"
                @input="autoResize"
                @keydown.enter.exact.prevent="start"
                @keydown.ctrl.enter.prevent="start"
                @keydown.shift.enter.stop
                :style="{
                height: inputHeight + 'px',
                maxHeight: maxInputHeight + 'px',
                overflowY: inputScrollable ? 'auto' : 'hidden',
                fontFamily: uiFontStack
              }"
            />

            <!-- 右侧操作 -->
            <div class="composer-actions">
              <button class="btn ghost" :disabled="!streaming" @click="stop" title="停止生成">■</button>
              <button class="btn primary" :disabled="streaming || !query.trim()" @click="start" title="发送（Enter）">➤</button>
            </div>
          </div>
          <div class="hint">
            <span>Enter 发送，Shift\+Enter 换行，Ctrl\+Enter 发送</span>
          </div>
        </footer>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, nextTick, onBeforeUnmount, computed } from 'vue';
import { chatStream } from '../api/ai';
import MarkdownIt from 'markdown-it';
import DOMPurify from 'dompurify';

type Role = 'user' | 'ai';
interface Msg { id: number; role: Role; content: string; }

const query = ref('');
const streaming = ref(false);
const deepThink = ref(false); // 开关：开->GraphRAG，关->QueryBot
const selectedBot = computed(() => deepThink.value ? 'GraphRAG' : 'QueryBot');

const inputRef = ref<HTMLTextAreaElement | null>(null);
const scrollRef = ref<HTMLDivElement | null>(null);

const placeholder = '请输入你的问题...';
const messages = ref<Msg[]>([]);
let currentAiId: number | null = null;
let idSeed = 0;
let canceler: { cancel: () => void } | null = null;

const uiFontStack =
    `'Inter', 'Segoe UI', Roboto, 'Helvetica Neue', Arial, 'PingFang SC', 'Hiragino Sans GB', 'Noto Sans SC', 'Microsoft YaHei', 'WenQuanYi Micro Hei', sans-serif`;

const md = new MarkdownIt({ breaks: true, linkify: true, html: false });
md.renderer.rules.paragraph_open = () => '<span>';
md.renderer.rules.paragraph_close = () => '</span>';

function normalizeMd(text: string) {
  return (text || '')
      .replace(/\r\n?/g, '\n')
      .replace(/[ \t]+\n/g, '\n')
      .replace(/\n{3,}/g, '\n\n')
      .trim();
}
function renderMarkdown(text: string) {
  const html = md.render(normalizeMd(text));
  return DOMPurify.sanitize(html);
}
function scrollToBottom() {
  requestAnimationFrame(() => {
    const el = scrollRef.value;
    if (el) el.scrollTop = el.scrollHeight;
  });
}

function start() {
  const q = normalizeUserInput(query.value);
  if (streaming.value || !q) return;

  messages.value.push({ id: ++idSeed, role: 'user', content: q });
  query.value = '';
  nextTick(() => { autoResize(); });

  streaming.value = true;
  const aiId = ++idSeed;
  currentAiId = aiId;
  messages.value.push({ id: aiId, role: 'ai', content: '' });
  nextTick(scrollToBottom);

  canceler = chatStream(q, selectedBot.value, {
    onToken: (text) => {
      const idx = messages.value.findIndex(m => m.id === aiId);
      if (idx !== -1) {
        messages.value[idx] = { ...messages.value[idx], content: messages.value[idx].content + text };
      }
      scrollToBottom();
    },
    onMessageEnd: () => {
      streaming.value = false;
      currentAiId = null;
      scrollToBottom();
      nextTick(() => { inputRef.value?.focus(); });
    },
    onError: () => {
      streaming.value = false;
      currentAiId = null;
      nextTick(() => { inputRef.value?.focus(); });
    },
    onComplete: () => {
      streaming.value = false;
      currentAiId = null;
      scrollToBottom();
      nextTick(() => { inputRef.value?.focus(); });
    }
  });
}

function stop() {
  if (canceler) { canceler.cancel(); canceler = null; }
  streaming.value = false;
  currentAiId = null;
  nextTick(() => { inputRef.value?.focus(); });
}

function clear() {
  messages.value = [];
  streaming.value = false;
  currentAiId = null;
  nextTick(() => { inputRef.value?.focus(); autoResize(); });
}

async function copyText(text: string) {
  if (!text) return;
  try { await navigator.clipboard.writeText(text); } catch { /* ignore */ }
}

const inputHeight = ref(0);
const maxInputHeight = ref(0);
const inputScrollable = ref(false);

function computeMaxHeight() {
  maxInputHeight.value = Math.max(120, Math.floor(window.innerHeight / 3));
}
function autoResize() {
  const el = inputRef.value;
  if (!el) return;
  computeMaxHeight();
  el.style.height = 'auto';
  const nextH = Math.min(el.scrollHeight, maxInputHeight.value);
  inputHeight.value = nextH;
  inputScrollable.value = el.scrollHeight > maxInputHeight.value;
}
function initTextarea() {
  computeMaxHeight();
  nextTick(() => {
    const el = inputRef.value;
    if (!el) return;
    el.style.height = 'auto';
    inputHeight.value = Math.min(el.scrollHeight || 0, maxInputHeight.value) || 40;
    inputScrollable.value = el.scrollHeight > maxInputHeight.value;
  });
}
function normalizeUserInput(text: string) {
  return (text || '')
      .replace(/\r\n?/g, '\n')
      .replace(/[ \t]+\n/g, '\n')
      .replace(/\n{2,}/g, '\n')
      .replace(/^\n+|\n+$/g, '')
      .trim();
}
function onResize() {
  computeMaxHeight();
  autoResize();
}

onMounted(() => {
  initTextarea();
  inputRef.value?.focus();
  window.addEventListener('resize', onResize);
});
onBeforeUnmount(() => {
  window.removeEventListener('resize', onResize);
});
</script>

<style scoped>
/* 全局字体与抗锯齿 */
.chat-page {
  height: 100%;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background: linear-gradient(180deg, #f8fbff 0%, #ffffff 100%);
  font-family: 'Inter', 'Segoe UI', Roboto, 'Helvetica Neue', Arial, 'PingFang SC', 'Hiragino Sans GB', 'Noto Sans SC', 'Microsoft YaHei', 'WenQuanYi Micro Hei', sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-rendering: optimizeLegibility;
}

/* 标题区域：全宽左对齐 */
.chat-header {
  border-bottom: 1px solid #e5edff;
  background: linear-gradient(180deg, #f4f8ff 0%, #ffffff 100%);
}
.header-inner {
  width: 100%;
  margin: 0;
  padding: 12px 12px;
}
.title { margin: 0 0 2px; color: #1e40af; font-size: 20px; font-weight: 700; }
.subtitle { margin: 0; color: #475569; font-size: 12px; }

/* 主体区域左对齐，容器占满宽度 */
.chat-main {
  flex: 1;
  display: flex;
  justify-content: flex-start;
  overflow: hidden;
  padding: 8px 8px 10px;
}
.chat-container {
  width: 100%;
  max-width: none;
  margin: 0;
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
}

/* 唯一滚动容器（美化滚动条） */
.conversation-scroll {
  flex: 1;
  min-height: 0;
  overflow: auto;
  padding: 6px 2px 8px 2px;
  overscroll-behavior: contain;
  scroll-behavior: smooth;
  /* Firefox */
  scrollbar-width: thin;
  scrollbar-color: #9db5ff #eef3ff;
}
/* WebKit */
.conversation-scroll::-webkit-scrollbar { width: 10px; height: 10px; }
.conversation-scroll::-webkit-scrollbar-track {
  background: linear-gradient(180deg, #eef3ff, #f8fbff);
  border-radius: 8px;
}
.conversation-scroll::-webkit-scrollbar-thumb {
  background: linear-gradient(180deg, #9db5ff, #5b82ff);
  border-radius: 8px;
  border: 2px solid #eef3ff;
}
.conversation-scroll::-webkit-scrollbar-thumb:hover {
  background: linear-gradient(180deg, #88a6ff, #3d69ff);
}

/* AI 与用户气泡 */
.conversation {
  display: flex;
  flex-direction: column;
  gap: 12px;
}
.bubble {
  border: 1px solid #e6ebf5;
  border-radius: 14px;
  background: #ffffff;
  box-shadow: 0 6px 18px rgba(30, 64, 175, 0.06);
  width: fit-content;
  max-width: 100%;
}
.bubble.ai {
  background: linear-gradient(180deg, #ffffff 0%, #f7fbff 100%);
  border-color: #dbeafe;
  align-self: flex-start;
  width: 75%;
  padding: 12px 14px;
  max-width: 75%;
}
.bubble.user {
  background: #ffffff;
  border-color: #e6ebf5;
  align-self: flex-end;
  max-width: 50%;
  padding: 12px 5px;
  width: fit-content;
}

.bubble-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 6px;
}
.badge {
  display: inline-block;
  padding: 2px 8px;
  font-size: 12px;
  font-weight: 700;
  color: #ffffff;
  background: #2563eb;
  border-radius: 999px;
  box-shadow: 0 2px 8px rgba(37, 99, 235, .25);
}
.tools { display: flex; gap: 4px; }
.tool {
  border: 1px solid #e5edff;
  background: #fff;
  border-radius: 8px;
  height: 28px;
  padding: 0 8px;
  cursor: pointer;
  color: #1e3a8a;
}
.tool:disabled { opacity: .5; cursor: not-allowed; }
.tool:hover { background: #f6f9ff; }

/* Markdown 内容样式（代码块滚动条优化） */
.bubble-content { padding-right: 2px; }
.md-content {
  color: #0f172a;
  line-height: 1.5;
  white-space: normal;
  word-break: break-word;
}
.md-content > p { display: inline; margin: 0 !important; padding: 0 !important; line-height: 1.5; }
.md-content a { color: #2563eb; text-decoration: underline; }
.md-content p:last-child { margin-bottom: 0; }
.md-content code {
  background: #f3f6ff;
  border: 1px solid #e5edff;
  border-radius: 4px;
  padding: 0 4px;
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, monospace;
  font-size: 0.92em;
}
.md-content pre {
  background: #0b1220;
  color: #e8ecf7;
  padding: 10px 12px;
  border-radius: 8px;
  overflow: auto;
  border: 1px solid #1e2535;
  margin: 8px 0;
  /* Firefox */
  scrollbar-width: thin;
  scrollbar-color: #6ea8fe #0b1220;
}
/* WebKit（代码块滚动条） */
.md-content pre::-webkit-scrollbar { height: 10px; width: 10px; }
.md-content pre::-webkit-scrollbar-track { background: #0b1220; border-radius: 8px; }
.md-content pre::-webkit-scrollbar-thumb {
  background: linear-gradient(90deg, #6ea8fe, #356dff);
  border-radius: 8px;
  border: 2px solid #0b1220;
}

/* 输入区与操作 */
.composer-wrap {
  padding-top: 6px;
  background: linear-gradient(180deg, rgba(255,255,255,0), #ffffff 80%);
  border-top: 1px solid #e5edff;
}
.composer {
  background: #ffffff;
  border: 1.5px solid #dbeafe;
  border-radius: 14px;
  padding: 10px 10px 10px 12px;
  display: grid;
  grid-template-columns: auto 1fr auto; /* 左侧开关 + 输入 + 右侧按钮 */
  align-items: end;
  gap: 10px;
  box-shadow: 0 6px 18px rgba(30, 64, 175, 0.08);
}
.left-tools { display: flex; align-items: center; padding-bottom: 2px; }
.composer-input {
  width: 100%;
  border: none;
  outline: none;
  resize: none;
  overflow-y: hidden;
  font-size: 14px;
  color: #0f172a;
}
.composer-actions { display: flex; align-items: end; gap: 6px; }
.btn {
  height: 36px;
  padding: 0 12px;
  border-radius: 10px;
  border: 1px solid #dbeafe;
  background: #f5f8ff;
  color: #1e3a8a;
  font-weight: 700;
  cursor: pointer;
  transition: all .15s ease;
}
.btn.ghost:hover { background: #eef3ff; }
.btn:disabled { opacity: .6; cursor: not-allowed; }
.btn.primary { background: #2563eb; border-color: #2563eb; color: #ffffff; }
.btn.primary:hover { filter: brightness(1.05); }

.hint { text-align: right; color: #64748b; font-size: 12px; padding: 6px 2px 0 0; }

/* 深度思考开关（美化） */
.toggle.pretty {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #1e3a8a;
  font-size: 13px;
  user-select: none;
  cursor: pointer;
}
.toggle.pretty .switch {
  position: relative;
  width: 48px;
  height: 26px;
}
.toggle.pretty .switch input {
  position: absolute;
  inset: 0;
  width: 100%;
  height: 100%;
  margin: 0;
  opacity: 0;
  cursor: pointer;
  z-index: 2;
}
.toggle.pretty .track {
  position: absolute;
  inset: 0;
  background: linear-gradient(180deg, #eef3ff, #e6eeff);
  border: 1px solid #cfe0ff;
  border-radius: 999px;
  transition: all .2s ease;
  box-shadow: inset 0 1px 2px rgba(30, 64, 175, .15);
}
.toggle.pretty .knob {
  position: absolute;
  top: 2px;
  left: 2px;
  width: 22px;
  height: 22px;
  background: #ffffff;
  border-radius: 999px;
  box-shadow: 0 2px 6px rgba(30, 64, 175, .25);
  transition: transform .22s ease, box-shadow .22s ease;
}
.toggle.pretty input:checked ~ .track {
  background: linear-gradient(180deg, #5b82ff, #2f63ff);
  border-color: #2f63ff;
}
.toggle.pretty input:checked ~ .knob {
  transform: translateX(22px);
  box-shadow: 0 3px 10px rgba(47, 99, 255, .35);
}
.toggle.pretty .text {
  font-weight: 700;
  color: #1e3a8a;
}
.toggle.pretty.active .text { color: #2f63ff; }

.skeleton { display: inline-flex; gap: 6px; align-items: center; height: 22px; }
.dot { width: 6px; height: 6px; background: #2563eb; border-radius: 50%; animation: blink 1.1s infinite ease-in-out; }
.dot:nth-child(2) { animation-delay: .15s; }
.dot:nth-child(3) { animation-delay: .3s; }
@keyframes blink { 0%, 80%, 100% { opacity: .2; transform: translateY(0); } 40% { opacity: 1; transform: translateY(-2px); } }

@media (max-width: 720px) {
  .header-inner { padding: 10px 10px; }
}
.robot-float {
  position: fixed;
  right: 30px;
  bottom: 30px;
  width: 120px;
  z-index: 999;
}
</style>
