package com.aipo.usermanagement.config;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.*;
import org.springframework.orm.jpa.vendor.HibernateJpaVendorAdapter;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.EnableTransactionManagement;

import javax.persistence.EntityManagerFactory;
import javax.sql.DataSource;
import java.util.Properties;

/**
 * AppConfig - Cấu hình Spring Core (IoC, DI, JPA, Transaction)
 *
 * Thay thế file applicationContext.xml bằng Java Config thuần túy.
 * Scan tất cả bean trong package com.aipo.usermanagement.
 */
@Configuration
@ComponentScan(basePackages = "com.aipo.usermanagement")
@EnableTransactionManagement                          // Bật @Transactional
@EnableJpaRepositories(
    basePackages = "com.aipo.usermanagement.repository"  // Spring Data JPA repositories
)
@PropertySource("classpath:application.properties")   // Load file cấu hình
public class AppConfig {

    // Inject giá trị từ application.properties
    @Value("${db.driver}")         private String dbDriver;
    @Value("${db.url}")            private String dbUrl;
    @Value("${db.username}")       private String dbUsername;
    @Value("${db.password}")       private String dbPassword;

    @Value("${db.pool.maximumPoolSize}") private int maxPoolSize;
    @Value("${db.pool.minimumIdle}")     private int minIdle;
    @Value("${db.pool.connectionTimeout}") private long connTimeout;

    @Value("${hibernate.dialect}")       private String hibernateDialect;
    @Value("${hibernate.hbm2ddl.auto}")  private String hbm2ddlAuto;
    @Value("${hibernate.show_sql}")      private String showSql;
    @Value("${hibernate.format_sql}")    private String formatSql;

    /**
     * DataSource sử dụng HikariCP (Connection Pool hiệu năng cao)
     */
    @Bean
    public DataSource dataSource() {
        HikariDataSource ds = new HikariDataSource();
        ds.setDriverClassName(dbDriver);
        ds.setJdbcUrl(dbUrl);
        ds.setUsername(dbUsername);
        ds.setPassword(dbPassword);
        ds.setMaximumPoolSize(maxPoolSize);
        ds.setMinimumIdle(minIdle);
        ds.setConnectionTimeout(connTimeout);
        ds.setPoolName("AIPO-HikariPool");
        return ds;
    }

    /**
     * EntityManagerFactory - Cấu hình Hibernate làm JPA Provider
     */
    @Bean
    public LocalContainerEntityManagerFactoryBean entityManagerFactory(DataSource dataSource) {
        LocalContainerEntityManagerFactoryBean emf = new LocalContainerEntityManagerFactoryBean();
        emf.setDataSource(dataSource);
        // Scan các class @Entity trong package entity
        emf.setPackagesToScan("com.aipo.usermanagement.entity");

        HibernateJpaVendorAdapter vendorAdapter = new HibernateJpaVendorAdapter();
        emf.setJpaVendorAdapter(vendorAdapter);

        // Cấu hình Hibernate properties
        Properties props = new Properties();
        props.put("hibernate.dialect",        hibernateDialect);
        props.put("hibernate.hbm2ddl.auto",   hbm2ddlAuto);
        props.put("hibernate.show_sql",        showSql);
        props.put("hibernate.format_sql",      formatSql);
        props.put("hibernate.use_sql_comments", "true");
        emf.setJpaProperties(props);
        return emf;
    }

    /**
     * Transaction Manager - Quản lý transaction JPA
     */
    @Bean
    public PlatformTransactionManager transactionManager(EntityManagerFactory emf) {
        return new JpaTransactionManager(emf);
    }
}
