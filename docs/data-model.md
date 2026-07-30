# 核心数据模型

> 来源：JPA Entity（`skillhub-domain`、`skillhub-auth`、`skillhub-notification`、`skillhub-infra`）、接口 DTO（`skillhub-app/dto`、`compat/dto`）和 Flyway SQL（`server/skillhub-app/src/main/resources/db/migration`）。
> 说明：字段类型以迁移 SQL 的最终表结构为主；枚举值来自 Java enum；DTO 主要用于补充接口层命名和展示含义。`TIMESTAMPTZ` 表示迁移后按 UTC 语义保存的时间字段。REST 接口中出现但不对应独立 SQL 表的请求/响应模型，统一放在“接口层非持久化模型”小节中说明。

## 总览

- 核心主线：`user_account` / `namespace` / `skill` / `skill_version`。
- 技能包由 `skill_version` 承载版本状态，`skill_file` 保存包内文件，`skill_search_document` 负责搜索索引。
- 治理链路由 `review_task`、`promotion_request`、`skill_report`、`security_audit` 和资料审核表组成。
- 社交和运营能力由星标、评分、订阅、标签、通知和审计表扩展。

![核心数据模型 ER 图](data-model-er.svg)

## 用户与认证

### user_account

平台用户主数据，承载本地账号、OAuth 身份、角色、技能归属等关系的统一用户 ID。
相关 DTO：AuthMeResponse、UserProfileResponse、AdminUserSummaryResponse、AdminUserMutationResponse、AdminUserStatusUpdateRequest、NamespaceCandidateUserResponse、CliWhoAmIResponse、ClawHubWhoamiResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `VARCHAR(128)` | PK | 表内自增主键或业务主键。 |
| `display_name` | `VARCHAR(128)` | NOT NULL | 面向用户展示的名称。 |
| `email` | `VARCHAR(256)` | - | 邮箱地址。 |
| `avatar_url` | `VARCHAR(512)` | - | 头像或图标 URL。 |
| `status` | `VARCHAR(32)` | NOT NULL<br>UserStatus = ACTIVE, PENDING, DISABLED, MERGED | 当前生命周期状态。 |
| `merged_to_user_id` | `VARCHAR(128)` | - | 账号合并后指向的目标用户 ID。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |
| `system_account` | `BOOLEAN` | NOT NULL | 是否为系统内置账号。 |

### identity_binding

第三方 OAuth/OIDC 身份与平台用户的绑定记录。
相关 DTO：AuthProviderResponse、AuthMethodResponse、AuthMeResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL | 关联用户 ID。 |
| `provider_code` | `VARCHAR(64)` | NOT NULL<br>UNIQUE(provider_code, subject) | 外部身份提供方代码。 |
| `subject` | `VARCHAR(256)` | NOT NULL<br>UNIQUE(provider_code, subject) | 外部身份主体 ID。 |
| `login_name` | `VARCHAR(128)` | - | 外部登录名。 |
| `extra_json` | `JSONB` | - | 外部身份扩展声明 JSON。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |

### local_credential

本地用户名密码凭据和登录失败锁定信息。
相关 DTO：LocalRegisterRequest、LocalLoginRequest、ChangePasswordRequest、DirectLoginRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL | 关联用户 ID。 |
| `username` | `VARCHAR(64)` | NOT NULL | 本地登录用户名。 |
| `password_hash` | `VARCHAR(255)` | NOT NULL | 本地密码哈希。 |
| `failed_attempts` | `INT` | NOT NULL | 连续登录失败次数。 |
| `locked_until` | `TIMESTAMPTZ` | - | 账号临时锁定截止时间。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |

### password_reset_request

本地账号密码重置验证码请求记录。
相关 DTO：PasswordResetRequestDto、PasswordResetConfirmRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL | 关联用户 ID。 |
| `email` | `VARCHAR(255)` | NOT NULL | 邮箱地址。 |
| `code_hash` | `VARCHAR(255)` | NOT NULL | 一次性验证码哈希。 |
| `expires_at` | `TIMESTAMPTZ` | NOT NULL | 过期时间。 |
| `consumed_at` | `TIMESTAMPTZ` | - | 验证码消费时间。 |
| `requested_by_admin` | `BOOLEAN` | NOT NULL | 是否由管理员触发。 |
| `requested_by_user_id` | `VARCHAR(128)` | FK -> user_account(id) | 触发重置的管理员用户 ID。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |

### account_merge_request

两个用户身份合并的验证和执行状态记录。
相关 DTO：MergeInitiateRequest、MergeVerifyRequest、MergeInitiateResponse、ConfirmMergeRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `primary_user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL | 账号合并的主用户 ID。 |
| `secondary_user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL | 账号合并的被合并用户 ID。 |
| `status` | `VARCHAR(32)` | NOT NULL<br>账号合并状态 = PENDING, VERIFIED, COMPLETED, CANCELLED/EXPIRED（代码按字符串持久化） | 当前生命周期状态。 |
| `verification_token` | `VARCHAR(255)` | - | 合并确认令牌。 |
| `token_expires_at` | `TIMESTAMPTZ` | - | 确认令牌过期时间。 |
| `completed_at` | `TIMESTAMPTZ` | - | 合并完成时间。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |

