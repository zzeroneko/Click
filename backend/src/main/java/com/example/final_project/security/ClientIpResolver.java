package com.example.final_project.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.web.util.matcher.IpAddressMatcher;
import org.springframework.stereotype.Component;

import java.net.InetAddress;
import java.net.UnknownHostException;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class ClientIpResolver {

  private static final String FORWARDED_FOR = "X-Forwarded-For";

  private final List<IpAddressMatcher> trustedProxies;

  public ClientIpResolver(
      @Value("${security.client-ip.trusted-proxies:${TRUSTED_PROXY_CIDRS:}}")
      String trustedProxyCidrs
  ) {
    this.trustedProxies = Arrays.stream(trustedProxyCidrs.split(","))
        .map(String::trim)
        .filter(value -> !value.isEmpty())
        .map(IpAddressMatcher::new)
        .toList();
  }

  public String resolve(HttpServletRequest request) {
    String remoteAddress = canonicalRemoteAddress(request.getRemoteAddr());
    if (!isTrustedProxy(remoteAddress)) {
      return remoteAddress;
    }

    return canonicalForwardedAddress(request.getHeader(FORWARDED_FOR))
        .orElse(remoteAddress);
  }

  private boolean isTrustedProxy(String address) {
    if ("unknown".equals(address)) {
      return false;
    }
    return trustedProxies.stream().anyMatch(proxy -> proxy.matches(address));
  }

  private String canonicalRemoteAddress(String address) {
    try {
      return InetAddress.getByName(address).getHostAddress();
    } catch (UnknownHostException | NullPointerException exception) {
      return "unknown";
    }
  }

  private Optional<String> canonicalForwardedAddress(String address) {
    if (address == null || address.isBlank() || address.contains(",")) {
      return Optional.empty();
    }

    String candidate = address.trim();
    if (!isIpLiteral(candidate)) {
      return Optional.empty();
    }

    try {
      return Optional.of(InetAddress.getByName(candidate).getHostAddress());
    } catch (UnknownHostException exception) {
      return Optional.empty();
    }
  }

  private boolean isIpLiteral(String address) {
    if (address.indexOf(':') >= 0) {
      return address.matches("[0-9a-fA-F:.]+");
    }
    return address.matches("[0-9.]+");
  }
}
