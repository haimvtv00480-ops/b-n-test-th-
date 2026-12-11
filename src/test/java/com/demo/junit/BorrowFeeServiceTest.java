package com.demo.junit;

import com.demo.service.BorrowFeeService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

@DisplayName("BorrowFeeService Unit Tests")
class BorrowFeeServiceTest {

    private BorrowFeeService borrowFeeService;

    @BeforeEach
    void setUp() {
        borrowFeeService = new BorrowFeeService();
    }

    @ParameterizedTest(name = "TC_JU_10: Input không hợp lệ dailyRate={0}, days={1}, memberCode={2}")
    @CsvSource({
            "0, 5, ''",
            "-5000, 5, ''",
            "1000001, 5, ''",
            "10000, 0, ''",
            "10000, -1, ''",
            "10000, 366, ''",
            "10000, 5, 'GOLD50'"
    })
    @DisplayName("TC_JU_10: Từ chối đơn giá, số ngày hoặc mã thành viên không hợp lệ")
    void testInvalidInputsThrowIllegalArgument(double dailyRate, int days, String memberCode) {
        assertThrows(IllegalArgumentException.class,
                () -> borrowFeeService.calculateFee(dailyRate, days, memberCode));
        assertThrows(IllegalArgumentException.class,
                () -> borrowFeeService.calculateFee(Double.NaN, 5, null));
    }

    @ParameterizedTest(name = "TC_JU_11: Thời lượng days={0}, dailyRate={1} -> expected={2}")
    @CsvSource({
            "1, 10000, 10000",     // 0% giảm (biên dưới)
            "6, 10000, 60000",     // 0% giảm (biên trên 1-6)
            "7, 10000, 66500",     // 5% giảm (biên dưới 7-13)
            "13, 10000, 123500",   // 5% giảm (biên trên 7-13)
            "14, 10000, 126000",   // 10% giảm (biên dưới 14-29)
            "29, 10000, 261000",   // 10% giảm (biên trên 14-29)
            "30, 10000, 255000",   // 15% giảm (biên dưới >= 30)
            "365, 1000, 310250"    // 15% giảm (biên trên 365)
    })
    @DisplayName("TC_JU_11: Tính phí theo các bậc giảm giá thời lượng mượn (không dùng mã)")
    void testDurationDiscountTiers(int days, double dailyRate, double expected) {
        assertEquals(expected, borrowFeeService.calculateFee(dailyRate, days, null));
        assertEquals(expected, borrowFeeService.calculateFee(dailyRate, days, "   "));
    }

    @Test
    @DisplayName("TC_JU_12: Áp dụng mã STUDENT10 và VIP20 hợp lệ kèm giới hạn giảm tối đa")
    void testMemberCodesAndMaxCap() {
        // STUDENT10: 20_000 * 10 * 0.95 = 190_000 (>= 100_000), giảm 10% = 19_000 -> 171_000
        assertEquals(171_000.0, borrowFeeService.calculateFee(20_000, 10, " student10 "));

        // STUDENT10 chạm trần 30_000: 20_000 * 20 * 0.90 = 360_000 -> giảm tối đa 30_000 -> 330_000
        assertEquals(330_000.0, borrowFeeService.calculateFee(20_000, 20, "STUDENT10"));

        // VIP20: 50_000 * 5 = 250_000 (>= 200_000), giảm 20% = 50_000 -> 200_000
        assertEquals(200_000.0, borrowFeeService.calculateFee(50_000, 5, "vip20"));

        // VIP20 chạm trần 80_000: 100_000 * 6 = 600_000 -> giảm tối đa 80_000 -> 520_000
        assertEquals(520_000.0, borrowFeeService.calculateFee(100_000, 6, "VIP20"));
    }

    @Test
    @DisplayName("TC_JU_13: STUDENT10 không áp dụng khi afterDuration < 100_000 dù subtotal >= 100_000 (BR-FEE-03)")
    void testStudent10ChecksAfterDurationNotSubtotal() {
        // subtotal = 15_000 * 7 = 105_000; sau giảm 5% theo ngày -> afterDuration = 99_750 (< 100_000)
        // Theo BR-FEE-03: không đạt ngưỡng 100_000 nên memberDiscount = 0 -> kết quả 99_750
        double actual = borrowFeeService.calculateFee(15_000, 7, "STUDENT10");
        assertEquals(99_750.0, actual);
    }

    @Test
    @DisplayName("TC_JU_14: VIP20 không áp dụng khi afterDuration < 200_000 dù subtotal >= 200_000 (BR-FEE-03)")
    void testVip20ChecksAfterDurationNotSubtotal() {
        // subtotal = 20_000 * 10 = 200_000; sau giảm 5% theo ngày -> afterDuration = 190_000 (< 200_000)
        // Theo BR-FEE-03: không đạt ngưỡng 200_000 nên memberDiscount = 0 -> kết quả 190_000
        double actual = borrowFeeService.calculateFee(20_000, 10, "VIP20");
        assertEquals(190_000.0, actual);
    }
}
