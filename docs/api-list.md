# REST 接口清单

> 来源：扫描 `server/skillhub-app/src/main/java/com/iflytek/skillhub` 下所有 `@RestController` 的 Spring MVC mapping 注解。
> 说明：同时暴露 `/api/v1` 与 `/api/web` 的门户路径会在同一行列出；`ApiResponse<T>` 的统一响应结构为 `{ code, msg, data, timestamp, requestId }`，`PageResponse<T>` 的分页结构为 `{ items, total, page, size }`。

## 统计

- Controller 数：40
- 方法级接口数：161
- 展开后的完整路径数：247
- 分组：基础 API、认证与账户 API、兼容层 API、CLI 原生 API、门户业务 API、后台管理 API

## 基础 API

### HealthController

提供健康检查相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/health` | 查询健康检查数据。 | 无显式业务入参 | `ApiResponse<MessageResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

## 认证与账户 API

### AccountMergeController

提供账号合并相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| POST | `/api/v1/account/merge/confirm` | 触发账号合并操作。 | 认证主体:principal `PlatformPrincipal`<br>Body:request `ConfirmMergeRequest` | `ApiResponse<MessageResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/account/merge/initiate` | 触发账号合并操作。 | 认证主体:principal `PlatformPrincipal`<br>Body:request `MergeInitiateRequest` | `ApiResponse<MergeInitiateResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/account/merge/verify` | 触发账号合并操作。 | 认证主体:principal `PlatformPrincipal`<br>Body:request `MergeVerifyRequest` | `ApiResponse<MessageResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### AuthController

提供认证会话相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| POST | `/api/v1/auth/direct/login` | 使用直连登录请求创建用户会话。 | Body:request `DirectLoginRequest` | `ApiResponse<AuthMeResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/auth/me` | 返回当前认证会话信息。 | 认证主体:principal `PlatformPrincipal`<br>参数:authentication `Authentication` | `ApiResponse<AuthMeResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/auth/methods` | 查询认证会话数据。 | 查询:returnTo `String`（可选） | `ApiResponse<List<AuthMethodResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/auth/providers` | 查询认证会话数据。 | 查询:returnTo `String`（可选） | `ApiResponse<List<AuthProviderResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/auth/session/bootstrap` | 用引导口令创建本地管理会话。 | Body:request `SessionBootstrapRequest` | `ApiResponse<AuthMeResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### DeviceAuthController

提供设备授权相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| POST | `/api/v1/auth/device/code` | 为 CLI 设备授权申请设备码。 | 无显式业务入参 | `ApiResponse<DeviceCodeResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/auth/device/token` | 轮询设备授权结果并换取令牌。 | Body:request `TokenRequest` | `ApiResponse<DeviceTokenResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### DeviceAuthWebController

提供设备授权确认相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| POST | `/api/v1/device/authorize` | 当前登录用户确认 CLI 设备授权。 | Body:request `AuthorizeRequest`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<MessageResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### LocalAuthController

提供本地账号相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| POST | `/api/v1/auth/local/change-password` | 当前用户修改本地账号密码。 | 认证主体:principal `PlatformPrincipal`<br>Body:request `ChangePasswordRequest` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/auth/local/login` | 登录本地账号。 | Body:request `LocalLoginRequest` | `ApiResponse<AuthMeResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/auth/local/password-reset/confirm` | 确认密码重置令牌并设置新密码。 | Body:request `PasswordResetConfirmRequest` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/auth/local/password-reset/request` | 申请本地账号密码重置。 | Body:request `PasswordResetRequestDto` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/auth/local/register` | 注册本地账号。 | Body:request `LocalRegisterRequest` | `ApiResponse<AuthMeResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### TokenController

提供API Token相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/tokens` | 查询API Token列表。 | 认证主体:principal `PlatformPrincipal`<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 10） | `ApiResponse<PageResponse<TokenSummaryResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/tokens` | 创建或提交API Token。 | 认证主体:principal `PlatformPrincipal`<br>Body:request `TokenCreateRequest` | `ApiResponse<TokenCreateResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| DELETE | `/api/v1/tokens/{id}` | 删除或取消指定API Token。 | 认证主体:principal `PlatformPrincipal`<br>路径:id `Long` | `ResponseEntity<Void>`<br>空响应或重定向响应 |
| PUT | `/api/v1/tokens/{id}/expiration` | 更新API Token状态。 | 认证主体:principal `PlatformPrincipal`<br>路径:id `Long`<br>Body:request `TokenExpirationUpdateRequest` | `ApiResponse<TokenSummaryResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### UserProfileController

