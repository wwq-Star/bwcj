# 霸王茶姬订单数据分析系统 - 项目开发文档

## 1. 项目概述

### 1.1 项目简介
霸王茶姬订单数据分析系统是一个基于大数据技术栈的数据分析平台，用于对霸王茶姬门店订单数据进行清洗、存储、分析和可视化展示。系统采用分层数据仓库架构，实现从原始数据到分析报表的完整数据处理流程。

### 1.2 技术架构
- **前端**: Vue.js + Element UI
- **后端**: Spring Boot + MyBatis Plus
- **大数据处理**: Hadoop + MapReduce + Hive
- **数据存储**: HDFS + MySQL
- **数据同步**: Sqoop

### 1.3 系统模块
- 数据管理模块：订单数据的增删改查
- 数据分析模块：多维度数据统计分析
- 用户管理模块：用户权限管理
- 可视化展示模块：图表展示分析结果

## 2. 核心代码架构

### 2.1 整体架构

系统采用前后端分离架构，包含三个主要模块。这种分层架构设计将系统的不同职责清晰地划分开来，实现了关注点分离，提高了系统的可维护性和可扩展性。

**架构设计理念**：
- **前后端分离**：前端专注于用户界面和交互体验，后端专注于业务逻辑和数据处理，两者通过RESTful API进行通信，实现了技术栈的独立演进和部署。
- **分层处理**：将数据处理分为三个层次，从原始数据采集、清洗到最终分析展示，形成完整的数据处理链路。
- **技术选型**：每层选择最适合的技术栈，前端使用Vue.js提供丰富的交互体验，后端使用Spring Boot提供稳定的服务支撑，大数据层使用Hadoop生态处理海量数据。

**各层职责说明**：

```
┌─────────────────┐
│   前端展示层     │  Vue.js + Element UI
│  (Frontend)     │  负责用户界面展示、数据可视化、用户交互
└────────┬────────┘  提供友好的操作界面和直观的数据图表
         │ HTTP/REST API
         │ 通过HTTP协议调用后端API，获取JSON格式数据
┌────────▼────────┐
│   后端服务层     │  Spring Boot + MyBatis Plus
│  (Backend)     │  处理业务逻辑、数据查询、接口服务
└────────┬────────┘  提供RESTful API，连接前端和数据库
         │
         │ 数据同步和查询
┌────────▼────────┐
│   数据处理层     │  Hadoop + MapReduce + Hive
│  (BigData)     │  数据清洗、ETL处理、数据仓库管理
└─────────────────┘  处理海量数据，生成分析结果
```

**数据流向**：
1. **数据采集**：原始数据从数据源（和鲸社区）采集到HDFS存储
2. **数据清洗**：MapReduce程序对原始数据进行清洗和转换
3. **数据存储**：清洗后的数据存储到Hive数据仓库
4. **数据分析**：通过Hive SQL进行多维度聚合分析
5. **数据同步**：使用Sqoop将分析结果同步到MySQL
6. **数据展示**：后端API从MySQL查询数据，前端通过图表展示

**架构优势**：
- **可扩展性**：各层独立扩展，可以根据业务需求单独优化
- **可维护性**：清晰的层次结构，便于代码维护和问题排查
- **高性能**：大数据处理使用分布式计算，提高处理效率
- **灵活性**：前后端分离，支持多端接入和独立部署

### 2.2 代码层级结构

项目采用Maven多模块结构，将系统按照功能职责划分为三个独立的模块：后端模块（backend）、大数据处理模块（bigdata）和前端模块（frontend）。这种模块化设计使得每个模块可以独立开发、测试和部署，提高了开发效率和代码的可维护性。

**模块划分原则**：
- **职责单一**：每个模块专注于特定的功能领域，后端负责业务逻辑，大数据模块负责数据处理，前端负责用户界面。这种单一职责原则使得代码更加清晰，便于理解和维护。
- **技术隔离**：不同模块使用不同的技术栈，互不干扰，便于技术选型和升级。例如，后端使用Java和Spring Boot，大数据模块使用Hadoop生态，前端使用Vue.js，各模块技术栈独立演进。
- **依赖清晰**：模块之间的依赖关系明确，后端依赖大数据处理结果，前端依赖后端API。这种单向依赖关系避免了循环依赖，降低了系统复杂度。

**目录结构说明**：
- **后端模块（backend）**：采用标准的三层架构（Controller-Service-Mapper），代码组织清晰，便于团队协作开发。每个包都有明确的职责，controller处理HTTP请求，service实现业务逻辑，mapper进行数据访问。
- **大数据模块（bigdata）**：包含MapReduce数据清洗程序，采用单一类设计，所有清洗逻辑集中在一个类中，便于维护和调试。工具方法独立封装，提高代码复用性。
- **前端模块（frontend）**：采用组件化开发模式，views目录存放页面级组件，components目录存放可复用组件，utils目录存放工具函数。这种组织方式便于组件复用和代码维护。


项目核心层级关系如下：

```
bwcj-system/
│
├── backend/                          # 后端模块
│   └── src/main/java/org/example/springboot/
│       ├── SpringbootApplication.java    # 启动类
│       │
│       ├── controller/                  # 控制器层
│       │   ├── OrderController.java     # 订单管理接口
│       │   ├── StatisticsController.java # 统计分析接口
│       │   └── UserController.java      # 用户管理接口
│       │
│       ├── service/                      # 业务逻辑层
│       │   ├── OrderService.java        # 订单业务逻辑
│       │   ├── StatisticsService.java  # 统计业务逻辑
│       │   └── UserService.java        # 用户业务逻辑
│       │
│       ├── mapper/                      # 数据访问层
│       │   ├── OrderMapper.java        # 订单数据访问
│       │   ├── StatisticsMapper.java   # 统计数据访问
│       │   └── UserMapper.java         # 用户数据访问
│       │
│       ├── entity/                      # 实体类
│       │   ├── Order.java             # 订单实体
│       │   └── User.java              # 用户实体
│       │
│       └── config/                     # 配置类
│           ├── SecurityConfig.java    # 安全配置
│           └── MybatisPlusConfig.java  # MyBatis配置
│
├── bigdata/                          # 大数据处理模块
│   └── src/main/java/org/example/
│       └── DataCleanMapReduce.java    # MapReduce数据清洗程序
│           ├── main()                 # 主方法
│           ├── TextMapper             # Mapper内部类
│           │   └── map()              # 数据清洗逻辑
│           ├── getDayOfWeek()          # 提取星期几
│           ├── getHourOfDay()          # 提取小时
│           └── formatPrice()          # 格式化价格
│
└── frontend/                         # 前端模块
    └── src/
        ├── main.js                   # 入口文件
        ├── App.vue                    # 根组件
        │
        ├── views/                    # 页面视图
        │   ├── Login.vue             # 登录页
        │   ├── DataManager.vue      # 数据管理页
        │   └── analysis/             # 分析页面
        │       ├── AnalysisCityPrice.vue      # 城市金额分析
        │       ├── AnalysisRegionPrice.vue    # 区域金额分析
        │       ├── AnalysisStorePrice.vue     # 门店金额分析
        │       ├── AnalysisDailySales.vue    # 每天销量分析
        │       ├── AnalysisHourlySales.vue    # 小时销售分析
        │       ├── AnalysisCategoryCount.vue  # 渠道销量分析
        │       └── AnalysisProductHot.vue    # 产品热度分析
        │
        ├── components/               # 组件库
        │   ├── analysis/             # 分析组件
        │   │   ├── AnalysisChart.vue        # 图表组件
        │   │   ├── AnalysisDashboard.vue    # 仪表盘组件
        │   │   └── AnalysisFilter.vue      # 筛选组件
        │   │
        │   └── Chart/                # 图表组件
        │       ├── BarChart.vue             # 柱状图
        │       ├── LineChart.vue            # 折线图
        │       └── PieChart.vue             # 饼图
        │
        └── utils/                    # 工具函数
            └── request.js            # HTTP请求封装
```

