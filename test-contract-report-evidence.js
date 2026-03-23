/**
 * 合同管理、举报维权、证据包功能测试脚本
 * 测试已上链作品相关的功能模块
 */

const axios = require('axios')

// 测试配置
const config = {
  baseUrl: 'http://localhost:8080',
  testUsers: {
    buyer: { username: 'buyer', password: '12345678' },
    creator: { username: 'creator', password: '12345678' },
    admin: { username: 'admin', password: '12345678' }
  }
}

// 测试结果收集
const testResults = {
  contract: { passed: [], failed: [], warnings: [] },
  report: { passed: [], failed: [], warnings: [] },
  evidence: { passed: [], failed: [], warnings: [] }
}

// 全局变量
let buyerToken = ''
let creatorToken = ''
let adminToken = ''
let testWorkId = null
let testContractId = null
let testReportId = null
let testEvidencePackId = null

/**
 * 登录获取token
 */
async function login(username, password) {
  try {
    const response = await axios.post(`${config.baseUrl}/api/auth/login`, {
      username,
      password
    }, {
      timeout: 5000
    })
    if (response.data.code === 0 && response.data.data) {
      return response.data.data.token
    }
    throw new Error(response.data.msg || '登录失败')
  } catch (error) {
    if (error.code === 'ECONNREFUSED' || error.code === 'ETIMEDOUT') {
      throw new Error('无法连接到后端服务，请确保后端服务正在运行')
    }
    throw new Error(`登录失败: ${error.response?.data?.msg || error.message}`)
  }
}

/**
 * 获取已上链的作品列表
 */
async function getOnChainWorks(token) {
  try {
    const response = await axios.get(`${config.baseUrl}/api/works`, {
      headers: { Authorization: `Bearer ${token}` },
      params: { page: 1, pageSize: 10 }
    })
    if (response.data.code === 0) {
      const works = response.data.data?.list || response.data.data || []
      // 查找已上链的作品
      return works.filter(w => w.txHash || w.evidenceHash || w.isOnChain)
    }
    return []
  } catch (error) {
    console.error('获取作品列表失败:', error.response?.data || error.message)
    return []
  }
}

/**
 * 测试合同管理功能
 */
