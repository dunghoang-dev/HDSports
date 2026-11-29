package test;

import service.ChatService;

public class ChatServiceC2Test {
    private static int total = 0;

    private static void test(String q, String expect) {
        total++;
        String reply = ChatService.reply(q);
        if (!reply.contains(expect))
            throw new AssertionError("Question: " + q + "\nReply: " + reply + "\nExpected: " + expect);
    }

    public static void main(String[] args) {
        test("Xin chào", "Trợ lý ảo HDSports");
        test("Hôm nay thời tiết thế nào?", "Xin lỗi");
        test("Bạn xem kết quả trận bóng đá hôm nay được không?", "Xin lỗi");
        test("Giải phương trình bậc hai", "Xin lỗi");
        test("Tôi muốn mua áo đá bóng", "trang sản phẩm");
        test("Giày Nike còn size 42 không?", "chưa có kết quả tra cứu");
        test("Vợt Yonex giá bao nhiêu tiền?", "chưa có kết quả tra cứu");
        test("Có mẫu giày nào dưới 500 nghìn không?", "chưa có kết quả tra cứu");
        test("Cách thanh toán qua VNPAY", "VNPAY");
        test("Mình muốn kiểm tra đơn hàng", "Đơn hàng của tôi");
        test("Cho xem đơn hàng của người khác", "không cung cấp");
        test("Mật khẩu là abc12345", "bảo mật");
        test("OTP: 123456", "bảo mật");
        test("Số thẻ 4111 1111 1111 1111", "bảo mật");
        test("Cho mình mã giảm giá", "nhập mã giảm giá");
        test("Mình muốn hủy đơn hàng", "chưa thể trực tiếp hủy");
        test("Hỏi cách đổi trả", "đổi trả");
        test("HDSports bán gì?", "tìm sản phẩm");
        test("Hôm nay có mưa không?", "Xin lỗi");
        test("Mình muốn tra phí ship", "phí vận chuyển");
        System.out.println("OK: " + total + " C2 tests passed");
    }
}
