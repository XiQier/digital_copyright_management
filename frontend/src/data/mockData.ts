export type WorkType = 'IMAGE' | 'AUDIO' | 'TEXT'
export type WorkStatus = 'ONLINE' | 'OFFLINE' | 'PENDING_AUDIT'
export type AuditStatus = 'APPROVED' | 'PENDING'

export type Work = {
  id: string
  title: string
  author: string
  authorId: string
  type: WorkType
  description: string
  price: number
  status: WorkStatus
  auditStatus: AuditStatus
  thumbnail: string
  fileHash: string
  evidenceHash: string | null
  txHash: string | null
  blockNumber: number | null
  explorerUrl: string | null
  isOnChain: boolean
  sales: number
  createdAt: string
}

export type OrderStatus = 'CREATED' | 'PAID' | 'CANCELLED'

export type LicenseTerms = {
  version: string
  scope: 'SELF'
  text: string
}

export type Order = {
  id: string
  orderNo: string
  workId: string
  workTitle: string
  buyerId: string
  amount: number
  status: OrderStatus
  termsSigned: boolean
  payAt: string | null
  createdAt: string
  licenseId: string | null
  contractId: string | null
  licenseTerms: LicenseTerms
}

export type LicenseStatus = 'ACTIVE'
export type License = {
  id: string
  workId: string
  workTitle: string
  orderId: string
  buyerId: string
  scope: 'SELF'
  validFrom: string
  validTo: string
  tokenHash: string
  status: LicenseStatus
  createdAt: string
}

export type ContractStatus = 'SIGNED' | 'DRAFT'
export type Contract = {
  id: string
  contractNo: string
  orderId: string
  workTitle: string
  buyerId: string
  creatorId: string
  status: ContractStatus
  buyerSigned: boolean
  creatorSigned: boolean
  contractHash: string
  txHash: string | null
  evidenceHash: string | null
  signedAt: string | null
  createdAt: string
  content: string
}

export type EvidenceFile = { name: string; hash: string; url: string }
export type PunishmentItem = { type: string; detail: string; status: string }

export type ReportStatus = 'PENDING' | 'DECIDED'
export type ReportDecision = 'UPHELD' | 'REJECTED' | null

export type Report = {
  id: string
  reportNo: string
  reporterId: string
  reporterName: string
  workId: string
  workTitle: string
  infrUrl: string
  description: string
  evidenceFiles: EvidenceFile[]
  status: ReportStatus
  decision: ReportDecision
  decisionReason: string | null
  punishments: PunishmentItem[]
  evidencePackId: string | null
  createdAt: string
  decidedAt: string | null
}

export type AppealStatus = 'PENDING' | 'DECIDED'
export type AppealDecision = 'REJECTED' | 'UPHELD' | null

export type Appeal = {
  id: string
  appealNo: string
  appealerId: string
  appealerName: string
  reportId: string
  reason: string
  evidenceFiles: EvidenceFile[]
  status: AppealStatus
  decision: AppealDecision
  decisionReason: string | null
  rollbackItems: unknown[]
  createdAt: string
  decidedAt: string | null
}

export type EvidencePackStatus = 'GENERATING' | 'READY' | 'FAILED'
export type EvidencePack = {
  id: string
  reportId: string
  relatedType: string
  status: EvidencePackStatus
  pdfHash: string
  caSignStatus: 'SIGNED' | 'PENDING'
  tsaStatus: 'STAMPED' | 'PENDING'
  tsaTime: string | null
  txHash: string | null
  blockNumber: number | null
  explorerUrl: string | null
  createdAt: string
  readyAt: string | null
}

export type AdminUserRole = 'BUYER' | 'CREATOR'
export type AdminUserStatus = 'ACTIVE' | 'FROZEN' | 'PENDING'
export type AdminCertStatus = 'ISSUED' | 'REVOKED' | 'PENDING'

