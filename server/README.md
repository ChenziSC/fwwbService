# 车辆路径规划与轨迹聚类算法后端（fwwbService）

`fwwbService` 是 2020 年中国大学生服务外包创新创业大赛参赛作品的 **Java 后端与核心算法服务**，实现多约束**车辆路径规划（VRP）启发式求解**与**车辆 GPS 轨迹分段聚类**两大核心能力，并为前端可视化平台 [fwwbWeb](https://github.com/ChenziSC/fwwbWeb) 提供算例管理、在线求解与历史结果查询接口。

> **项目状态说明**：本仓为 2020 年竞赛历史归档项目，基于早期 Java Web 技术栈（JDK 1.7 + Spring MVC 4 + MyBatis + Tomcat 7）构建，主要保留算法实现与接口工程供参考。

| 本仓直接提供 | 配套项目 / 运行方负责 |
| --- | --- |
| 多约束 VRP 求解算法（Power Voronoi + SPFA + 二次装载/负载均衡）、MDL 分段与 DBSCAN 轨迹聚类算法、HTTP/JSON 接口与算例文件管理 | 前端地图可视化与交互界面（见 [fwwbWeb](https://github.com/ChenziSC/fwwbWeb)）、本地 Servlet 容器（Tomcat 7）与测试算例数据准备 |

## 核心算法与能力

### 1. 多约束车辆路径规划（VRP，`compute/`）
- **核心策略**：结合 Power Voronoi Diagram 区域划分与 SPFA 最短路计算（`VrpSolutionImprove`），面向城市配送场景求解多车路径方案。
- **支持约束与扩展**：
  - 多车型配置（不同载重量、车辆成本、可用车数，对应 `carType`）；
  - 工时上限（`limitTime`）与行驶里程上限（`limitDistance`）约束；
  - 二次装载配送（`twiceStep` / `twiceLoadingTime`）与车辆负载均衡优化（`balanceStep` / `balancePlan`）。
- **离线基准测试入口**：`compute/Main.java` 内置针对 Golden 1998、Li 2005、Christofides 1979、Uchoa 2014 等经典 VRP 基准算例的本地调试入口。

### 2. 车辆轨迹分段与密度聚类（`compute2/`）
- **核心策略**：基于时间阈值切分车辆轨迹，使用 **MDL（最小描述长度）** 对折线进行特征分段，再通过 **DBSCAN** 密度聚类聚合相似线段并提取簇内代表轨迹（`representative`）。
- **可调参数**：轨迹切分时间阈值（`timeDiffLine`）、MDL 分段阈值（`mdlDiffVal`）、局部密度半径（`eps`）、聚类最小线段数（`minLinesCluster`）与代表轨迹最小重叠数（`minLinesRepresentative`）。

## 仓库分层

| 目录 / 文件 | 职责 |
| --- | --- |
| `src/main/java/compute/` | VRP 核心求解算法（`VrpSolutionImprove`、`SPFA`、`Matrix`、`ChargeData` 及离线基准测试 `Main`） |
| `src/main/java/compute2/` | 车辆轨迹分段与 DBSCAN 线段聚类、代表轨迹提取算法 |
| `src/main/java/controller/` | HTTP 接口入口：`VrpController`（路径规划）与 `ClusterController`（轨迹聚类） |
| `src/main/java/service/` | 算例文件读写、算法调度、计算结果持久化与历史记录管理 |
| `src/main/java/domain/` | 请求与领域模型定义（`Vrp`、`carType`、`Cluster`） |
| `src/main/resource/` | Spring / Spring MVC、数据库与 Log4j 配置 |
| `src/main/webapp/` | WAR 打包目录、内置依赖（如 `power-voronoi-diagram`）及演示页 `vrpDemo.html` |
| `pom.xml` | Maven 依赖与 Tomcat 7 插件构建配置 |

## 核心接口一览

### VRP 路径规划（`/VrpController`）

| 路径 | 方法 | 说明 |
| --- | --- | --- |
| `/VrpController/getVrpResult` | `POST` | 提交车型与约束参数，执行 VRP 求解并返回及缓存路径结果 |
| `/VrpController/uploadData` | `POST` | 上传 VRP 算例数据文件（`multipart/form-data`） |
| `/VrpController/getRouteData` | `POST` | 获取已上传的算例概览列表 |
| `/VrpController/getExampleNameArr` | `POST` | 获取可用算例名称列表 |
| `/VrpController/getPointData` | `POST` | 读取指定算例的节点坐标与点位信息 |
| `/VrpController/getVrpHistory` | `POST` | 查询指定算例的历史路径规划记录 |
| `/VrpController/deleteData` | `GET` | 删除指定算例数据 |

### 轨迹聚类（`/ClusterController`）

| 路径 | 方法 | 说明 |
| --- | --- | --- |
| `/ClusterController/getClusterResult` | `POST` | 提交轨迹聚类参数，返回聚类簇与代表轨迹结果 |
| `/ClusterController/uploadData` | `POST` | 上传车辆轨迹 CSV 数据文件 |
| `/ClusterController/getPathData` | `POST` | 获取已上传轨迹算例列表 |
| `/ClusterController/getExampleNameArr` | `POST` | 获取可用轨迹算例名称列表 |
| `/ClusterController/getPointData` | `POST` | 读取指定轨迹算例的点位数据 |
| `/ClusterController/deleteData` | `GET` | 删除指定轨迹算例文件 |

## 本地构建与运行

环境要求：**JDK 1.7+**、**Maven 3**、**Tomcat 7**（`pom.xml` 已配置 `tomcat7-maven-plugin`，默认端口 `8080`，上下文路径 `/fwwbService`）。

```bash
# 打包为 WAR（需先确保本地可解析 pom.xml 中的依赖与 jitpack 仓库）
mvn clean package

# 或使用内置 Tomcat 7 插件直接启动
mvn tomcat7:run
```

启动后服务默认监听 `http://localhost:8080/fwwbService/`，可直接与前端仓库 [fwwbWeb](https://github.com/ChenziSC/fwwbWeb) 联调。

> **注意**：`VrpService` 与 `ClusterService` 默认从 Tomcat `webapps/vrpData/` 与 `webapps/clusterData/` 目录读写算例及结果文件；离线运行 `compute/Main.java` 基准测试时需按本机路径调整算例目录。

## 关联仓库

- 前端可视化系统：[fwwbWeb](https://github.com/ChenziSC/fwwbWeb)（React + Ant Design + 高德地图）
