package com.sougata.auth_service.configuration;

import com.sougata.auth_service.model.User;
import com.sougata.auth_service.repository.UserRepository;
import com.sougata.auth_service.service.JwtService;
import com.sougata.auth_service.service.UserService;
import com.sougata.form_engine.constant.SessionAttributeNames;
import com.sougata.form_engine.constant.UserIdType;
import com.sougata.form_engine.constant.messaging.MessagingChannelNames;
import com.sougata.form_engine.dto.messaging.UserCreatedMessage;
import com.sougata.form_engine.dto.user.UserSummaryDto;
import com.sougata.form_engine.exception.UserNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.SimpleUrlAuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class OAuth2SuccessHandler extends SimpleUrlAuthenticationSuccessHandler {

    private final JwtService jwtService;
    private final UserRepository userRepository;
    private final RedisTemplate<String, Object> redisTemplate;
    private final UserService userService;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request, HttpServletResponse response, Authentication authentication
    ) throws IOException {

        OAuth2User oAuth2User = (OAuth2User) authentication.getPrincipal();

        if (oAuth2User == null) {
            return;
        }

        var extractedUser = new User();

        extractedUser.setGoogleId(oAuth2User.getAttribute("sub").toString());
        extractedUser.setUserName(oAuth2User.getAttribute("name"));
        extractedUser.setEmail(oAuth2User.getAttribute("email"));
        extractedUser.setIsEmailVerified(oAuth2User.getAttribute("email_verified"));
        extractedUser.setAvatarUrl(oAuth2User.getAttribute("picture"));

        Optional<UserSummaryDto> prevUserOptional;

        try {
            prevUserOptional = Optional.of(
                    userService.getUserSummary(extractedUser.getGoogleId(), UserIdType.GOOGLE_ID)
            );
        } catch (UserNotFoundException ex) {
            prevUserOptional = Optional.empty();
        }

        var savedUser = prevUserOptional.orElseGet(() -> {
            var user = userRepository.save(extractedUser);
            var userSummary = new UserSummaryDto();

            userSummary.setUserId(user.getId());
            userSummary.setEmail(user.getEmail());
            userSummary.setUserName(user.getUserName());
            userSummary.setAvatarUrl(user.getAvatarUrl());

            return userSummary;
        });

        if (prevUserOptional.isEmpty()) {
            redisTemplate.convertAndSend(
                    MessagingChannelNames.USER_CREATED,
                    new UserCreatedMessage(savedUser)
            );
        }

        String jwt = jwtService.generateJwtToken(
                savedUser.getUserId().toString(), savedUser.getUserName(), savedUser.getEmail(), savedUser.getAvatarUrl()
        );

        var session = request.getSession();

        var returnUrl = (String) session.getAttribute(SessionAttributeNames.RETURN_URL);
        var redirectUrl = (String) session.getAttribute(SessionAttributeNames.REDIRECT_URL);

        session.removeAttribute(SessionAttributeNames.RETURN_URL);
        session.removeAttribute(SessionAttributeNames.REDIRECT_URL);

        var sendRedirectTo = returnUrl + "?jwt=" + jwt + "&redirectUrl=" + redirectUrl;

        if (returnUrl != null) {
            getRedirectStrategy().sendRedirect(request, response, sendRedirectTo);
        }
    }

}
