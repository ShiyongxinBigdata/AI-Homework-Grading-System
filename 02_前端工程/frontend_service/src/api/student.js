import request from '../utils/request'

/**
 * 获取学生列表（分页）
 */
export function getStudentPage(params = {}) {
  return request({
    url: '/user/student/page',
    method: 'get',
    params
  })
}

/**
 * 获取所有学生列表
 */
export function getStudentList() {
  return request({
    url: '/user/student/list',
    method: 'get'
  })
}

/**
 * 获取所有班级列表
 */
export function getClassList() {
  return request({
    url: '/user/student/classes',
    method: 'get'
  })
}

/**
 * 获取学生详情
 */
export function getStudent(id) {
  return request({
    url: `/user/student/${id}`,
    method: 'get'
  })
}

/**
 * 添加学生
 */
export function addStudent(data) {
  return request({
    url: '/user/student',
    method: 'post',
    data
  })
}

/**
 * 更新学生信息
 */
export function updateStudent(id, data) {
  return request({
    url: `/user/student/${id}`,
    method: 'put',
    data
  })
}

/**
 * 删除学生
 */
export function deleteStudent(id) {
  return request({
    url: `/user/student/${id}`,
    method: 'delete'
  })
}

/**
 * 重置学生密码
 */
export function resetStudentPassword(id) {
  return request({
    url: `/user/student/${id}/reset-password`,
    method: 'post'
  })
}

/**
 * 批量添加学生
 */
export function batchAddStudents(data) {
  return request({
    url: '/user/student/batch',
    method: 'post',
    data
  })
}

