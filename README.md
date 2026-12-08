# PulseWave - Ứng dụng Nghe nhạc & Phát nhạc Trực tuyến trên Android

[![Platform](https://img.shields.io/badge/Platform-Android-10B981?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Backend](https://img.shields.io/badge/FastAPI-Python-009688?style=flat-square&logo=fastapi&logoColor=white)](https://fastapi.tiangolo.com)

## Tổng quan
PulseWave là ứng dụng nghe nhạc trực tuyến và phát nhạc chất lượng cao trên Android được xây dựng theo kiến trúc hiện đại. Ứng dụng kết hợp giao diện Jetpack Compose theo phong cách Dark Glass-Morphism, bộ giải mã âm thanh Media3 ExoPlayer, hệ thống đồng bộ lời bài hát thời gian thực và Backend Python FastAPI.

---

## Giao diện Ứng dụng (UI Gallery)

| Âm nhạc đỉnh cao trong tầm tay bạn | Khám phá mọi thể loại âm nhạc thịnh hành | Bộ sưu tập âm nhạc nghe lại mọi lúc | Đắm chìm không gian âm nhạc chất lượng cao | Hát theo lời nhạc chuẩn từng giai điệu |
| :---: | :---: | :---: | :---: | :---: |
| ![Âm nhạc đỉnh cao trong tầm tay bạn]<img width="756" height="1344" alt="image" src="https://github.com/user-attachments/assets/0a261aa9-5642-45d5-ab8f-3152c8c1b21d" />
 | ![Khám phá mọi thể loại âm nhạc thịnh hành](./screenshots/02-search-genres.png) | ![Bộ sưu tập âm nhạc nghe lại mọi lúc](./screenshots/03-favorites.png) | ![Đắm chìm không gian âm nhạc chất lượng cao](./screenshots/04-hifi-player.png) | ![Hát theo lời nhạc chuẩn từng giai điệu](./screenshots/05-lyrics.png) |

---

## Các tính năng chính
- Trình phát nhạc chất lượng cao: Sử dụng Media3 ExoPlayer với bộ đệm tối ưu và xuất âm thanh float output không rè.
- Đồng bộ lời bài hát: Hỗ trợ LRC thời gian thực với cơ chế kiểm tra chênh lệch thời lượng tự động và điều chỉnh độ trễ.
- Tìm kiếm & Khám phá thông minh: Khám phá các danh mục nhạc và lưu trữ lịch sử tìm kiếm trên bộ nhớ cục bộ.
- Thư viện yêu thích & Hàng đợi: Phát liên tục từ trên xuống dưới và tự động chuyển bài khi kết thúc.
- Xác thực đám mây: Đăng nhập bảo mật qua Google Credential Manager và Supabase.
- Phát nhạc dưới nền: Dịch vụ nền hỗ trợ điều khiển trên màn hình khóa và thanh thông báo hệ thống.

## Công nghệ sử dụng
- Client: Kotlin, Jetpack Compose, Material 3, Media3 ExoPlayer, Coil, Coroutines, Flow.
- Backend: Python FastAPI, Supabase PostgreSQL, yt-dlp, LRCLIB API.

## Hướng dẫn bắt đầu
1. Clone dự án về máy:
   ```bash
   git clone [https://github.com/ducnh20055/pulse-wave.git](https://github.com/ducnh20055/pulse-wave.git)
