package com.fernirx.music_service.service;


import com.fernirx.music_service.dto.request.AuthenticationRequest;
import com.fernirx.music_service.dto.request.IntrospectRequest;
import com.fernirx.music_service.dto.request.LogoutRequest;
import com.fernirx.music_service.dto.request.RefreshRequest;
import com.fernirx.music_service.dto.response.AuthenticationResponse;
import com.fernirx.music_service.dto.response.IntrospectResponse;
import com.fernirx.music_service.entity.InvalidateToken;
import com.fernirx.music_service.entity.User;
import com.fernirx.music_service.exception.AppException;
import com.fernirx.music_service.exception.ErrorCode;
import com.fernirx.music_service.repository.InvalidateRepository;
import com.fernirx.music_service.repository.UserRepository;
import com.nimbusds.jose.*;
import com.nimbusds.jose.crypto.MACSigner;
import com.nimbusds.jose.crypto.MACVerifier;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.experimental.NonFinal;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;

import java.text.ParseException;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.StringJoiner;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE,makeFinal = true)
public class AuthenticationService {
    UserRepository userRepository;
    InvalidateRepository invalidateRepository;
    @NonFinal
    @Value("${spring.jwt.signerKey}")
    protected String SIGNER_KEY;

    public IntrospectResponse introspect(IntrospectRequest request)
            throws JOSEException, ParseException {
        var token = request.getToken();
        boolean isvalid = true;
        try {
            verifyToken(token,false);
        } catch (AppException e) {
           isvalid = false;
        }

        return IntrospectResponse.builder()
                .valid(isvalid)
                .build();

    }

    public AuthenticationResponse authenticate(AuthenticationRequest request) {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10);
        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(()-> new AppException(ErrorCode.USER_NOT_FOUND));

        boolean authenticated = passwordEncoder.matches(request.getPassword(),
                user.getPassword());
        if(!authenticated) {
            throw new AppException(ErrorCode.UNAUTHENTICATED);
        }
        var token = generateToken(user);
        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(authenticated)
                .build();
    }

    public void logout(LogoutRequest request) throws ParseException, JOSEException {
        try {
            var signToken = verifyToken(request.getToken(), false);
            String jit = signToken.getJWTClaimsSet().getJWTID();
            Date expiryTime = signToken.getJWTClaimsSet().getExpirationTime();

            InvalidateToken invalidateToken = InvalidateToken.builder()
                    .id(jit)
                    .expiryTime(expiryTime)
                    .build();
            invalidateRepository.save(invalidateToken);
        }catch (AppException e) {
            log.info("Token already expired");
        }
    }

    private SignedJWT verifyToken(String token,boolean isRefresh) throws JOSEException,ParseException {

        JWSVerifier verifier = new MACVerifier(SIGNER_KEY.getBytes());
        SignedJWT signedJWT = SignedJWT.parse(token);

        Date expiryTime = (isRefresh)
            ? new Date(signedJWT.getJWTClaimsSet().getIssueTime()
                .toInstant().plus(120,ChronoUnit.DAYS).toEpochMilli())
            : signedJWT.getJWTClaimsSet().getExpirationTime();

        var verified = signedJWT.verify(verifier);
        if(!(verified && expiryTime.after(new Date()))){
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }
        if(invalidateRepository.existsById(signedJWT.getJWTClaimsSet().getJWTID())){
            throw new AppException(ErrorCode.UNAUTHORIZED);
        }

        return signedJWT;
    }

    public AuthenticationResponse refreshToken(RefreshRequest requet)
            throws ParseException, JOSEException {
        var signJWT = verifyToken(requet.getToken(),true);

         var jit = signJWT.getJWTClaimsSet().getJWTID();
        Date expiryTime = signJWT.getJWTClaimsSet().getExpirationTime();

        InvalidateToken invalidateToken = InvalidateToken.builder()
                .id(jit)
                .expiryTime(expiryTime)
                .build();
        invalidateRepository.save(invalidateToken);
        var username = signJWT.getJWTClaimsSet().getSubject();
        var user = userRepository.findByUsername(username)
                .orElseThrow(()->new AppException(ErrorCode.USER_NOT_FOUND));
        var token = generateToken(user);
        return AuthenticationResponse.builder()
                .token(token)
                .authenticated(true)
                .build();
    }

    private String generateToken(User user) {
        JWSHeader header = new JWSHeader(JWSAlgorithm.HS512);
        JWTClaimsSet jwtClaimsSet = new JWTClaimsSet.Builder()
                .subject(user.getUsername())
                .issuer("fenrir.com")
                .issueTime(new Date())
                .expirationTime(new Date(
                        Instant.now().plus(20, ChronoUnit.DAYS).toEpochMilli()
                ))
                .jwtID(UUID.randomUUID().toString())

                .claim("scope",buildScope(user) )
                .build();

        Payload payload = new Payload(jwtClaimsSet.toJSONObject());
        JWSObject jwsObject = new JWSObject(header, payload);
        try {
            jwsObject.sign(new MACSigner(SIGNER_KEY.getBytes()));
            return jwsObject.serialize();
        } catch (JOSEException e) {
            log.error("Cannot create token", e);
            throw new RuntimeException(e);
        }
    }


    private String buildScope(User user) {
        // Nếu user nào đó bị null role (hiếm khi xảy ra) → mặc định là USER
        if (user.getRole() == null) return "ROLE_USER";

        // QUAN TRỌNG NHẤT: Spring Security chỉ nhận authority có dạng "ROLE_XXX"
        // Ví dụ: hasRole("ADMIN") → bên trong nó sẽ tìm authority tên là "ROLE_ADMIN"
        // → nên ta phải trả về đúng định dạng "ROLE_ADMIN" hoặc "ROLE_USER"
        // user.getRole().name() → với enum Role.ADMIN → trả về chuỗi "ADMIN"
        // → nối thành "ROLE_ADMIN" → hoàn hảo!
        return "ROLE_" + user.getRole().name();
    }
}
