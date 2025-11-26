
package Config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.web.context.ServletContextAware;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.view.InternalResourceViewResolver;
import org.springframework.web.servlet.view.JstlView;
import javax.servlet.ServletContext;
import javax.servlet.FilterRegistration;
import org.springframework.web.filter.CharacterEncodingFilter;

@Configuration
@EnableWebMvc
@ComponentScan(basePackages = "Controlador")
public class WebConfig implements WebMvcConfigurer, ServletContextAware {
    @Autowired
    private Environment env;

    @Bean
    public InternalResourceViewResolver viewResolver() {
        InternalResourceViewResolver resolver = new InternalResourceViewResolver();
        resolver.setViewClass(JstlView.class);
        resolver.setPrefix("/WEB-INF/Vistas/");
        resolver.setSuffix(".jsp");
        return resolver;
    }

    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/resources/**")
                .addResourceLocations("/resources/");
    }

    @Override
    public void setServletContext(ServletContext servletContext) {
        String key = System.getenv("GOOGLE_MAPS_API_KEY");
        if (key == null || key.isEmpty()) {
            key = env.getProperty("google.maps.key", "");
        }
        if (key != null && !key.isEmpty()) {
            servletContext.setAttribute("GOOGLE_MAPS_API_KEY", key);
        }
        CharacterEncodingFilter f = new CharacterEncodingFilter();
        f.setEncoding("UTF-8");
        f.setForceEncoding(true);
        FilterRegistration.Dynamic fr = servletContext.addFilter("characterEncodingFilter", f);
        if (fr != null) {
            fr.addMappingForUrlPatterns(null, false, "/*");
        }
    }
}
