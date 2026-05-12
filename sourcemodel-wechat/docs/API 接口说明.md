# API 接口对接说明

## 基础配置

在 `utils/request.js` 中修改 `BASE_URL` 为实际后端接口地址：

```javascript
const BASE_URL = 'https://your-api-domain.com/api';
```

## 接口清单

### 认证相关
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /auth/login | 用户登录 |

### 运维人员接口（Operator）

#### 首页
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /ops/home/data | 获取首页数据（告警统计、实时参数、异常设备） |

#### 设备管理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /ops/devices | 获取设备列表 |
| GET | /ops/devices/:id | 获取设备详情 |
| POST | /ops/devices/:id/control | 设备远程控制 |

#### 告警管理
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /ops/alerts | 获取告警列表 |
| GET | /ops/alerts/:id | 获取告警详情 |
| POST | /ops/alerts/:id/confirm | 确认告警 |
| POST | /ops/alerts/:id/resolve | 解决告警 |

#### 报表
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /ops/report/last-time | 获取最近报告生成时间 |
| POST | /ops/report/export | 导出运维报告 |

### 商业运营人员接口（Manager）

#### 首页
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /mgr/home/revenue | 获取首页收益数据 |

#### 电价策略
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /mgr/price-strategies | 获取电价策略列表 |
| POST | /mgr/price-strategies | 添加电价策略 |
| POST | /mgr/price-strategies/:id | 更新电价策略 |
| DELETE | /mgr/price-strategies/:id | 删除电价策略 |
| POST | /mgr/price-strategies/:id/default | 设为默认策略 |

#### 充放电策略
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /mgr/charge-strategy | 获取充放电策略 |
| POST | /mgr/charge-strategy | 保存充放电策略 |

#### 收益统计
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /mgr/revenue | 获取收益数据 |

#### 报表导出
| 方法 | 路径 | 说明 |
|------|------|------|
| POST | /mgr/report/export | 导出收益分析报表 |

#### 设备排行
| 方法 | 路径 | 参数 | 说明 |
|------|------|--------|------|
| GET | /mgr/ranking | range: week\|month | 获取设备收益排行 |

#### 操作日志
| 方法 | 路径 | 说明 |
|------|------|------|
| GET | /mgr/logs | 获取操作日志列表 |

## 请求头说明

所有接口需要在 header 中携带：
- `Authorization: Bearer {token}` - 用户 token
- `X-Role: {role}` - 角色类型（operator / manager）

## 响应格式

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

## 错误处理

request.js 已包含基础错误处理：
- 401：未授权，自动跳转登录页
- 403：无权限，显示提示
- 404：资源不存在
- 500+：服务器错误

## Mock 数据

当前所有页面使用 mock 数据，对接时需：
1. 找到页面中的 `mockLoadData()` 或类似函数
2. 取消注释接口调用代码
3. 删除或注释掉 mock 数据代码

示例：
```javascript
// 修改前（mock）
await this.mockLoadData();

// 修改后（实际接口）
const res = await get('/ops/home/data');
this.setData({ stats: res.data.stats });
```
