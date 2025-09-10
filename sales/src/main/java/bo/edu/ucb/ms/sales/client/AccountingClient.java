package bo.edu.ucb.ms.sales.client;

import bo.edu.ucb.ms.sales.dto.JournalDto;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "accounting", url = "http://localhost:8083")
public interface AccountingClient {
    @PostMapping("/api/accounting/journal")
    JournalDto registerJournal(@RequestBody JournalDto journalDto);
}