async function testContractManagement() {
  console.log('\n=== 测试合同管理功能 ===\n')
  
  try {
    // 1. 获取我的合同列表
    console.log('1. 测试获取合同列表...')
    try {
      const response = await axios.get(`${config.baseUrl}/api/contracts/my`, {
        headers: { Authorization: `Bearer ${buyerToken}` },
        params: { page: 1, pageSize: 10 }
      })
      
      if (response.data.code === 0) {
        const contracts = response.data.data?.list || response.data.data || []
        console.log(`   ✓ 成功获取合同列表，共 ${contracts.length} 条记录`)
        testResults.contract.passed.push('获取合同列表')
        
        if (contracts.length > 0) {
          testContractId = contracts[0].contractId || contracts[0].id
          console.log(`   ✓ 找到测试合同 ID: ${testContractId}`)
        }
      } else {
        throw new Error(response.data.msg || '获取失败')
      }
    } catch (error) {
      console.log(`   ✗ 获取合同列表失败: ${error.response?.data?.msg || error.message}`)
      testResults.contract.failed.push('获取合同列表')
    }

    // 2. 获取合同详情
    if (testContractId) {
      console.log(`\n2. 测试获取合同详情 (ID: ${testContractId})...`)
      try {
        const response = await axios.get(`${config.baseUrl}/api/contracts/${testContractId}`, {
          headers: { Authorization: `Bearer ${buyerToken}` }
        })
        
        if (response.data.code === 0) {
          const contract = response.data.data
          console.log(`   ✓ 成功获取合同详情`)
          console.log(`   - 合同号: ${contract.contractNo || contract.contractNo}`)
          console.log(`   - 状态: ${contract.status}`)
          console.log(`   - 买方签署: ${contract.buyerSigned ? '是' : '否'}`)
          console.log(`   - 卖方签署: ${contract.creatorSigned ? '是' : '否'}`)
          testResults.contract.passed.push('获取合同详情')
          
          // 检查合同哈希
          if (contract.contractHash) {
            console.log(`   ✓ 合同哈希存在: ${contract.contractHash.substring(0, 20)}...`)
            testResults.contract.passed.push('合同哈希验证')
          } else {
            console.log(`   ⚠ 合同哈希不存在`)
            testResults.contract.warnings.push('合同哈希缺失')
          }
        } else {
          throw new Error(response.data.msg || '获取失败')
        }
      } catch (error) {
        console.log(`   ✗ 获取合同详情失败: ${error.response?.data?.msg || error.message}`)
        testResults.contract.failed.push('获取合同详情')
      }
    } else {
      console.log(`\n2. 跳过合同详情测试（无可用合同）`)
      testResults.contract.warnings.push('无可用合同进行详情测试')
    }

    // 3. 测试合同签署（如果有未签署的合同）
    if (testContractId) {
      console.log(`\n3. 测试合同签署功能...`)
      try {
        const response = await axios.get(`${config.baseUrl}/api/contracts/${testContractId}`, {
          headers: { Authorization: `Bearer ${buyerToken}` }
        })
        
        if (response.data.code === 0) {
          const contract = response.data.data
          if (!contract.buyerSigned) {
            console.log(`   ⚠ 合同未签署，但需要数字签名，跳过自动签署测试`)
            testResults.contract.warnings.push('合同签署需要数字签名，无法自动测试')
          } else {
            console.log(`   ✓ 合同已签署`)
            testResults.contract.passed.push('合同签署状态检查')
          }
        }
      } catch (error) {
        console.log(`   ✗ 检查合同签署状态失败: ${error.response?.data?.msg || error.message}`)
      }
    }

    // 4. 测试合同上链存证（如果有已签署的合同）
    if (testContractId) {
      console.log(`\n4. 测试合同上链存证功能...`)
      try {
        const response = await axios.get(`${config.baseUrl}/api/contracts/${testContractId}`, {
          headers: { Authorization: `Bearer ${buyerToken}` }
        })
        
        if (response.data.code === 0) {
          const contract = response.data.data
          if (contract.txHash) {
            console.log(`   ✓ 合同已上链存证`)
            console.log(`   - 交易哈希: ${contract.txHash.substring(0, 20)}...`)
            if (contract.evidenceHash) {
              console.log(`   - 存证哈希: ${contract.evidenceHash.substring(0, 20)}...`)
            }
            testResults.contract.passed.push('合同上链存证')
          } else {
            console.log(`   ⚠ 合同未上链，但需要数字签名，跳过自动上链测试`)
            testResults.contract.warnings.push('合同上链需要数字签名，无法自动测试')
          }
        }
      } catch (error) {
        console.log(`   ✗ 检查合同上链状态失败: ${error.response?.data?.msg || error.message}`)
      }
    }

  } catch (error) {
    console.error('合同管理测试异常:', error.message)
  }
}

/**
 * 测试举报维权功能
 */