export type AdminUser = {
  id: string
  username: string
  realName: string
  idNumber: string
  role: AdminUserRole
  status: AdminUserStatus
  certStatus: AdminCertStatus
  certFp: string | null
  certExpiry: string | null
  creditScore: number | null
  createdAt: string
}

export type SensitiveWordLevel = 'HIGH' | 'MEDIUM' | 'LOW'
export type SensitiveWord = {
  id: string
  word: string
  category: string
  level: SensitiveWordLevel
  enabled: boolean
  createdAt: string
}

export type ViolationRule = {
  id: string
  code: string
  name: string
  description: string
  enabled: boolean
  punishmentJson: unknown
  createdAt: string
}

export type PunishmentStatus = 'DONE' | 'REVOKED'
export type Punishment = {
  id: string
  targetId: string
  targetName: string
  targetType: 'USER' | 'WORK'
  type: string
  detail: string
  status: PunishmentStatus | string
  reportId: string
  ruleCode: string
  createdAt: string
  executedAt: string
}

export type CreatorWork = {
  id: string
  title: string
  type: WorkType
  price: number
  status: string
  auditStatus: string
  isOnChain: boolean
  sales: number
  income: number
  thumbnail: string
  createdAt: string
}

export type AuditLog = {
  id: string
  workId: string
  action: string
  reason: string
  auditorId: string
  auditorName: string
  createdAt: string
}

export const works: Work[] = [
  {
    id: 'w001',
    title: '星河抽象数字艺术 No.1',
    author: '李四',
    authorId: 'u002',
    type: 'IMAGE',
    description: '以星河为灵感创作的抽象数字艺术作品，使用AI辅助绘制，独家版权。',
    price: 299,
    status: 'ONLINE',
    auditStatus: 'APPROVED',
    thumbnail: 'https://images.unsplash.com/photo-1670339059586-828ce3377f4f?w=400&q=80',
    fileHash: '0xabc123def456...7890',
    evidenceHash: '0xe9f8a7b6c5d4e3f2a1b0',
    txHash: '0x1234567890abcdef1234567890abcdef12345678',
    blockNumber: 19234567,
    explorerUrl: 'https://etherscan.io/tx/0x1234567890abcdef',
    isOnChain: true,
    sales: 42,
    createdAt: '2025-10-12',
  },
  {
    id: 'w002',
    title: '自然山景摄影集',
    author: '李四',
    authorId: 'u002',
    type: 'IMAGE',
    description: '收录20张精选自然风光摄影，已获版权认证，可用于商业用途。',
    price: 499,
    status: 'ONLINE',
    auditStatus: 'APPROVED',
    thumbnail: 'https://images.unsplash.com/photo-1762107909209-a1f9645099f7?w=400&q=80',
    fileHash: '0xbcd234ef5678...8901',
    evidenceHash: '0xd8e7f6a5b4c3d2e1f0a9',
    txHash: '0x2345678901bcdef02345678901bcdef023456789',
    blockNumber: 19234890,
    explorerUrl: 'https://etherscan.io/tx/0x2345678901bcdef0',
    isOnChain: true,
    sales: 28,
    createdAt: '2025-11-05',
  },
  {
    id: 'w003',
    title: '音乐专辑《静谧之夜》',
    author: '王创作',
    authorId: 'u004',
    type: 'AUDIO',
    description: '由独立音乐人创作的纯音乐专辑，共8首曲目，适合冥想和放松。',
    price: 188,
    status: 'ONLINE',
    auditStatus: 'APPROVED',
    thumbnail: 'https://images.unsplash.com/photo-1770320606607-3a8d90ef7651?w=400&q=80',
    fileHash: '0xcde345fg6789...9012',
    evidenceHash: null,
    txHash: null,
    blockNumber: null,
    explorerUrl: null,
    isOnChain: false,
    sales: 67,
    createdAt: '2025-11-20',
  },
  {
    id: 'w004',
    title: '短篇小说集《城市的声音》',
    author: '赵文章',
    authorId: 'u005',
    type: 'TEXT',
    description: '收录10篇都市题材短篇小说，文风细腻，已完成确权上链。',
    price: 99,
    status: 'ONLINE',
    auditStatus: 'APPROVED',
    thumbnail: 'https://images.unsplash.com/photo-1764514606604-a8069af03125?w=400&q=80',
    fileHash: '0xdef456gh7890...0123',
    evidenceHash: '0xc7d6e5f4a3b2c1d0e9f8',
    txHash: '0x3456789012cdef123456789012cdef0234567890',
    blockNumber: 19235001,
    explorerUrl: 'https://etherscan.io/tx/0x3456789012cdef12',
    isOnChain: true,
    sales: 155,
    createdAt: '2025-09-08',
  },
  {
    id: 'w005',
    title: '人工智能插画系列',
    author: '李四',
    authorId: 'u002',
    type: 'IMAGE',
    description: '以未来科技为主题的数字插画系列，共12幅，适合科技公司宣传使用。',
    price: 599,
    status: 'OFFLINE',
    auditStatus: 'APPROVED',
    thumbnail: 'https://images.unsplash.com/photo-1664792417230-7dd9485abdf0?w=400&q=80',
    fileHash: '0xefg567hi8901...1234',
    evidenceHash: null,
    txHash: null,
    blockNumber: null,
    explorerUrl: null,
    isOnChain: false,
    sales: 0,
    createdAt: '2025-12-01',
  },
  {
    id: 'w006',
    title: '城市人文摄影作品',
    author: '孙摄影',
    authorId: 'u006',
    type: 'IMAGE',
    description: '记录城市生活细节的纪实摄影作品集，30张高清原图。',
    price: 350,
    status: 'PENDING_AUDIT',
    auditStatus: 'PENDING',
    thumbnail: 'https://images.unsplash.com/photo-1613506543439-e31c1e58852b?w=400&q=80',
    fileHash: '0xfgh678ij9012...2345',
    evidenceHash: null,
    txHash: null,
    blockNumber: null,
    explorerUrl: null,
    isOnChain: false,
    sales: 0,
    createdAt: '2026-02-18',
  },
]

