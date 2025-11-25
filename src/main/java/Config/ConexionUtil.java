package Config;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import org.springframework.jdbc.datasource.DriverManagerDataSource;
import java.util.Properties;
import java.io.InputStream;

public class ConexionUtil
{
    // Variable de instancia para almacenar el DataSource de conexión a base de datos
    private static DataSource dataSource;
    
    // Bloque estático para inicializar el DataSource al cargar la clase
    static
    {
        String url = null;
        String user = null;
        String pass = null;
        try {
            Properties props = new Properties();
            InputStream in = ConexionUtil.class.getClassLoader().getResourceAsStream("application.properties");
            if (in != null) {
                props.load(in);
                in.close();
            }
            url = props.getProperty("spring.datasource.url");
            user = props.getProperty("spring.datasource.username");
            pass = props.getProperty("spring.datasource.password");
        } catch (Exception ignored) {}
        if (url != null && url.startsWith("${")) url = null;
        if (user != null && user.startsWith("${")) user = null;
        if (pass != null && pass.startsWith("${")) pass = null;

        if (url == null || url.isEmpty()) {
            url = System.getProperty("spring.datasource.url");
        }
        if (url == null || url.isEmpty()) {
            url = System.getenv("SPRING_DATASOURCE_URL");
        }

        if (user == null || user.isEmpty()) {
            user = System.getProperty("spring.datasource.username");
        }
        if (user == null || user.isEmpty()) {
            user = System.getenv("SPRING_DATASOURCE_USERNAME");
        }
        if (pass == null || pass.isEmpty()) {
            pass = System.getProperty("spring.datasource.password");
        }
        if (pass == null || pass.isEmpty()) {
            pass = System.getenv("SPRING_DATASOURCE_PASSWORD");
        }

        if (url != null && !url.isEmpty()) {
            if (user == null || user.isEmpty()) {
                user = System.getenv("DB_USER");
                if (user == null || user.isEmpty()) user = "root";
            }
            if (pass == null) {
                pass = System.getenv("DB_PASS");
                if (pass == null) pass = "";
            }
            DriverManagerDataSource ds = new DriverManagerDataSource();
            ds.setDriverClassName("org.mariadb.jdbc.Driver");
            ds.setUrl(url);
            ds.setUsername(user);
            ds.setPassword(pass);
            dataSource = ds;
        } else {
            String host = System.getenv("DB_HOST");
            if (host == null || host.isEmpty()) host = "mariadb";
            String name = System.getenv("DB_NAME");
            if (name == null || name.isEmpty()) name = "goodfellaz";
            String builtUrl = "jdbc:mariadb://" + host + ":3306/" + name;
            String builtUser = System.getenv("DB_USER");
            if (builtUser == null || builtUser.isEmpty()) builtUser = "root";
            String builtPass = System.getenv("DB_PASS");
            if (builtPass == null) builtPass = "";
            DriverManagerDataSource ds = new DriverManagerDataSource();
            ds.setDriverClassName("org.mariadb.jdbc.Driver");
            ds.setUrl(builtUrl);
            ds.setUsername(builtUser);
            ds.setPassword(builtPass);
            dataSource = ds;
        }
    }
    
    // Método público para obtener una conexión del pool de conexiones
    public static Connection getConexion() throws SQLException
    {
        return dataSource.getConnection();
    }
}