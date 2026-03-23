<script setup lang="ts">
import { ref, computed, onMounted } from 'vue';
import { useRoute, useRouter } from 'vue-router';
import {
  ShoppingCart, Flag, Copy, ExternalLink, CheckCircle, Music, Image as ImageIcon, FileText,
  ArrowLeft, Link as LinkIcon, Hash
} from 'lucide-vue-next';
import { useAuthStore } from '../../store/auth';
import { workApi, tradeApi, type Work } from '../../api';
import { ElMessage } from 'element-plus';

const route = useRoute();
const router = useRouter();
const auth = useAuthStore();

const workId = route.params.id as string;
const work = ref<Work | null>(null);
const loading = ref(false);
const added = ref(false);
const copied = ref<string | null>(null);

// 加载作品详情
const loadWork = async () => {
  loading.value = true;
  try {
    // 使用字符串ID，避免大整数精度丢失
    const workData = await workApi.getWorkById(workId);
    if (!workData) {
      ElMessage.error('作品不存在或已被删除');
      return;
    }
    // 统一处理字段映射
    work.value = {
      ...workData,
      id: workData.id || workData.workId,
      workId: workData.workId || workData.id,
      type: workData.type || workData.workType,
      workType: workData.workType || workData.type,
      price: workData.price || workData.priceAmount,
      priceAmount: workData.priceAmount || workData.price,
      evidenceId: workData.evidenceId,
      isOnChain: workData.isOnChain ?? !!workData.evidenceId,
      evidenceHashSha256: workData.evidenceHashSha256,
      evidenceHash: workData.evidenceHash || workData.evidenceHashSha256,
      txHash: workData.txHash,
      blockNumber: workData.blockNumber,
      explorerUrl: workData.explorerUrl,
      thumbnail: workData.thumbnail || workData.fileUrl
    } as Work;
  } catch (error: any) {
    console.error('加载作品详情失败:', error);
    const errorMsg = error.message || error.response?.data?.msg || '加载作品详情失败';
    ElMessage.error(errorMsg);
    work.value = null;
  } finally {
    loading.value = false;
  }
};

const handleAddToCart = async () => {
  if (!auth.isAuthenticated) {
    router.push('/login');
    return;
  }

  if (auth.user?.role !== 'BUYER') {
    ElMessage.warning('当前账号没有购买权限');
    return;
  }
  
  if (!work.value) return;
  
  try {
    await tradeApi.addToCart(work.value.workId!, 1);
    auth.setCartCount(auth.cartCount + 1);
    added.value = true;
    ElMessage.success('已加入购物车');
    setTimeout(() => (added.value = false), 2000);
  } catch (error: any) {
    ElMessage.error(error.message || '加入购物车失败');
  }
};

const handleCopy = (text: string, key: string) => {
  navigator.clipboard.writeText(text).then(() => {
    copied.value = key;
    ElMessage.success('已复制');
    setTimeout(() => (copied.value = null), 2000);
  }).catch(() => {
    ElMessage.error('复制失败');
  });
};

const canBuy = computed(() => work.value?.status === 'ONLINE');
const canPurchase = computed(() => canBuy.value && (!auth.isAuthenticated || auth.user?.role === 'BUYER'));

const goBack = () => {
  router.push('/works');
};

onMounted(() => {
  loadWork();
});
</script>

