# 🏆 HDSports

**Hệ thống bán hàng dụng cụ và thời trang thể thao — Java Web**

**Java 21 · Servlet/JSP · Tomcat 10.1 · JDBC · MySQL/MariaDB · Bootstrap · Ollama (tùy chọn)**

*Dự án học tập — minh họa quy trình mua sắm và quản trị cửa hàng thể thao.*

## 📌 Giới thiệu

**HDSports** là ứng dụng thương mại điện tử bán sản phẩm thể thao, xây dựng theo kiến trúc **MVC**, với các lớp `controller`, `service`, `data.dao`, `data.impl` và `model`. Website có giao diện dành cho khách mua hàng, khu vực quản trị và **Trợ lý ảo HDSports** hỗ trợ mua sắm.

Dự án chạy bằng **Apache Tomcat**, sử dụng **MySQL/MariaDB** qua JDBC/JNDI. **GitHub chỉ lưu trữ mã nguồn; GitHub Pages không chạy được Servlet/JSP hoặc database**.

> [!NOTE]
> **Lưu ý về thanh toán:** VNPAY đang tích hợp ở **môi trường Sandbox** dành cho thử nghiệm. Không thực hiện giao dịch thu tiền thật. Chức năng IPN cần endpoint HTTPS công khai có thể truy cập từ máy chủ VNPAY; `localhost` không nhận được IPN trực tiếp.

## ✨ Tính năng

### Khách hàng

- Xem trang chủ, banner, bộ môn thể thao, danh mục, thương hiệu và sản phẩm.
- Tìm kiếm, lọc và xem thông tin chi tiết sản phẩm; lựa chọn màu sắc, kích thước và số lượng theo biến thể.
- Quản lý giỏ hàng, áp dụng mã giảm giá, hoàn tất đặt hàng.
- Thanh toán khi nhận hàng (**COD**) hoặc chuyển sang cổng **VNPAY Sandbox**.
- Đăng ký, đăng nhập, cập nhật hồ sơ, xem lịch sử và trạng thái đơn hàng.
- Sử dụng **Trợ lý ảo HDSports** để hỏi về sản phẩm và mua sắm; xem gợi ý sản phẩm với ảnh, giá và thông tin biến thể, tra cứu đơn hàng của tài khoản đăng nhập.

### Quản trị viên

- Dashboard tổng quan; quản lý đơn hàng và trạng thái đơn.
- Quản lý sản phẩm, biến thể (màu/size/tồn kho), ảnh sản phẩm.
- Quản lý bộ môn/danh mục, loại sản phẩm, thương hiệu và hình ảnh liên quan.
- Quản lý mã giảm giá và tài khoản người dùng.

### Chatbot miễn phí

