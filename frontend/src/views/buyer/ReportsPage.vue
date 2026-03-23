<template>
  <div class="page-wrapper">
    <div class="page-header mb-4">
      <div class="header-top">
        <h1 class="page-title">举报维权</h1>
        <el-button type="primary" @click="$router.push('/reports/new')">新建举报</el-button>
      </div>
      <p class="page-subtitle">我提交的侵权举报工单</p>
    </div>

    <el-empty v-if="reports.length === 0" description="暂无举报记录" />

    <el-card v-else shadow="never">
      <el-table :data="reports" size="small" border @row-click="goDetail">
        <el-table-column prop="reportNo" label="工单号" width="140" />
        <el-table-column label="被侵权作品" min-width="200">
          <template #default="scope">
            <!-- 优先显示作品标题，其次显示作品ID，最后显示占位符 -->
            <span v-if="scope.row.workTitle">
              {{ scope.row.workTitle }}
            </span>
            <span v-else-if="scope.row.targetWorkId">
              ID：{{ scope.row.targetWorkId }}
            </span>
            <span v-else class="text-muted">-</span>
          </template>
        </el-table-column>
        <el-table-column label="侵权作品ID" min-width="180">
          <template #default="scope">
            <span class="text-muted" v-if="!scope.row.infringingUrl">-</span>
            <span v-else>作品ID：{{ scope.row.infringingUrl }}</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="150">
          <template #default="scope">
            <el-tag
              :type="
                scope.row.status === 'SUBMITTED'
                  ? 'warning'
                  : scope.row.status === 'REVIEWING'
                  ? 'info'
                  : 'success'
              "
              size="small"
            >
              {{
                scope.row.status === 'SUBMITTED'
                  ? '待处理'
                  : scope.row.status === 'REVIEWING'
                  ? '处理中'
                  : '已裁决'
              }}
            </el-tag>
            <el-tag
              v-if="scope.row.decision"
              :type="scope.row.decision === 'ACCEPTED' ? 'success' : 'danger'"
              size="small"
              class="ml-2"
            >
              {{ scope.row.decision === 'ACCEPTED' ? '举报成立' : '举报不成立' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createdAt" label="提交时间" width="170" />
        <el-table-column label="证据包" width="120" align="center">
          <template #default="scope">
            <el-button
              link
              type="primary"
              size="small"
              :loading="generatingForReportId === String(scope.row.id)"
              @click.stop="handleViewOrGeneratePack(scope.row)"
            >
              {{ reportPackMap[String(scope.row.id)] ? '查看证据包' : '生成证据包' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { reportApi, evidenceApi } from '@/api'
import type { EvidencePackage, Report } from '@/api/types'
import { generateSignature } from '@/utils/signature'

const router = useRouter()
const reports = ref<Report[]>([])
const loading = ref(false)
const reportPackMap = ref<Record<string, string>>({})
const generatingForReportId = ref<string | null>(null)

onMounted(async () => {
  await Promise.all([loadReports(), loadReportEvidencePacks()])
})

const loadReports = async () => {
  loading.value = true
  try {
    // 后端直接返回 List<ReportCase>，不再是分页结构
    const response = await reportApi.getMyReports()
    reports.value = Array.isArray(response) ? response : (response as any).records || (response as any).list || []
  } catch (err: any) {
    ElMessage.error(err.message || '加载举报列表失败')
  } finally {
    loading.value = false
  }
}

const loadReportEvidencePacks = async () => {
  try {
    const response = await evidenceApi.getMyPackages({ page: 1, pageSize: 200 })
    const packs: EvidencePackage[] = Array.isArray(response) ? response : (response as any).records || (response as any).list || []

    const map: Record<string, string> = {}
    for (const p of packs) {
      if (!p) continue
      if (p.relatedType !== 'REPORT') continue
      const relatedId = p.relatedId != null ? String(p.relatedId) : ''
      const packId = p.id != null ? String(p.id) : (p.packageId != null ? String(p.packageId) : '')
      if (relatedId && packId) {
        map[relatedId] = packId
      }
    }
    reportPackMap.value = map
  } catch (err) {
    // 不阻断举报列表渲染
    reportPackMap.value = {}
  }
}

const handleViewOrGeneratePack = async (row: Report) => {
  const reportId = row?.id != null ? String(row.id) : ''
  if (!reportId) {
    ElMessage.error('举报ID不存在')
    return
  }

  const existingPackId = reportPackMap.value[reportId]
  if (existingPackId) {
    router.push(`/evidence-packs/${existingPackId}`)
    return
  }

  try {
    generatingForReportId.value = reportId
    const payload = { relatedType: 'REPORT' as const, relatedId: reportId }
    const sig = await generateSignature(payload)
    if (!sig) {
      ElMessage.error('未找到有效证书或私钥，无法生成证据包')
      return
    }

    const ep = await evidenceApi.generatePackage(
      payload,
      { certFp: sig.certFp, signPayloadHash: sig.signPayloadHash, signature: sig.signature }
    )

    const newPackId = (ep as any)?.id ?? (ep as any)?.packageId
    if (newPackId != null) {
      reportPackMap.value = { ...reportPackMap.value, [reportId]: String(newPackId) }
      ElMessage.success('证据包生成成功')
      router.push(`/evidence-packs/${newPackId}`)
    } else {
      ElMessage.success('证据包已发起生成')
      await loadReportEvidencePacks()
    }
  } catch (err: any) {
    ElMessage.error(err?.message || '生成证据包失败')
  } finally {
    generatingForReportId.value = null
  }
}

const goDetail = (row: Report) => {
  router.push(`/reports/${row.id}`)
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
  margin: 0 0 4px 0;
}

.page-subtitle {
  font-size: 14px;
  color: var(--el-text-color-secondary);
  margin: 0;
}

.header-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.mb-4 {
  margin-bottom: 16px;
}

.ml-2 {
  margin-left: 8px;
}

.text-muted {
  color: var(--el-text-color-secondary);
}

.el-card {
  border-radius: 12px;
}
</style>
