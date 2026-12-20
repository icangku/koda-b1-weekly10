package koda.helpdesk.security.service;

import java.time.Instant;
import java.util.List;

import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import koda.helpdesk.config.JwtProperties;
import koda.helpdesk.user.entity.User;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class JwtService {
  private final JwtEncoder jwtEncoder;
  private final JwtProperties jwtProperties;

  public String generateToken(User user, List<String> roles) {
    Instant now = Instant.now();
    Instant expiresAt = now.plusSeconds(jwtProperties.expirationSeconds());

    JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer(jwtProperties.issuer())
        .audience(List.of(jwtProperties.audience()))
        .issuedAt(now)
        .expiresAt(expiresAt)
        .subject(user.getUsername())
        .claim("user_id", user.getId())
        .claim("roles", roles)
        .build();

    JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
    return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
  }

  public long getExpirationSeconds() {
    return jwtProperties.expirationSeconds();
  }
}
