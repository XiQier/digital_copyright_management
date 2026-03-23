import request from './request'
import type { EvidenceRecord } from './types'

export const evidencesApi = {
  getByTxHash(txHash: string): Promise<EvidenceRecord | null> {
    return request.get(`/api/evidences/by-tx/${encodeURIComponent(txHash)}`)
  },
  getRecent(limit: number = 20): Promise<EvidenceRecord[]> {
    return request.get('/api/evidences/recent', { params: { limit } })
  }
}