### 2.3 核心架构说明

核心架构说明部分详细阐述了系统各层的设计模式和组件关系，帮助开发者理解系统的整体设计思路和实现方式。

#### 2.3.1 后端三层架构

后端采用经典的三层架构模式，这是企业级应用开发中最常用的架构模式之一。三层架构将应用程序分为表现层、业务逻辑层和数据访问层，实现了关注点分离和代码解耦。

**架构层次说明**：

```
Controller层 → Service层 → Mapper层 → Database
  (接口层)    (业务层)    (数据层)    (数据库)
```

- **Controller层（接口层）**：作为系统的入口，负责接收HTTP请求、参数验证、调用Service层方法、返回响应结果。Controller层不包含业务逻辑，只负责请求的转发和响应的封装。这种设计使得接口层保持轻量，便于接口的测试和维护。

- **Service层（业务层）**：系统的核心层，包含所有的业务逻辑处理。Service层接收Controller层的调用，执行业务规则、数据校验、事务管理等操作，然后调用Mapper层进行数据访问。业务逻辑集中在Service层，便于业务规则的统一管理和修改。

- **Mapper层（数据访问层）**：负责与数据库的交互，执行SQL查询、数据映射等操作。Mapper层使用MyBatis Plus框架，简化了数据库操作，支持动态SQL和复杂查询。数据访问逻辑与业务逻辑分离，便于数据库的优化和迁移。

- **Database（数据库）**：MySQL数据库存储业务数据，通过索引优化查询性能，支持事务处理保证数据一致性。

**三层架构的优势**：
- **职责清晰**：每层都有明确的职责，便于代码组织和维护
- **松耦合**：层与层之间通过接口交互，降低耦合度
- **易测试**：可以针对每一层进行独立的单元测试
- **可扩展**：可以在不影响其他层的情况下扩展某一层的功能

#### 2.3.2 MapReduce程序结构

MapReduce是Hadoop生态系统中的核心计算框架，用于处理大规模数据集的并行计算。本系统的MapReduce程序专门用于数据清洗，将ODS层的原始数据转换为DWD层的清洗后数据。

**程序结构说明**：

```
DataCleanMapReduce
    ├── main()           # 任务配置和提交
    └── TextMapper       # 数据清洗逻辑
        └── map()         # 核心处理逻辑
```

- **main()方法**：MapReduce任务的入口点，负责配置Hadoop作业参数、设置输入输出路径、指定Mapper类、提交任务到Hadoop集群。main方法中配置了作业的基本信息，如输入路径、输出路径、Mapper类等，然后调用`job.waitForCompletion(true)`提交任务并等待完成。

- **TextMapper内部类**：继承自Hadoop的Mapper类，实现数据清洗的核心逻辑。TextMapper是一个内部类，封装了所有的数据清洗逻辑，包括数据解析、过滤、转换等操作。

- **map()方法**：MapReduce的核心方法，对输入的每一行数据执行清洗操作。map方法接收一行CSV数据，解析为字段数组，过滤异常数据，提取时间维度，格式化金额，最后输出清洗后的数据。map方法会被Hadoop框架并行调用，实现分布式数据处理。

**MapReduce处理特点**：
- **分布式处理**：数据被分割到多个节点并行处理，提高处理效率
- **容错性**：Hadoop框架自动处理节点故障，保证任务完成
- **可扩展性**：可以通过增加节点来提高处理能力
- **数据本地性**：尽量在数据所在节点进行计算，减少网络传输

#### 2.3.3 前端组件架构

前端采用Vue.js的组件化开发模式，将页面拆分为多个可复用的组件，通过组件组合构建完整的应用。这种组件化架构提高了代码的复用性和可维护性。

**组件层级关系**：

```
App.vue
    └── Router-View
        ├── 数据管理页面
        └── 分析页面
            ├── AnalysisFilter    # 数据筛选
            └── AnalysisChart     # 图表展示
                └── Chart组件     # 具体图表类型
```

- **App.vue（根组件）**：应用的入口组件，包含路由视图（Router-View），负责整个应用的布局和路由管理。App.vue通常包含导航栏、侧边栏等全局组件。

- **Router-View（路由视图）**：Vue Router提供的组件，根据当前路由路径渲染对应的页面组件。当用户访问不同的URL时，Router-View会动态加载对应的页面组件。

- **数据管理页面**：用于管理订单数据的页面，提供数据的增删改查功能。该页面包含数据列表、搜索筛选、分页等功能组件。

- **分析页面**：数据分析的核心页面，包含多个分析维度的展示。分析页面由多个子组件组成：
  - **AnalysisFilter（数据筛选组件）**：提供数据筛选功能，用户可以按省份、时间等条件筛选数据。筛选组件将筛选条件传递给父组件，触发数据重新加载。
  - **AnalysisChart（图表展示组件）**：封装了图表展示的逻辑，接收数据并渲染图表。该组件是一个通用组件，可以配置不同的图表类型和数据源。
  - **Chart组件（具体图表类型）**：具体的图表组件，如BarChart（柱状图）、LineChart（折线图）、PieChart（饼图）等。每个图表组件封装了ECharts的配置和渲染逻辑。

**组件化架构的优势**：
- **代码复用**：组件可以在多个页面中复用，减少重复代码
- **易于维护**：每个组件职责单一，便于维护和修改
- **团队协作**：不同开发者可以并行开发不同的组件
- **性能优化**：可以针对单个组件进行性能优化

### 2.2 后端代码架构

后端采用经典的三层架构模式：**Controller → Service → Mapper**

#### 2.2.1 Controller层（控制器层）

**作用**: 接收HTTP请求，处理请求参数，调用Service层业务逻辑，返回响应结果。Controller层是系统与外部交互的入口，负责处理所有的HTTP请求，但不包含业务逻辑，只负责请求的转发和响应的封装。

**核心类**:
- `OrderController`: 订单数据管理接口
  - 提供订单的增删改查、分页查询、批量删除等RESTful API
  - 支持按省份、城市、门店、产品等条件筛选查询
  
- `StatisticsController`: 统计分析接口
  - 提供7种统计分析API：城市金额、区域金额、门店排名、每天销量、小时销售、渠道销量、产品热度
  - 支持按省份参数进行数据筛选

