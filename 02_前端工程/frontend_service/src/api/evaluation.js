import request from '../utils/request'

// 获取评测详情
export function getEvaluationResult(submissionId) {
  return request({
    url: `/evaluation/result/${submissionId}`,
    method: 'get'
  })
}

// 触发AI批改 (老师/测试用)
// AI批改需要调用OCR和DeepSeek API，耗时较长，设置较长超时时间
export function autoEvaluate(submissionId, commentStyle = 'encouraging') {
  return request({
    url: `/evaluation/auto/${submissionId}`,
    method: 'post',
    params: { commentStyle }, // 传递评语风格参数
    timeout: 200000 // 3分20秒超时 (后端AI请求3分钟 + 缓冲)
  })
}

// 人工修正评分 (仅老师)
export function correctEvaluation(submissionId, data) {
  return request({
    url: `/evaluation/correct/${submissionId}`,
    method: 'put',
    data // { score, comment }
  })
}

