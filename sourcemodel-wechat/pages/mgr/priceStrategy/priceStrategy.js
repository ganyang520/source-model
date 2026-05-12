// pages/mgr/priceStrategy/priceStrategy.js
const app = getApp();
const { get, post, put, del } = require('../../../utils/request.js');
const { checkAuth } = require('../../../utils/auth.js');

const PERIOD_TYPE_MAP = {
  peak: '峰时段',
  flat: '平时段',
  valley: '谷时段'
};

const PERIOD_TAG_MAP = {
  peak: '峰',
  flat: '平',
  valley: '谷'
};

function getNowPeriodText() {
  const h = new Date().getHours();
  // Simplified: match against common peak/flat/valley hour ranges
  if ((h >= 8 && h < 12) || (h >= 17 && h < 21)) return 'peak';
  if (h >= 23 || h < 7) return 'valley';
  return 'flat';
}

Page({
  data: {
    strategyList: [],
    summaryList: [],
    currentPeriod: null,
    showModal: false,
    editingId: null,
    periodOptions: ['峰时段', '平时段', '谷时段'],
    periodTypeMap: ['peak', 'flat', 'valley'],
    form: {
      periodIndex: 0,
      startTime: '00:00',
      endTime: '00:00',
      price: ''
    }
  },

  onLoad() {
    if (!checkAuth()) return;
    this.loadData();
  },

  onShow() {
    this.loadData();
  },

  async loadData() {
    try {
      const res = await get('/priceStrategy/listAll', {}, 'device');
      if (res.code === 200 && res.data && res.data.strategyList) {
        const strategyList = res.data.strategyList.map(item => ({
          id: item.id,
          periodType: item.periodType,
          periodText: PERIOD_TYPE_MAP[item.periodType] || item.periodType,
          startTime: item.startTime,
          endTime: item.endTime,
          price: String(item.price),
          isDefault: item.isDefault === 1
        }));
        this.setData({
          strategyList,
          summaryList: buildSummary(strategyList),
          currentPeriod: findCurrentPeriod(strategyList)
        });
      }
    } catch (error) {
      console.error('加载电价策略失败:', error);
      wx.showToast({ title: '加载失败', icon: 'none' });
    }
  },

  addStrategy() {
    this.setData({
      showModal: true,
      editingId: null,
      form: { periodIndex: 0, startTime: '00:00', endTime: '00:00', price: '' }
    });
  },

  editStrategy(e) {
    const id = e.currentTarget.dataset.id;
    const item = this.data.strategyList.find(s => s.id === id);
    if (!item) return;

    const periodIndex = this.data.periodTypeMap.indexOf(item.periodType);
    this.setData({
      showModal: true,
      editingId: id,
      form: {
        periodIndex: periodIndex >= 0 ? periodIndex : 0,
        startTime: item.startTime,
        endTime: item.endTime,
        price: item.price
      }
    });
  },

  deleteStrategy(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认删除',
      content: '确定要删除该电价策略吗？',
      confirmColor: '#f5222d',
      success: async (res) => {
        if (res.confirm) {
          try {
            const apiRes = await del(`/priceStrategy/delete/${id}`, {}, 'device');
            if (apiRes.code === 200) {
              wx.showToast({ title: '已删除', icon: 'success' });
              this.loadData();
            } else {
              wx.showToast({ title: apiRes.message || '删除失败', icon: 'none' });
            }
          } catch (error) {
            console.error('删除失败:', error);
            wx.showToast({ title: '网络错误', icon: 'none' });
          }
        }
      }
    });
  },

  setDefault(e) {
    const id = e.currentTarget.dataset.id;
    wx.showModal({
      title: '确认设置',
      content: '确定要将该策略设为默认吗？',
      confirmColor: '#1890ff',
      success: async (res) => {
        if (res.confirm) {
          try {
            const apiRes = await put(`/priceStrategy/setDefault/${id}`, {}, 'device');
            if (apiRes.code === 200) {
              wx.showToast({ title: '已设为默认', icon: 'success' });
              this.loadData();
            } else {
              wx.showToast({ title: apiRes.message || '设置失败', icon: 'none' });
            }
          } catch (error) {
            console.error('设置默认失败:', error);
            wx.showToast({ title: '网络错误', icon: 'none' });
          }
        }
      }
    });
  },

  preventClose() {},

  closeModal() {
    this.setData({ showModal: false, editingId: null });
  },

  onPeriodChange(e) {
    this.setData({ 'form.periodIndex': parseInt(e.detail.value) });
  },
  onStartTimeChange(e) {
    this.setData({ 'form.startTime': e.detail.value });
  },
  onEndTimeChange(e) {
    this.setData({ 'form.endTime': e.detail.value });
  },
  onPriceInput(e) {
    this.setData({ 'form.price': e.detail.value });
  },

  async saveStrategy() {
    const { form, editingId, periodTypeMap } = this.data;

    if (!form.price || parseFloat(form.price) <= 0) {
      wx.showToast({ title: '请输入有效电价', icon: 'none' });
      return;
    }

    const periodIndex = parseInt(form.periodIndex);
    const payload = {
      id: editingId || null,
      periodType: periodTypeMap[periodIndex],
      startTime: form.startTime,
      endTime: form.endTime,
      price: parseFloat(form.price)
    };

    try {
      let apiRes;
      if (editingId) {
        apiRes = await put('/priceStrategy/update', { data: payload }, 'device');
      } else {
        apiRes = await post('/priceStrategy/add', { data: payload }, 'device');
      }

      if (apiRes.code === 200) {
        wx.showToast({ title: editingId ? '已更新' : '已添加', icon: 'success' });
        this.closeModal();
        this.loadData();
      } else {
        wx.showToast({ title: apiRes.message || '保存失败', icon: 'none' });
      }
    } catch (error) {
      console.error('保存失败:', error);
      wx.showToast({ title: '网络错误', icon: 'none' });
    }
  },

  goBack() {
    const pages = getCurrentPages();
    if (pages.length > 1) {
      wx.navigateBack();
    } else {
      wx.redirectTo({ url: '/pages/mgr/home/home' });
    }
  },

  goBackHome() {
    wx.redirectTo({ url: '/pages/mgr/home/home' });
  }
});

/**
 * Build summary list grouped by periodType from strategy list.
 */
function buildSummary(strategyList) {
  const grouped = {};
  strategyList.forEach(s => {
    if (!grouped[s.periodType]) {
      grouped[s.periodType] = { prices: [], ranges: [] };
    }
    grouped[s.periodType].prices.push(parseFloat(s.price));
    grouped[s.periodType].ranges.push(s.startTime + '-' + s.endTime);
  });

  const order = ['peak', 'flat', 'valley'];
  return order
    .filter(type => grouped[type])
    .map(type => {
      const g = grouped[type];
      const avg = g.prices.reduce((a, b) => a + b, 0) / g.prices.length;
      return {
        periodType: type,
        tag: PERIOD_TAG_MAP[type],
        avgPrice: avg.toFixed(2),
        ranges: g.ranges
      };
    });
}

/**
 * Find the current period's price from strategy list.
 */
function findCurrentPeriod(strategyList) {
  const nowType = getNowPeriodText();
  const matched = strategyList.filter(s => s.periodType === nowType);
  if (matched.length === 0) return null;
  const avgPrice = matched.reduce((sum, s) => sum + parseFloat(s.price), 0) / matched.length;
  return {
    text: PERIOD_TYPE_MAP[nowType],
    price: avgPrice.toFixed(2)
  };
}
