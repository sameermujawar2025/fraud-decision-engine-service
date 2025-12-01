package com.tao.orchestrator.config;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "orchestrator")
public class AppProperties {

	private Service featureService = new Service();
	private Service ruleEngine = new Service();
	private Service mlService = new Service();
	private Timeouts timeouts = new Timeouts();
	private Weighting weighting = new Weighting();
	private Thresholds thresholds = new Thresholds();

	public static class Service {
		private String url;
		private String blacklistUrl;
		private String configUrl;
		private long timeoutMillis = 1500;

		public String getUrl() {
			return url;
		}

		public void setUrl(String url) {
			this.url = url;
		}

		public String getBlacklistUrl() {
			return blacklistUrl;
		}

		public void setBlacklistUrl(String blacklistUrl) {
			this.blacklistUrl = blacklistUrl;
		}
		

		public String getConfigUrl() {
			return configUrl;
		}

		public void setConfigUrl(String configUrl) {
			this.configUrl = configUrl;
		}

		public long getTimeoutMillis() {
			return timeoutMillis;
		}

		public void setTimeoutMillis(long timeoutMillis) {
			this.timeoutMillis = timeoutMillis;
		}

	}

	public static class Timeouts {
		private long requestMillis = 3000;
		private long featureMillis = 1500;
		private long ruleMillis = 800;
		private long mlMillis = 1000;

		public long getRequestMillis() {
			return requestMillis;
		}

		public void setRequestMillis(long requestMillis) {
			this.requestMillis = requestMillis;
		}

		public long getFeatureMillis() {
			return featureMillis;
		}

		public void setFeatureMillis(long featureMillis) {
			this.featureMillis = featureMillis;
		}

		public long getRuleMillis() {
			return ruleMillis;
		}

		public void setRuleMillis(long ruleMillis) {
			this.ruleMillis = ruleMillis;
		}

		public long getMlMillis() {
			return mlMillis;
		}

		public void setMlMillis(long mlMillis) {
			this.mlMillis = mlMillis;
		}
	}

	public static class Weighting {
		private double ruleWeight = 0.7;
		private double mlWeight = 0.3;

		public double getRuleWeight() {
			return ruleWeight;
		}

		public void setRuleWeight(double ruleWeight) {
			this.ruleWeight = ruleWeight;
		}

		public double getMlWeight() {
			return mlWeight;
		}

		public void setMlWeight(double mlWeight) {
			this.mlWeight = mlWeight;
		}
	}

	public static class Thresholds {
		private int block = 80;
		private int challenge = 45;

		public int getBlock() {
			return block;
		}

		public void setBlock(int block) {
			this.block = block;
		}

		public int getChallenge() {
			return challenge;
		}

		public void setChallenge(int challenge) {
			this.challenge = challenge;
		}
	}

	public Service getFeatureService() {
		return featureService;
	}

	public void setFeatureService(Service featureService) {
		this.featureService = featureService;
	}

	public Service getRuleEngine() {
		return ruleEngine;
	}

	public void setRuleEngine(Service ruleEngine) {
		this.ruleEngine = ruleEngine;
	}

	public Service getMlService() {
		return mlService;
	}

	public void setMlService(Service mlService) {
		this.mlService = mlService;
	}

	public Timeouts getTimeouts() {
		return timeouts;
	}

	public void setTimeouts(Timeouts timeouts) {
		this.timeouts = timeouts;
	}

	public Weighting getWeighting() {
		return weighting;
	}

	public void setWeighting(Weighting weighting) {
		this.weighting = weighting;
	}

	public Thresholds getThresholds() {
		return thresholds;
	}

	public void setThresholds(Thresholds thresholds) {
		this.thresholds = thresholds;
	}
}