- `UserController`: 用户管理接口
  - 提供用户登录、注册、信息查询、密码修改等功能

#### 2.2.2 Service层（业务逻辑层）

**作用**: 实现业务逻辑处理，调用Mapper层进行数据访问，处理业务异常和日志记录。Service层是系统的核心业务层，包含所有的业务规则和数据处理逻辑，是Controller层和Mapper层之间的桥梁。

**核心类**:
- `OrderService`: 订单业务逻辑
  - 实现订单的创建、更新、删除、查询等业务逻辑
  - 提供分页查询、统计信息计算等功能
  - 包含异常处理和日志记录

- `StatisticsService`: 统计分析业务逻辑
  - 调用Mapper层获取统计数据
  - 处理省份参数的多选逻辑（支持逗号分隔的多个省份）
  - 提供7种统计分析业务方法

- `UserService`: 用户业务逻辑
  - 实现用户认证、授权、密码加密等功能
  - 集成Spring Security进行安全控制


#### 2.2.3 Mapper层（数据访问层）

**作用**: 通过MyBatis Plus进行数据库操作，执行SQL查询，映射实体对象。

**核心接口**:
- `OrderMapper`: 订单数据访问
  - 继承MyBatis Plus的BaseMapper，提供基础CRUD操作
  - 自定义SQL查询方法（如getTop10Orders）

- `StatisticsMapper`: 统计数据访问
  - 通过XML映射文件定义复杂统计SQL
  - 支持多维度聚合查询和条件筛选

**技术特点**:
- 使用MyBatis Plus简化CRUD操作
- 支持动态SQL和复杂查询
- 自动映射实体对象

### 2.3 大数据处理代码架构

#### 2.3.1 MapReduce数据清洗程序

**类名**: `DataCleanMapReduce`

**作用**: 对ODS层原始数据进行清洗和转换，输出到DWD层。

**核心组件**:

1. **主程序（main方法）**
   - 配置Hadoop作业参数
   - 设置输入输出路径
   - 提交MapReduce任务到集群

2. **Mapper类（TextMapper）**
   - **数据过滤**: 跳过CSV表头，过滤异常数据（包含负号、数量为0）
   - **数据转换**: 
     - 提取星期几（dayOfWeek）
     - 提取小时（hourOfDay）
     - 格式化价格（保留两位小数）
   - **数据输出**: 将清洗后的数据写入HDFS

3. **工具方法**:
   - `getDayOfWeek()`: 从订单日期提取星期几
   - `getHourOfDay()`: 从订单日期提取小时
   - `formatPrice()`: 格式化金额为两位小数
   - `checkFileExist()`: 检查并删除已存在的输出目录

**代码执行流程详解**:

1. **任务初始化阶段**：
   - 设置Hadoop用户名，确保有足够的权限访问HDFS
   - 创建Configuration对象，加载Hadoop配置
   - 检查并清理输出目录，避免任务失败

2. **作业配置阶段**：
   - 创建Job对象，配置MapReduce作业
   - 设置Mapper类，指定数据清洗逻辑
   - 设置输入输出路径，指定数据来源和去向
   - 设置输出键值类型，定义输出格式

3. **任务提交阶段**：
   - 调用waitForCompletion提交任务到YARN集群
   - Hadoop框架将任务分发到各个节点执行
   - 等待所有任务完成并返回结果

4. **数据清洗阶段（Map阶段）**：
   - Hadoop框架读取HDFS文件，按行分割数据
   - 每个Map任务处理一部分数据（数据分片）
   - 对每一行数据执行map方法，进行清洗处理
   - 将清洗后的数据写入HDFS输出路径

5. **数据输出阶段**：
   - 所有Map任务完成后，数据写入DWD层HDFS路径
   - 输出文件格式为CSV，可以直接被Hive外部表读取

### 2.4 前端代码架构

#### 2.4.1 整体架构

前端采用Vue.js框架，使用Element UI组件库，采用组件化开发模式。

**技术栈**:
- Vue.js 2.x
- Element UI
- Vue Router（路由管理）
- Vuex（状态管理）
- Axios（HTTP请求）

#### 2.4.2 核心组件

**分析组件（analysis目录）**:
- `AnalysisChart.vue`: 图表展示组件
  - 封装ECharts图表配置和渲染逻辑
  - 支持多种图表类型（柱状图、折线图、饼图等）

- `AnalysisDashboard.vue`: 分析仪表盘
  - 整合多个分析图表
  - 提供数据筛选和配置功能

- `AnalysisFilter.vue`: 数据筛选组件
  - 提供省份、时间等筛选条件
  - 支持多选和动态查询

- `AnalysisTemplate.vue`: 分析模板组件
  - 提供统一的分析页面模板
  - 封装通用的分析功能

**图表组件（Chart目录）**:
- 提供多种图表类型组件：柱状图、折线图、饼图、地图、雷达图等
- 每个组件封装对应的ECharts配置

#### 2.4.3 数据请求

**API请求封装** (`utils/request.js`):
- 统一封装HTTP请求
- 添加请求拦截器和响应拦截器
- 处理token认证和错误处理

**前端代码设计要点**：
- **异步请求**：使用async/await处理异步请求，代码更清晰易读
- **错误处理**：使用try-catch捕获异常，给用户友好的错误提示
- **数据转换**：将后端返回的数据转换为前端需要的格式，如ECharts图表数据
- **响应式更新**：数据更新后自动更新图表，实现响应式数据绑定
- **用户体验**：使用Element UI的$message组件显示成功或错误消息

### 2.5 代码作用总结

| 模块 | 核心类/组件 | 主要作用 |
|------|------------|---------|
| **后端Controller** | OrderController | 提供订单数据管理的RESTful API接口 |
| | StatisticsController | 提供统计分析数据的API接口 |
| **后端Service** | OrderService | 实现订单业务逻辑，处理数据操作 |
| | StatisticsService | 实现统计分析业务逻辑，处理数据聚合 |
| **后端Mapper** | OrderMapper | 数据库访问，执行SQL查询 |
| | StatisticsMapper | 执行复杂统计SQL查询 |
| **大数据处理** | DataCleanMapReduce | MapReduce数据清洗，ODS→DWD转换 |
| | TextMapper | 实现数据过滤、转换、格式化逻辑 |
| **前端组件** | AnalysisChart | 图表数据可视化展示 |
| | AnalysisDashboard | 分析仪表盘整合 |
| | AnalysisFilter | 数据筛选和条件配置 |

## 3. 数据仓库分层设计

### 2.1 分层架构
系统采用经典的数据仓库三层架构：
- **ODS层（Operational Data Store）**: 原始数据层，存储未加工的原始数据
- **DWD层（Data Warehouse Detail）**: 数据仓库明细层，存储清洗后的明细数据
- **ADS层（Application Data Service）**: 应用数据服务层，存储面向应用的分析结果数据

### 2.2 数据流转流程

系统完整的数据流转过程如下所示，从原始数据采集到最终前端展示的完整链路：

```
和鲸社区数据集 → 数据采集 → ODS层 → MapReduce数据清洗 → DWD层 → Hive SQL聚合分析 → ADS层 → Sqoop导出 → MySQL → 前端展示
```

