# Danh sách Test Case — Library Mini (SOF309)

## 1. Bảng tổng hợp
| Bộ kiểm thử | Số lượng yêu cầu | Số lượng thực hiện | Ghi chú |
| :--- | :---: | :---: | :--- |
| JUnit 5 (`com.demo.junit`) | ≥ 12 | **14** (39 lần chạy test với `@ParameterizedTest`) | Service & Phân vùng/Giá trị biên (`AuthService`, `BookService`, `BorrowFeeService`) |
| TestNG (`com.demo.testng`) | ≥ 8 (≥ 3 `smoke`) | **10** (4 `smoke`, 10 `regression`) | Servlet + Mockito (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet`) |
| Selenium POM (`com.demo.selenium`) | ≥ 8 | **8** (2 Register, 2 Login, 4 Book CRUD/Search) | E2E UI POM + ExtentReport + Screenshot |
| **Tổng cộng** | **≥ 28** | **32** | Đối chiếu theo `BUSINESS_RULES.md` |

---

## 2. JUnit 5 Test Cases (`AuthService`, `BookService`, `BorrowFeeService`)
| ID | Tên Test Case | Điều kiện / Input | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_JU_01 | Đăng nhập thành công với tài khoản hợp lệ (`BR-AUTH-01`) | `username="  ADMIN  ", password="Admin123"` và `student` / `Student123` | Trả về đối tượng `User` với `role="ADMIN"` / `"USER"`, `active=true` | Trả về đúng `User` tương ứng | Pass |
| TC_JU_02 | Đăng nhập thất bại trả về `null` (`BR-AUTH-01`) | Sai mật khẩu, không tồn tại user, `null` hoặc chuỗi rỗng (`@ParameterizedTest`, 6 bộ CSV + 2 case `null`) | Trả về `null` | Trả về `null` cho tất cả input | Pass |
| TC_JU_03 | Đăng nhập tài khoản bị khóa (`BR-AUTH-01`) | `username="locked", password="Locked123"` (`active=false`) | Ném `IllegalStateException("Tài khoản đã bị khóa")` | Ném đúng `IllegalStateException` | Pass |
| TC_JU_04 | Kiểm tra chính sách mật khẩu (`BR-AUTH-02`) | Hợp lệ biên 6 & 32 ký tự; không hợp lệ: `null`, rỗng, 5 ký tự, 33 ký tự, có khoảng trắng, thiếu số, thiếu chữ (`@ParameterizedTest`) | Hợp lệ trả `true`, không hợp lệ trả `false` | Khớp 100% các trường hợp | Pass |
| TC_JU_05 | Đăng ký thành công & lỗi đầu vào (`BR-AUTH-03`) | Tạo `new_user01`; thử trùng username/email không phân biệt hoa thường, sai regex, `confirmPassword` lệch | Tạo `User` với `role="USER"`, `active=true`; lỗi ném `IllegalArgumentException` | Tạo đúng user và ném ngoại lệ ở các case lỗi | Pass |
| TC_JU_06 | Tạo sách mới và chuẩn hóa mã sách (`BR-BOOK-02`) | `code="  bk-099 "`, `title="  Domain-Driven Design  "`, `price=25000`, `copies=0`, `category="  Architecture "` | Chuẩn hóa `code="BK-099"`, trim các chuỗi và lưu thành công | Tạo và truy vấn lại bằng `findById` thành công | Pass |
| TC_JU_07 | Tạo sách vi phạm ràng buộc/biên (`BR-BOOK-02`) | Mã trùng `bk-001`, mã 2 hoặc 16 ký tự, title 1 hoặc 101 ký tự, `price=0` hoặc `1_000_001`, `copies=-1` hoặc `1001`, category 1 hoặc 51 ký tự; biên tối đa hợp lệ | Các case sai ném `IllegalArgumentException`; biên tối đa lưu thành công | Đúng kỳ vọng trên mọi nhánh `assertAll` | Pass |
| TC_JU_08 | Cập nhật và xóa sách theo ID (`BR-BOOK-02`) | Cập nhật `id=1`; lỗi khi đổi mã trùng `BK-002` hoặc `id=999`; xóa `id=4` (`copies=0`) và xóa lại lần 2 | Cập nhật đúng; `id` không tồn tại ném `IllegalArgumentException`; xóa xong `findById(4)==null` | Thực thi đúng như kỳ vọng | Pass |
| TC_JU_09 | Tìm kiếm sách (`BR-BOOK-03`) | `keyword=null`, `"   "`, `"bk-002"`, `"CLEAN"`, `"software engineering"` | Rỗng/null trả về 5 sách; có từ khóa lọc không phân biệt hoa/thường theo code/title/category | Kết quả tìm kiếm chính xác | Pass |
| TC_JU_10 | Tính phí mượn với input không hợp lệ (`BR-FEE-01`, `BR-FEE-03`) | `dailyRate` (`0`, `-5000`, `1_000_001`, `NaN`), `days` (`0`, `-1`, `366`), `memberCode="GOLD50"` (`@ParameterizedTest`) | Ném `IllegalArgumentException` | Đều ném `IllegalArgumentException` | Pass |
| TC_JU_11 | Tính phí theo các bậc giảm giá thời lượng (`BR-FEE-02`) | `days = 1, 6, 7, 13, 14, 29, 30, 365`, không có `memberCode` (`null`/`"   "`) (`@ParameterizedTest`) | Giảm lần lượt `0%`, `5%`, `10%`, `15%` đúng các mốc biên | Giá trị tính khớp 100% | Pass |
| TC_JU_12 | Áp dụng `STUDENT10` & `VIP20` kèm trần tối đa (`BR-FEE-03`) | `STUDENT10` thường (`190k -> 171k`) & chạm trần `30k` (`360k -> 330k`); `VIP20` thường (`250k -> 200k`) & chạm trần `80k` (`600k -> 520k`) | Giảm đúng 10% (max 30k) và 20% (max 80k), không phân biệt hoa/thường mã | Kết quả chính xác | Pass |
| TC_JU_13 | Biên `STUDENT10` khi `afterDuration < 100_000` dù `subtotal >= 100_000` (`BR-FEE-03`) | `dailyRate=15_000, days=7, memberCode="STUDENT10"` (`subtotal=105_000`, `afterDuration=99_750`) | Không áp dụng `STUDENT10` vì `afterDuration < 100_000` -> `99_750.0` | Trả về `89_775.0` (do code kiểm tra `subtotal` thay vì `afterDuration`) | **Fail (Bug)** |
| TC_JU_14 | Biên `VIP20` khi `afterDuration < 200_000` dù `subtotal >= 200_000` (`BR-FEE-03`) | `dailyRate=20_000, days=10, memberCode="VIP20"` (`subtotal=200_000`, `afterDuration=190_000`) | Không áp dụng `VIP20` vì `afterDuration < 200_000` -> `190_000.0` | Trả về `152_000.0` (do code kiểm tra `subtotal` thay vì `afterDuration`) | **Fail (Bug)** |

---

## 3. TestNG Test Cases (`LoginServlet`, `RegisterServlet`, `LogoutServlet`, `BookServlet`)
| ID | Group | Tên Test Case | Điều kiện / Mock | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| TC_NG_01 | `smoke`, `regression` | `LoginServlet.doGet` khi chưa đăng nhập | `session == null` | Forward về `/WEB-INF/views/login.jsp`, không redirect | Forward đúng `/WEB-INF/views/login.jsp` | Pass |
| TC_NG_02 | `regression` | `LoginServlet.doGet` khi đã đăng nhập | `session` có `currentUser` | Redirect về `/books` | Redirect đúng `/books` | Pass |
| TC_NG_03 | `smoke`, `regression` | `LoginServlet.doPost` thành công và tài khoản bị khóa | Mock `authService.login(...)` trả `User` hoặc ném `IllegalStateException` | Thành công: lưu `currentUser` vào session & redirect `/books`; Khóa: gán `error` & forward `login.jsp` | Thực thi đúng cả 2 nhánh | Pass |
| TC_NG_04 | `regression` | `RegisterServlet.doPost` đăng ký thành công | Mock `authService.register(...)` trả `User` mới | Gán `success` và forward `/WEB-INF/views/login.jsp` | Gán `success` và forward đúng `login.jsp` | Pass |
| TC_NG_05 | `regression` | `RegisterServlet.doPost` lỗi validation | Mock `authService.register(...)` ném `IllegalArgumentException` | Gán `error`, giữ `username`/`email` và forward `/WEB-INF/views/register.jsp` | Gán đủ thuộc tính và forward đúng `register.jsp` | Pass |
| TC_NG_06 | `smoke`, `regression` | `LogoutServlet.doGet` và `doPost` | `session != null` (và `session == null` ở `doPost`) | Gọi `session.invalidate()` (nếu có) và redirect `/login` | Hủy session và redirect `/login` | Pass |
| TC_NG_07 | `smoke`, `regression` | `BookServlet.doGet` khi chưa đăng nhập (`BR-BOOK-01`) | `session == null` | Redirect `/login`, không gọi `bookService` | Redirect `/login`, `verifyNoInteractions(bookService)` đạt | Pass |
| TC_NG_08 | `regression` | `BookServlet.doGet` khi đã đăng nhập có từ khóa | `session` có `currentUser`, `keyword="Clean"` | Gọi `bookService.search("Clean")`, gán `books` & `keyword`, forward `books.jsp` | Gọi đúng `search` và forward `books.jsp` | Pass |
| TC_NG_09 | `regression` | `BookServlet.doPost` khi chưa đăng nhập (`BR-BOOK-01`) | `session == null`, `action="delete", id="1"` | Phải redirect `/login` và không gọi `bookService` | Không redirect `/login`, `BookServlet.doPost` vẫn xử lý action | **Fail (Bug)** |
| TC_NG_10 | `regression` | `BookServlet.doPost` khi đã đăng nhập (Thêm / Sửa / Xóa) | `session` có `currentUser`; gửi `id=""`, `id="1"`, `action="delete"` | Gọi đúng `create` / `update` / `delete`, gán `success`, forward `books.jsp` | Gọi đúng 3 thao tác và forward `books.jsp` | Pass |

---

## 4. Selenium POM Test Cases (`login.jsp`, `register.jsp`, `books.jsp`)
| ID | Tên Test Case | Các bước thực hiện | Expected Result | Actual Result | Trạng thái |
| :--- | :--- | :--- | :--- | :--- | :--- |
| TC_SE_01 | Đăng ký tài khoản mới thành công và đăng nhập lại | Mở `/register` -> nhập `username` động, email, `Pass123`, `Pass123` -> bấm `#btn-register` -> đăng nhập bằng tài khoản vừa tạo | Chuyển sang `login.jsp` hiện `#success-msg`; đăng nhập xong vào `/books` hiện `#welcome-user` | Không khởi tạo được phiên WebDriver trên môi trường máy chạy (`CreateProcess error=4551` chặn `chromedriver.exe`, không tải được `msedgedriver`) | Blocked (Env) |
| TC_SE_02 | Đăng ký thất bại khi xác nhận mật khẩu không khớp | Mở `/register` -> nhập `username` động, email, `Pass123`, `WrongPass1` -> bấm `#btn-register` | Ở lại `/register`, hiển thị `#error-msg` và giữ nguyên giá trị `#username`, `#email` | Chưa thực thi được UI do chính sách Windows Application Control chặn `chromedriver.exe` | Blocked (Env) |
| TC_SE_03 | Đăng nhập thành công và đăng xuất | Mở `/login` -> nhập `admin` / `Admin123` -> bấm `#btn-login` -> bấm `#btn-logout` | Chuyển hướng `/books`, hiện `#welcome-user` chứa `admin`; sau logout quay về `/login` | Chưa thực thi được UI do chính sách Windows Application Control chặn `chromedriver.exe` | Blocked (Env) |
| TC_SE_04 | Đăng nhập thất bại với tài khoản bị khóa | Mở `/login` -> nhập `locked` / `Locked123` -> bấm `#btn-login` | Ở lại `/login`, hiển thị `#error-msg` `"Tài khoản đã bị khóa"` | Chưa thực thi được UI do chính sách Windows Application Control chặn `chromedriver.exe` | Blocked (Env) |
| TC_SE_05 | Chưa đăng nhập vào `/books` bị chặn & tìm kiếm sách | Truy cập `/books` khi chưa login -> đăng nhập `admin` -> nhập `"Clean"` vào `#search-input` -> bấm `#btn-search` | Chuyển về `/login`; sau khi login và tìm `"Clean"`, bảng chỉ hiển thị `BK-001` | Chưa thực thi được UI do chính sách Windows Application Control chặn `chromedriver.exe` | Blocked (Env) |
| TC_SE_06 | Thêm sách mới thành công trên giao diện | Đăng nhập `admin` -> nhập mã động `BK-<6 số>`, tên, giá, số lượng, thể loại -> bấm `#btn-save` | Hiển thị `#success-msg` và dòng `tr[data-book-code]` xuất hiện trong `#book-table` | Chưa thực thi được UI do chính sách Windows Application Control chặn `chromedriver.exe` | Blocked (Env) |
| TC_SE_07 | Cập nhật sách qua nút Sửa (`#btn-edit-{id}`) (`BR-BOOK-04`) | Tạo sách động -> bấm `#btn-edit-{id}` -> đổi `#title` -> bấm `#btn-save` | Hiển thị `#success-msg` và tên mới được cập nhật trên `#book-table` *(Lưu ý: `books.jsp` dùng `name="bookId"` thay vì `name="id"`)* | Chưa thực thi được UI do chính sách Windows Application Control chặn `chromedriver.exe` | Blocked (Env) |
| TC_SE_08 | Xóa sách qua nút Xóa (`#btn-delete-{id}`) (`BR-BOOK-04`) | Tạo sách động -> lấy `id` dòng mới -> bấm `#btn-delete-{id}` | Hiển thị `#success-msg` và dòng `tr[data-book-code]` biến mất khỏi `#book-table` | Chưa thực thi được UI do chính sách Windows Application Control chặn `chromedriver.exe` | Blocked (Env) |
