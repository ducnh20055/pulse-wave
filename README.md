# PulseWave - Ứng dụng Nghe nhạc & Phát nhạc Trực tuyến trên Android

[![Platform](https://img.shields.io/badge/Platform-Android-10B981?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Backend](https://img.shields.io/badge/FastAPI-Python-009688?style=flat-square&logo=fastapi&logoColor=white)](https://fastapi.tiangolo.com)

## Tổng quan
PulseWave là ứng dụng nghe nhạc trực tuyến và phát nhạc chất lượng cao trên Android được xây dựng theo kiến trúc hiện đại. Ứng dụng kết hợp giao diện Jetpack Compose theo phong cách Dark Glass-Morphism, bộ giải mã âm thanh Media3 ExoPlayer, hệ thống đồng bộ lời bài hát thời gian thực và Backend Python FastAPI.

---

## Giao diện Ứng dụng (UI Gallery)

<div style="display: flex; flex-direction: row; overflow-x: auto; gap: 16px; padding-bottom: 16px; scroll-snap-type: x mandatory; -webkit-overflow-scrolling: touch;">
  <div style="flex: 0 0 auto; scroll-snap-align: start; text-align: center;">
    <p><b>Âm nhạc đỉnh cao trong tầm tay bạn</b></p>
    <img src="./screenshots/01-home.png" width="240" style="border-radius: 16px;" alt="Âm nhạc đỉnh cao trong tầm tay bạn" />
  </div>
  <div style="flex: 0 0 auto; scroll-snap-align: start; text-align: center;">
    <p><b>Khám phá mọi thể loại âm nhạc thịnh hành</b></p>
    <img src="./screenshots/02-search-genres.png" width="240" style="border-radius: 16px;" alt="Khám phá mọi thể loại âm nhạc thịnh hành" />
  </div>
  <div style="flex: 0 0 auto; scroll-snap-align: start; text-align: center;">
    <p><b>Bộ sưu tập âm nhạc nghe lại mọi lúc</b></p>
    <img src="./screenshots/03-favorites.png" width="240" style="border-radius: 16px;" alt="Bộ sưu tập âm nhạc nghe lại mọi lúc" />
  </div>
  <div style="flex: 0 0 auto; scroll-snap-align: start; text-align: center;">
    <p><b>Đắm chìm không gian âm nhạc chất lượng cao</b></p>
    <img src="./screenshots/04-hifi-player.png" width="240" style="border-radius: 16px;" alt="Đắm chìm không gian âm nhạc chất lượng cao" />
  </div>
  <div style="flex: 0 0 auto; scroll-snap-align: start; text-align: center;">
    <p><b>Hát theo lời nhạc chuẩn từng giai điệu</b></p>
    <img src="./screenshots/05-lyrics.png" width="240" style="border-radius: 16px;" alt="Hát theo lời nhạc chuẩn từng giai điệu" />
  </div>
</div>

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