## 4. 数据采集

### 3.1 数据来源

本项目使用的数据来源于**和鲸社区（Heywhale）平台**上的霸王茶姬订单数据集。

**数据平台**: 和鲸社区（Heywhale）  
**数据集名称**: 霸王茶姬订单数据集  
**数据格式**: CSV文件  
**数据内容**: 包含霸王茶姬门店的订单明细数据，涵盖日期、地区、门店、产品、订单信息、购买渠道、销售数量和金额等字段

### 3.2 数据采集方式

1. **数据获取**
   - 从和鲸社区平台下载霸王茶姬订单数据集
   - 数据集为CSV格式文件，包含表头信息

2. **数据预处理**
   - 检查数据文件完整性
   - 验证数据格式是否符合要求
   - 确保数据文件编码为UTF-8

3. **数据上传**
   - 将下载的CSV数据文件上传到HDFS的ODS层目录
   - 数据文件路径：`/user/hive/warehouse/ods.db/data.csv`

### 3.3 数据特点

- **数据规模**: 包含大量订单记录，涵盖多个省份、城市和门店
- **时间跨度**: 数据包含不同日期的订单信息
- **数据维度**: 包含地理位置（省/市/区）、门店、产品、订单、渠道等多维度信息
- **数据质量**: 原始数据可能存在异常值，需要通过数据清洗进行处理

## 5. ODS层（原始数据层）

### 3.1 表结构设计

#### 3.1.1 ODS层Hive表

在Hive中创建ODS层数据库和外部表，用于存储原始订单数据。外部表直接关联HDFS上的数据文件，无需将数据导入Hive仓库。

执行以下SQL语句创建ODS层表结构：

```sql
-- 创建ODS层数据库
CREATE DATABASE IF NOT EXISTS ods;

-- 创建ODS层外部表
CREATE EXTERNAL TABLE ods.ods_bwcj_info (
  day string COMMENT '日期',
  province string COMMENT '省份',
  city string COMMENT '城市',
  region string COMMENT '区县',
  store string COMMENT '门店名称',
  product string COMMENT '产品名称',
  order_id string COMMENT '订单ID',
  order_date string COMMENT '订单日期时间',
  category string COMMENT '购买渠道（饿了么|美团|小程序|堂食）',
  count int COMMENT '产品售卖数量',
  price decimal(10,2) COMMENT '产品售卖金额（人民币元）'
)
ROW FORMAT DELIMITED
FIELDS TERMINATED BY ','
STORED AS TEXTFILE
LOCATION '/user/hive/warehouse/ods.db/ods_bwcj_info'
TBLPROPERTIES ('skip.header.line.count'='1');
```

#### 3.1.2 数据导入说明

原始CSV数据文件需要上传到HDFS的ODS层目录。MapReduce程序从 `/user/hive/warehouse/ods.db/data.csv` 读取数据，因此需要确保数据文件在该路径下。

### 3.2 数据字段说明

| 字段名 | 类型 | 说明 | 示例 |
|--------|------|------|------|
| day | string | 日期，格式：yyyyMMdd | 20231111 |
| province | string | 省份名称 | 甘肃 |
| city | string | 城市名称 | 张掖 |
| region | string | 区县名称 | 甘州 |
| store | string | 门店名称 | 张掖甘州国际**店 |
| product | string | 产品名称 | 多肉葡萄 |
| order_id | string | 订单ID | 1723334*****936768 |
| order_date | string | 订单日期时间，格式：yyyy-MM-dd HH:mm:ss | 2023-11-11 21:37:34 |
| category | string | 购买渠道 | 堂食 |
| count | int | 产品售卖数量 | 155 |
| price | decimal(10,2) | 产品售卖金额（人民币元） | 1867.14 |

## 6. DWD层（数据仓库明细层）

### 4.1 表结构设计

#### 4.1.1 DWD层Hive表

在Hive中创建DWD层数据库和外部表，用于存储经过MapReduce清洗后的明细数据。该表包含清洗后的完整字段，包括提取的星期几和小时信息。

执行以下SQL语句创建DWD层表结构：

```sql
-- 创建DWD层数据库
CREATE DATABASE IF NOT EXISTS dwd;

-- 创建DWD层外部表SQL详解
-- DWD层存储经过MapReduce清洗后的明细数据
-- 相比ODS层，增加了dayOfWeek（星期几）和hourOfDay（小时）两个时间维度字段
-- 金额字段从price改为formatPrice，表示已经格式化处理
CREATE EXTERNAL TABLE dwd.dwd_bwcj_info (
  day string COMMENT '日期',                    -- 日期字段，与ODS层保持一致
  province string COMMENT '省份',              -- 省份字段，与ODS层保持一致
  city string COMMENT '城市',                  -- 城市字段，与ODS层保持一致
  region string COMMENT '区县',                -- 区县字段，与ODS层保持一致
  store string COMMENT '门店名称',              -- 门店字段，与ODS层保持一致
  product string COMMENT '产品名称',            -- 产品字段，与ODS层保持一致
  orderId string COMMENT '订单ID',             -- 订单ID，注意字段名从order_id改为orderId（驼峰命名）
  orderDate string COMMENT '订单日期时间',     -- 订单日期，字段名从order_date改为orderDate
  dayOfWeek string COMMENT '星期几',            -- 新增字段：星期几，从orderDate中提取
                                                -- 值如"星期1"、"星期2"等，用于分析一周中的销售规律
  hourOfDay string COMMENT '小时（0-23）',      -- 新增字段：小时，从orderDate中提取
                                                -- 值如"0"、"21"等，用于分析一天中的销售高峰时段
  category string COMMENT '购买渠道',           -- 购买渠道，与ODS层保持一致
  count int COMMENT '产品售卖数量',             -- 数量字段，与ODS层保持一致
  formatPrice decimal(10,2) COMMENT '格式化后的金额'  -- 金额字段，已格式化为两位小数
                                                       -- 相比ODS层的price，已经过格式化处理
)
ROW FORMAT DELIMITED                          -- 行格式：分隔符格式
FIELDS TERMINATED BY ','                      -- 字段分隔符：逗号
STORED AS TEXTFILE                            -- 存储格式：文本文件
LOCATION '/user/hive/warehouse/dwd.db/dwd_bwcj_info';  -- HDFS存储路径
                                                -- MapReduce程序会将清洗后的数据输出到此路径
                                                -- 外部表直接读取此路径下的数据文件
```

### 4.2 数据清洗逻辑

#### 4.2.1 MapReduce清洗程序
数据清洗通过 `DataCleanMapReduce` 程序完成，主要处理逻辑：

1. **数据过滤**：
   - 跳过CSV文件表头（第一行）
   - 过滤包含负号（"-"）的数量或价格数据
   - 过滤数量为0的数据

2. **数据转换**：
   - 从订单日期中提取星期几（dayOfWeek）
   - 从订单日期中提取小时（hourOfDay）
   - 格式化价格，保留两位小数（formatPrice）

3. **输出字段顺序**：
   ```
   day, province, city, region, store, product, orderId, orderDate, 
   dayOfWeek, hourOfDay, category, count, formatPrice
   ```

