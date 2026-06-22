package vidu2;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class TinhToan2 {

    // Khai báo các hằng số cấu hình tài chính bằng BigDecimal
    private static final BigDecimal COUPON_THRESHOLD = new BigDecimal("500000");
    private static final BigDecimal COUPON_RATE = new BigDecimal("0.10");
    private static final BigDecimal GOLD_MEMBER_RATE = new BigDecimal("0.05");
    private static final BigDecimal VAT_RATE = new BigDecimal("0.10");
    
    private static final BigDecimal FREE_SHIP_THRESHOLD = new BigDecimal("1000000");
    private static final BigDecimal SHIPPING_FEE = new BigDecimal("30000");

    /**
     * Tính tổng tiền thanh toán cho đơn hàng sử dụng BigDecimal để đảm bảo độ chính xác tài chính.
     * Quy trình tính toán:
     * 1. Xác định giá gốc.
     * 2. Áp dụng Coupon giảm giá 10% nếu giá gốc >= 500,000 VNĐ.
     * 3. Áp dụng Chiết khấu thành viên Gold 5% trên số tiền còn lại sau coupon.
     * 4. Cộng thuế VAT 10% tính trên số tiền sau khi đã chiết khấu hoàn toàn.
     * 5. Cộng phí vận chuyển: Miễn phí nếu số tiền sau chiết khấu (bước 3) > 1,000,000 VNĐ, ngược lại phí ship là 30,000 VNĐ.
     *
     * @param giaGoc Giá gốc đơn hàng
     * @return Tổng chi phí thanh toán sau thuế và phí vận chuyển (làm tròn đến hàng đơn vị VNĐ)
     */
    public static BigDecimal tinhTongThanhToan(BigDecimal giaGoc) {
        if (giaGoc == null || giaGoc.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Giá trị gốc của đơn hàng không hợp lệ.");
        }

        // Bước 1 & 2: Áp dụng coupon 10% nếu đơn >= 500k
        BigDecimal couponDiscount = BigDecimal.ZERO;
        if (giaGoc.compareTo(COUPON_THRESHOLD) >= 0) {
            couponDiscount = giaGoc.multiply(COUPON_RATE);
        }
        BigDecimal giaSauCoupon = giaGoc.subtract(couponDiscount);

        // Bước 3: Áp dụng chiết khấu thành viên Gold 5% trên số tiền sau coupon
        BigDecimal goldDiscount = giaSauCoupon.multiply(GOLD_MEMBER_RATE);
        BigDecimal giaSauChietKhau = giaSauCoupon.subtract(goldDiscount);

        // Bước 4: Cộng thuế VAT 10% trên số tiền sau chiết khấu
        BigDecimal thueVAT = giaSauChietKhau.multiply(VAT_RATE);
        BigDecimal giaSauVAT = giaSauChietKhau.add(thueVAT);

        // Bước 5: Tính phí vận chuyển dựa trên số tiền sau chiết khấu (giaSauChietKhau)
        BigDecimal phiShip = SHIPPING_FEE;
        if (giaSauChietKhau.compareTo(FREE_SHIP_THRESHOLD) > 0) {
            phiShip = BigDecimal.ZERO;
        }

        // Tổng tiền thanh toán cuối cùng
        BigDecimal tongThanhToan = giaSauVAT.add(phiShip);

        // Làm tròn số tiền cuối cùng đến hàng đơn vị (vì VNĐ không dùng phần thập phân)
        return tongThanhToan.setScale(0, RoundingMode.HALF_UP);
    }

    public static void main(String[] args) {
        // Chạy thử nghiệm với các trường hợp mẫu
        BigDecimal[] testCases = {
            new BigDecimal("400000"),   // Đơn hàng nhỏ, không được coupon, chịu phí ship
            new BigDecimal("600000"),   // Đơn hàng được coupon, chịu phí ship
            new BigDecimal("1100000"),  // Đơn hàng lớn ban đầu > 1M nhưng sau chiết khấu <= 1M -> vẫn mất ship
            new BigDecimal("1200000")   // Đơn hàng lớn, sau chiết khấu > 1M -> miễn phí ship
        };

        System.out.println("====== HỆ THỐNG TÍNH TOÁN ĐƠN HÀNG (BIGDECIMAL) ======");
        for (BigDecimal giaGoc : testCases) {
            BigDecimal ketQua = tinhTongThanhToan(giaGoc);
            
            // Tính toán chi tiết các bước để in ra màn hình
            BigDecimal couponDiscount = giaGoc.compareTo(COUPON_THRESHOLD) >= 0 
                    ? giaGoc.multiply(COUPON_RATE) : BigDecimal.ZERO;
            BigDecimal giaSauCoupon = giaGoc.subtract(couponDiscount);
            
            BigDecimal goldDiscount = giaSauCoupon.multiply(GOLD_MEMBER_RATE);
            BigDecimal giaSauChietKhau = giaSauCoupon.subtract(goldDiscount);
            
            BigDecimal thueVAT = giaSauChietKhau.multiply(VAT_RATE);
            BigDecimal phiShip = giaSauChietKhau.compareTo(FREE_SHIP_THRESHOLD) > 0 
                    ? BigDecimal.ZERO : SHIPPING_FEE;

            System.out.printf("Giá gốc đơn hàng: %,.0f VND%n", giaGoc);
            System.out.printf("-> Giảm giá Coupon: -%,.0f VND%n", couponDiscount);
            System.out.printf("-> Giá sau Coupon: %,.0f VND%n", giaSauCoupon);
            System.out.printf("-> Chiết khấu Gold (5%%): -%,.0f VND%n", goldDiscount);
            System.out.printf("-> Giá sau chiết khấu: %,.0f VND%n", giaSauChietKhau);
            System.out.printf("-> Thuế VAT (10%%): +%,.0f VND%n", thueVAT);
            System.out.printf("-> Phí vận chuyển: +%,.0f VND%n", phiShip);
            System.out.printf("===> TỔNG THANH TOÁN: %,.0f VND%n", ketQua);
            System.out.println("------------------------------------------------------");
        }
    }
}
