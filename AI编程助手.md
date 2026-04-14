# Java编程规范 - AI专用优化版

## ⚠️ 强制阅读要求

> 🤖 **AI助手特别注意**：
> 每次新会话开始前，**必须**完整阅读以下所有规范文件：
>
> 🔗 **必读规范文件**（按优先级排序）：
> 1. [编程规范.md](编程规范.md) - 详细技术规范说明
> 2. [数据库规范.md](数据库规范.md) - 数据库设计和命名规范
>
> ❗ **重要提醒**：未阅读上述文件前，不得生成任何代码！

## 📚 智能索引

### 🔧 基础配置
- [[SECTION:TECH_STACK]](#第一部分基础环境配置指令) - 技术栈要求
- [[SECTION:DEPENDENCY]](#工具工程必须使用其已有类禁止重复实现) - 依赖复用

### 🏗️ 架构规范
- [[SECTION:CONTROLLER]](#21-controller层编程模板) - Controller层
- [[SECTION:SERVICE]](#22-service层编程模板) - Service层
- [[SECTION:MAPPER]](#25-mapper层编程模板) - Mapper层

### 🔄 远程调用
- [[SECTION:FEIGN]](#31-feign客户端生成规范) - Feign客户端
- [[SECTION:FEIGN_IMPL]](#32-feign客户端实现类模板) - Feign实现

### 📦 数据对象
- [[SECTION:DTO]](#41-dto生成规范) - DTO规范
- [[SECTION:VO]](#42-vo生成规范) - VO规范
- [[SECTION:RESULT]](#43-result规范) - DAO层查询结果对象
- [[SECTION:QUERY]](#44-query规范) - DAO层查询条件对象

### 🔄 对象转换
- [[SECTION:WRAPPER]](#51-wrapper生成规范) - Wrapper转换

### ⚠️ 异常处理
- [[SECTION:EXCEPTION]](#61-统一异常处理规范) - 异常处理
- [[SECTION:STATUS_CODE]](#72-标准响应码映射) - 状态码规范

### 🧪 测试规范
- [[SECTION:UNIT_TEST]](#第七部分单元测试规范) - 单元测试要求

### ✅ 检查清单
- [[SECTION:CHECKLIST]](#第八部分ai编程检查清单) - 编程检查清单

---

## 第一部分：基础环境配置指令

### 1.1 技术栈强制要求

**AI必须遵守的技术栈版本**：
```
Spring Boot: 3.2.12
Java版本: 17+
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
// Controller层
public class XxxController extends UShareController

// Service接口
public interface IXxxService extends UShareService<XxxEntity>

// Service实现类  
public class XxxServiceImpl extends UShareServiceImpl<XxxMapper, XxxEntity> implements IXxxService

// Mapper层
public interface XxxMapper extends UShareMapper<XxxEntity>

// Entity实体
public class XxxEntity extends BaseEntity   // 或 TenantEntity（有租户字段tenant_id时）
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
return R.fail(错误码, "错误信息");
```

---

## 第二部分：三层架构编程指令

### 2.0 强制约定

- **用户信息**：需要当前登录用户信息时，必须从 **`com.chery.cherycloud.core.secure.utils.AuthUtil`** 工具类获取，禁止从请求参数、Header、Cookie、Session 等其它途径解析。
- **常用方法**（以该工具类实际 API 为准）：如 `AuthUtil.getUserId()`、`AuthUtil.getUsername()` 等；生成代码时使用该工具类已有方法，不得臆造。
- **数据源切换**：如当前服务支持多租户，Controller必须使用 @TenantDS

### 2.1 Controller层编程模板

**AI生成Controller时必须遵循的模式**：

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
    
    // 查询单个资源（URL 使用常量，ID 通过请求参数传递，禁止使用 /detail/{id} 等路径变量）
    @GetMapping("/detail")
    @Operation(summary = "获取详情")
    public R<XxxVO> detail(@RequestParam("id") Long id) {
        XxxEntity entity = xxxService.getById(id);
        return R.data(xxxWrapper.entityVO(entity));
    }
    
    // 分页查询,XxxPageReq继承com.chery.cherycloud.core.mp.support.Query
    @GetMapping("/page")
    @Operation(summary = "分页查询")
    public R<IPage<XxxVO>> page(@RequestBody @Valid XxxPageReq pageReq) {
        Page<XxxEntity> page = new Page<>(current, size);
        LambdaQueryWrapper<XxxEntity> wrapper = new LambdaQueryWrapper<>();
        // 添加查询条件
        if (StringUtils.isNotBlank(keyword)) {
            wrapper.like(XxxEntity::getFieldName, keyword);
        }
        IPage<XxxEntity> entityPage = xxxService.page(page, wrapper);
        IPage<XxxVO> voPage = entityPage.convert(xxxWrapper::entityVO);
        return R.data(voPage);
    }
    
    // 创建资源
    @PostMapping("/add")
    @Operation(summary = "创建资源")
    public R<XxxVO> add(@RequestBody @Valid XxxReq req) {
        XxxEntity entity = xxxWrapper.reqToEntity(req);
        boolean result = xxxService.save(entity);
        if (result) {
            return R.data(xxxWrapper.entityVO(entity));
        }
        return R.fail("创建失败");
    }
}
```

### 2.2 Service层编程模板

**AI生成Service时的标准模式**：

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
     * 根据ID获取资源详情
     * @param id 资源ID
     * @return 资源实体
     */
    XxxEntity getXxxById(Long id);
    
    /**
     * 删除资源（逻辑删除）
     * @param id 资源ID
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
            throw new ServiceException(400, "ID不能为空");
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
            throw new ServiceException(400, "ID参数无效");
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
            throw new ServiceException(400, "ID参数无效");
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

### 2.3 Entity实体类编程模板

**AI生成Entity时的标准模式**：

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
 * Xxx实体类
 *
 * @author AI Assistant
 * @since 1.0.0
 */
@Data
@EqualsAndHashCode(callSuper = true)
@TableName("table_name")
@Schema(description = "Xxx实体")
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
    @Schema(description = "状态字段描述：0-状态1，1-状态2")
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

### 2.5 Mapper层编程模板

**AI生成Mapper的标准规范**：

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

### 3.1 Feign客户端生成规范

**Feign客户端命名规范**：I + 功能 + Client，例如：`IUserClient`
**URL格式规范**：`/feign/client/{用途}/{接口}`，使用常量 `UShareCustomConstant.FEIGN_PREFIX` 作为统一前缀

**⚠️ 重要约束条件**：
- **禁止使用Map作为Feign接口的输入输出参数**
- **必须使用具体的DTO对象**以保证类型安全和代码可读性
- **参数传递必须明确且可维护**

**AI生成Feign客户端的模板**：

```java
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
/**
 * Xxx服务Feign客户端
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

**对应的Fallback实现**：

```java
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
@Component
@ConditionalOnProperty(prefix = "ushare.architecture",name="mode",havingValue= "microservice",matchIfMissing = true)
public class XxxClientFallback implements IXxxClient {
    
    @Override
    public R<XxxRespDTO> createXxx(XxxReqDTO request) {
        log.error("调用xxx服务创建接口失败");
        return R.fail("xxx服务暂时不可用");
    }
    
    @Override
    public R<XxxRespDTO> getXxxDetail(Long id) {
        log.error("调用xxx服务获取详情接口失败，id: {}", id);
        return R.fail("xxx服务暂时不可用");
    }
    
    @Override
    public R<IPage<XxxRespDTO>> pageXxx(xxxPageReqDTO request) {
        log.error("调用xxx服务分页查询接口失败");
        return R.fail("xxx服务暂时不可用");
    }
}
```

### 3.2 Feign客户端实现类模板

**实现类命名规范**：功能 + ClientImpl，例如：`UserClientImpl`
**位置要求**：放在Service模块的feign包中
**注解要求**：使用`@Component`注解标记为Spring组件

```java
/**
 * Xxx服务Feign客户端实现类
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
            log.error("创建Xxx业务异常", e);
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("创建Xxx系统异常", e);
            return R.fail(500, "系统内部错误");
        }
    }
    
    @Override
    public R<XxxRespDTO> detail(Long id) {
        try {
            if (id == null || id <= 0) {
                return R.fail(400, "ID参数无效");
            }
            
            XxxEntity entity = xxxService.getById(id);
            if (entity == null) {
                return R.fail(404, "资源不存在");
            }
            
            XxxRespDTO respDTO = xxxWrapper.entityToRespDTO(entity);
            return R.data(respDTO);
            
        } catch (ServiceException e) {
            log.error("获取Xxx详情业务异常，id: {}", id, e);
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("获取Xxx详情系统异常，id: {}", id, e);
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
            log.error("分页查询Xxx业务异常", e);
            return R.fail(e.getCode(), e.getMessage());
        } catch (Exception e) {
            log.error("分页查询Xxx系统异常", e);
            return R.fail(500, "系统内部错误");
        }
    }
}
```

---

## 第四部分：数据传输对象编程指令

### 4.1 DTO生成规范

**DTO包结构规范**：
- 请求DTO应放置在 `dto.request` 包下
- 响应DTO应放置在 `dto.response` 包下
- 共享DTO可放置在 `dto` 根包下

**序列化要求**：
- 所有DTO、VO、Entity类都必须实现 `Serializable` 接口
- 添加 `serialVersionUID` 版本号字段，初始值设为 `1L`
- 这样可以确保对象在网络传输和持久化时的兼容性

**请求DTO模板**：
```java
import java.io.Serializable;
import jakarta.validation.constraints.*;

@Data
@Schema(description = "创建Xxx请求DTO")
public class XxxReqDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "字段描述", required = true)
    @NotBlank(message = "字段不能为空")
    @Length(min = 1, max = 50, message = "长度必须在1-50之间")
    private String fieldName;
    
    @Schema(description = "邮箱字段")
    @Email(message = "邮箱格式不正确")
    private String email;
    
    @Schema(description = "手机号字段")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String mobile;
}
```

**响应DTO模板**：
```java
import java.io.Serializable;

@Data
@Schema(description = "Xxx响应DTO")
public class XxxRespDTO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "ID")
    private Long id;
    
    @Schema(description = "名称")
    private String name;
    
    @Schema(description = "创建时间")
    private LocalDateTime createTime;
}
```

### 4.2 VO生成规范

```java
import java.io.Serializable;

@Data
@Schema(description = "Xxx视图对象")
public class XxxVO implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    @Schema(description = "ID")
    private Long id;
    
    @Schema(description = "显示名称")
    private String displayName;
    
    @Schema(description = "状态描述")
    private String statusDesc;
    
    // 注意：VO严禁继承 Entity，必须独立定义
}
```

### 4.3 Result 规范 ⭐【新增】

**📁 model.result 包 - DAO 层关联查询结果对象**

**使用场景**：当 Mapper 层进行多表关联查询，返回结果包含多个表的字段时使用

**命名规范**：`功能模块名 + Result`

**示例**：
```java
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户订单关联查询结果（包含用户信息和订单信息）
 */
@Data
@Schema(description = "用户订单关联查询结果")
public class UserOrderResult implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // 用户表字段（来自 user 表）
    @Schema(description = "用户 ID")
    private Long userId;
    
    @Schema(description = "用户名")
    private String username;
    
    @Schema(description = "用户邮箱")
    private String email;
    
    // 订单表字段（来自 order 表）
    @Schema(description = "订单 ID")
    private Long orderId;
    
    @Schema(description = "订单编号")
    private String orderNo;
    
    @Schema(description = "订单金额")
    private BigDecimal amount;
    
    @Schema(description = "下单时间")
    private LocalDateTime createTime;
}
```

**⚠️ Result 对象注意事项**：
- ✅ **用途**：用于封装多表关联查询的结果，包含多个表的字段
- ✅ **继承关系**：不需要继承 BaseEntity，独立定义
- ✅ **序列化**：必须实现 Serializable 接口
- ✅ **使用场景**：仅在单表查询无法满足需求，需要多表关联查询时使用
- ❌ **禁止滥用**：简单的单表查询仍然使用 Entity，不要过度使用 Result
- ✅ **命名清晰**：类名要明确表示其用途，如 `UserOrderResult`、`ProductCategoryResult`

---

### 4.4 Query 规范 ⭐【新增】

**📁 model.query 包 - DAO 层关联查询条件对象**

**使用场景**：当 Mapper 层需要进行复杂的多表关联查询，查询条件涉及多个表的字段时使用

**命名规范**：`功能模块名 + Query`

**示例**：
```java
import java.io.Serializable;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 用户订单关联查询条件（包含用户和订单的筛选条件）
 */
@Data
@Schema(description = "用户订单关联查询条件")
public class UserOrderQuery implements Serializable {
    
    private static final long serialVersionUID = 1L;
    
    // 用户表查询条件
    @Schema(description = "用户名（模糊查询）")
    private String username;
    
    @Schema(description = "用户状态")
    private Integer userStatus;
    
    // 订单表查询条件
    @Schema(description = "订单编号（精确查询）")
    private String orderNo;
    
    @Schema(description = "订单状态")
    private Integer orderStatus;
    
    @Schema(description = "最小金额")
    private BigDecimal minAmount;
    
    @Schema(description = "最大金额")
    private BigDecimal maxAmount;
    
    @Schema(description = "开始时间")
    private LocalDateTime startTime;
    
    @Schema(description = "结束时间")
    private LocalDateTime endTime;
}
```

**⚠️ Query 对象注意事项**：
- ✅ **用途**：用于封装多表关联查询的条件，包含多个表的筛选条件
- ✅ **接口要求**：必须实现 Serializable 接口
- ✅ **使用场景**：仅在复杂多表关联查询时使用
- ❌ **禁止滥用**：简单的单表查询使用 Wrapper 即可，不要过度使用 Query
- ✅ **命名清晰**：类名要明确表示其用途，如 `UserOrderQuery`、`ProductCategoryQuery`

---

## 第五部分：对象转换编程指令

### 5.1 Wrapper生成规范

```java
import com.chery.cherycloud.core.mp.support.BaseEntityWrapper;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Component;

@Component
public class XxxWrapper extends BaseEntityWrapper<XxxEntity, XxxVO> {
    
    public static XxxWrapper build() {
        return new XxxWrapper();
    }
    
    @Override
    public XxxVO entityVO(XxxEntity entity) {
        if (Objects.isNull(entity)){
            return null;
        }
        XxxVO vo = new XxxVO();
        BeanUtils.copyProperties(entity, vo);
        
        // 添加额外的转换逻辑
        // vo.setDisplayName(getRelatedName(entity.getRelatedId()));
        
        return vo;
    }
    
    public XxxEntity reqToEntity(XxxReq req) {
        if (Objects.isNull(req)){
            return null;
        }
        XxxEntity entity = new XxxEntity();
        BeanUtils.copyProperties(req, entity);
        return entity;
    }
}
```

---

## 第六部分：异常处理编程指令

### 6.1 统一异常处理规范

**基本原则**：
- Controller层异常无特殊情况下，统一不做捕获，由统一的异常切面捕获处理
- 使用标准的错误响应对象，包含错误码、错误信息等
- 重要异常需要记录详细的错误日志，便于问题排查

```java
// ✅ 正确：Controller层不捕获异常，让全局异常处理器处理；URL 为常量，使用 @RequestParam 传参
@GetMapping("/detail")
public R<XxxVO> detail(@RequestParam("id") Long id) {
    // 直接调用，不try-catch
    XxxEntity entity = xxxService.getById(id);
    return R.data(xxxWrapper.entityVO(entity));
}

// ✅ 正确：Service层使用ServiceException处理业务异常
public XxxVO getXxxById(Long id) {
    if (id == null || id <= 0) {
        throw new ServiceException(400, "ID参数无效");  // 使用业务异常和错误码
    }
    
    XxxEntity entity = baseMapper.selectById(id);
    if (entity == null) {
        throw new ServiceException(404, "资源不存在");  // 使用业务异常和错误码
    }
    
    return xxxWrapper.entityVO(entity);
}

// ✅ 正确：程序异常使用RuntimeException
public void processBusinessLogic() {
    try {
        // 业务逻辑处理
        riskyOperation();
    } catch (Exception e) {
        log.error("业务处理异常", e);
        throw new RuntimeException("系统内部错误", e);  // 程序异常
    }
}
```

---

## 第七部分：异常处理与响应状态码规范

### 7.1 异常分类与处理

**异常类型规范**：
- **程序异常**：抛出 `RuntimeException`（系统错误、数据库连接失败等）
- **业务异常**：抛出 `com.chery.cherycloud.core.log.exception.ServiceException` 并给出错误码（业务逻辑错误、数据验证失败等）

### 7.2 标准响应码映射

**AI在生成代码时的状态码使用指南**：

| 响应码范围 | 类型 | 说明       | 示例场景 |
|------------|------|----------|----------|
| 2xx | 正常响应码 | 请求成功处理   | 200 OK, 201 Created, 204 No Content |
| 4xx | 客户端错误 | 客户端请求有问题 | 400 Bad Request, 401 Unauthorized, 404 Not Found |
| 5xx | 服务端错误 | 服务器内部错误  | 500 Internal Server Error, 503 Service Unavailable |
| 2xxxxx | 自定义 | 扩展状态码    | - |
| 4xxxxx | 自定义 | 扩展状态码    | - |
| 5xxxxx | 自定义 | 扩展状态码    | - |

**具体使用方式**：

| 业务场景 | 响应码 | Service层异常 | Controller层响应 |
|----------|--------|---------------|------------------|
| 查询成功 | 200 | 无异常 | `return R.data(result)` |
| 创建成功 | 201 | 无异常 | `return R.data(result)` |
| 更新成功 | 200 | 无异常 | `return R.success()` |
| 删除成功 | 204 | 无异常 | `return R.data(null)` |
| 参数错误 | 400 | `ServiceException(400, "错误信息")` | 全局异常处理器自动处理 |
| 未授权 | 401 | `ServiceException(401, "未授权访问")` | 全局异常处理器自动处理 |
| 权限不足 | 403 | `ServiceException(403, "权限不足")` | 全局异常处理器自动处理 |
| 资源不存在 | 404 | `ServiceException(404, "资源不存在")` | 全局异常处理器自动处理 |
| 数据冲突 | 409 | `ServiceException(409, "数据已存在")` | 全局异常处理器自动处理 |
| 系统错误 | 500 | `RuntimeException` | 全局异常处理器自动处理 |
| 服务不可用 | 503 | `RuntimeException` | 全局异常处理器自动处理 |

---

## 第七部分：单元测试规范 ⚠️【必需】

### 7.1 测试覆盖要求

- **每个模块完成后必须编写对应的单元测试**
- **Controller层和Feign客户端测试用例必须100%路径覆盖**
- **Service层核心业务逻辑必须覆盖**
- **Mapper层关键查询方法必须测试**

### 7.2 测试目录规范

```
test/
└── java/com/thgy/ushare/模块名/
    ├── base/           # 测试基类和工具
    ├── controller/     # Controller层测试
    ├── service/        # Service层测试
    ├── mapper/         # Mapper层测试
    └── util/          # 工具类测试
```

### 7.3 Controller层测试模板

```java
@SpringBootTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@ActiveProfiles("test")
class XxxControllerTest {
    
    @Autowired
    private TestRestTemplate restTemplate;
    
    @MockBean
    private IXxxService xxxService;
    
    @Test
    void testGetDetail_Success() {
        // Given
        Long id = 1L;
        XxxEntity mockEntity = new XxxEntity();
        mockEntity.setId(id);
        when(xxxService.getById(id)).thenReturn(mockEntity);
        
        // When
        ResponseEntity<R<XxxVO>> response = restTemplate.getForEntity(
            "/xxx/detail?id=" + id, 
            new ParameterizedTypeReference<R<XxxVO>>() {}
        );
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getData()).isNotNull();
        verify(xxxService).getById(id);
    }
    
    @Test
    void testGetDetail_NotFound() {
        // Given
        Long id = 999L;
        when(xxxService.getById(id)).thenReturn(null);
        
        // When
        ResponseEntity<R<XxxVO>> response = restTemplate.getForEntity(
            "/xxx/detail?id=" + id, 
            new ParameterizedTypeReference<R<XxxVO>>() {}
        );
        
        // Then
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody().getData()).isNull();
    }
}
```

### 7.4 Feign客户端测试模板

```java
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

- **Controller层**：100%路径覆盖，包括正常流程和异常流程
- **Service层**：核心业务方法100%覆盖，边界条件测试
- **Mapper层**：关键SQL查询方法100%覆盖
- **Feign客户端**：所有接口方法100%覆盖，包括成功和失败场景

### 7.6 测试验证标准

- [ ] 所有测试用例通过
- [ ] 代码覆盖率报告生成
- [ ] 关键业务路径100%覆盖
- [ ] 异常处理场景充分测试
- [ ] 性能测试通过基本要求

---

## 第八部分：AI编程检查清单

### 8.1 生成代码前的自我检查

**✅ 类继承检查**：
- [ ] Controller是否继承UShareController
- [ ] Service是否继承UShareService和UShareServiceImpl  
- [ ] Mapper是否继承UShareMapper
- [ ] Entity是否继承BaseEntity或TenantEntity

**✅ 响应格式检查**：
- [ ] 所有接口返回R<T>对象
- [ ] 成功使用R.data()，失败使用R.fail()
- [ ] 不在Controller层手动捕获异常

**✅ 命名规范检查**：
- [ ] 方法名使用标准动词前缀（get、list、page、save等）
- [ ] 类名符合I接口、Impl实现的规范
- [ ] 包名结构正确（controller、service、mapper等）

**✅ 技术规范检查**：
- [ ] Service方法添加@Transactional注解
- [ ] 使用LambdaQueryWrapper构建查询条件
- [ ] DTO对象使用验证注解
- [ ] 正确使用BeanUtil进行对象转换
- [ ] 需要当前登录用户时，仅通过 `AuthUtil`（com.chery.cherycloud.core.secure.utils.AuthUtil）获取，未从请求参数/Header 等解析
- [ ] 多表关联查询使用 Result 对象返回结果，使用 Query 对象封装查询条件

### 8.2 常见错误预防

**🚫 禁止事项**：
- 不要在Controller中直接返回Entity对象
- 不要让VO类继承Entity类
- 不要在Service中手动处理事务（使用@Transactional）
- 不要忽略参数验证注解
- 不要在Mapper中写复杂业务逻辑
- **禁止在 Controller 的 URL 中使用变量**：禁止路径变量（如 `/detail/{id}`），禁止 Java 变量或运行时拼接；传参使用 `@RequestParam`（如 `/detail` + `@RequestParam("id") Long id`）

**✅ 推荐做法**：
- 始终使用Wrapper进行Entity到VO的转换
- 合理使用DTO封装请求和响应数据
- 充分利用UShareController、UShareService、UShareMapper提供的基础方法
- 遵循统一的异常处理机制

---

## 📋 总结

本规范文档已针对AI代码生成进行了深度优化：
- 提供了明确的编程模板和指令
- 定义了标准的代码生成模式
- 包含了完整的检查清单
- 给出了具体的实现示例
- **增加了强制的单元测试规范要求**

## ⚠️ 最终强制提醒

> 🤖 **AI助手最后确认**：
> 
> 在生成任何代码之前，请再次确认：
> ✅ 已完整阅读所有必读规范文件
> ✅ 理解并记住了所有技术栈要求
> ✅ 掌握了所有命名和结构规范
> ✅ 准备好严格按照模板生成代码
> ✅ **理解并记住单元测试的强制要求**
>
> **违反此要求将导致代码不符合项目标准！**

**AI在生成代码时应严格按照以上规范执行，确保生成的代码符合项目标准。**

**版本**: 3.0.0-AI专用版  
**适用对象**: AI代码生成助手  
**更新时间**: 2026年2月