#### 4.2.2 MapReduce任务说明

MapReduce程序 `DataCleanMapReduce` 用于执行数据清洗任务，该任务会从ODS层读取数据，经过清洗处理后输出到DWD层。

### 4.3 MySQL表结构

在MySQL数据库中创建订单明细表，用于存储从Hive DWD层导出的清洗后数据。该表包含主键ID和必要的索引以优化查询性能。

执行以下SQL语句创建MySQL表结构：

```sql
-- 创建订单明细表
CREATE TABLE dwd_bwcj_info (
  id int NOT NULL AUTO_INCREMENT COMMENT '主键ID',
  day varchar(64) COMMENT '日期',
  province varchar(64) COMMENT '省份',
  city varchar(64) COMMENT '城市',
  region varchar(64) COMMENT '区县',
  store varchar(64) COMMENT '门店名称',
  product varchar(64) COMMENT '产品名称',
  order_id varchar(64) COMMENT '订单ID',
  order_date varchar(64) COMMENT '订单日期时间',
  day_week varchar(64) COMMENT '星期几',
  hour_day varchar(64) COMMENT '小时',
  category varchar(64) COMMENT '购买渠道',
  count int COMMENT '产品售卖数量',
  price decimal(10,2) COMMENT '金额',
  PRIMARY KEY (`id`),
  KEY `idx_province` (`province`),
  KEY `idx_city` (`city`),
  KEY `idx_order_date` (`order_date`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='订单明细表';
```

#### 4.3.2 Sqoop导出说明

使用Sqoop将Hive DWD层的数据导出到MySQL数据库。Sqoop会将HDFS上的数据文件读取并插入到MySQL表中。

Sqoop导出配置参数：
- 连接信息：`jdbc:mysql://hadoop:3306/xm_bwcj_db?useUnicode=true&characterEncoding=utf-8`
- 目标表：`dwd_bwcj_info`
- 导出目录：`/user/hive/warehouse/dwd.db/dwd_bwcj_info`
- 字段分隔符：`,`
- 导出字段：`day,province,city,region,store,product,order_id,order_date,day_week,hour_day,category,count,price`

## 7. ADS层（应用数据服务层）

ADS层（Application Data Service，应用数据服务层）是数据仓库的最上层，面向具体的业务应用场景。该层存储的是经过多维度聚合分析后的结果数据，直接服务于前端的数据展示和业务分析需求。

**ADS层设计理念**：
- **面向应用**：ADS层的数据结构设计直接对应前端的分析需求，减少前端的数据处理工作
- **预聚合**：在数据仓库层面完成复杂的聚合计算，提高查询性能
- **多维度分析**：支持按不同维度（城市、区域、门店、时间、渠道、产品等）进行数据分析
- **快速响应**：预计算的结果数据可以快速响应前端的查询请求，提升用户体验

**数据分析维度说明**：
系统提供了7个核心分析维度，每个维度都从不同角度分析业务数据，帮助管理者全面了解业务状况：
1. **城市金额分析**：按省份和城市维度分析销售金额，了解不同城市的销售表现
2. **区域金额分析**：按省份和区域维度分析销售金额，了解区域销售分布
3. **门店金额排名**：按门店维度分析销售金额，识别高价值门店
4. **每天销量分析**：按星期几维度分析销量，了解一周中的销售规律
5. **小时销售分析**：按小时维度分析销量，了解一天中的销售高峰时段
6. **渠道销量分析**：按购买渠道维度分析销量，了解不同渠道的销售贡献
7. **产品热度分析**：按产品维度分析销量，了解热门产品和产品受欢迎程度

**数据生成流程**：
1. 从DWD层读取清洗后的明细数据
2. 使用Hive SQL的GROUP BY和聚合函数（SUM、COUNT等）进行数据聚合
3. 将聚合结果存储到ADS层的对应分析表中
4. 通过Sqoop将分析结果同步到MySQL，供后端API查询使用

### 5.1 城市金额分析表

城市金额分析表用于分析不同城市的销售金额情况，帮助管理者了解各城市的销售贡献和区域销售分布。该分析维度对于制定区域营销策略、资源配置和业务拓展具有重要参考价值。

**分析价值**：
- **区域对比**：可以对比不同城市的销售金额，识别高价值城市和潜力城市
- **资源配置**：根据城市销售表现，合理配置营销资源和人力
- **业务拓展**：识别销售表现好的城市，为业务拓展提供数据支持
- **市场洞察**：了解不同城市的消费能力和市场潜力

#### 5.1.1 Hive表结构

在Hive中创建城市金额分析表，用于存储按省份和城市聚合的销售金额数据。该表通过GROUP BY聚合DWD层数据生成，使用SUM函数对每个城市的所有订单金额进行汇总。

执行以下SQL语句创建表并导入数据：

```sql
-- 创建ADS层数据库（如果不存在）
CREATE DATABASE IF NOT EXISTS ads;

-- 创建城市金额分析表
CREATE TABLE ads.ads_city_price_info(
  province string COMMENT '省份',
  city string COMMENT '城市',
  price decimal(10,2) COMMENT '总金额'
)
ROW FORMAT DELIMITED
FIELDS TERMINATED BY ','
STORED AS TEXTFILE;

-- 数据导入
-- 数据导入SQL详解
-- INSERT OVERWRITE: 覆盖插入模式，如果表中已有数据则先删除再插入
-- 这样可以保证每次执行都是最新的分析结果，避免数据重复
INSERT OVERWRITE TABLE ads.ads_city_price_info 
SELECT 
    province,           -- 省份字段，从DWD层明细表直接选择
    city,               -- 城市字段，从DWD层明细表直接选择
    SUM(formatPrice) as price  -- 使用SUM聚合函数对金额进行求和
                               -- formatPrice是DWD层已经格式化好的金额字段（decimal类型）
                               -- as price 给聚合结果起别名，便于后续查询使用
FROM dwd.dwd_bwcj_info  -- 从DWD层明细表查询数据
                        -- dwd.dwd_bwcj_info包含所有清洗后的订单明细数据
GROUP BY province, city; -- 按省份和城市进行分组
                         -- 相同省份和城市的记录会聚合成一条
                         -- 这样可以得到每个城市的销售总金额
                         -- 例如：甘肃省张掖市的所有订单金额会汇总成一条记录
```

#### 5.1.2 MySQL表结构

在MySQL数据库中创建城市金额分析表，用于存储从Hive导出的城市销售金额统计数据。

执行以下SQL语句创建MySQL表结构：

```sql
CREATE TABLE ads_city_price_info(
  province varchar(64) COMMENT '省份',
  city varchar(64) COMMENT '城市',
  price decimal(10,2) COMMENT '总金额',
  KEY `idx_province` (`province`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='城市金额分析表';
```

#### 5.1.3 Sqoop导出说明

使用Sqoop将Hive ADS层的城市金额分析数据导出到MySQL数据库。

Sqoop导出配置参数：
- 连接信息：`jdbc:mysql://hadoop:3306/xm_bwcj_db?useUnicode=true&characterEncoding=utf-8`
- 目标表：`ads_city_price_info`
- 导出目录：`/user/hive/warehouse/ads.db/ads_city_price_info`
- 字段分隔符：`,`
- 导出字段：`province,city,price`

