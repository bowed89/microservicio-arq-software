package bo.edu.ucb.ms.accounting.api;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import bo.edu.ucb.ms.accounting.dto.JournalDto;
import bo.edu.ucb.ms.accounting.entity.Journal;
import bo.edu.ucb.ms.accounting.bl.RegisterJournal;
import org.springframework.beans.factory.annotation.Autowired;

@RestController
@RequestMapping("/api/accounting/journal")
public class AccountingAPI {

    @Autowired
    private RegisterJournal registerJournal;

    @PostMapping
    public Journal createJournal(@RequestBody JournalDto journalDto) {
        return registerJournal.registerJournal(journalDto);
    }


}