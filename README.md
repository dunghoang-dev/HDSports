# 🏆 HDSports

**Hệ thống bán hàng dụng cụ và thời trang thể thao — Java Web**

**Java 21 · Servlet/JSP · Tomcat 10.1 · JDBC/JNDI · MySQL/TiDB · Bootstrap · Docker**

*Dự án học tập xây dựng theo kiến trúc MVC, hỗ trợ mua sắm trực tuyến và quản trị cửa hàng thể thao.*

🌐 **Website demo:** [HDSports trên Render](https://hdsports-web.onrender.com/HDSports/home)

## 📌 Giới thiệu

**HDSports** là ứng dụng thương mại điện tử dành cho sản phẩm thể thao, tổ chức mã nguồn theo các lớp `controller`, `service`, `data.dao`, `data.impl` và `model`. Hệ thống gồm giao diện khách hàng, khu vực quản trị và **Trợ lý ảo HDSports**.

Dự án hỗ trợ phát triển trên **NetBeans + Tomcat + MySQL/MariaDB (XAMPP)** và triển khai bản demo bằng **Maven + Docker + Render**, kết nối **TiDB Cloud**. Ảnh do quản trị viên tải lên ở môi trường cloud được lưu bằng **Cloudinary**. Thanh toán trực tuyến sử dụng **VNPAY Sandbox**, không phải thanh toán production.

## ✨ Tính năng

### Khách hàng

- Xem sản phẩm theo bộ môn, danh mục, loại sản phẩm và thương hiệu; tìm kiếm, lọc và xem chi tiết.
- Chọn biến thể kích thước/màu sắc, quản lý số lượng và giỏ hàng; sử dụng mã giảm giá.
- Đặt hàng **COD** hoặc thanh toán qua **VNPAY Sandbox**.
- Đăng ký, đăng nhập, cập nhật hồ sơ, theo dõi lịch sử và trạng thái đơn hàng.
- Tra cứu thông tin mua sắm qua **Trợ lý ảo HDSports**.

### Quản trị viên

- Dashboard và quản lý đơn hàng, lịch sử chuyển trạng thái.
- Quản lý bộ môn, loại sản phẩm, thương hiệu, sản phẩm, biến thể, giá và tồn kho.
- Upload ảnh sản phẩm và ảnh danh mục/thương hiệu.
- Quản lý mã giảm giá và tài khoản người dùng; khóa/mở khóa tài khoản.

### Trợ lý ảo HDSports

- Mặc định hoạt động bằng Java và dữ liệu từ database; **Ollama** là tùy chọn chạy cục bộ.
- Tư vấn sản phẩm, giá và tồn kho dựa trên dữ liệu hệ thống, không tự bịa số liệu.
- Giới hạn trong phạm vi cửa hàng, không yêu cầu mật khẩu/OTP/thông tin thẻ và không cung cấp dữ liệu khách hàng khác.
- Tự giới thiệu là **“Trợ lý ảo HDSports”**, không phải nhân viên thật.

## 🧰 Công nghệ sử dụng

| Thành phần | Công nghệ |
| :--- | :--- |
| Ngôn ngữ và backend | Java 21, Jakarta Servlet/JSP, JSTL |
| Web server | Apache Tomcat 10.1.x |
| Cơ sở dữ liệu | MySQL/MariaDB (local), TiDB Cloud (demo), JDBC/JNDI `jdbc/hdsports` |
| Frontend | HTML, CSS, JavaScript, Bootstrap 5.3.3, Bootstrap Icons |
| Phát triển local | Apache NetBeans, Apache Ant, XAMPP |
| Build và triển khai cloud | Maven, Docker, Render |
| Lưu trữ ảnh cloud | Cloudinary; ảnh tĩnh/demo đóng gói cùng ứng dụng |
| Xác thực | jBCrypt, Session, Filter và CSRF token |
| Thanh toán | COD, VNPAY Sandbox (Return URL/IPN) |
| Chatbot tùy chọn | Ollama local (`qwen2.5:1.5b`) |

## 🗂️ Cấu trúc dự án

```text
HDSports/
├── src/java/
│   ├── controller/          # Servlet khách hàng, Admin, Checkout, VNPAY
│   ├── data/                # DAO, JDBC implementation, kết nối dữ liệu
│   ├── filter/              # Xác thực, phân quyền, CSRF
│   ├── listener/
│   ├── model/
│   ├── payment/             # VNPAY và xử lý giao dịch
│   └── service/             # Chatbot, nghiệp vụ và xử lý ảnh
├── web/
│   ├── assets/              # CSS, JS, hình ảnh tĩnh
│   ├── WEB-INF/             # JSP, web.xml
│   └── META-INF/            # Mẫu cấu hình local
├── cloud/
│   ├── HDSports.xml         # JNDI cho triển khai cloud
│   └── demo-products/       # Ảnh demo đóng gói trong Docker
├── test/                    # Kiểm thử
├── nbproject/               # Cấu hình NetBeans
├── pom.xml                  # Maven build
├── Dockerfile               # Docker/Tomcat trên Render
└── build.xml                # NetBeans/Ant
```

Các thư mục `build/`, `dist/`, `target/`, `uploads/` và file cấu hình chứa thông tin riêng không dùng để chia sẻ source. `cloud/demo-products/` khác với `uploads/`: đây là nguồn ảnh mẫu được đưa vào Docker image.

## 🚀 Chạy trên máy cá nhân

### Yêu cầu

- **JDK 21**, Apache NetBeans, Tomcat **10.1.x**.
- **MySQL/MariaDB** (có thể dùng XAMPP), tạo database tên `hdsports`.
- Các thư viện JSP/JSTL, jBCrypt và MySQL Connector/J phù hợp. Với cấu hình Ant của NetBeans, có thể cần cập nhật đường dẫn JAR tại **Project Properties → Libraries**.

### Các bước

1. Clone repository:

   ```bash
   git clone https://github.com/dunghoang-dev/HDSports.git
   ```

2. Chuẩn bị database `hdsports`. Chỉ sử dụng SQL demo đã được kiểm tra và làm sạch dữ liệu riêng tư (nếu có trong repository); không dùng bản sao lưu dữ liệu thật để chia sẻ công khai.
3. Tạo file `web/META-INF/context.xml` từ `context.example.xml` (nếu có), hoặc cấu hình Tomcat JNDI `jdbc/hdsports` tương ứng với database local. **Không commit username/password thật.**
4. Mở project trong NetBeans, chọn Java 21 và Tomcat 10.1; chỉnh Libraries nếu bản Ant dùng JAR cục bộ.
5. Chọn **Clean and Build → Run Project**, sau đó truy cập:

   `http://localhost:8080/HDSports/home`

Tài khoản quản trị và mật khẩu không được công bố mặc định trong README. VNPAY trên máy local cần HTTPS public URL (ví dụ ngrok) để nhận IPN; COD và các chức năng cơ bản không cần cấu hình VNPAY.

## ☁️ Triển khai demo trên Render

Bản cloud được build bằng `pom.xml` và `Dockerfile`, chạy trên Tomcat và kết nối database **`hdsports` trên TiDB Cloud** qua JNDI/TLS. Website demo:

**https://hdsports-web.onrender.com/HDSports/home**

Các cấu hình riêng tư được quản lý tại **Render → Environment**, không ghi trực tiếp vào source:

| Nhóm | Biến môi trường chính |
| :--- | :--- |
| TiDB | `TIDB_USER`, `TIDB_PASSWORD` |
| VNPAY Sandbox | `HDSPORTS_VNPAY_TMN_CODE`, `HDSPORTS_VNPAY_HASH_SECRET`, `HDSPORTS_VNPAY_PUBLIC_BASE_URL` |
| Cloudinary | `HDSPORTS_CLOUDINARY_ENABLED`, `HDSPORTS_CLOUDINARY_CLOUD_NAME`, `HDSPORTS_CLOUDINARY_API_KEY`, `HDSPORTS_CLOUDINARY_API_SECRET` |
| Ứng dụng | `HDSPORTS_PROJECT_DIR`, `PORT` |

VNPAY sử dụng **Return URL và IPN** trên domain Render; IPN cần xác minh chữ ký và trạng thái giao dịch trước khi cập nhật đơn. Cloudinary lưu ảnh upload mới; ảnh tĩnh và ảnh demo được phục vụ từ ứng dụng.

> [!NOTE]
> Render Free có filesystem tạm thời và có thể tạm ngừng dịch vụ khi không có truy cập. Ảnh upload cũ chưa chuyển sang Cloudinary có thể không bền vững; tác vụ kiểm tra giao dịch quá hạn chạy trong Tomcat không được bảo đảm hoạt động liên tục khi dịch vụ ngủ. Bản triển khai nhằm phục vụ học tập và demo, **chưa được xác nhận sẵn sàng cho production**.

## 🔐 Bảo mật và kiểm thử

- Xác thực mật khẩu bằng jBCrypt; phân quyền bằng `AuthFilter`/`AdminFilter`, bảo vệ các thao tác phù hợp bằng `CsrfFilter`.
- Kiểm tra đầu vào upload, giới hạn loại file/dung lượng; khóa Cloudinary và VNPAY chỉ sử dụng phía server.
- Các nghiệp vụ đơn hàng, thanh toán và tồn kho sử dụng kiểm tra trạng thái và transaction để hạn chế cập nhật trùng.
- Đã kiểm thử các luồng chính trên môi trường demo: đăng ký/đăng nhập, Admin CRUD, giỏ hàng, COD, VNPAY Sandbox, chatbot và upload ảnh Cloudinary.
- Các bài kiểm thử Java của chatbot nằm trong `test/test/`. Kết quả demo không thay thế kiểm toán bảo mật hoặc kiểm thử production.

Không commit `.env`, `.env.render.local`, cấu hình chứa mật khẩu, database dump có dữ liệu cá nhân hoặc API Secret. Nên sao lưu TiDB độc lập và kiểm tra khả năng khôi phục trước các thay đổi lớn.

## 🤖 Ollama local (tùy chọn)

Chatbot mặc định không phụ thuộc Ollama. Có thể bật mô hình local:

```bash
ollama pull qwen2.5:1.5b
```

```dotenv
HD_CHAT_OLLAMA_ENABLED=true
HD_CHAT_OLLAMA_MODEL=qwen2.5:1.5b
```

Nếu không kết nối được Ollama, chatbot sử dụng luồng Java/database dự phòng; thông tin giá và tồn kho vẫn lấy từ database.

## 📖 Tài liệu và bản quyền

Repository phục vụ mục đích **học tập, phát triển và trình bày đồ án**. Quyền với mã nguồn tự phát triển được quy định tại [`LICENSE`](LICENSE) nếu file này được cung cấp; không mặc định coi dự án là mã nguồn mở.

Logo, tên thương hiệu, ảnh sản phẩm và tài nguyên bên thứ ba thuộc quyền của chủ sở hữu tương ứng. Cần kiểm tra quyền sử dụng trước khi phân phối hoặc dùng vào mục đích thương mại.

---

*HDSports · Java Web · Render · TiDB Cloud · Cloudinary · VNPAY Sandbox*
