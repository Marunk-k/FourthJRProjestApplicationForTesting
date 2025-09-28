package util;

public final class WebConstants {

    private WebConstants() {
    }
    public static final String HIBERNATE_DRIVER = "org.postgresql.Driver";
    public static final String HIBERNATE_DIALECT = "org.hibernate.dialect.PostgreSQLDialect";
    public static final String HIBERNATE_URL = "jdbc:postgresql://localhost:5432/testingAppDB";
    public static final String HIBERNATE_USER = "root";
    public static final String HIBERNATE_PASS = "root";

    public static final String C3P0_MIN_SIZE = "5";
    public static final String C3P0_MAX_SIZE = "20";
    public static final String C3P0_TIMEOUT = "300";
    public static final String C3P0_MAX_STATEMENTS = "50";

    public static final String HIBERNATE_SHOW_SQL = "true";
    public static final String HIBERNATE_FORMAT_SQL = "true";
    public static final String HIBERNATE_HBM2DDL_AUTO = "validate";

    public static final String PARAM_METHOD = "_method";
    public static final String URL_LOGIN = "/login";
    public static final String URL_USER_MAIN = "/secure/userMain";

    public static final String USER_SERVICE = "userService";
    public static final String AUTH_SERVICE = "authService";
    public static final String TEST_SERVICE = "testService";
    public static final String RESULT_SERVICE = "resultService";
    public static final String CREDENTIALS_EXTRACTOR = "credentialsExtractor";

    public static final String CURRENT_FILTER = "currentFilter";
    public static final String TESTS = "tests";
    public static final String UNIQUE_TOPICS = "uniqueTopics";
    public static final String TOPIC_FILTER = "topicFilter";
    public static final String ATTR_USER_HISTORY = "userHistory";
    public static final String ATTR_BEST_RESULTS = "bestResults";
    public static final String TEST_ID = "testId";
    public static final String TEST_NAME = "testName";
    public static final String TEST_TOPIC = "testTopic";
    public static final String TEST_TIME_LIMIT = "timeLimitMinutes";
    public static final String USER = "user";
    public static final String UTF = "UTF-8";
    public static final String CONTENT_TYPE = "text/html; charset=UTF-8";
    public static final String LOGIN = "login";
    public static final String PASSWORD = "password";

    public static final String ERROR = "error";

    public static final String PARAM_RESOURCE_NAME = "resourceName";

    public static final String PATH_ADMIN_MAIN = "/secure/admin/adminMain.jsp";
    public static final String PATH_TEST_MANAGE = "/secure/admin/testManage.jsp";
    public static final String PATH_TEST_MANAGE_NON_JSP = "/secure/admin/testManage";
    public static final String PATH_TEST_EDIT = "/secure/admin/testEdit.jsp";
    public static final String PATH_TEST_CREATING = "/secure/admin/testCreating.jsp";
    public static final String PATH_HISTORY = "/secure/history.jsp";
    public static final String PATH_MY_RESULTS = "/secure/myResults.jsp";
    public static final String PATH_USER_MAIN = "/secure/userMain.jsp";
    public static final String PATH_USER_MAIN_NON_JSP = "/secure/userMain";
    public static final String PATH_LOGIN = "/WEB-INF/jsp/login.jsp";
    public static final String PATH_BLOCKED = "/WEB-INF/jsp/blocked.jsp";
    public static final String PATH_REGISTER = "/WEB-INF/jsp/register.jsp";

    public static final String URL_AUTH = "/auth";;
    public static final String URL_LOGOUT = "/secure/logout";
    public static final String URL_REGISTER = "/register";

    public static final String URL_ADMIN_MAIN = "/secure/admin/adminMain";
    public static final String URL_TEST_MANAGE = "/secure/admin/testManage";
    public static final String URL_TEST_EDIT = "/secure/admin/testEdit";
    public static final String URL_TEST_CREATING = "/secure/admin/testCreating";

    public static final String URL_HISTORY = "/secure/history";
    public static final String URL_MY_RESULTS = "/secure/myResults";
    public static final String URL_ADMIN = "/secure/admin/*";
    public static final String URL_SECURE= "/secure/*";
    public static final String URL_ALL= "/*";

}