### 5.2 区域金额分析表

区域金额分析表用于分析不同区域的销售金额情况，区域是比城市更细粒度的地理划分。该分析维度可以帮助管理者了解更精细的区域销售分布，识别高价值区域和需要重点关注的区域。

**分析价值**：
- **精细化管理**：在 city 维度基础上，进一步细化到区域，实现更精细的销售管理
- **区域优化**：识别销售表现好的区域，分析其成功因素，推广到其他区域
- **资源配置**：根据区域销售表现，优化门店布局和资源配置
- **市场细分**：了解不同区域的消费特征，制定差异化的营销策略

#### 5.2.1 Hive表结构

在Hive中创建区域金额分析表，用于存储按省份和区域聚合的销售金额数据。该表通过GROUP BY按省份和区域进行分组，使用SUM函数汇总每个区域的销售金额。

执行以下SQL语句创建表并导入数据：

```sql
CREATE TABLE ads.ads_region_price_info(
  province string COMMENT '省份',
  region string COMMENT '区域',
  price decimal(10,2) COMMENT '总金额'
)
ROW FORMAT DELIMITED
FIELDS TERMINATED BY ','
STORED AS TEXTFILE;

INSERT OVERWRITE TABLE ads.ads_region_price_info 
SELECT province, region, SUM(formatPrice) as price 
FROM dwd.dwd_bwcj_info 
GROUP BY province, region;
```

#### 5.2.2 MySQL表结构

在MySQL数据库中创建区域金额分析表，用于存储从Hive导出的区域销售金额统计数据。

执行以下SQL语句创建MySQL表结构：

```sql
CREATE TABLE ads_region_price_info(
  province varchar(64) COMMENT '省份',
  region varchar(64) COMMENT '区域',
  price decimal(10,2) COMMENT '总金额',
  KEY `idx_province` (`province`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='区域金额分析表';
```

#### 5.2.3 Sqoop导出说明

使用Sqoop将Hive ADS层的区域金额分析数据导出到MySQL数据库。

Sqoop导出配置参数：
- 连接信息：`jdbc:mysql://hadoop:3306/xm_bwcj_db?useUnicode=true&characterEncoding=utf-8`
- 目标表：`ads_region_price_info`
- 导出目录：`/user/hive/warehouse/ads.db/ads_region_price_info`
- 字段分隔符：`,`
- 导出字段：`province,region,price`

### 5.3 门店金额排名表

门店金额排名表用于分析不同门店的销售金额情况，并可以进行门店销售排名。该分析维度对于门店管理、绩效考核和门店优化具有重要价值。

**分析价值**：
- **门店排名**：可以按销售金额对门店进行排名，识别明星门店和需要改进的门店
- **绩效评估**：为门店绩效考核提供数据支持，激励门店提升销售业绩
- **经验总结**：分析高销售门店的成功经验，推广到其他门店
- **门店优化**：识别低销售门店，分析原因并制定改进措施
- **资源配置**：根据门店销售表现，合理配置资源和制定营销策略

#### 5.3.1 Hive表结构

在Hive中创建门店金额排名表，用于存储按省份和门店聚合的销售金额数据，可用于门店销售排名分析。该表通过GROUP BY按省份和门店进行分组，使用SUM函数汇总每个门店的销售金额，便于进行门店排名和对比分析。

执行以下SQL语句创建表并导入数据：

```sql
CREATE TABLE ads.ads_store_price_info(
  province string COMMENT '省份',
  store string COMMENT '门店',
  price decimal(10,2) COMMENT '总金额'
)
ROW FORMAT DELIMITED
FIELDS TERMINATED BY ','
STORED AS TEXTFILE;

INSERT OVERWRITE TABLE ads.ads_store_price_info
SELECT province, store, SUM(formatPrice) as price 
FROM dwd.dwd_bwcj_info 
GROUP BY province, store;
```

#### 5.3.2 MySQL表结构

在MySQL数据库中创建门店金额排名表，用于存储从Hive导出的门店销售金额统计数据。

执行以下SQL语句创建MySQL表结构：

```sql
CREATE TABLE ads_store_price_info(
  province varchar(64) COMMENT '省份',
  store varchar(64) COMMENT '门店',
  price decimal(10,2) COMMENT '总金额',
  KEY `idx_province` (`province`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='门店金额排名表';
```

#### 5.3.3 Sqoop导出说明

使用Sqoop将Hive ADS层的门店金额排名数据导出到MySQL数据库。

Sqoop导出配置参数：
- 连接信息：`jdbc:mysql://hadoop:3306/xm_bwcj_db?useUnicode=true&characterEncoding=utf-8`
- 目标表：`ads_store_price_info`
- 导出目录：`/user/hive/warehouse/ads.db/ads_store_price_info`
- 字段分隔符：`,`
- 导出字段：`province,store,price`

### 5.4 每天销量分析表

每天销量分析表用于分析一周中不同日期的销量情况，帮助管理者了解一周中的销售规律和周期性特征。该分析维度对于制定营销策略、人员排班和库存管理具有重要参考价值。

**分析价值**：
- **销售规律**：了解一周中哪些天销量高，哪些天销量低，识别销售规律
- **营销策略**：在销量较低的日子制定促销活动，提升整体销量
- **人员排班**：根据每天的销量情况，合理安排人员，提高运营效率
- **库存管理**：根据每天的销量规律，优化库存配置，避免缺货或积压
- **周期性分析**：识别销售周期性特征，为长期业务规划提供数据支持

**时间维度说明**：
该分析表使用星期几（dayOfWeek）作为时间维度，将订单日期转换为星期几（星期1到星期7），然后按星期几进行聚合分析。这样可以清晰地看出周一到周日的销量差异。

#### 5.4.1 Hive表结构

在Hive中创建每天销量分析表，用于存储按省份和星期几聚合的销量数据，用于分析一周中每天的销售情况。该表通过GROUP BY按省份和星期几进行分组，使用SUM函数汇总每个星期几的销量，便于分析一周中的销售规律。

执行以下SQL语句创建表并导入数据：

```sql
CREATE TABLE ads.ads_day_cnt_info(
  province string COMMENT '省份',
  day string COMMENT '星期几',
  cnt int COMMENT '销量'
)
ROW FORMAT DELIMITED
FIELDS TERMINATED BY ','
STORED AS TEXTFILE;

INSERT OVERWRITE TABLE ads.ads_day_cnt_info
SELECT province, dayOfWeek, SUM(count) as cnt 
FROM dwd.dwd_bwcj_info 
GROUP BY province, dayOfWeek;
```

#### 5.4.2 MySQL表结构

在MySQL数据库中创建每天销量分析表，用于存储从Hive导出的每天销量统计数据。

执行以下SQL语句创建MySQL表结构：

```sql
CREATE TABLE ads_day_cnt_info(
  province varchar(64) COMMENT '省份',
  day int COMMENT '星期几（1-7）',
  cnt int COMMENT '销量',
  KEY `idx_province` (`province`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每天销量分析表';
```