提供用户资料相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/user/profile` | 查询用户资料详情或状态。 | 认证主体:principal `PlatformPrincipal` | `ApiResponse<UserProfileResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PATCH | `/api/v1/user/profile` | 更新用户资料状态。 | 认证主体:principal `PlatformPrincipal`<br>参数:authentication `Authentication`<br>Body:request `UpdateProfileRequest` | `ApiResponse<UpdateProfileResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

## 兼容层 API

### ClawHubCompatController

提供 ClawHub CLI 兼容的搜索、解析、下载、发布和星标接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/download` | 按查询参数中的技能坐标重定向到下载地址。 | 查询:slug `String`<br>查询:version `String`（默认 latest）<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ResponseEntity<Void>`<br>空响应或重定向响应 |
| GET | `/api/v1/download/{canonicalSlug}` | 按路径中的技能坐标重定向到下载地址。 | 路径:canonicalSlug `String`<br>查询:version `String`（默认 latest） | `ResponseEntity<Void>`<br>空响应或重定向响应 |
| POST | `/api/v1/publish` | 上传技能包并通过兼容层发布技能。 | 表单文件:file `MultipartFile`<br>表单:namespace `String`<br>表单:confirmWarnings `boolean`（默认 false）<br>认证主体:principal `PlatformPrincipal` | `ClawHubPublishResponse` |
| GET | `/api/v1/resolve` | 通过查询参数解析兼容格式技能坐标。 | 查询:slug `String`<br>查询:version `String`（可选）<br>查询:hash `String`（可选）<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ClawHubResolveResponse` |
| GET | `/api/v1/resolve/{canonicalSlug}` | 解析ClawHub 兼容接口版本或坐标。 | 路径:canonicalSlug `String`<br>查询:version `String`（默认 latest）<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ClawHubResolveResponse` |
| GET | `/api/v1/search` | 查询ClawHub 兼容接口列表。 | 查询:q `String`<br>查询:page `int`（默认 0）<br>查询:limit `int`（默认 20）<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ClawHubSearchResponse` |
| GET | `/api/v1/skills` | 查询ClawHub 兼容接口列表。 | 查询:page `int`（默认 0）<br>查询:limit `int`（默认 25）<br>查询:sort `String`（可选）<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ClawHubSkillListResponse` |
| POST | `/api/v1/skills` | 通过兼容层 payload 和文件发布技能。 | 表单:payload `String`<br>表单文件:files `MultipartFile[]`<br>表单:confirmWarnings `boolean`（默认 false）<br>认证主体:principal `PlatformPrincipal` | `ClawHubPublishResponse` |
| DELETE | `/api/v1/skills/{canonicalSlug}` | 删除或取消指定ClawHub 兼容接口。 | 路径:canonicalSlug `String`<br>认证主体:principal `PlatformPrincipal` | `ClawHubDeleteResponse` |
| GET | `/api/v1/skills/{canonicalSlug}` | 查询ClawHub 兼容接口详情或状态。 | 路径:canonicalSlug `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ClawHubSkillResponse` |
| POST | `/api/v1/skills/{canonicalSlug}/undelete` | 删除或取消指定ClawHub 兼容接口。 | 路径:canonicalSlug `String`<br>认证主体:principal `PlatformPrincipal` | `ClawHubDeleteResponse` |
| DELETE | `/api/v1/stars/{canonicalSlug}` | 更新ClawHub 兼容接口状态。 | 路径:canonicalSlug `String`<br>认证主体:principal `PlatformPrincipal` | `ClawHubUnstarResponse` |
| POST | `/api/v1/stars/{canonicalSlug}` | 更新ClawHub 兼容接口状态。 | 路径:canonicalSlug `String`<br>认证主体:principal `PlatformPrincipal` | `ClawHubStarResponse` |
| GET | `/api/v1/whoami` | 返回当前ClawHub 兼容接口信息。 | 认证主体:principal `PlatformPrincipal` | `ClawHubWhoamiResponse` |

### WellKnownController

提供ClawHub 发现配置相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/.well-known/clawhub.json` | 返回 ClawHub 客户端发现所需的基础 API 配置。 | 无显式业务入参 | `Map<String, String>`<br>JSON 对象 |

## CLI 原生 API

### CliAuthController

提供CLI 身份相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/cli/v1/auth/whoami` | 返回当前CLI 身份信息。 | 认证主体:principal `PlatformPrincipal` | `ApiResponse<CliWhoAmIResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### CliSkillController

