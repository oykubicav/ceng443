import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

public class Scribe{

    // 1. ORTAK DURUM SINIFI (Resource State)
    static class ResourceState {
        // static kelimeleri kaldırıldı. Bu değişkenler nesneye ait olmalı.
        int pens;
        int bottles;

        // Kilit ve Condition nesneleri
        final ReentrantLock lock = new ReentrantLock(true);
        final Condition canWrite = lock.newCondition();

        public ResourceState(int pens, int bottles) {
            this.pens = pens;
            this.bottles = bottles;
        }
    }

    // (Kodun çalışması ve ekrana yazdırması için yardımcı sınıf)
    static class Actions {
        static void takeBottle(int id) { System.out.println("Katip " + id + " şişeyi aldı."); }
        static void takePen(int id) { System.out.println("Katip " + id + " kalemi aldı."); }
        static void write(int id) { System.out.println("Katip " + id + " YAZIYOR..."); }
        static void putPen(int id) { System.out.println("Katip " + id + " kalemi bıraktı."); }
        static void putBottle(int id) { System.out.println("Katip " + id + " şişeyi bıraktı."); }
    }

    // 2. KATİP İŞ PARÇACIĞI (Scribe Task)
    static class ScribeTask implements Runnable {
        private final int id; // Katibin numarası eklendi
        private final ResourceState state;

        public ScribeTask(int id, ResourceState state) {
            this.id = id;
            this.state = state;
        }

        @Override
        public void run() {
            try {
                while (true) {
                    // 1) İki kaynağı aynı anda bekle
                    state.lock.lock(); // Tüm erişimler "state." üzerinden yapılmalı
                    try {
                        while (state.pens == 0 || state.bottles == 0) {
                            state.canWrite.await();
                        }
                        state.pens--;
                        state.bottles--;
                    } finally {
                        state.lock.unlock();
                    }

                    // 2) Kilit dışında işini yap
                    Actions.takeBottle(id);
                    Actions.takePen(id);
                    Actions.write(id);
                    Thread.sleep(50); // Yazma süresi simülasyonu
                    Actions.putPen(id);
                    Actions.putBottle(id);

                    // 3) Kaynakları geri ver ve 1 kişiyi uyandır
                    state.lock.lock();
                    try {
                        state.pens++;
                        state.bottles++;
                        state.canWrite.signal(); // signalAll yerine signal kullanımı burada kusursuz
                    } finally {
                        state.lock.unlock();
                    }

                    // Sürekli masaya saldırmayı önlemek için çok kısa bir mola
                    Thread.sleep(10);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }

    // 3. BAŞLATICI (MAIN)
    public static void main(String[] args) {
        // Parametre gelmezse varsayılan değerlerle çalıştır
        int numScribes = 5;
        int pens = 3;
        int bottles = 3;

        if (args.length >= 3) {
            numScribes = Integer.parseInt(args[0]);
            pens = Integer.parseInt(args[1]);
            bottles = Integer.parseInt(args[2]);
        }

        // Ortak kasayı oluştur
        ResourceState state = new ResourceState(pens, bottles);

        // Katipleri başlat (Yarım kalan kısım düzeltildi)
        for (int i = 1; i <= numScribes; i++) {
            new Thread(new ScribeTask(i, state)).start();
        }
    }
}