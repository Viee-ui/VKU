# AIPO User Management System

Ứng dụng quản lý người dùng xây dựng trên **Spring MVC + Spring Data JPA + MySQL**.

---

## Cấu trúc Project

```
aipo-user-management/
├── pom.xml                              # Maven dependencies
├── sql/
│   └── create_table.sql                 # Script tạo DB + sample data
└── src/main/
    ├── java/com/aipo/usermanagement/
    │   ├── config/
    │   │   ├── AppConfig.java           # Spring Core (IoC, JPA, DataSource)
    │   │   ├── WebMvcConfig.java        # Spring MVC (ViewResolver, Resources)
    │   │   ├── SecurityConfig.java      # Spring Security (Login, Auth)
    │   │   ├── WebAppInitializer.java   # Thay thế web.xml
    │   │   └── LoggingInterceptor.java  # Request logging
    │   ├── entity/
    │   │   ├── TurbineUser.java         # @Entity bảng turbine_user
    │   │   ├── EipMCompany.java         # @Entity bảng eip_m_company
    │   │   ├── EipMPost.java            # @Entity bảng eip_m_post
    │   │   ├── EipMPosition.java        # @Entity bảng eip_m_position
    │   │   └── TurbineGroup.java        # @Entity bảng turbine_group
    │   ├── repository/
    │   │   ├── UserRepository.java      # Spring Data JPA + JPQL queries
    │   │   ├── PostRepository.java
    │   │   └── PositionRepository.java
    │   ├── service/
    │   │   └── UserService.java         # Interface nghiệp vụ
    │   ├── service/impl/
    │   │   ├── UserServiceImpl.java     # Cài đặt nghiệp vụ + file upload
    │   │   └── UserDetailsServiceImpl.java # Spring Security authentication
    │   ├── dto/
    │   │   └── UserFormDto.java         # Form binding + validation
    │   └── controller/
    │       ├── UserController.java      # /users/** endpoints
    │       └── HomeController.java      # / và /login
    ├── resources/
    │   ├── application.properties       # Cấu hình DB, Hibernate
    │   └── logback.xml                  # Cấu hình logging
    └── webapp/
        ├── WEB-INF/views/
        │   ├── common/
        │   │   ├── header.jsp           # Banner + Menu (dùng chung)
        │   │   └── footer.jsp           # Scripts + closing tags
        │   ├── index.jsp                # Trang chủ
        │   ├── login.jsp                # Trang đăng nhập
        │   └── user/
        │       ├── search.jsp           # Search User page (có popup)
        │       └── add-form.jsp         # Form Add User (trong popup)
        └── resources/
            ├── css/fStyle.css           # Custom CSS (theo convention spec)
            └── js/aipo.js               # JavaScript (modal, Ajax, search)
```

---

## Hướng dẫn cài đặt & chạy

### 1. Yêu cầu môi trường
- JDK 1.8+
- Maven 3+
- MySQL 5.7+ / 8.0+
- Apache Tomcat 7+
- Eclipse IDE / STS (hoặc IntelliJ)

### 2. Tạo Database
```sql
-- Chạy file SQL:
mysql -u root -p < sql/create_table.sql
```
Hoặc mở MySQL Workbench và chạy nội dung file `sql/create_table.sql`.

### 3. Cấu hình kết nối
Mở file `src/main/resources/application.properties` và sửa:
```properties
db.url=jdbc:mysql://localhost:3306/aipo_db?...
db.username=your_username
db.password=your_password
```

### 4. Build & Deploy
```bash
# Build WAR file
mvn clean package

# Deploy lên Tomcat
cp target/user-management-1.0.0.war $TOMCAT_HOME/webapps/
# Hoặc dùng Eclipse: Run As > Run on Server
```

### 5. Truy cập ứng dụng
- URL: `http://localhost:8080/user-management/`
- Login mặc định: `admin` / `password`

---

## Công nghệ sử dụng
| Công nghệ | Mục đích |
|-----------|----------|
| Spring MVC 5.3 | Web framework, Controller, View |
| Spring Data JPA | ORM, Repository pattern |
| Hibernate 5.6 | JPA implementation |
| Spring Security 5.7 | Authentication, Authorization |
| MySQL 8 | Database |
| HikariCP | Connection Pool |
| JSTL | JSP tag library |
| jQuery 3.7 | Ajax, DOM manipulation |
| BCrypt | Password hashing |

---

## Database Schema

```
eip_m_company (1) ----< eip_m_post (N)
eip_m_post    (1) ----> turbine_group (1:1 qua group_name)
turbine_user  (N) ----> eip_m_company (1)
turbine_user  (N) ----> eip_m_position (1)
turbine_user  (N) ----> eip_m_post (1)
```

---

## API Endpoints

| Method | URL | Chức năng |
|--------|-----|-----------|
| GET | `/users` | Search User page |
| GET | `/users?keyword=...` | Tìm kiếm theo tên |
| GET | `/users?postId=...` | Lọc theo phòng ban |
| POST | `/users/add` | Thêm user mới |
| POST | `/users/remove` | Xóa user đã chọn |
| POST | `/users/enable` | Enable user đã chọn |
| POST | `/users/disable` | Disable user đã chọn |
| GET | `/users/ajax/search` | Tìm kiếm (JSON) |
| GET | `/users/ajax/check-login` | Kiểm tra login name |
| GET | `/login` | Trang login |
| POST | `/login-process` | Xử lý đăng nhập |
| GET | `/logout` | Đăng xuất |
