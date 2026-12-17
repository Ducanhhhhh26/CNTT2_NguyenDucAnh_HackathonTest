package com.pawcare;

import com.fasterxml.jackson.databind.JsonNode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import static org.springframework.http.HttpStatus.*;

@Service
public class StayService {
    private final StayRepository stays;
    private final LogRepository logs;
    private final LocalDate today;

    public StayService(StayRepository stays, LogRepository logs, @Value("${pawcare.today}") String date) {
        this.stays = stays;
        this.logs = logs;
        today = LocalDate.parse(date);
    }

    public List<Stay> list(String name, String status) {
        if (status == null) return stays.findByPetNameContainingIgnoreCaseOrderByIdAsc(name.strip());
        if (!Set.of("BOOKED", "CANCELLED", "COMPLETED").contains(status))
            throw new ResponseStatusException(BAD_REQUEST, "Trạng thái không hợp lệ");
        return stays.findByPetNameContainingIgnoreCaseAndStatusOrderByIdAsc(name.strip(), status);
    }

    private String required(JsonNode body, String key) {
        String value = body.path(key).asText(null);
        if (!body.path(key).isTextual() || value.isBlank() || value.strip().length() > 100)
            throw new ResponseStatusException(BAD_REQUEST, "Thông tin không hợp lệ: " + key);
        return value.strip();
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Stay create(JsonNode body) {
        Stay stay = new Stay();
        stay.petName = required(body, "petName");
        stay.ownerName = required(body, "ownerName");
        stay.kennelType = required(body, "kennelType");
        int price = switch (stay.kennelType) {
            case "SMALL" -> 200000;
            case "LARGE" -> 250000;
            default -> throw new ResponseStatusException(BAD_REQUEST, "Loại chuồng không hợp lệ");
        };
        JsonNode nights = body.path("nights");
        if (!nights.isIntegralNumber() || !nights.canConvertToInt() || nights.asInt() < 1 || nights.asInt() > 30)
            throw new ResponseStatusException(BAD_REQUEST, "Số đêm phải là số nguyên từ 1 đến 30");
        stay.nights = nights.asInt();
        String date = body.path("checkInDate").asText("");
        try {
            stay.checkInDate = LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            throw new ResponseStatusException(BAD_REQUEST, "Ngày nhận không hợp lệ");
        }
        if (date.length() != 10 || stay.checkInDate.isBefore(today))
            throw new ResponseStatusException(BAD_REQUEST, "Kiểm tra lại ngày nhận chuồng");
        if (stays.countByCheckInDateAndKennelTypeAndStatus(stay.checkInDate, stay.kennelType, "BOOKED") >= 4)
            throw new ResponseStatusException(CONFLICT, "Loại chuồng này đã đầy trong ngày nhận");
        stay.totalPrice = price * stay.nights;
        stay.status = "BOOKED";
        return stays.save(stay);
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Stay cancel(long id) {
        Stay stay = stays.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Không tìm thấy đơn"));
        if (!"BOOKED".equals(stay.status))
            throw new ResponseStatusException(CONFLICT, "Chỉ được huỷ đơn BOOKED");
        stay.status = "CANCELLED";
        return stays.save(stay);
    }

    private Stay find(long id) {
        return stays.findById(id).orElseThrow(() -> new ResponseStatusException(NOT_FOUND, "Không tìm thấy đơn"));
    }

    private Stay booked(long id) {
        Stay stay = find(id);
        if (!"BOOKED".equals(stay.status))
            throw new ResponseStatusException(CONFLICT, "Đơn không còn ở trạng thái BOOKED");
        return stay;
    }

    private LocalDate parse(String raw) {
        try {
            if (raw.matches("[0-9]{4}-[0-9]{2}-[0-9]{2}")) {
                LocalDate date = LocalDate.parse(raw);
                if (date.getYear() >= 1000) return date;
            }
        } catch (DateTimeParseException ignored) {
            // Return the same message for invalid format and impossible dates.
        }
        throw new ResponseStatusException(BAD_REQUEST, "Ngày không hợp lệ, cần YYYY-MM-DD");
    }

    public List<RescheduleLog> history(long id) {
        find(id);
        return logs.findByStayIdOrderByIdAsc(id);
    }

    public record Change(Stay stay, int fee, List<RescheduleLog> history) {}

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Change change(long id, String raw) {
        Stay stay = booked(id);
        LocalDate date = parse(raw);
        if (date.isBefore(today) || date.equals(stay.checkInDate))
            throw new ResponseStatusException(BAD_REQUEST, "Ngày mới phải khác ngày cũ và từ hôm nay");
        int days = (int) java.time.temporal.ChronoUnit.DAYS.between(today, stay.checkInDate);
        if (days < 0 || stay.rescheduleCount >= 2)
            throw new ResponseStatusException(CONFLICT, "Đã quá ngày nhận hoặc hết lượt đổi");
        if (stays.countByCheckInDateAndKennelTypeAndStatus(date, stay.kennelType, "BOOKED") >= 4)
            throw new ResponseStatusException(CONFLICT, "Loại chuồng này đã đầy trong ngày nhận");
        RescheduleLog log = new RescheduleLog();
        log.stayId = id;
        log.oldDate = stay.checkInDate;
        log.newDate = date;
        log.daysBefore = days;
        log.actionDate = today;
        int rate = days == 0 ? 30 : days <= 2 ? 15 : 0;
        log.fee = (stay.totalPrice * rate + 50) / 100;
        stay.checkInDate = date;
        stay.rescheduleCount++;
        stay.totalFee += log.fee;
        logs.save(log);
        return new Change(stay, log.fee, logs.findByStayIdOrderByIdAsc(id));
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Stay complete(long id, JsonNode body) {
        Stay stay = booked(id);
        if (body != null && !body.isObject())
            throw new ResponseStatusException(BAD_REQUEST, "Dữ liệu thanh toán không hợp lệ");
        JsonNode code = body == null ? null : body.get("loyaltyCode");
        if (code != null && !code.isNull() && !(code.isTextual() && code.asText().isBlank())) {
            if (!"PAW10".equals(code.asText()) || stay.nights < 2)
                throw new ResponseStatusException(BAD_REQUEST, "Chỉ nhận PAW10 cho đơn từ 2 đêm");
            stay.discount = Math.min(100000, (stay.totalPrice + 5) / 10);
        }
        stay.finalAmount = stay.totalPrice + stay.totalFee - stay.discount;
        stay.status = "COMPLETED";
        return stays.save(stay);
    }

    public record Capacity(int used, int remaining, int total) {}
    public record Report(LocalDate date, Capacity small, Capacity large, int completedCount,
                         long totalPrice, long totalFee, long discount, long finalAmount) {}

    public Report report(String raw) {
        LocalDate date = parse(raw);
        int small = 0, large = 0, count = 0;
        long gross = 0, fees = 0, discounts = 0, net = 0;
        for (Stay stay : stays.findByCheckInDate(date)) {
            if ("BOOKED".equals(stay.status)) {
                if ("SMALL".equals(stay.kennelType)) small++;
                else large++;
            } else if ("COMPLETED".equals(stay.status)) {
                count++;
                gross += stay.totalPrice;
                fees += stay.totalFee;
                discounts += stay.discount;
                net += stay.finalAmount;
            }
        }
        return new Report(date, new Capacity(small, 4-small, 4), new Capacity(large, 4-large, 4),
                          count, gross, fees, discounts, net);
    }
}
