package cv.vsu.ru.funnelapp.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserAction {
    private String userId;
    private String sessionId;
    private String stepId;
    private LocalDateTime timestamp;
    private String os;
    private String deviceType;
    private String androidVersion;
    private String iosVersion;
    private LocalDate date;
}