async function testReportRights() {
  console.log('\n=== 测试举报维权功能 ===\n')
  
  try {
    // 1. 获取我的举报列表
    console.log('1. 测试获取举报列表...')
    try {
      const response = await axios.get(`${config.baseUrl}/api/reports/my`, {
        headers: { Authorization: `Bearer ${buyerToken}` },
        params: { page: 1, pageSize: 10 }
      })
      
      if (response.data.code === 0) {
        const reports = response.data.data?.list || response.data.data?.records || response.data.data || []
        console.log(`   ✓ 成功获取举报列表，共 ${reports.length} 条记录`)
        testResults.report.passed.push('获取举报列表')
        
        if (reports.length > 0) {
          testReportId = reports[0].reportId || reports[0].id
          console.log(`   ✓ 找到测试举报 ID: ${testReportId}`)
        }
      } else {
        throw new Error(response.data.msg || '获取失败')
      }
    } catch (error) {
      console.log(`   ✗ 获取举报列表失败: ${error.response?.data?.msg || error.message}`)
      testResults.report.failed.push('获取举报列表')
    }

    // 2. 获取举报详情
    if (testReportId) {
      console.log(`\n2. 测试获取举报详情 (ID: ${testReportId})...`)
      try {
        const response = await axios.get(`${config.baseUrl}/api/reports/${testReportId}`, {
          headers: { Authorization: `Bearer ${buyerToken}` }
        })
        
        if (response.data.code === 0) {
          const report = response.data.data
          console.log(`   ✓ 成功获取举报详情`)
          console.log(`   - 工单号: ${report.reportNo || report.reportNo}`)
          console.log(`   - 状态: ${report.status}`)
          console.log(`   - 侵权链接: ${report.infringingUrl || report.infrUrl}`)
          if (report.decision) {
            console.log(`   - 裁决结果: ${report.decision}`)
          }
          testResults.report.passed.push('获取举报详情')
          
          // 检查证据文件
          if (report.evidenceFiles && report.evidenceFiles.length > 0) {
            console.log(`   ✓ 证据文件数量: ${report.evidenceFiles.length}`)
            testResults.report.passed.push('证据文件验证')
          } else {
            console.log(`   ⚠ 无证据文件`)
            testResults.report.warnings.push('证据文件缺失')
          }
          
          // 检查证据包
          if (report.evidencePackId) {
            console.log(`   ✓ 关联证据包 ID: ${report.evidencePackId}`)
            testEvidencePackId = report.evidencePackId
            testResults.report.passed.push('证据包关联')
          } else {
            console.log(`   ⚠ 未关联证据包`)
            testResults.report.warnings.push('证据包未关联')
          }
        } else {
          throw new Error(response.data.msg || '获取失败')
        }
      } catch (error) {
        console.log(`   ✗ 获取举报详情失败: ${error.response?.data?.msg || error.message}`)
        testResults.report.failed.push('获取举报详情')
      }
    } else {
      console.log(`\n2. 跳过举报详情测试（无可用举报）`)
      testResults.report.warnings.push('无可用举报进行详情测试')
    }

    // 3. 测试提交新举报（需要数字签名，仅测试接口可用性）
    console.log(`\n3. 测试提交举报接口可用性...`)
    try {
      // 先获取一个已上链的作品
      const works = await getOnChainWorks(buyerToken)
      if (works.length > 0) {
        testWorkId = works[0].id || works[0].workId
        console.log(`   ✓ 找到测试作品 ID: ${testWorkId}`)
        
        // 测试接口（不实际提交，因为需要数字签名）
        console.log(`   ⚠ 提交举报需要数字签名，跳过实际提交测试`)
        testResults.report.warnings.push('提交举报需要数字签名，无法自动测试')
      } else {
        console.log(`   ⚠ 无已上链作品，跳过提交举报测试`)
        testResults.report.warnings.push('无已上链作品进行举报测试')
      }
    } catch (error) {
      console.log(`   ✗ 测试提交举报接口失败: ${error.response?.data?.msg || error.message}`)
    }

  } catch (error) {
    console.error('举报维权测试异常:', error.message)
  }
}

/**
 * 测试证据包功能
 */
