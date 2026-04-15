# Java 编程规范 - AI 专用优化版

## ⚠️ 强制阅读要求

> 🤖 **AI 助手特别注意**：
> 每次新会话开始前，**必须**完整阅读以下所有规范文件：
>
> 🔗 **必读规范文件**（按优先级排序）：
> 1. [AI 专用微服务工程结构规范.md](AI 专用微服务工程结构规范.md) - 项目结构和模块组织规范
> 2. [编程规范.md](编程规范.md) - 详细技术规范说明
> 3. [数据库规范.md](数据库规范.md) - 数据库设计和命名规范
> 4. [开发 - 微服务开发命名规范.md](开发 - 微服务开发命名规范.md) - 微服务命名规范
>
> ❗ **重要提醒**：未阅读上述文件前，不得生成任何代码！

## 📚 智能索引

### 🔧 基础配置
- [[SECTION:TECH_STACK]](#第一部分基础环境配置指令) - 技术栈要求
- [[SECTION:DEPENDENCY]](#工具工程必须使用其已有类禁止重复实现) - 依赖复用

### 🏗️ 架构规范
- [[SECTION:CONTROLLER]](#21-controller 层编程模板) - Controller 层
- [[SECTION:SERVICE]](#22-service 层编程模板) - Service 层
- [[SECTION:MAPPER]](#25-mapper 层编程模板) - Mapper 层

### 🔄 远程调用
- [[SECTION:FEIGN]](#31-feign 客户端生成规范) - Feign 客户端
- [[SECTION:FEIGN_IMPL]](#32-feign 客户端实现类模板) - Feign 实现

### 📦 数据对象
- [[SECTION:DTO]](#41-dto 生成规范) - DTO 规范
- [[SECTION:VO]](#42-vo 生成规范) - VO 规范
- [[SECTION:RESULT]](#43-result 规范) - DAO 层查询结果对象
- [[SECTION:QUERY]](#44-query 规范) - DAO 层查询条件对象

### 🔄 对象转换
- [[SECTION:WRAPPER]](#51-wrapper 生成规范) - Wrapper 转换

### ⚠️ 异常处理
- [[SECTION:EXCEPTION]](#61-统一异常处理规范) - 异常处理
- [[SECTION:STATUS_CODE]](#72-标准响应码映射) - 状态码规范

### 🧪 测试规范
- [[SECTION:UNIT_TEST]](#第七部分单元测试规范) - 单元测试要求

### ✅ 检查清单
- [[SECTION:CHECKLIST]](#第八部分 ai 编程检查清单) - 编程检查清单

---

## 第一部分：基础环境配置指令

### 1.1 技术栈强制要求

**AI 必须遵守的技术栈版本**：
```
Spring Boot: 3.2.12
Java 版本：17+
MyBatis-Plus: 3.5.8
Lombok: 启用
Swagger: 3.0
```

**工具工程（必须使用其已有类，禁止重复实现）**：
- **chery-dmp-tool**、**chery-dmp-tds-tool** 是两个独立的工具工程（非仅依赖名）。生成或修改代码时，必须优先使用这两个工程里已有的类和方法，提高复用、避免重复写相同逻辑、便于维护；若需工具方法或通用逻辑，先考虑从这两个工程中引用，不得在业务项目中再实现一份等价逻辑。
- **AI 须先了解可复用类**：生成代码前，先查《编程规范.md》中的 **1.3 工具工程常用类/包速查**；若工作区能打开 chery-dmp-tool、chery-dmp-tds-tool 源码，应在对应包下搜索是否已有可用的类或方法，再编写业务代码，避免重复造轮子。

**工具工程常用类速查（chery-dmp-tool，详见《编程规范.md》1.3）**：`UShareController`、`R`(com.chery.cherycloud.core.tool.api)、`AuthUtil`(com.chery.cherycloud.core.secure.utils)、`ServiceException`(com.chery.cherycloud.core.log.exception)、`UShareService`/`UShareServiceImpl`、`UShareMapper`、`BaseEntity`/`TenantEntity`、`BaseEntityWrapper`、`UShareCustomConstant.FEIGN_PREFIX`；chery-dmp-tds-tool 内为 TDS 专用工具与封装，按需查找。

**核心依赖类必须继承**：
```java
// Controller 层
public class XxxController extends UShareController

// Service 接口
public interface IXxxService extends UShareService<XxxEntity>

// Service 实现类  
public class XxxServiceImpl extends UShareServiceImpl<XxxMapper, XxxEntity> implements IXxxService

// Mapper 层
public interface XxxMapper extends UShareMapper<XxxEntity>

// Entity 实体
public class XxxEntity extends BaseEntity   // 或 TenantEntity（有租户字段 tenant_id 时）
```

### 1.2 统一响应对象规范

**所有接口返回值必须使用**：
```java
import com.chery.cherycloud.core.tool.api.R;

// 成功响应
return R.data(result);  // 返回数据
return R.success();     // 返回成功状态

// 失败响应  
return R.fail("错误信息");
return R.fail(错误码，"错误信息");
```

### 1.3 微服务命名规范

**服务命名**：
- 新微服务骨架以提供的 gen 工具为准
- 服务名称统一格式：`chery-legend-{module}`，其中 `{module}` 为服务名称
- 示例：`chery-legend-marketing`、`chery-legend-community`

**业务模块与包命名**：
- 微服务模块命名：`module-api`、`module-biz`、`module-test`、`module-manager`（或三方系统名称）
- `module-api`：主要存放实体、Feign 调用接口
- `module-biz`：主要存放 Controller、业务 Service、Mapper
- 业务包名按功能划分，如：user（用户）、customer（客服）、goods（商品）、store（门店）、order（订单）等

**公共能力组件命名**：
- 通用能力相关项目：`cherycloud-common-{module}`
- Starter 模式：`cherycloud-common-{module}-starter`

---

## 第二部分：三层架构编程指令

### 2.0 强制约定

- **用户信息**：需要当前登录用户信息时，必须从 **`com.chery.cherycloud.core.secure.utils.AuthUtil`** 工具类获取，禁止从请求参数、Header、Cookie、Session 等其它途径解析。
- **常用方法**（以该工具类实际 API 为准）：如 `AuthUtil.getUserId()`、`AuthUtil.getUsername()` 等；生成代码时使用该工具类已有方法，不得臆造。
- **数据源切换**：如当前服务支持多租户，Controller 必须使用 @TenantDS

### 2.1 Controller 层编程模板

**AI 生成 Controller 时必须遵循的模式**：

```java
import com.chery.cherycloud.core.boot.ctrl.UShareController;

@RestController
@RequestMapping("/模块名")  // 只写模块名，服务名由网关处理；URL 必须为常量字面量，禁止使用变量或动态拼接
@Tag(name = "业务名称", description = "功能描述")
public class XxxController extends UShareController {
    
    @Autowired
    private IXxxService xxxService;
    
    @Autowired
    private XxxWrapper xxxWrapper;  // 如果需要对象转换
    // 当前用户：见 2.0 约定，使用 AuthUtil.getUserId() / AuthUtil.getUsername() 等
    
    // 查询单个资源（使用路径变量传递 ID）
    // RESTful 示例：GET /v1/xxx/{id}
    @GetMapping("/{id}")
    @Operation(summary = "获取详情")
    public R<XxxVO> detail(@PathVariable("id") Long id) {
        XxxEntity entity = xxxService.getById(id);
        return R.data(xxxWrapper.entityVO(entity));
    }
    
    // 分页查询，XxxPageReq 继承 com.chery.cherycloud.core.mp.support.Query
    // RESTful 示例：GET /v1/xxx/list
    @GetMapping("/list")
    @Operation(summary = "分页查询")
    public R<IPage<XxxVO>> page(@RequestBody @Valid XxxPageReq pageReq) {
        Page<XxxEntity> page = new Page<>(pageReq.getCurrent(), pageReq.getSize());
        LambdaQueryWrapper<XxxEntity> wrapper = new LambdaQueryWrapper<>();
        // 添加查询条件
        if (StringUtils.isNotBlank(pageReq.getKeyword())) {
            wrapper.like(XxxEntity::getFieldName, pageReq.getKeyword());
        }
        IPage<XxxEntity> entityPage = xxxService.page(page, wrapper);
        IPage<XxxVO> voPage = entityPage.convert(xxxWrapper::entityVO);
        return R.data(voPage);
    }
    
    // 创建资源
    // RESTful 示例：POST /v1/xxx
    @PostMapping
    @Operation(summary = "创建资源")
    public R<XxxVO> add(@RequestBody @Valid XxxReq req) {
        XxxEntity entity = xxxWrapper.reqToEntity(req);
        boolean result = xxxService.save(entity);
        if (result) {
            return R.data(xxxWrapper.entityVO(entity));
        }
        return R.fail("创建失败");
    }
    
    // 更新资源
    // RESTful 示例：PUT /v1/xxx/{id}
    @PutMapping("/{id}")
    @Operation(summary = "更新资源")
    public R<XxxVO> update(@PathVariable("id") Long id, @RequestBody @Valid XxxReq req) {
        XxxEntity entity = xxxWrapper.reqToEntity(req);
        entity.setId(id);
        boolean result = xxxService.updateById(entity);
        if (result) {
            return R.data(xxxWrapper.entityVO(entity));
        }
        return R.fail("更新失败");
    }
    
    // 删除资源
    // RESTful 示例：DELETE /v1/xxx/{id}
    @DeleteMapping("/{id}")
    @Operation(summary = "删除资源")
    public R<Boolean> delete(@PathVariable("id") Long id) {
        boolean result = xxxService.removeById(id);
        if (result) {
            return R.data(true);
        }
        return R.fail("删除失败");
    }
}
```

**Controller 方法命名规范**：
- 获取单个对象：`get` 前缀，如 `getUser`
- 获取多个对象：`list` 前缀，复数结尾，如 `listUsers`
- 获取统计值：`count` 前缀，如 `countUsers`
- 插入：`save/insert` 前缀，如 `saveUser`
- 删除：`remove/delete` 前缀，如 `deleteUser`
- 修改：`update` 前缀，如 `updateUser`
- 分页：`page` 前缀，如 `pageUsers`

**RequestMapping 命名规范**：
- 模块名称跟上统一的版本号，以区别后续不同版本的接口划分（非必须项，第一次时可不加 V1）
- 所有 web 层的类上 `@RequestMapping` 为模块的名称，如：`@RequestMapping("user")`或`@RequestMapping("v1/user")`
- URL 单词与单词之间应用斜线（/）隔开，**禁止两个单词不区分大小写并在一起**
- 一个接口 URL 应简洁明了，不易过长，接口总长度最多不应超过 30-35 字符
- URL 给不同端 (B 端与 C 端) 的调用可添加端的路径予以区分，通用各端时此项非必选项
  - 示例：`/v1/user/b/userInfo`
- **必须使用 RESTful 方式命名**，禁止采用动词如 get 命名
  - 反例：`/v1/user/getUserInfo`
  - 正例：`/v1/user/userInfo`、`/v1/user/b/userInfo`

**RESTful 接口示例**：
```
GET /zoos：列出所有动物园
POST /zoos：新建一个动物园
GET /zoos/ID：获取某个指定动物园的信息
PUT /zoos/ID：更新某个指定动物园的信息（提供该动物园的全部信息）
PATCH /zoos/ID：更新某个指定动物园的信息（提供该动物园的部分信息）
DELETE /zoos/ID：删除某个动物园
GET /zoos/ID/animals：列出某个指定动物园的所有动物
DELETE /zoos/ID/animals/ID：删除某个指定动物园的指定动物
```

#### 租户级与平台级 API 设计规范

**租户级 URI 设计**：

- 存在版本段时，租户 ID 放在版本段后面；不存在版本段时，租户 ID 放在版本段位置
- Controller 方法中需通过 `@PathVariable` 获取租户 ID 参数
- 平台级 API 操作多租户时，在参数中传递租户 ID 即可，不在 URI 中区分

**示例代码**：

```java
// 租户级例子
@Api(tags = SwaggerApiConfig.USER)
@RestController("userController.v1")
@RequestMapping("/v1/{organizationId}/users")
public class UserController extends UShareController {
    
    @Autowired
    private IUserService userService;
    
    @Permission(level = ResourceLevel.ORGANIZATION)
    @ApiOperation(value = "租户级 - 用户查询")
    @GetMapping
    public R<Page<UserVO>> listUser(@PathVariable("organizationId") Long tenantId, 
                                    UserVO params,
                                    @SortDefault(value = User.FIELD_ID) PageRequest pageRequest) {
        params.setTenantId(tenantId);
        return Results.success(userRepository.selectAllocateUsers(params, pageRequest));
    }
}

// 平台级例子
@Api(tags = SwaggerApiConfig.SITE_USER)
@RestController("userSiteController.v1")
@RequestMapping("/v1/users")
public class UserSiteController extends UShareController {
    
    @Autowired
    private IUserService userService;
    
    @Permission(level = ResourceLevel.ORGANIZATION)
    @ApiOperation(value = "平台级 - 用户查询")
    @GetMapping
    public R<Page<UserVO>> listUser(@RequestParam Long tenantId, 
                                    UserVO params,
                                    @SortDefault(value = User.FIELD_ID) PageRequest pageRequest) {
        params.setTenantId(tenantId);
        return Results.success(userRepository.selectAllocateUsers(params, pageRequest));
    }
}
```

**平台级、租户级 API 类名规范**：

- 租户级 API 类名：`UserController.java`
- 平台级 API 类名：`UserSiteController.java`

**注意**：一个功能的 API 如果没有同时存在平台级和租户级的 API，可以不进行区分

**@Permission 注解说明**：

| 参数 | 说明 |
|------|------|
| code | 权限编码，默认取方法名称 |
| level | 接口层级，`ResourceLevel.SITE`(平台级)、`ResourceLevel.ORGANIZATION`(租户级) |
| permissionLogin | 是否登录可访问，设置为 true 时，只要用户登录就能访问，默认 false |
| permissionPublic | 是否公开接口，设置为 true 时，不需要登录就能访问，默认 false |
| permissionWithin | 是否内部接口，设置为 true 时，只允许服务内部调用，默认 false |
| tags | 权限标签 |

**权限标签设计自检**：
1. 哪些能是 public 的：比如登录、注册页面获取验证码
2. 哪些能是 login 的：比如查询导航栏菜单、公告、个人中心信息等
3. 哪些租户级会用全局：主要针对查询功能，比如租户需要查全局币种，平台也要查，这是两个 controller，可调用同一个查询方法，服务端代码实现复用

### 2.2 Service 层编程模板

**AI 生成 Service 时的标准模式**：

```java
import com.chery.cherycloud.core.mp.service.UShareService;

public interface IXxxService extends UShareService<XxxEntity> {
    
    /**
     * 创建资源
     * @param entity 资源实体
     * @return 是否成功
     */
    boolean createXxx(XxxEntity entity);
    
    /**
     * 修改资源
     * @param entity 资源实体
     * @return 是否成功
     */
    boolean updateXxx(XxxEntity entity);
    
    /**
     * 批量保存资源
     * @param entityList 资源实体列表
     * @return 是否成功
     */
    boolean saveBatchXxx(List<XxxEntity> entityList);
    
    /**
     * 分页查询资源
     * @param keyword 关键词
     * @param current 当前页
     * @param size 每页大小
     * @return 分页结果
     */
    IPage<XxxEntity> pageXxx(String keyword, int current, int size);
    
    /**
     * 列表查询资源
     * @param keyword 关键词
     * @return 资源列表
     */
    List<XxxEntity> listXxx(String keyword);
    
    /**
     * 根据 ID 获取资源详情
     * @param id 资源 ID
     * @return 资源实体
     */
    XxxEntity getXxxById(Long id);
    
    /**
     * 删除资源（逻辑删除）
     * @param id 资源 ID
     * @return 是否成功
     */
    boolean deleteXxx(Long id);
}
```

```java
import com.chery.cherycloud.core.mp.service.impl.UShareServiceImpl;
import com.chery.cherycloud.core.log.exception.ServiceException;

@Service
public class XxxServiceImpl extends UShareServiceImpl<XxxMapper, XxxEntity> implements IXxxService {
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean createXxx(XxxEntity entity) {
        // 参数校验
        if (Objects.isNull(entity)) {
            throw new ServiceException(400, "参数不能为空");
        }
        
        // 业务逻辑处理
        return this.save(entity);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateXxx(XxxEntity entity) {
        // 参数校验
        if (Objects.isNull(entity) || Objects.isNull(entity.getId())) {
            throw new ServiceException(400, "ID 不能为空");
        }
        
        // 检查资源是否存在
        XxxEntity existing = this.getById(entity.getId());
        if (Objects.isNull(existing)) {
            throw new ServiceException(404, "资源不存在");
        }
        
        return this.updateById(entity);
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean saveBatchXxx(List<XxxEntity> entityList) {
        if (CollectionUtils.isEmpty(entityList)) {
            throw new ServiceException(400, "批量保存列表不能为空");
        }
        return this.saveBatch(entityList);
    }
    
    @Override
    public IPage<XxxEntity> pageXxx(String keyword, int current, int size) {
        Page<XxxEntity> page = new Page<>(current, size);
        LambdaQueryWrapper<XxxEntity> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(XxxEntity::getFieldName, keyword);
        }
        
        return this.page(page, wrapper);
    }
    
    @Override
    public List<XxxEntity> listXxx(String keyword) {
        LambdaQueryWrapper<XxxEntity> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(XxxEntity::getFieldName, keyword);
        }
        
        return this.list(wrapper);
    }
    
    @Override
    public XxxEntity getXxxById(Long id) {
        if (Objects.isNull(id) || id <= 0) {
            throw new ServiceException(400, "ID 参数无效");
        }
        
        XxxEntity entity = this.getById(id);
        if (Objects.isNull(entity)) {
            throw new ServiceException(404, "资源不存在");
        }
        
        return entity;
    }
    
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean deleteXxx(Long id) {
        if (Objects.isNull(id) || id <= 0) {
            throw new ServiceException(400, "ID 参数无效");
        }
        
        XxxEntity existing = this.getById(id);
        if (Objects.isNull(existing)) {
            throw new ServiceException(404, "资源不存在");
        }
        
        // 逻辑删除
        return this.removeById(id);
    }
}

```

### 2.3 Entity 实体类编程模板

**AI 生成 Entity 时的标准模式**：

```java
import com.baomidou.mybatisplus.annotation.TableName;
import com.chery.cherycloud.core.mp.base.BaseEntity;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Date;

/**
 * Xxx 实体类
 *
 * @author AI Assistant
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("table_name")
@Schema(description = "Xxx 实体")
public class XxxEntity extends BaseEntity{

    private static final long serialVersionUID = 1L;

    /**
     * 字段名称
     */
    @Schema(description = "字段描述")
    private String fieldName;

    /**
     * 数值字段
     */
    @Schema(description = "数值字段描述")
    private Integer numberField;

    /**
     * 金额字段
     */
    @Schema(description = "金额字段描述")
    private BigDecimal amount;

    /**
     * 状态字段
     */
    @Schema(description = "状态字段描述：0-状态 1，1-状态 2")
    private Integer status;

    /**
     * 时间字段
     */
    @Schema(description = "时间字段描述")
    private Date timeField;

    /**
     * 备注字段
     */
    @Schema(description = "备注字段描述")
    private String remark;
}
```

### 2.5 Mapper 层编程模板

**AI 生成 Mapper 的标准规范**：

```java
import com.chery.cherycloud.core.mp.mapper.UShareMapper;

@Mapper
public interface XxxMapper extends UShareMapper<XxxEntity> {
    
    // 标准方法命名模式
    XxxEntity selectById(Long id);
    
    List<XxxEntity> selectListByCondition(@Param("wrapper") Wrapper<XxxEntity> wrapper);
    
    int insertBatch(@Param("list") List<XxxEntity> entityList);
    
    int updateByCondition(@Param("entity") XxxEntity entity, 
                         @Param("wrapper") Wrapper<XxxEntity> wrapper);
    
    int deleteByCondition(@Param("wrapper") Wrapper<XxxEntity> wrapper);
}
```

---

## 第三部分：远程调用编程指令

### 3.1 Feign 客户端生成规范

**Feign 客户端命名规范**：I + 功能 + Client，例如：`IUserClient`
**URL 格式规范**：`/feign/client/{用途}/{接口}`，使用常量 `UShareCustomConstant.FEIGN_PREFIX` 作为统一前缀

**⚠️ 重要约束条件**：
- **禁止使用 Map 作为 Feign 接口的输入输出参数**
- **必须使用具体的 DTO 对象**以保证类型安全和代码可读性
- **参数传递必须明确且可维护**

**AI 生成 Feign 客户端的模板**：

```java
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
/**
 * Xxx 服务 Feign 客户端
 */
@FeignClient(name = "xxx-service", fallback = XxxClientFallback.class)
@ConditionalOnProperty(prefix = "ushare.architecture",name="mode",havingValue= "microservice",matchIfMissing = true)
public interface IXxxClient {
    
    /**
     * 创建资源
     */
    @PostMapping(value = UShareCustomConstant.FEIGN_PREFIX + "/xxx/create")
    R<XxxRespDTO> createXxx(@RequestBody @Valid XxxReqDTO request);
    
    /**
     * 获取详情
     */
    @GetMapping(value = UShareCustomConstant.FEIGN_PREFIX + "/xxx/detail")
    R<XxxRespDTO> getXxxDetail(@RequestParam("id") Long id);
    
    /**
     * 分页查询
     */
    @GetMapping(value = UShareCustomConstant.FEIGN_PREFIX + "/xxx/page")
    R<IPage<XxxRespDTO>> pageXxx(xxxPageReqDTO request);
}
```

**对应的 Fallback 实现**：

```java
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
@Component
@ConditionalOnProperty(prefix = "ushare.architecture",name="mode",havingValue= "microservice",matchIfMissing = true)
public class XxxClientFallback implements IXxxClient {
    
    @Override
    public R<XxxRespDTO> createXxx(XxxReqDTO request) {
        log.error("调用 xxx 服务创建接口失败");
        return R.fail("xxx 服务暂时不可用");
    }
    
    @Override
    public R<XxxRespDTO> getXxxDetail(Long id) {
        log.error("调用 xxx 服务获取详情接口失败，id: {}", id);
        return R.fail("xxx 服务暂时不可用");
    }
    
    @Override
    public R<IPage<XxxRespDTO>> pageXxx(xxxPageReqDTO request) {
        log.error("调用 xxx 服务分页查询接口失败");
        return R.fail("xxx 服务暂时不可用");
    }
}
```

### 3.2 Feign 客户端实现类模板

**实现类命名规范**：功能 + ClientImpl，例如：`UserClientImpl`
**位置要求**：放在 Service 模块的 feign 包中
**注解要求**：使用`@Component`注解标记为 Spring 组件

```java
/**
 * Xxx 服务 Feign 客户端实现类
 */
@Component
public class XxxClientImpl implements IXxxClient {
    
    @Autowired
    private IXxxService xxxService;
    
    @Autowired
    private XxxWrapper xxxWrapper;
    
    @Override
    public R<XxxRespDTO> createXxx(XxxReqDTO request) {
        try {
            // 参数验证
            if (request == null) {
                return R.fail(400, "请求参数不能为空");
            }
            
            // 业务逻辑处理
            XxxEntity entity = xxxWrapper.reqToEntity(request);
            boolean result = xxxService.save(entity);
            
            if (result) {
                XxxRespDTO respDTO = xxxWrapper.entityToRespDTO(entity);
                return R.data(201, respDTO, "创建成功");
            }
            return R.fail(500, "创建失败");
            
        } catch (ServiceException e) {
            log.error("创建 Xxx 业务异常", e);
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("创建 Xxx 系统异常", e);
            return R.fail(500, "系统内部错误");
        }
    }
    
    @Override
    public R<XxxRespDTO> detail(Long id) {
        try {
            if (id == null || id <= 0) {
                return R.fail(400, "ID 参数无效");
            }
            
            XxxEntity entity = xxxService.getById(id);
            if (entity == null) {
                return R.fail(404, "资源不存在");
            }
            
            XxxRespDTO respDTO = xxxWrapper.entityToRespDTO(entity);
            return R.data(respDTO);
            
        } catch (ServiceException e) {
            log.error("获取 Xxx 详情业务异常，id: {}", id, e);
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("获取 Xxx 详情系统异常，id: {}", id, e);
            return R.fail(500, "系统内部错误");
        }
    }
    
    @Override
    public R<IPage<XxxRespDTO>> pageXxx(xxxxPageReqDTO request) {
        try {
            // 参数处理
            current = request.getCurrent() != null ? request.getCurrent() : 1;
            size = request.getSize() != null ? request.getSize() : 10;
            
            if (current <= 0 || size <= 0) {
                return R.fail(400, "分页参数无效");
            }
            
            // 分页查询
            Page<XxxEntity> page = new Page<>(current, size);
            LambdaQueryWrapper<XxxEntity> wrapper = new LambdaQueryWrapper<>();
            
            if (StringUtils.isNotBlank(keyword)) {
                wrapper.like(XxxEntity::getName, keyword)
                       .or()
                       .like(XxxEntity::getCode, keyword);
            }
            
            IPage<XxxEntity> entityPage = xxxService.page(page, wrapper);
            IPage<XxxRespDTO> respPage = entityPage.convert(xxxWrapper::entityToRespDTO);
            
            return R.data(respPage);
            
        } catch (ServiceException e) {
            log.error("分页查询 Xxx 业务异常", e);
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询 Xxx 系统异常", e);
            return R.fail(500, "系统内部错误");
        }
    }
}
```

---

## 第四部分：数据传输对象编程指令

### 4.1 DTO 生成规范

**DTO 包结构规范**：
- 请求 DTO 应放置在 `dto.request` 包下
- 响应 DTO 应放置在 `dto.response` 包下
- 共享 DTO 可放置在 `dto` 根包下

**序列化要求**：
- 所有 DTO、VO、Entity 类都必须实现 `Serializable` 接口
- 添加 `serialVersionUID` 版本号字段，初始值设为 `1L`
- 这样可以确保对象在网络传输和持久化时的兼容性

**请求 DTO 模板**：
```java
import java.io.Serializable;
import jakarta.validation.constraints.*;

@Data
@Schema(description = "创建 Xxx 请求 DTO")
public class XxxReqDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "字段描述", required = true)
    @NotBlank(message = "字段不能为空")
    @Length(min = 1, max = 50, message = "长度必须在 1-50 之间")
    private String fieldName;
    
    @Schema(description = "邮箱字段")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @Schema(description = "手机号字段")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}
```

**响应 DTO 模板**：
```java
import java.io.Serializable;

@Data
@Schema(description = "Xxx 响应 DTO")
public class XxxRespDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "ID")
    private Long id;
    
    @Schema(description = "字段名称")
    private String fieldName;
    
    @Schema(description = "创建时间")
    private Date createTime;
}
```

### 4.2 VO 生成规范

**VO 类命名规范**：功能 + VO，例如：`UserVO`
**位置要求**：放在 `model.vo` 包中
**用途说明**：VO 是专门用于 Controller 返回给前端的视图对象

```java
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Xxx 视图对象
 */
@Data
@Schema(description = "Xxx 视图对象")
public class XxxVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "ID")
    private Long id;
    
    @Schema(description = "名称")
    private String name;
    
    @Schema(description = "状态")
    private Integer status;
}
```

### 4.3 Result 规范

**Result 对象**：DAO 层多表关联查询结果
**命名规范**：XxxResult
**位置要求**：放在 `model.result` 包中

```java
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Xxx 查询结果对象
 */
@Data
@Schema(description = "Xxx 查询结果")
public class XxxResult implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "用户信息")
    private UserVO user;
    
    @Schema(description = "订单信息")
    private OrderVO order;
    
    @Schema(description = "商品信息")
    private List<ProductVO> products;
}
```

### 4.4 Query 规范

**Query 对象**：DAO 层多表关联查询条件
**命名规范**：XxxQuery
**位置要求**：放在 `model.query` 包中

```java
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * Xxx 查询条件对象
 */
@Data
@Schema(description = "Xxx 查询条件")
public class XxxQuery implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "用户 ID")
    private Long userId;
    
    @Schema(description = "订单状态")
    private Integer orderStatus;
    
    @Schema(description = "关键词")
    private String keyword;
}
```

---

## 第五部分：对象转换编程指令

### 5.1 Wrapper 生成规范

**Wrapper 类命名规范**：功能 + Wrapper，例如：`UserWrapper`
**位置要求**：放在 `wrapper` 包中
**用途说明**：负责 Entity、VO、DTO 之间的转换

```java
import org.springframework.stereotype.Component;
import com.chery.cherycloud.core.mp.base.BaseEntityWrapper;

/**
 * Xxx 对象转换包装器
 */
@Component
public class XxxWrapper extends BaseEntityWrapper<XxxEntity, XxxVO> {
    
    @Autowired
    private XxxConverter xxxConverter;
    
    /**
     * Entity 转 VO
     */
    public XxxVO entityVO(XxxEntity entity) {
        if (entity == null) {
            return null;
        }
        return xxxConverter.entityToVO(entity);
    }
    
    /**
     * DTO 转 Entity
     */
    public XxxEntity reqToEntity(XxxReqDTO reqDTO) {
        if (reqDTO == null) {
            return null;
        }
        return xxxConverter.reqToEntity(reqDTO);
    }
    
    /**
     * Entity 转 DTO
     */
    public XxxRespDTO entityToRespDTO(XxxEntity entity) {
        if (entity == null) {
            return null;
        }
        return xxxConverter.entityToRespDTO(entity);
    }
}
```

---

## 第六部分：异常处理与响应规范

### 6.1 统一异常处理规范

**禁止在 Controller 层手动捕获异常**，应让异常自然抛出，由全局异常处理器统一处理

**使用 ServiceException 抛出业务异常**：
```java
import com.chery.cherycloud.core.log.exception.ServiceException;

// 参数校验失败
if (entity == null) {
    throw new ServiceException(400, "参数不能为空");
}

// 资源不存在
if (existing == null) {
    throw new ServiceException(404, "资源不存在");
}

// 业务规则校验失败
if (!hasPermission) {
    throw new ServiceException(403, "没有操作权限");
}
```

### 7.2 标准响应码映射

**常用响应码**：
- 200：成功
- 201：创建成功
- 202：已接受
- 204：无内容
- 400：参数错误
- 401：未授权
- 403：禁止访问
- 404：资源不存在
- 409：资源冲突
- 410：资源过期
- 405：方法不支持
- 422：未处理实体
- 500：服务器内部错误
- 503：服务不可用

---

## 第七部分：单元测试规范

### 7.1 测试类结构要求

**测试类命名规范**：
- Controller 测试：XxxControllerTest
- Service 测试：XxxServiceImplTest
- Mapper 测试：XxxMapperTest
- Feign 客户端测试：XxxClientImplTest

**测试类基础结构**：
```java
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class XxxServiceImplTest {
    
    @Autowired
    private IXxxService xxxService;
    
    @MockBean
    private XxxMapper xxxMapper;
    
    @Test
    void testCreateXxx_Success() {
        // Given
        XxxEntity entity = new XxxEntity();
        entity.setName("测试名称");
        
        when(xxxMapper.insert(any())).thenReturn(1);
        
        // When
        boolean result = xxxService.save(entity);
        
        // Then
        assertThat(result).isTrue();
        verify(xxxMapper).insert(any());
    }
    
    @Test
    void testCreateXxx_Failure() {
        // Given
        XxxEntity entity = new XxxEntity();
        when(xxxMapper.insert(any())).thenReturn(0);
        
        // When
        boolean result = xxxService.save(entity);
        
        // Then
        assertThat(result).isFalse();
    }
}
```

### 7.2 Controller 层测试模板

```java
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import static org.mockito.Mockito.*;

@WebMvcTest(XxxController.class)
class XxxControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private IXxxService xxxService;
    
    @Test
    void testDetail_Success() throws Exception {
        // Given
        Long id = 1L;
        XxxEntity entity = new XxxEntity();
        entity.setId(id);
        entity.setName("测试名称");
        
        when(xxxService.getById(id)).thenReturn(entity);
        
        // When & Then
        mockMvc.perform(MockMvcRequestBuilders.get("/xxx/detail")
                .param("id", String.valueOf(id)))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(200))
            .andExpect(MockMvcResultMatchers.jsonPath("$.data.name").value("测试名称"));
        
        verify(xxxService).getById(id);
    }
    
    @Test
    void testDetail_NotFound() throws Exception {
        // Given
        Long id = 999L;
        when(xxxService.getById(id)).thenReturn(null);
        
        // When & Then
        mockMvc.perform(MockMvcRequestBuilders.get("/xxx/detail")
                .param("id", String.valueOf(id)))
            .andExpect(MockMvcResultMatchers.status().isOk())
            .andExpect(MockMvcResultMatchers.jsonPath("$.code").value(404));
        
        verify(xxxService).getById(id);
    }
}
```

### 7.3 Service 层测试模板

```java
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@SpringBootTest
class XxxServiceImplTest {
    
    @Autowired
    private IXxxService xxxService;
    
    @MockBean
    private XxxMapper xxxMapper;
    
    @Test
    void testGetXxxById_Success() {
        // Given
        Long id = 1L;
        XxxEntity expectedEntity = new XxxEntity();
        expectedEntity.setId(id);
        expectedEntity.setName("测试名称");
        
        when(xxxMapper.selectById(id)).thenReturn(expectedEntity);
        
        // When
        XxxEntity result = xxxService.getById(id);
        
        // Then
        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(id);
        assertThat(result.getName()).isEqualTo("测试名称");
    }
    
    @Test
    void testGetXxxById_NotFound() {
        // Given
        Long id = 999L;
        when(xxxMapper.selectById(id)).thenReturn(null);
        
        // When & Then
        assertThatThrownBy(() -> xxxService.getXxxById(id))
            .isInstanceOf(ServiceException.class)
            .hasFieldOrPropertyWithValue("code", 404)
            .hasMessage("资源不存在");
    }
    
    @Test
    void testGetXxxById_InvalidId() {
        // Given
        Long id = null;
        
        // When & Then
        assertThatThrownBy(() -> xxxService.getXxxById(id))
            .isInstanceOf(ServiceException.class)
            .hasFieldOrPropertyWithValue("code", 400)
            .hasMessage("ID 参数无效");
    }
}
```

### 7.4 Feign 客户端测试模板

```java
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class XxxClientImplTest {
    
    @Autowired
    private IXxxClient xxxClient;
    
    @MockBean
    private IXxxService xxxService;
    
    @Test
    void testCreateXxx_Success() {
        // Given
        XxxReqDTO request = new XxxReqDTO();
        request.setName("测试名称");
        
        XxxEntity savedEntity = new XxxEntity();
        savedEntity.setId(1L);
        savedEntity.setName("测试名称");
        
        when(xxxService.save(any(XxxEntity.class))).thenReturn(true);
        
        // When
        R<XxxRespDTO> result = xxxClient.createXxx(request);
        
        // Then
        assertThat(result.isSuccess()).isTrue();
        assertThat(result.getData()).isNotNull();
        verify(xxxService).save(any(XxxEntity.class));
    }
    
    @Test
    void testCreateXxx_ServiceException() {
        // Given
        XxxReqDTO request = new XxxReqDTO();
        when(xxxService.save(any(XxxEntity.class)))
            .thenThrow(new ServiceException(400, "业务异常"));
        
        // When
        R<XxxRespDTO> result = xxxClient.createXxx(request);
        
        // Then
        assertThat(result.isSuccess()).isFalse();
        assertThat(result.getCode()).isEqualTo(400);
        assertThat(result.getMsg()).isEqualTo("业务异常");
    }
}
```

### 7.5 测试覆盖率要求

- **Controller 层**：100% 路径覆盖，包括正常流程和异常流程
- **Service 层**：核心业务方法 100% 覆盖，边界条件测试
- **Mapper 层**：关键 SQL 查询方法 100% 覆盖
- **Feign 客户端**：所有接口方法 100% 覆盖，包括成功和失败场景

### 7.6 测试验证标准

- [ ] 所有测试用例通过
- [ ] 代码覆盖率报告生成
- [ ] 关键业务路径 100% 覆盖
- [ ] 异常处理场景充分测试
- [ ] 性能测试通过基本要求

---

## 第八部分：API 注释规范

### 8.1 @Tag 注解规范

**命名规则**：`模块或菜单 - 说明`，且不要跟相关接口无意义的字样

**要求**：
- 反例：商城 - 礼品申请相关接口，系统 - 用户管理相关接口
- 正例：商城 - 礼品申请，系统管理 - 部门管理
- 描述字符不宜过长，总字符最长不超过 30 个字符

**示例**：
```java
@Tag(description = "dept", name = "系统管理 - 部门管理")
```

### 8.2 @Operation 注解规范

**命名规则**：`[使用端]-接口说明`，且不要跟接口或功能无意义的字样

**要求**：
- 反例：根据用户编码获得用户信息
- 正例：`[PC 端]-根据用户编码获得用户信息`
- 仅 summary/value 字段需要加使用端，而描述无须加入
- 描述字符不宜过长，总字符最长不超过 50 个字符

**示例**：
```java
@Operation(summary = "[PC 端]-提交礼品申请")
```

### 8.3 @Schema 注解规范

**要求**：
- 与数据库字段描述一致
- 单个字符长度不应超过 30 个字符

**示例**：
```java
@Schema(description ="课程编号")
private String courseCode;
```

---

## 第九部分：数据库脚本规范

### 9.1 数据库脚本存放要求

**存放位置**（二选一）：
1. 项目根目录 `db` 文件夹
2. 项目的 `resources/db/migration` 目录中

**文件命名规范**：
- 首次项目应仅有 `create-table`与`init-data` 两个脚本文件
- 分别加以序号开头，并需配有 README

**目录结构示例**：
```
db/
├── 1create-table.sql          # 初始建表脚本
├── 2init-data.sql             # 初始数据脚本
├── 3alert-table-path-0530.sql # 版本上线后的表结构更改
├── 4alert-table-path-0630.sql # 版本上线后的表结构更改
└── README.md                  # 数据库变更记录
```

**重要提醒**：
- 数据库脚本禁止私传给个人
- 统一上传至项目中
- 每次表结构变更都需要更新 README 文档

---

## 第十部分：AI 编程检查清单

### 10.1 生成代码前的自我检查

**✅ 类继承检查**：
- [ ] Controller 是否继承 UShareController
- [ ] Service 是否继承 UShareService 和 UShareServiceImpl
- [ ] Mapper 是否继承 UShareMapper
- [ ] Entity 是否继承 BaseEntity 或 TenantEntity

**✅ 响应格式检查**：
- [ ] 所有接口返回 R<T>对象
- [ ] 成功使用 R.data()，失败使用 R.fail()
- [ ] 不在 Controller 层手动捕获异常

**✅ 命名规范检查**：
- [ ] 方法名使用标准动词前缀（get、list、page、save 等）
- [ ] 类名符合 I 接口、Impl 实现的规范
- [ ] 包名结构正确（controller、service、mapper 等）
- [ ] URL 符合 RESTful 规范，不使用动词
- [ ] URL 长度不超过 30-35 字符
- [ ] @Tag、@Operation、@Schema 注解符合规范

**✅ 技术规范检查**：
- [ ] Service 方法添加@Transactional 注解
- [ ] 使用 LambdaQueryWrapper 构建查询条件
- [ ] DTO 对象使用验证注解
- [ ] 正确使用 BeanUtil 进行对象转换
- [ ] 需要当前登录用户时，仅通过 `AuthUtil`（com.chery.cherycloud.core.secure.utils.AuthUtil）获取，未从请求参数/Header 等解析
- [ ] 多表关联查询使用 Result 对象返回结果，使用 Query 对象封装查询条件

### 10.2 常见错误预防

**🚫 禁止事项**：
- 不要在 Controller 中直接返回 Entity 对象
- 不要让 VO 类继承 Entity 类
- 不要在 Service 中手动处理事务（使用@Transactional）
- 不要忽略参数验证注解
- 不要在 Mapper 中写复杂业务逻辑
- **禁止在 Controller 的 URL 中使用 Java 变量或运行时拼接**：URL 必须为常量字面量，传参使用 `@PathVariable`（如 `/{id}`）或 `@RequestParam`
- 禁止使用 Map 作为 Feign 接口的输入输出参数
- 禁止两个 URL 单词不区分大小写并在一起
- 禁止数据库脚本私传给个人

**✅ 推荐做法**：
- 始终使用 Wrapper 进行 Entity 到 VO 的转换
- 合理使用 DTO 封装请求和响应数据
- 充分利用 UShareController、UShareService、UShareMapper 提供的基础方法
- 遵循统一的异常处理机制
- 数据库脚本统一上传至项目的 db 目录或 resources/db/migration 目录

---

## 📋 总结

本规范文档已针对 AI 代码生成进行了深度优化：
- 提供了明确的编程模板和指令
- 定义了标准的代码生成模式
- 包含了完整的检查清单
- 给出了具体的实现示例
- **增加了强制的单元测试规范要求**
- **整合了微服务开发命名规范**

## ⚠️ 最终强制提醒

> 🤖 **AI 助手最后确认**：
>
> 在生成任何代码之前，请再次确认：
> ✅ 已完整阅读所有必读规范文件
> ✅ 理解并记住了所有技术栈要求
> ✅ 掌握了所有命名和结构规范
> ✅ 准备好严格按照模板生成代码
> ✅ **理解并记住单元测试的强制要求**
>
> **违反此要求将导致代码不符合项目标准！**

**AI 在生成代码时应严格按照以上规范执行，确保生成的代码符合项目标准。**

**版本**: 4.0.0-AI 专用整合版  
**适用对象**: AI 代码生成助手  
**更新时间**: 2026 年 2 月  
**整合来源**: 《AI 编程助手.md》+《开发 - 微服务开发命名规范.md》
