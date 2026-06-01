# Phan tich: Quan ly nguoi dung thu vien voi Spring Security

## 1. Vai tro cua UserDetailsService va PasswordEncoder

### UserDetailsService
- La mot interface cua Spring Security, chi co 1 phuong thuc: `loadUserByUsername(String username)`
- Khi nguoi dung dang nhap, Spring Security goi phuong thuc nay de tim kiem thong tin nguoi dung tu database
- Tra ve doi tuong `UserDetails` chua: username, password (da ma hoa), danh sach quyen (roles)
- Ta phai tu viet class implement interface nay de lay du lieu tu DB thay vi dung in-memory

### PasswordEncoder
- La interface dung de ma hoa va kiem tra mat khau
- Phuong thuc chinh: `encode(rawPassword)` va `matches(rawPassword, encodedPassword)`
- Spring Security dung no de so sanh mat khau nguoi dung nhap voi mat khau da ma hoa trong DB
- Khong bao gio giai ma nguoi lai - chi so sanh mot chieu

---

## 2. Tai sao khong duoc luu mat khau plain text hoac dung NoOpPasswordEncoder

### Van de voi plain text / NoOpPasswordEncoder
- `NoOpPasswordEncoder` khong ma hoa gi ca, mat khau duoc luu nguyen xi trong DB
- Neu ke tan cong lay duoc du lieu DB (qua SQL Injection, lo hong server,...), toan bo mat khau lo ngay lap tuc
- Nguoi dung thuong dung chung mat khau cho nhieu dich vu -> ke tan cong co the chiem doat ca email, ngan hang,...
- Ngan hang du lieu DB co bi lo, ke tan cong van doc duoc tat ca mat khau khong can them buoc nao

### Vi du thuc te
- Neu DB bi dump (sao chep toan bo), tat ca 10.000 nguoi dung bi lo mat khau ngay
- Voi ma hoa BCrypt, ke tan cong chi co file hash vo dung ma khong crack duoc nhanh

---

## 3. Tai sao dung BCryptPasswordEncoder

### BCrypt la gi
- La thuat toan bam (hash) mot chieu, khong the giai ma nguoi lai
- Moi lan ma hoa sinh ra ket qua khac nhau (do co "salt" ngau nhien) nen 2 nguoi cung mat khau van co hash khac nhau
- Co tham so "strength" (mac dinh la 10) - tang len thi cham hon nhung bao mat hon

### Uu diem
- Chong Rainbow Table Attack: vi co salt nen khong dung bang tra cuu co san duoc
- Chong Brute Force: tinh toan cham chu y, mat nhieu thoi gian de crack tung mat khau
- Chuan cong nghiep, duoc Spring Security khuyen dung chinh thuc

---

## 4. So do luong xac thuc (Phan 2)

```
graph TD
    A[Nguoi dung gui username + password] --> B[Spring Security UsernamePasswordAuthenticationFilter]
    B --> C[AuthenticationManager]
    C --> D[DaoAuthenticationProvider]
    D --> E[CustomUserDetailsService.loadUserByUsername]
    E --> F[UserRepository.findByUsername - truy van DB]
    F --> G{Tim thay nguoi dung?}
    G -- Khong --> H[Nem UsernameNotFoundException]
    G -- Co --> I[Tao doi tuong UserDetails]
    I --> D
    D --> J[BCryptPasswordEncoder.matches password nhap vs password trong DB]
    J --> K{Mat khau dung?}
    K -- Sai --> L[Tra ve loi xac thuc]
    K -- Dung --> M[Tao Authentication thanh cong - luu vao SecurityContext]
    M --> N[Chuyen huong den trang chu / trang dang nhap thanh cong]
```

### Giai thich cac buoc chinh

| Buoc | Thanh phan | Nhiem vu |
|------|-----------|----------|
| 1 | Filter | Bat yeu cau dang nhap, lay username+password tu request |
| 2 | AuthenticationManager | Dieu phoi qua trinh xac thuc |
| 3 | DaoAuthenticationProvider | Xu ly xac thuc bang UserDetailsService + PasswordEncoder |
| 4 | CustomUserDetailsService | Lay thong tin nguoi dung tu DB |
| 5 | BCryptPasswordEncoder | Kiem tra mat khau co khop khong |
| 6 | SecurityContext | Luu ket qua xac thuc thanh cong | 





