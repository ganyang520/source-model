# 中小型储能模组商业运营小程序

一个完整的微信小程序项目，用于中小型储能模组的商业运营和设备运维管理。

## 项目结构

```
sourcemodel-wechat/
├── app.js                 # 小程序入口文件
├── app.json               # 小程序配置
├── app.wxss               # 全局样式
├── project.config.json    # 项目配置
├── sitemap.json           #  sitemap 配置
├── images/                # 图片资源
│   └── tab/              # TabBar 图标
├── pages/                 # 页面目录
│   ├── login/            # 登录页面
│   ├── ops/              # 运维人员模块
│   │   ├── home/         # 运维首页
│   │   ├── device/       # 设备列表
│   │   ├── deviceDetail/ # 设备详情
│   │   ├── alert/        # 告警中心
│   │   │   └── detail/   # 告警详情
│   │   ├── report/       # 运维报表
│   │   └── my/           # 运维人员我的
│   └── mgr/              # 商业运营人员模块
│       ├── home/         # 运营首页
│       ├── priceStrategy/# 电价策略
│       ├── chargeStrategy/# 充放电策略
│       ├── revenue/      # 收益统计
│       ├── report/       # 商业报表导出
│       ├── ranking/      # 设备收益排行
│       ├── log/          # 商业日志
│       └── my/           # 商业运营我的
└── utils/                 # 工具函数
    └── request.js        # 网络请求封装
```

## 角色说明

### 运维人员（Operator）
- 关注设备监控、告警处理与运维管理
- TabBar：首页、设备、告警、我的

### 商业运营人员（Manager）
- 关注收益、策略与商业报表
- TabBar：首页、电价策略、收益报表、我的

## 快速开始

1. 打开微信开发者工具
2. 导入项目（选择本项目目录）
3. 在 `project.config.json` 中修改 `appid` 为您的小程序 AppID
4. 准备 TabBar 图标文件（放入 `images/tab/` 目录）
5. 编译运行

## 测试账号

- 运维人员：admin / 123456
- 商业运营：manager / 123456

## 接口对接

所有接口调用位置均已标注 `// TODO: 调用后端接口` 注释，请根据实际后端 API 进行修改。

基础请求封装在 `utils/request.js` 中，支持：
- 自动携带 token 和角色头（Authorization, X-Role）
- 请求拦截器（错误处理、loading 可选）
- GET/POST/PUT/DELETE快捷方法

## 注意事项

1. TabBar 图标需要自行准备，参考 `images/tab/README.md`
2. 当前使用 mock 数据，实际使用需对接后端接口
3. 商业运营人员的 TabBar 需要使用自定义 tabBar 功能（因微信小程序 tabBar 为全局配置）

## 技术栈

- 微信小程序原生框架
- 原生 WXML/WXSS/JavaScript
- 无第三方 UI 库依赖
