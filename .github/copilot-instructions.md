# Copilot talimatları

## Proje özeti

Bu depo, Tank Savaşı 3D oyununu Android WebView uygulaması olarak paketleyen Gradle projesidir.

- Android uygulaması: `app/src/main/java/`
- WebView içeriği: `app/src/main/assets/index.html`
- Yerel 3D modeller: `app/src/main/assets/models/`
- Android manifest: `app/src/main/AndroidManifest.xml`
- Gradle modülü: `app/build.gradle`
- APK derleme akışı: `.github/workflows/main.yml`
- Türkçe kurulum notları: `README_TR.txt` ve `README_TELEFONDAN_APK.txt`

## Mimari kurallar

- Uygulama yatay ekran ve tam ekran modunda çalışır; `AndroidManifest.xml` içindeki ekran ayarlarını koru.
- Oyun ana mantığı büyük ölçüde `app/src/main/assets/index.html` içinde bulunur.
- Three.js, GLTFLoader ve Cannon-es CDN üzerinden yüklenebilir; HTML içinde kullanılan dış URL'leri rastgele değiştirme.
- Yerel model dosyaları `app/src/main/assets/models/` altında tutulmalı ve WebView yollarıyla tutarlı olmalıdır.
- Java tarafında yalnızca WebView kapsayıcısı ve Android entegrasyonunu güncelle; oyun mantığını gereksiz yere Java'ya taşımaktan kaçın.
- Kullanıcı Türkçe konuşuyorsa açıklamalar, commit mesajları ve dokümantasyon kısa ve doğal Türkçe olabilir.

## Mobil performans

- Proje düşük donanımlı mobil cihazları hedefler; oyun kodunu 60 FPS hedefini gözeterek optimize et.
- Performans iyileştirme hedefiyle yapılan değişikliklerde 60 FPS hedefini koru ve görsel kaliteyle performans arasında dengeli bir denge kur; belirgin FPS artışı sağlayan ve görseli kabul edilebilir düzeyde tutan optimizasyonları tercih et.
- Kare başına çalışan kodda gereksiz nesne üretimi, bellek tahsisi, DOM sorgusu ve pahalı hesaplamalardan kaçın; sık kullanılan referansları önceden alıp sakla.
- Sık oluşturulup yok edilen oyun nesneleri için Object Pool kullan; havuz yaşam döngüsünü ve nesnelerin yeniden kullanımdaki durum temizliğini doğru yönet.
- Mesafe yalnızca eşik karşılaştırması için kullanılıyorsa `Vector3.Distance` yerine `sqrMagnitude` ve karesi alınmış eşik kullan. Gerçek mesafe değeri gerektiğinde normal mesafe hesabı uygundur.
- Bu depo Unity değil, Android WebView içinde çalışan bir web oyunudur. Unity kodu eklenmedikçe Unity'ye özgü API'ler kullanma; aynı performans ilkelerini JavaScript oyun döngüsüne uygula.
- Unity kodu eklenmesi gerekirse `Update()` içinde `GetComponent` veya `Find` çağırma; bileşen ve nesne referanslarını önceden önbelleğe al.

### Doku, ışık ve model optimizasyonu

- Doku çözünürlüğünü hedef cihazlara göre düşür; üç boyutlu sahnede görüntü kalitesini bozmayan en küçük çözünürlüğü seç.
- Android için ASTC veya ETC2 sıkıştırma formatlarını tercih et; Unity'de platforma göre sıkıştırma ayarlarını kalite ve desteklenme açısından doğrula.
- GLB/GLTF veya Three.js dokularında gereksiz alpha kanalı, aşırı boyutlu PNG/JPEG ve tekrar kullanılan gereksiz dokulardan kaçın.
- Statik nesnelerde gerçek zamanlı ışık yerine Baked aydınlatma kullan; hareket etmeyen ışıkları Unity Lightmap Baking veya WebGL/Three.js sahnesinde ön hesaplanmış aydınlatma yöntemleriyle optimize et.
- Gereksiz gölgeleri kapat veya yalnızca kritik nesnelere sınırla; mobil cihazlarda gölge haritası boyutu ve gölge geçirmezlik mesafelerini azalt.
- Yüksek poligonlu modelleri sadeleştirilmiş mesh'lerle değiştir; görünmez veya uzak nesnelere gereksiz geometrik ayrıntı ekleme.
- Doğru çalıştırma öncelikli olsa da performans değişikliğinde görsel kalite, dosya boyutu, bellek kullanımı ve ilk yükleme süresini ölç.

## Kod değişiklikleri

- Mevcut Android namespace ve uygulama kimliğini (`com.ad33.tanksavasi`) koru.
- `compileSdk`, `targetSdk`, Gradle plugin sürümünü veya `versionCode/versionName` değerlerini talep edilmedikçe yükseltme.
- HTML, JavaScript, Java, XML ve Gradle dosyalarında mevcut biçimi ve kod stilini izle.
- Büyük dosya veya üçlü dosya değişikliklerini gereksiz yeniden biçimlendirme.
- APK, WebView veya oyun çalışma zamanını etkileyen değişikliklerde bağlantı, dosya yolu, izin ve JavaScript örneklemelerini birlikte gözden geçir.
- Geriye dönük uyumluluk gerektiren değişikliklerde en düşük Android sürümü (`minSdk 23`) ve GitHub Actions ile üretilen debug APK davranışını koru.

## Derleme ve doğrulama

- Android Gradle projesini Java 17 ile derle.
- Uygun ortamda en küçük doğrulama komutu: `gradle --no-daemon assembleDebug`
- GitHub Actions akışı Java 17 kurar, Android SDK 35 ve Build Tools 35.0.0 yükler.
- Başarılı derleme çıktısı `app/build/outputs/apk/debug/app-debug.apk` dosyasıdır.
- WebView içeriğini veya modelleri değiştirdiğinde, değişliklerin APK içinde doğru yola çıktığını doğrula.
- Değişiklikler build'i etkiliyorsa önce hedef dosyaya ve derleme akışına odaklanan testler veya derleme doğrulaması yap.

## Değişiklik kapsamı

- İlgisiz dosyaları, README dosyalarını, sürüm numaralarını veya ZIP artifaktlarını değiştirme.
- Büyük ikili dosyalarda gereksiz yeniden adlandırma veya yeniden oluşturma yapma.
- Oyun içinde 3D modeller, fizik motoru veya CDN kütüphaneleriyle ilgili değişiklik yaparken hata olasılıklarını ve bağımlılık yollarını açıkça doğrula.
