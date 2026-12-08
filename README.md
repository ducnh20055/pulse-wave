# 🌊 PulseWave — Ứng dụng Nghe nhạc & Streaming Chất lượng cao trên Android

<p align="center">
  <img src="https://img.shields.io/badge/Platform-Android-3DDC84?style=for-the-badge&logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" />
  <img src="https://img.shields.io/badge/Jetpack%20Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" />
  <img src="https://img.shields.io/badge/Media3%20ExoPlayer-22C55E?style=for-the-badge&logo=android&logoColor=white" />
  <img src="https://img.shields.io/badge/FastAPI-009688?style=for-the-badge&logo=fastapi&logoColor=white" />
</p>

---

## 🌟 Giới thiệu

**PulseWave** là ứng dụng nghe nhạc trực tuyến và phát nhạc chất lượng cao (High-Fidelity) trên nền tảng Android, được xây dựng theo các tiêu chuẩn kiến trúc hiện đại nhất. Ứng dụng kết hợp hoàn hảo giữa giao diện **Jetpack Compose Dark Glass-Morphism** sang trọng, bộ giải mã âm thanh **Media3 ExoPlayer** cực nét không rè, hệ thống đồng bộ **Lời bài hát thời gian thực (Synced Lyrics)** thông minh cùng Backend Python FastAPI tốc độ cao (`yt-dlp` tách stream audio và LRCLIB).

---

## 🚀 Các Tính năng Nổi bật

### 🎧 1. Trình phát nhạc Chất lượng cao (Media3 ExoPlayer)
- Tối ưu hóa bộ đệm (`DefaultLoadControl`) và kích hoạt xuất âm thanh nổi 320kbps float output, loại bỏ hoàn toàn hiện tượng rè rè, giật tiếng.
- Tùy chỉnh tốc độ phát nhạc mượt mà từ **0.5x đến 3.0x** (mặc định chuẩn `1x`).

### 📝 2. Đồng bộ Lời bài hát thông minh (Synced Lyrics)
- Hiển thị lời karaoke chạy chữ theo thời gian thực (LRC) từ LRCLIB.
- **Tự động chặn lệch phiên bản**: So khớp thời lượng bài hát giữa stream ExoPlayer và file LRC (sai số $\le 3$s) để tránh hiện tượng lời chạy trước nhạc (như lỗi intro MV).
- Tùy chỉnh độ trễ (Lyric Offset) linh hoạt với mặc định chuẩn `+300ms`.

### 🔍 3. Tìm kiếm & Khám phá Thể loại thông minh
- Khám phá các bảng xếp hạng phân theo khu vực (V-Pop, US-UK, K-Pop) và thẻ thể loại rực rỡ.
- **Lịch sử tìm kiếm lưu trữ trên Local Storage**: Ghi nhớ lịch sử tìm kiếm gần đây với thao tác xóa từng mục hoặc xóa tất cả mượt mà.

### ❤️ 4. Thư viện yêu thích & Hàng đợi phát (Queue Management)
- Thả tim bài hát yêu thích: **Bài mới like tự động nhảy lên đầu danh sách**.
- Phát liên tục tự động chuyển bài (Play All / Shuffle) từ trên xuống dưới một cách liền mạch.

### 🔐 5. Đăng nhập đám mây & Quản lý tài khoản
- Đăng nhập bảo mật qua **Google Credential Manager API** và Supabase.
- Đổi tên hiển thị trực tiếp ngay tại màn hình Profile với icon cây bút nhanh chóng.
- Cài đặt ứng dụng theo thời gian thực: Chất lượng âm thanh, Quản lý Cache, và **Đổi chủ đề Theme trực tiếp** (Deep Dark, Neon Cyberpunk, Midnight Obsidian) áp dụng ngay lập tức toàn app.

### 🔔 6. Phát nhạc dưới nền & Thanh thông báo hệ thống (Media Notification)
- Hỗ trợ chạy nhạc ngầm khi tắt màn hình hoặc thu nhỏ ứng dụng (`WAKE_LOCK`, `FOREGROUND_SERVICE_MEDIA`).
- Tích hợp **Media Notification** đầy đủ nút điều khiển (Play/Pause, Next, Previous) ngay trên thanh trạng thái và màn hình khóa (Lock Screen).

---

## 🛠️ Công nghệ Sử dụng

- **Client (Android)**: Kotlin, Jetpack Compose, Material 3, Media3 ExoPlayer, Coil, Credential Manager, Coroutines & Flow.
- **Backend**: Python FastAPI, Supabase PostgreSQL, `yt-dlp` (YouTube Audio Stream Extraction), LRCLIB API.

---

## 📦 Hướng dẫn Cài đặt & Chạy dự án

1. Clone repository về máy:
   ```bash
   git clone https://github.com/ducnh20055/pulse-wave.git
   ```
2. Mở dự án bằng **Android Studio**.
3. Tiến hành Gradle Sync và chạy ứng dụng trên Emulator hoặc thiết bị thật.
4. Khởi chạy Backend Python FastAPI (`backend/app/main.py`) để đồng bộ streaming nhạc và lời bài hát trực tuyến.

---

## 📄 Giấy phép

Phát hành dưới giấy phép MIT. Xem file `LICENSE` để biết thêm chi tiết.