### api_token

用户或主体创建的 API Token 元数据，保存前缀、哈希和 scope，不保存明文 token。
相关 DTO：TokenCreateRequest、TokenCreateResponse、TokenSummaryResponse、TokenExpirationUpdateRequest、DeviceTokenResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `subject_type` | `VARCHAR(32)` | NOT NULL | token 主体类型。 |
| `subject_id` | `VARCHAR(128)` | NOT NULL | token 主体 ID。 |
| `user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL | 关联用户 ID。 |
| `name` | `VARCHAR(64)` | NOT NULL | 展示名称。 |
| `token_prefix` | `VARCHAR(16)` | NOT NULL | token 明文前缀，用于展示和定位。 |
| `token_hash` | `VARCHAR(64)` | NOT NULL<br>UNIQUE | token 安全哈希。 |
| `scope_json` | `JSONB` | NOT NULL | 授权范围 JSON。 |
| `expires_at` | `TIMESTAMPTZ` | - | 过期时间。 |
| `last_used_at` | `TIMESTAMPTZ` | - | 最后使用时间。 |
| `revoked_at` | `TIMESTAMPTZ` | - | 吊销时间。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |

## 权限与命名空间

### role

平台级 RBAC 角色定义。
相关 DTO：AuthMeResponse、AdminUserRoleUpdateRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `code` | `VARCHAR(64)` | NOT NULL<br>UNIQUE | 系统内唯一代码。 |
| `name` | `VARCHAR(128)` | NOT NULL | 展示名称。 |
| `description` | `VARCHAR(512)` | - | 说明文本。 |
| `is_system` | `BOOLEAN` | NOT NULL | 是否为系统内置记录。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |

### permission

平台级权限点定义。
相关 DTO：AuthMeResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `code` | `VARCHAR(128)` | NOT NULL<br>UNIQUE | 系统内唯一代码。 |
| `name` | `VARCHAR(128)` | NOT NULL | 展示名称。 |
| `group_code` | `VARCHAR(64)` | - | 权限分组代码。 |

### role_permission

角色与权限的多对多关联表。
相关 DTO：AuthMeResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `role_id` | `BIGINT` | PK<br>FK -> role(id)<br>NOT NULL | 复合主键的一部分，指向角色。 |
| `permission_id` | `BIGINT` | PK<br>FK -> permission(id)<br>NOT NULL | 复合主键的一部分，指向权限。 |

### user_role_binding

用户与平台角色的绑定表。
相关 DTO：AdminUserSummaryResponse、AdminUserMutationResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL<br>UNIQUE(user_id, role_id) | 关联用户 ID。 |
| `role_id` | `BIGINT` | FK -> role(id)<br>NOT NULL<br>UNIQUE(user_id, role_id) | 关联角色 ID。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |

### namespace

SkillHub 的命名空间/团队容器，是技能坐标 @namespace/slug 的上半部分。
相关 DTO：NamespaceRequest、NamespaceResponse、MyNamespaceResponse、NamespaceLifecycleRequest、TransferOwnershipRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `slug` | `VARCHAR(64)` | NOT NULL<br>UNIQUE | URL/坐标中的稳定短标识。 |
| `display_name` | `VARCHAR(128)` | NOT NULL | 面向用户展示的名称。 |
| `type` | `VARCHAR(32)` | NOT NULL<br>NamespaceType = GLOBAL, TEAM | 模型类型。 |
| `description` | `TEXT` | - | 说明文本。 |
| `avatar_url` | `VARCHAR(512)` | - | 头像或图标 URL。 |
| `status` | `VARCHAR(32)` | NOT NULL<br>NamespaceStatus = ACTIVE, FROZEN, ARCHIVED | 当前生命周期状态。 |
| `created_by` | `VARCHAR(128)` | FK -> user_account(id) | 创建该记录的用户 ID。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |

### namespace_member

命名空间成员及其空间内角色。
相关 DTO：MemberRequest、MemberResponse、BatchMemberRequest、BatchMemberResponse、UpdateMemberRoleRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `namespace_id` | `BIGINT` | FK -> namespace(id)<br>NOT NULL<br>UNIQUE(namespace_id, user_id) | 所属命名空间 ID。 |
| `user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL<br>UNIQUE(namespace_id, user_id) | 关联用户 ID。 |
| `role` | `VARCHAR(32)` | NOT NULL<br>NamespaceRole = OWNER, ADMIN, MEMBER | 角色类型。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |

## 技能核心

### skill