**注意**: MySQL表中day字段为int类型，需要将Hive中的星期几字符串转换为数字。

#### 5.4.3 Sqoop导出说明

使用Sqoop将Hive ADS层的每天销量分析数据导出到MySQL数据库。

Sqoop导出配置参数：
- 连接信息：`jdbc:mysql://hadoop:3306/xm_bwcj_db?useUnicode=true&characterEncoding=utf-8`
- 目标表：`ads_day_cnt_info`
- 导出目录：`/user/hive/warehouse/ads.db/ads_day_cnt_info`
- 字段分隔符：`,`
- 导出字段：`province,day,cnt`

### 5.5 小时销售分析表

小时销售分析表用于分析一天中不同时段的销量情况，帮助管理者了解一天中的销售高峰时段和低谷时段。该分析维度对于优化营业时间、人员排班和营销活动时间安排具有重要价值。

**分析价值**：
- **高峰识别**：识别一天中的销售高峰时段，在这些时段加强服务和营销
- **低谷优化**：识别销售低谷时段，制定针对性的促销活动提升销量
- **人员排班**：根据各时段的销量情况，合理安排人员，高峰期增加人手，低谷期减少人力成本
- **营业时间**：根据各时段的销售情况，优化营业时间，提高运营效率
- **营销时机**：选择在销售高峰时段进行重点营销，提高营销效果

**时间维度说明**：
该分析表使用小时（hourOfDay）作为时间维度，从订单日期时间中提取小时（0-23），然后按小时进行聚合分析。这样可以清晰地看出一天24小时中不同时段的销量分布。

#### 5.5.1 Hive表结构

在Hive中创建小时销售分析表，用于存储按省份和小时聚合的销量数据，用于分析一天中不同时段的销售情况。该表通过GROUP BY按省份和小时进行分组，使用SUM函数汇总每个小时的销量，便于分析一天中的销售时段分布。

执行以下SQL语句创建表并导入数据：

```sql
CREATE TABLE ads.ads_hour_cnt_info(
  province string COMMENT '省份',
  hour string COMMENT '小时',
  cnt int COMMENT '销量'
)
ROW FORMAT DELIMITED
FIELDS TERMINATED BY ','
STORED AS TEXTFILE;

INSERT OVERWRITE TABLE ads.ads_hour_cnt_info
SELECT province, hourOfDay, SUM(count) as cnt 
FROM dwd.dwd_bwcj_info 
GROUP BY province, hourOfDay;
```

#### 5.5.2 MySQL表结构

在MySQL数据库中创建小时销售分析表，用于存储从Hive导出的小时销量统计数据。

执行以下SQL语句创建MySQL表结构：

```sql
CREATE TABLE ads_hour_cnt_info(
  province varchar(64) COMMENT '省份',
  hour varchar(64) COMMENT '小时（0-23）',
  cnt int COMMENT '销量',
  KEY `idx_province` (`province`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='小时销售分析表';
```

#### 5.5.3 Sqoop导出说明

使用Sqoop将Hive ADS层的小时销售分析数据导出到MySQL数据库。

Sqoop导出配置参数：
- 连接信息：`jdbc:mysql://hadoop:3306/xm_bwcj_db?useUnicode=true&characterEncoding=utf-8`
- 目标表：`ads_hour_cnt_info`
- 导出目录：`/user/hive/warehouse/ads.db/ads_hour_cnt_info`
- 字段分隔符：`,`
- 导出字段：`province,hour,cnt`

### 5.6 渠道销量分析表

渠道销量分析表用于分析不同购买渠道的销量情况，帮助管理者了解各渠道的销售贡献和渠道表现。该分析维度对于渠道管理、渠道优化和渠道策略制定具有重要价值。

**分析价值**：
- **渠道对比**：对比不同渠道（饿了么、美团、小程序、堂食）的销量，了解各渠道的销售贡献
- **渠道优化**：识别表现好的渠道，加大投入；识别表现差的渠道，分析原因并改进
- **渠道策略**：根据各渠道的销售表现，制定差异化的渠道营销策略
- **资源配置**：根据渠道销量情况，合理配置渠道资源和营销预算
- **渠道拓展**：识别高价值渠道，为渠道拓展提供数据支持

**渠道类型说明**：
系统支持四种购买渠道的分析：
- **饿了么**：通过饿了么平台下单的订单
- **美团**：通过美团平台下单的订单
- **小程序**：通过微信小程序下单的订单
- **堂食**：在门店直接消费的订单

#### 5.6.1 Hive表结构

在Hive中创建渠道销量分析表，用于存储按省份和购买渠道聚合的销量数据，用于分析不同渠道的销售情况。该表通过GROUP BY按省份和渠道进行分组，使用SUM函数汇总每个渠道的销量，便于分析各渠道的销售贡献和表现。

执行以下SQL语句创建表并导入数据：

```sql
CREATE TABLE ads.ads_category_cnt_info(
  province string COMMENT '省份',
  category string COMMENT '渠道',
  cnt int COMMENT '销量'
)
ROW FORMAT DELIMITED
FIELDS TERMINATED BY ','
STORED AS TEXTFILE;

INSERT OVERWRITE TABLE ads.ads_category_cnt_info
SELECT province, category, SUM(count) as cnt 
FROM dwd.dwd_bwcj_info 
GROUP BY province, category;
```

#### 5.6.2 MySQL表结构

在MySQL数据库中创建渠道销量分析表，用于存储从Hive导出的渠道销量统计数据。

执行以下SQL语句创建MySQL表结构：

```sql
CREATE TABLE ads_category_cnt_info(
  province varchar(64) COMMENT '省份',
  category varchar(64) COMMENT '渠道',
  cnt int COMMENT '销量',
  KEY `idx_province` (`province`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='渠道销量分析表';
```

#### 5.6.3 Sqoop导出说明

使用Sqoop将Hive ADS层的渠道销量分析数据导出到MySQL数据库。

Sqoop导出配置参数：
- 连接信息：`jdbc:mysql://hadoop:3306/xm_bwcj_db?useUnicode=true&characterEncoding=utf-8`
- 目标表：`ads_category_cnt_info`
- 导出目录：`/user/hive/warehouse/ads.db/ads_category_cnt_info`
- 字段分隔符：`,`
- 导出字段：`province,category,cnt`

### 5.7 产品热度分析表

产品热度分析表用于分析不同产品的销量情况，帮助管理者了解产品的受欢迎程度和销售表现。该分析维度对于产品管理、产品优化和产品策略制定具有重要价值。

**分析价值**：
- **产品排名**：可以按销量对产品进行排名，识别热门产品和滞销产品
- **产品优化**：分析热门产品的特点，为产品开发和优化提供参考
- **库存管理**：根据产品销量情况，优化库存配置，热门产品增加库存，滞销产品减少库存
- **营销策略**：针对不同热度的产品制定差异化的营销策略
- **产品组合**：根据产品热度，优化产品组合，提高整体销售
- **新品推广**：识别产品热度趋势，为新品推广提供数据支持