提供原生 CLI 的技能搜索、解析、下载、删除和发布接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| DELETE | `/api/cli/v1/skills/{namespace}/{slug}` | 删除 CLI 指定远端技能。 | 路径:namespace `String`<br>路径:slug `String`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<CliDeleteResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/cli/v1/skills/{namespace}/{slug}/download` | 下载CLI 技能相关文件或包。 | 路径:namespace `String`<br>路径:slug `String` | `ResponseEntity<InputStreamResource>`<br>文件流响应，通常带下载头 |
| GET | `/api/cli/v1/skills/{namespace}/{slug}/resolve` | 解析CLI 技能版本或坐标。 | 路径:namespace `String`<br>路径:slug `String`<br>查询:version `String`（可选）<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<CliResolveResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/cli/v1/skills/{namespace}/{slug}/versions/{version}/download` | 下载CLI 技能相关文件或包。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:version `String` | `ResponseEntity<InputStreamResource>`<br>文件流响应，通常带下载头 |
| POST | `/api/cli/v1/skills/{namespace}/publish` | 上传并发布 CLI 技能包。 | 路径:namespace `String`<br>表单文件:file `MultipartFile`<br>表单文件:visibility `String`（可选）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<CliPublishResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/cli/v1/skills/{namespace}/publish/validate` | 校验上传的技能包但不正式发布。 | 路径:namespace `String`<br>表单文件:file `MultipartFile`<br>表单文件:visibility `String`（可选）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<CliDryRunResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/cli/v1/skills/search` | 查询CLI 技能列表。 | 查询:q `String`（可选）<br>查询:limit `int`（默认 20）<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<CliSearchResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

## 门户业务 API

### GovernanceController

提供治理工作台相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/governance/activity`<br>`/api/web/governance/activity` | 查询治理工作台数据。 | 请求属性:userId `String`<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20） | `ApiResponse<PageResponse<GovernanceActivityItemResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/governance/inbox`<br>`/api/web/governance/inbox` | 查询治理工作台数据。 | 请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选）<br>查询:type `String`（可选）<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20） | `ApiResponse<PageResponse<GovernanceInboxItemResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/governance/notifications`<br>`/api/web/governance/notifications` | 查询治理工作台数据。 | 请求属性:userId `String`<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20） | `ApiResponse<PageResponse<GovernanceNotificationResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/governance/notifications/{id}/read`<br>`/api/web/governance/notifications/{id}/read` | 触发治理工作台操作。 | 路径:id `Long`<br>请求属性:userId `String` | `ApiResponse<GovernanceNotificationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/governance/summary`<br>`/api/web/governance/summary` | 查询治理工作台数据。 | 请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<GovernanceSummaryResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### LabelController

提供门户标签相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/labels`<br>`/api/web/labels` | 查询门户标签列表。 | 无显式业务入参 | `ApiResponse<List<SkillLabelDto>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### MeController

提供我的技能资产相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/me/skills`<br>`/api/web/me/skills` | 查询我的技能资产列表。 | 查询:page `int`（默认 0）<br>查询:size `int`（默认 10）<br>查询:filter `String`（可选）<br>查询:q `String`（可选）<br>查询:namespace `String`（可选）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<PageResponse<SkillSummaryResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/me/stars`<br>`/api/web/me/stars` | 查询我的技能资产列表。 | 查询:page `int`（默认 0）<br>查询:size `int`（默认 12）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<PageResponse<SkillSummaryResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/me/subscriptions`<br>`/api/web/me/subscriptions` | 查询我的技能资产列表。 | 查询:page `int`（默认 0）<br>查询:size `int`（默认 12）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<PageResponse<SkillSummaryResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### NamespaceController

