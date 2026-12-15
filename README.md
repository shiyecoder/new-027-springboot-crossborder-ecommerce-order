# 基于SpringBoot+Vue的跨境电商多店铺订单与报关管理系统

**项目编号** `NEW-027`  
**技术栈** Spring Boot / Vue / MySQL

需要源码、SQL 或配套资料，请通过[领取说明](https://github.com/shiyecoder/project-showcase/blob/main/GET-PROJECT.md)里的微信或抖音联系，发送「领取项目 NEW-027，基于SpringBoot+Vue的跨境电商多店铺订单与报关管理系统」。具体材料以回复为准。

## 项目简介

聚合多平台订单，统一处理发货、退款与客服工单，按目的国规则自动生成报关资料，物流轨迹统一回传，汇率与成本自动核算毛利。

跨境卖家在亚马逊、Shopee、TikTok 多平台开店，订单分散在各个后台，客服要来回切换。报关资料靠人工整理，一个订单的品名、HS 编码、申报价值填错就可能被扣关。

#### 适用角色

- **运营**　多店铺管理、订单处理、选品与定价。
- **报关员**　生成与审核报关资料。
- **财务**　汇率核算、毛利分析、对账。

#### 核心功能

**多店订单**

- **店铺授权**　OAuth 或密钥绑定，过期提醒。
- **订单同步**　定时拉取 + 手动补拉。
- **统一视图**　按国家、状态、店铺筛选。

**报关管理**

- **品名库**　中英文品名与 HS 编码映射。
- **批量生成**　按订单自动填充申报要素。
- **审核**　报关员复核后导出 PDF。

**客服与财务**

- **毛利核算**　按汇率与头程运费计算单均毛利。
- **对账**　平台结算单与系统订单核对差异。

#### 业务流程与规则

**核心业务流程**

绑定各平台店铺，通过接口或文件同步订单。订单统一进入待处理池，按目的国与仓库分拣。生成报关资料（品名、HS 编码、申报价值）。发货并回传物流单号，轨迹自动同步。客服处理退款与纠纷，状态回写平台。按汇率与成本核算每单毛利，月度汇总。

**关键业务规则**

报关单未审核通过不可发货。申报价值不得低于平台成交价的 60%，防止低报。同一运单号不可重复绑定到不同订单。退款工单关闭前，订单不可标记完成。

#### 系统设计

- **分层约定**　Controller 只做参数校验与协议转换，业务规则全部落在 Service，Mapper 只负责数据访问。跨表事务在 Service 层用 @Transactional 声明，禁止在 Controller 中开启事务。

#### 业务数据

- **平台店铺**　相关记录包括平台、店铺名、平台卖家 ID、站点国家、未授权、已授权、已过期。
- **统一订单**　相关记录包括平台订单号、店铺、买家、目的国、订单金额、币种、待处理、已发货、已签收、退款中、已退款。
- **报关资料**　相关记录包括订单、报关单号、HS 编码、申报价值、中文品名、英文品名、重量 kg。
- **物流单**　相关记录包括订单、承运商、运单号、发货时间、最新轨迹、轨迹更新时间。
- **客服工单**　相关记录包括关联订单、咨询、退款、纠纷、物流异常、问题描述、处理人、处理结果、待处理、处理中、已关闭。

#### 技术栈与数据关联

案例采用 Spring Boot、MyBatis-Plus、Vue 3、Element Plus 和 MySQL。前端按角色提供操作页面、详情和查询入口，后端集中处理数据校验和业务状态，数据库保存流程各阶段产生的记录。阅读项目时可以先用平台店铺、统一订单、报关资料定位核心数据，再对照页面操作前后的记录变化。查看业务页面时，可以把当前状态、提交人和处理结果放在一起核对。同一条记录从办理页面进入汇总查询之后，可以继续按对应业务条件回查详情，便于解释统计结果来自哪些操作。

## 界面截图

[![项目界面 1](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/01.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/01.jpg)
[![项目界面 2](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/02.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/02.jpg)

[![项目界面 3](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/03.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/03.jpg)
[![项目界面 4](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/04.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/04.jpg)

[![项目界面 5](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/05.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/05.jpg)
[![项目界面 6](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/06.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/06.jpg)

[![项目界面 7](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/07.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/07.jpg)
[![项目界面 8](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/08.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/08.jpg)

[![项目界面 9](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/09.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/09.jpg)
[![项目界面 10](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/10.jpg)](https://raw.githubusercontent.com/shiyecoder/project-showcase/5ad9983a76d435fe94f93edc072fbd6611e673f4/assets/project-details/new-027/10.jpg)

### 功能要点

- 多店订单

- 报关管理

- 客服与财务

### 演示视频

原项目包含演示视频。联系时发送「领取项目 NEW-027」，可一并询问对应视频。

[返回项目总目录](https://github.com/shiyecoder/project-showcase)
