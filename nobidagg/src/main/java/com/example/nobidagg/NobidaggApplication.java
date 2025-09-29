
package com.example.nobidagg;

import com.example.nobidagg.service.CampaignService;
import com.example.nobidagg.service.ElasticsearchService;
import com.example.nobidagg.service.KafkaConsumerService;
import com.example.nobidagg.util.CountFields;
import com.example.nobidagg.util.RecordKey;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import javax.annotation.PreDestroy;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

@SpringBootApplication
@EnableScheduling
public class NobidaggApplication implements CommandLineRunner {

	private static final Logger log = LoggerFactory.getLogger(NobidaggApplication.class);

	@Value("${app.kafka.broker-list:kafka:9092}")
	private String brokerList;

	@Value("${app.mysql.host:web_db}")
	private String mysqlHost;

	@Value("${app.mysql.dbname:rtb4free}")
	private String mysqlDbname;

	@Value("${app.mysql.user:ben}")
	private String mysqlUser;

	@Value("${app.mysql.password:test}")
	private String mysqlPassword;

	@Value("${app.elasticsearch.aggregation-url:http://192.168.2.102:9200}")
	private String esAggURL;

	@Value("${app.elasticsearch.aggregation-index:reasonsagg}")
	private String esAggNobidIndex;

	@Value("${app.debug:false}")
	private boolean debug;

	@Value("${app.elasticsearch.disable-send:false}")
	private boolean disableAggSend;

	@Value("${app.aggregation.interval-seconds:300}") // 5 minutes
	private long intervalSecs;

	@Autowired
	private CampaignService campaignService;

	@Autowired
	private ElasticsearchService elasticsearchService;

	@Autowired
	private KafkaConsumerService kafkaConsumerService;

	public static final ConcurrentHashMap<RecordKey, CountFields> aggReasons = new ConcurrentHashMap<>();

	public static void main(String[] args) {
		SpringApplication.run(NobidaggApplication.class, args);
	}

	@Override
	public void run(String... args) throws Exception {
		log.info("Spring Boot application started.");
		log.info("Kafka brokers: {}", brokerList);
		log.info("Elasticsearch URL: {}, Index: {}", esAggURL, esAggNobidIndex);
		log.info("MySQL Host: {}", mysqlHost);
		log.info("Debug mode: {}", debug);
		log.info("Disable Elasticsearch send: {}", disableAggSend);
		log.info("Aggregation interval: {} seconds", intervalSecs);

		// Initial MySQL read
		if (campaignService.readMySQLTables()) {
			log.error("MySQL error on initial read. Application will terminate.");
			System.exit(1);
		}

	}


	@Scheduled(fixedRateString = "${app.aggregation.interval-seconds}000")
	public void writeLastIntervalScheduled() {
		log.info("\nScheduled ticker at {}.", LocalDateTime.now());
		writeLastInterval();
	}

	private void writeLastInterval() {
		long currentUnixSeconds = LocalDateTime.now().toEpochSecond(ZoneOffset.UTC);
		long previousIntervalEpochMs = (currentUnixSeconds / intervalSecs) * intervalSecs * 1000 - (intervalSecs * 1000);

		Set<RecordKey> keysToSend = new HashSet<>();
		setMapKeys(keysToSend, aggReasons, previousIntervalEpochMs, false);

		if (campaignService.readMySQLTables()) {
			log.error("MySQL error during scheduled read. Skipping updating campaign db records for this cycle.");
		}

		elasticsearchService.writeElastic(keysToSend, aggReasons);
		log.info("Unprocessed # records - Counts: {}", aggReasons.size());
	}

	private void setMapKeys(Set<RecordKey> set, Map<RecordKey, CountFields> mymaps, long tsMs, boolean sendAll) {
		mymaps.forEach((k, fields) -> {
			if (sendAll || (fields.getIntervalTs() <= tsMs)) {
				set.add(k);
			}
		});
	}

	@PreDestroy
	public void onExit() {
		log.info("Application is shutting down. Draining remaining writes.");
		Set<RecordKey> allKeys = new HashSet<>(aggReasons.keySet());
		elasticsearchService.writeElastic(allKeys, aggReasons);
		log.info("Finished sending remaining writes.");
		log.info("Final unprocessed # records - Counts: {}", aggReasons.size());
		log.info("End main");
	}
}