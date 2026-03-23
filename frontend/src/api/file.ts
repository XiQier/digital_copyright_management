import request from './request'

export interface FileUploadResponse {
  fileUrl: string
  fileHash: string
  fileName: string
  size: number
}

export const fileApi = {
  // 上传文件到后端，返回文件访问 URL 和哈希
  upload(file: File): Promise<FileUploadResponse> {
    const formData = new FormData()
    formData.append('file', file)

    return request.post('/api/files/upload', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
    })
  }
}