export const orders: Order[] = [
  {
    id: 'ord001',
    orderNo: 'ORD-2026-0001',
    workId: 'w001',
    workTitle: '星河抽象数字艺术 No.1',
    buyerId: 'u001',
    amount: 299,
    status: 'PAID',
    termsSigned: true,
    payAt: '2026-01-15 14:30:22',
    createdAt: '2026-01-15 14:25:00',
    licenseId: 'lic001',
    contractId: 'con001',
    licenseTerms: {
      version: 'v1.2',
      scope: 'SELF',
      text: '本授权仅限被授权方个人非商业使用，不得转让、分发或用于商业目的。授权期限自签署之日起两年内有效。',
    },
  },
  {
    id: 'ord002',
    orderNo: 'ORD-2026-0002',
    workId: 'w004',
    workTitle: '短篇小说集《城市的声音》',
    buyerId: 'u001',
    amount: 99,
    status: 'CREATED',
    termsSigned: false,
    payAt: null,
    createdAt: '2026-02-10 09:15:00',
    licenseId: null,
    contractId: null,
    licenseTerms: {
      version: 'v1.1',
      scope: 'SELF',
      text: '本授权仅限被授权方个人非商业使用，不得转让、分发或用于商业目的。授权期限自签署之日起一年内有效。',
    },
  },
  {
    id: 'ord003',
    orderNo: 'ORD-2025-0189',
    workId: 'w002',
    workTitle: '自然山景摄影集',
    buyerId: 'u001',
    amount: 499,
    status: 'CANCELLED',
    termsSigned: false,
    payAt: null,
    createdAt: '2025-12-20 16:40:00',
    licenseId: null,
    contractId: null,
    licenseTerms: {
      version: 'v1.2',
      scope: 'SELF',
      text: '本授权仅限被授权方个人非商业使用，不得转让、分发或用于商业目的。授权期限自签署之日起两年内有效。',
    },
  },
]