提供命名空间及成员管理接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/me/namespaces`<br>`/api/web/me/namespaces` | 查询命名空间列表。 | 请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<List<MyNamespaceResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/namespaces`<br>`/api/web/namespaces` | 查询命名空间列表。 | 参数:pageable `Pageable`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<PageResponse<NamespaceResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/namespaces`<br>`/api/web/namespaces` | 创建或提交命名空间。 | Body:request `NamespaceRequest`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<NamespaceResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| DELETE | `/api/v1/namespaces/{slug}`<br>`/api/web/namespaces/{slug}` | 删除或取消指定命名空间。 | 路径:slug `String`<br>请求属性:userId `String` | `ApiResponse<MessageResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/namespaces/{slug}`<br>`/api/web/namespaces/{slug}` | 查询命名空间详情或状态。 | 路径:slug `String`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<NamespaceResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/namespaces/{slug}`<br>`/api/web/namespaces/{slug}` | 更新命名空间状态。 | 路径:slug `String`<br>Body:request `NamespaceRequest`<br>请求属性:userId `String` | `ApiResponse<NamespaceResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/namespaces/{slug}/archive`<br>`/api/web/namespaces/{slug}/archive` | 归档或恢复指定命名空间。 | 路径:slug `String`<br>Body:request `NamespaceLifecycleRequest`（可选）<br>请求属性:userId `String` | `ApiResponse<NamespaceResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/namespaces/{slug}/freeze`<br>`/api/web/namespaces/{slug}/freeze` | 冻结或解除冻结指定命名空间。 | 路径:slug `String`<br>Body:request `NamespaceLifecycleRequest`（可选）<br>请求属性:userId `String` | `ApiResponse<NamespaceResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/namespaces/{slug}/member-candidates`<br>`/api/web/namespaces/{slug}/member-candidates` | 查询命名空间列表。 | 路径:slug `String`<br>查询:search `String`<br>查询:size `int`（默认 10）<br>请求属性:userId `String` | `ApiResponse<List<NamespaceCandidateUserResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/namespaces/{slug}/members`<br>`/api/web/namespaces/{slug}/members` | 查询命名空间列表。 | 路径:slug `String`<br>参数:pageable `Pageable`<br>请求属性:userId `String`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<PageResponse<MemberResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/namespaces/{slug}/members`<br>`/api/web/namespaces/{slug}/members` | 创建或提交命名空间。 | 路径:slug `String`<br>Body:request `MemberRequest`<br>请求属性:userId `String` | `ApiResponse<MemberResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| DELETE | `/api/v1/namespaces/{slug}/members/{userId}`<br>`/api/web/namespaces/{slug}/members/{userId}` | 删除或取消指定命名空间。 | 路径:slug `String`<br>路径:userId `String`<br>请求属性:userId `String` | `ApiResponse<MessageResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/namespaces/{slug}/members/{userId}/role`<br>`/api/web/namespaces/{slug}/members/{userId}/role` | 更新命名空间状态。 | 路径:slug `String`<br>路径:userId `String`<br>Body:request `UpdateMemberRoleRequest`<br>请求属性:userId `String` | `ApiResponse<MemberResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/namespaces/{slug}/members/batch`<br>`/api/web/namespaces/{slug}/members/batch` | 创建或提交命名空间。 | 路径:slug `String`<br>Body:request `BatchMemberRequest`<br>请求属性:userId `String` | `ApiResponse<BatchMemberResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/namespaces/{slug}/restore`<br>`/api/web/namespaces/{slug}/restore` | 触发命名空间操作。 | 路径:slug `String`<br>请求属性:userId `String` | `ApiResponse<NamespaceResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/namespaces/{slug}/transfer-ownership`<br>`/api/web/namespaces/{slug}/transfer-ownership` | 转移命名空间所有权。 | 路径:slug `String`<br>Body:request `TransferOwnershipRequest`<br>请求属性:userId `String` | `ApiResponse<MessageResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/namespaces/{slug}/unfreeze`<br>`/api/web/namespaces/{slug}/unfreeze` | 冻结或解除冻结指定命名空间。 | 路径:slug `String`<br>请求属性:userId `String` | `ApiResponse<NamespaceResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### NotificationController

提供通知列表、未读数、已读、删除和 SSE 订阅接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/notifications`<br>`/api/web/notifications` | 查询通知列表。 | 请求属性:userId `String`<br>查询:category `String`（可选）<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20） | `ApiResponse<PageResponse<NotificationResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| DELETE | `/api/v1/notifications/{id}`<br>`/api/web/notifications/{id}` | 删除或取消指定通知。 | 路径:id `Long`<br>请求属性:userId `String` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/notifications/{id}/read`<br>`/api/web/notifications/{id}/read` | 标记指定通知为已读。 | 路径:id `Long`<br>请求属性:userId `String` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/notifications/read-all`<br>`/api/web/notifications/read-all` | 标记当前用户全部通知为已读。 | 请求属性:userId `String` | `ApiResponse<Map<String, Integer>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/notifications/sse`<br>`/api/web/notifications/sse` | 建立当前用户通知 SSE 订阅。 | 请求属性:userId `String` | `SseEmitter`<br>SSE 事件流 |
| GET | `/api/v1/notifications/unread-count`<br>`/api/web/notifications/unread-count` | 查询当前用户未读通知数量。 | 请求属性:userId `String` | `ApiResponse<Map<String, Long>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### NotificationPreferenceController

提供通知偏好相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/notification-preferences`<br>`/api/web/notification-preferences` | 查询通知偏好详情或状态。 | 请求属性:userId `String` | `ApiResponse<List<NotificationPreferenceResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/notification-preferences`<br>`/api/web/notification-preferences` | 更新通知偏好状态。 | 请求属性:userId `String`<br>Body:request `NotificationPreferenceUpdateRequest` | `ApiResponse<List<NotificationPreferenceResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### PromotionController

