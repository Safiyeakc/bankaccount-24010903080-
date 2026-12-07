package tr.edu.sakarya.bil002.bdd;

import java.time.LocalDateTime;

import io.cucumber.java.en.Given;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;

import tr.edu.sakarya.bil002.model.Transaction;
import tr.edu.sakarya.bil002.model.TransactionStatus;
import tr.edu.sakarya.bil002.model.TransactionType;
import tr.edu.sakarya.bil002.repository.TransactionRepository;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Para çekme işlemine ait adımlar (para_cekme.feature) ve günlük limit için geçmiş çekim hazırlama adımları.
 */
public class ParaCekmeAdimlari {

    @Autowired
    private AccountService accountService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private SenaryoBaglami baglam;

    @Given("bugün hesaptan {double} TL çekilmiş")
    public void bugunHesaptanParaCekilmis(double tutar) {
        accountService.withdraw(baglam.getHesapNo(), tutar);
    }

    @Given("hesapta dün {double} TL çekim yapılmış")
    public void hesaptaDunCekimYapilmis(double tutar) {
        // Zamana bağlı kural (G-6): gerçekten bir gün beklemek yerine dünün tarihli başarılı çekim kaydı eklenir.
        Transaction dunkuCekim = new Transaction(baglam.getHesapNo(), TransactionType.WITHDRAWAL, tutar, 0.0,
                "Dünkü çekim", TransactionStatus.SUCCESS);
        dunkuCekim.setTimestamp(LocalDateTime.now().minusDays(1));
        transactionRepository.save(dunkuCekim);
    }

    @When("hesaptan {double} TL çekilir")
    public void hesaptanParaCekilir(double tutar) {
        accountService.withdraw(baglam.getHesapNo(), tutar);
    }

    @When("hesaptan {double} TL çekilmeye çalışılır")
    public void hesaptanParaCekilmeyeCalisilir(double tutar) {
        baglam.bakiyeleriKaydet(accountService);
        String hesapNo = baglam.getHesapNo();
        baglam.dene(() -> accountService.withdraw(hesapNo, tutar));
    }
}