**产品分析维度**：
该分析表可以按省份和产品两个维度进行分析：
- **省份维度**：了解不同省份的产品偏好，制定区域化的产品策略
- **产品维度**：了解各产品的整体销售表现，识别明星产品和潜力产品

#### 5.7.1 Hive表结构

在Hive中创建产品热度分析表，用于存储按省份和产品聚合的销量数据，用于分析不同产品的受欢迎程度。该表通过GROUP BY按省份和产品进行分组，使用SUM函数汇总每个产品的销量，便于进行产品排名和热度分析。

执行以下SQL语句创建表并导入数据：

```sql
CREATE TABLE ads.ads_product_hot_info(
  province string COMMENT '省份',
  product string COMMENT '产品',
  cnt int COMMENT '销量'
)
ROW FORMAT DELIMITED
FIELDS TERMINATED BY ','
STORED AS TEXTFILE;

INSERT OVERWRITE TABLE ads.ads_product_hot_info
SELECT province, product, SUM(count) as cnt 
FROM dwd.dwd_bwcj_info 
GROUP BY province, product;
```

#### 5.7.2 MySQL表结构

在MySQL数据库中创建产品热度分析表，用于存储从Hive导出的产品销量统计数据。

执行以下SQL语句创建MySQL表结构：

```sql
CREATE TABLE ads_product_hot_info(
  province varchar(64) COMMENT '省份',
  product varchar(64) COMMENT '产品',
  cnt int COMMENT '销量',
  KEY `idx_province` (`province`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='产品热度分析表';
```

#### 5.7.3 Sqoop导出说明

使用Sqoop将Hive ADS层的产品热度分析数据导出到MySQL数据库。

Sqoop导出配置参数：
- 连接信息：`jdbc:mysql://hadoop:3306/xm_bwcj_db?useUnicode=true&characterEncoding=utf-8`
- 目标表：`ads_product_hot_info`
- 导出目录：`/user/hive/warehouse/ads.db/ads_product_hot_info`
- 字段分隔符：`,`
- 导出字段：`province,product,cnt`

## 8. 数据流程说明

### 6.1 完整数据处理流程

1. **数据采集**
   - 从和鲸社区平台获取霸王茶姬订单数据集
   - 将CSV数据文件上传到HDFS的ODS层目录

2. **数据清洗（ODS → DWD）**
   - 执行MapReduce程序进行数据清洗
   - 过滤异常数据
   - 提取和转换字段（星期几、小时、格式化价格）
   - 输出到DWD层

3. **数据聚合（DWD → ADS）**
   - 使用Hive SQL对DWD层数据进行多维度聚合分析
   - 生成7个分析结果表

4. **数据导出（Hive → MySQL）**
   - 使用Sqoop将Hive表数据导出到MySQL
   - 供后端API和前端展示使用

## 9. 项目部署说明

### 7.1 环境要求

- **JDK**: 1.8+
- **Hadoop**: 3.x
- **Hive**: 3.x
- **MySQL**: 5.7+
- **Sqoop**: 1.4.7+

### 7.2 数据库初始化

1. **创建MySQL数据库**

   首先在MySQL中创建项目数据库，使用utf8mb4字符集以支持中文数据。

   执行以下SQL语句：

   ```sql
   CREATE DATABASE IF NOT EXISTS xm_bwcj_db 
   DEFAULT CHARACTER SET utf8mb4 
   COLLATE utf8mb4_unicode_ci;
   ```

2. **执行建表SQL**
   - 按照本文档第6章和第7章提供的MySQL表结构创建所有表

### 7.3 Hive初始化

1. **创建数据库**

   在Hive中创建三个数据库，分别对应数据仓库的三层架构。

   执行以下SQL语句：

   ```sql
   CREATE DATABASE IF NOT EXISTS ods;
   CREATE DATABASE IF NOT EXISTS dwd;
   CREATE DATABASE IF NOT EXISTS ads;
   ```

2. **创建表结构**
   - 按照本文档第5、6、7章提供的Hive SQL创建所有表

### 7.4 后端部署

1. **配置数据库连接**
   - 修改 `backend/src/main/resources/application.properties`
   - 配置MySQL连接信息

2. **项目部署**
   - 使用Maven编译打包后端项目，生成可执行的JAR文件
   - 启动Spring Boot后端服务，默认端口为1234

### 7.5 前端部署

1. **项目部署**
   - 安装前端项目所需的Node.js依赖包
   - 开发环境：启动前端开发服务器，支持热更新，通常运行在 http://localhost:8080
   - 生产环境：打包前端项目，生成生产环境可部署的静态文件，生成的文件在dist目录

### 7.6 大数据处理部署

1. **MapReduce程序部署**
   - 使用Maven编译打包大数据处理项目，生成MapReduce程序的JAR文件

2. **数据准备**
   - 将本地CSV数据文件上传到HDFS的ODS层目录 `/user/hive/warehouse/ods.db/data.csv`，供MapReduce程序读取

3. **数据清洗**
   - 提交MapReduce任务到Hadoop集群执行数据清洗处理
   - 输入路径：`/user/hive/warehouse/ods.db/data.csv`
   - 输出路径：`/user/hive/warehouse/dwd.db/dwd_bwcj_info`

## 10. API接口说明

### 8.1 订单管理接口

- **查询订单列表**: `GET /api/order/list`
- **创建订单**: `POST /api/order/create`
- **更新订单**: `PUT /api/order/update/{id}`
- **删除订单**: `DELETE /api/order/delete/{id}`

### 8.2 统计分析接口

- **城市金额分析**: `GET /api/statistics/cityPrice`
- **区域金额分析**: `GET /api/statistics/regionPrice`
- **门店金额排名**: `GET /api/statistics/storePrice`
- **每天销量分析**: `GET /api/statistics/dayCount`
- **小时销售分析**: `GET /api/statistics/hourCount`
- **渠道销量分析**: `GET /api/statistics/categoryCount`
- **产品热度分析**: `GET /api/statistics/productHot`

## 11. 注意事项

1. **数据格式要求**
   - CSV文件必须包含表头
   - 字段分隔符为逗号（,）
   - 日期格式：yyyyMMdd
   - 时间格式：yyyy-MM-dd HH:mm:ss

2. **数据清洗规则**
   - 自动过滤包含负号的数量或价格
   - 自动过滤数量为0的记录
   - 价格自动格式化为两位小数

3. **性能优化建议**
   - 对MySQL表添加适当的索引
   - 定期清理历史数据
   - 使用分区表优化Hive查询性能

4. **数据同步**
   - 建议使用定时任务自动执行数据同步
   - 导出前先清空目标表或使用覆盖模式

## 12. 附录

### 10.1 数据字典

详见各层表结构设计章节。

### 10.2 常见问题

1. **MapReduce任务失败**
   - 检查HDFS路径是否正确
   - 检查数据文件格式是否正确
   - 查看YARN日志排查问题

2. **Sqoop导出失败**
   - 检查MySQL连接信息
   - 检查表结构是否匹配
   - 检查Hive表数据是否存在

3. **前端图表不显示**
   - 检查后端API是否正常
   - 检查数据格式是否正确
   - 查看浏览器控制台错误信息

---