提供技能晋升申请相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/promotions`<br>`/api/web/promotions` | 查询技能晋升申请列表。 | 查询:status `String`（可选，默认 PENDING）<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20）<br>查询:sortBy `String`（可选）<br>查询:sortDirection `String`（可选，默认 DESC）<br>请求属性:userId `String` | `ApiResponse<PageResponse<PromotionResponseDto>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/promotions`<br>`/api/web/promotions` | 创建或提交技能晋升申请。 | Body:request `PromotionRequestDto`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<PromotionResponseDto>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/promotions/{id}`<br>`/api/web/promotions/{id}` | 查询技能晋升申请详情或状态。 | 路径:id `Long`<br>请求属性:userId `String` | `ApiResponse<PromotionResponseDto>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/promotions/{id}/approve`<br>`/api/web/promotions/{id}/approve` | 审批通过指定技能晋升申请。 | 路径:id `Long`<br>Body:request `PromotionActionRequest`（可选）<br>请求属性:userId `String` | `ApiResponse<PromotionResponseDto>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/promotions/{id}/reject`<br>`/api/web/promotions/{id}/reject` | 驳回或关闭指定技能晋升申请。 | 路径:id `Long`<br>Body:request `PromotionActionRequest`（可选）<br>请求属性:userId `String` | `ApiResponse<PromotionResponseDto>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/promotions/pending`<br>`/api/web/promotions/pending` | 查询技能晋升申请列表。 | 查询:page `int`（默认 0）<br>查询:size `int`（默认 20）<br>请求属性:userId `String` | `ApiResponse<PageResponse<PromotionResponseDto>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### ReviewController

提供技能审核任务相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/reviews`<br>`/api/web/reviews` | 查询技能审核任务列表。 | 查询:status `String`<br>查询:namespaceId `Long`（可选）<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20）<br>查询:sortDirection `String`（默认 DESC）<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<PageResponse<ReviewTaskResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/reviews`<br>`/api/web/reviews` | 创建或提交技能审核任务。 | Body:request `ReviewTaskRequest`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<ReviewTaskResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/reviews/{id}`<br>`/api/web/reviews/{id}` | 查询技能审核任务详情或状态。 | 路径:id `Long`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<ReviewTaskResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/reviews/{id}/approve`<br>`/api/web/reviews/{id}/approve` | 审批通过指定技能审核任务。 | 路径:id `Long`<br>Body:request `ReviewActionRequest`（可选）<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<ReviewTaskResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/reviews/{id}/download`<br>`/api/web/reviews/{id}/download` | 下载审核任务关联的技能版本包。 | 路径:id `Long`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ResponseEntity<InputStreamResource>`<br>文件流响应，通常带下载头 |
| GET | `/api/v1/reviews/{id}/file`<br>`/api/web/reviews/{id}/file` | 读取审核版本中的指定文件。 | 路径:id `Long`<br>查询:path `String`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ResponseEntity<InputStreamResource>`<br>文件流响应，通常带下载头 |
| POST | `/api/v1/reviews/{id}/reject`<br>`/api/web/reviews/{id}/reject` | 驳回或关闭指定技能审核任务。 | 路径:id `Long`<br>Body:request `ReviewActionRequest`（可选）<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<ReviewTaskResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/reviews/{id}/skill-detail`<br>`/api/web/reviews/{id}/skill-detail` | 查询技能审核任务详情或状态。 | 路径:id `Long`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<ReviewSkillDetailResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/reviews/{id}/withdraw`<br>`/api/web/reviews/{id}/withdraw` | 撤回指定技能审核任务。 | 路径:id `Long`<br>请求属性:userId `String` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/reviews/my-submissions`<br>`/api/web/reviews/my-submissions` | 查询技能审核任务列表。 | 查询:page `int`（默认 0）<br>查询:size `int`（默认 20）<br>请求属性:userId `String` | `ApiResponse<PageResponse<ReviewTaskResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/reviews/pending`<br>`/api/web/reviews/pending` | 查询技能审核任务列表。 | 查询:namespaceId `Long`<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20）<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<PageResponse<ReviewTaskResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SecurityAuditController

提供安全审计结果相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/skills/{skillId}/versions/{versionId}/security-audit` | 查询安全审计结果详情或状态。 | 路径:skillId `Long`<br>路径:versionId `Long`<br>查询:scannerType `String`（可选）<br>认证主体:principal `PlatformPrincipal`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<List<SecurityAuditResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillController

