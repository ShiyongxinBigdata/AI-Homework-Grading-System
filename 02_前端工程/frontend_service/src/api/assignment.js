import request from '../utils/request'

// 获取作业列表 (教师端分页)
export function getAssignmentList(params) {
  return request({
    url: '/assignment/list',
    method: 'get',
    params // { current, size, statusFilter }
  })
}

// 获取学生端作业列表 (带提交状态)
export function getStudentAssignmentList(tab = 'all') {
  return request({
    url: '/assignment/student/list',
    method: 'get',
    params: { tab } // all, pending, submitted, graded
  })
}

// 获取作业详情
export function getAssignmentDetail(id) {
  return request({
    url: `/assignment/${id}`,
    method: 'get'
  })
}

// 发布作业 (仅老师)
export function createAssignment(data) {
  return request({
    url: '/assignment/create',
    method: 'post',
    data
  })
}

// 修改作业 (仅老师)
export function updateAssignment(data) {
  return request({
    url: '/assignment/update',
    method: 'put',
    data
  })
}

// 删除作业 (仅老师)
export function deleteAssignment(id) {
  return request({
    url: `/assignment/${id}`,
    method: 'delete'
  })
}
