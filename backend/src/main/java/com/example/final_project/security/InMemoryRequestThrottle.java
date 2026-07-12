package com.example.final_project.security;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.text.Normalizer;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class InMemoryRequestThrottle {

  private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();
  private final AtomicLong requestCount = new AtomicLong();
  private final Limit loginLimit;
  private final Limit emailRequestLimit;
  private final Limit verificationAttemptLimit;
  private final Duration longestWindow;
  private final Clock clock;

  @Autowired
  public InMemoryRequestThrottle(
      @Value("${security.throttle.login.max-requests:5}") int loginMaxRequests,
      @Value("${security.throttle.login.window:PT1M}") Duration loginWindow,
      @Value("${security.throttle.email-request.max-requests:3}") int emailMaxRequests,
      @Value("${security.throttle.email-request.window:PT10M}") Duration emailWindow,
      @Value("${security.throttle.verification-attempt.max-requests:10}") int verificationMaxRequests,
      @Value("${security.throttle.verification-attempt.window:PT10M}") Duration verificationWindow
  ) {
    this(
        new Limit(loginMaxRequests, loginWindow),
        new Limit(emailMaxRequests, emailWindow),
        new Limit(verificationMaxRequests, verificationWindow),
        Clock.systemUTC()
    );
  }

  InMemoryRequestThrottle(
      Limit loginLimit,
      Limit emailRequestLimit,
      Limit verificationAttemptLimit,
      Clock clock
  ) {
    this.loginLimit = loginLimit;
    this.emailRequestLimit = emailRequestLimit;
    this.verificationAttemptLimit = verificationAttemptLimit;
    this.clock = clock;
    this.longestWindow = max(loginLimit.window(), emailRequestLimit.window(),
        verificationAttemptLimit.window());
  }

  public void checkLogin(String clientAddress, String username) {
    check("login", clientAddress, normalizeIdentity(username), loginLimit);
  }

  public void checkEmailRequest(String clientAddress, String email) {
    check("email-request", clientAddress, normalizeIdentity(email), emailRequestLimit);
  }

  public void checkVerificationAttempt(String clientAddress) {
    check("verification-attempt", clientAddress, null, verificationAttemptLimit);
  }

  private void check(String scope, String clientAddress, String identity, Limit limit) {
    Instant now = clock.instant();
    String key = scope + ":" + normalizeClientAddress(clientAddress);
    if (identity != null) {
      key += ":" + identity;
    }
    buckets.compute(key, (ignored, existingBucket) -> {
      Bucket bucket = existingBucket == null ? new Bucket() : existingBucket;
      bucket.prune(now.minus(limit.window()));
      bucket.lastSeen = now;

      if (bucket.requests.size() >= limit.maxRequests()) {
        Instant availableAt = bucket.requests.peekFirst().plus(limit.window());
        long remainingMillis = Duration.between(now, availableAt).toMillis();
        long retryAfter = Math.max(1L, (remainingMillis + 999L) / 1000L);
        throw new RateLimitExceededException(retryAfter);
      }

      bucket.requests.addLast(now);
      return bucket;
    });

    if (requestCount.incrementAndGet() % 256 == 0) {
      removeExpiredBuckets(now);
    }
  }

  private String normalizeClientAddress(String clientAddress) {
    if (clientAddress == null || clientAddress.isBlank()) {
      return "unknown";
    }
    return clientAddress;
  }

  private String normalizeIdentity(String identity) {
    if (identity == null || identity.isBlank()) {
      return "unknown";
    }
    return Normalizer.normalize(identity, Normalizer.Form.NFKC)
        .trim()
        .toLowerCase(Locale.ROOT);
  }

  private void removeExpiredBuckets(Instant now) {
    Instant cutoff = now.minus(longestWindow);
    buckets.forEach((key, bucket) ->
        buckets.computeIfPresent(key, (ignored, current) ->
            current.lastSeen.isBefore(cutoff) ? null : current));
  }

  private static Duration max(Duration first, Duration second, Duration third) {
    Duration result = first.compareTo(second) >= 0 ? first : second;
    return result.compareTo(third) >= 0 ? result : third;
  }

  record Limit(int maxRequests, Duration window) {
    Limit {
      if (maxRequests < 1) {
        throw new IllegalArgumentException("Throttle max requests must be positive");
      }
      if (window == null || window.isZero() || window.isNegative()) {
        throw new IllegalArgumentException("Throttle window must be positive");
      }
    }
  }

  private static final class Bucket {
    private final Deque<Instant> requests = new ArrayDeque<>();
    private Instant lastSeen = Instant.EPOCH;

    private void prune(Instant cutoff) {
      while (!requests.isEmpty() && !requests.peekFirst().isAfter(cutoff)) {
        requests.removeFirst();
      }
    }
  }
}
