# PulseWave - Ứng dụng Nghe nhạc & Phát nhạc Trực tuyến trên Android

[![Platform](https://img.shields.io/badge/Platform-Android-10B981?style=flat-square)](https://developer.android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.1.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-Material3-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/compose)
[![Backend](https://img.shields.io/badge/FastAPI-Python-009688?style=flat-square&logo=fastapi&logoColor=white)](https://fastapi.tiangolo.com)

## Tổng quan
PulseWave là ứng dụng nghe nhạc trực tuyến và phát nhạc chất lượng cao trên Android được xây dựng theo kiến trúc hiện đại. Ứng dụng kết hợp giao diện Jetpack Compose theo phong cách Dark Glass-Morphism, bộ giải mã âm thanh Media3 ExoPlayer, hệ thống đồng bộ lời bài hát thời gian thực và Backend Python FastAPI.

---

## Giao diện Ứng dụng (UI Gallery)

<div style="display: flex; overflow-x: auto; gap: 16px; padding-bottom: 16px; white-space: nowrap;">
  <div style="display: inline-block; text-align: center;">
    <p><b>Màn hình Home</b></p>
    <img src="https://images.unsplash.com/photo-1614680376593-902f749f7ffc?w=300&auto=format&fit=crop&q=60" width="240" style="border-radius: 16px;" alt="Home" />
  </div>
  <div style="display: inline-block; text-align: center;">
    <p><b>Tìm kiếm & Thể loại</b></p>
    <img src="https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=300&auto=format&fit=crop&q=60" width="240" style="border-radius: 16px;" alt="Search" />
  </div>
  <div style="display: inline-block; text-align: center;">
    <p><b>Thư viện yêu thích</b></p>
    <img src="https://images.unsplash.com/photo-1514525253161-7a46d19cd819?w=300&auto=format&fit=crop&q=60" width="240" style="border-radius: 16px;" alt="Library" />
  </div>
  <div style="display: inline-block; text-align: center;">
    <p><b>Trình phát nhạc Hi-Fi</b></p>
    <img src="https://images.unsplash.com/photo-1470225620780-dba8ba36b745?w=300&auto=format&fit=crop&q=60" width="240" style="border-radius: 16px;" alt="Player" />
  </div>
  <div style="display: inline-block; text-align: center;">
    <p><b>Lời bài hát thời gian thực</b></p>
    <img src="https://images.unsplash.com/photo-1511671782779-c97d3d27a1d4?w=300&auto=format&fit=crop&q=60" width="240" style="border-radius: 16px;" alt="Lyrics" />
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
   git clone https://github.com/ducnh20055/pulse-wave.git
   ```
2. Mở dự án trong Android Studio.
3. Đồng bộ Gradle và chạy ứng dụng.
4. Khởi chạy máy chủ backend trong thư mục `backend/`.

## Giấy phép
Phát hành dưới giấy phép MIT.