提供技能详情、版本、文件、解析和下载接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/skills/{namespace}/{slug}`<br>`/api/web/skills/{namespace}/{slug}` | 查询技能详情与分发详情或状态。 | 路径:namespace `String`<br>路径:slug `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillDetailResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/skills/{namespace}/{slug}/download`<br>`/api/web/skills/{namespace}/{slug}/download` | 下载技能详情与分发相关文件或包。 | 路径:namespace `String`<br>路径:slug `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ResponseEntity<InputStreamResource>`<br>文件流响应，通常带下载头 |
| GET | `/api/v1/skills/{namespace}/{slug}/resolve`<br>`/api/web/skills/{namespace}/{slug}/resolve` | 解析指定技能当前可安装版本。 | 路径:namespace `String`<br>路径:slug `String`<br>查询:version `String`（可选）<br>查询:tag `String`（可选）<br>查询:hash `String`（可选）<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<ResolveVersionResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/skills/{namespace}/{slug}/tags/{tagName}/download`<br>`/api/web/skills/{namespace}/{slug}/tags/{tagName}/download` | 下载技能详情与分发相关文件或包。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:tagName `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ResponseEntity<InputStreamResource>`<br>文件流响应，通常带下载头 |
| GET | `/api/v1/skills/{namespace}/{slug}/tags/{tagName}/file`<br>`/api/web/skills/{namespace}/{slug}/tags/{tagName}/file` | 读取指定标签指向版本中的文件内容。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:tagName `String`<br>查询:path `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ResponseEntity<InputStreamResource>`<br>文件流响应，通常带下载头 |
| GET | `/api/v1/skills/{namespace}/{slug}/tags/{tagName}/files`<br>`/api/web/skills/{namespace}/{slug}/tags/{tagName}/files` | 查询技能详情与分发列表。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:tagName `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<List<SkillFileResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/skills/{namespace}/{slug}/versions`<br>`/api/web/skills/{namespace}/{slug}/versions` | 查询技能详情与分发列表。 | 路径:namespace `String`<br>路径:slug `String`<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20）<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<PageResponse<SkillVersionResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/skills/{namespace}/{slug}/versions/{version}`<br>`/api/web/skills/{namespace}/{slug}/versions/{version}` | 查询技能详情与分发详情或状态。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:version `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillVersionDetailResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/skills/{namespace}/{slug}/versions/{version}/download`<br>`/api/web/skills/{namespace}/{slug}/versions/{version}/download` | 下载技能详情与分发相关文件或包。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:version `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ResponseEntity<InputStreamResource>`<br>文件流响应，通常带下载头 |
| GET | `/api/v1/skills/{namespace}/{slug}/versions/{version}/file`<br>`/api/web/skills/{namespace}/{slug}/versions/{version}/file` | 读取指定版本中的文件内容。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:version `String`<br>查询:path `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ResponseEntity<InputStreamResource>`<br>文件流响应，通常带下载头 |
| GET | `/api/v1/skills/{namespace}/{slug}/versions/{version}/files`<br>`/api/web/skills/{namespace}/{slug}/versions/{version}/files` | 查询技能详情与分发列表。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:version `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<List<SkillFileResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/skills/{namespace}/{slug}/versions/compare`<br>`/api/web/skills/{namespace}/{slug}/versions/compare` | 比较指定技能的两个版本。 | 路径:namespace `String`<br>路径:slug `String`<br>查询:from `String`<br>查询:to `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillVersionCompareResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillDeleteController

提供技能删除相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| DELETE | `/api/v1/skills/{namespace}/{slug}` | 删除或取消指定技能删除。 | 路径:namespace `String`<br>路径:slug `String`<br>查询:ownerId `String`（可选）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<SkillDeleteResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| DELETE | `/api/v1/skills/id/{skillId}` | 删除或取消指定技能删除。 | 路径:skillId `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<SkillDeleteResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillLabelController

提供技能标签关联相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/skills/{namespace}/{slug}/labels`<br>`/api/web/skills/{namespace}/{slug}/labels` | 查询技能标签关联列表。 | 路径:namespace `String`<br>路径:slug `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<List<SkillLabelDto>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| DELETE | `/api/v1/skills/{namespace}/{slug}/labels/{labelSlug}`<br>`/api/web/skills/{namespace}/{slug}/labels/{labelSlug}` | 删除技能标签关联资源。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:labelSlug `String`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<MessageResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/skills/{namespace}/{slug}/labels/{labelSlug}`<br>`/api/web/skills/{namespace}/{slug}/labels/{labelSlug}` | 更新技能标签关联状态。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:labelSlug `String`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillLabelDto>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillLifecycleController

提供技能生命周期相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| POST | `/api/v1/skills/{namespace}/{slug}/archive`<br>`/api/web/skills/{namespace}/{slug}/archive` | 归档指定技能。 | 路径:namespace `String`<br>路径:slug `String`<br>Body:request `AdminSkillActionRequest`（可选）<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillLifecycleMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/skills/{namespace}/{slug}/confirm-publish`<br>`/api/web/skills/{namespace}/{slug}/confirm-publish` | 确认发布指定技能。 | 路径:namespace `String`<br>路径:slug `String`<br>Body:request `ConfirmPublishRequest`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillLifecycleMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/skills/{namespace}/{slug}/submit-review`<br>`/api/web/skills/{namespace}/{slug}/submit-review` | 提交指定技能进入发布审核。 | 路径:namespace `String`<br>路径:slug `String`<br>Body:request `SubmitReviewRequest`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillLifecycleMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/skills/{namespace}/{slug}/unarchive`<br>`/api/web/skills/{namespace}/{slug}/unarchive` | 取消归档指定技能。 | 路径:namespace `String`<br>路径:slug `String`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillLifecycleMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| DELETE | `/api/v1/skills/{namespace}/{slug}/versions/{version}`<br>`/api/web/skills/{namespace}/{slug}/versions/{version}` | 删除或取消指定技能生命周期。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:version `String`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillLifecycleMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/skills/{namespace}/{slug}/versions/{version}/rerelease`<br>`/api/web/skills/{namespace}/{slug}/versions/{version}/rerelease` | 触发技能生命周期操作。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:version `String`<br>Body:request `SkillVersionRereleaseRequest`<br>请求属性:userId `String`<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillLifecycleMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/skills/{namespace}/{slug}/versions/{version}/withdraw-review`<br>`/api/web/skills/{namespace}/{slug}/versions/{version}/withdraw-review` | 撤回指定技能生命周期。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:version `String`<br>请求属性:userId `String` | `ApiResponse<SkillLifecycleMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillLifecycleDeleteController

