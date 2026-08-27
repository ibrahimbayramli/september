package io.github.ibrahimbayramli.dashboard.metrics;

import java.util.Locale;
import java.util.Map;

/**
 * Human-readable TR/EN explanations and operational health bands for Micrometer metrics.
 */
public final class MetricDescriptions {

	public enum HealthLevel {
		SAFE,
		CAUTION,
		DANGER,
		INFO
	}

	/**
	 * @param cautionAbove inclusive lower bound of caution (UPPER_BOUND metrics)
	 * @param dangerAbove  inclusive lower bound of danger (UPPER_BOUND metrics)
	 * @param cautionBelow inclusive upper bound of caution (LOWER_BOUND metrics)
	 * @param dangerBelow  inclusive upper bound of danger (LOWER_BOUND metrics)
	 */
	public record HealthGuide(
			String safeEn,
			String safeTr,
			String cautionEn,
			String cautionTr,
			String dangerEn,
			String dangerTr,
			BoundKind boundKind,
			Double cautionAbove,
			Double dangerAbove,
			Double cautionBelow,
			Double dangerBelow
	) {
		static HealthGuide upper(String safeEn, String safeTr, String cautionEn, String cautionTr,
				String dangerEn, String dangerTr, double cautionAbove, double dangerAbove) {
			return new HealthGuide(
					safeEn, safeTr, cautionEn, cautionTr, dangerEn, dangerTr,
					BoundKind.UPPER, cautionAbove, dangerAbove, null, null);
		}

		static HealthGuide info(String safeEn, String safeTr, String cautionEn, String cautionTr,
				String dangerEn, String dangerTr) {
			return new HealthGuide(
					safeEn, safeTr, cautionEn, cautionTr, dangerEn, dangerTr,
					BoundKind.INFO, null, null, null, null);
		}
	}

	public enum BoundKind {
		UPPER,
		INFO
	}

	public record Description(
			String en,
			String tr,
			HealthGuide health
	) {
	}

