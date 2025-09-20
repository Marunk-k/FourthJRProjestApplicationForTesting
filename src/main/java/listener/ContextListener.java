package listener;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import dao.HistoryDao;
import dao.RoleDao;
import dao.TestDao;
import dao.UserDao;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import service.*;
import util.CredentialsExtractor;
import liquibase.Contexts;
import liquibase.LabelExpression;
import liquibase.Liquibase;
import liquibase.database.Database;
import liquibase.database.DatabaseFactory;
import liquibase.database.jvm.JdbcConnection;
import liquibase.resource.ClassLoaderResourceAccessor;
import java.io.File;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

@WebListener
public class ContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent sce) {
        ServletContext context = sce.getServletContext();

        ObjectMapper mapper = createConfiguredMapper();

        File userFile = new File("D:\\Рабочий стол\\worrrk\\ThirdJRProject\\src\\main\\resources\\user.json");

        File testFile = new File("src/main/resources/tests");

        File historyFile = new File("D:\\Рабочий стол\\worrrk\\ThirdJRProject\\src\\main\\resources\\history.json");

        initServices(context, mapper, userFile, testFile, historyFile);
        try {
            runLiquibaseMigrations();
        } catch (Exception e) {
            System.err.println("Liquibase migration failed: " + e.getMessage());
            e.printStackTrace();
            throw e; // Перебросьте исключение, чтобы видеть полный стектрейс
        }
    }

    private void runLiquibaseMigrations() {
        try {
            // Явная регистрация драйвера
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL JDBC Driver not found", e);
        }

        try (InputStream input = getClass().getClassLoader().getResourceAsStream("liquibase.properties")) {
            Properties properties = new Properties();
            properties.load(input);

            String url = properties.getProperty("url");
            String username = properties.getProperty("username");
            String password = properties.getProperty("password");
            System.out.println(url + " " + username + " " + password);
            String changeLogFile = properties.getProperty("changeLogFile");

            Connection connection = DriverManager.getConnection(url, username, password);

            Database database = DatabaseFactory.getInstance()
                    .findCorrectDatabaseImplementation(new JdbcConnection(connection));

            Liquibase liquibase = new Liquibase(
                    changeLogFile,
                    new ClassLoaderResourceAccessor(),
                    database
            );

            liquibase.update(new Contexts(), new LabelExpression());
            connection.close();

        } catch (Exception e) {
            throw new RuntimeException("Ошибка выполнения миграций Liquibase", e);
        }
    }

    private ObjectMapper createConfiguredMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }

    private void initServices(ServletContext context,
                              ObjectMapper mapper,
                              File userFile,
                              File testDir,
                              File historyFile) {

        CredentialsExtractor credentialsExtractor = new CredentialsExtractor();
        UserDao userDao = new UserDao(userFile);
        TestDao testDao = new TestDao(mapper, testDir);
        HistoryDao historyDao = new HistoryDao(mapper, historyFile);
        RoleDao roleDao = new RoleDao(mapper);

        UserService userService = new UserService(userDao);
        AuthService authService = new AuthService(credentialsExtractor, userService);
        TestService testService = new TestService(testDao);
        HistoryService historyService = new HistoryService(historyDao, testService);
        ResultService resultService = new ResultService();
        RoleService roleService = new RoleService(roleDao);

        context.setAttribute("credentialsExtractor", credentialsExtractor);
        context.setAttribute("userService", userService);
        context.setAttribute("authService", authService);
        context.setAttribute("testService", testService);
        context.setAttribute("historyService", historyService);
        context.setAttribute("resultService", resultService);
        context.setAttribute("roleService", roleService);
    }
}