提供Web 技能删除相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| DELETE | `/api/web/skills/{namespace}/{slug}` | 按命名空间和 slug 删除 Web 前缀下的技能。 | 路径:namespace `String`<br>路径:slug `String`<br>查询:ownerId `String`（可选）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<SkillDeleteResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| DELETE | `/api/web/skills/id/{skillId}` | 按技能 ID 删除 Web 前缀下的技能。 | 路径:skillId `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<SkillDeleteResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillPublishController

提供技能发布相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| POST | `/api/v1/skills/{namespace}/publish`<br>`/api/web/skills/{namespace}/publish` | 上传技能包并发布到指定命名空间。 | 路径:namespace `String`<br>表单文件:file `MultipartFile`<br>表单:visibility `String`<br>表单:confirmWarnings `boolean`（默认 false）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<PublishResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillRatingController

提供技能评分相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/skills/{skillId}/rating`<br>`/api/web/skills/{skillId}/rating` | 查询技能评分详情或状态。 | 路径:skillId `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<SkillRatingStatusResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/skills/{skillId}/rating`<br>`/api/web/skills/{skillId}/rating` | 更新技能评分状态。 | 路径:skillId `Long`<br>Body:request `SkillRatingRequest`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillReportController

提供技能举报相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| POST | `/api/v1/skills/{namespace}/{slug}/reports`<br>`/api/web/skills/{namespace}/{slug}/reports` | 创建或提交技能举报。 | 路径:namespace `String`<br>路径:slug `String`<br>Body:request `SkillReportSubmitRequest`<br>请求属性:userId `String` | `ApiResponse<SkillReportMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillSearchController

提供技能搜索相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/web/skills` | 查询技能搜索列表。 | 查询:q `String`（可选）<br>查询:namespace `String`（可选）<br>查询:label `java.util.List<String>`（可选）<br>查询:sort `String`（可选）<br>查询:page `String`（可选，默认 0）<br>查询:size `String`（可选，默认 20）<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<SkillSearchAppService.SearchResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillStarController

提供技能星标相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| DELETE | `/api/v1/skills/{skillId}/star`<br>`/api/web/skills/{skillId}/star` | 取消当前用户对指定技能的星标。 | 路径:skillId `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/skills/{skillId}/star`<br>`/api/web/skills/{skillId}/star` | 查询技能星标详情或状态。 | 路径:skillId `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<Boolean>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/skills/{skillId}/star`<br>`/api/web/skills/{skillId}/star` | 为当前用户添加指定技能星标。 | 路径:skillId `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillSubscriptionController

提供技能订阅相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| DELETE | `/api/v1/skills/{skillId}/subscription`<br>`/api/web/skills/{skillId}/subscription` | 取消当前用户对指定技能的订阅。 | 路径:skillId `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| GET | `/api/v1/skills/{skillId}/subscription`<br>`/api/web/skills/{skillId}/subscription` | 查询技能订阅详情或状态。 | 路径:skillId `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<Boolean>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/skills/{skillId}/subscription`<br>`/api/web/skills/{skillId}/subscription` | 为当前用户订阅指定技能。 | 路径:skillId `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### SkillTagController

提供版本标签相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/skills/{namespace}/{slug}/tags`<br>`/api/web/skills/{namespace}/{slug}/tags` | 查询版本标签列表。 | 路径:namespace `String`<br>路径:slug `String`<br>请求属性:userId `String`（可选）<br>请求属性:userNsRoles `Map<Long, NamespaceRole>`（可选） | `ApiResponse<List<TagResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| DELETE | `/api/v1/skills/{namespace}/{slug}/tags/{tagName}`<br>`/api/web/skills/{namespace}/{slug}/tags/{tagName}` | 删除或取消指定版本标签。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:tagName `String`<br>请求属性:userId `String` | `ApiResponse<MessageResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/skills/{namespace}/{slug}/tags/{tagName}`<br>`/api/web/skills/{namespace}/{slug}/tags/{tagName}` | 创建标签或移动标签到目标版本。 | 路径:namespace `String`<br>路径:slug `String`<br>路径:tagName `String`<br>Body:request `TagRequest`<br>请求属性:userId `String` | `ApiResponse<TagResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

## 后台管理 API

### AdminLabelController