技能包的主记录，保存命名空间、slug、可见性、统计计数和最新版本指针。
相关 DTO：SkillSummaryResponse、SkillDetailResponse、PublishResponse、SkillDeleteResponse、AdminSkillMutationResponse、AdminSkillActionRequest、CliDeleteResponse、ClawHubDeleteResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `namespace_id` | `BIGINT` | FK -> namespace(id)<br>NOT NULL<br>UNIQUE(namespace_id, slug, owner_id) | 所属命名空间 ID。 |
| `slug` | `VARCHAR(128)` | NOT NULL<br>UNIQUE(namespace_id, slug, owner_id) | URL/坐标中的稳定短标识。 |
| `display_name` | `VARCHAR(256)` | - | 面向用户展示的名称。 |
| `summary` | `TEXT` | - | 面向用户展示的摘要。 |
| `owner_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL<br>UNIQUE(namespace_id, slug, owner_id) | 技能拥有者用户 ID。 |
| `source_skill_id` | `BIGINT` | - | 来源技能 ID。 |
| `visibility` | `VARCHAR(32)` | NOT NULL<br>SkillVisibility = PUBLIC, NAMESPACE_ONLY, PRIVATE | 技能可见范围。 |
| `status` | `VARCHAR(32)` | NOT NULL<br>SkillStatus = ACTIVE, HIDDEN, ARCHIVED | 当前生命周期状态。 |
| `latest_version_id` | `BIGINT` | FK -> skill_version(id) | 当前技能最新可安装版本 ID。 |
| `download_count` | `BIGINT` | NOT NULL | 累计下载次数。 |
| `star_count` | `INT` | NOT NULL | 累计星标数。 |
| `rating_avg` | `DECIMAL(3,2)` | NOT NULL | 平均评分。 |
| `rating_count` | `INT` | NOT NULL | 评分次数。 |
| `created_by` | `VARCHAR(128)` | FK -> user_account(id) | 创建该记录的用户 ID。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_by` | `VARCHAR(128)` | FK -> user_account(id) | 最后更新该记录的用户 ID。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |
| `hidden` | `BOOLEAN` | NOT NULL | 治理隐藏标记。 |
| `hidden_at` | `TIMESTAMPTZ` | - | 治理隐藏时间。 |
| `hidden_by` | `VARCHAR(128)` | FK -> user_account(id) | 执行隐藏的用户 ID。 |
| `subscription_count` | `INTEGER` | NOT NULL | 订阅人数。 |

### skill_version

技能的具体版本记录，承载状态流转、清单元数据、发布/下架信息。
相关 DTO：SkillVersionResponse、SkillVersionDetailResponse、ResolveVersionResponse、SkillLifecycleMutationResponse、ConfirmPublishRequest、SubmitReviewRequest、SkillVersionRereleaseRequest、CliPublishResponse、CliDryRunResponse、CliResolveResponse、ClawHubPublishResponse、ClawHubResolveResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_id` | `BIGINT` | FK -> skill(id)<br>NOT NULL<br>UNIQUE(skill_id, version) | 关联技能 ID。 |
| `version` | `VARCHAR(64)` | NOT NULL<br>UNIQUE(skill_id, version) | 技能语义版本号。 |
| `status` | `VARCHAR(32)` | NOT NULL<br>SkillVersionStatus = DRAFT, SCANNING, SCAN_FAILED, UPLOADED, PENDING_REVIEW, PUBLISHED, REJECTED, YANKED | 当前生命周期状态。 |
| `changelog` | `TEXT` | - | 版本变更说明。 |
| `parsed_metadata_json` | `JSONB` | - | 从 SKILL.md 解析出的元数据。 |
| `manifest_json` | `JSONB` | - | 发布包清单 JSON。 |
| `file_count` | `INT` | NOT NULL | 版本包含的文件数量。 |
| `total_size` | `BIGINT` | NOT NULL | 版本总字节数。 |
| `published_at` | `TIMESTAMPTZ` | - | 发布时间。 |
| `created_by` | `VARCHAR(128)` | FK -> user_account(id) | 创建该记录的用户 ID。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `yanked_at` | `TIMESTAMPTZ` | - | 版本下架时间。 |
| `yanked_by` | `VARCHAR(128)` | FK -> user_account(id) | 执行下架的用户 ID。 |
| `yank_reason` | `TEXT` | - | 下架原因。 |
| `bundle_ready` | `BOOLEAN` | NOT NULL | 版本归档包是否已准备好。 |
| `download_ready` | `BOOLEAN` | NOT NULL | 版本是否可下载。 |
| `requested_visibility` | `VARCHAR(20)` | SkillVisibility = PUBLIC, NAMESPACE_ONLY, PRIVATE | 用户请求发布的可见范围。 |

### skill_file

某个技能版本内的文件清单和对象存储位置。
相关 DTO：SkillFileResponse、SkillVersionCompareResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `version_id` | `BIGINT` | FK -> skill_version(id)<br>NOT NULL<br>UNIQUE(version_id, file_path) | 关联技能版本 ID。 |
| `file_path` | `VARCHAR(512)` | NOT NULL<br>UNIQUE(version_id, file_path) | 包内文件路径。 |
| `file_size` | `BIGINT` | NOT NULL | 文件字节数。 |
| `content_type` | `VARCHAR(128)` | - | 文件 MIME 类型。 |
| `sha256` | `VARCHAR(64)` | NOT NULL | 文件 SHA-256 摘要。 |
| `storage_key` | `VARCHAR(512)` | NOT NULL | 对象存储中的文件 key。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |

### skill_tag

技能内的命名标签，指向某个具体版本。
相关 DTO：TagRequest、TagResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_id` | `BIGINT` | FK -> skill(id)<br>NOT NULL<br>UNIQUE(skill_id, tag_name) | 关联技能 ID。 |
| `tag_name` | `VARCHAR(64)` | NOT NULL<br>UNIQUE(skill_id, tag_name) | 技能版本标签名。 |
| `version_id` | `BIGINT` | FK -> skill_version(id)<br>NOT NULL | 关联技能版本 ID。 |
| `created_by` | `VARCHAR(128)` | FK -> user_account(id) | 创建该记录的用户 ID。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |

### skill_version_stats

技能版本级下载统计。
相关 DTO：SkillVersionResponse、SkillDetailResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `skill_version_id` | `BIGINT` | PK<br>FK -> skill_version(id) | 关联技能版本 ID。 |
| `skill_id` | `BIGINT` | FK -> skill(id)<br>NOT NULL | 关联技能 ID。 |
| `download_count` | `BIGINT` | NOT NULL | 累计下载次数。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |

### skill_search_document

搜索索引用的扁平化技能文档。
相关 DTO：SkillSearchAppService.SearchResponse、CliSearchResponse、ClawHubSearchResponse、ClawHubSkillListResponse、ClawHubSkillResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_id` | `BIGINT` | FK -> skill(id)<br>NOT NULL<br>UNIQUE | 关联技能 ID。 |
| `namespace_id` | `BIGINT` | NOT NULL | 所属命名空间 ID。 |
| `namespace_slug` | `VARCHAR(64)` | NOT NULL | 冗余的命名空间 slug，用于搜索展示。 |
| `owner_id` | `VARCHAR(128)` | NOT NULL | 技能拥有者用户 ID。 |
| `title` | `VARCHAR(512)` | - | 标题或通知标题。 |
| `summary` | `TEXT` | - | 面向用户展示的摘要。 |
| `keywords` | `TEXT` | - | 搜索关键词。 |
| `search_text` | `TEXT` | - | 全文搜索文本。 |
| `visibility` | `VARCHAR(32)` | NOT NULL | 技能可见范围。 |
| `status` | `VARCHAR(32)` | NOT NULL | 当前生命周期状态。 |
| `updated_at` | `TIMESTAMP` | NOT NULL | 记录最后更新时间。 |
| `search_vector` | `tsvector` | - | PostgreSQL 全文检索向量。 |
| `semantic_vector` | `TEXT` | - | 语义检索向量文本存储。 |

### skill_storage_delete_compensation

技能删除后对象存储清理失败时的补偿任务。
相关 DTO：SkillDeleteResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_id` | `BIGINT` | - | 被删除技能的 ID 快照，未声明外键以便删除后补偿。 |
| `namespace` | `VARCHAR(128)` | NOT NULL | 保存 namespace 字段值。 |
| `slug` | `VARCHAR(128)` | NOT NULL | URL/坐标中的稳定短标识。 |
| `storage_keys_json` | `TEXT` | NOT NULL | 待删除对象存储 key 列表 JSON。 |
| `status` | `VARCHAR(20)` | NOT NULL<br>SkillStorageDeletionCompensationStatus = PENDING, COMPLETED | 当前生命周期状态。 |
| `attempt_count` | `INTEGER` | NOT NULL | 补偿尝试次数。 |
| `last_error` | `TEXT` | - | 最近一次失败原因。 |
| `last_attempt_at` | `TIMESTAMPTZ` | - | 最近一次补偿尝试时间。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |

## 审核、治理与安全

### review_task