export const licenses: License[] = [
  {
    id: 'lic001',
    workId: 'w001',
    workTitle: '星河抽象数字艺术 No.1',
    orderId: 'ord001',
    buyerId: 'u001',
    scope: 'SELF',
    validFrom: '2026-01-15',
    validTo: '2028-01-15',
    tokenHash: '0xToken_a1b2c3d4e5f678901234567890abcdef',
    status: 'ACTIVE',
    createdAt: '2026-01-15 14:35:00',
  },
]

export const contracts: Contract[] = [
  {
    id: 'con001',
    contractNo: 'CON-2026-0001',
    orderId: 'ord001',
    workTitle: '星河抽象数字艺术 No.1',
    buyerId: 'u001',
    creatorId: 'u002',
    status: 'SIGNED',
    buyerSigned: true,
    creatorSigned: true,
    contractHash: '0xContractHash_abc123def456',
    txHash: '0x4567890123def234567890123def1234567890ab',
    evidenceHash: '0xb6c5d4e3f2a1b0c9d8e7',
    signedAt: '2026-01-15 15:00:00',
    createdAt: '2026-01-15 14:35:00',
    content: '本合同由平台自动生成，依据授权令牌（Token）条款，明确双方权利义务...',
  },
]

export const reports: Report[] = [
  {
    id: 'rep001',
    reportNo: 'RPT-2026-0001',
    reporterId: 'u001',
    reporterName: '张三',
    workId: 'w003',
    workTitle: '音乐专辑《静谧之夜》',
    infrUrl: 'https://piracy-site.example.com/music/12345',
    description: '在第三方平台发现与此音乐专辑完全相同的内容被未授权分发。',
    evidenceFiles: [
      { name: 'screenshot1.png', hash: '0xEvHash_img1_abc123', url: '#' },
      { name: 'screenshot2.png', hash: '0xEvHash_img2_def456', url: '#' },
    ],
    status: 'DECIDED',
    decision: 'UPHELD',
    decisionReason: '经核实，侵权行为属实，已对相关方执行处罚。',
    punishments: [
      { type: 'DEDUCT_CREDIT', detail: '扣除信用分30分', status: 'DONE' },
      { type: 'TAKEDOWN', detail: '下架相关侵权内容', status: 'DONE' },
    ],
    evidencePackId: 'ep001',
    createdAt: '2026-01-20 10:00:00',
    decidedAt: '2026-01-25 15:30:00',
  },
  {
    id: 'rep002',
    reportNo: 'RPT-2026-0008',
    reporterId: 'u001',
    reporterName: '张三',
    workId: 'w004',
    workTitle: '短篇小说集《城市的声音》',
    infrUrl: 'https://another-piracy.example.com/book/99',
    description: '发现该小说集内容被他人抄袭并以自己名义发布。',
    evidenceFiles: [{ name: 'compare.pdf', hash: '0xEvHash_pdf1_ghi789', url: '#' }],
    status: 'PENDING',
    decision: null,
    decisionReason: null,
    punishments: [],
    evidencePackId: null,
    createdAt: '2026-02-15 14:20:00',
    decidedAt: null,
  },
]

export const appeals: Appeal[] = [
  {
    id: 'app001',
    appealNo: 'APL-2026-0001',
    appealerId: 'u007',
    appealerName: '周申诉人',
    reportId: 'rep001',
    reason: '我认为对我的处罚不公平，该内容系我独立创作，与举报方无关。',
    evidenceFiles: [{ name: 'original_draft.pdf', hash: '0xAppEvHash_abc', url: '#' }],
    status: 'DECIDED',
    decision: 'REJECTED',
    decisionReason: '经复核，原处罚决定有据可查，维持原决定。',
    rollbackItems: [],
    createdAt: '2026-01-28 09:00:00',
    decidedAt: '2026-02-03 11:00:00',
  },
]

