package tr.edu.sakarya.bil002.bdd;

import io.cucumber.spring.ScenarioScope;
import org.springframework.stereotype.Component;

import tr.edu.sakarya.bil002.model.AccountStatus;
import tr.edu.sakarya.bil002.service.AccountService;

/**
 * Bir senaryo boyunca adım sınıfları arasında paylaşılan durum.
 * Her senaryo için yeni bir örnek oluşturulur (@ScenarioScope), bu yüzden senaryolar birbirini etkilemez.
 * Hesaplar nesne olarak değil hesap numarasıyla tutulur; doğrulamada her seferinde veritabanından okunur.
 */
@Component
@ScenarioScope
public class SenaryoBaglami {

    private String hesapNo;
    private String ikinciHesapNo;
    private RuntimeException hata;
    private double oncekiBakiye;
    private double oncekiIkinciBakiye;
    private int oncekiHesapSayisi;

    public String getHesapNo() {
        return hesapNo;
    }

    public void setHesapNo(String hesapNo) {
        this.hesapNo = hesapNo;
    }

    public String getIkinciHesapNo() {
        return ikinciHesapNo;
    }

    public void setIkinciHesapNo(String ikinciHesapNo) {
        this.ikinciHesapNo = ikinciHesapNo;
    }

    public RuntimeException getHata() {
        return hata;
    }

    public double getOncekiBakiye() {
        return oncekiBakiye;
    }

    public double getOncekiIkinciBakiye() {
        return oncekiIkinciBakiye;
    }

    public int getOncekiHesapSayisi() {
        return oncekiHesapSayisi;
    }

    /** Bir işlem denenmeden hemen önce çağrılır: bakiyeleri ve hesap sayısını "önceki durum" olarak saklar. */
    public void bakiyeleriKaydet(AccountService accountService) {
        if (hesapNo != null) {
            oncekiBakiye = accountService.getAccount(hesapNo).getBalance();
        }
        if (ikinciHesapNo != null) {
            oncekiIkinciBakiye = accountService.getAccount(ikinciHesapNo).getBalance();
        }
        oncekiHesapSayisi = accountService.getAllAccounts().size();
    }

    /** İşlemi çalıştırır; fırlatılan istisna varsa saklar (reddedilen işlem senaryoları için). */
    public void dene(Runnable islem) {
        hata = null;
        try {
            islem.run();
        } catch (RuntimeException e) {
            hata = e;
        }
    }

    /** Gherkin'deki Türkçe durum adını AccountStatus değerine çevirir. */
    public static AccountStatus durumCevir(String durum) {
        switch (durum) {
            case "aktif":
                return AccountStatus.ACTIVE;
            case "dondurulmuş":
                return AccountStatus.FROZEN;
            case "kapalı":
                return AccountStatus.CLOSED;
            default:
                throw new IllegalArgumentException("Bilinmeyen hesap durumu: " + durum);
        }
    }
}