	private static final Map<String, Description> BY_NAME = Map.ofEntries(
			desc("application.ready.time",
					"Time taken for the application to become ready to serve requests.",
					"Uygulamanın isteklere cevap vermeye hazır hale gelme süresi.",
					HealthGuide.upper(
							"Typically under a few seconds for small services.",
							"Küçük servisler için genelde birkaç saniye altı.",
							"More than ~10 s may indicate slow startup (DB, network).",
							"~10 sn üzeri yavaş başlangıç (DB, ağ) işareti olabilir.",
							"Tens of seconds or more: investigate blocking startup work.",
							"Onlarca saniye+: başlangıcı bloklayan işleri incele.",
							10d, 30d)),
			desc("application.started.time",
					"Time taken for the application to start.",
					"Uygulamanın başlatılma süresi.",
					HealthGuide.upper(
							"Usually similar to or below ready time.",
							"Genelde ready süresine yakın veya daha kısa.",
							"Noticeably slower than previous deploys.",
							"Önceki deploy’lara göre belirgin yavaşlama.",
							"Very long starts risk deploy timeouts.",
							"Çok uzun start deploy timeout riski taşır.",
							10d, 30d)),
			desc("cache.eviction.weight",
					"Total weight of entries evicted from the cache.",
					"Önbellekten çıkarılan girdilerin toplam ağırlığı.",
					HealthGuide.info(
							"Rising slowly with normal TTL/size limits is fine.",
							"TTL/size limitleriyle yavaş artış normaldir.",
							"Sudden spikes may mean the cache is too small.",
							"Ani sıçramalar cache’in küçük kaldığını gösterebilir.",
							"Constant heavy eviction → raise size or review keys.",
							"Sürekli yoğun eviction → size artır veya key’leri gözden geçir.")),
			desc("cache.evictions",
					"Number of cache entries that have been evicted.",
					"Önbellekten çıkarılan (evict) girdi sayısı.",
					HealthGuide.info(
							"Some evictions under max-size / TTL are expected.",
							"max-size / TTL altında az sayıda eviction beklenir.",
							"Eviction rate close to put rate → thrashing.",
							"Eviction ≈ put hızı → thrashing.",
							"Sustained thrashing hurts latency; enlarge cache.",
							"Sürekli thrashing gecikmeyi bozar; cache’i büyüt.")),
			desc("cache.gets",
					"Number of cache lookups (hits and misses).",
					"Önbellek okuma sayısı (hit ve miss dahil).",
					HealthGuide.info(
							"Growing with traffic is healthy.",
							"Trafikle artması sağlıklıdır.",
							"Compare with puts/evictions for hit quality.",
							"Hit kalitesi için puts/evictions ile karşılaştır.",
							"Gets≪expected traffic may mean cache unused.",
							"Gets≪beklenen trafik cache kullanılmıyor olabilir.")),
			desc("cache.puts",
					"Number of entries added to the cache.",
					"Önbelleğe eklenen girdi sayısı.",
					HealthGuide.info(
							"Steady puts after warmup are normal.",
							"Warmup sonrası düzenli put normaldir.",
							"Puts ≫ gets → write-heavy / low reuse.",
							"Puts ≫ gets → yazma ağır / düşük reuse.",
							"Explosive puts with evictions → sizing issue.",
							"Patlayan put + eviction → boyutlandırma sorunu.")),
			desc("cache.size",
					"Current number of entries in the cache.",
					"Önbellekteki güncel girdi sayısı.",
					HealthGuide.info(
							"Stable below maximumSize is good.",
							"maximumSize altında dengeli kalması iyidir.",
							"Pinned at max with high eviction → undersized.",
							"Max’te sabit + yüksek eviction → küçük kalmış.",
							"Unexpected empty after traffic → eviction/TTL bug.",
							"Trafik varken boş → eviction/TTL hatası olabilir.")),
			desc("disk.free",
					"Usable free disk space for the monitored path.",
					"İzlenen yol için kullanılabilir boş disk alanı.",
					HealthGuide.info(
							"Keep free space comfortably above ~20% of disk.total.",
							"Boş alan disk.total’ın ~%20’sinin üzerinde olsun.",
							"Under ~20% free: plan cleanup / expansion.",
							"%20’nin altı: temizlik / genişletme planla.",
							"Under ~10% free: risk of write failures.",
							"%10’un altı: yazma hatası riski.")),
			desc("disk.total",
					"Total disk capacity for the monitored path.",
					"İzlenen yol için toplam disk kapasitesi.",
					HealthGuide.info(
							"Informational capacity figure.",
							"Bilgi amaçlı kapasite değeri.",
							"Use with disk.free to judge pressure.",
							"Baskıyı anlamak için disk.free ile birlikte bak.",
							"Very small disks fill quickly under logs/dumps.",
							"Küçük diskler log/heapdump ile çabuk dolar.")),
			desc("http.server.requests",
					"HTTP server request latency and throughput.",
					"HTTP sunucu isteklerinin gecikmesi ve hacmi.",
					HealthGuide.upper(
							"Typical MEAN/MAX for local APIs often well under 1 s.",
							"Yerel API’lerde MEAN/MAX genelde 1 sn’nin altında.",
							"MAX regularly above ~1–3 s → investigate slow endpoints.",
							"MAX düzenli ~1–3 sn üstü → yavaş endpoint’leri incele.",
							"MAX above ~5 s or rising error ratios → urgent.",
							"MAX ~5 sn üstü veya artan hata oranı → acil.",
							1d, 5d)),
			desc("http.server.requests.active",
					"Number of HTTP requests currently being processed.",
					"Şu anda işlenmekte olan HTTP istek sayısı.",
					HealthGuide.upper(
							"Near 0–few concurrent requests when idle/light.",
							"Boş/hafif yükte 0–birkaç concurrent istek.",
							"Sustained dozens may mean saturation.",
							"Sürekli onlarca istek doygunluk işareti olabilir.",
							"Climbing without bound → thread/pool exhaustion risk.",
							"Sınırsız tırmanış → thread/pool tükenmesi riski.",
							20d, 100d)),
			desc("jvm.buffer.count",
					"Number of buffers in the buffer pool.",
					"Buffer havuzundaki buffer sayısı.",
					HealthGuide.info(
							"Stable counts are normal.",
							"Stabil sayılar normaldir.",
							"Rapid growth with memory.used → review NIO usage.",
							"memory.used ile hızlı büyüme → NIO kullanımını gözden geçir.",
							"Unbounded growth risks native memory pressure.",
							"Sınırsız büyüme native bellek baskısı riski.")),
			desc("jvm.buffer.memory.used",
					"Memory used by buffers in the buffer pool.",
					"Buffer havuzundaki buffer’ların kullandığı bellek.",
					HealthGuide.info(
							"Should stay modest vs heap and total capacity.",
							"Heap ve total capacity’ye göre mütevazı kalsın.",
							"Large vs capacity → pooling inefficiency.",
							"Capacity’ye göre büyük → pooling verimsizliği.",
							"Near capacity constantly → native OOM risk.",
							"Sürekli capacity’ye yakın → native OOM riski.")),
			desc("jvm.buffer.total.capacity",
					"Total capacity of buffers in the buffer pool.",
					"Buffer havuzundaki buffer’ların toplam kapasitesi.",
					HealthGuide.info(
							"Informational pool capacity.",
							"Bilgi amaçlı havuz kapasitesi.",
							"Compare with buffer.memory.used.",
							"buffer.memory.used ile karşılaştır.",
							"Huge capacity without need wastes native memory.",
							"Gereksiz büyük capacity native belleği israf eder.")),
			desc("jvm.classes.loaded",
					"Number of classes currently loaded in the JVM.",
					"JVM’de şu anda yüklü sınıf sayısı.",
					HealthGuide.info(
							"Stable after startup is healthy.",
							"Startup sonrası dengeli kalması sağlıklıdır.",
							"Slow continuous growth → classloader leak suspicion.",
							"Yavaş sürekli artış → classloader sızıntısı şüphesi.",
							"Sharp unbounded growth → likely leak.",
							"Keskin sınırsız artış → muhtemel sızıntı.")),
			desc("jvm.classes.loaded.count",
					"Total number of classes loaded since JVM start.",
					"JVM başlangıcından beri yüklenen toplam sınıf sayısı.",
					HealthGuide.info(
							"Monotonic counter; growth at boot is fine.",
							"Artan sayaç; boot’ta büyüme normal.",
							"Keeps rising long after idle → investigate.",
							"Boşta uzun süre artmaya devam → incele.",
							"Correlates with metaspace pressure when leaking.",
							"Sızıntıda metaspace baskısıyla birlikte yükselir.")),
			desc("jvm.classes.unloaded",
					"Total number of classes unloaded since JVM start.",
					"JVM başlangıcından beri bellekten kaldırılan sınıf sayısı.",
					HealthGuide.info(
							"Some unloading after GC is normal.",
							"GC sonrası az unload normaldir.",
							"Never unloading with rising loaded → leak.",
							"Yüklenen artarken hiç unload yok → sızıntı.",
							"Mass unload storms can pause the JVM.",
							"Toplu unload fırtınaları JVM’i duraklatabilir.")),
			desc("jvm.compilation.time",
					"Approximate accumulated time spent in JIT compilation.",
					"JIT derlemede harcanan yaklaşık toplam süre.",
					HealthGuide.info(
							"Higher early after start, then flattens.",
							"Start sonrası yüksek, sonra yataylaşır.",
							"Keeps climbing under steady load → hot code churn.",
							"Sabit yükte tırmanmaya devam → hot code churn.",
							"Extreme compile time can steal CPU from requests.",
							"Aşırı compile süresi isteklerden CPU çalar.")),
			desc("jvm.gc.concurrent.phase.time",
					"Time spent in concurrent garbage-collection phases.",
					"Eşzamanlı çöp toplama (GC) fazlarında geçen süre.",
					HealthGuide.upper(
							"Short concurrent phases are expected with modern GCs.",
							"Modern GC’lerde kısa concurrent faz beklenir.",
							"Phases frequently above ~0.5 s deserve attention.",
							"Sık ~0.5 sn üstü fazlar dikkat ister.",
							"Multi-second concurrent phases → tuning needed.",
							"Çok saniyelik fazlar → tuning gerekir.",
							0.5d, 2d)),
			desc("jvm.gc.live.data.size",
					"Size of the old generation after a full GC.",
					"Tam GC sonrası old generation boyutu.",
					HealthGuide.info(
							"Should stay well below jvm.gc.max.data.size.",
							"jvm.gc.max.data.size’ın belirgin altında kalsın.",
							"Approaching max → heap pressure.",
							"Max’a yaklaşma → heap baskısı.",
							"Near max after full GC → OOM risk soon.",
							"Full GC sonrası max’a yakın → yakında OOM riski.")),
			desc("jvm.gc.max.data.size",
					"Maximum size of the old generation.",
					"Old generation için maksimum boyut.",
					HealthGuide.info(
							"Configured heap ceiling for old gen.",
							"Old gen için yapılandırılmış tavan.",
							"Use as denominator for live data ratio.",
							"Live data oranında payda olarak kullan.",
							"Too small for workload causes frequent full GC.",
							"İş yüküne göre küçükse sık full GC olur.")),
			desc("jvm.gc.memory.allocated",
					"Increase in young-generation memory allocated between GCs.",
					"GC’ler arasında young generation’da ayrılan bellek artışı.",
					HealthGuide.info(
							"Allocation between GCs reflects churn rate.",
							"GC’ler arası allocation churn hızını yansıtır.",
							"Very high allocation → more GC pressure.",
							"Çok yüksek allocation → daha fazla GC baskısı.",
							"Extreme churn with rising pause times → optimize.",
							"Aşırı churn + artan pause → optimize et.")),
			desc("jvm.gc.memory.promoted",
					"Memory promoted from young to old generation between GCs.",
					"GC’ler arasında young’dan old generation’a taşınan bellek.",
					HealthGuide.info(
							"Modest promotion is normal.",
							"Makul promotion normaldir.",
							"High promotion fills old gen faster.",
							"Yüksek promotion old gen’i çabuk doldurur.",
							"Promotion near live/max → full GC / OOM path.",
							"Promotion live/max’a yakın → full GC / OOM yolu.")),
			desc("jvm.gc.overhead",
					"Approximate fraction of CPU time used by garbage collection.",
					"Çöp toplamanın kullandığı yaklaşık CPU zamanı oranı.",
					HealthGuide.upper(
							"Comfortable when generally under ~0.10 (10%).",
							"Genelde ~0.10 (%10) altı rahattır.",
							"Around 0.10–0.20: rising GC pressure.",
							"0.10–0.20: artan GC baskısı.",
							"Above ~0.20: application throughput is suffering.",
							"~0.20 üstü: uygulama throughput’u zarar görür.",
							0.10d, 0.20d)),
			desc("jvm.gc.pause",
					"Time spent in garbage-collection pause events.",
					"Çöp toplama duraklamalarında (GC pause) geçen süre.",
					HealthGuide.upper(
							"Individual pauses ideally under ~0.2 s.",
							"Tekil pause idealde ~0.2 sn altı.",
							"Pauses ~0.2–1 s impact latency SLOs.",
							"~0.2–1 sn pause latency SLO’yu etkiler.",
							"Pauses above ~1 s are user-visible problems.",
							"~1 sn üstü pause kullanıcıya yansıyan sorundur.",
							0.2d, 1d)),
			desc("jvm.info",
					"JVM version and runtime information gauge.",
					"JVM sürümü ve çalışma zamanı bilgisi.",
					HealthGuide.info(
							"Informational only (usually value=1 with tags).",
							"Yalnızca bilgilendirme (genelde value=1 + tag).",
							"Check tags for version mismatches across nodes.",
							"Sürüm uyumsuzluğu için tag’lere bak.",
							"Unexpected JVM changes after deploy → verify image.",
							"Deploy sonrası beklenmeyen JVM → imajı doğrula.")),
			desc("jvm.memory.committed",
					"Memory committed for use by the JVM.",
					"JVM kullanımına ayrılmış (committed) bellek.",
					HealthGuide.info(
							"Should sit between used and max.",
							"used ile max arasında olmalı.",
							"Committed≈max continuously → heap nearly full.",
							"Sürekli committed≈max → heap neredeyse dolu.",
							"Used≈committed≈max → imminent OOM risk.",
							"used≈committed≈max → yakın OOM riski.")),
			desc("jvm.memory.max",
					"Maximum memory available for the memory area.",
					"Bellek alanı için kullanılabilir maksimum bellek.",
					HealthGuide.info(
							"Configured ceiling (-Xmx / pool max).",
							"Yapılandırılmış tavan (-Xmx / pool max).",
							"Compare used/committed against this.",
							"used/committed’i buna göre kıyasla.",
							"Too low for workload → frequent GC / OOM.",
							"İş yüküne göre düşük → sık GC / OOM.")),
			desc("jvm.memory.usage.after.gc",
					"Memory usage of the pool after the last GC event.",
					"Son GC olayından sonra bellek havuzunun kullanım oranı.",
					HealthGuide.upper(
							"After GC, staying under ~0.70 is comfortable.",
							"GC sonrası ~0.70 altı rahattır.",
							"0.70–0.85 after GC → heap pressure building.",
							"GC sonrası 0.70–0.85 → heap baskısı artıyor.",
							"Above ~0.85 after GC → high OOM risk.",
							"GC sonrası ~0.85 üstü → yüksek OOM riski.",
							0.70d, 0.85d)),
			desc("jvm.memory.used",
					"Memory currently used by the JVM memory area.",
					"JVM bellek alanının şu an kullandığı bellek.",
					HealthGuide.info(
							"Interpret vs jvm.memory.max for the same area/id tags.",
							"Aynı area/id tag’leriyle jvm.memory.max’a göre yorumla.",
							"Sustained used/max above ~0.75 → watch GC.",
							"Kalıcı used/max ~0.75 üstü → GC’yi izle.",
							"used/max above ~0.90 → danger of OOM.",
							"used/max ~0.90 üstü → OOM tehlikesi.")),
			desc("jvm.threads.daemon",
					"Current number of live daemon threads.",
					"Canlı daemon thread sayısı.",
					HealthGuide.info(
							"Stable daemon count after warmup is fine.",
							"Warmup sonrası stabil daemon sayısı iyidir.",
							"Slow climb may be executor growth.",
							"Yavaş tırmanış executor büyümesi olabilir.",
							"Unbounded growth → thread leak.",
							"Sınırsız büyüme → thread sızıntısı.")),
			desc("jvm.threads.live",
					"Current number of live threads (daemon and non-daemon).",
					"Canlı thread sayısı (daemon ve normal).",
					HealthGuide.upper(
							"Often tens–low hundreds for this style of app.",
							"Bu tip uygulamada genelde onlar–düşük yüzler.",
							"Sustained >~300 → review pools / blocking.",
							"Sürekli >~300 → pool / blocking gözden geçir.",
							"Above ~800 or rising fast → leak / storm.",
							"~800 üstü veya hızlı artış → sızıntı / storm.",
							300d, 800d)),
			desc("jvm.threads.peak",
					"Peak live thread count since JVM start.",
					"JVM başlangıcından beri görülen en yüksek canlı thread sayısı.",
					HealthGuide.info(
							"Peak near live is normal.",
							"Peak ≈ live normaldir.",
							"Peak ≫ live → past spike; check logs.",
							"Peak ≫ live → geçmiş spike; loglara bak.",
							"Very high peak → prior thread storm.",
							"Çok yüksek peak → geçmiş thread storm.")),
			desc("jvm.threads.started",
					"Total number of threads started since JVM start.",
					"JVM başlangıcından beri başlatılan toplam thread sayısı.",
					HealthGuide.info(
							"Counter grows; rate matters more than level.",
							"Sayaç artar; seviyeden çok hız önemlidir.",
							"Fast growth while idle → creating too many threads.",
							"Boştayken hızlı artış → fazla thread yaratımı.",
							"Explosive growth → leak or unbounded pool.",
							"Patlayan artış → sızıntı veya sınırsız pool.")),
			desc("jvm.threads.states",
					"Number of threads in each thread state.",
					"Her thread durumundaki thread sayısı.",
					HealthGuide.info(
							"Mostly RUNNABLE/WAITING is typical.",
							"Çoğunlukla RUNNABLE/WAITING tipiktir.",
							"Many BLOCKED → lock contention.",
							"Çok BLOCKED → kilit contention.",
							"Huge BLOCKED/WAITING piles → deadlock / pool starve.",
							"Dev BLOCKED/WAITING yığınları → deadlock / pool açlığı.")),
			desc("logback.events",
					"Number of Logback log events by level.",
					"Logback log olaylarının seviyeye göre sayısı.",
					HealthGuide.info(
							"Mostly INFO/DEBUG in quiet ops is fine.",
							"Sakin operasyonda çoğunlukla INFO/DEBUG iyidir.",
							"Rising WARN rate → emerging issues.",
							"Artan WARN → beliren sorunlar.",
							"ERROR/WARN flood → incident in progress.",
							"ERROR/WARN seli → devam eden olay.")),
			desc("process.cpu.time",
					"CPU time used by the Java process.",
					"Java sürecinin kullandığı CPU süresi.",
					HealthGuide.info(
							"Monotonic; compare deltas over time.",
							"Artan sayaç; zaman içi farklara bak.",
							"CPU time rising faster than wall time → hot loop.",
							"CPU süresi wall time’dan hızlı artıyorsa → hot loop.",
							"Saturating all cores → capacity problem.",
							"Tüm çekirdekleri doyurma → kapasite sorunu.")),
			desc("process.cpu.usage",
					"Recent CPU usage of the Java process (0–1).",
					"Java sürecinin güncel CPU kullanımı (0–1).",
					HealthGuide.upper(
							"Comfortable under ~0.70 on average.",
							"Ortalamada ~0.70 altı rahattır.",
							"0.70–0.90 sustained → approaching saturation.",
							"Sürekli 0.70–0.90 → doygunluğa yaklaşma.",
							"Above ~0.90 sustained → CPU bottleneck.",
							"Sürekli ~0.90 üstü → CPU darboğazı.",
							0.70d, 0.90d)),
			desc("process.files.max",
					"Maximum number of file descriptors allowed.",
					"İzin verilen maksimum dosya tanımlayıcı (FD) sayısı.",
					HealthGuide.info(
							"OS ulimit ceiling.",
							"OS ulimit tavanı.",
							"Ensure headroom vs process.files.open.",
							"process.files.open’a karşı boşluk bırak.",
							"Too low for connections/files → EMFILE errors.",
							"Bağlantı/dosya için düşükse → EMFILE hataları.")),
			desc("process.files.open",
					"Number of open file descriptors.",
					"Açık dosya tanımlayıcı (FD) sayısı.",
					HealthGuide.info(
							"Keep well below process.files.max (e.g. <70%).",
							"process.files.max’ın altında tut (ör. <%70).",
							"Above ~70% of max → investigate leaks.",
							"Max’ın ~%70’i üstü → sızıntı ara.",
							"Near max → connection/file descriptor exhaustion.",
							"Max’a yakın → FD tükenmesi.")),
			desc("process.start.time",
					"Start time of the Java process.",
					"Java sürecinin başlangıç zamanı.",
					HealthGuide.info(
							"Informational epoch/start marker.",
							"Bilgi amaçlı başlangıç işareti.",
							"Unexpected restart → check crash/OOM killer.",
							"Beklenmeyen restart → crash/OOM killer kontrol et.",
							"Frequent restarts → instability.",
							"Sık restart → dengesizlik.")),
			desc("process.uptime",
					"Uptime of the Java process.",
					"Java sürecinin çalışma süresi (uptime).",
					HealthGuide.info(
							"Long stable uptime is usually good.",
							"Uzun stabil uptime genelde iyidir.",
							"Very short uptime after deploy is expected briefly.",
							"Deploy sonrası kısa uptime geçici olarak normal.",
							"Repeated short uptimes → crash loop.",
							"Tekrarlayan kısa uptime → crash loop.")),
			desc("system.cpu.count",
					"Number of available system processors.",
					"Kullanılabilir sistem işlemci (çekirdek) sayısı.",
					HealthGuide.info(
							"Informational core count.",
							"Bilgi amaçlı çekirdek sayısı.",
							"Size thread pools relative to this.",
							"Thread pool’ları buna göre boyutlandır.",
							"Oversubscribing pools on few cores hurts latency.",
							"Az çekirdekte aşırı pool latency’yi bozar.")),
			desc("system.cpu.usage",
					"Recent system-wide CPU usage (0–1).",
					"Sistem genelinde güncel CPU kullanımı (0–1).",
					HealthGuide.upper(
							"Healthy when generally under ~0.70.",
							"Genelde ~0.70 altı sağlıklıdır.",
							"0.70–0.90: system contention likely.",
							"0.70–0.90: sistem contention olası.",
							"Above ~0.90: host overloaded.",
							"~0.90 üstü: host aşırı yüklü.",
							0.70d, 0.90d)),
			desc("system.load.average.1m",
					"System load average over the last 1 minute.",
					"Son 1 dakikalık sistem yük ortalaması.",
					HealthGuide.info(
							"Ideally around or below CPU count.",
							"İdealde CPU sayısına yakın veya altında.",
							"Load ≫ CPU count for minutes → backlog.",
							"Dakikalarca load ≫ CPU → birikme.",
							"Extreme load → runnable queue explosion.",
							"Aşırı load → runnable kuyruk patlaması.")),
			desc("tomcat.sessions.active.current",
					"Current number of active Tomcat sessions.",
					"Güncel aktif Tomcat oturum sayısı.",
					HealthGuide.info(
							"For a mostly stateless API, near 0 is normal.",
							"Çoğunlukla stateless API’de ~0 normaldir.",
							"Unexpected growth → session usage creeping in.",
							"Beklenmeyen artış → session kullanımı sızıyor olabilir.",
							"Large active set stresses memory.",
							"Büyük aktif set belleği zorlar.")),
			desc("tomcat.sessions.active.max",
					"Maximum number of active Tomcat sessions observed.",
					"Görülen en yüksek aktif Tomcat oturum sayısı.",
					HealthGuide.info(
							"Peak watermark since start.",
							"Start’tan beri tepe değeri.",
							"High peak on API-only app → investigate.",
							"Salt API’de yüksek peak → araştır.",
							"Peak near container limits → risk.",
							"Peak konteyner limitine yakın → risk.")),
			desc("tomcat.sessions.alive.max",
					"Longest time an expired session was alive.",
					"Sona eren bir oturumun yaşadığı en uzun süre.",
					HealthGuide.info(
							"Should relate to session timeout settings.",
							"Session timeout ayarıyla ilişkili olmalı.",
							"Much longer than timeout → sticky leftovers.",
							"Timeout’tan çok uzun → artakalan oturumlar.",
							"Extremely long-lived sessions waste memory.",
							"Aşırı uzun ömürlü oturumlar bellek israf eder.")),
			desc("tomcat.sessions.created",
					"Total number of Tomcat sessions created.",
					"Oluşturulan toplam Tomcat oturum sayısı.",
					HealthGuide.info(
							"Low creation rate expected for API traffic.",
							"API trafiğinde düşük oluşturma beklenir.",
							"Rising fast → something creates sessions.",
							"Hızlı artış → bir şey session yaratıyor.",
							"Creation storm → memory pressure.",
							"Oluşturma fırtınası → bellek baskısı.")),
			desc("tomcat.sessions.expired",
					"Total number of Tomcat sessions that have expired.",
					"Süresi dolan toplam Tomcat oturum sayısı.",
					HealthGuide.info(
							"Expiry following creates is healthy churn.",
							"Create sonrası expiry sağlıklı churn’dür.",
							"Creates≪expires imbalance is unusual.",
							"Create≪expire dengesizliği olağandışıdır.",
							"No expiry with growing active → leak.",
							"Active artarken expiry yok → sızıntı.")),
			desc("tomcat.sessions.rejected",
					"Total number of Tomcat sessions that were rejected.",
					"Reddedilen toplam Tomcat oturum sayısı.",
					HealthGuide.upper(
							"Should stay at 0.",
							"0’da kalmalı.",
							"Any rejects → maxActiveSessions pressure.",
							"Her reject → maxActiveSessions baskısı.",
							"Rising rejects → users/API calls failing.",
							"Artan reject → kullanıcı/API çağrıları düşüyor.",
							1d, 10d))
	);

