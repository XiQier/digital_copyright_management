<template>
  <div class="page-wrapper">
    <div class="mb-3">
      <el-button link type="primary" @click="$router.push('/reports')">
        <el-icon><ArrowLeft /></el-icon>
        返回举报列表
      </el-button>
    </div>

    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">举报详情 — {{ report?.reportNo }}</h1>
        <div class="flex gap-2">
          <el-tag
            v-if="report?.status === 'SUBMITTED'"
            type="warning"
          >待处理</el-tag>
          <el-tag
            v-else-if="report?.status === 'REVIEWING'"
            type="info"
          >处理中</el-tag>
          <el-tag v-else type="success">已裁决</el-tag>
          
          <el-tag v-if="report?.decision === 'ACCEPTED'" type="success" class="ml-2">举报成立</el-tag>
          <el-tag v-else-if="report?.decision === 'REJECTED'" type="danger" class="ml-2">举报不成立</el-tag>
        </div>
      </div>
    </div>

    <el-row :gutter="20">
      <el-col :xs="24" :lg="16">
        <div class="space-y-4">
          <!-- 举报信息 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">举报信息</div>
            </template>
            <el-descriptions :column="1" size="small" border>
              <el-descriptions-item label="被侵权作品">
                <span v-if="report?.workTitle">
                  {{ report.workTitle }}（ID：{{ report.targetWorkId }}）
                </span>
                <span v-else-if="report?.targetWorkId">
                  ID：{{ report.targetWorkId }}
                </span>
                <span v-else class="text-muted">-</span>
              </el-descriptions-item>
              <el-descriptions-item label="侵权作品ID">
                <span v-if="report?.infringingUrl">ID：{{ report.infringingUrl }}</span>
                <span v-else class="text-muted">-</span>
              </el-descriptions-item>
              <el-descriptions-item label="举报说明">{{ report?.description }}</el-descriptions-item>
              <el-descriptions-item label="提交时间">{{ report?.createdAt }}</el-descriptions-item>
            </el-descriptions>
          </el-card>

          <!-- 证据材料 -->
          <el-card shadow="never">
            <template #header>
              <div class="card-header">证据材料</div>
            </template>
            <div v-if="report?.evidenceFiles?.length" class="file-list">
              <div v-for="(f, i) in report.evidenceFiles" :key="i" class="file-item">
                <div class="file-meta">
                  <div class="file-name">
                    {{ f.type === 'SCREENSHOT' ? '截图证据' : '文件证据' }} {{ i + 1 }}
                  </div>
                  <div class="file-hash monospace">Hash: {{ f.fileHash }}</div>
                  <div class="file-url monospace">{{ f.fileUrl }}</div>
                </div>
                <div class="file-actions">
                  <el-image
                    v-if="f.type === 'SCREENSHOT'"
                    :src="f.fileUrl"
                    :preview-src-list="[f.fileUrl]"
                    fit="cover"
                    class="thumb"
                  />
                  <el-button
                    link
                    type="primary"
                    size="small"
                    @click="handleOpenEvidence(f.fileUrl)"
                  >
                    查看
                    <el-icon class="ml-1"><TopRight /></el-icon>
                  </el-button>
                </div>
              </div>
            </div>
            <div v-else class="text-muted">暂无上传的证据材料</div>
          </el-card>

          <!-- 裁决结果 -->
          <el-card
            v-if="report?.decision"
            shadow="never"
            :class="['decision-card', report.decision === 'ACCEPTED' ? 'upheld' : 'rejected']"
          >
            <template #header>
              <div class="card-header flex items-center gap-2">
                <el-icon v-if="report.decision === 'ACCEPTED'" color="var(--el-color-success)">
                  <CircleCheck />
                </el-icon>
                <el-icon v-else color="var(--el-color-info)">
                  <CircleClose />
                </el-icon>
                裁决结果
              </div>
            </template>
            <el-descriptions :column="1" size="small">
              <el-descriptions-item label="裁决结论">
                <el-tag :type="report.decision === 'ACCEPTED' ? 'success' : 'info'">
                  {{ report.decision === 'ACCEPTED' ? '举报成立' : '举报不成立' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="裁决原因">{{ report.decisionReason }}</el-descriptions-item>
              <el-descriptions-item label="裁决时间">{{ report.decidedAt }}</el-descriptions-item>
            </el-descriptions>
          </el-card>

          <!-- 处罚执行情况 -->
          <el-card v-if="report?.punishments?.length" shadow="never">
            <template #header>
              <div class="card-header">处罚执行情况</div>
            </template>
            <el-table :data="report.punishments" size="small" border>
              <el-table-column prop="detail" label="处罚内容" />
              <el-table-column prop="status" label="状态" width="100" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.status === 'DONE'" type="success" size="small">已执行</el-tag>
                  <el-tag v-else type="info" size="small">{{ row.status }}</el-tag>
                </template>
              </el-table-column>
            </el-table>
          </el-card>
        </div>
      </el-col>

      <!-- 侧边栏 -->
      <el-col :xs="24" :lg="8">
        <div class="space-y-4">
          <el-card shadow="never">
            <template #header>
              <div class="card-header">操作</div>
            </template>
            <div class="side-actions">
              <el-button 
                v-if="report?.evidencePackId" 
                type="primary" 
                class="w-full mb-2" 
                @click="$router.push(`/evidence-packs/${report.evidencePackId}`)"
              >
                查看证据包
              </el-button>
              <el-button 
                v-else 
                type="primary" 
                plain 
                class="w-full mb-2" 
                :loading="generatingPack"
                @click="handleGenerateEvidencePack"
              >
                {{ generatingPack ? '生成中...' : '生成证据包' }}
              </el-button>
              <el-button 
                class="w-full no-margin" 
                @click="goToAppeal"
              >
                提交申诉
              </el-button>
            </div>
          </el-card>

          <el-card shadow="never">
            <template #header>
              <div class="card-header">工单摘要</div>
            </template>
            <div class="summary-item">
              <span class="label">工单号</span>
              <span class="value">{{ report?.reportNo }}</span>
            </div>
            <div class="summary-item">
              <span class="label">证据数量</span>
              <span class="value">{{ report?.evidenceFiles?.length }} 份</span>
            </div>
            <div class="summary-item">
              <span class="label">当前状态</span>
              <template v-if="report">
                <el-tag
                  v-if="report.status === 'SUBMITTED'"
                  type="warning"
                  size="small"
                >待处理</el-tag>
                <el-tag
                  v-else-if="report.status === 'REVIEWING'"
                  type="info"
                  size="small"
                >处理中</el-tag>
                <el-tag
                  v-else
                  type="success"
                  size="small"
                >已裁决</el-tag>
              </template>
            </div>
          </el-card>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ArrowLeft, TopRight, CircleCheck, CircleClose } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { reportApi, evidenceApi } from '@/api'
import type { Report } from '@/api/types'
import { generateSignature } from '@/utils/signature'

const route = useRoute()
const router = useRouter()
const report = ref<Report | null>(null)
const loading = ref(false)
const generatingPack = ref(false)

onMounted(async () => {
  await loadReport()
})

const loadReport = async () => {
  loading.value = true
  try {
    // 直接使用字符串ID，避免长整型精度丢失
    report.value = await reportApi.getReportById(route.params.id as string)
  } catch (err: any) {
    ElMessage.error(err.message || '加载举报详情失败')
  } finally {
    loading.value = false
  }
}

const handleGenerateEvidencePack = async () => {
  if (!report.value?.id) {
    ElMessage.error('举报ID不存在，无法生成证据包')
    return
  }

  try {
    generatingPack.value = true
    const relatedIdStr = String(report.value.id)

    // 为 { relatedType, relatedId } 生成签名
    const sig = await generateSignature({
      relatedType: 'REPORT',
      relatedId: relatedIdStr
    })

    if (!sig) {
      ElMessage.error('未找到有效证书或私钥，无法生成证据包')
      return
    }

    const ep = await evidenceApi.generatePackage(
      {
        relatedType: 'REPORT',
        relatedId: relatedIdStr
      },
      {
        certFp: sig.certFp,
        signPayloadHash: sig.signPayloadHash,
        signature: sig.signature
      }
    )

    ElMessage.success('证据包生成成功')
    // 生成成功后直接跳转到证据包详情
    if (ep && ep.id != null) {
      router.push(`/evidence-packs/${ep.id}`)
    }
  } catch (err: any) {
    ElMessage.error(err?.message || '生成证据包失败')
  } finally {
    generatingPack.value = false
  }
}

const handleOpenEvidence = (url?: string) => {
  if (!url) return
  window.open(url, '_blank')
}

const goToAppeal = () => {
  if (report.value?.id) {
    router.push({
      path: '/appeals/new',
      query: { reportId: String(report.value.id) }
    })
  } else {
    router.push('/appeals/new')
  }
}
</script>

<style scoped>
.page-wrapper {
  padding: 16px 0;
}

.page-header {
  margin-bottom: 16px;
}

.page-title {
  font-size: 24px;
  font-weight: 600;
  color: var(--el-text-color-primary);
  margin: 0;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.mb-3 {
  margin-bottom: 12px;
}

.mb-4 {
  margin-bottom: 16px;
}

.card-header {
  font-weight: 600;
  font-size: 14px;
}

.file-list {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.file-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  border: 1px solid var(--el-border-color-lighter);
  border-radius: 8px;
  background: var(--el-fill-color-extra-light);
}

.file-meta {
  min-width: 0;
}

.file-name {
  font-size: 13px;
  color: var(--el-text-color-primary);
}

.file-hash {
  font-size: 11px;
  color: var(--el-text-color-secondary);
}

.file-url {
  font-size: 11px;
  color: var(--el-text-color-secondary);
  word-break: break-all;
  margin-top: 2px;
}

.file-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.thumb {
  width: 40px;
  height: 40px;
  border-radius: 6px;
  object-fit: cover;
}

.monospace {
  font-family: ui-monospace, SFMono-Regular, Menlo, Monaco, Consolas, "Liberation Mono", "Courier New", monospace;
}

.decision-card.upheld {
  background-color: var(--el-color-success-light-9);
  border-color: var(--el-color-success-light-8);
}

.decision-card.rejected {
  background-color: var(--el-color-info-light-9);
  border-color: var(--el-color-info-light-8);
}

.summary-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  font-size: 13px;
}

.summary-item:last-child {
  margin-bottom: 0;
}

.summary-item .label {
  color: var(--el-text-color-secondary);
}

.summary-item .value {
  color: var(--el-text-color-primary);
  font-weight: 500;
}

.w-full {
  width: 100%;
}

.no-margin {
  margin-left: 0 !important;
}

.space-y-4 > * + * {
  margin-top: 16px;
}

.ml-1 { margin-left: 4px; }
.ml-2 { margin-left: 8px; }
</style>