提供后台标签定义相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/admin/labels` | 查询后台标签定义列表。 | 无显式业务入参 | `ApiResponse<List<LabelDefinitionResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/labels` | 创建或提交后台标签定义。 | Body:request `AdminLabelCreateRequest`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<LabelDefinitionResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| DELETE | `/api/v1/admin/labels/{slug}` | 删除或取消指定后台标签定义。 | 路径:slug `String`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<MessageResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/admin/labels/{slug}` | 更新后台标签定义状态。 | 路径:slug `String`<br>Body:request `AdminLabelUpdateRequest`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<LabelDefinitionResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/admin/labels/sort-order` | 更新后台标签定义状态。 | Body:request `LabelSortOrderUpdateRequest`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<List<LabelDefinitionResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### AdminProfileReviewController

提供用户资料审核相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/admin/profile-reviews` | 查询用户资料审核列表。 | 查询:status `String`（可选）<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20）<br>查询:sortDirection `String`（默认 DESC） | `ApiResponse<PageResponse<ProfileReviewSummaryResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/profile-reviews/{id}/approve` | 审批通过指定用户资料审核。 | 路径:id `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<ProfileReviewMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/profile-reviews/{id}/reject` | 驳回或关闭指定用户资料审核。 | 路径:id `Long`<br>Body:request `ProfileReviewRejectRequest`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<ProfileReviewMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### AdminSearchController

提供后台搜索索引相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| POST | `/api/v1/admin/search/rebuild` | 触发全量搜索索引重建。 | 认证主体:principal `PlatformPrincipal` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### AdminSkillController

提供后台技能治理相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| POST | `/api/v1/admin/skills/{skillId}/hide` | 隐藏或恢复显示指定后台技能治理。 | 路径:skillId `Long`<br>Body:request `AdminSkillActionRequest`（可选）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<AdminSkillMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/skills/{skillId}/unhide` | 隐藏或恢复显示指定后台技能治理。 | 路径:skillId `Long`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<AdminSkillMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/skills/versions/{versionId}/yank` | 下架指定后台技能治理版本。 | 路径:versionId `Long`<br>Body:request `AdminSkillActionRequest`（可选）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<AdminSkillMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### AdminSkillReportController

提供后台技能举报相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/admin/skill-reports` | 查询后台技能举报列表。 | 查询:status `String`（可选）<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20） | `ApiResponse<PageResponse<AdminSkillReportSummaryResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/skill-reports/{reportId}/dismiss` | 驳回或关闭指定后台技能举报。 | 路径:reportId `Long`<br>Body:request `AdminSkillReportActionRequest`（可选）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<SkillReportMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/skill-reports/{reportId}/resolve` | 解析后台技能举报版本或坐标。 | 路径:reportId `Long`<br>Body:request `AdminSkillReportActionRequest`（可选）<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<SkillReportMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### AuditLogController

提供审计日志相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/admin/audit-logs` | 查询审计日志列表。 | 查询:page `int`（默认 0）<br>查询:size `int`（默认 20）<br>查询:userId `String`（可选）<br>查询:action `String`（可选）<br>查询:requestId `String`（可选）<br>查询:ipAddress `String`（可选）<br>查询:resourceType `String`（可选）<br>查询:resourceId `String`（可选）<br>查询:startTime `Instant`（可选）<br>查询:endTime `Instant`（可选） | `ApiResponse<PageResponse<AuditLogItemResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |

### UserManagementController

提供后台用户相关 REST 接口。

| 方法 | 路径 | 说明 | 主要入参 | 返回结构 |
|---|---|---|---|---|
| GET | `/api/v1/admin/users` | 查询后台用户列表。 | 查询:search `String`（可选）<br>查询:status `String`（可选）<br>查询:page `int`（默认 0）<br>查询:size `int`（默认 20） | `ApiResponse<PageResponse<AdminUserSummaryResponse>>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/users/{userId}/approve` | 审批通过指定后台用户。 | 路径:userId `String` | `ApiResponse<AdminUserMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/users/{userId}/disable` | 触发后台用户操作。 | 路径:userId `String` | `ApiResponse<AdminUserMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/users/{userId}/enable` | 触发后台用户操作。 | 路径:userId `String` | `ApiResponse<AdminUserMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| POST | `/api/v1/admin/users/{userId}/password-reset` | 由管理员触发指定用户密码重置。 | 路径:userId `String`<br>认证主体:principal `PlatformPrincipal` | `ApiResponse<Void>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/admin/users/{userId}/role` | 更新后台用户状态。 | 路径:userId `String`<br>认证主体:principal `PlatformPrincipal`<br>Body:request `AdminUserRoleUpdateRequest` | `ApiResponse<AdminUserMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
| PUT | `/api/v1/admin/users/{userId}/status` | 更新后台用户状态。 | 路径:userId `String`<br>Body:request `AdminUserStatusUpdateRequest` | `ApiResponse<AdminUserMutationResponse>`<br>统一响应字段：`code`、`msg`、`data`、`timestamp`、`requestId` |
