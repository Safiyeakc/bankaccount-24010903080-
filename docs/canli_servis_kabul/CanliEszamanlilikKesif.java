import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * BIL 002 - 5.9 Canli Servis Kesif Testi: eszamanlilik altinda gereksinim kontrolu.
 *
 * Calistirma (JDK 17, derleme gerekmez):
 *   java CanliEszamanlilikKesif.java https://lab.mykucukkara.com/s/TOKEN
 *
 * Her senaryo kendi yeni hesabini acar. Sonuclar ekrana ve
 * sonuclar/eszamanlilik-kesif.txt dosyasina yazilir.
 */
public final class CanliEszamanlilikKesif {

    private static final int ESZAMANLI = 20;
    private static final HttpClient HTTP = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(20)).build();
    private static final StringBuilder RAPOR = new StringBuilder();
    private static String baseUrl;
    private static int ihlal;

    private CanliEszamanlilikKesif() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length != 1 || args[0].contains("<") || args[0].endsWith("TOKEN")) {
            System.out.println("Kullanim: java CanliEszamanlilikKesif.java https://lab.mykucukkara.com/s/<TOKEN>");
            System.exit(1);
        }
        baseUrl = args[0].endsWith("/") ? args[0].substring(0, args[0].length() - 1) : args[0];
        yaz("Canli servis eszamanlilik kesif testi - " + LocalDateTime.now().withNano(0));
        yaz("Hedef: " + baseUrl.replaceAll("/s/[^/]+", "/s/<TOKEN>"));
        yaz("Her senaryoda " + ESZAMANLI + " istek ayni anda gonderilir.");
        yaz("");

        e1BakiyeAsimi();
        e2GunlukLimit();
        e3HesapNumarasiBenzersizligi();
        e4YatirmaVeIslemKaydi();

        yaz("==================================================");
        yaz("Toplam ihlal edilen kontrol: " + ihlal);
        Path dizin = Path.of("sonuclar");
        Files.createDirectories(dizin);
        Files.writeString(dizin.resolve("eszamanlilik-kesif.txt"), RAPOR.toString(), StandardCharsets.UTF_8);
        System.out.println("Sonuc dosyasi: " + dizin.resolve("eszamanlilik-kesif.txt").toAbsolutePath());
    }

    /** E-1: R-3.4 - 1.000 TL bakiyeli hesaptan ayni anda 20 x 100 TL cekim. */
    private static void e1BakiyeAsimi() throws Exception {
        baslik("E-1 Eszamanli cekim - bakiye asimi (R-3.4, R-3.6)");
        String no = hesapAc("STANDARD", 1000.0);
        List<HttpResponse<String>> yanitlar = ayniAnda(ESZAMANLI,
                () -> post("/api/accounts/" + no + "/withdraw", "{\"amount\":100}"));
        int basarili = say(yanitlar, 200);
        double bakiye = bakiye(no);
        yaz("Hesap: " + no + " | baslangic 1000.00 TL | " + ESZAMANLI + " x 100 TL cekim");
        yaz("Yanit kodlari: " + kodOzeti(yanitlar));
        yaz("Basarili cekim: " + basarili + " -> musteriye odenen " + tl(basarili * 100.0));
        yaz("Son bakiye: " + tl(bakiye) + " | beklenen (1000 - basarili x 100): " + tl(1000.0 - basarili * 100.0));
        kontrol("Basarili cekim toplami baslangic bakiyesini asmamali (<= 1000 TL)", basarili * 100.0 <= 1000.0);
        kontrol("Son bakiye = 1000 - basarili cekim toplami", esit(bakiye, 1000.0 - basarili * 100.0));
    }

    /** E-2: R-3.5 - STANDARD gunluk 5.000 TL limiti, ayni anda 20 x 500 TL cekim. */
    private static void e2GunlukLimit() throws Exception {
        baslik("E-2 Eszamanli cekim - gunluk limit (R-3.5, Bolum 3)");
        String no = hesapAc("STANDARD", 20000.0);
        List<HttpResponse<String>> yanitlar = ayniAnda(ESZAMANLI,
                () -> post("/api/accounts/" + no + "/withdraw", "{\"amount\":500}"));
        int basarili = say(yanitlar, 200);
        double bakiye = bakiye(no);
        int kayit = islemSay(no, "WITHDRAWAL", "SUCCESS");
        yaz("Hesap: " + no + " | baslangic 20000.00 TL | " + ESZAMANLI + " x 500 TL cekim | gunluk limit 5000 TL");
        yaz("Yanit kodlari: " + kodOzeti(yanitlar));
        yaz("Basarili cekim: " + basarili + " -> bugun cekilen " + tl(basarili * 500.0)
                + " | SUCCESS WITHDRAWAL kaydi: " + kayit);
        yaz("Son bakiye: " + tl(bakiye));
        kontrol("Bugun cekilen toplam gunluk limiti asmamali (<= 5000 TL)", basarili * 500.0 <= 5000.0);
        kontrol("Son bakiye = 20000 - basarili cekim toplami", esit(bakiye, 20000.0 - basarili * 500.0));
    }

    /** E-3: R-1.5 - ayni anda 20 hesap acma, numaralar benzersiz olmali. */
    private static void e3HesapNumarasiBenzersizligi() throws Exception {
        baslik("E-3 Eszamanli hesap acma - benzersiz numara (R-1.5)");
        List<HttpResponse<String>> yanitlar = ayniAnda(ESZAMANLI,
                () -> post("/api/accounts", "{\"ownerName\":\"Kesif E3\",\"accountType\":\"STANDARD\"}"));
        Set<String> numaralar = new HashSet<>();
        int gecersizFormat = 0;
        for (HttpResponse<String> y : yanitlar) {
            String no = alan(y.body(), "accountNumber");
            if (no != null) {
                numaralar.add(no);
                if (!no.matches("[1-9]\\d{9}")) {
                    gecersizFormat++;
                }
            }
        }
        yaz("Yanit kodlari: " + kodOzeti(yanitlar));
        yaz("Acilan hesap: " + say(yanitlar, 201) + " | farkli numara: " + numaralar.size());
        kontrol("Tum istekler 201 donmeli", say(yanitlar, 201) == ESZAMANLI);
        kontrol("Tum hesap numaralari farkli olmali", numaralar.size() == ESZAMANLI);
        kontrol("Numaralar 10 haneli ve ilk hanesi 0 olmamali", gecersizFormat == 0);
    }

    /** E-4: R-2.5, R-2.6, Bolum 6 - ayni anda 20 x 10 TL yatirma. */
    private static void e4YatirmaVeIslemKaydi() throws Exception {
        baslik("E-4 Eszamanli yatirma - bakiye ve islem kaydi (R-2.5, R-2.6, Bolum 6)");
        String no = hesapAc("STANDARD", 0.0);
        List<HttpResponse<String>> yanitlar = ayniAnda(ESZAMANLI,
                () -> post("/api/accounts/" + no + "/deposit", "{\"amount\":10}"));
        int basarili = say(yanitlar, 200);
        double bakiye = bakiye(no);
        String gecmis = get("/api/accounts/" + no + "/transactions").body();
        int kayit = islemSay(no, "DEPOSIT", "SUCCESS");
        List<String> sonrakiBakiyeler = new ArrayList<>();
        Matcher m = Pattern.compile("\"balanceAfter\"\\s*:\\s*([-0-9.Ee]+)").matcher(gecmis);
        while (m.find()) {
            sonrakiBakiyeler.add(m.group(1));
        }
        int farkli = new HashSet<>(sonrakiBakiyeler).size();
        yaz("Hesap: " + no + " | baslangic 0.00 TL | " + ESZAMANLI + " x 10 TL yatirma");
        yaz("Yanit kodlari: " + kodOzeti(yanitlar));
        yaz("Basarili yatirma: " + basarili + " | SUCCESS DEPOSIT kaydi: " + kayit);
        yaz("Son bakiye: " + tl(bakiye) + " | beklenen: " + tl(basarili * 10.0));
        yaz("Kayitlardaki balanceAfter degerleri (" + farkli + " farkli): " + sonrakiBakiyeler);
        kontrol("Son bakiye = basarili yatirma x 10 TL", esit(bakiye, basarili * 10.0));
        kontrol("Her basarili yatirmanin farkli bir balanceAfter degeri olmali", farkli == kayit);
    }

    // ---------------- yardimcilar ----------------

    private interface Istek {
        HttpResponse<String> gonder() throws Exception;
    }

    private static List<HttpResponse<String>> ayniAnda(int adet, Istek istek) throws Exception {
        ExecutorService havuz = Executors.newFixedThreadPool(adet);
        CountDownLatch baslat = new CountDownLatch(1);
        List<Future<HttpResponse<String>>> isler = new ArrayList<>();
        for (int i = 0; i < adet; i++) {
            isler.add(havuz.submit(() -> {
                baslat.await();
                return istek.gonder();
            }));
        }
        Thread.sleep(300);
        baslat.countDown();
        List<HttpResponse<String>> sonuc = new ArrayList<>();
        for (Future<HttpResponse<String>> f : isler) {
            sonuc.add(f.get());
        }
        havuz.shutdown();
        return sonuc;
    }

    private static String hesapAc(String tur, double bakiye) throws Exception {
        HttpResponse<String> y = post("/api/accounts", String.format(Locale.ROOT,
                "{\"ownerName\":\"Kesif\",\"accountType\":\"%s\",\"initialBalance\":%.2f}", tur, bakiye));
        if (y.statusCode() != 201) {
            throw new IllegalStateException("Hesap acilamadi: " + y.statusCode() + " " + y.body());
        }
        return alan(y.body(), "accountNumber");
    }

    private static double bakiye(String no) throws Exception {
        String b = alan(get("/api/accounts/" + no).body(), "balance");
        return Double.parseDouble(b);
    }

    private static int islemSay(String no, String tip, String durum) throws Exception {
        String g = get("/api/accounts/" + no + "/transactions").body();
        Matcher m = Pattern.compile("\\{[^{}]*\\}").matcher(g);
        int n = 0;
        while (m.find()) {
            String k = m.group();
            if (k.contains("\"type\":\"" + tip + "\"") && k.contains("\"status\":\"" + durum + "\"")) {
                n++;
            }
        }
        return n;
    }

    private static String alan(String json, String ad) {
        Matcher m = Pattern.compile("\"" + ad + "\"\\s*:\\s*\"?([^\",}]+)").matcher(json == null ? "" : json);
        return m.find() ? m.group(1) : null;
    }

    private static HttpResponse<String> post(String yol, String govde) throws IOException, InterruptedException {
        HttpRequest r = HttpRequest.newBuilder(URI.create(baseUrl + yol))
                .timeout(Duration.ofSeconds(60))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(govde)).build();
        return HTTP.send(r, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static HttpResponse<String> get(String yol) throws IOException, InterruptedException {
        HttpRequest r = HttpRequest.newBuilder(URI.create(baseUrl + yol))
                .timeout(Duration.ofSeconds(60)).GET().build();
        return HTTP.send(r, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
    }

    private static int say(List<HttpResponse<String>> yanitlar, int kod) {
        return (int) yanitlar.stream().filter(y -> y.statusCode() == kod).count();
    }

    private static String kodOzeti(List<HttpResponse<String>> yanitlar) {
        java.util.TreeMap<Integer, Integer> sayim = new java.util.TreeMap<>();
        for (HttpResponse<String> y : yanitlar) {
            sayim.merge(y.statusCode(), 1, Integer::sum);
        }
        return sayim.toString();
    }

    private static boolean esit(double a, double b) {
        return Math.abs(a - b) < 0.001;
    }

    private static String tl(double d) {
        return String.format(Locale.ROOT, "%.2f TL", d);
    }

    private static void baslik(String s) {
        yaz("--------------------------------------------------");
        yaz(s);
    }

    private static void kontrol(String ad, boolean gecti) {
        if (!gecti) {
            ihlal++;
        }
        yaz((gecti ? "  [GECTI]  " : "  [IHLAL]  ") + ad);
    }

    private static void yaz(String s) {
        System.out.println(s);
        RAPOR.append(s).append(System.lineSeparator());
    }
}