技能版本发布审核任务。
相关 DTO：ReviewTaskRequest、ReviewTaskResponse、ReviewActionRequest、ReviewSkillDetailResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_version_id` | `BIGINT` | FK -> skill_version(id)<br>NOT NULL<br>UNIQUE WHERE status=PENDING | 关联技能版本 ID。 |
| `namespace_id` | `BIGINT` | FK -> namespace(id)<br>NOT NULL | 所属命名空间 ID。 |
| `status` | `VARCHAR(32)` | NOT NULL<br>ReviewTaskStatus = PENDING, APPROVED, REJECTED | 当前生命周期状态。 |
| `version` | `INT` | NOT NULL | 审核任务乐观锁版本号。 |
| `submitted_by` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL | 提交该请求的用户 ID。 |
| `reviewed_by` | `VARCHAR(128)` | FK -> user_account(id) | 执行审核的用户 ID。 |
| `review_comment` | `TEXT` | - | 审核备注。 |
| `submitted_at` | `TIMESTAMPTZ` | NOT NULL | 提交时间。 |
| `reviewed_at` | `TIMESTAMPTZ` | - | 审核完成时间。 |

### promotion_request

将某技能版本推荐/提升到目标命名空间的审核请求。
相关 DTO：PromotionRequestDto、PromotionResponseDto、PromotionActionRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `source_skill_id` | `BIGINT` | FK -> skill(id)<br>NOT NULL | 来源技能 ID。 |
| `source_version_id` | `BIGINT` | FK -> skill_version(id)<br>NOT NULL<br>UNIQUE WHERE status=PENDING | 来源技能版本 ID。 |
| `target_namespace_id` | `BIGINT` | FK -> namespace(id)<br>NOT NULL | 目标命名空间 ID。 |
| `target_skill_id` | `BIGINT` | FK -> skill(id) | 提升后生成或关联的目标技能 ID。 |
| `status` | `VARCHAR(32)` | NOT NULL<br>ReviewTaskStatus = PENDING, APPROVED, REJECTED | 当前生命周期状态。 |
| `version` | `INT` | NOT NULL | 晋升申请乐观锁版本号。 |
| `submitted_by` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL | 提交该请求的用户 ID。 |
| `reviewed_by` | `VARCHAR(128)` | FK -> user_account(id) | 执行审核的用户 ID。 |
| `review_comment` | `TEXT` | - | 审核备注。 |
| `submitted_at` | `TIMESTAMPTZ` | NOT NULL | 提交时间。 |
| `reviewed_at` | `TIMESTAMPTZ` | - | 审核完成时间。 |

### skill_report

用户提交的技能举报及后台处理结果。
相关 DTO：SkillReportSubmitRequest、SkillReportMutationResponse、AdminSkillReportSummaryResponse、AdminSkillReportActionRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_id` | `BIGINT` | FK -> skill(id)<br>NOT NULL | 关联技能 ID。 |
| `namespace_id` | `BIGINT` | FK -> namespace(id)<br>NOT NULL | 所属命名空间 ID。 |
| `reporter_id` | `VARCHAR(128)` | NOT NULL | 举报人用户 ID，SQL 未声明外键。 |
| `reason` | `VARCHAR(200)` | NOT NULL | 原因。 |
| `details` | `TEXT` | - | 补充说明。 |
| `status` | `VARCHAR(20)` | NOT NULL<br>SkillReportStatus = PENDING, RESOLVED, DISMISSED | 当前生命周期状态。 |
| `handled_by` | `VARCHAR(128)` | - | 处理人用户 ID，SQL 未声明外键。 |
| `handle_comment` | `TEXT` | - | 处理备注。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `handled_at` | `TIMESTAMPTZ` | - | 处理完成时间。 |

### security_audit

自动安全扫描结果，按技能版本和扫描器记录 verdict/finding。
相关 DTO：SecurityAuditResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_version_id` | `BIGINT` | FK -> skill_version(id)<br>NOT NULL | 关联技能版本 ID。 |
| `scan_id` | `VARCHAR(100)` | - | 外部扫描任务 ID。 |
| `scanner_type` | `VARCHAR(50)` | NOT NULL<br>ScannerType = SKILL_SCANNER(skill-scanner), CUSTOM(custom) | 扫描器类型。 |
| `verdict` | `VARCHAR(20)` | NOT NULL<br>SecurityVerdict = SAFE, SUSPICIOUS, DANGEROUS, BLOCKED | 扫描判定结果。 |
| `is_safe` | `BOOLEAN` | NOT NULL | 是否判定安全。 |
| `max_severity` | `VARCHAR(20)` | - | 最高问题严重级别。 |
| `findings_count` | `INT` | NOT NULL | 问题数量。 |
| `findings` | `JSONB` | NOT NULL | 扫描发现详情 JSON。 |
| `scan_duration_seconds` | `DOUBLE PRECISION` | - | 扫描耗时秒数。 |
| `scanned_at` | `TIMESTAMPTZ` | - | 扫描完成时间。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `deleted_at` | `TIMESTAMPTZ` | - | 软删除时间。 |

### profile_change_request

用户资料变更的机器/人工审核请求。
相关 DTO：UpdateProfileRequest、UpdateProfileResponse、ProfileReviewSummaryResponse、ProfileReviewMutationResponse、ProfileReviewRejectRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL | 关联用户 ID。 |
| `changes` | `JSONB` | NOT NULL | 请求变更字段和值的 JSON。 |
| `old_values` | `JSONB` | - | 变更前字段快照 JSON。 |
| `status` | `VARCHAR(32)` | NOT NULL<br>ProfileChangeStatus = PENDING, MACHINE_REJECTED, APPROVED, REJECTED, CANCELLED | 当前生命周期状态。 |
| `machine_result` | `VARCHAR(32)` | 机器审核结果 = PASS, FAIL, SKIPPED | 机器审核结果。 |
| `machine_reason` | `TEXT` | - | 机器审核原因。 |
| `reviewer_id` | `VARCHAR(128)` | FK -> user_account(id) | 处理资料变更的审核员用户 ID。 |
| `review_comment` | `TEXT` | - | 审核备注。 |
| `created_at` | `TIMESTAMP` | NOT NULL | 记录创建时间。 |
| `reviewed_at` | `TIMESTAMP` | - | 审核完成时间。 |

## 社交与标签

### skill_star

用户对技能的星标关系。
相关 DTO：SkillSummaryResponse、SkillDetailResponse、ClawHubStarResponse、ClawHubUnstarResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_id` | `BIGINT` | FK -> skill(id)<br>NOT NULL<br>UNIQUE(skill_id, user_id) | 关联技能 ID。 |
| `user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL<br>UNIQUE(skill_id, user_id) | 关联用户 ID。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |

### skill_rating

用户对技能的 1-5 分评分。
相关 DTO：SkillRatingRequest、SkillRatingStatusResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_id` | `BIGINT` | FK -> skill(id)<br>NOT NULL<br>UNIQUE(skill_id, user_id) | 关联技能 ID。 |
| `user_id` | `VARCHAR(128)` | FK -> user_account(id)<br>NOT NULL<br>UNIQUE(skill_id, user_id) | 关联用户 ID。 |
| `score` | `SMALLINT` | NOT NULL<br>CHECK(score >= 1 AND score <= 5) | 用户评分，取值 1 到 5。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |

### skill_subscription

用户对技能的订阅关系，用于更新通知。
相关 DTO：SkillSummaryResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_id` | `BIGINT` | FK -> skill(id)<br>NOT NULL<br>UNIQUE(skill_id, user_id) | 关联技能 ID。 |
| `user_id` | `VARCHAR(128)` | NOT NULL<br>UNIQUE(skill_id, user_id) | 订阅用户 ID，SQL 未声明外键。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |

### label_definition

平台管理的标签定义，例如推荐、特权标签。
相关 DTO：AdminLabelCreateRequest、AdminLabelUpdateRequest、LabelDefinitionResponse、SkillLabelDto、LabelSortOrderUpdateRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `slug` | `VARCHAR(64) UNIQUE` | NOT NULL<br>UNIQUE | URL/坐标中的稳定短标识。 |
| `type` | `VARCHAR(16)` | NOT NULL<br>LabelType = RECOMMENDED, PRIVILEGED<br>CHECK(type IN ('RECOMMENDED', 'PRIVILEGED') | 模型类型。 |
| `visible_in_filter` | `BOOLEAN` | NOT NULL | 是否在筛选器中展示。 |
| `sort_order` | `INTEGER` | NOT NULL | 标签排序权重。 |
| `created_by` | `VARCHAR(128)` | FK -> user_account(id) | 创建该记录的用户 ID。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |

### label_translation

标签的多语言展示文本。
相关 DTO：LabelTranslationItemRequest、LabelTranslationResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `label_id` | `BIGINT` | FK -> label_definition(id)<br>NOT NULL<br>UNIQUE(label_id, locale) | 关联标签定义 ID。 |
| `locale` | `VARCHAR(16)` | NOT NULL<br>UNIQUE(label_id, locale) | 翻译语言区域代码。 |
| `display_name` | `VARCHAR(128)` | NOT NULL | 面向用户展示的名称。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `updated_at` | `TIMESTAMPTZ` | NOT NULL | 记录最后更新时间。 |

### skill_label

技能与标签定义的关联关系。
相关 DTO：SkillLabelDto、LabelDefinitionResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `skill_id` | `BIGINT` | FK -> skill(id)<br>NOT NULL<br>UNIQUE(skill_id, label_id) | 关联技能 ID。 |
| `label_id` | `BIGINT` | FK -> label_definition(id)<br>NOT NULL<br>UNIQUE(skill_id, label_id) | 关联标签定义 ID。 |
| `created_by` | `VARCHAR(128)` | FK -> user_account(id) | 创建该记录的用户 ID。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |

## 通知、审计与幂等

### notification

新通知系统的用户通知记录。
相关 DTO：NotificationResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `recipient_id` | `VARCHAR(128)` | NOT NULL | 通知接收用户 ID，未声明数据库外键。 |
| `category` | `VARCHAR(32)` | NOT NULL<br>NotificationCategory = PUBLISH, REVIEW, PROMOTION, REPORT | 通知分类。 |
| `event_type` | `VARCHAR(64)` | NOT NULL | 通知事件类型。 |
| `title` | `VARCHAR(200)` | NOT NULL | 标题或通知标题。 |
| `body_json` | `TEXT` | - | 通知正文 JSON。 |
| `entity_type` | `VARCHAR(64)` | - | 关联业务实体类型。 |
| `entity_id` | `BIGINT` | - | 关联业务实体 ID。 |
| `status` | `VARCHAR(20)` | NOT NULL<br>NotificationStatus = UNREAD, READ | 当前生命周期状态。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `read_at` | `TIMESTAMPTZ` | - | 已读时间。 |

### notification_preference

用户在分类和渠道维度上的通知偏好。
相关 DTO：NotificationPreferenceResponse、NotificationPreferenceUpdateRequest

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `user_id` | `VARCHAR(128)` | NOT NULL<br>UNIQUE(user_id, category, channel) | 配置偏好的用户 ID，SQL 未声明外键。 |
| `category` | `VARCHAR(32)` | NOT NULL<br>UNIQUE(user_id, category, channel)<br>NotificationCategory = PUBLISH, REVIEW, PROMOTION, REPORT | 通知分类。 |
| `channel` | `VARCHAR(32)` | NOT NULL<br>UNIQUE(user_id, category, channel)<br>NotificationChannel = FEISHU, DINGTALK | 通知发送渠道。 |
| `enabled` | `BOOLEAN` | NOT NULL | 是否启用该偏好。 |

### user_notification

治理工作台使用的用户通知记录。
相关 DTO：GovernanceNotificationResponse、GovernanceInboxItemResponse、GovernanceSummaryResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `user_id` | `VARCHAR(128)` | NOT NULL | 治理通知接收用户 ID，未声明数据库外键。 |
| `category` | `VARCHAR(64)` | NOT NULL | 通知分类。 |
| `entity_type` | `VARCHAR(64)` | NOT NULL | 关联业务实体类型。 |
| `entity_id` | `BIGINT` | NOT NULL | 关联业务实体 ID。 |
| `title` | `VARCHAR(200)` | NOT NULL | 标题或通知标题。 |
| `body_json` | `TEXT` | - | 通知正文 JSON。 |
| `status` | `VARCHAR(20)` | NOT NULL<br>UserNotificationStatus = UNREAD, READ | 当前生命周期状态。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `read_at` | `TIMESTAMPTZ` | - | 已读时间。 |

### audit_log

操作审计日志，记录操作者、动作、目标和请求上下文。
相关 DTO：AuditLogItemResponse、GovernanceActivityItemResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `id` | `BIGSERIAL` | PK | 表内自增主键或业务主键。 |
| `actor_user_id` | `VARCHAR(128)` | FK -> user_account(id) | 执行操作的用户 ID。 |
| `action` | `VARCHAR(64)` | NOT NULL | 审计动作代码。 |
| `target_type` | `VARCHAR(64)` | - | 操作目标类型。 |
| `target_id` | `BIGINT` | - | 操作目标 ID。 |
| `request_id` | `VARCHAR(64)` | - | 请求追踪 ID 或幂等键。 |
| `client_ip` | `VARCHAR(64)` | - | 客户端 IP。 |
| `user_agent` | `VARCHAR(512)` | - | 客户端 User-Agent。 |
| `detail_json` | `JSONB` | - | 审计详情 JSON。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |

### idempotency_record

幂等请求记录，用于防止重复提交和缓存响应状态。
相关 DTO：ApiResponse<T>、MessageResponse

| 字段 | 类型 | 键/约束/枚举 | 说明 |
|---|---|---|---|
| `request_id` | `VARCHAR(64)` | PK | 请求追踪 ID 或幂等键。 |
| `resource_type` | `VARCHAR(64)` | NOT NULL | 幂等资源类型。 |
| `resource_id` | `BIGINT` | - | 幂等资源 ID。 |
| `status` | `VARCHAR(32)` | NOT NULL<br>IdempotencyStatus = PROCESSING, COMPLETED, FAILED | 当前生命周期状态。 |
| `response_status_code` | `INT` | - | 已缓存的响应 HTTP 状态码。 |
| `created_at` | `TIMESTAMPTZ` | NOT NULL | 记录创建时间。 |
| `expires_at` | `TIMESTAMPTZ` | NOT NULL | 过期时间。 |

## 接口层非持久化模型

下列类型会出现在 `docs/api-list.md` 中，但经源码和 Flyway SQL 对照，它们不是独立数据库表；它们是控制器请求体、通用响应包装、Redis 临时状态或 CLI/ClawHub 兼容投影。

| 类型 | 字段/结构 | 数据来源或落点 |
|---|---|---|
| `MessageResponse` | `message` | 通用操作结果文案；不持久化，可能被 `idempotency_record.response_status_code` 关联到缓存响应语义。 |
| `DirectLoginRequest` | `provider`、`username`、`password` | 直连登录输入，委派 `DirectAuthProvider` 建立会话；账号数据最终对应 `user_account` / `local_credential` 或外部身份提供方。 |
| `SessionBootstrapRequest` | `provider` | 被动会话恢复输入，委派 `PassiveSessionAuthenticator`；不新增数据库记录。 |
| `DeviceAuthController.TokenRequest` | `deviceCode` | CLI 设备授权轮询入参，读取 Redis 中的设备码状态。 |
| `DeviceAuthWebController.AuthorizeRequest` | `userCode` | 浏览器侧确认 CLI 设备授权的入参，更新 Redis 中的设备码状态。 |
| `DeviceCodeResponse` | `deviceCode`、`userCode`、`verificationUri`、`expiresIn`、`interval` | 设备码申请响应；状态写入 Redis 临时模型 `DeviceCodeData`。 |
| `DeviceTokenResponse` | `accessToken`、`tokenType`、`error` | 设备码授权成功后由 `ApiTokenService` 创建 `api_token` 元数据，并只在响应中返回明文 token。 |
| `DeviceCodeData` | `deviceCode`、`userCode`、`status`、`userId` | Redis 临时模型，key 前缀为 `device:code:`、`device:usercode:`、`device:claim:`；`status` 枚举值为 `PENDING`、`AUTHORIZED`、`USED`。 |
| `CliWhoAmIResponse`、`ClawHubWhoamiResponse` | CLI 为 `handle/displayName/email`，ClawHub 为 `user.handle/displayName/image` | 当前登录用户投影，来源于认证主体和 `user_account` 展示字段。 |
| `CliDeleteResponse`、`ClawHubDeleteResponse` | 删除是否成功、删除范围和技能坐标 | 技能删除命令结果；持久化影响在 `skill` 及 `skill_storage_delete_compensation`。 |
| `CliPublishResponse`、`CliDryRunResponse`、`ClawHubPublishResponse` | 发布坐标、版本、可见性、校验错误/警告或发布 ID | 技能包发布/校验投影；持久化落点是 `skill`、`skill_version`、`skill_file`。 |
| `CliResolveResponse`、`ClawHubResolveResponse` | 命名空间、slug、版本、版本 ID、指纹、下载地址或匹配版本 | 技能版本解析投影；来源于 `skill`、`skill_version`、`skill_version_stats`。 |
| `ClawHubSkillListResponse`、`ClawHubSkillResponse` | 技能摘要/详情、最新版本、owner、moderation | ClawHub 兼容层投影；来源于 `skill_search_document`、`skill`、`skill_version`、`user_account`、`security_audit`。 |
| `ClawHubStarResponse`、`ClawHubUnstarResponse` | `ok`、星标/取消星标结果和幂等状态 | 星标操作结果；持久化落点是 `skill_star`。 |
| `GovernanceSummaryResponse` | `pendingReviews`、`pendingPromotions`、`pendingReports`、`unreadNotifications` | 治理工作台聚合计数，来源于 `review_task`、`promotion_request`、`skill_report`、`user_notification`。 |

## 关键枚举汇总

- `account_merge_request.status`：账号合并状态 = PENDING, VERIFIED, COMPLETED, CANCELLED/EXPIRED（代码按字符串持久化）
- `idempotency_record.status`：IdempotencyStatus = PROCESSING, COMPLETED, FAILED
- `label_definition.type`：LabelType = RECOMMENDED, PRIVILEGED
- `namespace.status`：NamespaceStatus = ACTIVE, FROZEN, ARCHIVED
- `namespace.type`：NamespaceType = GLOBAL, TEAM
- `namespace_member.role`：NamespaceRole = OWNER, ADMIN, MEMBER
- `notification.category`：NotificationCategory = PUBLISH, REVIEW, PROMOTION, REPORT
- `notification.status`：NotificationStatus = UNREAD, READ
- `notification_preference.category`：NotificationCategory = PUBLISH, REVIEW, PROMOTION, REPORT
- `notification_preference.channel`：NotificationChannel = FEISHU, DINGTALK
- `profile_change_request.machine_result`：机器审核结果 = PASS, FAIL, SKIPPED
- `profile_change_request.status`：ProfileChangeStatus = PENDING, MACHINE_REJECTED, APPROVED, REJECTED, CANCELLED
- `promotion_request.status`：ReviewTaskStatus = PENDING, APPROVED, REJECTED
- `review_task.status`：ReviewTaskStatus = PENDING, APPROVED, REJECTED
- `security_audit.scanner_type`：ScannerType = SKILL_SCANNER(skill-scanner), CUSTOM(custom)
- `security_audit.verdict`：SecurityVerdict = SAFE, SUSPICIOUS, DANGEROUS, BLOCKED
- `skill.status`：SkillStatus = ACTIVE, HIDDEN, ARCHIVED
- `skill.visibility`：SkillVisibility = PUBLIC, NAMESPACE_ONLY, PRIVATE
- `skill_report.status`：SkillReportStatus = PENDING, RESOLVED, DISMISSED
- `skill_storage_delete_compensation.status`：SkillStorageDeletionCompensationStatus = PENDING, COMPLETED
- `skill_version.requested_visibility`：SkillVisibility = PUBLIC, NAMESPACE_ONLY, PRIVATE
- `skill_version.status`：SkillVersionStatus = DRAFT, SCANNING, SCAN_FAILED, UPLOADED, PENDING_REVIEW, PUBLISHED, REJECTED, YANKED
- `user_account.status`：UserStatus = ACTIVE, PENDING, DISABLED, MERGED
- `user_notification.status`：UserNotificationStatus = UNREAD, READ

## 关系要点

- 一个 `user_account` 可以绑定多个 `identity_binding`、`api_token`、`user_role_binding`、`namespace_member`，也可以拥有多个 `skill`。
- 一个 `namespace` 包含多个 `skill` 和 `namespace_member`，技能坐标由 `namespace.slug + skill.slug` 组成。
- 一个 `skill` 拥有多个 `skill_version`，并通过 `latest_version_id` 指向当前最新可安装版本。
- 一个 `skill_version` 拥有多个 `skill_file`，可被 `review_task`、`security_audit`、`skill_version_stats` 引用。
- `skill_star`、`skill_rating`、`skill_subscription` 都是 `user_account` 与 `skill` 的用户交互关系表，其中订阅表的 `user_id` 是逻辑用户引用。
- `label_definition` 通过 `skill_label` 与 `skill` 形成多对多关系，`label_translation` 存储标签多语言文案。
- `review_task` 管理发布审核，`promotion_request` 管理跨命名空间晋升，`skill_report` 管理举报治理，`audit_log` 留存操作轨迹。
