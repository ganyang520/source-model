// pages/ops/home/home.js
const app = getApp();
const { get } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

Page({
  data: {
    alarmData: {
      unhandled: 0,
      online: 0,
      offline: 0
    },
    params: {
      frequency: 50.0,
      power: 0,
      soc: 0,
      temperature: 0,
      chargeState: '待机'
    },
    alertList: [],
    deviceLists: {
      running: [],
      alertStop: [],
      charging: [],
      discharging: []
    },
    expandedSections: {
      running: true,
      alertStop: true,
      charging: false,
      discharging: false
    },
    userInfo: null,
    allDevices: [],
    hasRealTimeData: false,
    sidebarVisible: false,
    realtimeTimer: null
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadUserInfo();
  },

  onShow() {
    if (!this.data.userInfo || !this.data.userInfo.userId) {
      this.loadUserInfo();
      return;
    }
    this.loadData();
    this.startRealtimePolling();
  },

  onHide() {
    this.stopRealtimePolling();
  },

  onUnload() {
    this.stopRealtimePolling();
  },

  onPullDownRefresh() {
    this.loadData().then(() => {
      wx.stopPullDownRefresh();
    });
  },

  /**
   * 启动10秒轮询获取实时数据
   */
  startRealtimePolling() {
    this.stopRealtimePolling();
    const timer = setInterval(() => {
      this.refreshRealtimeData();
    }, 10000);
    this.setData({ realtimeTimer: timer });
  },

  /**
   * 停止轮询
   */
  stopRealtimePolling() {
    const { realtimeTimer } = this.data;
    if (realtimeTimer) {
      clearInterval(realtimeTimer);
      this.setData({ realtimeTimer: null });
    }
  },

  /**
   * 刷新实时数据（摘要统计 + 告警列表 + 设备分类）
   */
  async refreshRealtimeData() {
    const { allDevices, userInfo } = this.data;
    if (!allDevices || allDevices.length === 0) return;

    try {
      const result = await this.fetchAndCategorize(allDevices, true);

      // 重新获取告警列表
      let alertList = [];
      if (userInfo && userInfo.userId) {
        const alertsRes = await this.getAlertList(userInfo.userId, true);
        if (alertsRes.code === 200 && alertsRes.data && alertsRes.data.alertRecords) {
          alertList = this.formatAlertList(alertsRes.data.alertRecords);
        }
      }

      // 重新计算设备状态统计
      const alarmData = this.calculateAlarmData(allDevices);

      this.setData({
        params: result.params,
        deviceLists: result.deviceLists,
        alertList: alertList,
        alarmData: alarmData,
        hasRealTimeData: true
      });
    } catch (error) {
      console.error('刷新实时数据失败:', error);
    }
  },

  /**
   * 加载用户信息
   */
  async loadUserInfo() {
    try {
      const userInfo = wx.getStorageSync('userInfo');
      if (userInfo && userInfo.userId) {
        this.setData({ userInfo });
        await this.loadData();
        this.startRealtimePolling();
      }
    } catch (error) {
      console.error('加载用户信息失败:', error);
    }
  },

  /**
   * 加载首页数据
   */
  async loadData() {
    const { userInfo } = this.data;
    if (!userInfo || !userInfo.userId) {
      console.error('用户信息不存在');
      wx.showToast({ title: '请重新登录', icon: 'none' });
      return;
    }

    try {
      // 优先使用登录时存储的设备列表
      let deviceList = wx.getStorageSync('deviceList') || [];

      // 如果设备列表为空，从后端获取
      if (deviceList.length === 0) {
        const devicesRes = await this.getDeviceBaseInfo(userInfo.userId);
        if (devicesRes.code === 200 && devicesRes.data && devicesRes.data.deviceList) {
          deviceList = devicesRes.data.deviceList;
          wx.setStorageSync('deviceList', deviceList);
        }
      }

      // 先设置设备列表，让页面能渲染
      this.setData({
        allDevices: deviceList
      });

      // 获取告警列表
      const alertsRes = await this.getAlertList(userInfo.userId);
      let alertList = [];
      if (alertsRes.code === 200 && alertsRes.data && alertsRes.data.alertRecords) {
        alertList = this.formatAlertList(alertsRes.data.alertRecords);
      }

      // 获取设备实时数据并分类
      const result = await this.fetchAndCategorize(deviceList);

      // 计算设备状态统计
      const alarmData = this.calculateAlarmData(deviceList);

      this.setData({
        alarmData: alarmData,
        params: result.params,
        deviceLists: result.deviceLists,
        alertList: alertList,
        hasRealTimeData: true
      });
    } catch (error) {
      console.error('加载数据失败:', error);
      wx.showToast({ title: '网络错误', icon: 'none' });
    }
  },

  /**
   * 获取设备基础信息
   */
  getDeviceBaseInfo(userId) {
    return get(`/device/getbaseinfo/${userId}`, {}, 'device');
  },

  /**
   * 获取告警列表
   */
  getAlertList(userId, silent = false) {
    return get(`/alert/getall/${userId}`, { silent }, 'device');
  },

  /**
   * 格式化告警列表
   */
  formatAlertList(alertRecords) {
    if (!alertRecords || !Array.isArray(alertRecords)) {
      return [];
    }

    return alertRecords.map(record => {
      const typeMap = {
        UNDER_VOLTAGE: '欠压告警',
        OVER_VOLTAGE: '过压告警',
        UNDER_CURRENT: '欠流告警',
        OVER_CURRENT: '过流告警',
        OVER_TEMP: '温度告警',
        WARM_TEMP: '过热告警'
      };

      const levelMap = {
        CRITICAL: '严重',
        WARNING: '警告',
        INFO: '一般'
      };

      return {
        id: record.id,
        deviceName: this.getDeviceNameByCode(record.deviceCode) || `设备(${record.deviceCode})`,
        type: typeMap[record.alertType] || record.alertType,
        description: this.getAlertDescription(record.alertType, record.alertValue, record.thresholdValue),
        time: this.formatTime(record.alertTime),
        level: levelMap[record.severity] || record.severity || '一般',
        severity: record.severity,
        readedStatus: record.readedStatus || 0
      };
    });
  },

  /**
   * 根据设备编码获取设备名称
   */
  getDeviceNameByCode(deviceCode) {
    const { allDevices } = this.data;
    const device = allDevices.find(d => d.deviceCode === deviceCode);
    return device ? device.deviceName : null;
  },

  /**
   * 获取告警描述
   */
  getAlertDescription(alertType, alertValue, thresholdValue) {
    const typeMap = {
      UNDER_VOLTAGE: `实际电压 ${alertValue}V 低于阈值 ${thresholdValue}V`,
      OVER_VOLTAGE: `实际电压 ${alertValue}V 高于阈值 ${thresholdValue}V`,
      UNDER_CURRENT: `实际电流 ${alertValue}A 低于阈值 ${thresholdValue}A`,
      OVER_CURRENT: `实际电流 ${alertValue}A 高于阈值 ${thresholdValue}A`,
      OVER_TEMP: `实际温度 ${alertValue}℃ 高于阈值 ${thresholdValue}℃`
    };
    return typeMap[alertType] || '设备出现异常';
  },

  /**
   * 格式化时间
   */
  formatTime(dateStr) {
    if (!dateStr) return '未知时间';
    const date = new Date(dateStr);
    const hours = date.getHours();
    const minutes = date.getMinutes();
    return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}`;
  },

  /**
   * 计算设备状态统计
   */
  calculateAlarmData(deviceList) {
    let online = 0;
    let offline = 0;
    let unhandled = 0;

    deviceList.forEach(device => {
      if (device.status) {
        if (device.status === 'online') {
          online++;
        } else if (device.status === 'offline') {
          offline++;
        }
      } else {
        if (device.healthScore >= 60) {
          online++;
        } else {
          offline++;
        }
      }
    });

    const { alertList } = this.data;
    unhandled = alertList.filter(a => a.readedStatus === 0).length;

    return {
      unhandled: unhandled,
      online: online,
      offline: offline
    };
  },

  /**
   * 获取所有设备实时数据，计算汇总参数并按状态分类
   */
  async fetchAndCategorize(deviceList, silent = false) {
    if (!deviceList || deviceList.length === 0) {
      return { params: this.getDefaultParams(), deviceLists: { running: [], alertStop: [], charging: [], discharging: [] } };
    }

    const realtimeList = [];
    const deviceMap = new Map(); // deviceCode -> deviceInfo
    for (const device of deviceList) {
      deviceMap.set(device.deviceCode, device);
      try {
        const res = await get(`/device/devicerealtime/${device.deviceCode}`, { silent }, 'device');
        if (res.code === 200 && res.data && res.data.deviceRealTime) {
          realtimeList.push({
            ...res.data.deviceRealTime,
            deviceName: device.deviceName,
            deviceCode: device.deviceCode,
            health: device.healthScore || 0
          });
        }
      } catch (error) {
        // silent
      }
    }

    if (realtimeList.length === 0) {
      return { params: this.getDefaultParams(), deviceLists: { running: [], alertStop: [], charging: [], discharging: [] } };
    }

    // 计算汇总参数
    let totalPower = 0, totalSoc = 0, totalTemperature = 0, totalHealth = 0;
    let voltageSum = 0, voltageCount = 0;
    let chargeCount = 0, dischargeCount = 0, standbyCount = 0;

    realtimeList.forEach(data => {
      totalPower += data.power || 0;
      totalSoc += (data.soc || 0) * 100; // 0-1 转百分比
      totalTemperature += data.temperature || 0;
      totalHealth += data.health || 0;

      if (data.voltage) {
        voltageSum += data.voltage;
        voltageCount++;
      }
      if (data.runningStatus === 1) chargeCount++;
      else if (data.runningStatus === 2) dischargeCount++;
      else standbyCount++;
    });

    const count = realtimeList.length;
    const avgSoc = totalSoc / count;
    const avgTemperature = totalTemperature / count;
    const avgVoltage = voltageCount > 0 ? voltageSum / voltageCount : 380;
    const frequency = 50.0 + (Math.random() - 0.5) * 0.2;

    let chargeState = 'standby';
    if (chargeCount > dischargeCount && chargeCount > standbyCount) chargeState = 'charging';
    else if (dischargeCount > chargeCount && dischargeCount > standbyCount) chargeState = 'discharging';

    const params = this.formatParams({
      frequency: parseFloat(frequency.toFixed(2)),
      power: parseFloat(totalPower.toFixed(1)),
      soc: parseInt(avgSoc),
      temperature: parseInt(avgTemperature),
      chargeState: chargeState
    });

    // 按4个类别分类设备
    const running = [];    // 正常运行 (status=1)
    const alertStop = [];  // 告警或停机 (status=2或3)
    const charging = [];   // 充电中 (runningStatus=1)
    const discharging = [];// 放电中 (runningStatus=2)

    realtimeList.forEach(data => {
      const item = {
        deviceCode: data.deviceCode,
        deviceName: data.deviceName || data.deviceCode,
        soc: Math.round((data.soc || 0) * 100),
        power: parseFloat((data.power || 0).toFixed(1)),
        temperature: parseInt(data.temperature || 0),
        runningStatus: data.runningStatus || 0,
        status: data.status || 1,
        health: data.health || 0,
        voltage: parseFloat((data.voltage || 0).toFixed(1))
      };

      // 正常运行: status=1(运行中)
      if (data.status === 1) running.push(item);
      // 告警/停机: status=2(停机) 或 status=3(告警)
      if (data.status === 2 || data.status === 3) alertStop.push(item);
      // 充电: runningStatus=1
      if (data.runningStatus === 1) charging.push(item);
      // 放电: runningStatus=2
      if (data.runningStatus === 2) discharging.push(item);
    });

    return {
      params,
      deviceLists: { running, alertStop, charging, discharging }
    };
  },

  /**
   * 获取默认参数
   */
  getDefaultParams() {
    return {
      frequency: 50.0,
      power: 0,
      soc: 0,
      temperature: 0,
      chargeState: '待机'
    };
  },

  /**
   * 格式化参数状态
   */
  formatParams(params) {
    const formatted = { ...params };

    if (params.frequency) {
      formatted.frequencyStatus = params.frequency >= 49.5 && params.frequency <= 50.5 ? 'normal' : 'warning';
      formatted.frequencyText = params.frequency >= 49.5 && params.frequency <= 50.5 ? '正常' : '异常';
    }

    if (params.power) {
      formatted.powerStatus = params.power > 300 ? 'warning' : 'normal';
      formatted.powerText = params.power > 300 ? '高负荷' : '正常';
    }

    if (params.soc) {
      formatted.socStatus = params.soc < 20 ? 'danger' : 'normal';
      formatted.socText = params.soc < 20 ? '低电量' : '正常';
    }

    if (params.temperature) {
      formatted.temperatureStatus = params.temperature > 45 ? 'danger' : 'normal';
      formatted.temperatureText = params.temperature > 45 ? '高温' : '正常';
    }

    if (params.chargeState) {
      const stateMap = {
        charging: '充电',
        discharging: '放电',
        standby: '待机'
      };
      formatted.chargeState = stateMap[params.chargeState] || '待机';
      formatted.chargeStateClass = params.chargeState || 'standby';
    }

    return formatted;
  },

  /**
   * 切换侧边栏显示/隐藏
   */
  onToggleSidebar() {
    this.setData({ sidebarVisible: !this.data.sidebarVisible });
  },

  /**
   * 侧边栏导航
   */
  onNavTo(e) {
    const page = e.currentTarget.dataset.page;
    const routes = {
      home: '/pages/ops/home/home',
      my: '/pages/ops/my/my',
      device: '/pages/ops/device/device',
      alert: '/pages/ops/alert/alert',
      report: '/pages/ops/report/report'
    };
    const url = routes[page];
    this.setData({ sidebarVisible: false });
    if (url && url !== '/pages/ops/home/home') {
      wx.navigateTo({ url });
    }
  },

  /**
   * 跳转到告警中心
   */
  onAlertTap(e) {
    const alert = e.currentTarget.dataset.alert;
    wx.navigateTo({
      url: `/pages/ops/alert/alert?alertId=${alert.id}&deviceName=${encodeURIComponent(alert.deviceName)}`
    });
  },

  /**
   * 跳转到设备列表
   */
  onViewAllDevices() {
    wx.navigateTo({
      url: '/pages/ops/device/device'
    });
  },

  /**
   * 跳转到设备详情
   */
  onDeviceTap(e) {
    const deviceCode = e.currentTarget.dataset.deviceCode;
    const { allDevices } = this.data;
    const device = allDevices.find(d => d.deviceCode === deviceCode);
    const deviceId = device ? device.id : '';
    wx.navigateTo({
      url: `/pages/ops/deviceDetail/deviceDetail?id=${deviceId}`
    });
  },

  /**
   * 展开/收起设备分类
   */
  onToggleSection(e) {
    const section = e.currentTarget.dataset.section;
    const expanded = !this.data.expandedSections[section];
    this.setData({
      [`expandedSections.${section}`]: expanded
    });
  },

  /**
   * 退出登录
   */
  onLogout() {
    wx.showModal({
      title: '确认退出',
      content: '确定要退出登录吗？',
      confirmColor: '#f5222d',
      success: (res) => {
        if (res.confirm) {
          app.logout();
        }
      }
    });
  }
});