export const evidencePacks: EvidencePack[] = [
  {
    id: 'ep001',
    reportId: 'rep001',
    relatedType: '举报工单',
    status: 'READY',
    pdfHash: '0xPdfHash_evidence_pack_abc123def456',
    caSignStatus: 'SIGNED',
    tsaStatus: 'STAMPED',
    tsaTime: '2026-01-26 08:00:00',
    txHash: '0x5678901234ef345678901234ef23456789012bcd',
    blockNumber: 19290123,
    explorerUrl: 'https://etherscan.io/tx/0x5678901234ef3456',
    createdAt: '2026-01-25 16:00:00',
    readyAt: '2026-01-26 08:30:00',
  },
]

export const adminUsers: AdminUser[] = [
  {
    id: 'u001',
    username: 'zhang_buyer',
    realName: '张三',
    idNumber: '110101***1234',
    role: 'BUYER',
    status: 'ACTIVE',
    certStatus: 'ISSUED',
    certFp: 'A1:B2:C3:D4:E5:F6:78:9A',
    certExpiry: '2026-12-31',
    creditScore: 100,
    createdAt: '2024-01-15',
  },
  {
    id: 'u002',
    username: 'li_creator',
    realName: '李四',
    idNumber: '310115***5678',
    role: 'CREATOR',
    status: 'ACTIVE',
    certStatus: 'ISSUED',
    certFp: 'B2:C3:D4:E5:F6:A1:89:BC',
    certExpiry: '2026-11-30',
    creditScore: 95,
    createdAt: '2024-02-20',
  },
  {
    id: 'u007',
    username: 'zhou_user',
    realName: '周申诉人',
    idNumber: '440305***9012',
    role: 'BUYER',
    status: 'FROZEN',
    certStatus: 'REVOKED',
    certFp: 'D4:E5:F6:A1:B2:C3:AB:CD',
    certExpiry: '2026-08-15',
    creditScore: 62,
    createdAt: '2024-05-10',
  },
  {
    id: 'u008',
    username: 'new_user_pending',
    realName: '陈新用户',
    idNumber: '320102***3456',
    role: 'CREATOR',
    status: 'PENDING',
    certStatus: 'PENDING',
    certFp: null,
    certExpiry: null,
    creditScore: null,
    createdAt: '2026-02-20',
  },
]

export const sensitiveWords: SensitiveWord[] = [
  { id: 'sw001', word: '黄色内容', category: '违法内容', level: 'HIGH', enabled: true, createdAt: '2024-01-01' },
  { id: 'sw002', word: '赌博', category: '违法内容', level: 'HIGH', enabled: true, createdAt: '2024-01-01' },
  { id: 'sw003', word: '盗版', category: '版权违规', level: 'MEDIUM', enabled: true, createdAt: '2024-03-15' },
  { id: 'sw004', word: '免费下载', category: '版权违规', level: 'LOW', enabled: true, createdAt: '2024-03-15' },
  { id: 'sw005', word: '侵权', category: '版权违规', level: 'MEDIUM', enabled: false, createdAt: '2024-06-01' },
  { id: 'sw006', word: '暴力', category: '不良内容', level: 'HIGH', enabled: true, createdAt: '2024-09-10' },
]

