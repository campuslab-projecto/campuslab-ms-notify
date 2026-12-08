package cl.duoc.campuslab.notify.monitor;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/notify")
public class NotificationHistoryController {

    private final NotificationHistoryService historyService;

    public NotificationHistoryController(
            NotificationHistoryService historyService
    ) {
        this.historyService = historyService;
    }

    @GetMapping("/history")
    public List<NotificationHistoryService.NotificationRecord> getHistory() {
        return historyService.getHistory();
    }
}