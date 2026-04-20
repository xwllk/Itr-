## **基本设计原则**

### **API根URL**

如果预期系统非常庞大，则建议尽量将API部署到独立专用子域名（例如：“api.”）下；如果确定API很简单，不会进一步扩展，则可以考虑放到应用根域名下面（例如，“/api/”）。

- 独立子域名：`https://api.example.com/v1/*`
- 共享应用根域名：`https://example.org/api/v1/*`

### **URI末尾不要添加“/”**

多一个斜杠，语义完全不同，究竟是目录，还是资源，还是不确定而多做一次301跳转？尽量保持URI结构简洁、语义清晰。

- 负面case：`http://api.canvas.com/shapes/`
- 正面case：`http://api.canvas.com/shapes`

### **禁止在URL中使用“\_”**

目的是提高可读性，“*”可能被文本查看器中的下划线特效遮蔽。建议使用连字符“-”替代下划线“*”,使用“-”提高URI的可读性。

- 负面case：`http://api.example.com/blogs/my_first_post`
- 正面case：`http://api.example.com/blogs/my-first-post`

### **禁止使用大写字母**

RFC 3986中规定URI区分大小写，但别用大写字母来为难程序员了，既不美观，又麻烦，同样的原则：建议使用连字符“-”连接不同单词。

- 负面case：`http://api.example.com/My-Folder/My-Doc`
- 正面case：`http://api.example.com/my-folder/my-doc`

### **不要在URI中包含扩展名**

应鼓励REST API客户端使用HTTP提供的格式选择机制Accept request header。

- 负面case：`http://api.example.com/my-doc/hello.json`
- 正面case：`http://api.example.com/my-doc/hello`

### **建议URI中的名称使用复数**

为了保持URI格式简洁统一，资源在URI中应统一使用复数形式，如需访问资源的一个实例，可以通过资源ID定位（@PathVariable）。

- 负面case：`http://api.college.com/student/3248234`
- 正面case：`http://api.college.com/students/3248234`

如何处理关联关系？

- `http://api.college.com/students/3248234/courses` - 检索学生3248234所学习的所有课程
- `http://api.college.com/students/3248234/courses/physics` - 检索学生3248234的所学习的物理课程

### **建议URI设计时只包含名词，不包含动词**

每个URI代表一种资源或者资源集合，因此，建议只包含名词，不包含动词。

- 负面case：`http://api.example.com/get-all-employees`
- 正面case：`http://api.example.com/employees`

那么，如何告诉服务器端我们需要进行什么样的操作？CRUD？ 答案是由HTTP动词表示。

- `GET`（SELECT）：从服务器取出资源（一项或多项）。
- `POST`（CREATE）：在服务器新建一个资源。
- `PUT`（UPDATE）：在服务器更新资源（客户端提供改变后的完整资源）。
- `PATCH`（UPDATE）：在服务器更新资源（客户端提供改变的属性）。
- `DELETE`（DELETE）：从服务器删除资源。

### **尽量减少对第三方开发人员的随意约束**

非常重要的一点：让第三方开发人员自己指定排序过滤器、返回结果集的约束条件；但强烈建议服务器端设置默认单页数量，否则，如果无限制，很可能造成服务器资源及网络资源过度消耗，响应缓慢，网络丢包等异常情况；同时，需要在API文档中明确默认约束条件。

### **租户级URI设计时需要包含租户ID**

存在版本段时，租户ID放在版本段后面，不存在则放在版本段位置。Controller 方法中需通过 `@PathVariable` 获取租户ID参数。另外平台级的API操作多租户，在参数中传递租户ID即可，不在URI中区分。

- 租户级例子：
  - `http://api.example.com/v1/{organizationId}/users`
  ```
  @Api(tags = SwaggerApiConfig.USER)
  @RestController("userController.v1")
  @RequestMapping("/v1/{organizationId}/users")
  public class UserController extends BaseController {
      private UserRepository userRepository;

      public UserController(UserRepository userRepository) {
          this.userRepository = userRepository;
      }

      @Permission(level = ResourceLevel.ORGANIZATION)
      @ApiOperation(value = "租户级-用户查询")
      @GetMapping
      public ResponseEntity<Page<UserVO>> listUser(@PathVariable("organizationId") Long tenantId, UserVO params,
                                                   @SortDefault(value = User.FIELD_ID) PageRequest pageRequest) {
          params.setTenantId(tenantId);
          return Results.success(userRepository.selectAllocateUsers(params, pageRequest));
      }
  }



  ```
- 平台级例子：
  - `http://api.example.com/v1/users`
  ```
  @Api(tags = SwaggerApiConfig.SITE_USER)
  @RestController("userSiteController.v1")
  @RequestMapping("/v1/users")
  public class UserSiteController extends BaseController {
      private UserRepository userRepository;
        
      public UserSiteController(UserRepository userRepository) {
          this.userRepository = userRepository;
      }

      @Permission(level = ResourceLevel.ORGANIZATION)
      @ApiOperation(value = "平台级-用户查询")
      @GetMapping
      public ResponseEntity<Page<UserVO>> listUser(@RequestParam Long tenantId, UserVO params,
                                                   @SortDefault(value = User.FIELD_ID) PageRequest pageRequest) {
          params.setTenantId(tenantId);
          return Results.success(userRepository.selectAllocateUsers(params, pageRequest));
      }
  }

  ```

### **平台级、租户级API类名规范**

微服务中可能会同时存在平台级、租户级的功能，为了便于管理和维护方便，建议如下：

- 租户级API类结构：`UserController.java`
- 平台级API类结构：`UserSiteController.java`

**注意：**一个功能的API如果没有同时存在平台级和租户级的API，可以不进行区分

### **对外提供接口的方法用 @Permission 注解标注**

Permission 注解包含如下参数：

| 参数               | 说明                                                           |
| :--------------- | :----------------------------------------------------------- |
| code             | 权限编码，默认取方法名称                                                 |
| level            | 接口层级，ResourceLevel.SITE(平台级)、ResourceLevel.ORGANIZATION(租户级) |
| permissionLogin  | 是否登录可访问，设置为 true 时，只要用户登录就能访问，默认 false                       |
| permissionPublic | 是否公开接口，设置为 true 时，不需要登录就能访问，默认 false                         |
| permissionWithin | 是否内部接口，设置为 true 时，只允许服务内部调用，默认false                          |
| tags             | 权限标签                                                         |

权限标签

> **设计自检：**

- 1、哪些能是public的，比如登录、注册页面获取验证码
- 2、哪些能是login的，比如查询导航栏菜单、公告、个人中心信息等
- 3、哪些租户级会用全局，主要针对查询功能，比如租户需要查全局币种，平台也要查，这是两个controller，可调用同一个查询方法，服务端代码实现复用

