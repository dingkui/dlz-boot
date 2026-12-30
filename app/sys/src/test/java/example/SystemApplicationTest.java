package example;

import com.dlz.boot.app.comm.lookup.SysLookupAutoConfiguration;
import com.dlz.boot.app.comm.secure.config.DlzSecureConfiguration;
import com.dlz.boot.app.comm.secure.config.JwtTokenUserExtractor;
import com.dlz.boot.app.comm.secure.config.SysPermissionChecker;
import com.dlz.boot.app.comm.secure.config.SysRoleProvider;
import com.dlz.boot.app.comm.secure.util.TokenUtil;
import com.dlz.boot.app.sys.auth.controller.AuthController;
import com.dlz.boot.app.sys.auth.utils.PasswordUtil;
import com.dlz.boot.app.sys.system.entity.Dept;
import com.dlz.boot.app.sys.system.entity.Region;
import com.dlz.boot.app.sys.system.entity.User;
import com.dlz.boot.app.sys.system.excel.RegionExcel;
import com.dlz.boot.app.sys.system.excel.UserExcel;
import com.dlz.boot.app.sys.system.service.IDeptService;
import com.dlz.boot.app.sys.system.service.IRegionService;
import com.dlz.boot.app.sys.system.service.IUserService;
import com.dlz.boot.base.auth.PermissionChecker;
import com.dlz.boot.base.auth.RoleProvider;
import com.dlz.boot.base.auth.annotation.PreAuth;
import com.dlz.boot.base.auth.config.AuthAutoConfiguration;
import com.dlz.boot.base.auth.interceptor.TokenInterceptor;
import com.dlz.boot.base.auth.model.TokenUser;
import com.dlz.boot.base.auth.util.AuthUtil;
import com.dlz.boot.base.auth.util.ITokenUserExtractor;
import com.dlz.boot.base.log.event.ApiLogListener;
import com.dlz.boot.base.log.event.ErrorLogListener;
import com.dlz.boot.base.log.event.UsualLogListener;
import com.dlz.boot.base.log.event.UsualLogPublisher;
import com.dlz.boot.base.lookup.DeptProvider;
import com.dlz.boot.base.lookup.DictionaryProvider;
import com.dlz.boot.base.lookup.LookupAutoConfiguration;
import com.dlz.boot.base.lookup.ParameterProvider;
import com.dlz.boot.base.lookup.UserProvider;
import com.dlz.boot.base.util.crypto.DigestUtil;
import com.dlz.kit.cache.ICache;
import com.dlz.kit.cache.MemoryCache;
import com.dlz.kit.exception.ValidateException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.runner.WebApplicationContextRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.core.io.ClassPathResource;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.init.ResourceDatabasePopulator;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class SystemApplicationTest {
    @Configuration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @Import(Orders.class)
    static class App {}

    @RestController
    static class Orders {
        @PreAuth("hasPermission('order:read')")
        @GetMapping("/orders")
        public String read() {
            return AuthUtil.getAuthedUser().getAccount();
        }

        @PreAuth("hasPermission('order:write')")
        @GetMapping("/orders/edit")
        public String edit() {
            return "edit";
        }
    }

    private final WebApplicationContextRunner app = new WebApplicationContextRunner()
            .withUserConfiguration(App.class)
            .withPropertyValues("spring.datasource.url=jdbc:sqlite::memory:",
                    "spring.datasource.hikari.maximum-pool-size=1", "dlz.boot.app.sys.auth-captcha-length=0", "dlz.boot.jwt.state=true");

    @Test
    void systemReplacesSimpleDefaults() {
        app.withPropertyValues("dlz.boot.jwt.sign-key=" + java.util.UUID.randomUUID()).run(context -> {
            assertThat(context).hasNotFailed();
            assertThat(context).hasSingleBean(ITokenUserExtractor.class).hasSingleBean(PermissionChecker.class)
                    .hasSingleBean(TokenInterceptor.class).hasSingleBean(AuthController.class)
                    .doesNotHaveBean(com.dlz.boot.app.sys.ge.code.CodeController.class)
                    .doesNotHaveBean(com.dlz.boot.app.sys.ge.code.TemplateController.class)
                    .doesNotHaveBean(UsualLogListener.class).doesNotHaveBean(ApiLogListener.class).doesNotHaveBean(ErrorLogListener.class);
            assertThat(context.getBean(ITokenUserExtractor.class)).isInstanceOf(JwtTokenUserExtractor.class);
            assertThat(context.getBean(PermissionChecker.class)).isInstanceOf(SysPermissionChecker.class);
            assertThat(context.getBean(RoleProvider.class)).isInstanceOf(SysRoleProvider.class);
            JdbcTemplate jdbc = context.getBean(JdbcTemplate.class);
            // 将实际发行的 SQLite 脚本装入本测试专用内存库。
            try (var connection = jdbc.getDataSource().getConnection()) {
                assertThat(connection.getMetaData().getURL()).isEqualTo("jdbc:sqlite::memory:");
            }
            new ResourceDatabasePopulator(new ClassPathResource("db-sqlite.sql"))
                    .execute(jdbc.getDataSource());
            jdbc.execute("insert into sys_param (id,param_key,param_value,deleted) values (7101,'order.limit','20',0)");
            jdbc.execute("insert into sys_dict (id,parent_id,code,dict_key,dict_value,is_sealed,sort,deleted) values (7102,1,'sex','F','女',0,1,0)");
            jdbc.execute("insert into sys_role (id,role_alias,deleted) values (7103,'reader',0)");
            jdbc.execute("insert into sys_menu (id,parent_id,code,category,deleted) values (7104,7104,'order:read',2,0)");
            jdbc.execute("insert into sys_role_menu (id,role_id,menu_id) values (7105,7103,7104)");
            assertThat(context.getBean(ParameterProvider.class).getInt("order.limit", 0)).isEqualTo(20);
            assertThat(context.getBean(DictionaryProvider.class).find("sex", "F")).contains("女");
            checkDirectories(jdbc, context.getBean(UserProvider.class), context.getBean(DeptProvider.class),
                    context.getBean(IUserService.class), context.getBean(IDeptService.class));
            TokenUser principal = new TokenUser();
            principal.setUserId(42L);
            principal.setAccount("alice");
            principal.setRoleId("7103");
            String token = context.getBean(TokenUtil.class).issue(principal).access().getToken();
            MockHttpServletRequest request = new MockHttpServletRequest();
            request.addHeader(TokenUtil.HEADER, "bearer " + token);
            TokenUser user = context.getBean(ITokenUserExtractor.class).getUser(request);
            assertThat(user.getUserId()).isEqualTo(42L);
            assertThat(context.getBean(RoleProvider.class).hasRole(user, "reader")).isTrue();
            assertThat(context.getBean(PermissionChecker.class).hasPermission(user, "order:read")).isTrue();
            assertThat(context.getBean(PermissionChecker.class).hasPermission(user, "order:write")).isFalse();

            var mvc = MockMvcBuilders.webAppContextSetup(context).build();
            mvc.perform(get("/orders")).andExpect(status().isUnauthorized());
            mvc.perform(get("/orders").header(TokenUtil.HEADER, "bearer " + token))
                    .andExpect(status().isOk()).andExpect(content().string("alice"));
            mvc.perform(get("/orders/edit").header(TokenUtil.HEADER, "bearer " + token))
                    .andExpect(status().isForbidden());
            checkOrdinaryLogs(jdbc, mvc, token, context.getBean(UsualLogPublisher.class));
            checkStoredUsers(jdbc, mvc, new ObjectMapper());
            checkRegions(jdbc, context.getBean(IRegionService.class), mvc, token);
            checkUserImport(jdbc, context.getBean(IUserService.class));
            checkDeletedPermissions(jdbc, user, context.getBean(PermissionChecker.class));
        });
    }

    private void checkDirectories(JdbcTemplate jdbc, UserProvider users, DeptProvider departments,
                                  IUserService userService, IDeptService deptService) {
        jdbc.execute("insert into sys_user (id,name,deleted) values (7600,'Amy',0),(7601,'Deleted',1),(8100,'Bob',0)");
        jdbc.execute("insert into sys_dept (id,dept_name,deleted) values (7600,'Sales',0),(7601,'Deleted',1),(8100,'IT',0)");
        assertThat(users.names(null)).isEmpty();
        assertThat(departments.names(List.of())).isEmpty();
        assertThat(users.name(7601L)).isEmpty();
        assertThat(departments.name(7601L)).isEmpty();
        var ids = java.util.Arrays.asList(7600L, null, 7600L, 7601L, 8100L, 8101L);
        var names = users.names(ids);
        assertThat(names).isEqualTo(Map.of(7600L, "Amy", 8100L, "Bob"));
        org.assertj.core.api.Assertions.assertThatThrownBy(names::clear).isInstanceOf(UnsupportedOperationException.class);
        assertThat(departments.names(ids)).isEqualTo(Map.of(7600L, "Sales", 8100L, "IT"));
        assertThat(users.names(java.util.stream.LongStream.rangeClosed(7600, 8100).boxed().toList())).isEqualTo(names);

        assertThat(users.name(7600L)).contains("Amy");
        assertThat(departments.name(7600L)).contains("Sales");
        jdbc.execute("update sys_user set name='External change' where id=7600");
        jdbc.execute("update sys_dept set dept_name='External change' where id=7600");
        assertThat(users.name(7600L)).contains("Amy");
        assertThat(departments.name(7600L)).contains("Sales");

        Dept dept = new Dept();
        dept.setId(7600L);
        dept.setDeptName("Support");
        assertThat(deptService.submit(dept)).isTrue();
        assertThat(departments.name(7600L)).contains("Support");
        assertThat(users.name(7600L)).contains("Amy");
        User user = new User();
        user.setId(7600L);
        user.setName("Ann");
        assertThat(userService.updateUserInfo(user)).isTrue();
        assertThat(users.name(7600L)).contains("Ann");
        assertThat(deptService.removeDept("7600")).isTrue();
        assertThat(departments.name(7600L)).isEmpty();
    }

    private void checkDeletedPermissions(JdbcTemplate jdbc, TokenUser user, PermissionChecker checker) {
        jdbc.execute("insert into sys_menu (id,parent_id,code,category,deleted) values (7500,7104,'void:menu',2,1)");
        jdbc.execute("insert into sys_role (id,role_alias,deleted) values (7501,'removed',1)");
        jdbc.execute("insert into sys_menu (id,parent_id,code,category,deleted) values (7502,7104,'void:role',2,0)");
        jdbc.execute("insert into sys_role_menu (id,role_id,menu_id) values (7503,7103,7500),(7504,7501,7502)");
        user.setRoleId("7103,7501");
        assertThat(checker.hasPermission(user, "order:read")).isTrue();
        assertThat(checker.hasPermission(user, "void:menu")).isFalse();
        assertThat(checker.hasPermission(user, "void:role")).isFalse();
    }

    private void checkUserImport(JdbcTemplate jdbc, IUserService service) {
        jdbc.execute("insert into sys_dept (id,dept_name,deleted) values (7401,'Accounts',0)");
        jdbc.execute("update sys_role set role_name='Readers' where id=7103");
        UserExcel row = new UserExcel();
        row.setAccount("imported");
        row.setName("New");
        row.setDeptName("Accounts");
        row.setRoleName("Readers");
        row.setUserTypeName("web");
        service.importUser(List.of(row), false);
        Long id = jdbc.queryForObject("select id from sys_user where account='imported'", Long.class);
        assertThat(service.getById(id).getRoleId()).isEqualTo("7103");
        String initialHash = service.getById(id).getPassword();
        assertThat(initialHash).startsWith("$2");
        row.setName("Changed");
        service.importUser(List.of(row), true);
        assertThat(service.getById(id).getName()).isEqualTo("Changed");
        assertThat(service.getById(id).getPassword()).isEqualTo(initialHash);
        assertThat(jdbc.queryForObject("select count(*) from sys_user_dept where user_id=? and dept_id=7401",
                Integer.class, id)).isEqualTo(1);
        String temp = service.resetPassword(id.toString());
        String changed = java.util.UUID.randomUUID().toString();
        assertThat(service.updatePassword(id, temp, changed, changed)).isTrue();
        assertThat(PasswordUtil.verify(service.getById(id).getPassword(), changed)).isTrue();
    }

    private void checkRegions(JdbcTemplate jdbc, IRegionService service, MockMvc mvc, String token) throws Exception {
        RegionExcel first = new RegionExcel();
        first.setCode("01");
        first.setName("Province");
        first.setParentCode("0");
        first.setRegionLevel(1);
        service.importRegion(List.of(first), false);
        org.assertj.core.api.Assertions.assertThatThrownBy(() -> service.importRegion(List.of(first), false))
                .isInstanceOf(ValidateException.class);
        first.setName("Updated");
        service.importRegion(List.of(first), true);
        assertThat(jdbc.queryForObject("select name from sys_region where code='01'", String.class)).isEqualTo("Updated");
        for (String expected : List.of("0101", "0102")) {
            Region child = new Region();
            child.setParentCode("01");
            child.setName("City");
            child.setRegionLevel(2);
            assertThat(service.submit(child)).isTrue();
            assertThat(child.getCode()).isEqualTo(expected);
        }
        assertThat(jdbc.queryForObject("select count(*) from sys_region", Integer.class)).isEqualTo(3);

        // The selector defaults to root "00", while service-created provinces use "0".
        RegionExcel alternate = new RegionExcel();
        alternate.setCode("02");
        alternate.setName("Other province");
        alternate.setParentCode("00");
        alternate.setRegionLevel(1);
        service.importRegion(List.of(alternate), false);
        Region district = new Region();
        district.setParentCode("0101");
        district.setName("District");
        district.setRegionLevel(3);
        assertThat(service.submit(district)).isTrue();

        String select = "/ma-system/region/select";
        mvc.perform(get(select)).andExpect(status().isUnauthorized());
        for (var request : List.of(get(select), get(select).param("code", ""), get(select).param("code", "00"))) {
            mvc.perform(request.header(TokenUtil.HEADER, token)).andExpect(status().isOk())
                    .andExpect(jsonPath("$.success").value(true))
                    .andExpect(jsonPath("$.data.length()").value(1))
                    .andExpect(jsonPath("$.data[0].code").value("02"))
                    .andExpect(jsonPath("$.data[0].name").value("Other province"));
        }
        mvc.perform(get(select).param("code", "0").header(TokenUtil.HEADER, token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].code").value("01"))
                .andExpect(jsonPath("$.data[0].name").value("Updated"));
        mvc.perform(get(select).param("code", "01").header(TokenUtil.HEADER, token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[*].code", org.hamcrest.Matchers.containsInAnyOrder("0101", "0102")))
                .andExpect(jsonPath("$.data[*].name", org.hamcrest.Matchers.contains("City", "City")));
        mvc.perform(get(select).param("code", "0101").header(TokenUtil.HEADER, token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].code").value("010101"))
                .andExpect(jsonPath("$.data[0].name").value("District"));
        for (String parent : List.of("0102", "010101", "unknown")) {
            mvc.perform(get(select).param("code", parent).header(TokenUtil.HEADER, token))
                    .andExpect(status().isOk()).andExpect(jsonPath("$.data").isArray())
                    .andExpect(jsonPath("$.data.length()").value(0));
        }
    }

    private void checkOrdinaryLogs(JdbcTemplate jdbc, MockMvc mvc, String token, UsualLogPublisher publisher) throws Exception {
        publisher.publishEvent("INFO", "missing", "event only");
        assertThat(jdbc.queryForObject("select count(*) from sys_log_usual", Integer.class)).isZero();
        jdbc.execute("insert into sys_log_usual(id,log_level,log_id,log_data,create_time) values "
                + "(7201,'INFO','sale','first','2025-02-01 00:00:00'),"
                + "(7202,'INFO','sale','second','2025-02-02 00:00:00'),"
                + "(7203,'WARN','other','third','2025-02-03 00:00:00')");
        mvc.perform(get("/ma-log/usual/list")).andExpect(status().isUnauthorized());
        mvc.perform(get("/ma-log/usual/detail").param("id", "7201").header(TokenUtil.HEADER, token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.logData").value("first"));
        mvc.perform(get("/ma-log/usual/list").param("logId", "sale").param("size", "1")
                        .param("current", "1").header(TokenUtil.HEADER, token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(2))
                .andExpect(jsonPath("$.data.records.length()").value(1))
                .andExpect(jsonPath("$.data.records[0].logData").value("second"));
    }

    private void checkStoredUsers(JdbcTemplate jdbc, MockMvc mvc, ObjectMapper mapper) throws Exception {
        String input = java.util.UUID.randomUUID().toString();
        String legacy = DigestUtil.md5Hex(input);
        String transport = DigestUtil.sha256Hex(input);
        String salt = DigestUtil.sha256Hex(java.util.UUID.randomUUID().toString());
        String existing = salt + DigestUtil.sha256Hex(salt + transport);
        String insert = "insert into sys_user(id,account,password,name,role_id,deleted) values(?,?,?,?,?,0)";
        jdbc.update(insert, 7301L, "oldUser", DigestUtil.hex(legacy), "Old", "7103");
        jdbc.update(insert, 7302L, "saltedUser", existing, "Salted", "7103");
        mvc.perform(post("/ma-auth/token").param("grant_type", "password").param("username", "saltedUser")
                .param("password", "wrong")).andExpect(status().isBadRequest());
        mvc.perform(post("/ma-auth/token").param("grant_type", "password").param("username", "saltedUser")
                        .param("password", transport))
                .andExpect(status().isOk()).andExpect(jsonPath("$.pwdExpired").value(true))
                .andExpect(jsonPath("$.permission[0]").value("order:read"));
        String response = mvc.perform(post("/ma-auth/token").param("grant_type", "password")
                        .param("username", "oldUser").param("password", transport).param("legacyPwd", legacy))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String access = mapper.readTree(response).at("/infos/access_token").asText();
        String refresh = mapper.readTree(response).at("/infos/refresh_token").asText();
        assertThat(access).isNotEmpty();
        String stored = jdbc.queryForObject("select password from sys_user where id=7301", String.class);
        assertThat(PasswordUtil.verify(stored, transport)).isTrue();
        assertThat(PasswordUtil.isLegacy(stored)).isFalse();
        mvc.perform(get("/ma-auth/user-info").header(TokenUtil.HEADER, access))
                .andExpect(status().isOk()).andExpect(jsonPath("$.account").value("oldUser"))
                .andExpect(jsonPath("$.infos.access_token").doesNotExist());
        mvc.perform(get("/orders").header(TokenUtil.HEADER, access)).andExpect(status().isOk());
        mvc.perform(post("/ma-auth/loginCheck").header(TokenUtil.HEADER, access)).andExpect(status().isOk());
        mvc.perform(get("/ma-auth/loginLogList").param("userId", "7301").header(TokenUtil.HEADER, access))
                .andExpect(status().isOk()).andExpect(jsonPath("$.data.total").value(1));
        mvc.perform(post("/ma-user/update-info").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"id\":7302,\"name\":\"Updated\",\"roleId\":\"1\"}").header(TokenUtil.HEADER, access))
                .andExpect(status().isOk());
        assertThat(jdbc.queryForObject("select name from sys_user where id=7301", String.class)).isEqualTo("Updated");
        assertThat(jdbc.queryForObject("select role_id from sys_user where id=7301", String.class)).isEqualTo("7103");
        assertThat(jdbc.queryForObject("select name from sys_user where id=7302", String.class)).isEqualTo("Salted");
        mvc.perform(get("/orders").header(TokenUtil.HEADER, refresh)).andExpect(status().isUnauthorized());
        String renewed = mvc.perform(post("/ma-auth/token").param("grant_type", "refresh_token")
                        .param("refresh_token", refresh))
                .andExpect(status().isOk()).andReturn().getResponse().getContentAsString();
        String next = mapper.readTree(renewed).at("/infos/access_token").asText();
        mvc.perform(get("/orders").header(TokenUtil.HEADER, access)).andExpect(status().isUnauthorized());
        mvc.perform(get("/orders").header(TokenUtil.HEADER, next)).andExpect(status().isOk());
        mvc.perform(post("/ma-auth/token").param("grant_type", "refresh_token").param("refresh_token", refresh))
                .andExpect(status().isUnauthorized());
        mvc.perform(get("/ma-auth/logout").cookie(new jakarta.servlet.http.Cookie(TokenUtil.HEADER, next)))
                .andExpect(status().isOk());
        mvc.perform(get("/orders").header(TokenUtil.HEADER, next)).andExpect(status().isUnauthorized());
        mvc.perform(post("/ma-auth/token").param("grant_type", "refresh_token")
                        .param("refresh_token", mapper.readTree(renewed).at("/infos/refresh_token").asText()))
                .andExpect(status().isUnauthorized());
    }

    private final WebApplicationContextRunner providers = new WebApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(DlzSecureConfiguration.class, SysLookupAutoConfiguration.class,
                    AuthAutoConfiguration.class, LookupAutoConfiguration.class));

    @Test
    void statelessDefaultsDoNotRequireASessionCache() {
        providers.withPropertyValues("dlz.boot.jwt.sign-key=" + java.util.UUID.randomUUID()).run(context -> {
            TokenUtil tokens = context.getBean(TokenUtil.class);
            TokenUser principal = new TokenUser();
            principal.setUserId(42L);
            TokenUtil.Pair issued = tokens.issue(principal);
            assertThat(tokens.getUserFromAccessToken(issued.access().getToken()).getUserId()).isEqualTo(42L);
            assertThat(tokens.getUserIdFromRefreshToken(issued.refresh().getToken())).isEqualTo(42L);
        });
    }

    @Test
    void singleLoginReplacesBothTokensAndIgnoresOldLogout() {
        providers.withPropertyValues("dlz.boot.jwt.sign-key=" + java.util.UUID.randomUUID(),
                        "dlz.boot.jwt.single=true")
                .withBean(ICache.class, MemoryCache::new)
                .run(context -> {
                    TokenUtil tokens = context.getBean(TokenUtil.class);
                    TokenUser principal = new TokenUser();
                    principal.setUserId(42L);
                    TokenUtil.Pair first = tokens.issue(principal);
                    TokenUtil.Pair next = tokens.issue(principal);
                    assertThat(tokens.getUserFromAccessToken(first.access().getToken())).isNull();
                    assertThat(tokens.consumeRefreshToken(first.refresh().getToken())).isNull();
                    tokens.logout(first.access().getToken());
                    assertThat(tokens.getUserFromAccessToken(next.access().getToken()).getUserId()).isEqualTo(42L);
                    assertThat(tokens.getUserIdFromRefreshToken(next.refresh().getToken())).isEqualTo(42L);
                });
    }

    @Test
    void applicationCanReplaceEachProvider() {
        ITokenUserExtractor identity = request -> null;
        PermissionChecker permissions = (user, permission) -> false;
        RoleProvider roles = user -> List.of("custom");
        DictionaryProvider dictionaries = code -> Map.of("one", "1");
        ParameterProvider parameters = key -> java.util.Optional.of("custom");
        UserProvider users = ids -> Map.of(42L, "custom user");
        DeptProvider departments = ids -> Map.of(42L, "custom department");
        providers.withPropertyValues("dlz.boot.jwt.sign-key=" + java.util.UUID.randomUUID())
                .withBean(ITokenUserExtractor.class, () -> identity)
                .withBean(PermissionChecker.class, () -> permissions)
                .withBean(RoleProvider.class, () -> roles)
                .withBean(DictionaryProvider.class, () -> dictionaries)
                .withBean(ParameterProvider.class, () -> parameters)
                .withBean(UserProvider.class, () -> users)
                .withBean(DeptProvider.class, () -> departments)
                .run(context -> {
                    assertThat(context).hasNotFailed();
                    assertThat(context.getBean(ITokenUserExtractor.class)).isSameAs(identity);
                    assertThat(context.getBean(PermissionChecker.class)).isSameAs(permissions);
                    assertThat(context.getBean(RoleProvider.class)).isSameAs(roles);
                    assertThat(context.getBean(DictionaryProvider.class)).isSameAs(dictionaries);
                    assertThat(context.getBean(ParameterProvider.class)).isSameAs(parameters);
                    assertThat(context.getBean(UserProvider.class)).isSameAs(users);
                    assertThat(context.getBean(DeptProvider.class)).isSameAs(departments);
                });
    }

    @Test
    void missingSigningKeyFailsStartup() {
        providers.run(context -> {
            assertThat(context).hasFailed();
            assertThat(context.getStartupFailure()).hasStackTraceContaining("dlz.boot.jwt.sign-key");
        });
    }
}
