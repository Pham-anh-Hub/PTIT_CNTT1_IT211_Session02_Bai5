package session02_bai5.ptit_cntt1_it211_session02_bai5;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/genie")
public class GenieWishController {
    @NoArgsConstructor
    @AllArgsConstructor
    @Data
    public static class GenieWish {
        private Long id;
        private String wishType;
        private String content;
        private String status;
    }


    private static int remainingWishes = 3;
    private static long nextId = 1;

    private final List<GenieWish> history = new ArrayList<>();

    private boolean outOfWishes() {
        return remainingWishes <= 0;
    }

    private ResponseEntity<?> forbidden() {
        return ResponseEntity.status(HttpStatus.FORBIDDEN)
                .body("{\"message\":\"Thần đèn đã hết lượt ước!\"}");
    }

    @PostMapping("/wish-item")
    public ResponseEntity<?> wishItem(@RequestBody GenieWish wish) {
        if (outOfWishes()) return forbidden();

        if (wish.getContent() == null || wish.getContent().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"message\":\"Nội dung điều ước không được để trống!\"}");
        }

        remainingWishes--;

        wish.setId(nextId++);
        wish.setWishType("CREATE_ITEM");
        wish.setStatus("SUCCESS");
        history.add(wish);

        return ResponseEntity.status(HttpStatus.CREATED).body(wish);
    }

    @PutMapping("/wish-status")
    public ResponseEntity<?> wishStatus(@RequestBody GenieWish wish) {
        if (outOfWishes()) return forbidden();

        if (wish.getContent() == null || wish.getContent().trim().isEmpty()) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("{\"message\":\"Trạng thái mới không hợp lệ!\"}");
        }

        remainingWishes--;

        wish.setId(nextId++);
        wish.setWishType("CHANGE_STATUS");
        wish.setStatus("SUCCESS");
        history.add(wish);

        return ResponseEntity.ok(wish);
    }

    @GetMapping("/wish-lucky")
    public ResponseEntity<?> wishLucky() {
        if (outOfWishes()) return forbidden();

        remainingWishes--;

        GenieWish wish = new GenieWish(
                nextId++,
                "RANDOM_BLESSING",
                "Hôm nay là ngày may mắn của bạn!",
                "SUCCESS"
        );

        history.add(wish);

        return ResponseEntity.ok(wish);
    }

    @GetMapping("/history")
    public ResponseEntity<List<GenieWish>> history() {
        return ResponseEntity.ok(history);
    }

}
