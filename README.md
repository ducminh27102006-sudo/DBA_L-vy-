# DBA Lévy Flight for TSP

Mã nguồn Java cài đặt thuật toán Đàn dơi rời rạc (DBA) và phiên bản kết hợp bước nhảy Lévy (Lévy-DBA) để giải bài toán người du lịch (TSP).

## Nội dung repository

- `Main.java`: mã nguồn chính của DBA và Lévy-DBA.
- `eil51.tsp`, `st70.tsp`, `rat99.tsp`, `kroA100.tsp`, `pr76.tsp`: các bộ dữ liệu TSPLIB dạng tọa độ.

## Yêu cầu

- JDK 17 hoặc mới hơn.
- Terminal hoặc Visual Studio Code có hỗ trợ Java.

## Biên dịch

```bash
javac Main.java
```

## Chạy chương trình

```bash
java Main eil51.tsp 20 50 1000
```

Các tham số lần lượt là:

1. Tên file dữ liệu TSPLIB.
2. Số lần chạy độc lập, mặc định là 20.
3. Kích thước quần thể, mặc định là 50.
4. Số vòng lặp tối đa, mặc định là 1000.

Ví dụ chạy các bộ dữ liệu còn lại:

```bash
java Main st70.tsp 20 50 1000
java Main rat99.tsp 20 50 1000
java Main kroA100.tsp 20 50 1000
java Main pr76.tsp 20 50 1000
```

## Nguyên tắc thuật toán

Chương trình khởi tạo 85% hành trình ngẫu nhiên và 15% hành trình Nearest Neighbor. DBA sử dụng chuỗi đổi chỗ để hướng hành trình về nghiệm tốt nhất. Lévy-DBA bổ sung bước nhảy Lévy theo phương pháp Mantegna:

```text
K = floor(abs(S)) + 1
K = min(K, n - 1)
```

Với `K <= 2`, chương trình dùng Swap hoặc Insertion. Với `K >= 3`, chương trình dùng 2-Opt hoặc Inversion.

## Định dạng dữ liệu

Các file `.tsp` cần có phần `NODE_COORD_SECTION`, trong đó mỗi dòng có dạng:

```text
id x y
```

Khoảng cách được tính theo khoảng cách Euclid và làm tròn theo quy tắc TSPLIB.