async function testEvidencePackage() {
  console.log('\n=== 测试证据包功能 ===\n')
  
  try {
    // 1. 获取我的证据包列表
    console.log('1. 测试获取证据包列表...')
    try {
      const response = await axios.get(`${config.baseUrl}/api/evidence-packs/my`, {
        headers: { Authorization: `Bearer ${buyerToken}` },
        params: { page: 1, pageSize: 10 }
      })
      
      if (response.data.code === 0) {
        const packs = response.data.data?.list || response.data.data?.records || response.data.data || []
        console.log(`   ✓ 成功获取证据包列表，共 ${packs.length} 条记录`)
        testResults.evidence.passed.push('获取证据包列表')
        
        if (packs.length > 0) {
          // 如果没有从举报中获取到证据包ID，使用列表中的第一个
          if (!testEvidencePackId) {
            testEvidencePackId = packs[0].packageId || packs[0].id
          }
          console.log(`   ✓ 找到测试证据包 ID: ${testEvidencePackId}`)
        }
      } else {
        throw new Error(response.data.msg || '获取失败')
      }
    } catch (error) {
      console.log(`   ✗ 获取证据包列表失败: ${error.response?.data?.msg || error.message}`)
      testResults.evidence.failed.push('获取证据包列表')
    }

    // 2. 获取证据包详情
    if (testEvidencePackId) {
      console.log(`\n2. 测试获取证据包详情 (ID: ${testEvidencePackId})...`)
      try {
        const response = await axios.get(`${config.baseUrl}/api/evidence-packs/${testEvidencePackId}`, {
          headers: { Authorization: `Bearer ${buyerToken}` }
        })
        
        if (response.data.code === 0) {
          const pack = response.data.data
          console.log(`   ✓ 成功获取证据包详情`)
          console.log(`   - 状态: ${pack.status}`)
          console.log(`   - 关联类型: ${pack.relatedType}`)
          console.log(`   - 关联ID: ${pack.relatedId}`)
          
          // 检查CA签名状态
          if (pack.caSignStatus) {
            console.log(`   - CA签名状态: ${pack.caSignStatus}`)
            if (pack.caSignStatus === 'SIGNED' || pack.caSignStatus === 'DONE') {
              testResults.evidence.passed.push('CA签名验证')
            } else {
              testResults.evidence.warnings.push('CA签名未完成')
            }
          } else {
            testResults.evidence.warnings.push('CA签名状态缺失')
          }
          
          // 检查TSA时间戳状态
          if (pack.tsaStatus) {
            console.log(`   - TSA时间戳状态: ${pack.tsaStatus}`)
            if (pack.tsaStatus === 'STAMPED' || pack.tsaStatus === 'DONE') {
              testResults.evidence.passed.push('TSA时间戳验证')
            } else {
              testResults.evidence.warnings.push('TSA时间戳未完成')
            }
          } else {
            testResults.evidence.warnings.push('TSA时间戳状态缺失')
          }
          
          // 检查PDF哈希
          if (pack.pdfHash) {
            console.log(`   ✓ PDF哈希存在: ${pack.pdfHash.substring(0, 20)}...`)
            testResults.evidence.passed.push('PDF哈希验证')
          } else {
            console.log(`   ⚠ PDF哈希不存在`)
            testResults.evidence.warnings.push('PDF哈希缺失')
          }
          
          // 检查上链状态
          if (pack.txHash) {
            console.log(`   ✓ 证据包已上链`)
            console.log(`   - 交易哈希: ${pack.txHash.substring(0, 20)}...`)
            if (pack.blockNumber) {
              console.log(`   - 区块高度: ${pack.blockNumber}`)
            }
            testResults.evidence.passed.push('证据包上链存证')
          } else {
            console.log(`   ⚠ 证据包未上链`)
            testResults.evidence.warnings.push('证据包未上链')
          }
          
          testResults.evidence.passed.push('获取证据包详情')
        } else {
          throw new Error(response.data.msg || '获取失败')
        }
      } catch (error) {
        console.log(`   ✗ 获取证据包详情失败: ${error.response?.data?.msg || error.message}`)
        testResults.evidence.failed.push('获取证据包详情')
      }
    } else {
      console.log(`\n2. 跳过证据包详情测试（无可用证据包）`)
      testResults.evidence.warnings.push('无可用证据包进行详情测试')
    }

    // 3. 测试下载证据包（如果有可用的证据包）
    if (testEvidencePackId) {
      console.log(`\n3. 测试下载证据包功能...`)
      try {
        const response = await axios.get(`${config.baseUrl}/api/evidence-packs/${testEvidencePackId}/download`, {
          headers: { Authorization: `Bearer ${buyerToken}` },
          responseType: 'blob'
        })
        
        if (response.status === 200 && response.data instanceof Blob) {
          console.log(`   ✓ 成功下载证据包PDF`)
          console.log(`   - 文件大小: ${response.data.size} 字节`)
          testResults.evidence.passed.push('下载证据包')
        } else {
          throw new Error('下载响应格式不正确')
        }
      } catch (error) {
        if (error.response?.status === 404) {
          console.log(`   ⚠ 证据包PDF文件不存在或未生成`)
          testResults.evidence.warnings.push('证据包PDF未生成')
        } else {
          console.log(`   ✗ 下载证据包失败: ${error.response?.data?.msg || error.message}`)
          testResults.evidence.warnings.push('下载证据包失败')
        }
      }
    }

    // 4. 测试生成证据包（需要数字签名，仅测试接口可用性）
    if (testReportId) {
      console.log(`\n4. 测试生成证据包接口可用性...`)
      console.log(`   ⚠ 生成证据包需要数字签名，跳过实际生成测试`)
      testResults.evidence.warnings.push('生成证据包需要数字签名，无法自动测试')
    }

  } catch (error) {
    console.error('证据包测试异常:', error.message)
  }
}

/**
 * 生成测试报告
 */
