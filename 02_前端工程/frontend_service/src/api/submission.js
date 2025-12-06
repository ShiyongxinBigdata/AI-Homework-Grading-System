import request from '../utils/request'

// 上传文件
export function uploadFile(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request({
    url: '/file/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    }
  })
}

// 上传图片
export function uploadImage(file) {
  const formData = new FormData()
  // 确保文件有正确的文件名
  const fileName = file.name || `image_${Date.now()}.jpg`
  formData.append('file', file, fileName)
  return request({
    url: '/file/upload',
    method: 'post',
    data: formData,
    headers: {
      'Content-Type': 'multipart/form-data'
    },
    timeout: 60000 // 上传超时设为60秒
  })
}

// 提交作业 (旧接口兼容)
export function submitHomework(data) {
  return request({
    url: '/submission/submit',
    method: 'post',
    data
  })
}

// 提交作业 (新接口)
export function submitAssignment(data) {
  return request({
    url: '/submission/submit',
    method: 'post',
    data // { assignmentId, images, content }
  })
}

// 查询我的提交
export function getMySubmission(assignmentId) {
  return request({
    url: `/submission/my/${assignmentId}`,
    method: 'get'
  })
}

// 获取提交详情
export function getSubmissionDetail(submissionId) {
  return request({
    url: `/submission/detail/${submissionId}`,
    method: 'get'
  })
}

// (老师) 查询某作业的所有提交
export function getSubmissionList(assignmentId) {
  return request({
    url: `/submission/list/${assignmentId}`,
    method: 'get'
  })
}
