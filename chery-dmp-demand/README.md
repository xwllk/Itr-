```
{{PROJECT_NAME}}/
├── {{PROJECT_NAME}}-api/              # [MODULE:API] 对外接口模块
│   ├── src/
│   │   └── main/
│   │       └── java/{{BASE_PACKAGE_PATH}}/
│   │           ├── constant/          # [PACKAGE:PUBLIC_CONSTANT] 公共常量
│   │           ├── enums/              # [PACKAGE:ENUMS] 枚举定义
│   │           ├── dto/                # [PACKAGE:DTO] 数据传输对象
│   │           │   ├── request/        # [SUBPACKAGE:REQUEST_DTO] Feign接口请求DTO
│   │           │   └── response/       # [SUBPACKAGE:RESPONSE_DTO] Feign接口响应DTO
│   │           └── api/feign/              # [PACKAGE:FEIGN_CLIENT] Feign客户端
│   └── pom.xml                         # [FILE:API_MODULE_POM] API模块配置
│
├── {{PROJECT_NAME}}-service/           # [MODULE:SERVICE] 服务实现模块
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/{{BASE_PACKAGE_PATH}}/
│   │   │   │   ├── config/             # [PACKAGE:CONFIG] 配置类
│   │   │   │   ├── constant/          # [PACKAGE:INTERNAL_CONSTANT] 内部常量
│   │   │   │   ├── controller/         # [PACKAGE:CONTROLLER] 控制器层
│   │   │   │   ├── service/            # [PACKAGE:SERVICE_INTERFACE] 服务接口
│   │   │   │   │   └── impl/           # [SUBPACKAGE:SERVICE_IMPL] 服务实现
│   │   │   │   ├── mapper/             # [PACKAGE:MAPPER] Mapper接口
│   │   │   │   ├── model/              # [PACKAGE:MODEL] 数据模型
│   │   │   │   │   ├── entity/         # [SUBPACKAGE:ENTITY] 数据库表实体类
│   │   │   │   │   ├── vo/             # [SUBPACKAGE:VO] 视图对象
│   │   │   │   │   ├── request/        # [SUBPACKAGE:CONTROLLER_REQUEST] 控制器请求参数
│   │   │   │   │   ├── result/         # [SUBPACKAGE:RESULT] DAO 层多表关联查询结果
│   │   │   │   │   └── query/          # [SUBPACKAGE:QUERY] DAO 层多表关联查询条件
│   │   │   │   ├── feign/              # [PACKAGE:FEIGN_IMPL] Feign实现
│   │   │   │   ├── wrapper/            # [PACKAGE:WRAPPER] entity转VO包装类
│   │   │   │   └── Application.java    # [FILE:MAIN_APPLICATION] 启动类
│   │   │   └── resources/
│   │   │       ├── mapper/             # [RESOURCE:MAPPER_XML] MyBatis映射文件
│   │   │       ├── application.yml     # [FILE:APPLICATION_CONFIG] 应用配置
│   │   │       └── bootstrap.yaml      # [FILE:BOOTSTRAP_CONFIG] 云配置
│   │   └── test/                       # [TEST_ROOT] 测试目录
│   │       └── java/{{BASE_PACKAGE_PATH}}/
│   │           ├── base/               # [TEST_PACKAGE:BASE] 测试基类
│   │           ├── controller/         # [TEST_PACKAGE:CONTROLLER_TEST] 控制器测试
│   │           ├── service/            # [TEST_PACKAGE:SERVICE_TEST] 服务测试
│   │           ├── mapper/             # [TEST_PACKAGE:MAPPER_TEST] Mapper测试
│   │           └── util/               # [TEST_PACKAGE:UTIL_TEST] 工具测试
│   ├── Dockerfile                      # [FILE:DOCKER_CONFIG] Docker配置
│   └── pom.xml                         # [FILE:SERVICE_POM] 服务模块配置
│
└── pom.xml                             # [FILE:ROOT_POM] 父级配置
```


**其他** 
- maven编译依赖文件：settings-chery.xml
- nacos配置的部分信息在chery-dmp-common包的LauncherConstant类中已经内置，包括：nacos地址、账号密码。如要使用自己的nacos，请自行修改application.yml的nacos配置。