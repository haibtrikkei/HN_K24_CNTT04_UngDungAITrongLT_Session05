package vidu1;

public class TinhToan1 {

    /**
     * Tính tổng tiền thanh toán cho đơn hàng theo các quy tắc:
     * 1. Giảm giá coupon 10% (cho đơn hàng có giá trị gốc trên 500,000đ).
     * 2. Chiết khấu thành viên Gold 5% (áp dụng trên giá trị gốc).
     * 3. Thuế VAT 10% (áp dụng trên giá trị sau khi đã giảm giá/chiết khấu).
     * 4. Phí ship 30,000đ (miễn phí ship cho đơn hàng có giá trị gốc trên 1,000,000đ).
     *
     * @param giaGoc Giá trị gốc của đơn hàng (đơn vị: VNĐ)
     * @return Tổng tiền thanh toán cuối cùng (đơn vị: VNĐ)
     */
    public static double tinhTongThanhToan(double giaGoc) {
        if (giaGoc < 0) {
            throw new IllegalArgumentException("Giá trị đơn hàng không được âm.");
        }

        // 1. Tính giảm giá coupon 10% nếu đơn hàng > 500k
        double couponDiscount = 0;
        if (giaGoc > 500000) {
            couponDiscount = giaGoc * 0.10;
        }

        // 2. Chiết khấu thành viên Gold 5%
        double goldDiscount = giaGoc * 0.05;

        // Tổng số tiền giảm giá
        double totalDiscount = couponDiscount + goldDiscount;

        // Giá trị đơn hàng sau khi giảm giá
        double giaSauGiam = giaGoc - totalDiscount;
        if (giaSauGiam < 0) {
            giaSauGiam = 0;
        }

        // 3. Tính thuế VAT 10% trên giá trị sau giảm giá
        double vat = giaSauGiam * 0.10;

        // 4. Tính phí ship (miễn phí ship cho đơn hàng trên 1 triệu)
        double phiShip = 30000;
        if (giaGoc > 1000000) {
            phiShip = 0;
        }

        // Tổng tiền thanh toán cuối cùng
        double tongThanhToan = giaSauGiam + vat + phiShip;

        return tongThanhToan;
    }

    public static void main(String[] args) {
        // Test các trường hợp
        double[] testCases = {400000, 600000, 1200000};
        
        System.out.println("--- KIỂM TRA TÍNH TOÁN ĐƠN HÀNG ---");
        for (double giaGoc : testCases) {
            double ketQua = tinhTongThanhToan(giaGoc);
            System.out.printf("Giá gốc đơn hàng: %,.0f VNĐ%n", giaGoc);
            System.out.printf("-> Giảm giá coupon (10%% > 500k): %,.0f VNĐ%n", (giaGoc > 500000 ? giaGoc * 0.10 : 0));
            System.out.printf("-> Chiết khấu Gold (5%%): %,.0f VNĐ%n", giaGoc * 0.05);
            System.out.printf("-> Giá sau giảm: %,.0f VNĐ%n", Math.max(0, giaGoc - (giaGoc > 500000 ? giaGoc * 0.10 : 0) - giaGoc * 0.05));
            System.out.printf("-> Thuế VAT (10%%): %,.0f VNĐ%n", Math.max(0, giaGoc - (giaGoc > 500000 ? giaGoc * 0.10 : 0) - giaGoc * 0.05) * 0.10);
            System.out.printf("-> Phí vận chuyển (30k, free > 1M): %,.0f VNĐ%n", (giaGoc > 1000000 ? 0.0 : 30000.0));
            System.out.printf("=> TỔNG TIỀN THANH TOÁN: %,.0f VNĐ%n", ketQua);
            System.out.println("------------------------------------");
        }
    }
}
