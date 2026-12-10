# 车辆路径可视化系统前端（fwwbWeb）

`fwwbWeb` 是 2020 年中国大学生服务外包创新创业大赛参赛作品的 **Web 前端可视化演示平台**，基于 React、Ant Design 与高德地图（`react-amap`）构建，与后端算法服务 [fwwbService](https://github.com/ChenziSC/fwwbService) 配套使用，提供 VRP 算例管理、多约束参数配置、配送路线地图渲染与历史规划结果回溯。

> **项目状态说明**：本仓为 2020 年竞赛历史归档项目，基于早期前端技术栈（React 16 + Ant Design 3 + Webpack 4 + Babel 6）构建，保留完整交互代码与地图可视化实现供参考。

| 本仓直接提供 | 配套项目 / 运行方负责 |
| --- | --- |
| 算例数据管理页、多约束 VRP 参数配置表单、高德地图路径渲染与结果分析面板、历史结果对比展示，以及预留的轨迹聚类可视化组件 | 后端 VRP 求解与 DBSCAN 轨迹聚类接口（见 [fwwbService](https://github.com/ChenziSC/fwwbService)）、Node.js 历史兼容环境与有效高德地图 Key |

## 核心功能模块

1. **用例数据管理（`/routedata`）**：上传自定义 VRP 算例文件、查看已有算例概览与点位分布、删除算例数据。
2. **路径规划及可视化（`/compute`）**：
   - 支持配置多车型（载重量、成本、车数）、约束类型（限制工时 / 限制里程）、是否启用 SPFA 最短路、二次装载时间及负载均衡指数；
   - 调用后端 `VrpController/getVrpResult` 完成计算后，在高德地图上分段绘制各车辆配送路线，并在侧边面板展示耗时、车辆分配与历史规划记录。
3. **车辆轨迹聚合可视化（代码预留模块）**：仓库已包含轨迹算例管理（`PathData`）与 DBSCAN 聚类地图展示（`Cluster`、`ClusterMap`、`ResultClusterPanel`）组件，当前在 `app/components/app.jsx` 的侧边栏导航中处于注释隐藏状态，按需取消注释即可启用。

## 仓库分层

| 目录 / 文件 | 职责 |
| --- | --- |
| `app/components/app.jsx` | 应用主框架、侧边导航菜单与前端路由（`/routedata`、`/compute`） |
| `app/components/RouteData.jsx` / `InputRouteData.jsx` | VRP 算例列表管理与文件上传表单 |
| `app/components/Compute.jsx` / `UploadForm.jsx` / `InputCarType.jsx` | VRP 算法参数配置表单与动态多车型录入 |
| `app/components/CustomMap.jsx` / `ResultPanel.jsx` | 高德地图配送路线渲染与计算结果/历史记录展示面板 |
| `app/components/PathData.jsx` / `Cluster.jsx` / `ClusterMap.jsx` / `ResultClusterPanel.jsx` | 车辆轨迹聚类算例管理与聚类轨迹地图可视化组件（预留） |
| `app/js/api.js` / `app/js/config.js` | Axios 后端接口封装与服务端 `baseUrl` 配置 |
| `app/js/testData*.js` | 本地开发调试用的示例静态数据 |
| `webpack.config.js` | Webpack 4 开发服务器（端口 `3000`）与生产拆包配置 |

## 快速开始

> **环境提示**：由于依赖 Webpack 4 / Babel 6 / `node-sass` 同期生态，建议使用 **Node.js 12–14**（或配合 `nvm` 切换版本）安装与运行。

### 1. 配置后端服务地址

确认后端 [fwwbService](https://github.com/ChenziSC/fwwbService) 已启动后，在 [`app/js/config.js`](app/js/config.js) 中检查后端地址（默认指向本地 Tomcat 端口）：

```js
const baseUrl = 'http://localhost:8080/fwwbService/';
```

### 2. 安装依赖并启动

```bash
# 安装依赖
npm install

# 启动本地开发服务器（默认访问 http://localhost:3000）
npm start

# 构建生产包（输出至 dist/）
npm run build
```

## 技术栈

- **框架与路由**：React 16 + React Router 4
- **UI 与地图**：Ant Design 3 + 高德地图（`react-amap`）
- **网络与构建**：Axios + Webpack 4 + Babel 6

## 关联仓库

- 后端算法服务：[fwwbService](https://github.com/ChenziSC/fwwbService)（Spring MVC + VRP 启发式求解 + DBSCAN 轨迹聚类）
