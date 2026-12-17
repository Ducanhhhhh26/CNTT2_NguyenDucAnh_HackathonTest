package com.pawcare;

import java.lang.reflect.Proxy;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import org.springframework.web.server.ResponseStatusException;

class StayServiceTest {
    private final Stay row = new Stay();
    private final StayRepository repository = (StayRepository) Proxy.newProxyInstance(
        StayRepository.class.getClassLoader(), new Class<?>[]{StayRepository.class},
        (proxy, method, args) -> switch (method.getName()) {
            case "save" -> args[0];
            case "findById" -> args[0].equals(1L) ? Optional.of(row) : Optional.empty();
            case "countByCheckInDateAndKennelTypeAndStatus" ->
                args[0].toString().equals("2026-12-26") && args[1].equals("SMALL") ? 4L : 0L;
            case "findByPetNameContainingIgnoreCaseOrderByIdAsc" -> {
                assertEquals("milo", args[0]);
                yield List.of(row);
            }
            default -> throw new AssertionError(method.getName());
        });
    private final StayService service = new StayService(repository, null, "2026-12-20");

    private Stay create(String type, String date, double nights) {
        var input = new ObjectMapper().createObjectNode().put("petName","Tom").put("ownerName","An")
            .put("kennelType",type).put("checkInDate",date);
        if (nights == (int)nights) input.put("nights",(int)nights);
        else input.put("nights",nights);
        return service.create(input);
    }

    private void rejected(int status, Runnable action) {
        assertEquals(status, assertThrows(ResponseStatusException.class, action::run).getStatusCode().value());
    }

    @Test void filter() {
        assertEquals(List.of(row), service.list(" milo ", null));
        rejected(400, () -> service.list("", "INVALID"));
    }

    @Test void capacityAndPrice() {
        rejected(409, () -> create("SMALL","2026-12-26",1));
        assertEquals(500000, create("LARGE","2026-12-26",2).totalPrice);
        assertEquals(600000, create("SMALL","2026-12-20",3).totalPrice);
    }

    @Test void validation() {
        for (double n : new double[]{0,1.5,31}) rejected(400, () -> create("SMALL","2026-12-21",n));
        for (String date : List.of("2026-12-19","2027-02-31","2027-1-01"))
            rejected(400, () -> create("SMALL",date,2));
    }

    @Test void cancel() {
        row.status = "BOOKED";
        assertEquals("CANCELLED", service.cancel(1).status);
        rejected(409, () -> service.cancel(1));
        row.status = "COMPLETED";
        rejected(409, () -> service.cancel(1));
        rejected(404, () -> service.cancel(2));
    }
}
