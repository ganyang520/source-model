// pages/ops/deviceDetail/deviceDetail.js
const app = getApp();
const { get, put } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    deviceId: null,
    deviceCode: '',
    deviceInfo: {
      name: '',
      code: '',
      status: 'online',
      health: 0,
      model: '',
      region: ''
    },
    params: {
      voltage: 0,
      current: 0,
      power: 0,
      temperature: 0,
      soc: 0,
      soh: 0
    },
    RunningStatus: 0,
    historyAlerts: [],
    statusClass: 'success',
    statusText: '在线',
    healthClass: 'good',
    tempClass: 'text-success',
    socClass: 'text-success',
    chargeState: '待机',
    chargeStateClass: 'standby'
  },

  onLoad(options) {
    if (!checkAuth()) return;
    const deviceId = options.id;
    this.setData({ deviceId });
    this.loadDeviceData();
  },

  onShow() {
    this.loadDeviceData();
  },

  async loadDeviceData() {
    const { deviceId, deviceCode } = this.data;

    if (!deviceCode) {
      await this.loadDeviceBaseInfo(deviceId);
    }

    try {
      const realtimeRes = await get(`/device/devicerealtime/${this.data.deviceCode}`, {}, 'device');

      if (realtimeRes.code === 200 && realtimeRes.data && realtimeRes.data.deviceRealTime) {
        const realtime = realtimeRes.data.deviceRealTime;
        this.setData({
          params: {
            voltage: parseFloat((realtime.voltage || 0).toFixed(1)),
            current: parseFloat((realtime.current || 0).toFixed(1)),
            power: parseFloat((realtime.power || 0).toFixed(1)),
            temperature: parseInt(realtime.temperature || 0),
            soc: Math.round((realtime.soc || 0) * 100),
            soh: parseFloat((realtime.health || 0).toFixed(1))
          },
          RunningStatus: realtime.runningStatus || 0
        });
        this.updateStatus(realtime.status, realtime.health);
      } else {
        wx.showToast({ title: '获取实时数据失败', icon: 'none' });
      }
    } catch (error) {
      console.error('加载设备数据失败:', error);
      wx.showToast({ title: '网络错误，请下拉刷新', icon: 'none' });
    }

    this.loadHistoryAlerts();
  },

  async loadDeviceBaseInfo(deviceId) {
    try {
      const userInfo = wx.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) {
        wx.showToast({ title: '请重新登录', icon: 'none' });
        return;
      }

      const res = await get(`/device/getbaseinfo/${userInfo.userId}`, {}, 'device');

      if (res.code === 200 && res.data && res.data.deviceList) {
        const device = res.data.deviceList.find(d => d.id == deviceId);
        if (device) {
          this.setData({
            deviceId: device.id,
            deviceCode: device.deviceCode,
            deviceInfo: {
              name: device.deviceName,
              code: device.deviceCode,
              status: 'online',
              health: device.healthScore || 0,
              model: device.deviceModel || '',
              region: device.region || ''
            }
          });
        } else {
          wx.showToast({ title: '未找到该设备', icon: 'none' });
        }
      } else {
        wx.showToast({ title: '获取设备信息失败', icon: 'none' });
      }
    } catch (error) {
      console.error('加载设备信息失败:', error);
      wx.showToast({ title: '网络错误', icon: 'none' });
    }
  },

  async loadHistoryAlerts() {
    const { deviceCode } = this.data;
    if (!deviceCode) return;

    try {
      const userInfo = wx.getStorageSync('userInfo');
      if (!userInfo || !userInfo.userId) return;

      const res = await get(`/alert/getall/${userInfo.userId}`, {}, 'device');
      if (res.code === 200 && res.data && res.data.alertRecords) {
        const typeMap = {
          UNDER_VOLTAGE: '欠压告警',
          OVER_VOLTAGE: '过压告警',
          UNDER_CURRENT: '欠流告警',
          OVER_CURRENT: '过流告警',
          OVER_TEMP: '温度告警',
          WARM_TEMP: '过热告警'
        };
        const levelMap = {
          CRITICAL: 'critical',
          WARNING: 'warning',
          INFO: 'warning'
        };

        const alerts = res.data.alertRecords
          .filter(r => r.deviceCode === deviceCode)
          .slice(0, 5)
          .map(r => ({
            id: r.id,
            type: typeMap[r.alertType] || r.alertType,
            level: levelMap[r.severity] || 'warning',
            time: this.formatTime(r.alertTime)
          }));

        this.setData({ historyAlerts: alerts });
      }
    } catch (error) {
      console.error('加载历史告警失败:', error);
      this.setData({ historyAlerts: [] });
    }
  },

  formatTime(dateStr) {
    if (!dateStr) return '未知时间';
    const date = new Date(dateStr);
    const year = date.getFullYear();
    const month = (date.getMonth() + 1).toString().padStart(2, '0');
    const day = date.getDate().toString().padStart(2, '0');
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    const seconds = date.getSeconds().toString().padStart(2, '0');
    return `${year}-${month}-${day} ${hours}:${minutes}:${seconds}`;
  },

  updateStatus(statusCode, health) {
    const statusMap = {
      1: 'online',
      2: 'stopped',
      3: 'alert'
    };
    const statusTextMap = {
      1: '在线',
      2: '停机',
      3: '告警'
    };
    const status = statusMap[statusCode] || 'offline';
    const statusText = statusTextMap[statusCode] || '未知';
    const statusClass = statusCode === 1 ? 'success' : statusCode === 2 ? 'warning' : 'danger';

    const chargeMap = {
      0: { text: '待机', class: 'standby' },
      1: { text: '充电', class: 'charging' },
      2: { text: '放电', class: 'discharging' }
    };
    // 停机或告警时，显示对应状态而非充放电状态
    let chargeState;
    if (statusCode === 2) {
      chargeState = { text: '停机', class: 'standby' };
    } else if (statusCode === 3) {
      chargeState = { text: '告警', class: 'standby' };
    } else {
      chargeState = chargeMap[this.data.RunningStatus] || chargeMap[0];
    }

    let healthClass = 'good';
    if (health < 60) healthClass = 'poor';
    else if (health < 80) healthClass = 'warning';

    let tempClass = 'text-success';
    if (this.data.params.temperature > 45) tempClass = 'text-danger';
    else if (this.data.params.temperature > 40) tempClass = 'text-warning';

    let socClass = 'text-success';
    if (this.data.params.soc < 20) socClass = 'text-warning';

    this.setData({
      deviceInfo: {
        ...this.data.deviceInfo,
        status: status,
        health: health
      },
      statusClass: statusClass,
      statusText: statusText,
      chargeState: chargeState.text,
      chargeStateClass: chargeState.class,
      healthClass: healthClass,
      tempClass: tempClass,
      socClass: socClass
    });
  },

  handleControl(e) {
    const action = e.currentTarget.dataset.action;
    const actionMap = {
      charge: { runningStatus: 1, text: '强制充电' },
      discharge: { runningStatus: 2, text: '强制放电' },
      standby: { runningStatus: 0, text: '待机' },
      stop: { runningStatus: 3, text: '停机' }
    };

    const actionInfo = actionMap[action];
    if (!actionInfo) return;

    const confirmColor = action === 'stop' ? '#f5222d' : (action === 'standby' ? '#faad14' : '#1890ff');

    const that = this;
    wx.showModal({
      title: '确认操作',
      content: `确定要执行「${actionInfo.text}」操作吗？`,
      confirmColor: confirmColor,
      success: function (res) {
        if (res.confirm) {
          // 先乐观更新前端显示
          const rs = actionInfo.runningStatus;
          const st = rs === 3 ? 2 : 1; // 停机→status=2, 其他→status=1
          that.updateStatus(st, that.data.deviceInfo.health);
          that.setData({ RunningStatus: rs });

          put(`/device/devicerealtime/adjuststatus`, {
            data: {
              deviceCode: that.data.deviceCode,
              runningStatus: rs
            }
          }, 'device').then(function () {
            wx.showToast({ title: `「${actionInfo.text}」指令已发送`, icon: 'success' });
            setTimeout(function () {
              that.loadDeviceData();
            }, 800);
          }).catch(function (error) {
            console.error('控制失败:', error);
            wx.showToast({ title: '操作失败，请重试', icon: 'none' });
            that.loadDeviceData();
          });
        }
      }
    });
  },

  goBack() {
    wx.navigateBack({
      fail: () => {
        wx.redirectTo({ url: '/pages/ops/device/device' });
      }
    });
  },

  getStatusText(status) {
    const map = {
      online: '在线',
      stopped: '停机',
      alert: '告警',
      offline: '离线'
    };
    return map[status] || '未知';
  },

  getHealthColor(health) {
    if (health >= 80) return 'linear-gradient(90deg, #52c41a 0%, #95de64 100%)';
    if (health >= 60) return 'linear-gradient(90deg, #faad14 0%, #ffc53d 100%)';
    return 'linear-gradient(90deg, #f5222d 0%, #ff7875 100%)';
  },

  getHealthClass(health) {
    if (health >= 80) return 'good';
    if (health >= 60) return 'warning';
    return 'poor';
  }
});
