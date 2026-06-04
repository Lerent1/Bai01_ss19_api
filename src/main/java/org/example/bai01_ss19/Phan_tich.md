## Phần 1 - Phân tích Logic

## Phân tích nguyên nhân vấn đề

Trong lớp `TokenService`, thời gian sống của Access Token được cấu hình bằng đoạn mã:

```java
private final long ACCESS_TOKEN_EXPIRATION_MS = TimeUnit.SECONDS.toMillis(30);
```

Phương thức `TimeUnit.SECONDS.toMillis(30)` sẽ chuyển đổi 30 giây thành 30.000 mili giây. Điều này có nghĩa là mỗi Access Token được tạo ra chỉ có hiệu lực trong vòng 30 giây kể từ thời điểm phát hành.

Khi người dùng đăng nhập, phương thức `generateAccessToken()` sẽ tạo thời điểm hết hạn như sau:

```java
Date now = new Date();
Date expiryDate = new Date(now.getTime() + ACCESS_TOKEN_EXPIRATION_MS);
```

Nếu token được tạo lúc 10:00:00 thì thời điểm hết hạn sẽ là 10:00:30. Sau khoảng thời gian này, token không còn hợp lệ.

Trong phương thức `validateToken()`, hệ thống sử dụng:

```java
//Jwts.parser()
//    .setSigningKey(SECRET_KEY)
//    .parseClaimsJws(token);
```

Thư viện JJWT sẽ tự động kiểm tra thời gian hết hạn (`exp`) của token. Khi token đã hết hạn, phương thức trên sẽ phát sinh ngoại lệ và `validateToken()` sẽ trả về `false`.

Kết quả là mọi yêu cầu truy cập tài nguyên được bảo vệ sau 30 giây sẽ bị từ chối, buộc người dùng phải đăng nhập lại để nhận Access Token mới.

## So sánh với yêu cầu nghiệp vụ

Theo yêu cầu nghiệp vụ ban đầu, Access Token phải có thời hạn **15 phút** nhằm đảm bảo cân bằng giữa bảo mật và trải nghiệm người dùng.

Thời gian 15 phút tương đương:

```text
15 phút = 15 × 60 × 1000 = 900.000 mili giây
```

Trong khi đó, hệ thống hiện tại chỉ cấu hình:

```text
30 giây = 30.000 mili giây
```

Như vậy, thời gian sống thực tế của Access Token ngắn hơn rất nhiều so với yêu cầu nghiệp vụ. Đây chính là nguyên nhân khiến người dùng liên tục bị đăng xuất và phải đăng nhập lại sau một khoảng thời gian rất ngắn.