<template>
  <div v-if="loading" class="text-center py-20 text-slate-400">
    <p class="text-lg">加载中...</p>
  </div>

  <div v-else-if="!work" class="text-center py-20 text-slate-400">
    <p class="text-lg">作品不存在</p>
    <button @click="goBack" class="mt-4 text-indigo-600 hover:underline text-sm">返回市场</button>
  </div>

  <div v-else>
    <!-- Breadcrumb -->
    <div class="flex items-center gap-2 mb-6">
      <button @click="goBack" class="flex items-center gap-1 text-sm text-slate-500 hover:text-indigo-600 transition-colors">
        <ArrowLeft :size="16" />
        返回市场
      </button>
      <span class="text-slate-300">/</span>
      <span class="text-sm text-slate-700">{{ work.title }}</span>
    </div>

    <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
      <!-- Left: Preview -->
      <div class="lg:col-span-2 space-y-6">
        <!-- Main preview -->
        <div class="bg-white rounded-xl border border-slate-200 overflow-hidden">
          <div class="relative">
            <template v-if="work.workType === 'IMAGE'">
              <img 
                v-if="work.fileUrl" 
                :src="work.fileUrl" 
                :alt="work.title" 
                class="w-full h-80 object-cover"
                @error="(e: any) => {
                  console.error('Image load failed:', work?.fileUrl);
                  e.target.style.display = 'none';
                  // 显示占位符
                  const placeholder = e.target.nextElementSibling;
                  if (placeholder) placeholder.style.display = 'flex';
                }"
              />
              <div v-else class="h-80 bg-slate-100 flex items-center justify-center">
                <ImageIcon :size="60" class="text-slate-400" />
              </div>
              <div v-if="work.fileUrl" class="h-80 bg-slate-100 flex items-center justify-center hidden">
                <ImageIcon :size="60" class="text-slate-400" />
                <p class="text-slate-400 text-sm ml-2">图片加载失败</p>
              </div>
            </template>
            <template v-else-if="work.workType === 'AUDIO'">
              <div class="h-80 bg-gradient-to-br from-purple-900 to-indigo-900 flex flex-col items-center justify-center text-center px-4">
                <Music :size="60" class="text-white opacity-80 mb-4" />
                <p class="text-white opacity-60 text-sm">音频预览（30秒试听）</p>
                <div class="mt-4 bg-white/20 rounded-full px-6 py-2 text-white text-sm cursor-pointer hover:bg-white/30 transition-colors">
                  ▶ 播放试听
                </div>
              </div>
            </template>
            <template v-else-if="work.workType === 'TEXT'">
              <div class="h-80 bg-amber-50 p-6 overflow-hidden relative">
                <p class="text-slate-700 text-sm leading-relaxed">
                  这是文本作品的片段预览。作品描述：{{ work.description || '暂无描述' }}
                  <br /><br />
                  [此处为内容节选，购买授权后可获得完整内容...]
                </p>
                <div class="absolute bottom-0 left-0 right-0 h-16 bg-gradient-to-t from-amber-50"></div>
              </div>
            </template>

            <div class="absolute top-3 left-3 flex gap-2">
              <span class="bg-slate-900/70 text-white text-xs px-2.5 py-1 rounded-full font-medium">
                {{ work.workType === 'IMAGE' ? '图片' : work.workType === 'AUDIO' ? '音频' : '文本' }}
              </span>
              <span v-if="!canBuy" class="bg-red-100 text-red-600 text-xs px-2.5 py-1 rounded-full font-medium">
                {{ work.status === 'OFFLINE' ? '已下架' : work.status === 'PENDING_AUDIT' ? '审核中' : '草稿' }}
              </span>
            </div>

            <div v-if="work.isOnChain" class="absolute top-3 right-3 bg-indigo-600/90 backdrop-blur text-white text-xs px-3 py-1 rounded-full flex items-center gap-1 font-medium">
              <LinkIcon :size="12" />
              区块链已确权
            </div>
          </div>
        </div>

        <!-- Work info -->
        <div class="bg-white rounded-xl border border-slate-200 p-6">
          <h1 class="text-slate-900 text-2xl font-bold mb-2">{{ work.title }}</h1>
          <div class="flex items-center gap-3 mb-4">
            <span class="text-sm text-slate-500">发布于 {{ work.createdAt || '未知' }}</span>
          </div>
          <p class="text-slate-600 text-sm leading-relaxed">{{ work.description || '暂无描述' }}</p>
        </div>

        <!-- Blockchain info -->
        <div class="bg-white rounded-xl border border-slate-200 p-6">
          <h3 class="text-slate-800 font-bold mb-4 flex items-center gap-2">
            <Hash :size="18" class="text-indigo-500" />
            确权存证信息
          </h3>
          <div v-if="work.isOnChain && (work.evidenceHashSha256 || work.evidenceHash || work.txHash)" class="space-y-3">
            <!-- 文件哈希 -->
            <div v-if="work.fileHashSha256" class="flex items-start gap-3">
              <span class="text-xs text-slate-500 w-24 flex-shrink-0 pt-0.5">文件哈希</span>
              <div class="flex items-center gap-2 flex-1 min-w-0">
                <code class="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono truncate max-w-full block">{{ work.fileHashSha256 }}</code>
                <button @click="handleCopy(work.fileHashSha256, 'fileHash')" class="text-slate-400 hover:text-indigo-600 flex-shrink-0">
                  <CheckCircle v-if="copied === 'fileHash'" :size="14" class="text-green-500" />
                  <Copy v-else :size="14" />
                </button>
              </div>
            </div>
            <!-- 存证哈希 -->
            <div v-if="work.evidenceHashSha256 || work.evidenceHash" class="flex items-start gap-3">
              <span class="text-xs text-slate-500 w-24 flex-shrink-0 pt-0.5">存证哈希</span>
              <div class="flex items-center gap-2 flex-1 min-w-0">
                <code class="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono truncate max-w-full block">{{ work.evidenceHashSha256 || work.evidenceHash }}</code>
                <button @click="handleCopy(work.evidenceHashSha256 || work.evidenceHash || '', 'evidenceHash')" class="text-slate-400 hover:text-indigo-600 flex-shrink-0">
                  <CheckCircle v-if="copied === 'evidenceHash'" :size="14" class="text-green-500" />
                  <Copy v-else :size="14" />
                </button>
              </div>
            </div>
            <!-- 交易哈希 -->
            <div v-if="work.txHash" class="flex items-start gap-3">
              <span class="text-xs text-slate-500 w-24 flex-shrink-0 pt-0.5">交易哈希</span>
              <div class="flex items-center gap-2 flex-1 min-w-0">
                <code class="text-xs text-indigo-700 bg-indigo-50 px-2 py-1 rounded font-mono truncate max-w-full block">{{ work.txHash }}</code>
                <button @click="handleCopy(work.txHash, 'txHash')" class="text-slate-400 hover:text-indigo-600 flex-shrink-0">
                  <CheckCircle v-if="copied === 'txHash'" :size="14" class="text-green-500" />
                  <Copy v-else :size="14" />
                </button>
                <a
                  v-if="work.explorerUrl"
                  :href="work.explorerUrl"
                  target="_blank"
                  rel="noopener noreferrer"
                  class="text-indigo-600 hover:text-indigo-700 flex-shrink-0"
                  title="查看交易"
                >
                  <ExternalLink :size="14" />
                </a>
              </div>
            </div>
            <!-- 区块高度 -->
            <div v-if="work.blockNumber != null" class="flex items-start gap-3">
              <span class="text-xs text-slate-500 w-24 flex-shrink-0 pt-0.5">区块高度</span>
              <span class="text-xs text-slate-700 font-mono">{{ work.blockNumber }}</span>
            </div>
          </div>
          <div v-else class="text-xs text-slate-400 italic">该作品暂未上链确权</div>
        </div>
      </div>

      <!-- Right: Purchase panel -->
      <div class="space-y-4">
        <div class="bg-white rounded-xl border border-slate-200 p-6 sticky top-6">
          <div class="mb-4">
            <span class="text-3xl text-indigo-600 font-bold">¥{{ work.priceAmount || 0 }}</span>
            <span class="text-slate-400 text-sm ml-2">/ 次授权</span>
          </div>

          <div v-if="canPurchase" class="space-y-3">
            <button
              @click="handleAddToCart"
              class="w-full flex items-center justify-center gap-2 py-3 rounded-xl transition-all font-semibold"
              :class="added ? 'bg-green-500 text-white' : 'bg-indigo-600 hover:bg-indigo-700 text-white'"
            >
              <ShoppingCart :size="18" />
              {{ added ? '✓ 已加入购物车' : '加入购物车' }}
            </button>
            <button
              @click="async () => { await handleAddToCart(); router.push('/cart') }"
              class="w-full py-3 border border-indigo-600 text-indigo-600 hover:bg-indigo-50 rounded-xl transition-colors font-semibold"
            >
              立即购买
            </button>
          </div>
          <div v-else-if="!canBuy" class="text-center py-3 bg-slate-100 rounded-xl text-slate-500 text-sm font-medium">
            该作品当前不可购买
          </div>

          <div v-if="canBuy && !canPurchase" class="text-center py-3 bg-slate-100 rounded-xl text-slate-500 text-sm font-medium">
            仅买家可购买
          </div>

          <div class="mt-4 pt-4 border-t border-slate-100">
            <router-link
              :to="{ path: '/reports/new', query: { infrWorkId: String(work.workId || work.id) } }"
              class="w-full flex items-center justify-center gap-2 py-2 text-sm text-slate-500 hover:text-red-500 transition-colors"
            >
              <Flag :size="14" />
              举报侵权
            </router-link>
          </div>

          <!-- License brief -->
          <div class="mt-4 pt-4 border-t border-slate-100">
            <p class="text-xs text-slate-500 mb-2 font-semibold">授权说明</p>
            <ul class="text-xs text-slate-400 space-y-1">
              <li>• 仅限个人非商业使用</li>
              <li>• 购买后获得授权令牌</li>
              <li>• 区块链确权保障权益</li>
              <li>• 不得转让或二次分发</li>
            </ul>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
