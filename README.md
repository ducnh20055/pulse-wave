# PulseWave — Ứng dụng Nghe nhạc Trực tuyến trên Android

[![Platform](https://img.shields.io/badge/Platform-Android-10B981?style=flat-square&logo=android&logoColor=white)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Backend](https://img.shields.io/badge/FastAPI-Python-009688?style=flat-square&logo=fastapi&logoColor=white)](https://fastapi.tiangolo.com)
[![Database](https://img.shields.io/badge/Supabase-PostgreSQL-3ECF8E?style=flat-square&logo=supabase&logoColor=white)](https://supabase.com)

**PulseWave** là ứng dụng nghe nhạc trên Android, xây dựng bằng Jetpack Compose, trình phát âm thanh chất lượng cao với **Media3 ExoPlayer**, đồng bộ lời bài hát theo thời gian thực và hệ thống backend **Python FastAPI**.

---

## Giao diện ứng dụng

<p align="center">
<img width="1080" height="2400" alt="like" src="https://github.com/user-attachments/assets/012183da-675c-4e1a-a7e6-c505b58e75c5" />
<img width="1080" height="2400" alt="video" src="https://github.com/user-attachments/assets/534651de-13b5-402b-83c5-dd7e37cd440e" />
<img width="1080" height="2400" alt="search" src="https://github.com/user-attachments/assets/98c626cb-e248-4ec3-af50-94f28e165648" />
<img width="1080" height="2400" alt="home" src="https://github.com/user-attachments/assets/1719203b-eade-434c-9ce7-590a02c4a9d7" />
<img width="1080" height="2400" alt="lyric" src="https://github.com/user-attachments/assets/0102d01c-e9fe-498f-8454-71c7c65d916f" />
</p>

---

## Tính năng nổi bật

- **Phát nhạc chất lượng cao:** Tích hợp **Media3 ExoPlayer** với cấu hình bộ đệm tối ưu và xuất âm thanh float output, đảm bảo âm thanh trong, mượt và không bị rè.
- **Lời bài hát đồng bộ thời gian thực (Synced Lyrics):** Tự động nạp lời định dạng LRC từ LRCLIB, hỗ trợ đối chiếu chênh lệch thời lượng bài hát và tinh chỉnh độ trễ trực tiếp.
- **Tìm kiếm & Khám phá:** Gợi ý danh mục nhạc theo chủ đề, tìm kiếm nhanh bài hát/nghệ sĩ và lưu lịch sử tìm kiếm cục bộ.
- **Thư viện & Hàng đợi thông minh:** Quản lý danh sách yêu thích, phát liên tục theo hàng đợi và tự động chuyển bài mượt mà.
- **Phát nhạc dưới nền (Background Playback):** Hỗ trợ `MediaSessionService`, điều khiển trực tiếp từ màn hình khóa và thanh thông báo hệ thống.
- **Xác thực & Đồng bộ đám mây:** Đăng nhập nhanh và bảo mật thông qua **Google Credential Manager** kết hợp **Supabase**.

---

## Công nghệ sử dụng

- **Android Client:** Kotlin 2.1, Jetpack Compose, Material 3 (Dark Glassmorphism), MVVM, Kotlin Coroutines, StateFlow, Media3 ExoPlayer, Coil, Google Credential Manager, Supabase Auth.
- **Backend & Dịch vụ:** Python, FastAPI, Uvicorn, Supabase (PostgreSQL), `yt-dlp`, LRCLIB API.

---

## Hướng dẫn cài đặt & Chạy dự án

- **Clone repository & Khởi chạy Backend (FastAPI):** Clone dự án (`git clone https://github.com/ducnh20055/pulse-wave.git`), vào thư mục `backend`, tạo và kích hoạt môi trường ảo (`python -m venv .venv` rồi chạy `.\.venv\Scripts\Activate.ps1`), cài thư viện (`pip install -r requirements.txt`) và chạy server (`uvicorn app.main:app --reload --host 0.0.0.0 --port 8000`). Nếu chạy trên điện thoại thật qua cáp USB, chạy thêm `adb reverse tcp:8000 tcp:8000`.
- **Chạy ứng dụng Android:** Mở dự án bằng **Android Studio** (Ladybug trở lên), cấu hình các khóa kết nối (Supabase URL, Anon Key, Backend Base URL) trong `local.properties` hoặc file cấu hình tương ứng, đồng bộ Gradle và nhấn **Run**.
