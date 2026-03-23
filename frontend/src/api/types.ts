// 通用响应类型
export interface ApiResponse<T = any> {
  code: number
  msg: string
  data: T
}

// 分页响应
export interface PageResponse<T> {
  list: T[]
  records?: T[]
  total: number
  current?: number
  size?: number
}

// 用户相关
export interface User {
  userId?: number
  id?: number
  username: string
  realName?: string
  idNumber?: string
  role: 'BUYER' | 'CREATOR' | 'ADMIN'
  status: 'ACTIVE' | 'PENDING' | 'FROZEN' | 'REJECTED'
  creditScore?: number
  frozenUntil?: string | null
  email?: string
  certStatus?: 'ISSUED' | 'PENDING' | 'REVOKED'
  certFp?: string
  certExpiry?: string
  certIssuedAt?: string
  issuer?: string
  createdAt?: string
  updatedAt?: string
}

export interface LoginRequest {
  username: string
  password: string
}

export interface LoginResponse {
  token: string
  role: string
  userId: number
}

export interface RegisterRequest {
  username: string
  password: string
  realName: string
  idNumber?: string
  email?: string
  role?: 'BUYER' | 'CREATOR'
}

// 作品相关
export interface Work {
  id?: number | string // 统一ID字段（支持大整数，使用string避免精度丢失）
  workId?: number | string
  title: string
  description?: string
  workType?: 'IMAGE' | 'TEXT' | 'AUDIO' | string
  type?: 'IMAGE' | 'TEXT' | 'AUDIO' | string // 兼容字段
  fileUrl?: string
  fileHash?: string
  fileHashSha256?: string
  priceAmount?: number
  price?: number // 兼容字段
  currency?: string
  status?: 'DRAFT' | 'PENDING_AUDIT' | 'ONLINE' | 'OFFLINE' | 'REJECTED' | string
  auditStatus?: 'DRAFT' | 'PENDING' | 'APPROVED' | 'REJECTED' | string // 审核状态
  creatorId?: number | string
  createdAt?: string
  updatedAt?: string
  sales?: number // 销售量
  income?: number // 收入
  isOnChain?: boolean // 是否已上链
  evidenceId?: number | string // 证据ID
  evidenceHashSha256?: string // 存证哈希（已上链时）
  evidenceHash?: string // 存证哈希别名
  txHash?: string // 交易哈希（已上链时）
  blockNumber?: number | string // 区块高度（已上链时）
  explorerUrl?: string // 区块链浏览器链接（已上链时）
  thumbnail?: string // 缩略图
  author?: string
  creatorName?: string
  creator?: {
    realName?: string
    username?: string
  }
}

// 购物车
export interface CartItem {
  id?: number | string  // 购物车项ID（支持字符串避免精度损失）
  cartItemId?: number | string
  workId: number | string  // 作品ID（支持字符串避免精度损失）
  work?: Work
  quantity: number
  userId?: number | string
  createdAt?: string
  // 作品信息（后端直接返回，无需嵌套 work 对象）
  title?: string
  description?: string
  workType?: string
  type?: string  // workType 别名
  priceAmount?: number  // 价格（后端返回）
  price?: number  // priceAmount 别名，用于兼容
  fileUrl?: string
  thumbnail?: string
  author?: string
  creatorName?: string
}

// 订单
export interface Order {
  id?: number | string // 订单ID（后端可能返回 id 或 orderId）
  orderId?: number | string // 订单ID（兼容字段）
  orderNo: string
  status: 'CREATED' | 'PAID' | 'CANCELLED' | 'COMPLETED'
  totalAmount: number
  amount?: number // totalAmount 别名，用于兼容
  items?: OrderItem[]
  paymentProvider?: string
  paymentNo?: string
  paidAt?: string
  createdAt?: string
  // 扩展字段（后端 OrderVO 返回）
  workTitle?: string // 作品名称
  itemCount?: number // 订单项数量
  termsSigned?: boolean // 是否已签署授权条款
}

export interface OrderItem {
  orderItemId?: number | string
  id?: number | string
  orderId?: number | string
  workId: number | string
  work?: Work
  quantity?: number
  price: number
  // 后端 OrderItemVO 扩展字段
  workTitle?: string
  workType?: string
  fileUrl?: string
  thumbnail?: string
}

// 授权令牌（来自 license_token 表）
export interface LicenseToken {
  // 基础字段（后端实体字段）
  id: number | string            // 令牌ID（license_token.id）
  orderId: number | string       // 订单ID
  tokenJwt?: string              // 令牌JWT（不在前端展示）
  tokenHashSha256: string        // 令牌哈希（后端字段）
  issuedAt: string               // 签发时间
  expiresAt?: string | null      // 过期时间，null 表示永久
  status: string                 // ACTIVE / REVOKED 等

  // 扩展字段（后端未来可补充，前端模板已预留）
  workId?: number | string
  work?: Work
  scope?: string
  createdAt?: string             // 兼容字段：可映射为 issuedAt
  tokenHash?: string             // 兼容字段：可映射为 tokenHashSha256
  contractId?: number | string   // 对应合同ID
  workTitle?: string             // 作品名称
}

