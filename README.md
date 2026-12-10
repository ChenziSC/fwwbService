# 异构车队二次配送路径规划求解与可视化系统（hvrp-second-trip）

`hvrp-second-trip` 是 *IEEE Access* 论文 **《An Algorithm to Solve Heterogeneous Vehicle Routing Problem With Second Trip》** 及 2020 年中国大学生服务外包创新创业大赛作品的配套代码与可视化演示系统，整合了 **Java 启发式求解与轨迹聚类后端（`server/`）** 和 **React + 高德地图可视化前端（`web/`）**。

> **项目与合并说明**：本仓由原后端仓库 `fwwbService` 与原前端仓库 `fwwbWeb` 合并而来，完整保留了两端全部原始 Git 提交历史。项目为 2020–2021 年学术与竞赛历史归档仓库，基于早期技术栈（JDK 1.7 + Spring MVC 4 / React 16 + Webpack 4）构建，主要保留算法实现、基准算例入口与可视化工程供参考。

## 相关论文（Publication）

- **标题**：[An Algorithm to Solve Heterogeneous Vehicle Routing Problem With Second Trip](https://ieeexplore.ieee.org/document/9316300)
- **期刊**：*IEEE Access*, 2021
- **作者**：Penglin Li, Chen Zhi, Wei Li
- **DOI**：`10.1109/ACCESS.2021.3049510`

针对多车型异构车队（Heterogeneous Fleet）与允许返仓二次装载配送（Second Trip）的车辆路径规划问题，核心算法引入 **k 阶环形 Voronoi 邻域（k-ring shaped Voronoi neighbors）** 降低初始解构造复杂度，结合 **借入/借出（Borrow-In / Borrow-Out）邻域优化策略** 与面向二次配送的贪心车型分配策略，显著减少所需车辆总数并提升满载率。

## 仓库分层

| 目录 | 对应原仓库 | 核心职责与技术栈 | 详细文档 |
| --- | --- | --- | --- |
| [`server/`](server/) | `fwwbService` | **Java 求解与聚类后端**：Spring MVC 4 + MyBatis + Power Voronoi + SPFA，实现 HVRP 二次配送求解、MDL+DBSCAN 轨迹聚类及算例/历史结果 HTTP 接口 | [server/README.md](server/README.md) |
| [`web/`](web/) | `fwwbWeb` | **地图可视化前端**：React 16 + Ant Design 3 + 高德地图（`react-amap`），提供算例管理、多约束求解配置、配送路线渲染与历史对比 | [web/README.md](web/README.md) |

## 核心能力概览

1. **异构车队二次配送路径规划（`server/src/main/java/compute/`）**：
   - 支持多车型配置（载重、成本、可用车数）、工时/里程上限约束、二次装载时间、负载均衡优化及 SPFA 最短路；
   - `compute/Main.java` 内置针对 Golden 1998、Li 2005、Christofides 1979、Uchoa 2014 等经典 VRP 基准算例的离线调试入口。
2. **车辆轨迹分段与密度聚类（`server/src/main/java/compute2/`）**：
   - 基于时间阈值切分轨迹、MDL（最小描述长度）特征分段与 DBSCAN 线段聚类，提取簇内代表性行驶轨迹。
3. **在线参数调优与地图可视化（`web/app/components/`）**：
   - 支持上传/管理配送算例（`/routedata`）、可视化配置异构车型与二次配送参数并在高德地图上展示多车路线与历史求解记录（`/compute`）；
   - 代码内同时预留了轨迹聚类可视化组件（`PathData` / `Cluster` / `ClusterMap`）。

## 快速开始

> **环境提示**：由于为早期历史归档项目，后端需 **JDK 1.7+ / Maven 3 / Tomcat 7**，前端建议使用 **Node.js 12–14**（可配合 `nvm` 切换）。

### 1. 启动后端求解服务（`server/`）

```bash
cd server
# 打包为 WAR 或直接通过内置 Tomcat 7 插件运行（默认端口 8080，上下文路径 /fwwbService）
mvn tomcat7:run
```

### 2. 启动地图可视化前端（`web/`）

在 [`web/app/js/config.js`](web/app/js/config.js) 中确认后端地址指向 `http://localhost:8080/fwwbService/`，随后运行：

```bash
cd web
npm install
# 启动本地开发服务（默认访问 http://localhost:3000）
npm start
```

更多接口列表与前端模块细节请分别查看 [`server/README.md`](server/README.md) 与 [`web/README.md`](web/README.md)。
