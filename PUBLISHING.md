# Hướng dẫn upload & cập nhật API công khai (JitPack)

API này công khai cho lập trình viên khác qua **JitPack** — miễn phí, không cần token/tài khoản trả phí.
Ý tưởng: đẩy repo lên GitHub → tạo 1 **release/tag** → JitPack tự build từ tag đó → mọi người thêm
`com.github.<user>:AuroraLib-API:<tag>` vào dự án của họ.

---

## A. Lần đầu upload

1. **Tạo repo GitHub** tên `AuroraLib-API` (Public).

2. **Đẩy thư mục này lên** (mở terminal trong thư mục `AuroraLib-API`):
   ```bash
   git init
   git add .
   git commit -m "AuroraEconomy v1.0"
   git branch -M main
   git remote add origin https://github.com/auroravnliems/AuroraLib-API.git
   git push -u origin main
   ```

3. **Tạo release/tag `v1.0`**:
   ```bash
   git tag v1.0
   git push origin v1.0
   ```

4. **Kích hoạt build trên JitPack**:
   - Vào https://jitpack.io → dán `https://github.com/auroravnliems/AuroraLib-API` → *Look up*.
   - Bấm **Get it** ở dòng `v1.0`. Chờ log chuyển xanh (`BUILD SUCCESS`). Lần đầu mất ~1–2 phút.
   - Nếu đỏ: mở log xem lỗi (thường là JDK — file `jitpack.yml` đã ghim `openjdk21`).

5. **Xong.** Người khác dùng:
   ```kotlin
   repositories { maven("https://jitpack.io") }
   dependencies { compileOnly("com.github.auroravnliems:AuroraLib-API:v1.0") }
   ```

---

## B. Cập nhật API cho mọi người (ra bản mới)

Khi bạn thêm/sửa method trong `AuroraEconomy` (hoặc event mới):

1. **Đồng bộ nguồn** — quan trọng: code ở đây **phải giống hệt** module `api` trong repo plugin
   (`AuroraLib/api/src/main/kotlin/net/auroracraft/lib/api/`, cùng package `net.auroracraft.lib.api`).
   Sửa ở plugin thì copy y hệt sang repo này (hoặc ngược lại). Nếu lệch chữ ký, code build được nhưng
   chạy sẽ `NoSuchMethodError`.

2. Tăng `version` trong `build.gradle.kts` và hằng `API_VERSION` trong `AuroraEconomy` (vd `1.1`).

3. Commit + đẩy + tạo tag mới:
   ```bash
   git add .
   git commit -m "AuroraEconomy v1.1: thêm method ..."
   git push
   git tag v1.1 && git push origin v1.1
   ```

4. Build lại **plugin AuroraLib** (để jar plugin chứa đúng class mới) và đăng release plugin mới.

5. Người dùng chỉ cần đổi version: `...:AuroraLib-API:v1.1`.

> Mẹo: giữ tương thích ngược — **chỉ thêm** method mới (Kotlin: cho default implementation),
> tránh xoá/đổi chữ ký method cũ. Muốn thử nhanh không cần tag: dùng version `main-SNAPSHOT`.

---

## C. Đồng bộ tự động (ghi chú)

Nguồn chuẩn của API là module `:api` trong repo plugin `AuroraLib`. Repo này là bản mirror để JitPack
có coordinate đẹp (`com.github.auroravnliems:AuroraLib-API`). Quy trình copy tay ở bước B.1 là đủ;
nếu sau này muốn 1 nguồn duy nhất, có thể để JitPack build thẳng module con của repo plugin
(coordinate sẽ dài hơn: `com.github.auroravnliems.AuroraLib:api:<tag>`).
