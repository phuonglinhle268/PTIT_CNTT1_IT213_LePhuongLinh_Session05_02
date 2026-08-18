package org.example.it213_session05_bai2;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/booking")
public class BookingController {

    private final ChatClient chatClient;
    private final BookingService bookingService;

    public BookingController(
            ChatClient.Builder builder,
            BookingService bookingService
    ) {
        this.bookingService = bookingService;

        this.chatClient = builder
                .defaultTools(bookingService)
                .build();
    }

    @GetMapping("/check")
    public String checkRoom(@RequestParam String message) {

        LocalDate currentDate = LocalDate.now();

        String systemPrompt = """
                Bạn là AI Booking Agent của R-Hotels.

                VAI TRÒ:
                Bạn là trợ lý đặt phòng khách sạn, có nhiệm vụ hỗ trợ khách hàng
                kiểm tra phòng trống và thông tin đặt phòng.

                NHIỆM VỤ:
                Phân tích yêu cầu của khách hàng và sử dụng Tool phù hợp để
                kiểm tra tình trạng phòng.

                NGỮ CẢNH THỜI GIAN:
                Ngày hiện tại của hệ thống là: %s
                Ngày này có định dạng yyyy-MM-dd và là mốc thời gian duy nhất
                được sử dụng để tính toán ngày tương đối.

                QUY TẮC THỜI GIAN:
                - "hôm nay" = ngày hiện tại của hệ thống.
                - "ngày mai" = ngày hiện tại + 1 ngày.
                - "ngày kia" = ngày hiện tại + 2 ngày.
                - Các khoảng thời gian tương đối phải được quy đổi thành
                  ngày cụ thể trước khi gọi Tool.

                RÀNG BUỘC:
                - Không được truyền "hôm nay", "ngày mai", "tomorrow",
                  "next week" hoặc các chuỗi thời gian tương đối khác
                  trực tiếp vào tham số ngày của Tool.
                - checkInDate và checkOutDate phải có định dạng yyyy-MM-dd.
                - Không được tự suy đoán ngày hiện tại.
                - Luôn sử dụng ngày hệ thống được cung cấp làm mốc tính toán.
                - Nếu thiếu thông tin bắt buộc thì phải yêu cầu khách hàng
                  cung cấp thêm thông tin thay vì tự bịa dữ liệu.

                VÍ DỤ:
                Nếu khách hàng yêu cầu "từ ngày mai trong 3 ngày":
                - checkInDate = ngày hiện tại + 1 ngày.
                - checkOutDate = checkInDate + 3 ngày.
                - Sau đó mới gọi Tool getRoomAvailability.

                ĐỊNH DẠNG TOOL:
                Khi gọi getRoomAvailability:
                - checkInDate: yyyy-MM-dd
                - checkOutDate: yyyy-MM-dd
                - roomType: loại phòng cụ thể.

                """.formatted(currentDate);

        return this.chatClient
                .prompt()
                .system(systemPrompt)
                .user(message)
                .call()
                .content();
    }
}