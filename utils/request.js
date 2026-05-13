/**
 * 封装 wx.request
 * 自动携带 token 和角色头
 * 支持多端口配置：用户服务(51609)、设备服务(51610)
 */

const { clearAuth } = require('./auth.js');

// 基础 URL 配置
const BASE_URL_USER = 'http://localhost:51609';    // 用户相关接口
const BASE_URL_DEVICE = 'http://localhost:51610';  // 设备相关接口

/**
 * 封装 request 请求
 * @param {string} url - 请求地址
 * @param {object} options - 请求配置（method, data, header, silent 等）
 * @param {string} serviceType - 服务类型 'user' | 'device' | 'auto'
 * @returns {Promise}
 */
function request(url, options = {}, serviceType = 'auto') {
  return new Promise((resolve, reject) => {
    const token = wx.getStorageSync('token') || '';
    const role = wx.getStorageSync('role') || '';

    const header = {
      'content-type': 'application/json',
      ...options.header
    };

    if (token) {
      header.Authorization = `Bearer ${token}`;
    }
    if (role) {
      header['X-Role'] = role;
    }

    // 根据服务类型选择 BASE_URL
    let currentBaseUrl = BASE_URL_USER;
    if (serviceType === 'device') {
      currentBaseUrl = BASE_URL_DEVICE;
    } else if (serviceType === 'user') {
      currentBaseUrl = BASE_URL_USER;
    }

    const silent = options.silent === true;

    wx.request({
      url: currentBaseUrl + url,
      header: header,
      method: options.method || 'GET',
      data: options.data || {},
      timeout: 8000,  // 8秒超时，短于10秒轮询间隔，避免请求堆积
      success: (res) => {
        if (res.statusCode === 200) {
          resolve(res.data);
        } else if (res.statusCode === 401) {
          clearAuth();
          wx.reLaunch({
            url: '/pages/login/login'
          });
          reject(new Error('未授权，请重新登录'));
        } else {
          if (!silent) {
            wx.showToast({
              title: res.data.message || '请求失败',
              icon: 'none'
            });
          }
          reject(new Error(res.data.message || '请求失败'));
        }
      },
      fail: (err) => {
        if (!silent) {
          wx.showToast({
            title: '网络错误',
            icon: 'none'
          });
        }
        reject(err);
      }
    });
  });
}

/**
 * GET 请求
 * @param {string} url - 请求地址
 * @param {object} options - 请求配置
 * @param {string} serviceType - 服务类型 'user' | 'device' | 'auto'
 */
function get(url, options = {}, serviceType = 'auto') {
  return request(url, { ...options, method: 'GET' }, serviceType);
}

/**
 * POST 请求
 * @param {string} url - 请求地址
 * @param {object} options - 请求配置
 * @param {string} serviceType - 服务类型 'user' | 'device' | 'auto'
 */
function post(url, options = {}, serviceType = 'auto') {
  return request(url, { ...options, method: 'POST' }, serviceType);
}

/**
 * PUT 请求
 * @param {string} url - 请求地址
 * @param {object} options - 请求配置
 * @param {string} serviceType - 服务类型 'user' | 'device' | 'auto'
 */
function put(url, options = {}, serviceType = 'auto') {
  return request(url, { ...options, method: 'PUT' }, serviceType);
}

/**
 * DELETE 请求
 * @param {string} url - 请求地址
 * @param {object} options - 请求配置
 * @param {string} serviceType - 服务类型 'user' | 'device' | 'auto'
 */
function del(url, options = {}, serviceType = 'auto') {
  return request(url, { ...options, method: 'DELETE' }, serviceType);
}

// 导出
module.exports = {
  get,
  post,
  put,
  del,
  request,
  BASE_URL_USER,
  BASE_URL_DEVICE
};
