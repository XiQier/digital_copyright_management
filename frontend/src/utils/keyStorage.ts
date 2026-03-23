/**
 * 密钥存储工具
 * 使用IndexedDB存储用户的密钥对
 */

const DB_NAME = 'drp_key_storage'
const STORE_NAME = 'keypairs'
const DB_VERSION = 1

interface KeyPair {
  privateKey: string
  publicKey: string
  createdAt: number
}

/**
 * 打开IndexedDB数据库
 */
function openDB(): Promise<IDBDatabase> {
  return new Promise((resolve, reject) => {
    const request = indexedDB.open(DB_NAME, DB_VERSION)

    request.onerror = () => reject(request.error)
    request.onsuccess = () => resolve(request.result)

    request.onupgradeneeded = (event) => {
      const db = (event.target as IDBOpenDBRequest).result
      if (!db.objectStoreNames.contains(STORE_NAME)) {
        db.createObjectStore(STORE_NAME, { keyPath: 'id' })
      }
    }
  })
}

/**
 * 检查是否存在密钥对
 */
export async function hasKeyPair(): Promise<boolean> {
  try {
    const db = await openDB()
    const transaction = db.transaction([STORE_NAME], 'readonly')
    const store = transaction.objectStore(STORE_NAME)
    const request = store.get('default')

    return new Promise((resolve, reject) => {
      request.onsuccess = () => {
        resolve(!!request.result)
      }
      request.onerror = () => reject(request.error)
    })
  } catch (error) {
    console.error('检查密钥对失败:', error)
    return false
  }
}

/**
 * 获取公钥
 */
export async function getPublicKey(): Promise<string | null> {
  try {
    const db = await openDB()
    const transaction = db.transaction([STORE_NAME], 'readonly')
    const store = transaction.objectStore(STORE_NAME)
    const request = store.get('default')

    return new Promise((resolve, reject) => {
      request.onsuccess = () => {
        const keyPair = request.result as KeyPair | undefined
        resolve(keyPair?.publicKey || null)
      }
      request.onerror = () => reject(request.error)
    })
  } catch (error) {
    console.error('获取公钥失败:', error)
    return null
  }
}

/**
 * 获取私钥（PEM 字符串）
 */
export async function getPrivateKey(): Promise<string | null> {
  try {
    const db = await openDB()
    const transaction = db.transaction([STORE_NAME], 'readonly')
    const store = transaction.objectStore(STORE_NAME)
    const request = store.get('default')

    return new Promise((resolve, reject) => {
      request.onsuccess = () => {
        const keyPair = request.result as KeyPair | undefined
        resolve(keyPair?.privateKey || null)
      }
      request.onerror = () => reject(request.error)
    })
  } catch (error) {
    console.error('获取私钥失败:', error)
    return null
  }
}

/**
 * 保存密钥对
 */
export async function saveKeyPair(privateKey: string, publicKey: string): Promise<void> {
  try {
    const db = await openDB()
    const transaction = db.transaction([STORE_NAME], 'readwrite')
    const store = transaction.objectStore(STORE_NAME)

    const keyPair: KeyPair & { id: string } = {
      id: 'default',
      privateKey,
      publicKey,
      createdAt: Date.now()
    }

    await new Promise<void>((resolve, reject) => {
      const request = store.put(keyPair)
      request.onsuccess = () => resolve()
      request.onerror = () => reject(request.error)
    })
  } catch (error) {
    console.error('保存密钥对失败:', error)
    throw error
  }
}

/**
 * 清除密钥对
 */
export async function clearKeyPair(): Promise<void> {
  try {
    const db = await openDB()
    const transaction = db.transaction([STORE_NAME], 'readwrite')
    const store = transaction.objectStore(STORE_NAME)

    await new Promise<void>((resolve, reject) => {
      const request = store.delete('default')
      request.onsuccess = () => resolve()
      request.onerror = () => reject(request.error)
    })
  } catch (error) {
    console.error('清除密钥对失败:', error)
    throw error
  }
}

/**
 * 生成密钥对（使用Web Crypto API）
 */
export async function generateKeyPair(): Promise<{ privateKey: string; publicKey: string }> {
  try {
    // 使用 Web Crypto API 生成用于签名/验签的 RSA 密钥对
    const keyPair = await crypto.subtle.generateKey(
      {
        name: 'RSASSA-PKCS1-v1_5',
        modulusLength: 2048,
        publicExponent: new Uint8Array([1, 0, 1]),
        hash: 'SHA-256'
      },
      true,
      ['sign', 'verify']
    )

    // 导出公钥为PEM格式
    const publicKeyBuffer = await crypto.subtle.exportKey('spki', keyPair.publicKey)
    const publicKeyArray = Array.from(new Uint8Array(publicKeyBuffer))
    const publicKeyBase64 = btoa(String.fromCharCode(...publicKeyArray))
    const publicKeyPem = `-----BEGIN PUBLIC KEY-----\n${publicKeyBase64.match(/.{1,64}/g)?.join('\n') || ''}\n-----END PUBLIC KEY-----`

    // 导出私钥为PEM格式
    const privateKeyBuffer = await crypto.subtle.exportKey('pkcs8', keyPair.privateKey)
    const privateKeyArray = Array.from(new Uint8Array(privateKeyBuffer))
    const privateKeyBase64 = btoa(String.fromCharCode(...privateKeyArray))
    const privateKeyPem = `-----BEGIN PRIVATE KEY-----\n${privateKeyBase64.match(/.{1,64}/g)?.join('\n') || ''}\n-----END PRIVATE KEY-----`

    return {
      privateKey: privateKeyPem,
      publicKey: publicKeyPem
    }
  } catch (error) {
    console.error('生成密钥对失败:', error)
    throw error
  }
}