- **Chế độ mặc định:** Java + MySQL và bộ nhận diện ý định theo quy tắc.
- **Chế độ tùy chọn:** [Ollama](https://ollama.com/) chạy cục bộ để hỗ trợ nhận diện ý định tiếng Việt; khi không kết nối được sẽ quay về chế độ Java/MySQL.
- Chỉ sử dụng giá/tồn kho lấy từ hệ thống; không tự tạo số liệu khi không có dữ liệu.
- Chỉ tra cứu đơn hàng của tài khoản hiện tại; không yêu cầu mật khẩu, OTP hoặc thông tin thẻ; từ chối câu hỏi ngoài phạm vi HDSports.
- Chatbot tự giới thiệu là **“Trợ lý ảo HDSports”**, một hệ thống tự động, không phải nhân viên thật.

## 🧰 Công nghệ sử dụng

| Thành phần | Công nghệ |
| :--- | :--- |
| Ngôn ngữ | Java 21 |
| Backend | Jakarta Servlet/JSP, JSTL; Jakarta EE Web 10 |
| Máy chủ | Apache Tomcat 10.1.x |
| Cơ sở dữ liệu | MySQL / MariaDB, JDBC, JNDI DataSource `jdbc/hdsports` |
| Frontend | HTML, CSS, JavaScript, Bootstrap 5.3.3, Bootstrap Icons 1.11.3 |
| IDE / build | Apache NetBeans, Apache Ant (NetBeans Web Project) |
| Xác thực mật khẩu | jBCrypt 0.4 |
| JDBC driver | MySQL Connector/J 8.4.0 |
| Thanh toán | VNPAY Sandbox |
| Chatbot tùy chọn | Ollama local (`qwen2.5:1.5b` theo cấu hình mẫu) |

**Thư viện Java được project tham chiếu từ ổ đĩa trên máy phát triển**, không được đóng gói thành thư mục thư viện nguồn trong bản ZIP. Người tải về cần tự cài JAR hợp lệ và cập nhật **Project Properties → Libraries** trong NetBeans.

## 🗂️ Cấu trúc dự án

```text
HDSports/
├── src/java/
│   ├── controller/           # Servlet khách hàng, checkout, VNPAY, chatbot
│   │   └── admin/            # Servlet quản trị
│   ├── data/
│   │   ├── dao/              # Interface truy xuất dữ liệu
│   │   ├── impl/             # JDBC implementation
│   │   ├── driver/           # JNDI DataSource
│   │   └── utils/
│   ├── filter/               # Auth, Admin, CSRF, Encoding
│   ├── listener/             # Khởi tạo dữ liệu dùng chung
│   ├── model/
│   ├── payment/              # VNPAY, quản lý giao dịch
│   └── service/              # Chatbot và xử lý nghiệp vụ
├── web/
│   ├── assets/               # CSS, JS, SVG, ảnh giao diện và sản phẩm mẫu
│   ├── META-INF/             # Cấu hình JNDI local (không commit secret)
│   └── WEB-INF/
│       ├── inc/              # Component JSP, navbar, footer, chatbot
│       ├── views/            # JSP khách hàng và quản trị
│       └── web.xml
├── test/test/                # Các bài kiểm thử chatbot
├── uploads/                  # Ảnh Admin tải lên tại runtime (không commit)
├── nbproject/                # Cấu hình dự án NetBeans
└── build.xml
```

## 🚀 Hướng dẫn chạy trên máy cá nhân

### 1. Yêu cầu

- JDK **21**.
- **Apache NetBeans** và **Tomcat 10.1.x** (Servlet/Jakarta EE 10).
- **MySQL hoặc MariaDB** đang chạy (ví dụ qua XAMPP).
- Các thư viện JAR tương ứng:
  - `jakarta.servlet.jsp.jstl-3.0.1.jar`
  - `jakarta.servlet.jsp.jstl-api-3.0.2.jar`
  - `jbcrypt-0.4.jar`
  - `mysql-connector-j-8.4.0.jar`
- Internet cho các tài nguyên CDN và VNPAY Sandbox; chatbot cơ bản Java/MySQL không yêu cầu API AI.

### 2. Lấy mã nguồn

```bash
git clone https://github.com/GITHUB_USERNAME/REPOSITORY_NAME.git
```

Mở thư mục `HDSports` bằng **NetBeans → File → Open Project**. Thay `GITHUB_USERNAME` và `REPOSITORY_NAME` bằng tên repository thật.

### 3. Chuẩn bị database

1. Tạo database tên **`hdsports`** và một tài khoản MySQL có quyền cần thiết.
2. **Import bản schema và dữ liệu mẫu đã được làm sạch thông tin cá nhân** từ bản sao lưu riêng của người phát triển.
3. Project ZIP hiện tại **không chứa file `.sql` khởi tạo**, vì vậy chưa thể khôi phục toàn bộ database chỉ bằng `git clone`. Cần chuẩn bị tệp SQL an toàn trước khi chia sẻ cho người khác tự chạy.

### 4. Cấu hình JNDI DataSource

Sao chép tệp mẫu `web/META-INF/context.example.xml` thành `web/META-INF/context.xml`, rồi điền username/password của database **trên máy của bạn**:

```xml
<Resource
    name="jdbc/hdsports"
    auth="Container"
    type="javax.sql.DataSource"
    factory="org.apache.tomcat.dbcp.dbcp2.BasicDataSourceFactory"
    driverClassName="com.mysql.cj.jdbc.Driver"
    url="jdbc:mysql://localhost:3306/hdsports?useUnicode=true&amp;characterEncoding=UTF-8"
    username="YOUR_DB_USER"
    password="YOUR_DB_PASSWORD" />
```

> [!WARNING]
> **Không commit `context.xml` chứa thông tin thật.**

Bảo đảm JDBC driver được Tomcat ứng dụng nạp đúng. Tên JNDI dùng trong chương trình là `java:comp/env/jdbc/hdsports`.

### 5. Cấu hình thư viện Java

Trong **NetBeans → Project Properties → Libraries**, sửa các đường dẫn JAR vì `nbproject/project.properties` trong bản phát triển gốc tham chiếu thư mục tuyệt đối trên Windows. Kiểm tra JDK của project là **21** và chọn đúng máy chủ Tomcat.

### 6. Chạy ứng dụng

1. Khởi động MySQL/MariaDB.
2. Trong NetBeans: **Clean and Build → Run Project**.
3. Truy cập **`http://localhost:8080/HDSports/home`** (nếu context path là `/HDSports`).
4. Tạo tài khoản khách hàng bằng form đăng ký. Tài khoản quản trị phụ thuộc vào dữ liệu DB được import; repository **không công bố sẵn mật khẩu Admin**.

### 7. Ảnh upload

Ảnh tĩnh đi cùng mã nguồn đặt tại `web/assets/images/`.

Ảnh do Admin tải lên được lưu bên ngoài `web`:

- `uploads/products/`
- `uploads/categories/`
- `uploads/brands/`

Các Servlet ảnh phục vụ ảnh theo đường dẫn ứng dụng. Thư mục `uploads/` được loại khỏi Git để tránh commit dữ liệu phát sinh. Nếu database tham chiếu ảnh upload, cần cung cấp riêng các ảnh demo được phép công bố.

## 💳 VNPAY Sandbox (tùy chọn)

Tích hợp VNPAY đọc cấu hình từ **biến môi trường** hoặc Java system properties; không đặt mã bí mật trong Git:

| Biến môi trường | Ý nghĩa |
| :--- | :--- |
| `HDSPORTS_VNPAY_TMN_CODE` | Mã website Sandbox |
| `HDSPORTS_VNPAY_HASH_SECRET` | Khóa ký giao dịch (bí mật) |
| `HDSPORTS_VNPAY_PUBLIC_BASE_URL` | HTTPS public base URL, kết thúc bằng `/HDSports` |

Ví dụ cấu hình URL công khai (minh họa): `https://your-host.example/HDSports`.

> [!IMPORTANT]
> **Lưu ý:** `VnpayConfig.requireConfigured()` yêu cầu URL HTTPS công khai kết thúc `/HDSports`; vì vậy chỉ chạy localhost mà không có URL công khai hợp lệ thì **không thể hoàn thành đầy đủ luồng VNPAY hiện tại**. IPN phải truy cập được từ máy chủ VNPAY. Không coi callback trình duyệt là bằng chứng thanh toán cuối cùng.

## 🤖 Bật Ollama local (tùy chọn)

Không cần Ollama để dùng chatbot Java/MySQL cơ bản.

```bash
ollama pull qwen2.5:1.5b
ollama list
```

Cấu hình môi trường của tiến trình Tomcat/NetBeans:

```text
HD_CHAT_OLLAMA_ENABLED=true
HD_CHAT_OLLAMA_MODEL=qwen2.5:1.5b
```

Ollama API mặc định sử dụng `http://127.0.0.1:11434`. Khi tắt hoặc không kết nối được Ollama, chatbot dùng cơ chế Java/MySQL dự phòng. Dữ liệu giá và tồn kho luôn lấy từ database, không lấy từ câu trả lời tự sinh của AI.

## 🔐 Bảo mật và phạm vi sử dụng

- Có `AuthFilter`, `AdminFilter` và `CsrfFilter`; một số đầu ra JSP được escape bằng JSTL.
- Password được xử lý bằng jBCrypt; không ghi mật khẩu hoặc thông tin thẻ vào khung chat.
- Nguồn ảnh upload được kiểm tra và phục vụ qua Servlet riêng.
- **Lưu ý trước khi triển khai công khai:** cần kiểm thử thêm XSS, clickjacking, kiểm tra security headers, CSRF, quản lý session và IPN. Mã nguồn này **chưa được chứng nhận an toàn production**.
- Chỉ sử dụng tài khoản, giao dịch và dữ liệu thử nghiệm khi trình diễn.

## 🧪 Kiểm thử

Các file kiểm thử chatbot nằm ở `test/test/`:

- `ChatServiceC2Test.java`
- `ChatC4SmokeTest.java`
- `ChatC4LocalMockTest.java`
- `ChatC6RegressionTest.java`

Đây là các bài kiểm thử Java theo cấu trúc dự án hiện tại; cấu hình và phụ thuộc thực tế cần được kiểm tra trên NetBeans. Các bài thử đơn vị không thay thế kiểm thử tích hợp với MySQL/Tomcat/VNPAY thật.

## 📖 Tài liệu và bản quyền

Đây là repository phục vụ **lưu trữ, học tập và trình bày đồ án**. Tác giả hoặc nhóm thực hiện cần bổ sung tên, học phần và thông tin trường nếu muốn công khai.

**Mã nguồn tự phát triển:** Bản quyền được bảo lưu theo file [`LICENSE`](LICENSE). Đây **không phải giấy phép nguồn mở** và không tự động cho phép người khác sao chép, sử dụng lại hoặc phân phối mã nguồn ngoài các quyền mặc định theo pháp luật và điều khoản GitHub.

**Nội dung bên thứ ba:** Tên thương hiệu, logo nhà sản xuất, ảnh sản phẩm, ảnh minh họa, thư viện, bộ biểu tượng và tài nguyên bên thứ ba thuộc quyền của chủ sở hữu tương ứng; file `LICENSE` không cấp quyền đối với những tài sản đó. Kiểm tra quyền sử dụng trước khi public.

---

*HDSports · Java Web · Dự án học tập*