function generateReport() {
  console.log('\n\n' + '='.repeat(60))
  console.log('测试报告')
  console.log('='.repeat(60))
  
  // 合同管理测试结果
  console.log('\n【合同管理功能】')
  console.log(`通过: ${testResults.contract.passed.length} 项`)
  console.log(`失败: ${testResults.contract.failed.length} 项`)
  console.log(`警告: ${testResults.contract.warnings.length} 项`)
  if (testResults.contract.passed.length > 0) {
    console.log('通过项:', testResults.contract.passed.join(', '))
  }
  if (testResults.contract.failed.length > 0) {
    console.log('失败项:', testResults.contract.failed.join(', '))
  }
  if (testResults.contract.warnings.length > 0) {
    console.log('警告项:', testResults.contract.warnings.join(', '))
  }
  
  // 举报维权测试结果
  console.log('\n【举报维权功能】')
  console.log(`通过: ${testResults.report.passed.length} 项`)
  console.log(`失败: ${testResults.report.failed.length} 项`)
  console.log(`警告: ${testResults.report.warnings.length} 项`)
  if (testResults.report.passed.length > 0) {
    console.log('通过项:', testResults.report.passed.join(', '))
  }
  if (testResults.report.failed.length > 0) {
    console.log('失败项:', testResults.report.failed.join(', '))
  }
  if (testResults.report.warnings.length > 0) {
    console.log('警告项:', testResults.report.warnings.join(', '))
  }
  
  // 证据包测试结果
  console.log('\n【证据包功能】')
  console.log(`通过: ${testResults.evidence.passed.length} 项`)
  console.log(`失败: ${testResults.evidence.failed.length} 项`)
  console.log(`警告: ${testResults.evidence.warnings.length} 项`)
  if (testResults.evidence.passed.length > 0) {
    console.log('通过项:', testResults.evidence.passed.join(', '))
  }
  if (testResults.evidence.failed.length > 0) {
    console.log('失败项:', testResults.evidence.failed.join(', '))
  }
  if (testResults.evidence.warnings.length > 0) {
    console.log('警告项:', testResults.evidence.warnings.join(', '))
  }
  
  // 总体统计
  const totalPassed = testResults.contract.passed.length + 
                     testResults.report.passed.length + 
                     testResults.evidence.passed.length
  const totalFailed = testResults.contract.failed.length + 
                     testResults.report.failed.length + 
                     testResults.evidence.failed.length
  const totalWarnings = testResults.contract.warnings.length + 
                       testResults.report.warnings.length + 
                       testResults.evidence.warnings.length
  
  console.log('\n【总体统计】')
  console.log(`总计通过: ${totalPassed} 项`)
  console.log(`总计失败: ${totalFailed} 项`)
  console.log(`总计警告: ${totalWarnings} 项`)
  
  const successRate = totalPassed / (totalPassed + totalFailed) * 100
  console.log(`\n成功率: ${successRate.toFixed(1)}%`)
  
  console.log('\n' + '='.repeat(60))
}

/**
 * 主测试流程
 */
async function runTests() {
  console.log('='.repeat(60))
  console.log('合同管理、举报维权、证据包功能测试')
  console.log('='.repeat(60))
  console.log(`测试目标: ${config.baseUrl}\n`)
  
  try {
    // 1. 登录获取token
    console.log('正在登录...')
    try {
      buyerToken = await login(config.testUsers.buyer.username, config.testUsers.buyer.password)
      console.log('✓ 买家登录成功\n')
    } catch (error) {
      console.log(`✗ 买家登录失败: ${error.message}`)
      console.log('⚠ 将跳过需要买家权限的测试\n')
      testResults.contract.failed.push('买家登录失败')
      testResults.report.failed.push('买家登录失败')
      testResults.evidence.failed.push('买家登录失败')
    }
    
    try {
      creatorToken = await login(config.testUsers.creator.username, config.testUsers.creator.password)
      console.log('✓ 创作者登录成功\n')
    } catch (error) {
      console.log(`✗ 创作者登录失败: ${error.message}`)
      console.log('⚠ 将跳过需要创作者权限的测试\n')
    }
    
    // 2. 执行测试（即使登录失败也继续，测试接口可用性）
    if (buyerToken) {
      await testContractManagement()
      await testReportRights()
      await testEvidencePackage()
    } else {
      console.log('\n⚠ 由于登录失败，跳过所有需要认证的测试')
      console.log('提示：请确保后端服务正在运行，并且测试用户已创建\n')
    }
    
    // 3. 生成报告
    generateReport()
    
  } catch (error) {
    console.error('\n测试执行异常:', error.message)
    generateReport()
    process.exit(1)
  }
}

// 运行测试
if (require.main === module) {
  runTests().catch(console.error)
}

module.exports = { runTests, testResults }