// 合同
export interface Contract {
  id?: number | string // 合同ID（后端返回 id，前端兼容 contractId）
  contractId?: number | string // 兼容字段，映射到 id
  contractNo: string
  orderId: number | string
  status: 'DRAFT' | 'SIGNED' | 'CANCELLED'
  buyerSigned: boolean
  creatorSigned: boolean
  buyerSignedAt?: string | null // 买方签署时间
  creatorSignedAt?: string | null // 卖方签署时间
  createdAt?: string
  updatedAt?: string
  signedAt?: string // 兼容字段：取 buyerSignedAt 或 creatorSignedAt
  pdfUrl?: string // PDF 文件地址
  fileHashSha256?: string // 文件哈希
  workTitle?: string // 作品名称（扩展字段）
  // 展示扩展字段：由后端根据 sys_user.real_name 等计算
  buyerName?: string
  creatorName?: string
  content?: string // 合同正文（多行文本），前端渲染和 PDF 生成以此为准
  // 链上存证扩展字段（来自 evidence_record，详情接口会填充）
  evidenceTxHash?: string
  evidenceHashSha256?: string
  evidenceExplorerUrl?: string
}

// 举报（与后端 ReportCase 对齐）
export interface Report {
  id?: number | string          // 举报ID（后端 Long，序列化为字符串）
  reportId?: number | string    // 兼容旧字段
  reportNo: string              // 工单号
  reporterId?: number | string  // 举报人ID
  targetWorkId?: number | string // 被举报作品ID
  targetWork?: Work             // 被举报作品
  infringingUrl: string         // 侵权链接
  description?: string          // 举报说明
  status: 'SUBMITTED' | 'REVIEWING' | 'DECIDED' // 举报状态
  decision?: 'ACCEPTED' | 'REJECTED'            // 裁决结果
  decisionReason?: string       // 裁决原因
  decidedAt?: string
  createdAt?: string
  updatedAt?: string
  // 展示扩展字段（后端详情接口/列表可填充）
  reporterName?: string
  workTitle?: string
  // 预留字段：后续可挂接证据包、证据文件等
  evidencePackId?: number | string
  evidenceFiles?: ReportEvidence[]
  punishments?: Punishment[]
}

export interface ReportEvidence {
  type: 'SCREENSHOT' | 'FILE'
  fileUrl: string
  fileHash: string
}

// 申诉
export interface Appeal {
  id?: number | string
  appealId?: number | string
  appealNo: string
  reportId?: number | string
  punishmentId?: number | string
  appellantId?: number | string
  reason: string
  status: 'PENDING' | 'UNDER_REVIEW' | 'APPROVED' | 'REJECTED' | string
  adminId?: number | string
  decision?: 'APPROVED' | 'REJECTED' | 'UPHELD' | string
  decisionReason?: string
  decidedAt?: string
  createdAt?: string
  evidences?: AppealEvidence[]
}

export interface AppealEvidence {
  type: 'FILE'
  fileUrl: string
  fileHash: string
}

// 证据包
export interface EvidencePackage {
  // 后端字段：id（Long，可能被序列化为字符串）
  id?: number | string
  // 兼容旧字段命名
  packageId?: number | string
  packageNo: string
  relatedType: 'REPORT' | 'APPEAL'
  // relatedId 可能是长整型，前端用 string 避免精度问题
  relatedId: number | string
  status: 'GENERATING' | 'READY' | 'FAILED'
  pdfUrl?: string
  // 后端字段名为 pdfHashSha256，这里同时兼容旧字段 pdfHash
  pdfHash?: string
  pdfHashSha256?: string
  caSignStatus?: 'PENDING' | 'DONE' | 'FAILED'
  tsaStatus?: 'PENDING' | 'DONE' | 'FAILED'
  tsaTime?: string
  createdAt?: string
  readyAt?: string
  updatedAt?: string
  // 链上存证扩展字段（后端详情接口会填充）
  evidenceTxHash?: string
  evidenceHashSha256?: string
  evidenceExplorerUrl?: string
  evidenceBlockNumber?: number | string
}

// 存证记录
export interface EvidenceRecord {
  id?: number | string
  evidenceId?: number | string
  bizType: 'WORK' | 'CONTRACT' | 'EVIDENCE_PACKAGE' | string
  bizId: number | string
  fileHash?: string
  evidenceHash?: string
  fileHashSha256?: string
  evidenceHashSha256?: string
  txHash?: string
  blockNumber?: number
  explorerUrl?: string
  status: 'PENDING' | 'SUCCESS' | 'FAILED' | string
  createdAt?: string
  ts?: string
  signerUserId?: number | string
  chainId?: string
  from?: string
  to?: string
}

// 惩罚记录
export interface Punishment {
  id: number | string
  bizType: 'REPORT' | 'WORK' | string
  bizId: number | string
  targetUserId: number | string
  targetName?: string
  targetType?: 'USER' | 'WORK'
  actionType: 'TAKEDOWN' | 'DEDUCT_SCORE' | 'FREEZE' | 'WARN' | string
  type?: 'TAKEDOWN' | 'DEDUCT_CREDIT' | 'FREEZE_ACCOUNT' | 'WARN'
  actionDetailJson: string
  detail?: string
  ruleCode?: string
  status: 'PENDING' | 'DONE' | 'REVOKED' | 'REVOKED_P'
  executedAt?: string
  createdAt?: string
  updatedAt?: string
}

// 信用分变化记录
export interface CreditChange {
  user: string
  before: number
  after: number
  change: number
  reason: string
  time: string
}