export const violationRules: ViolationRule[] = [
  {
    id: 'vr001',
    code: 'RULE_COPYRIGHT_INFRINGEMENT',
    name: '版权侵权',
    description: '未经授权使用他人版权作品',
    enabled: true,
    punishmentJson: {
      actions: [
        { type: 'DEDUCT_CREDIT', amount: 30 },
        { type: 'TAKEDOWN', immediate: true },
      ],
    },
    createdAt: '2024-01-01',
  },
  {
    id: 'vr002',
    code: 'RULE_ILLEGAL_CONTENT',
    name: '违法内容',
    description: '上传违反法律法规的内容',
    enabled: true,
    punishmentJson: {
      actions: [
        { type: 'DEDUCT_CREDIT', amount: 50 },
        { type: 'FREEZE_ACCOUNT', days: 30 },
        { type: 'TAKEDOWN', immediate: true },
      ],
    },
    createdAt: '2024-01-01',
  },
  {
    id: 'vr003',
    code: 'RULE_SPAM',
    name: '垃圾内容',
    description: '批量上传低质量或重复内容',
    enabled: false,
    punishmentJson: {
      actions: [
        { type: 'DEDUCT_CREDIT', amount: 10 },
        { type: 'WARN', message: '请勿上传垃圾内容' },
      ],
    },
    createdAt: '2024-06-15',
  },
]

export const punishments: Punishment[] = [
  {
    id: 'pun001',
    targetId: 'u007',
    targetName: '周申诉人',
    targetType: 'USER',
    type: 'DEDUCT_CREDIT',
    detail: '扣除信用分30分（版权侵权）',
    status: 'DONE',
    reportId: 'rep001',
    ruleCode: 'RULE_COPYRIGHT_INFRINGEMENT',
    createdAt: '2026-01-25 15:30:00',
    executedAt: '2026-01-25 15:32:00',
  },
  {
    id: 'pun002',
    targetId: 'w003',
    targetName: '音乐专辑《静谧之夜》',
    targetType: 'WORK',
    type: 'TAKEDOWN',
    detail: '下架侵权作品',
    status: 'DONE',
    reportId: 'rep001',
    ruleCode: 'RULE_COPYRIGHT_INFRINGEMENT',
    createdAt: '2026-01-25 15:30:00',
    executedAt: '2026-01-25 15:33:00',
  },
]

export const creatorWorks: CreatorWork[] = [
  {
    id: 'w001',
    title: '星河抽象数字艺术 No.1',
    type: 'IMAGE',
    price: 299,
    status: 'ONLINE',
    auditStatus: 'APPROVED',
    isOnChain: true,
    sales: 42,
    income: 12558,
    thumbnail: 'https://images.unsplash.com/photo-1670339059586-828ce3377f4f?w=200&q=80',
    createdAt: '2025-10-12',
  },
  {
    id: 'w002',
    title: '自然山景摄影集',
    type: 'IMAGE',
    price: 499,
    status: 'ONLINE',
    auditStatus: 'APPROVED',
    isOnChain: true,
    sales: 28,
    income: 13972,
    thumbnail: 'https://images.unsplash.com/photo-1762107909209-a1f9645099f7?w=200&q=80',
    createdAt: '2025-11-05',
  },
  {
    id: 'w005',
    title: '人工智能插画系列',
    type: 'IMAGE',
    price: 599,
    status: 'OFFLINE',
    auditStatus: 'APPROVED',
    isOnChain: false,
    sales: 0,
    income: 0,
    thumbnail: 'https://images.unsplash.com/photo-1664792417230-7dd9485abdf0?w=200&q=80',
    createdAt: '2025-12-01',
  },
  {
    id: 'w009',
    title: '现代抽象装置艺术',
    type: 'IMAGE',
    price: 450,
    status: 'DRAFT',
    auditStatus: 'PENDING',
    isOnChain: false,
    sales: 0,
    income: 0,
    thumbnail: 'https://images.unsplash.com/photo-1613506543439-e31c1e58852b?w=200&q=80',
    createdAt: '2026-02-10',
  },
]

export const auditLogs: AuditLog[] = [
  {
    id: 'al001',
    workId: 'w001',
    action: 'APPROVE',
    reason: '内容合规，版权信息完整',
    auditorId: 'u003',
    auditorName: '王管理',
    createdAt: '2025-10-13 10:00:00',
  },
]