	private MetricDescriptions() {
	}

	public static Description describe(String metricName, String micrometerDescription) {
		Description known = BY_NAME.get(metricName);
		if (known != null) {
			return known;
		}
		HealthGuide fallbackHealth = HealthGuide.info(
				"No curated safe band; treat as informational.",
				"Tanımlı güvenli bant yok; bilgilendirme amaçlı bak.",
				"Sudden spikes vs your baseline may still matter.",
				"Baz çizgine göre ani sıçramalar yine önemli olabilir.",
				"Sustained extremes with user impact → investigate.",
				"Kullanıcı etkisiyle süren uç değerler → incele.");
		if (micrometerDescription != null && !micrometerDescription.isBlank()) {
			return new Description(micrometerDescription.trim(), micrometerDescription.trim(), fallbackHealth);
		}
		String pretty = humanize(metricName);
		return new Description(
				"Metric: " + pretty + ".",
				"Metrik: " + pretty + ".",
				fallbackHealth);
	}

	public static HealthLevel evaluate(HealthGuide guide, Double value) {
		if (guide == null || guide.boundKind() != BoundKind.UPPER || value == null
				|| value.isNaN() || value.isInfinite()) {
			return HealthLevel.INFO;
		}
		if (guide.dangerAbove() != null && value >= guide.dangerAbove()) {
			return HealthLevel.DANGER;
		}
		if (guide.cautionAbove() != null && value >= guide.cautionAbove()) {
			return HealthLevel.CAUTION;
		}
		return HealthLevel.SAFE;
	}

	private static Map.Entry<String, Description> desc(
			String name, String en, String tr, HealthGuide health) {
		return Map.entry(name, new Description(en, tr, health));
	}

	private static String humanize(String metricName) {
		if (metricName == null || metricName.isBlank()) {
			return "unknown";
		}
		return metricName.replace('.', ' ').toLowerCase(Locale.ROOT);
	}
}
